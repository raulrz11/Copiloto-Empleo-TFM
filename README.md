# Copiloto de búsqueda de empleo

![CI](https://github.com/raulrz11/Copiloto-Empleo-TFM/actions/workflows/ci.yml/badge.svg)

Aplicación web que analiza ofertas de empleo frente a tu CV, lleva el seguimiento
de tus candidaturas y te prepara para la entrevista técnica.

Proyecto de fin de máster (desarrollo + IA). En construcción.

## Stack
Java 21 · Spring Boot 4 · Spring AI · Spring Security (JWT) · PostgreSQL + pgvector ·
Flyway · Docker · Angular · GitHub Actions

## Requisitos
- Java 21
- Node 24 y Angular CLI 22 (`npm install -g @angular/cli`)
- Docker Desktop
- Ollama con un modelo descargado (ver `application.yaml`)
  - `ollama pull hf.co/bartowski/Llama-3.2-3B-Instruct-GGUF:Q4_K_M` - para descargar el modelo de Hugging Face

## Arrancar en local
```bash
cp .env.example .env          # y rellena los valores
docker compose up -d          # base de datos
cd backend
./gradlew bootRun             # API en http://localhost:8080
cd ../frontend                # en otra terminal
npm install
ng serve                      # http://localhost:4200 (redirige /api al backend)
```

## Tests
```bash
cd backend
./gradlew test                # necesita Docker (Testcontainers)
```