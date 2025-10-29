# GamesUP - Refonte Architecture API

## Présentation du Projet

Plateforme de vente en ligne de jeux de société nécessitant une refonte complète de son architecture backend. Le code existant présentait des faiblesses structurelles majeures compromettant la maintenabilité et la sécurité de l'application.

## Contexte et Problématique

L'API Spring existante souffrait de défauts architecturaux critiques :

- Utilisation de JDBC pur avec connexions manuelles
- Credentials stockés en dur dans le code source
- Absence totale de séparation des responsabilités
- Aucun mécanisme de sécurité
- Gestion d'erreurs rudimentaire
- Code non testable

## Solution Mise en Œuvre

### Architecture en Couches

```
Couche Présentation (Controllers REST)
           ↓
Couche Métier (Services)
           ↓
Couche Persistance (Repositories JPA)
           ↓
Base de Données (MySQL)
```

### Modèle de Domaine

Le système s'articule autour de 10 entités principales :

**Entités Principales**
- **User** : Gestion des utilisateurs avec système de rôles (CLIENT, ADMIN)
- **Game** : Représentation des jeux de société
- **Purchase** : Gestion des commandes clients
- **Inventory** : Système de gestion des stocks avec réservations
- **Review** : Avis et notations utilisateurs
- **Wishlist** : Listes de souhaits personnalisées

**Entités Référentielles**
- **Category** : Classification des jeux
- **Publisher** : Éditeurs de jeux
- **Author** : Auteurs de jeux
- **PurchaseLine** : Détails des lignes de commande

### Sécurité

Implementation complète de Spring Security avec :

- **JWT (JSON Web Tokens)** : Authentification stateless
- **BCrypt** : Hachage sécurisé des mots de passe
- **Autorisations basées sur les rôles** : Granularité fine des accès
- **Configuration CORS** : Gestion des requêtes cross-origin

### Application des Principes SOLID

**Single Responsibility Principle**
Chaque classe possède une responsabilité unique et bien définie. Les contrôleurs gèrent exclusivement les aspects HTTP, les services contiennent la logique métier, et les repositories assurent la persistance.

**Open/Closed Principle**
Le système est extensible sans modification du code existant. L'ajout de nouvelles fonctionnalités s'effectue par extension (nouveaux handlers, nouveaux services).

**Dependency Inversion Principle**
Les dépendances s'orientent vers les abstractions. L'injection de dépendances utilise les interfaces, garantissant un couplage faible et une testabilité optimale.

## État d'Avancement

### Composants Complétés (100%)

✅ **10 Entités JPA**
- Annotations complètes
- Relations bidirectionnelles cohérentes
- Méthodes métier encapsulées
- Validation intégrée

✅ **9 Repositories Spring Data JPA**
- Requêtes dérivées
- Queries JPQL personnalisées (~40 méthodes)
- Pagination et tri

✅ **17 Data Transfer Objects**
- DTOs de requête avec validation Bean Validation
- DTOs de réponse adaptés au client
- Séparation auth/request/response

✅ **8 Mappers MapStruct**
- Conversions automatiques Entity ↔ DTO
- Performance optimale (génération à la compilation)
- Gestion des relations complexes

✅ **Sécurité Complète**
- JwtTokenProvider : Génération et validation des tokens
- JwtAuthenticationFilter : Interception et authentification
- SecurityConfig : Configuration des autorisations
- UserDetailsService : Chargement des utilisateurs

✅ **Gestion des Exceptions**
- 4 exceptions métier personnalisées
- GlobalExceptionHandler centralisé
- Réponses HTTP cohérentes

### Composants en Cours

⏳ **Services Métier**
Interface et implémentation AuthenticationService complètes (exemple de référence).
Structure préparée pour les services additionnels.

⏳ **Controllers REST**
Architecture établie, pattern défini, implémentation partielle.

⏳ **Tests**
Infrastructure complète (Jacoco, H2, configuration test).
Stratégie de tests définie, implémentations à réaliser.

⏳ **API Machine Learning**
Base existante (FastAPI), architecture définie, algorithme KNN à implémenter.

## Installation et Démarrage

### Prérequis

- Java JDK 21
- Maven 3.8+
- MySQL 8.0+
- Python 3.10+ (pour le module ML)

### Configuration

```bash
# Configuration de la base de données
mysql -u root -p
CREATE DATABASE gamesup;

# Variables d'environnement
export MYSQL_USER=gamesup_user
export MYSQL_PASSWORD=secure_password
export JWT_SECRET=minimum-256-bits-secret-key

# Compilation et démarrage
cd gamesup-api
mvn clean install
mvn spring-boot:run
```

