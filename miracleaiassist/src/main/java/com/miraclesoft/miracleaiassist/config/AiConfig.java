
package com.miraclesoft.miracleaiassist.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.ai")
public class AiConfig {

    private String defaultProvider;

    private Gemini gemini = new Gemini();

    private Groq groq = new Groq();

    private OpenRouter openrouter = new OpenRouter();

    public String getDefaultProvider() {
        return defaultProvider;
    }

    public void setDefaultProvider(String defaultProvider) {
        this.defaultProvider = defaultProvider;
    }

    public Gemini getGemini() {
        return gemini;
    }

    public void setGemini(Gemini gemini) {
        this.gemini = gemini;
    }

    public Groq getGroq() {
        return groq;
    }

    public void setGroq(Groq groq) {
        this.groq = groq;
    }

    public OpenRouter getOpenrouter() {
        return openrouter;
    }

    public void setOpenrouter(OpenRouter openrouter) {
        this.openrouter = openrouter;
    }

    public static class Gemini {

        private String defaultModel;

        private List<String> supportedModels = List.of();

        public String getDefaultModel() {
            return defaultModel;
        }

        public void setDefaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
        }

        public List<String> getSupportedModels() {
            return supportedModels;
        }

        public void setSupportedModels(List<String> supportedModels) {
            this.supportedModels = supportedModels;
        }
    }

    public static class Groq {

        private String defaultModel;

        private List<String> supportedModels = List.of();

        public String getDefaultModel() {
            return defaultModel;
        }

        public void setDefaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
        }

        public List<String> getSupportedModels() {
            return supportedModels;
        }

        public void setSupportedModels(List<String> supportedModels) {
            this.supportedModels = supportedModels;
        }
    }

    public static class OpenRouter {

        private String apiKey;

        private String baseUrl;

        private String defaultModel;

        private List<String> supportedModels = List.of();

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getDefaultModel() {
            return defaultModel;
        }

        public void setDefaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
        }

        public List<String> getSupportedModels() {
            return supportedModels;
        }

        public void setSupportedModels(List<String> supportedModels) {
            this.supportedModels = supportedModels;
        }
    }
}
