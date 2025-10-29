#!/bin/bash

# Script de démarrage ML API (Python FastAPI)

echo "🚀 Démarrage ML Recommendation API..."
echo "📝 KNN Algorithm with 3051-dimension features"
echo ""

# Activate venv
cd "$(dirname "$0")"
source ../../venv/bin/activate

echo "✅ Configuration:"
echo "   - Port: 8000"
echo "   - Algorithm: KNN"
echo "   - Docs: http://localhost:8000/docs"
echo ""

uvicorn main:app --reload --port 8000
