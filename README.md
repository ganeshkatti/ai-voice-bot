# 🎙️ AI Voice Bot – Personal AI Assistant

An AI-powered English Voice Assistant developed using **Java, Spring Boot, Whisper, Ollama, Piper TTS, and MySQL**.

This application allows users to communicate with an AI assistant through voice or text, receive intelligent responses, and listen to AI-generated speech.

## 🚀 Features

- 🎤 Voice input using audio file upload.
- 📝 Speech-to-text conversion using Whisper.
- 🤖 AI response generation using Ollama.
- 🔊 Text-to-speech conversion using Piper TTS.
- 💬 Text-based AI conversation.
- 🗂️ Session-based conversation management.
- 📜 Voice and text conversation history.
- 🗑️ Delete individual conversations.
- 💾 Store conversation history in MySQL.
- 🌐 RESTful API integration using Spring Boot.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | REST API development |
| Spring Security | Security configuration |
| Spring Data JPA | Database operations |
| MySQL | Conversation storage |
| Whisper | Speech-to-Text |
| Ollama | Local AI response generation |
| Llama 3.2 (1B) | AI language model |
| Piper TTS | Text-to-Speech |
| Maven | Dependency management |
| Postman | API testing |
| IntelliJ IDEA | Development environment |

## 🏗️ Project Architecture

The application follows a layered architecture:

- Controller Layer – Handles REST API requests.
- Service Layer – Implements business logic.
- Repository Layer – Handles database operations.
- Entity Layer – Defines database entities.
- DTO Layer – Manages API request and response objects.
- Exception Layer – Handles application exceptions.
- Config Layer – Manages security and CORS configuration.

## 📂 Project Structure

```text
ai-voice-bot/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ganesh/ai_voice_bot/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── uploads/
├── .gitignore
├── HELP.md
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 🔗 REST API Endpoints

### 1. Message Bot APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/message/ask` | Send message and receive AI reply |
| GET | `/api/message/history/{sessionId}` | Get session conversation history |
| GET | `/api/message/history` | Get all message conversations |
| DELETE | `/api/message/delete/{id}` | Delete one conversation |
| DELETE | `/api/message/delete/session/{sessionId}` | Delete session history |

### 2. Voice Bot APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/voice/ask` | Upload audio and receive AI response |
| GET | `/api/voice/audio/{fileName}` | Play generated AI audio |
| GET | `/api/voice/history/{sessionId}` | Get voice conversation history |
| GET | `/api/voice/history` | Get all voice conversations |

## ⚙️ Prerequisites

Install the following before running the application:

1. Java 21 or later.
2. IntelliJ IDEA.
3. MySQL Server.
4. Ollama.
5. Whisper server.
6. Piper TTS.
7. Postman (for API testing).

## 🗄️ Database Configuration

Create a MySQL database:

```sql
CREATE DATABASE ai_voice_bot;
```

Configure your database credentials in `application.properties`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ai_voice_bot
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

## 🤖 AI Services Configuration

Configure the local AI services in `application.properties`.

```properties
voicebot.ollama.url=http://localhost:11434

voicebot.whisper.url=http://localhost:8081

voicebot.piper.executable=C:/piper/piper.exe

voicebot.piper.model=C:/piper/en_US-lessac-medium.onnx
```

Make sure all three AI services are installed and running before testing voice functionality.

## ▶️ Running the Application

1. Open the project in IntelliJ IDEA.
2. Configure Java 21.
3. Configure MySQL database credentials.
4. Configure Whisper, Ollama, and Piper.
5. Update the required local file paths.
6. Run the Spring Boot main application class.

Application URL:

`http://localhost:8080`

## 🔒 Security Notes

- Configure proper authentication and authorization before production deployment.
- Do not commit database passwords or API keys.
- Store sensitive configuration in environment variables.
- Restrict CORS origins to trusted frontend domains.
- Replace the development security configuration before production use.

## 👨‍💻 Developer

**Ganesh Katti**

Java Backend Developer

GitHub: https://github.com/ganeshkatti

---

⭐ If you find this project interesting, feel free to explore and learn from it.

**Project:** AI Voice Bot  
**Backend:** Java Spring Boot  
**AI:** Whisper + Ollama + Piper TTS  
**Database:** MySQL
