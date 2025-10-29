package com.gamesup.service.impl;

import com.gamesup.dto.ml.RecommendationRequestML;
import com.gamesup.dto.ml.RecommendationResponseML;
import com.gamesup.dto.ml.UserDataML;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.entity.Purchase;
import com.gamesup.entity.PurchaseLine;
import com.gamesup.entity.Review;
import com.gamesup.entity.User;
import com.gamesup.exception.ResourceNotFoundException;
import com.gamesup.mapper.GameMapper;
import com.gamesup.repository.GameRepository;
import com.gamesup.repository.PurchaseRepository;
import com.gamesup.repository.ReviewRepository;
import com.gamesup.repository.UserRepository;
import com.gamesup.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationServiceImpl implements RecommendationService {

    private final UserRepository userRepository;
    private final PurchaseRepository purchaseRepository;
    private final ReviewRepository reviewRepository;
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private final RestTemplate restTemplate;

    @Value("${python.api.url:http://localhost:8000}")
    private String pythonApiUrl;

    @Override
    @Transactional(readOnly = true)
    public List<GameResponse> getRecommendationsForUser(Long userId, int numberOfRecommendations) {
        log.info("Récupération de {} recommandations pour l'utilisateur {}", numberOfRecommendations, userId);

        // Vérifier que l'utilisateur existe
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID: " + userId));

        // Construire les données utilisateur
        UserDataML userData = buildUserData(userId);

        // Créer la requête pour l'API Python
        RecommendationRequestML request = RecommendationRequestML.builder()
                .userData(userData)
                .kNeighbors(5)
                .nRecommendations(numberOfRecommendations)
                .build();

        try {
            // Appeler l'API Python
            String url = pythonApiUrl + "/recommend";
            log.debug("Appel de l'API ML: {}", url);

            ResponseEntity<RecommendationResponseML> response = restTemplate.postForEntity(
                    url,
                    request,
                    RecommendationResponseML.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Integer> gameIds2 = response.getBody().getRecommendedGameIds();
                log.info("API ML a retourné {} recommandations", gameIds2.size());

                // Récupérer les jeux depuis la base de données
                return gameIds2.stream()
                        .map(Long::valueOf)
                        .map(gameId -> gameRepository.findById(gameId)
                                .map(gameMapper::toResponse)
                                .orElse(null))
                        .filter(game -> game != null)
                        .collect(Collectors.toList());
            } else {
                log.error("Erreur lors de l'appel à l'API ML: status={}", response.getStatusCode());
                return new ArrayList<>();
            }

        } catch (Exception e) {
            log.error("Erreur lors de la communication avec l'API ML", e);
            throw new RuntimeException("Impossible d'obtenir les recommandations: " + e.getMessage());
        }
    }

    @Override
    public String trainMLModel() {
        log.info("Déclenchement de l'entraînement du modèle ML");

        try {
            // Récupérer tous les utilisateurs avec leurs données
            List<User> allUsers = userRepository.findAll();
            log.info("Entraînement du modèle avec {} utilisateurs", allUsers.size());

            List<UserDataML> usersData = allUsers.stream()
                    .map(user -> buildUserData(user.getId()))
                    .collect(Collectors.toList());

            // Créer la requête d'entraînement
            Map<String, List<UserDataML>> trainingData = new HashMap<>();
            trainingData.put("users", usersData);

            // Appeler l'API Python pour entraîner le modèle
            String url = pythonApiUrl + "/train-model";
            log.debug("Appel de l'API ML pour entraînement: {}", url);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    url,
                    trainingData,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String status = (String) response.getBody().get("status");
                Integer numUsers = (Integer) response.getBody().get("num_users");
                log.info("Modèle entraîné avec succès: {} utilisateurs", numUsers);
                return status;
            } else {
                log.error("Erreur lors de l'entraînement du modèle: status={}", response.getStatusCode());
                return "error";
            }

        } catch (Exception e) {
            log.error("Erreur lors de l'entraînement du modèle ML", e);
            throw new RuntimeException("Impossible d'entraîner le modèle: " + e.getMessage());
        }
    }

    /**
     * Construit les données utilisateur pour l'API ML.
     *
     * @param userId ID de l'utilisateur
     * @return Données structurées pour le ML
     */
    private UserDataML buildUserData(Long userId) {
        // 1. Historique d'achats
        List<Integer> purchaseHistory = purchaseRepository.findAllByUserId(userId).stream()
                .flatMap(purchase -> purchase.getPurchaseLines().stream())
                .map(PurchaseLine::getGame)
                .map(game -> game.getId().intValue())
                .distinct()
                .collect(Collectors.toList());

        // 2. Notes données aux jeux
        Map<Integer, Integer> reviewRatings = reviewRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(
                        review -> review.getGame().getId().intValue(),
                        Review::getRating,
                        (existing, replacement) -> existing // Garder la première note si doublon
                ));

        // 3. Jeux dans la wishlist
        User user = userRepository.findById(userId).orElse(null);
        List<Integer> wishlistGames = new ArrayList<>();
        if (user != null && user.getWishlist() != null && user.getWishlist().getGames() != null) {
            wishlistGames = user.getWishlist().getGames().stream()
                    .map(game -> game.getId().intValue())
                    .collect(Collectors.toList());
        }

        // 4. Catégories préférées (basées sur les achats)
        List<Integer> preferredCategories = purchaseRepository.findAllByUserId(userId).stream()
                .flatMap(purchase -> purchase.getPurchaseLines().stream())
                .map(pl -> pl.getGame().getCategory())
                .filter(category -> category != null)
                .map(category -> category.getId().intValue())
                .distinct()
                .collect(Collectors.toList());

        // 5. Prix moyen des achats
        Double averagePriceRange = purchaseRepository.findAllByUserId(userId).stream()
                .flatMap(purchase -> purchase.getPurchaseLines().stream())
                .map(PurchaseLine::getUnitPrice)
                .filter(price -> price != null)
                .mapToDouble(price -> price.doubleValue())
                .average()
                .orElse(0.0);

        return UserDataML.builder()
                .userId(userId.intValue())
                .purchaseHistory(purchaseHistory)
                .reviewRatings(reviewRatings)
                .wishlistGames(wishlistGames)
                .preferredCategories(preferredCategories)
                .averagePriceRange(averagePriceRange)
                .build();
    }
}
