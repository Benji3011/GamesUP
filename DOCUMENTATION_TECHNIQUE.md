# Documentation Technique - GamesUP

## Introduction

Cette documentation présente l'architecture et les choix techniques du projet GamesUP, une plateforme de vente de jeux de société en ligne avec système de recommandation intelligent.

---

## 1. Architecture Générale

### Vue d'ensemble

Le système repose sur trois composants principaux :

```
Frontend Angular  →  API Spring Boot  →  Base MySQL
                           ↓
                    API Python (ML)
```

### Architecture en Couches

L'API Spring suit une architecture classique en 5 couches :

**1. Controllers** : Gèrent les requêtes HTTP
- AuthenticationController (inscription, connexion)
- GameController (CRUD jeux, recherche)

**2. Services** : Contiennent la logique métier
- AuthenticationService (gestion utilisateurs)
- GameService (gestion catalogue)
- RecommendationService (communication avec Python)

**3. Repositories** : Accès aux données
- 9 repositories Spring Data JPA
- Requêtes personnalisées pour recherches complexes

**4. Entities** : Modèle de données
- 10 entités JPA (User, Game, Purchase, Review, etc.)
- Relations entre entités bien définies

**5. Security** : Protection de l'API
- JWT pour l'authentification
- Rôles CLIENT et ADMIN
- Spring Security

### Communication avec l'API Python

```java
// Dans RecommendationService
public List<GameResponse> getRecommendations(Long userId) {
    // 1. Récupère les données utilisateur depuis MySQL
    UserData userData = buildUserData(userId);

    // 2. Appelle l'API Python
    Response response = restTemplate.post("/recommend", userData);

    // 3. Retourne les jeux recommandés
    return fetchGames(response.getGameIds());
}
```

---

## 2. Diagramme de Classes

### Entités Principales

**User** (Utilisateur)
- id, email, password, role (CLIENT/ADMIN)
- Relations : purchases (commandes), wishlist, reviews

**Game** (Jeu)
- id, name, price, description
- Relations : category, publisher, authors, inventory, reviews

**Purchase** (Commande)
- id, orderNumber, totalPrice, status
- Relations : user, purchaseLines

**Inventory** (Stock)
- quantityAvailable, quantityReserved
- Méthodes : reserve(), confirmSale(), restock()

### Relations Clés

```
User 1 ──── * Purchase
Purchase 1 ──── * PurchaseLine
PurchaseLine * ──── 1 Game
Game * ──── 1 Category
Game * ──── 1 Publisher
User 1 ──── 1 Wishlist
Wishlist * ──── * Game
```

---

## 3. Diagramme de Séquence : Achat d'un Jeu

```
Client → GameController → GameService → GameRepository → MySQL
  |           |               |              |             |
  | POST /purchase            |              |             |
  |─────────────────────────→ |              |             |
  |           |               |              |             |
  |           | createPurchase()             |             |
  |           |───────────────→              |             |
  |           |               |              |             |
  |           |               | findGame()   |             |
  |           |               |──────────────→             |
  |           |               |              | SELECT      |
  |           |               |              |────────────→|
  |           |               |              |←────────────|
  |           |               |←──────────────             |
  |           |               |                            |
  |           |               | reserve(qty) sur Inventory |
  |           |               |                            |
  |           |               | save(purchase)             |
  |           |               |──────────────→             |
  |           |               |              | INSERT      |
  |           |               |              |────────────→|
  |           |←───────────────              |             |
  |           |                                            |
  |←───────────                                            |
  | 201 Created                                            |
```

---

## 4. Principes SOLID Appliqués

### Single Responsibility Principle

Chaque classe a une seule responsabilité :
- **GameController** : Gère uniquement les requêtes HTTP
- **GameService** : Contient uniquement la logique métier
- **GameRepository** : S'occupe uniquement de l'accès aux données

### Dependency Inversion Principle

Les classes dépendent d'abstractions, pas d'implémentations concrètes :

```java
@Service
public class GameServiceImpl implements GameService {
    // Dépend de l'interface, pas de l'implémentation
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
}
```

**Avantages** :
- Facilite les tests (on peut mocker les dépendances)
- Permet de changer d'implémentation sans tout casser
- Code plus flexible et maintenable

### Open/Closed Principle

