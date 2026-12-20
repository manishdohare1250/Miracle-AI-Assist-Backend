
package com.miraclesoft.miracleaiassist.util;

public final class AppConstants {

    private AppConstants() {
        // Prevent object creation
    }

    // Application
    public static final String APPLICATION_NAME = "Miracle AI Assist";

    // AI Providers
    public static final String PROVIDER_GEMINI = "GEMINI";
    public static final String PROVIDER_GROQ = "GROQ";

    // Authentication
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String TOKEN_TYPE = "Bearer";
    public static final String ROLE_USER = "ROLE_USER";

    // Message Roles
    public static final String MESSAGE_ROLE_USER = "USER";
    public static final String MESSAGE_ROLE_ASSISTANT = "ASSISTANT";
    public static final String MESSAGE_ROLE_SYSTEM = "SYSTEM";

    // API Paths
    public static final String API_AUTH = "/api/auth";
    public static final String API_CHAT = "/api/chat";
    public static final String API_CONVERSATIONS = "/api/conversations";
    public static final String API_DOCUMENTS = "/api/documents";
    public static final String API_MODELS = "/api/models";
    public static final String API_SHARES = "/api/shares";
    public static final String API_GOOGLE_DRIVE = "/api/google-drive";

    // File Processing
    public static final String DOCUMENT_STATUS_PENDING = "PENDING";
    public static final String DOCUMENT_STATUS_PROCESSING = "PROCESSING";
    public static final String DOCUMENT_STATUS_COMPLETED = "COMPLETED";
    public static final String DOCUMENT_STATUS_FAILED = "FAILED";

    // File Upload
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    // Default Values
    public static final String DEFAULT_CONVERSATION_TITLE = "New Chat";
    public static final String DEFAULT_PROVIDER = PROVIDER_GEMINI;
}