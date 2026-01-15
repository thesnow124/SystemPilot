package com.ez.systempilot.starter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "systempilot.starter.diagnosis")
public class DiagnosisProperties {

    private boolean enabled = true;
    private String systemPrompt;
    private String functions;
    private final StackProperties stack = new StackProperties();
    private final SourceProperties source = new SourceProperties();
    private final SqlProperties sql = new SqlProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public String getFunctions() {
        return functions;
    }

    public void setFunctions(String functions) {
        this.functions = functions;
    }

    public StackProperties getStack() {
        return stack;
    }

    public SourceProperties getSource() {
        return source;
    }

    public SqlProperties getSql() {
        return sql;
    }

    public static class StackProperties {
        private String allowedPackages = "com.ez";
        private int maxDepth = 30;
        private boolean desensitize = false;

        public String getAllowedPackages() {
            return allowedPackages;
        }

        public void setAllowedPackages(String allowedPackages) {
            this.allowedPackages = allowedPackages;
        }

        public int getMaxDepth() {
            return maxDepth;
        }

        public void setMaxDepth(int maxDepth) {
            this.maxDepth = maxDepth;
        }

        public boolean isDesensitize() {
            return desensitize;
        }

        public void setDesensitize(boolean desensitize) {
            this.desensitize = desensitize;
        }
    }
}
