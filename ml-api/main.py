"""
API de Recommandation de Jeux - FastAPI + KNN

Cette API fournit un système de recommandation basé sur l'algorithme K-Nearest Neighbors.
Elle communique avec l'API Spring Boot pour obtenir et fournir des recommandations personnalisées.

Endpoints :
- POST /recommend : Obtenir des recommandations pour un utilisateur
- POST /train-model : Entraîner le modèle KNN avec les données actuelles
- GET /health : Vérifier le statut de l'API
"""

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Optional
import numpy as np
import joblib
import os
from sklearn.neighbors import NearestNeighbors
from sklearn.preprocessing import StandardScaler
import pandas as pd
from datetime import datetime
import logging

# Configuration du logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(
    title="GamesUP Recommendation API",
    description="Système de recommandation de jeux basé sur KNN",
    version="1.0.0"
)

# Chemins des modèles
MODEL_DIR = "models"
os.makedirs(MODEL_DIR, exist_ok=True)
KNN_MODEL_PATH = os.path.join(MODEL_DIR, "knn_model.pkl")
SCALER_PATH = os.path.join(MODEL_DIR, "scaler.pkl")
USER_DATA_PATH = os.path.join(MODEL_DIR, "user_data.pkl")

# ==================== MODÈLES DE DONNÉES ====================

class UserData(BaseModel):
    """Données d'un utilisateur pour le calcul de recommandations."""
    user_id: int
    purchase_history: List[int] = []  # Liste des IDs de jeux achetés
    review_ratings: Dict[int, int] = {}  # {game_id: rating (1-5)}
    wishlist_games: List[int] = []  # Liste des IDs dans la wishlist
    preferred_categories: List[int] = []  # Catégories préférées
    average_price_range: Optional[float] = None  # Prix moyen des achats

class RecommendationRequest(BaseModel):
    """Requête de recommandation."""
    user_data: UserData
    k_neighbors: int = 5  # Nombre de voisins à considérer
    n_recommendations: int = 10  # Nombre de recommandations à retourner

class RecommendationResponse(BaseModel):
    """Réponse contenant les recommandations."""
    user_id: int
    recommended_game_ids: List[int]
    confidence_scores: List[float]
    neighbors_used: int
    timestamp: str

class TrainingData(BaseModel):
    """Données pour l'entraînement du modèle."""
    users: List[UserData]

class TrainingResponse(BaseModel):
    """Réponse après entraînement du modèle."""
    status: str
    num_users: int
    num_features: int
    training_timestamp: str

# ==================== FEATURE ENGINEERING ====================

class FeatureEngineer:
    """Classe pour transformer les données utilisateur en vecteurs de features."""

    def __init__(self, num_games: int = 1000):
        """
        Initialise le feature engineer.

        Args:
            num_games: Nombre total de jeux dans le catalogue (pour vectorisation)
        """
        self.num_games = num_games

    def build_feature_vector(self, user_data: UserData) -> np.ndarray:
        """
        Construit un vecteur de features pour un utilisateur.

        Features :
        - Vecteur one-hot des jeux achetés (binaire 0/1)
        - Vecteur des notes données (0 si pas noté, 1-5 sinon)
        - Vecteur one-hot de la wishlist
        - Vecteur one-hot des catégories préférées
        - Prix moyen normalisé

        Args:
            user_data: Données de l'utilisateur

        Returns:
            Vecteur numpy de features
        """
        features = []

        # 1. Vecteur binaire des achats (1000 features)
        purchase_vector = np.zeros(self.num_games)
        for game_id in user_data.purchase_history:
            if game_id < self.num_games:
                purchase_vector[game_id] = 1
        features.extend(purchase_vector)

        # 2. Vecteur des notes (1000 features, 0-5)
        rating_vector = np.zeros(self.num_games)
        for game_id, rating in user_data.review_ratings.items():
            if game_id < self.num_games:
                rating_vector[game_id] = rating
        features.extend(rating_vector)

        # 3. Vecteur binaire de la wishlist (1000 features)
        wishlist_vector = np.zeros(self.num_games)
        for game_id in user_data.wishlist_games:
            if game_id < self.num_games:
                wishlist_vector[game_id] = 1
        features.extend(wishlist_vector)

        # 4. Vecteur binaire des catégories (50 catégories max)
        category_vector = np.zeros(50)
        for cat_id in user_data.preferred_categories:
            if cat_id < 50:
                category_vector[cat_id] = 1
        features.extend(category_vector)

        # 5. Prix moyen normalisé (1 feature)
        avg_price = user_data.average_price_range if user_data.average_price_range else 0.0
        features.append(avg_price / 100.0)  # Normalisation approximative

        return np.array(features)

    def get_feature_dimension(self) -> int:
        """Retourne la dimension du vecteur de features."""
        return self.num_games * 3 + 50 + 1  # purchases + ratings + wishlist + categories + price

