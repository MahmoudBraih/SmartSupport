# SmartSupport — Plateforme de Gestion des Tickets avec Agent IA

Plateforme full-stack de gestion des tickets de support client avec classification automatique par Intelligence Artificielle.

## Technologies

**Backend**
- Java / Spring Boot 3
- Spring Security + JWT
- Spring Data JPA + MySQL
- Maven

**Frontend**
- React 18 + Vite
- Tailwind CSS
- React Router v6
- Chart.js / Axios

## Prérequis

- Java 17+
- Node.js 18+
- MySQL 8+
- Maven 3.8+

## Installation

### 1. Base de données

```sql
CREATE DATABASE smartsupport;
```

### 2. Backend

```bash
cd backend
# Configurer src/main/resources/application.properties
mvn spring-boot:run
```

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

## Configuration

Modifier `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartsupport
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
jwt.secret=YOUR_JWT_SECRET
```

## Rôles

| Rôle  | Accès |
|-------|-------|
| CLIENT | Créer et suivre ses tickets |
| AGENT  | Gérer les tickets assignés |
| ADMIN  | Accès complet + gestion users |

## API Endpoints principaux

- `POST /api/auth/login` — Connexion
- `POST /api/auth/register` — Inscription
- `GET  /api/tickets` — Liste des tickets
- `POST /api/tickets` — Créer un ticket
- `POST /api/ai/ask` — Question à l'IA
- `POST /api/ai/classify` — Classifier un ticket
- `GET  /api/dashboard/stats` — Statistiques
