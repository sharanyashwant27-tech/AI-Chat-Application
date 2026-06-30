# AI Chat Application

A full-stack application built with **Spring Boot 3**, **React**, **MySQL**, and **Docker**. The backend exposes a JSON configuration API, and the React frontend renders it in a dashboard component. Everything can be built with Maven and published locally using Docker.

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA |
| Database | MySQL 8.4 |
| Frontend | React 18, Vite 6 |
| Build | Maven, frontend-maven-plugin |
| Containerization | Docker, Docker Compose, Fabric8 docker-maven-plugin |

## Project Structure

```
AI-Chat-Application/
├── frontend/                          # React app (Vite)
│   ├── public/chat-config.json        # Static JSON config (dev)
│   └── src/
│       ├── components/ChatDashboard.jsx
│       └── App.jsx
├── backend/Spring Boot Project/       # Spring Boot backend
│   ├── pom.xml                        # Maven build + Docker plugin
│   ├── Dockerfile                     # Multi-stage Docker build
│   ├── docker-compose.yml             # MySQL + app stack
│   └── src/main/
│       ├── java/com/aichat/application/
│       │   ├── controller/ConfigController.java
│       │   └── config/WebConfig.java
│       └── resources/
│           ├── application.properties
│           └── data/chat-config.json  # JSON served by API
└── .vscode/                           # Run & Debug configs
```

## How It Works

1. **JSON config** lives in `backend/.../resources/data/chat-config.json`.
2. **Spring Boot** serves it at `GET /api/config`.
3. **React** (`ChatDashboard` component) fetches that endpoint and displays app name, version, features, and theme.
4. During `mvn package`, the frontend is built and copied into the Spring Boot JAR under `static/`.
5. **Docker** packages the JAR and runs it alongside MySQL.

```
Browser  →  http://localhost:8082
              ├── /              → React UI (from static/)
              └── /api/config    → JSON from Spring Boot
                                        ↓
                                   MySQL (port 3306)
```

## Prerequisites

- **Java 17+** (JDK installed, `JAVA_HOME` set correctly)
- **Maven 3.9+**
- **Node.js 20+** (optional for standalone frontend dev; Maven can install Node automatically)
- **Docker Desktop** (for containerized deployment)

### JAVA_HOME

Maven requires `JAVA_HOME` to point to a valid JDK folder. Example:

```powershell
# Windows — set permanently (User environment variable)
JAVA_HOME=C:\Program Files\Java\jdk-25.0.3
```

Verify:

```powershell
java -version
mvn -version
```

## Quick Start (Docker)

The fastest way to run the full stack on **http://localhost:8082**:

```powershell
cd "backend/Spring Boot Project"
mvn clean package docker:build
docker compose up -d
```

| Service | URL / Port |
|---------|------------|
| App (React + API) | http://localhost:8082 |
| API config endpoint | http://localhost:8082/api/config |
| MySQL | localhost:3306 |

Stop the stack:

```powershell
docker compose down
```

## Local Development

### Backend only

```powershell
cd "backend/Spring Boot Project"

# Start MySQL first (via Docker)
docker compose up -d mysql

# Run Spring Boot (default port 8080)
$env:DB_PASSWORD="root"
mvn spring-boot:run
```

### Frontend only

```powershell
cd frontend
npm install
npm run dev
```

The Vite dev server runs on **http://localhost:5173** and proxies `/api` requests to `http://localhost:8080`.

### Full build (frontend + backend)

```powershell
cd "backend/Spring Boot Project"
mvn clean package
```

This will:

1. Install Node/npm via `frontend-maven-plugin`
2. Run `npm install` and `npm run build` in `frontend/`
3. Copy the React build into `target/classes/static/`
4. Package the Spring Boot JAR

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:mysql://localhost:3306/ai_chat_application` | MySQL connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `SERVER_PORT` | `8080` | Application port |

In Docker Compose, these are set automatically for the `app` service.

## API

### `GET /api/config`

Returns the application configuration from `chat-config.json`.

**Example response:**

```json
{
  "appName": "AI Chat Application",
  "version": "1.0.0",
  "description": "A full-stack chat platform powered by Spring Boot and React",
  "features": [
    "Real-time messaging",
    "User authentication",
    "Chat history",
    "AI-powered responses"
  ],
  "theme": {
    "primaryColor": "#4f46e5",
    "backgroundColor": "#f8fafc"
  },
  "status": "running"
}
```

## Docker Commands

```powershell
cd "backend/Spring Boot Project"

# Build image via Maven
mvn docker:build

# Build and start all services
docker compose up -d --build

# View logs
docker compose logs -f app

# Check running containers
docker compose ps
```

**Docker image:** `ai-chat-application:latest`

## Debugging in Cursor / VS Code

1. Start MySQL: run the **Start MySQL (Docker)** task.
2. Open **Run and Debug** (Ctrl+Shift+D).
3. Select **Debug AI Chat Application** and press F5.

## Running Tests

```powershell
cd "backend/Spring Boot Project"
mvn test
```

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `JAVA_HOME is not defined correctly` | Point `JAVA_HOME` to the actual JDK folder (e.g. `jdk-25.0.3`, not `jdk-25`) |
| Port already in use | Change the host port in `docker-compose.yml` (e.g. `8083:8080`) |
| MySQL connection refused | Run `docker compose up -d mysql` and wait for the health check |
| `mvn` fails from project root | Run Maven from `backend/Spring Boot Project` where `pom.xml` lives |

## License

This project is for educational and development purposes.
