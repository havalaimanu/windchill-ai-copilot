
window.conversationId = null;

// Show chat page
function showChat() {
    document.getElementById("chatView").classList.remove("hidden");
    document.getElementById("documentsView").classList.add("hidden");
}

// Show documents page
function showDocuments() {
    document.getElementById("chatView").classList.add("hidden");
    document.getElementById("documentsView").classList.remove("hidden");
}

// Load recent conversations from backend
async function loadRecentChats() {

    const recentChats = document.getElementById("recentChats");

    try {
        const response = await fetch("/api/chat/conversations");

        if (!response.ok) {
            throw new Error("Unable to load recent conversations");
        }

        const conversations = await response.json();

        recentChats.innerHTML = "";

        if (!conversations || conversations.length === 0) {
            const emptyMessage = document.createElement("p");
            emptyMessage.innerText = "No recent chats";
            emptyMessage.style.fontSize = "13px";
            emptyMessage.style.color = "#cbd5e1";

            recentChats.appendChild(emptyMessage);
            return;
        }

        conversations.forEach(conversation => {

            const chatButton = document.createElement("button");

            chatButton.className = "recent-chat-item";
            chatButton.innerText = conversation.title || "New Chat";
            chatButton.title = conversation.title || "New Chat";

            chatButton.dataset.conversationId = conversation.id;

            if (window.conversationId === conversation.id) {
                chatButton.classList.add("active");
            }

            chatButton.addEventListener("click", function () {
                loadConversation(conversation.id);
            });

            recentChats.appendChild(chatButton);
        });

    } catch (error) {
        console.error("Recent chats error:", error);

        recentChats.innerText = "Unable to load recent chats";
    }
}

// Load selected conversation and its messages
async function loadConversation(conversationId) {

    try {
        const response = await fetch(
            "/api/chat/" + encodeURIComponent(conversationId)
        );

        if (!response.ok) {
            throw new Error("Unable to load conversation");
        }

        const messages = await response.json();

        // Set the selected conversation ID
        window.conversationId = conversationId;

        const chatBox = document.getElementById("chatBox");

        // Clear current messages
        chatBox.innerHTML = "";

        // Display previous messages
        messages.forEach(message => {

            const sender =
                message.role.toUpperCase() === "USER" ? "user" : "ai";

            addMessage(message.content, sender);
        });

        if (messages.length === 0) {
            addMessage(
                "This conversation has no messages yet.",
                "ai"
            );
        }

        showChat();

        // Highlight selected conversation
        loadRecentChats();

    } catch (error) {
        console.error("Load conversation error:", error);
        alert("Unable to load this conversation: " + error.message);
    }
}

// Ask AI
async function askAI() {

    const questionInput = document.getElementById("question");
    const sendButton = document.getElementById("sendButton");
    const chatBox = document.getElementById("chatBox");

    const question = questionInput.value.trim();

    if (!question) {
        alert("Please enter a question.");
        return;
    }

    addMessage(question, "user");

    questionInput.value = "";
    sendButton.disabled = true;
    sendButton.innerText = "Thinking...";

    const loading = document.createElement("div");
    loading.className = "typing";
    loading.innerText = "AI is thinking...";

    chatBox.appendChild(loading);
    chatBox.scrollTop = chatBox.scrollHeight;

    try {

        const response = await fetch("/api/chat", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                conversationId: window.conversationId,
                question: question
            })
        });

        if (!response.ok) {
            throw new Error("Server error: " + response.status);
        }

        const responseBody = await response.json();

        window.conversationId = responseBody.conversationId;

        loading.remove();

        addMessage(
            responseBody.answer,
            "ai",
            responseBody.sources
        );

        // Refresh sidebar after every successful question
        await loadRecentChats();

    } catch (error) {

        loading.remove();

        addMessage("Error: " + error.message, "ai");

    } finally {

        sendButton.disabled = false;
        sendButton.innerText = "Send";
        questionInput.focus();

    }
}

// Add chat message
function addMessage(message, sender, sources = []) {

    const chatBox = document.getElementById("chatBox");

    const messageDiv = document.createElement("div");

    messageDiv.className = "message " +
        (sender === "user" ? "user-message" : "ai-message");

    const contentDiv = document.createElement("div");
    contentDiv.className = "message-content";
    contentDiv.innerText = message || "";

    messageDiv.appendChild(contentDiv);

    if (sender === "ai" && sources && sources.length > 0) {

        const sourcesDiv = document.createElement("div");
        sourcesDiv.className = "sources";

        const heading = document.createElement("strong");
        heading.innerText = "PDF Sources:";

        sourcesDiv.appendChild(heading);

        sources.forEach(source => {

            const sourceItem = document.createElement("div");

            sourceItem.className = "source-item";

            sourceItem.innerText =
                source.fileName + " - Page: " + source.pageNumber;

            sourcesDiv.appendChild(sourceItem);

        });

        contentDiv.appendChild(sourcesDiv);
    }

    chatBox.appendChild(messageDiv);

    chatBox.scrollTop = chatBox.scrollHeight;
}

// Start new chat
function newChat() {

    // Clear only the currently selected conversation
    // Do not delete anything from PostgreSQL
    window.conversationId = null;

    const chatBox = document.getElementById("chatBox");

    chatBox.innerHTML = "";

    addMessage(
        "Hello! I am your Windchill AI Copilot. Ask me anything about your uploaded documents.",
        "ai"
    );

    showChat();

    // Remove active selection from previous chat
    loadRecentChats();
}

// Upload PDF document
async function uploadDocument() {

    const fileInput = document.getElementById("pdfFile");
    const uploadButton = document.getElementById("uploadButton");
    const status = document.getElementById("uploadStatus");

    const file = fileInput.files[0];

    if (!file) {
        status.innerText = "Please select a PDF file.";
        return;
    }

    if (
        file.type !== "application/pdf" &&
        !file.name.toLowerCase().endsWith(".pdf")
    ) {
        status.innerText = "Only PDF files are allowed.";
        return;
    }

    const formData = new FormData();

    formData.append("file", file);

    uploadButton.disabled = true;
    uploadButton.innerText = "Uploading...";
    status.innerText = "Uploading and processing your PDF...";

    try {

        const response = await fetch("/api/documents/upload", {
            method: "POST",
            body: formData
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Upload failed: " + response.status);
        }

        status.innerText = result;
        status.style.color = "green";

        fileInput.value = "";

    } catch (error) {

        status.innerText = "Upload failed: " + error.message;
        status.style.color = "red";

    } finally {

        uploadButton.disabled = false;
        uploadButton.innerText = "Upload PDF";

    }
}

// Enter sends question; Shift + Enter creates new line
document.getElementById("question").addEventListener("keydown", function(event) {

    if (event.key === "Enter" && !event.shiftKey) {

        event.preventDefault();

        askAI();
    }

});

// Load recent chats when application opens
loadRecentChats();
