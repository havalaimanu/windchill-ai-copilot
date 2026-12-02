# Windchill AI Copilot

## 1. Project Overview

Windchill AI Copilot is an AI-powered assistant designed to help users interact with engineering documents using natural language.

The application uses Retrieval-Augmented Generation (RAG) to retrieve relevant information from uploaded PDF documents and generate answers using an AI language model.

The initial version works with sample engineering documents. Windchill PLM integration is planned for a future phase.

## 2. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot | Backend application framework |
| Spring AI | AI and RAG integration |
| Groq | Large Language Model (LLM) |
| PostgreSQL | Relational database |
| pgvector | Vector storage and similarity search |
| HTML, CSS, JavaScript | Frontend |
| Thymeleaf | Server-side page rendering |
| Maven | Build and dependency management |

## 3. Main Features

- **AI Assistant:** Ask questions about engineering documents using natural language.
- **PDF Upload:** Upload PDF documents through the application.
- **Document Processing:** Extract text from uploaded PDF documents.
- **Text Chunking:** Split extracted text into smaller chunks for retrieval.
- **Embeddings:** Convert document chunks into vector representations.
- **Semantic Search:** Retrieve relevant document content using vector similarity search.
- **AI Answers:** Generate answers using Groq and retrieved document content.
- **Source Citations:** Display document references with AI-generated answers.
- **Chat History:** Store and retrieve previous conversations.
- **Recent Chats:** View and continue previous conversations.
- **Documents Section:** Access the document upload interface.

## 4. Project Structure

```text
windchill-copilot
│
├── pom.xml
├── mvnw
├── mvnw.cmd
│
└── src
    ├── main
    │   ├── java
    │   │   └── com.windchill.copilot
    │   │       │
    │   │       ├── WindchillCopilotApplication.java
    │   │       │
    │   │       ├── controller
    │   │       │   ├── ChatController.java
    │   │       │   ├── DocumentController.java
    │   │       │   └── HomeController.java
    │   │       │
    │   │       ├── dto
    │   │       │   ├── ChatMessageResponse.java
    │   │       │   ├── ChatRequest.java
    │   │       │   ├── ChatResponse.java
    │   │       │   ├── ConversationResponse.java
    │   │       │   └── SourceCitation.java
    │   │       │
    │   │       ├── entity
    │   │       │   ├── ChatConversation.java
    │   │       │   └── ChatMessage.java
    │   │       │
    │   │       ├── repository
    │   │       │   ├── ChatConversationRepository.java
    │   │       │   └── ChatMessageRepository.java
    │   │       │
    │   │       └── services
    │   │           ├── ChatService.java
    │   │           └── DocumentService.java
    │   │
    │   └── resources
    │       ├── application.properties
    │       │
    │       ├── static
    │       │   ├── css
    │       │   │   └── style.css
    │       │   │
    │       │   └── js
    │       │       └── chat.js
    │       │
    │       └── templates
    │           └── index.html
    │
    └── test
        └── java
            └── com.windchill.copilot
                └── WindchillCopilotApplicationTests.java
```

## 5. RAG Architecture

The application follows a Retrieval-Augmented Generation workflow.

1. User uploads an engineering PDF document.
2. The backend extracts text from the PDF.
3. Extracted text is divided into smaller chunks.
4. Spring AI generates embeddings for the chunks.
5. Embeddings and document information are stored in PostgreSQL with pgvector.
6. User asks a question through the chat interface.
7. The application searches for relevant document chunks.
8. Retrieved information is passed to the Groq LLM.
9. Groq generates an answer based on the retrieved information.
10. The application displays the answer and available source citations.

## 6. Database

Database: PostgreSQL

Vector extension: pgvector

Database name used in the development environment:

```text
windchill_copilot
```

The database supports document-related data, vector search, and chat conversation storage.

## 7. How to Run the Application

### Prerequisites

- Java 21
- PostgreSQL
- pgvector extension (for vector search)
- Groq API key

### Step 1: Clone or download the project

Open the project folder in VS Code or Eclipse.

### Step 2: Configure application.properties

Update the database connection, Groq API key, and other required application settings.

Do not commit real API keys or database passwords to Git.

### Step 3: Build the project

Run this command from the project root:

```powershell
.\mvnw.cmd clean compile
```

### Step 4: Start the application

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 5: Open the application

Open your browser and visit:

```text
http://localhost:8080
```

## 8. Future Enhancements

- Integrate with Windchill PLM.
- Retrieve Windchill parts and product information.
- Search engineering documents stored in Windchill.
- Generate Windchill Vault storage reports.
- Retrieve document lifecycle and revision information.
- Implement document-level access control.
- Improve retrieval using hybrid keyword and vector search.

## 9. Project Goal

The goal is to build an AI-powered assistant that helps engineering and PLM users search, understand, and retrieve product-related information more efficiently.