package com.ez.systempilot.starter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "systempilot.starter")
public class SystemPilotStarterProperties {

    private boolean forceFallback = false;
    private boolean diagnosisEnabled = true;
    private boolean detectiveEnabled = true;
    private final AiProperties ai = new AiProperties();

    public boolean isForceFallback() {
        return forceFallback;
    }

    public void setForceFallback(boolean forceFallback) {
        this.forceFallback = forceFallback;
    }

    public boolean isDiagnosisEnabled() {
        return diagnosisEnabled;
    }

    public void setDiagnosisEnabled(boolean diagnosisEnabled) {
        this.diagnosisEnabled = diagnosisEnabled;
    }

    public boolean isDetectiveEnabled() {
        return detectiveEnabled;
    }

    public void setDetectiveEnabled(boolean detectiveEnabled) {
        this.detectiveEnabled = detectiveEnabled;
    }

    public AiProperties getAi() {
        return ai;
    }

    public static class AiProperties {
        private String apiKey;
        private String baseUrl = "https://api.deepseek.com/v1";
        private String model = "deepseek-chat";
        private double temperature = 0.2;
        private String timeout = "30s";
        private boolean strictTools = true;
        private boolean parallelToolCalls = true;
        private int maxRetries = 2;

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

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public double getTemperature() {
            return temperature;
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }

        public String getTimeout() {
            return timeout;
        }

        public void setTimeout(String timeout) {
            this.timeout = timeout;
        }

        public boolean isStrictTools() {
            return strictTools;
        }

        public void setStrictTools(boolean strictTools) {
            this.strictTools = strictTools;
        }

        public boolean isParallelToolCalls() {
            return parallelToolCalls;
        }

        public void setParallelToolCalls(boolean parallelToolCalls) {
            this.parallelToolCalls = parallelToolCalls;
        }

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }
    }
}
