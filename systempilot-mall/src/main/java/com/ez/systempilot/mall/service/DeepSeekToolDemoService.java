package com.ez.systempilot.mall.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.JsonSchemaProperty;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 独立的 DeepSeek + LangChain4j 工具调用演示。
 * 提供简单的 echo 工具，验证模型是否会先发起工具调用，再拿结果返回最终回答。
 */
@Service
public class DeepSeekToolDemoService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekToolDemoService.class);

    private final ChatLanguageModel chatModel;
    private final ObjectMapper objectMapper;
    private final List<ToolSpecification> toolSpecifications;

    public DeepSeekToolDemoService(ChatLanguageModel chatModel, ObjectMapper objectMapper) {
        this.chatModel = chatModel;
        this.objectMapper = objectMapper;
        this.toolSpecifications = buildToolSpecifications();
    }

    public Map<String, Object> echoWithTool(String text) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new SystemMessage("你是一个助手，必须通过 echoData 工具来处理用户输入，然后把工具结果返回给用户。"));
        messages.add(new UserMessage("请处理这段文本并返回结果: " + text));

        // 首次调用，期待模型发起工具调用
        Response<AiMessage> response = chatModel.generate(messages, toolSpecifications);
        AiMessage aiMessage = response.content();
        Map<String, Object> result = new HashMap<>();
        result.put("first_ai_message", aiMessage == null ? null : aiMessage.text());

        if (aiMessage != null && aiMessage.hasToolExecutionRequests()) {
            List<ToolExecutionRequest> requests = aiMessage.toolExecutionRequests();
            messages.add(aiMessage);
            messages.addAll(executeTools(requests));
            Response<AiMessage> finalResponse = chatModel.generate(messages, toolSpecifications);
            AiMessage finalMessage = finalResponse.content();
            result.put("tool_requests", simplifyRequests(requests));
            result.put("final_ai_message", finalMessage == null ? null : finalMessage.text());
        } else {
            result.put("tool_requests", List.of());
            log.warn("AI 未发起工具调用，可能是模型未支持或配置缺失");
        }
        return result;
    }

    private List<ChatMessage> executeTools(List<ToolExecutionRequest> requests) {
        List<ChatMessage> resultMessages = new ArrayList<>();
        for (ToolExecutionRequest request : requests) {
            String output = "Unsupported tool: " + request.name();
            try {
                if ("echoData".equals(request.name())) {
                    EchoRequest echoRequest = objectMapper.readValue(request.arguments(), EchoRequest.class);
                    output = handleEcho(echoRequest);
                }
            } catch (Exception e) {
                output = "Tool execution failed: " + e.getMessage();
            }
            resultMessages.add(ToolExecutionResultMessage.from(request, output));
        }
        return resultMessages;
    }

    private List<Map<String, Object>> simplifyRequests(List<ToolExecutionRequest> requests) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ToolExecutionRequest req : requests) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", req.id());
            m.put("name", req.name());
            m.put("arguments", req.arguments());
            list.add(m);
        }
        return list;
    }

    private String handleEcho(EchoRequest request) {
        if (request == null || request.text == null || request.text.isBlank()) {
            return "echoData: text must not be blank";
        }
        String trimmed = request.text.trim();
        return "echoData: len=" + trimmed.length() + ", upper=" + trimmed.toUpperCase();
    }

    private List<ToolSpecification> buildToolSpecifications() {
        List<ToolSpecification> specs = new ArrayList<>();
        specs.add(ToolSpecification.builder()
                .name("echoData")
                .description("回显文本长度并转为大写")
                .addParameter("text", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("要处理的文本"))
                .build());
        return specs;
    }

    private static class EchoRequest {
        public String text;
    }
}
