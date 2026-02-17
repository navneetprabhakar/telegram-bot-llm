# Telegram Bot LLM

A Spring Boot-based Telegram Bot integrated with Spring AI (OpenAI) for conversational capabilities, featuring bounded in-memory context and a human-in-the-loop code generation workflow.

## 🚀 Features

- **Conversational AI**: Powered by Spring AI and OpenAI (GPT-3.5/4) for intelligent interactions.
- **Telegram Integration**: Seamless real-time messaging using `TelegramLongPollingBot`.
- **Bounded Context Memory**: Efficiently manages conversation history, retaining the last 50 messages for context-aware responses.
- **Code Generation Tool**: 
    - AI-driven code proposal generation.
    - **Human-in-the-Loop Review**: Proposals require manual approval via Telegram commands (`/approve`, `/reject`).
- **User Experience**:
    - Automatic message chunking (handling 4096+ char responses).
    - Markdown support for code highlighting.
    - Welcome messages for new users.
- **Observability**: Comprehensive SLF4J logging for debugging and monitoring.

## 📋 Prerequisites

- Java 21
- Maven 3.6+
- Telegram Bot Token (from [@BotFather](https://t.me/BotFather))
- OpenAI API Key

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.x
- **AI Integration**: Spring AI (OpenAI Chat Client)
- **Messaging Platforms**: Telegram Bots Spring Boot Starter
- **Build Tool**: Maven
- **Java**: 21
- **Logging**: SLF4J with Logback

## ⚙️ Configuration

### Environment Variables

It is recommended to use environment variables for sensitive credentials:

```bash
# Telegram Configuration
export TELEGRAM_BOT_USERNAME=your_bot_username
export TELEGRAM_BOT_TOKEN=your_bot_token

# OpenAI Configuration
export OPENAI_API_KEY=your_openai_api_key
```

### Application Configuration File

Configure settings in `src/main/resources/application.properties`:

```properties
spring.application.name=telegram-bot-llm

# Telegram Bot Config
telegram.bot.username=${TELEGRAM_BOT_USERNAME}
telegram.bot.token=${TELEGRAM_BOT_TOKEN}

# Spring AI Config
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-3.5-turbo

# Logging
logging.level.org.springframework.ai=DEBUG
```

## 📦 Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd telegram-bot-llm
```

2. Install dependencies:
```bash
./mvnw clean install
```

3. Run the application:
```bash
./mvnw spring-boot:run
```

The bot will start and begin polling for updates.

## 🤖 AI & Tool Architecture

This application leverages Spring AI's function calling capabilities to give the LLM agency while maintaining user control.

### Memory Management
- **Implementation**: `BoundedInMemoryChatMemory`
- **Behavior**: Stores conversation history in a `ConcurrentHashMap`.
- **Limit**: Automatically trims history to the most recent 50 messages to manage token usage and memory.

### Code Generation Workflow
The bot includes a specialized tool `writeCode` that allows the AI to propose file changes.

1. **Proposal**: AI calls `writeCode` with `filePath`, `codeContent`, and `description`.
2. **Review**: The bot generates a **Proposal ID** and displays the code to the user on Telegram.
3. **Action**: The file is NOT written to disk until the user explicitly approves it.
   - **Approve**: User sends `/approve [ID]` -> File is written.
   - **Reject**: User sends `/reject [ID]` -> Proposal is discarded.

## 🏗️ Architecture

The application follows a clean service-oriented architecture:

```
com.example.telegrambotllm/
├── config/                  # Configuration classes
│   ├── AppConfig.java       # ChatClient and Memory configuration
│   ├── BotConfig.java       # Telegram Bot registration
│   └── CodeGenerationTools.java # Function definitions for LLM tools
├── memory/                  # Custom Memory implementations
│   └── BoundedInMemoryChatMemory.java # 50-message bounded memory
├── service/                 # Business logic
│   ├── LlmService.java      # Manages AI interaction & context
│   ├── TelegramBotService.java # Handles Telegram updates & commands
│   └── ProposalService.java # Manages pending code proposals
├── tools/                   # Tool Request/Response models
│   ├── WriteCodeRequest.java
│   └── WriteCodeResponse.java
└── TelegramBotLlmApplication.java # Main entry point
```

### Architecture Highlights

- **Separation of Concerns**: Telegram handling is decoupled from LLM logic.
- **Safety**: File operations are gated behind a Proposal/Approval service.
- **Extensibility**: New tools can be added to `CodeGenerationTools` and registered in `AppConfig`.

## 🧪 Testing

Run tests with:
```bash
./mvnw test
```

## 📝 License

This project is licensed under the MIT License.

## 👤 Author

Navneet Prabhakar

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

---

**Note**: This bot has file system access capabilities (via user approval). Ensure you run it in a trusted environment.
