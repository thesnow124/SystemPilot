package com.ez.systempilot.config;

import java.util.function.Function;

import com.ez.systempilot.tools.QueryDatabaseTool;
import com.ez.systempilot.tools.SourceCodeTool;
import com.ez.systempilot.tools.SourceRequest;
import com.ez.systempilot.tools.SqlRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

@Configuration
public class AiToolFunctionsConfig {

    @Bean
    @Description("根据类名和行号读取源码上下文，用于异常定位")
    public Function<SourceRequest, String> readSourceCode(SourceCodeTool tool) {
        return tool::readSourceCode;
    }

    @Bean
    @Description("执行只读SQL查询，自动追加LIMIT防止过量返回")
    public Function<SqlRequest, String> queryDatabase(QueryDatabaseTool tool, ObjectMapper objectMapper) {
        return request -> {
            try {
                return objectMapper.writeValueAsString(tool.queryDatabase(request));
            } catch (JsonProcessingException e) {
                return "Failed to serialize query result: " + e.getMessage();
            } catch (IllegalArgumentException e) {
                return "Invalid SQL: " + e.getMessage();
            }
        };
    }
}