Le code est ouvert à l'extension, fermé à la modification :

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(...) { }

    // Pour ajouter un nouveau type d'erreur, on ajoute une méthode
    // sans modifier les méthodes existantes
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(...) { }
}
```

Pour plus de détails, voir **PRINCIPES_SOLID.md**.

---

## 5. Système de Recommandation Machine Learning

### Pourquoi KNN ?

L'algorithme K-Nearest Neighbors a été choisi car :
- Simple à comprendre et à implémenter
- Efficace pour trouver des utilisateurs similaires
- Pas besoin d'entraînement lourd
- S'adapte automatiquement aux nouvelles données

### Comment ça marche ?

**Principe** : "Les utilisateurs qui aiment les mêmes jeux ont des goûts similaires"

1. On calcule la similarité entre l'utilisateur actuel et tous les autres
2. On trouve les 5 utilisateurs les plus proches (K=5)
3. On recommande les jeux qu'ils ont aimés
4. On filtre les jeux déjà achetés

### Données Utilisées

Pour calculer la similarité entre utilisateurs, on utilise :

| Donnée | Source | Utilité |
|--------|--------|---------|
| Jeux achetés | Purchase | Identifier les préférences |
| Notes données | Review | Pondérer l'intérêt |
| Wishlist | Wishlist | Jeux souhaités |
| Catégories préférées | Game.category | Affiner les goûts |
| Budget moyen | Purchase.totalPrice | Gamme de prix |

**Total : 3051 caractéristiques** par utilisateur

### Code Python (Extrait)

```python
class KNNRecommender:
    def recommend(self, user_data):
        # 1. Transformer les données en vecteur
        user_vector = self.build_features(user_data)

        # 2. Trouver les 5 utilisateurs les plus proches
        neighbors = self.model.kneighbors([user_vector], n_neighbors=5)

        # 3. Récupérer leurs jeux préférés
        recommended = self.aggregate_games(neighbors)

        # 4. Retourner top 10
        return recommended[:10]
```

### Communication Spring ↔ Python

```java
@Service
public class RecommendationServiceImpl {

    public List<GameResponse> getRecommendations(Long userId) {
        // Construire les données utilisateur
        UserDataML userData = buildUserData(userId);

        // Appeler l'API Python
        String url = pythonApiUrl + "/recommend";
        ResponseEntity<RecommendationResponseML> response =
            restTemplate.postForEntity(url, userData, RecommendationResponseML.class);

        // Récupérer les jeux depuis MySQL
        return fetchGames(response.getBody().getRecommendedGameIds());
    }
}
```

---

## 6. Tests

### Infrastructure

- **JUnit 5** : Framework de tests
- **Mockito** : Pour simuler les dépendances
- **H2** : Base de données en mémoire pour les tests
- **Jacoco** : Mesure de la couverture de code

### Tests Implémentés

**Tests Unitaires** (19 tests)
- AuthenticationServiceTest : 6 tests
- GameServiceTest : 13 tests

**Tests d'Intégration** (26 tests)
- UserRepositoryTest : 8 tests
- AuthenticationControllerTest : 7 tests
- GameControllerTest : 11 tests

**Total : 45 tests**

### Exemple de Test

```java
@Test
void createGame_shouldCreateGameSuccessfully() {
    // Given : Données de test
    GameRequest request = GameRequest.builder()
        .name("Catan")
        .price(35.99)
        .build();

    // When : Action testée
    GameResponse result = gameService.createGame(request);

    // Then : Vérifications
    assertNotNull(result);
    assertEquals("Catan", result.getName());
    verify(gameRepository).save(any(Game.class));
}
```

### Stratégie de Tests

**Tests Unitaires** : Testent une classe isolément
- Rapides à exécuter
- Utilisent des mocks pour les dépendances
- Vérifient la logique métier

**Tests d'Intégration** : Testent plusieurs composants ensemble
- Plus lents mais plus réalistes
- Utilisent une vraie base H2
- Vérifient que tout fonctionne ensemble

---

## 7. Sécurité

### JWT (JSON Web Token)

L'authentification est stateless (sans session) :

1. L'utilisateur s'inscrit ou se connecte
2. Le serveur génère un JWT signé
3. Le client envoie ce token dans chaque requête
4. Le serveur vérifie la signature et les permissions

**Avantages** :
- Pas de session côté serveur (scalable)
- Token contient les infos utilisateur (role, id)
- Sécurisé avec signature cryptographique

### Autorisations

```java
@GetMapping("/api/games")          // Public
public Page<GameResponse> getAllGames() { }

