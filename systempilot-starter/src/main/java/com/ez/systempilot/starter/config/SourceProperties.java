package com.ez.systempilot.starter.config;

public class SourceProperties {

    private String root = "src/main/java";
    private int defaultContext = 20;
    private int maxContext = 60;

    public String getRoot() {
        return root;
    }

    public void setRoot(String root) {
        this.root = root;
    }

    public int getDefaultContext() {
        return defaultContext;
    }

    public void setDefaultContext(int defaultContext) {
        this.defaultContext = defaultContext;
    }

    public int getMaxContext() {
        return maxContext;
    }

    public void setMaxContext(int maxContext) {
        this.maxContext = maxContext;
    }
}
