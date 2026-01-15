package com.ez.systempilot.starter.analysis;

import com.ez.systempilot.starter.config.AnalysisProperties;
import com.ez.systempilot.starter.tools.CodeSearchTool;
import com.ez.systempilot.starter.tools.DocReaderTool;
import com.ez.systempilot.starter.tools.FileIndexTool;
import com.ez.systempilot.starter.tools.LogTailTool;
import com.ez.systempilot.starter.tools.ReadonlySqlTool;
import com.ez.systempilot.starter.tools.SchemaSnapshotLoader;
import com.ez.systempilot.starter.tools.SourceSnippetTool;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@AutoConfiguration
@ConditionalOnProperty(prefix = "systempilot.starter.analysis", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import({AnalysisService.class, StackContextCollector.class})
public class AnalysisAutoConfiguration {

    @Bean
    public SourceSnippetTool analysisSourceSnippetTool(AnalysisProperties properties) {
        return new SourceSnippetTool(properties.getSource().getRoot(), properties.getSource().getDefaultContext(),
                properties.getSource().getMaxContext());
    }

    @Bean
    @ConditionalOnBean(JdbcTemplate.class)
    public ReadonlySqlTool analysisReadonlySqlTool(AnalysisProperties properties, JdbcTemplate jdbcTemplate) {
        return new ReadonlySqlTool(jdbcTemplate, properties.getSql().getDefaultLimit(),
                properties.getSql().getMaxLimit());
    }

    @Bean
    public LogTailTool analysisLogTailTool(AnalysisProperties properties) {
        return new LogTailTool(properties.getLogs().getPath(), properties.getLogs().getDefaultMaxLines(),
                properties.getLogs().getMaxLines(), properties.getLogs().getMaxBytes());
    }

    @Bean
    public CodeSearchTool analysisCodeSearchTool(AnalysisProperties properties) {
        return new CodeSearchTool(properties.getSource().getRoot(), properties.getSearch().getMaxFiles(),
                properties.getSearch().getMaxMatchesPerFile());
    }

    @Bean
    public FileIndexTool analysisFileIndexTool(AnalysisProperties properties) {
        return new FileIndexTool(properties.getSource().getRoot(), properties.getFiles().getDefaultLimit(),
                properties.getFiles().getMaxLimit());
    }

    @Bean
    public DocReaderTool analysisDocReaderTool(AnalysisProperties properties) {
        return new DocReaderTool(properties.getDocs().getRoot(), properties.getDocs().getReadme(),
                properties.getDocs().getDefaultMaxLines(), properties.getDocs().getMaxLines(),
                properties.getDocs().getMaxBytes());
    }

    @Bean
    @ConditionalOnProperty(prefix = "systempilot.starter.analysis", name = "schema-enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnBean(DataSource.class)
    public SchemaSnapshotLoader analysisSchemaSnapshotLoader(DataSource dataSource) {
        return new SchemaSnapshotLoader(dataSource);
    }
}