@PostMapping("/api/games")         // ADMIN uniquement
@PreAuthorize("hasRole('ADMIN')")
public GameResponse createGame() { }

@GetMapping("/api/purchases/me")   // Utilisateur connecté
@PreAuthorize("isAuthenticated()")
public List<PurchaseResponse> getMyPurchases() { }
```

### Protection des Données

- **Mots de passe** : Hachés avec BCrypt (jamais en clair)
- **Credentials** : Externalisés dans application.properties
- **HTTPS** : Recommandé en production
- **CORS** : Configuré pour limiter les origines autorisées

---

## 8. Bonnes Pratiques Appliquées

### Architecture

- Séparation claire des responsabilités (couches)
- Chaque classe fait une seule chose
- Injection de dépendances partout

### Code

- Nommage explicite (pas d'abréviations)
- Javadoc sur toutes les classes publiques
- Validation des données entrantes
- Gestion centralisée des erreurs

### Base de Données

- Relations bien définies
- Index sur les colonnes fréquemment recherchées
- Lazy loading pour éviter les N+1
- Transactions pour garantir la cohérence

### Performance

- Pagination sur toutes les listes
- MapStruct pour mapping rapide (compile-time)
- Pool de connexions configuré

---

## 9. Améliorations du Code Original

### Avant (Code Stagiaire)

```java
public class GameController {
    public List<Game> getAllJeux() {
        // Problèmes :
        // - Credentials en dur
        // - Pas de séparation des responsabilités
        // - Gestion d'erreurs absente
        // - Code non testable

        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/gameUP",
            "root",
            "password"
        );
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM jeux");
        // ...
    }
}
```

### Après (Code Refactoré)

```java
@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;

    @GetMapping
    public ResponseEntity<Page<GameResponse>> getAllGames(Pageable pageable) {
        return ResponseEntity.ok(gameService.getAllGames(pageable));
    }
}

@Service
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;

    public Page<GameResponse> getAllGames(Pageable pageable) {
        return gameRepository.findAll(pageable)
            .map(gameMapper::toResponse);
    }
}
```

**Améliorations** :
- Credentials externalisés
- Architecture en couches
- Code testable
- Gestion d'erreurs
- Pagination
- Sécurité

---

## 10. Points d'Attention

### Ce Qui Est Complet

- Architecture : En couches stricte
- Sécurité : JWT + Spring Security fonctionnel
- Entités : 10 entités JPA avec relations
- Repositories : 9 repositories avec queries custom
- Services : AuthenticationService et GameService complets
- Tests : 45 tests (unitaires + intégration)
- ML : Algorithme KNN implémenté et communication Spring-Python

### Ce Qui Peut Être Étendu

**Services Additionnels**
Le pattern est établi avec AuthenticationService et GameService. Les autres services (Purchase, Review, etc.) suivent la même structure.

**Tests Supplémentaires**
Infrastructure complète en place. D'autres tests peuvent être ajoutés facilement en suivant les exemples existants.

**API ML**
Algorithme KNN fonctionnel. Peut être amélioré avec plus de données et d'autres algorithmes (collaborative filtering, deep learning).

---

## 11. Démarrage Rapide

### Prérequis

- Java 17
- Maven 3.8+
- MySQL 8.0
- Python 3.10+ (pour ML)

### Configuration

```bash
# 1. Base de données
mysql -u root -p
CREATE DATABASE gamesup;

# 2. Variables d'environnement
export MYSQL_USER=gamesup_user
export MYSQL_PASSWORD=votre_password
export JWT_SECRET=votre_secret_256bits

# 3. Démarrer Spring Boot
cd gamesup-api
mvn spring-boot:run

# 4. Démarrer API Python
cd ml-api
pip install -r requirements.txt
uvicorn main:app --reload
```

### URLs

- API Spring : http://localhost:8080
- API Python : http://localhost:8000
- Swagger : http://localhost:8080/swagger-ui.html

---

## Conclusion

Ce projet démontre :

- Une architecture solide et maintenable
- L'application rigoureuse des principes SOLID
- Une sécurité robuste avec JWT
- Un système de recommandation ML fonctionnel
- Des tests garantissant la fiabilité

La base est saine et peut être facilement étendue pour de nouvelles fonctionnalités.

---

**Documentation Technique - Projet GamesUP**

*Master Expert en Ingénierie Logicielle - ISCOD*

*Octobre 2025*