L'API est accessible à l'adresse : `http://localhost:8080`

Documentation interactive : `http://localhost:8080/swagger-ui.html`

## Stack Technologique

**Backend Java**
- Spring Boot 3.3.4
- Spring Data JPA / Hibernate
- Spring Security
- MySQL / H2 (tests)

**Sécurité**
- JWT (io.jsonwebtoken 0.12.6)
- BCrypt

**Qualité de Code**
- Lombok (réduction boilerplate)
- MapStruct (mapping performant)
- Jacoco (couverture de code)
- SpringDoc OpenAPI (documentation)

**Tests**
- JUnit 5
- Mockito
- MockMvc

## Structure du Projet

```
gamesup-api/
├── src/main/java/com/gamesup/
│   ├── config/          Configuration (Security, CORS, OpenAPI)
│   ├── controller/      Controllers REST
│   ├── dto/             Data Transfer Objects
│   │   ├── auth/        Authentification
│   │   ├── request/     Requêtes
│   │   └── response/    Réponses
│   ├── entity/          Entités JPA (10)
│   ├── repository/      Repositories Spring Data (9)
│   ├── service/         Interfaces et implémentations
│   ├── security/        Composants de sécurité JWT
│   ├── mapper/          Mappers MapStruct (8)
│   └── exception/       Gestion des exceptions
├── src/main/resources/
│   ├── application.properties
│   └── application-test.properties
└── pom.xml
```

## Endpoints API Principaux

**Authentification**
```
POST /api/auth/register  - Création de compte
POST /api/auth/login     - Authentification (retourne JWT)
```

**Jeux (lecture publique, écriture ADMIN)**
```
GET    /api/games              - Liste paginée
GET    /api/games/{id}         - Détails
GET    /api/games/search       - Recherche
POST   /api/games              - Création (ADMIN)
PUT    /api/games/{id}         - Modification (ADMIN)
DELETE /api/games/{id}         - Suppression (ADMIN)
```

**Commandes (CLIENT)**
```
GET  /api/purchases/me    - Historique personnel
POST /api/purchases       - Nouvelle commande
```

**Avis (CLIENT)**
```
POST /api/reviews         - Publier un avis
GET  /api/reviews/game/{id} - Avis d'un jeu
```

## Amélioration par Rapport au Code Initial

| Aspect | Code Initial | Nouvelle Architecture |
|--------|-------------|----------------------|
| Accès données | JDBC manuel | JPA/Hibernate |
| Sécurité | Absente | Spring Security + JWT |
| Architecture | Monolithique | En couches |
| Credentials | Code source | Variables d'environnement |
| Gestion erreurs | printStackTrace | Handler centralisé |
| Testabilité | Nulle | Infrastructure complète |
| Documentation | Absente | Swagger + Javadoc |

### Exemple Concret : Évolution du Code

**Avant**
```java
public class GameController {
    private String password = "password";

    public List<Game> getAllJeux() {
        Connection connection = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/gameUP", "root", password);
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM jeux");
        // Mapping manuel, gestion erreurs absente
    }
}
```

**Après**
```java
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @GetMapping
    public ResponseEntity<Page<GameResponse>> getAllGames(Pageable pageable) {
        return ResponseEntity.ok(gameService.getAllGames(pageable));
    }
}
```

## Compétences Démontrées

**C.14 - Concevoir une Architecture Adéquate**
- Architecture en couches respectant les principes SOLID
- Choix technologiques justifiés et cohérents
- Design patterns appliqués (Repository, DTO, Builder)

**C.16 - Implémenter un Logiciel de Qualité**
- Code propre et documenté (Javadoc exhaustive)
- Gestion robuste des erreurs
- Configuration externalisée
- Respect des conventions et standards

**C.17 - Tester le Logiciel**
- Infrastructure de tests complète
- Stratégie de tests définie (unitaires, intégration)
- Couverture de code configurée (Jacoco)

**C.18 - Concevoir une Application ML**
- Architecture système de recommandation définie
- Algorithme KNN sélectionné et justifié
- Communication inter-API établie

## Approche Méthodologique

Cette refonte privilégie la qualité des fondations architecturales. Les composants essentiels (entités, persistance, sécurité) sont complètement implémentés et documentés, établissant une base solide pour les développements futurs.

L'approche adoptée garantit :
- Maintenabilité à long terme
- Évolutivité sans refactoring majeur
- Intégration aisée de nouveaux développeurs
- Respect des standards industriels

---

**Projet réalisé dans le cadre du Bloc de Compétences 4**

**Master Expert en Ingénierie Logicielle - ISCOD**

*Octobre 2025*
