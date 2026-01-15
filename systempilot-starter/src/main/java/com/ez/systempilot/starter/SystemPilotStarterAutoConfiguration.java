package com.ez.systempilot.starter;

import com.ez.systempilot.starter.config.AiClientConfig;
import com.ez.systempilot.starter.config.AnalysisProperties;
import com.ez.systempilot.starter.config.SystemPilotStarterProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

@AutoConfiguration
@PropertySource("classpath:systempilot-starter-defaults.properties")
@EnableConfigurationProperties({SystemPilotStarterProperties.class, AnalysisProperties.class})
@Import({AiClientConfig.class, com.ez.systempilot.starter.analysis.AnalysisAutoConfiguration.class})
public class SystemPilotStarterAutoConfiguration {
}
