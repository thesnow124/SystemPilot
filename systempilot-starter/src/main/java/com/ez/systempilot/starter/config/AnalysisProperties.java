package com.ez.systempilot.starter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "systempilot.starter.analysis")
public class AnalysisProperties {

    private boolean enabled = true;
    private String systemPrompt;
    private String functions;
    private boolean schemaEnabled = true;
    private final SourceProperties source = new SourceProperties();
    private final DetectiveProperties.SearchProperties search = new DetectiveProperties.SearchProperties();
    private final DetectiveProperties.FileListProperties files = new DetectiveProperties.FileListProperties();
    private final DetectiveProperties.LogProperties logs = new DetectiveProperties.LogProperties();
    private final DetectiveProperties.DocsProperties docs = new DetectiveProperties.DocsProperties();
    private final SqlProperties sql = new SqlProperties();
    private final DiagnosisProperties.StackProperties stack = new DiagnosisProperties.StackProperties();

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

    public boolean isSchemaEnabled() {
        return schemaEnabled;
    }

    public void setSchemaEnabled(boolean schemaEnabled) {
        this.schemaEnabled = schemaEnabled;
    }

    public SourceProperties getSource() {
        return source;
    }

    public DetectiveProperties.SearchProperties getSearch() {
        return search;
    }

    public DetectiveProperties.FileListProperties getFiles() {
        return files;
    }

    public DetectiveProperties.LogProperties getLogs() {
        return logs;
    }

    public DetectiveProperties.DocsProperties getDocs() {
        return docs;
    }

    public SqlProperties getSql() {
        return sql;
    }

    public DiagnosisProperties.StackProperties getStack() {
        return stack;
    }
}