# ==================== MODÈLE KNN ====================

class KNNRecommender:
    """Classe encapsulant le modèle KNN et la logique de recommandation."""

    def __init__(self, k: int = 5):
        """
        Initialise le recommender.

        Args:
            k: Nombre de voisins à considérer
        """
        self.k = k
        self.model = None
        self.scaler = StandardScaler()
        self.user_data_db = []  # Base de données des utilisateurs
        self.feature_engineer = FeatureEngineer()

    def train(self, users_data: List[UserData]) -> None:
        """
        Entraîne le modèle KNN avec les données utilisateurs.

        Args:
            users_data: Liste des données utilisateurs
        """
        if len(users_data) < self.k:
            raise ValueError(f"Pas assez de données : {len(users_data)} utilisateurs, minimum {self.k}")

        # Construire la matrice de features
        X = np.array([
            self.feature_engineer.build_feature_vector(user)
            for user in users_data
        ])

        # Normalisation (important pour la distance euclidienne/cosinus)
        X_scaled = self.scaler.fit_transform(X)

        # Entraîner KNN avec distance cosinus (mieux pour features sparse)
        self.model = NearestNeighbors(
            n_neighbors=self.k,
            metric='cosine',
            algorithm='brute'  # Plus lent mais plus précis
        )
        self.model.fit(X_scaled)

        # Sauvegarder les données utilisateurs
        self.user_data_db = users_data

        logger.info(f"Modèle entraîné avec {len(users_data)} utilisateurs, {X.shape[1]} features")

    def recommend(self, user_data: UserData, n_recommendations: int = 10) -> tuple:
        """
        Génère des recommandations pour un utilisateur.

        Args:
            user_data: Données de l'utilisateur
            n_recommendations: Nombre de recommandations à retourner

        Returns:
            Tuple (recommended_game_ids, confidence_scores)
        """
        if self.model is None:
            raise ValueError("Le modèle n'est pas entraîné")

        # Construire le vecteur de features de l'utilisateur
        user_vector = self.feature_engineer.build_feature_vector(user_data)
        user_vector_scaled = self.scaler.transform([user_vector])

        # Trouver les K voisins les plus proches
        distances, indices = self.model.kneighbors(user_vector_scaled, n_neighbors=self.k)

        logger.info(f"Voisins trouvés pour user {user_data.user_id}: indices={indices[0]}, distances={distances[0]}")

        # Agréger les jeux appréciés par les voisins
        recommended_games = self._aggregate_neighbor_games(indices[0], user_data)

        # Retourner top N
        top_recommendations = recommended_games[:n_recommendations]
        # Calculer les scores de confiance (inverse de la distance)
        confidence_scores = [1.0 / (1.0 + dist) for dist in distances[0]]

        return top_recommendations, confidence_scores

    def _aggregate_neighbor_games(self, neighbor_indices: np.ndarray, user_data: UserData) -> List[int]:
        """
        Agrège les jeux des voisins pour générer les recommandations.

        Stratégie :
        1. Collecter tous les jeux achetés/notés positivement par les voisins
        2. Pondérer par la note (si disponible)
        3. Filtrer les jeux déjà possédés par l'utilisateur
        4. Trier par score de popularité parmi les voisins

        Args:
            neighbor_indices: Indices des voisins dans user_data_db
            user_data: Données de l'utilisateur cible

        Returns:
            Liste triée des game_ids recommandés
        """
        # Jeux déjà possédés (à exclure)
        owned_games = set(user_data.purchase_history)

        # Compteur de popularité des jeux parmi les voisins
        game_scores = {}

        for idx in neighbor_indices:
            neighbor = self.user_data_db[idx]

            # Ajouter les jeux achetés (score +1)
            for game_id in neighbor.purchase_history:
                if game_id not in owned_games:
                    game_scores[game_id] = game_scores.get(game_id, 0) + 1

            # Ajouter les jeux bien notés (score = rating)
            for game_id, rating in neighbor.review_ratings.items():
                if game_id not in owned_games and rating >= 4:
                    game_scores[game_id] = game_scores.get(game_id, 0) + rating / 5.0

            # Ajouter les jeux de la wishlist (score +0.5)
            for game_id in neighbor.wishlist_games:
                if game_id not in owned_games:
                    game_scores[game_id] = game_scores.get(game_id, 0) + 0.5

        # Trier par score décroissant
        sorted_games = sorted(game_scores.items(), key=lambda x: x[1], reverse=True)

        return [game_id for game_id, score in sorted_games]

    def save(self, model_path: str, scaler_path: str, data_path: str) -> None:
        """Sauvegarde le modèle et les données."""
        joblib.dump(self.model, model_path)
        joblib.dump(self.scaler, scaler_path)
        joblib.dump(self.user_data_db, data_path)
        logger.info(f"Modèle sauvegardé : {model_path}")

    def load(self, model_path: str, scaler_path: str, data_path: str) -> None:
        """Charge le modèle et les données."""
        self.model = joblib.load(model_path)
        self.scaler = joblib.load(scaler_path)
        self.user_data_db = joblib.load(data_path)
        logger.info(f"Modèle chargé : {model_path}")

