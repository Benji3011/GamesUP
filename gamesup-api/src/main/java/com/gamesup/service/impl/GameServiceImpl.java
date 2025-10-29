package com.gamesup.service.impl;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.entity.Category;
import com.gamesup.entity.Game;
import com.gamesup.entity.Inventory;
import com.gamesup.entity.Publisher;
import com.gamesup.exception.ResourceNotFoundException;
import com.gamesup.mapper.GameMapper;
import com.gamesup.repository.CategoryRepository;
import com.gamesup.repository.GameRepository;
import com.gamesup.repository.PublisherRepository;
import com.gamesup.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final GameMapper gameMapper;

    @Override
    @Transactional
    public GameResponse createGame(GameRequest request) {
        log.info("Création d'un nouveau jeu: {}", request.getName());

        // TODO: Ajouter validation du prix (doit être positif)

        // Vérifier que la catégorie existe
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Catégorie non trouvée avec l'ID: " + request.getCategoryId()));

        // Vérifier que l'éditeur existe
        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Éditeur non trouvé avec l'ID: " + request.getPublisherId()));

        // Créer le jeu
        Game game = gameMapper.toEntity(request);
        game.setCategory(category);
        game.setPublisher(publisher);

        // Créer l'inventaire associé
        Inventory inventory = Inventory.builder()
                .game(game)
                .quantityAvailable(request.getInitialStock() != null ? request.getInitialStock() : 0)
                .quantityReserved(0)
                .build();
        game.setInventory(inventory);

        // Sauvegarder
        Game savedGame = gameRepository.save(game);
        log.info("Jeu créé avec succès avec l'ID: {}", savedGame.getId());

        return gameMapper.toResponse(savedGame);
    }

    @Override
    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        log.info("Mise à jour du jeu avec l'ID: {}", id);

        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jeu non trouvé avec l'ID: " + id));

        // Mettre à jour les champs simples
        game.setName(request.getName());
        game.setDescription(request.getDescription());
        game.setPrice(request.getPrice());
        game.setMinPlayers(request.getMinPlayers());
        game.setMaxPlayers(request.getMaxPlayers());
        game.setMinAge(request.getMinAge());
        game.setPlayingTime(request.getPlayingTime());

        // Bon ici faut mettre à jour la catégorie si elle a changé
        if (!game.getCategory().getId().equals(request.getCategoryId())) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Catégorie non trouvée avec l'ID: " + request.getCategoryId()));
            game.setCategory(category);
        }

        // Mettre à jour l'éditeur si modifié
        if (!game.getPublisher().getId().equals(request.getPublisherId())) {
            Publisher publisher = publisherRepository.findById(request.getPublisherId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Éditeur non trouvé avec l'ID: " + request.getPublisherId()));
            game.setPublisher(publisher);
        }

        Game updatedGame = gameRepository.save(game);
        log.info("Jeu mis à jour avec succès: {}", id);

        return gameMapper.toResponse(updatedGame);
    }

    @Override
    @Transactional
    public void deleteGame(Long id) {
        log.info("Suppression du jeu avec l'ID: {}", id);

        if (!gameRepository.existsById(id)) {
            throw new ResourceNotFoundException("Jeu non trouvé avec l'ID: " + id);
        }

        gameRepository.deleteById(id);
        log.info("Jeu supprimé avec succès: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public GameResponse getGameById(Long id) {
        log.debug("Récupération du jeu avec l'ID: {}", id);

        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jeu non trouvé avec l'ID: " + id));

        return gameMapper.toResponse(game);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GameResponse> getAllGames(Pageable pageable) {
        log.debug("Récupération de tous les jeux (page: {})", pageable.getPageNumber());

        Page<Game> games = gameRepository.findAll(pageable);
        return games.map(gameMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GameResponse> searchGamesByName(String name, Pageable pageable) {
        log.debug("Recherche de jeux par nom: {} (page: {})", name, pageable.getPageNumber());

        Page<Game> games = gameRepository.searchByName(name, pageable);
        return games.map(gameMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GameResponse> getGamesByCategory(Long categoryId, Pageable pageable) {
        log.debug("Récupération des jeux de la catégorie: {} (page: {})", categoryId, pageable.getPageNumber());

        // Vérifier que la catégorie existe
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Catégorie non trouvée avec l'ID: " + categoryId);
        }

        Page<Game> games = gameRepository.findByCategoryId(categoryId, pageable);
        return games.map(gameMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GameResponse> getGamesByPublisher(Long publisherId, Pageable pageable) {
        log.debug("Récupération des jeux de l'éditeur: {} (page: {})", publisherId, pageable.getPageNumber());

        // Vérifier que l'éditeur existe
        if (!publisherRepository.existsById(publisherId)) {
            throw new ResourceNotFoundException("Éditeur non trouvé avec l'ID: " + publisherId);
        }

        Page<Game> games = gameRepository.findByPublisherId(publisherId, pageable);
        return games.map(gameMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GameResponse> getTopRatedGames(Pageable pageable) {
        log.debug("Récupération des jeux les mieux notés (page: {})", pageable.getPageNumber());

        Page<Game> games = gameRepository.findTopRatedGames(pageable);
        return games.map(gameMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long gameId, int quantity) {
        log.debug("Vérification de disponibilité pour le jeu {} (quantité: {})", gameId, quantity);

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Jeu non trouvé avec l'ID: " + gameId));

        // FIXME: Gérer le cas où l'inventaire est null dès la création du jeu
        if (game.getInventory() == null) {
            log.warn("Pas d'inventaire pour le jeu: {}", gameId);
            return false;
        }

        return game.getInventory().isAvailable(quantity);
    }
}
