# API de Recommandation ML - GamesUP

## Description

API Python FastAPI implémentant un système de recommandation de jeux basé sur l'algorithme K-Nearest Neighbors (KNN).

## Architecture

```
┌─────────────────────────────────────┐
│      FastAPI Application            │
├─────────────────────────────────────┤
│  FeatureEngineer                    │
│   ↓                                 │
│  KNNRecommender                     │
│   - scikit-learn NearestNeighbors   │
│   - StandardScaler                  │
│   ↓                                 │
│  Modèle persisté (joblib)           │
└─────────────────────────────────────┘
```

## Installation

### Prérequis

- Python 3.10+
- pip

### Installation des dépendances

```bash
cd ml-api
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate
pip install -r requirements.txt
```

## Démarrage

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

L'API est accessible à : `http://localhost:8000`

Documentation interactive : `http://localhost:8000/docs`

## Endpoints

### 1. Health Check

**GET** `/health`

Vérifier le statut de l'API et du modèle.

**Réponse :**
```json
{
  "status": "healthy",
  "model_trained": true,
  "num_users": 150,
  "timestamp": "2025-10-24T18:00:00"
}
```

### 2. Recommandations

**POST** `/recommend`

Obtenir des recommandations personnalisées pour un utilisateur.

**Body :**
```json
{
  "user_data": {
    "user_id": 1,
    "purchase_history": [10, 25, 42],
    "review_ratings": {
      "10": 5,
      "25": 4,
      "42": 5
    },
    "wishlist_games": [50, 51],
    "preferred_categories": [1, 3, 5],
    "average_price_range": 45.5
  },
  "k_neighbors": 5,
  "n_recommendations": 10
}
```

**Réponse :**
```json
{
  "user_id": 1,
  "recommended_game_ids": [15, 30, 47, 52, 63],
  "confidence_scores": [0.85, 0.82, 0.78, 0.75, 0.71],
  "neighbors_used": 5,
  "timestamp": "2025-10-24T18:00:00"
}
```

### 3. Entraînement du Modèle

**POST** `/train-model`

Entraîner le modèle KNN avec les données utilisateurs.

**Body :**
```json
{
  "users": [
    {
      "user_id": 1,
      "purchase_history": [10, 25],
      "review_ratings": {"10": 5, "25": 4},
      "wishlist_games": [50],
      "preferred_categories": [1, 3],
      "average_price_range": 40.0
    },
    {
      "user_id": 2,
      "purchase_history": [10, 30],
      "review_ratings": {"10": 4, "30": 5},
      "wishlist_games": [52],
      "preferred_categories": [1, 2],
      "average_price_range": 50.0
    }
  ]
}
```

**Réponse :**
```json
{
  "status": "success",
  "num_users": 150,
  "num_features": 3051,
  "training_timestamp": "2025-10-24T18:00:00"
}
```

## Algorithme KNN

### Principe

L'algorithme K-Nearest Neighbors trouve les utilisateurs les plus similaires et recommande les jeux qu'ils ont appréciés.

### Features Utilisées

| Feature | Dimension | Description |
|---------|-----------|-------------|
| purchase_vector | 1000 | Vecteur binaire des jeux achetés |
| rating_vector | 1000 | Vecteur des notes (0-5) |
| wishlist_vector | 1000 | Vecteur binaire de la wishlist |
| category_vector | 50 | Catégories préférées |
| average_price | 1 | Prix moyen normalisé |
| **TOTAL** | **3051** | **Dimension du vecteur** |

### Métrique de Distance

- **Cosinus** : Mesure la similarité angulaire entre vecteurs
- Avantage : Insensible à la magnitude, idéal pour données sparse

### Stratégie de Recommandation

1. Trouver les K=5 utilisateurs les plus similaires
2. Collecter leurs jeux (pondérés par note si disponible)
3. Exclure les jeux déjà possédés
4. Trier par popularité parmi les voisins
5. Retourner top N=10

## Intégration avec Spring Boot

### Depuis Spring

```java
@Service
public class RecommendationService {

    @Value("${python.api.url}")
    private String pythonApiUrl = "http://localhost:8000";

    public List<GameResponse> getRecommendations(Long userId) {
        // 1. Construire UserData
        UserData userData = buildUserData(userId);

        // 2. Appeler Python API
        RecommendationRequest request = new RecommendationRequest(userData);
        ResponseEntity<RecommendationResponse> response = restTemplate.postForEntity(
            pythonApiUrl + "/recommend",
            request,
            RecommendationResponse.class
        );

        // 3. Retourner les jeux
        return fetchGames(response.getBody().getRecommendedGameIds());
    }
}
```

### Entraînement Périodique

Recommandation : Entraîner le modèle quotidiennement ou après X nouveaux utilisateurs.

```bash
# Cron job (chaque jour à 2h du matin)
0 2 * * * curl -X POST http://localhost:8080/api/admin/train-ml-model
```

## Performance

### Complexité

- **Entraînement** : O(n * d) où n = utilisateurs, d = features
- **Prédiction** : O(n * d) pour trouver voisins

### Optimisations

- **StandardScaler** : Normalisation des features
- **metric='cosine'** : Mieux pour données sparse
- **joblib** : Sérialisation rapide du modèle

### Scalabilité

Pour > 10 000 utilisateurs :
- Utiliser `algorithm='ball_tree'` ou `kd_tree`
- Réduire la dimension avec PCA
- Cache des recommandations fréquentes

## Tests

### Test Manuel

```bash
# Health check
curl http://localhost:8000/health

# Recommandation
curl -X POST http://localhost:8000/recommend \
  -H "Content-Type: application/json" \
  -d '{
    "user_data": {
      "user_id": 1,
      "purchase_history": [1, 2, 3],
      "review_ratings": {"1": 5, "2": 4},
      "wishlist_games": [10],
      "preferred_categories": [1],
      "average_price_range": 40.0
    },
    "k_neighbors": 5,
    "n_recommendations": 5
  }'
```

## Structure du Projet

```
ml-api/
├── main.py              # Application FastAPI principale
├── requirements.txt     # Dépendances Python
├── README.md           # Cette documentation
└── models/             # Modèles entraînés (créé automatiquement)
    ├── knn_model.pkl
    ├── scaler.pkl
    └── user_data.pkl
```

## Améliorations Futures

1. **Features Additionnelles**
   - Durée de jeu préférée
   - Complexité préférée
   - Historique de navigation

2. **Algorithmes Alternatifs**
   - Collaborative Filtering matriciel
   - Matrix Factorization (SVD)
   - Deep Learning (embeddings)

3. **Optimisations**
   - Cache Redis des recommandations
   - Batch processing
   - Approximated Nearest Neighbors (Annoy, FAISS)

4. **Métriques**
   - Précision@K
   - Coverage
   - Diversity
   - A/B testing

---

**API ML GamesUP - KNN Recommender System**

*Master Expert en Ingénierie Logicielle - ISCOD*
