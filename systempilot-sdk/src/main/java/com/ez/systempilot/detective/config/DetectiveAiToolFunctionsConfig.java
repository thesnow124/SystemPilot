package com.ez.systempilot.detective.config;

import java.util.function.Function;

import com.ez.systempilot.detective.tools.CodeSearchRequest;
import com.ez.systempilot.detective.tools.CodeSearchTool;
import com.ez.systempilot.detective.tools.DocReaderTool;
import com.ez.systempilot.detective.tools.DocRequest;
import com.ez.systempilot.detective.tools.FileListRequest;
import com.ez.systempilot.detective.tools.FileListTool;
import com.ez.systempilot.detective.tools.LogQuery;
import com.ez.systempilot.detective.tools.LogReaderTool;
import com.ez.systempilot.detective.tools.ReadOnlySqlTool;
import com.ez.systempilot.detective.tools.DetectiveSourceCodeTool;
import com.ez.systempilot.detective.tools.SourceRequest;
import com.ez.systempilot.detective.tools.SqlQuery;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

@Configuration
public class DetectiveAiToolFunctionsConfig {

    @Bean
    @Description("倒序读取应用日志，支持关键词/traceId过滤")
    public Function<LogQuery, String> readAppLogs(LogReaderTool tool) {
        return tool::read;
    }

    @Bean
    @Description("执行只读SQL查询，自动追加LIMIT")
    public Function<SqlQuery, String> executeSqlQuery(ReadOnlySqlTool tool, ObjectMapper mapper) {
        return request -> {
            try {
                return mapper.writeValueAsString(tool.query(request));
            } catch (IllegalArgumentException e) {
                return "Invalid SQL: " + e.getMessage();
            } catch (Exception e) {
                return "Failed to execute SQL: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("读取指定Java类的源码上下文")
    public Function<SourceRequest, String> readJavaCode(DetectiveSourceCodeTool tool) {
        return tool::read;
    }

    @Bean
    @Description("关键字搜索代码")
    public Function<CodeSearchRequest, String> searchCodeBase(CodeSearchTool tool) {
        return tool::search;
    }

    @Bean
    @Description("列出项目Java文件")
    public Function<FileListRequest, String> listProjectFiles(FileListTool tool) {
        return tool::list;
    }

    @Bean
    @Description("读取项目文档")
    public Function<DocRequest, String> readProjectDocs(DocReaderTool tool) {
        return tool::read;
    }
}
