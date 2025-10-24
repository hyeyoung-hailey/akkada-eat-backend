#!/bin/bash

# PostgreSQL 데이터베이스와 애플리케이션을 Docker로 실행하는 스크립트

echo "🚀 Akkda Eat 애플리케이션을 Docker로 실행합니다..."

# Docker Compose로 서비스 시작
docker-compose up --build

echo "✅ 애플리케이션이 실행되었습니다!"
echo "📱 애플리케이션: http://localhost:8080"
echo "📊 Swagger UI: http://localhost:8080/swagger-ui.html"
echo "🗄️ PostgreSQL: localhost:5432"
echo "🔴 Redis: localhost:6379"