# ==================== API ENDPOINTS ====================

# Instance globale du recommender
recommender = KNNRecommender(k=5)

# Charger le modèle au démarrage si disponible
if os.path.exists(KNN_MODEL_PATH):
    try:
        recommender.load(KNN_MODEL_PATH, SCALER_PATH, USER_DATA_PATH)
        logger.info("Modèle pré-entraîné chargé avec succès")
    except Exception as e:
        logger.warning(f"Impossible de charger le modèle : {e}")

@app.get("/health")
def health_check():
    """Endpoint de santé pour vérifier le statut de l'API."""
    model_trained = recommender.model is not None
    return {
        "status": "healthy",
        "model_trained": model_trained,
        "num_users": len(recommender.user_data_db) if model_trained else 0,
        "timestamp": datetime.utcnow().isoformat()
    }

@app.post("/recommend", response_model=RecommendationResponse)
def get_recommendations(request: RecommendationRequest):
    """
    Génère des recommandations personnalisées pour un utilisateur.

    Args:
        request: Requête contenant les données utilisateur et paramètres

    Returns:
        Recommandations avec scores de confiance

    Raises:
        HTTPException: Si le modèle n'est pas entraîné ou erreur de calcul
    """
    try:
        if recommender.model is None:
            raise HTTPException(
                status_code=503,
                detail="Le modèle n'est pas entraîné. Appelez /train-model d'abord."
            )

        # Générer les recommandations
        recommended_games, confidence_scores = recommender.recommend(
            request.user_data,
            request.n_recommendations
        )

        return RecommendationResponse(
            user_id=request.user_data.user_id,
            recommended_game_ids=recommended_games,
            confidence_scores=confidence_scores,
            neighbors_used=request.k_neighbors,
            timestamp=datetime.utcnow().isoformat()
        )

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"Erreur lors de la génération de recommandations : {e}")
        raise HTTPException(status_code=500, detail="Erreur interne du serveur")

@app.post("/train-model", response_model=TrainingResponse)
def train_model(training_data: TrainingData):
    """
    Entraîne le modèle KNN avec les données fournies.

    Cette endpoint doit être appelée par l'API Spring Boot avec
    les données de tous les utilisateurs.

    Args:
        training_data: Données d'entraînement contenant tous les utilisateurs

    Returns:
        Statut de l'entraînement

    Raises:
        HTTPException: Si les données sont insuffisantes ou invalides
    """
    try:
        if len(training_data.users) < 5:
            raise HTTPException(
                status_code=400,
                detail=f"Données insuffisantes : {len(training_data.users)} utilisateurs (minimum 5)"
            )

        # Entraîner le modèle
        recommender.train(training_data.users)

        # Sauvegarder le modèle
        recommender.save(KNN_MODEL_PATH, SCALER_PATH, USER_DATA_PATH)

        return TrainingResponse(
            status="success",
            num_users=len(training_data.users),
            num_features=recommender.feature_engineer.get_feature_dimension(),
            training_timestamp=datetime.utcnow().isoformat()
        )

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"Erreur lors de l'entraînement : {e}")
        raise HTTPException(status_code=500, detail="Erreur interne du serveur")

@app.get("/")
def root():
    """Endpoint racine avec informations sur l'API."""
    return {
        "name": "GamesUP Recommendation API",
        "version": "1.0.0",
        "description": "Système de recommandation basé sur K-Nearest Neighbors",
        "endpoints": {
            "/health": "Vérifier le statut de l'API",
            "/recommend": "Obtenir des recommandations (POST)",
            "/train-model": "Entraîner le modèle (POST)",
            "/docs": "Documentation interactive Swagger"
        }
    }

# Point d'entrée pour exécution
if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
