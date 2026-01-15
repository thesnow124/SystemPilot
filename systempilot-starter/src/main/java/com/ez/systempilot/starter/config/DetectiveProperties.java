package com.ez.systempilot.starter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "systempilot.starter.detective")
public class DetectiveProperties {

    private boolean enabled = true;
    private String systemPrompt;
    private String functions;
    private boolean schemaEnabled = true;
    private final SourceProperties source = new SourceProperties();
    private final SearchProperties search = new SearchProperties();
    private final FileListProperties files = new FileListProperties();
    private final LogProperties logs = new LogProperties();
    private final DocsProperties docs = new DocsProperties();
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

    public boolean isSchemaEnabled() {
        return schemaEnabled;
    }

    public void setSchemaEnabled(boolean schemaEnabled) {
        this.schemaEnabled = schemaEnabled;
    }

    public SourceProperties getSource() {
        return source;
    }

    public SearchProperties getSearch() {
        return search;
    }

    public FileListProperties getFiles() {
        return files;
    }

    public LogProperties getLogs() {
        return logs;
    }

    public DocsProperties getDocs() {
        return docs;
    }

    public SqlProperties getSql() {
        return sql;
    }

    public static class SearchProperties {
        private int maxFiles = 20;
        private int maxMatchesPerFile = 5;

        public int getMaxFiles() {
            return maxFiles;
        }

        public void setMaxFiles(int maxFiles) {
            this.maxFiles = maxFiles;
        }

        public int getMaxMatchesPerFile() {
            return maxMatchesPerFile;
        }

        public void setMaxMatchesPerFile(int maxMatchesPerFile) {
            this.maxMatchesPerFile = maxMatchesPerFile;
        }
    }

    public static class FileListProperties {
        private int defaultLimit = 50;
        private int maxLimit = 200;

        public int getDefaultLimit() {
            return defaultLimit;
        }

        public void setDefaultLimit(int defaultLimit) {
            this.defaultLimit = defaultLimit;
        }

        public int getMaxLimit() {
            return maxLimit;
        }

        public void setMaxLimit(int maxLimit) {
            this.maxLimit = maxLimit;
        }
    }

    public static class LogProperties {
        private String path = "logs/app.log";
        private int defaultMaxLines = 200;
        private int maxLines = 500;
        private int maxBytes = 262_144;

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public int getDefaultMaxLines() {
            return defaultMaxLines;
        }

        public void setDefaultMaxLines(int defaultMaxLines) {
            this.defaultMaxLines = defaultMaxLines;
        }

        public int getMaxLines() {
            return maxLines;
        }

        public void setMaxLines(int maxLines) {
            this.maxLines = maxLines;
        }

        public int getMaxBytes() {
            return maxBytes;
        }

        public void setMaxBytes(int maxBytes) {
            this.maxBytes = maxBytes;
        }
    }

    public static class DocsProperties {
        private String root = "doc";
        private String readme = "README.md";
        private int defaultMaxLines = 200;
        private int maxLines = 400;
        private int maxBytes = 131_072;

        public String getRoot() {
            return root;
        }

        public void setRoot(String root) {
            this.root = root;
        }

        public String getReadme() {
            return readme;
        }

        public void setReadme(String readme) {
            this.readme = readme;
        }

        public int getDefaultMaxLines() {
            return defaultMaxLines;
        }

        public void setDefaultMaxLines(int defaultMaxLines) {
            this.defaultMaxLines = defaultMaxLines;
        }

        public int getMaxLines() {
            return maxLines;
        }

        public void setMaxLines(int maxLines) {
            this.maxLines = maxLines;
        }

        public int getMaxBytes() {
            return maxBytes;
        }

        public void setMaxBytes(int maxBytes) {
            this.maxBytes = maxBytes;
        }
    }
}
