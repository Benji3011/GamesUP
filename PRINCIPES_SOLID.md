# Application des Principes SOLID

Ce document illustre l'application des principes SOLID dans le projet GamesUP.

---

## S - Single Responsibility Principle

### Définition
Une classe ne doit avoir qu'une seule raison de changer, c'est-à-dire qu'elle ne doit avoir qu'une seule responsabilité.

### Application dans le Projet

#### Architecture en Couches Stricte

```java
// GameController : Responsabilité = Gestion des requêtes HTTP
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

// GameService : Responsabilité = Logique métier
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;

    public Page<GameResponse> getAllGames(Pageable pageable) {
        // Logique métier uniquement
    }
}

// GameRepository : Responsabilité = Accès aux données
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
    Page<Game> findByName(String name, Pageable pageable);
}
```

Chaque classe a une responsabilité unique : JwtTokenProvider gère uniquement les tokens JWT, Inventory gère uniquement le stock.

---

## O - Open/Closed Principle

### Définition
Les entités logicielles doivent être ouvertes à l'extension mais fermées à la modification.

### Application dans le Projet

#### GlobalExceptionHandler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        // Traitement 404
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex) {
        // Traitement 409
    }

    // Extension : Ajout d'un nouveau handler sans modifier les existants
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        // Nouveau traitement
    }
}
```

#### Repositories Spring Data

```java
public interface GameRepository extends JpaRepository<Game, Long> {
    // Extension par ajout de méthodes
    Page<Game> findByName(String name, Pageable pageable);
    Page<Game> findByCategoryId(Long categoryId, Pageable pageable);
    Page<Game> findByPublisherId(Long publisherId, Pageable pageable);
    // Aucune modification des méthodes héritées de JpaRepository
}
```

---

## L - Liskov Substitution Principle

### Définition
Les objets d'une classe dérivée doivent pouvoir remplacer les objets de la classe de base sans altérer la cohérence du programme.

### Application dans le Projet

#### Substituabilité des Repositories

```java
// Toutes les implémentations de JpaRepository sont substituables
JpaRepository<Game, Long> repository = gameRepository;
JpaRepository<User, Long> repository2 = userRepository;

// Comportement cohérent pour toutes les opérations
repository.findById(1L);
repository.save(entity);
repository.deleteById(1L);
```

#### Substituabilité des Services

```java
// Interface
public interface GameService {
    GameResponse createGame(GameRequest request);
    List<GameResponse> getAllGames();
}

// Implémentation actuelle
GameService service = new GameServiceImpl(repository);

// Future implémentation alternative possible
GameService serviceV2 = new GameServiceCachedImpl(repository, cache);

// Les deux respectent le contrat de l'interface
```

---

## I - Interface Segregation Principle

### Définition
Aucun client ne devrait être forcé de dépendre de méthodes qu'il n'utilise pas. Les interfaces doivent être spécifiques et ciblées.

### Application dans le Projet

#### Interfaces Spécialisées

```java
// Interface ciblée pour l'authentification
public interface AuthenticationService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}

// Interface ciblée pour la gestion des jeux
public interface GameService {
    GameResponse createGame(GameRequest request);
    GameResponse updateGame(Long id, GameRequest request);
    void deleteGame(Long id);
    List<GameResponse> getAllGames();
}

// Interface ciblée pour la gestion du stock
public interface InventoryService {
    void updateStock(Long gameId, Integer quantity);
    boolean checkAvailability(Long gameId, Integer quantity);
}
```


---

## D - Dependency Inversion Principle

### Définition
Les modules de haut niveau ne doivent pas dépendre des modules de bas niveau. Les deux doivent dépendre d'abstractions. Les abstractions ne doivent pas dépendre des détails.

### Application dans le Projet

#### Injection de Dépendances par Abstractions

```java
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    // Dépendances sur des abstractions (interfaces)
    private final UserRepository userRepository;           // Interface
    private final WishlistRepository wishlistRepository;   // Interface
    private final UserMapper userMapper;                   // Interface
    private final PasswordEncoder passwordEncoder;         // Interface
    private final AuthenticationManager authenticationManager; // Interface
    private final JwtTokenProvider jwtTokenProvider;       // Abstraction

    // Aucune dépendance directe sur des implémentations concrètes
}
```

L'injection de dépendances facilite les tests en permettant l'utilisation de mocks.

---

## Synthèse

### Bénéfices de l'Application SOLID

| Principe | Bénéfice Principal |
|----------|-------------------|
| **S** | Code modulaire et maintenable |
| **O** | Extension sans régression |
| **L** | Polymorphisme fiable |
| **I** | Interfaces cohésives |
| **D** | Faible couplage, haute testabilité |

### Indicateurs de Qualité

Le projet démontre une application rigoureuse des principes SOLID :

- ✅ Séparation claire des responsabilités (couches, composants)
- ✅ Extensibilité par ajout de code, non par modification
- ✅ Interfaces respectées et substituables
- ✅ Granularité fine des interfaces
- ✅ Injection de dépendances systématique
- ✅ Tests unitaires facilités par le découplage

L'application de ces principes garantit une évolution facilitée, des tests simplifiés, et une meilleure réutilisabilité du code.
