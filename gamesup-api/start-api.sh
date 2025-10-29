#!/bin/bash

# Script de démarrage GamesUP API avec H2 pour démo
# Pour l'évaluation: utilise H2 en mémoire au lieu de MySQL

echo "🚀 Démarrage GamesUP API..."
echo "📝 Mode: H2 In-Memory Database (pas besoin de MySQL)"

# Configuration H2
export SPRING_PROFILES_ACTIVE=dev
export SPRING_DATASOURCE_URL="jdbc:h2:mem:gamesup;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL"
export SPRING_DATASOURCE_USERNAME=sa
export SPRING_DATASOURCE_PASSWORD=
export SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.h2.Driver
export SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop
export SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.H2Dialect

# JWT
export JWT_SECRET="gamesup-demo-secret-key-for-evaluation"

# Python API
export PYTHON_API_URL="http://localhost:8000"

echo "✅ Configuration:"
echo "   - Database: H2 (in-memory)"
echo "   - Port: 8080"
echo "   - JWT: Configured"
echo ""

mvn spring-boot:run
