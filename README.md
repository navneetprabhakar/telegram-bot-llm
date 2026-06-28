# Telegram Bot LLM

A Spring Boot Telegram bot integrated with Spring AI (OpenAI) for conversational chat, with a human-in-the-loop code generation workflow.

## Overview

This bot connects a Telegram chat to an OpenAI chat model through Spring AI. It keeps a bounded conversation history for context and exposes a `writeCode` tool to the model. When the model proposes writing a file, the bot does **not** touch disk — it records a proposal and waits for the user to explicitly approve or reject it via Telegram commands.

## Features

- **Conversational AI** — chat backed by Spring AI and OpenAI
- **Telegram integration** — real-time messaging using the Telegram Bots Spring Boot starter (long polling)
- **Bounded chat memory** — `BoundedInMemoryChatMemory` retains a configurable number of recent messages per conversation
- **Code generation tool** — the model can call a `writeCode` tool to propose file changes
- **Human-in-the-loop approval** — proposals are reviewed in chat and only applied after the user runs `/approve <id>`; `/reject <id>` discards them
- **Message chunking** — long responses are split to fit Telegram's message size limit
- **Logging** — SLF4J logging for chat and tool activity

## Tech Stack

- Java 21
- Spring Boot 3.3.2 (Web, Actuator)
- Spring AI (OpenAI starter), BOM `1.0.0-M1`
- Telegram Bots Spring Boot starter 6.9.7.1
- Maven (wrapper included)

## Getting Started

### Prerequisites

- Java 21
- Maven 3.6+ (or the included `./mvnw` wrapper)
- A Telegram bot token (from [@BotFather](https://t.me/BotFather))
- An OpenAI API key

### Build

```bash
./mvnw clean install
```

### Run

```bash
./mvnw spring-boot:run
```

The bot starts and begins polling Telegram for updates.

## Configuration

Configuration lives in `src/main/resources/application.properties` and reads from environment variables. Set the following (use your own values):

```bash
export TELEGRAM_BOT_USERNAME=<your-bot-username>
export TELEGRAM_BOT_TOKEN=<your-telegram-bot-token>
export OPENAI_API_KEY=<your-openai-api-key>
```

Key configuration properties:

| Property | Description |
|----------|-------------|
| `telegram.bot.username` | Telegram bot username (`TELEGRAM_BOT_USERNAME`) |
| `telegram.bot.token` | Telegram bot token (`TELEGRAM_BOT_TOKEN`) |
| `spring.ai.openai.api-key` | OpenAI API key (`OPENAI_API_KEY`) |
| `spring.ai.openai.chat.options.model` | OpenAI chat model id |

## Usage

Send the bot a message to chat normally. When the model proposes writing code, the bot replies with a proposal containing the file path, the code, and a proposal ID. The file is written only after you confirm:

- `/approve <id>` — apply the proposed file change
- `/reject <id>` — discard the proposal

## Project Structure

```
src/main/java/com/example/telegrambotllm/
├── TelegramBotLlmApplication.java   # Entry point
├── config/
│   ├── AppConfig.java               # ChatClient and memory configuration
│   ├── BotConfig.java               # Telegram bot registration
│   └── CodeGenerationTools.java     # writeCode tool definition
├── memory/
│   └── BoundedInMemoryChatMemory.java
├── service/
│   ├── LlmService.java              # AI interaction and context
│   ├── TelegramBotService.java      # Telegram updates and commands
│   └── ProposalService.java         # Pending code-change proposals
└── tools/
    ├── WriteCodeRequest.java
    └── WriteCodeResponse.java
```

## Note

This bot can write to the file system once a proposal is approved. Run it only in a trusted environment, and keep credentials out of source control.
