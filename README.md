# E-Commerce Recommendation Engine

A multi-module Spring Boot application that provides product recommendation capabilities for an e-commerce platform. The system combines collaborative filtering (powered by Apache Spark MLlib) and content-based filtering (powered by vector embeddings via Ollama) to deliver personalized product suggestions.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Modules](#modules)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)

---

## Overview

The system exposes a REST API for an e-commerce backend with the following core features:

- User account management with JWT-based authentication (Spring Security + OAuth2 Resource Server)
- Product catalog management with scoring for best sellers and hot-sale items
- Shopping cart and checkout flows
- Promotion management with non-overlapping validity constraints enforced at the database level
- Collaborative filtering recommendations computed by a Spark ALS job and stored in PostgreSQL
- Semantic/content-based search using pgvector and Ollama embedding models
- Batch data ingestion via Spring Batch

---

## Architecture

The project follows a modular monorepo layout. Each domain module inside `web-server` is structured with distinct layers: `domain`, `application`, `infrastructure`, and `presentation`.

The recommendation pipeline works in two stages:

**Collaborative Filtering (Spark ALS)**

1. Purchase history is denormalized into a materialized view (`flattened_bought_items`).
2. A Spark job (submitted via the Spark REST API) runs the ALS algorithm and writes predictions to `temp_recommendations`.
3. A stored procedure (`populate_recommendations`) maps surrogate IDs back to natural IDs and populates the `recommendations` table.

**Content-Based / Semantic Search**

- Product descriptions are embedded using an Ollama model (`embeddinggemma:300m`, dimension 768).
- Embeddings are stored in PostgreSQL via the pgvector extension.
- Spring AI's `PgVectorStore` is used for similarity search at query time.

**Product Scoring Pipelines**

- Hot-sale score: derived from active promotion value and urgency (time remaining).
- Best-seller score: derived from `selling_count` relative to product age.

---

## Modules

| Module | Description |
|---|---|
| `web-server` | Main Spring Boot REST API. Handles all business domains and exposes HTTP endpoints. |
| `collaborative-recommender` | Standalone Spark application (fat JAR). Reads from PostgreSQL, runs ALS, and writes predictions back. |
| `common-models` | Shared Java models and utilities used by both `web-server` and `collaborative-recommender`. |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0, Spring Security, Spring Batch, Spring AI, Spring HATEOAS |
| Database | PostgreSQL 17 with pgvector extension |
| Recommendation Engine | Apache Spark 4.1 (MLlib ALS), Scala 2.13 |
| Embedding / AI | Ollama (local LLM runtime) |
| ORM / Query | Spring Data JPA (Hibernate 7), QueryDSL |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven (multi-module), Maven Shade Plugin |
| Containerization | Docker, Docker Compose |

---

## Prerequisites

- Docker and Docker Compose
- Java 21 and Maven (only needed for local development outside Docker)

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd e-commerce-recommendation-engine
```

### 2. Configure environment variables

Copy the example file and edit values as needed:

```bash
cp .env.example .env
```

See the [Configuration](#configuration) section for a description of each variable.

### 3. Build the Spark JAR

The `collaborative-recommender` module must be built and placed in the `libs/` directory before starting Docker Compose, as it is mounted into the Spark containers.

```bash
mvn package -DskipTests -pl collaborative-recommender -am
```

The root POM's `copy-spark-jar` execution copies the shaded JAR to `libs/recommendations-service.jar` during the `verify` phase. Alternatively run:

```bash
mvn verify -DskipTests
```

### 4. Start all services

```bash
docker compose up -d
```

This starts the following containers:

| Container | Description | Port |
|---|---|---|
| `postgres` | PostgreSQL 17 with pgvector | 5432 |
| `ollama` | Ollama LLM runtime | 11434 |
| `ollama-setup` | One-shot container that pulls the embedding model | - |
| `spark-master` | Spark Master node | 7077, 8080, 6066 |
| `spark-worker` | Spark Worker node (1 core, 1 GB RAM) | 8081 |
| `web-server` | Spring Boot REST API | 80 |

The `web-server` waits for `postgres` and `ollama` to be healthy before starting.

### 5. Database initialization

The `postgres/init/` directory is mounted as the PostgreSQL init directory. On first startup, the following scripts run in order:

| File | Purpose |
|---|---|
| `01_schema.sql` | Creates all main tables, extensions (vector, btree_gist), and indexes |
| `02_seed.sql` | Seeds initial data |
| `03_pipeline.sql` | Creates materialized views, unlogged tables, and stored procedures for recommendation pipelines |

---

## Configuration

All configuration is supplied via the `.env` file at the project root.

| Variable | Description | Example |
|---|---|---|
| `DATABASE` | PostgreSQL database name | `e_commerce` |
| `DB_URL` | JDBC connection URL (used by web-server) | `jdbc:postgresql://postgres:5432/e_commerce` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | `root` |
| `DB_DRIVER` | JDBC driver class | `org.postgresql.Driver` |
| `OLLAMA_URL` | Ollama service URL | `http://ollama:11434` |
| `OLLAMA_MODEL` | Embedding model name to pull and use | `embeddinggemma:300m` |
| `MODEL_DIMENSION` | Dimension of the embedding model output | `768` |
| `TOKEN_SECRET` | HMAC secret for signing JWTs | (hex string, min 256-bit) |
| `TOKEN_EXPIRY` | JWT validity period in hours | `24` |
| `SPARK_HOST` | Spark Master hostname | `spark-master` |
| `JOB_PATH` | Path to the Spark fat JAR inside the container | `file:/app/libs/recommendations-service.jar` |
| `JOB_MAIN` | Main class of the Spark job | `com.uit.collaborative_recommender.main` |

---

## API Documentation

Once the application is running, the Swagger UI is available at:

```
http://localhost/swagger-ui.html
```

The OpenAPI JSON spec is available at:

```
http://localhost/v3/api-docs
```

---

## Paper

Dự án được phát triển cho mục đích học thuật tại **Trường Đại học Công nghệ Thông tin - ĐHQG TP.HCM (UIT)**.