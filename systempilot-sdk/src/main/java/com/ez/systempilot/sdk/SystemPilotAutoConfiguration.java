package com.ez.systempilot.sdk;

import com.ez.systempilot.config.AiClientConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

@AutoConfiguration
@PropertySource("classpath:systempilot-ai-defaults.properties")
@EnableConfigurationProperties(SystemPilotSdkProperties.class)
@Import(AiClientConfig.class)
public class SystemPilotAutoConfiguration {

    @AutoConfiguration
    @ConditionalOnProperty(prefix = "systempilot", name = "diagnosis-enabled", havingValue = "true", matchIfMissing = true)
    @Import({com.ez.systempilot.config.AiToolFunctionsConfig.class,
            com.ez.systempilot.diagnosis.DiagnosisContextCollector.class,
            com.ez.systempilot.diagnosis.AiDoctorService.class,
            com.ez.systempilot.tools.SourceCodeTool.class,
            com.ez.systempilot.tools.QueryDatabaseTool.class})
    static class DiagnosisAutoConfiguration {
    }

    @AutoConfiguration
    @ConditionalOnProperty(prefix = "systempilot", name = "detective-enabled", havingValue = "true", matchIfMissing = true)
    @Import({com.ez.systempilot.detective.config.DetectiveAiToolFunctionsConfig.class,
            com.ez.systempilot.detective.config.SchemaCacheLoader.class,
            com.ez.systempilot.detective.tools.LogReaderTool.class,
            com.ez.systempilot.detective.tools.ReadOnlySqlTool.class,
            com.ez.systempilot.detective.tools.DetectiveSourceCodeTool.class,
            com.ez.systempilot.detective.tools.CodeSearchTool.class,
            com.ez.systempilot.detective.tools.FileListTool.class,
            com.ez.systempilot.detective.tools.DocReaderTool.class,
            com.ez.systempilot.detective.service.AiInvestigationService.class})
    static class DetectiveAutoConfiguration {
    }
}
