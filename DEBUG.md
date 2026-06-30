# Debug Guide — AI Chat Application

This project runs on **http://localhost:8082** (Docker) or locally with the `debug` Spring profile.

## Option 1: Debug in Cursor / VS Code (recommended)

1. Start MySQL:
   ```powershell
   cd "backend/Spring Boot Project"
   docker compose up -d mysql
   ```

2. Open **Run and Debug** (`Ctrl+Shift+D`).

3. Select **Debug AI Chat Application (Port 8082)** or **Debug AI Chat (Docker MySQL, Port 8082)**.

4. Press **F5** and set breakpoints in:
   - `ChatController.java`
   - `ChatService.java`
   - `AiChatService.java`
   - `KnowledgeBaseService.java`

5. Open **http://localhost:8082** and send a chat message to hit your breakpoints.

## Option 2: Maven with debug profile

```powershell
cd "backend/Spring Boot Project"
docker compose up -d mysql
mvn spring-boot:run -Dspring-boot.run.profiles=debug
```

## Option 3: Full Docker stack (production-like)

```powershell
cd "backend/Spring Boot Project"
mvn clean package docker:build
docker compose up -d --build
```

App: **http://localhost:8082**

## Debug configuration files

| File | Purpose |
|------|---------|
| `.vscode/launch.json` | Java debugger configs for port 8082 |
| `.vscode/tasks.json` | Start MySQL Docker task |
| `application-debug.properties` | Debug logging + port 8082 + local MySQL credentials |

## Verify chat API

```powershell
curl -X POST http://localhost:8082/api/chat `
  -H "Content-Type: application/json" `
  -d '{"message":"What is the tech stack?","sessionId":"test-session"}'
```
