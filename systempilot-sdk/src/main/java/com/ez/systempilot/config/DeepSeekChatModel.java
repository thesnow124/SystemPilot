package com.ez.systempilot.config;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import dev.ai4j.openai4j.DefaultOpenAiClient;
import dev.ai4j.openai4j.OpenAiClient;
import dev.ai4j.openai4j.chat.ChatCompletionRequest;
import dev.ai4j.openai4j.chat.ChatCompletionResponse;
import dev.ai4j.openai4j.chat.ToolChoiceMode;
import dev.ai4j.openai4j.chat.ResponseFormatType;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.internal.RetryUtils;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.InternalOpenAiHelper;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.model.output.TokenUsage;

/**
 * DeepSeek 专用的 ChatLanguageModel，强制在首次调用时使用工具模式 (tool_choice=required)，
 * 避免模型仅返回自然语言而不触发函数调用。完成工具调用后，再次对话时恢复为默认行为。
 */
public class DeepSeekChatModel implements ChatLanguageModel {

    private final OpenAiClient client;
    private final String modelName;
    private final Double temperature;
    private final boolean strictTools;
    private final Boolean parallelToolCalls;
    private final Integer maxRetries;

    public DeepSeekChatModel(String baseUrl, String apiKey, String modelName, Double temperature, Duration timeout,
            boolean strictTools, Boolean parallelToolCalls, Integer maxRetries) {
        this.client = DefaultOpenAiClient.builder()
                .baseUrl(baseUrl)
                .openAiApiKey(apiKey)
                .callTimeout(timeout)
                .connectTimeout(timeout)
                .readTimeout(timeout)
                .writeTimeout(timeout)
                .build();
        this.modelName = modelName;
        this.temperature = temperature;
        this.strictTools = strictTools;
        this.parallelToolCalls = parallelToolCalls;
        this.maxRetries = maxRetries == null ? 1 : Math.max(1, maxRetries);
    }

    @Override
    public Response<AiMessage> generate(List<ChatMessage> messages) {
        return generate(messages, (List<ToolSpecification>) null);
    }

    @Override
    public Response<AiMessage> generate(List<ChatMessage> messages, ToolSpecification toolSpecification) {
        return generate(messages, toolSpecification == null ? null : java.util.Collections.singletonList(toolSpecification));
    }

    @Override
    public Response<AiMessage> generate(List<ChatMessage> messages, List<ToolSpecification> toolSpecifications) {
        boolean hasToolResult = messages != null
                && messages.stream().anyMatch(m -> m instanceof ToolExecutionResultMessage);
        boolean requireToolCall = toolSpecifications != null && !toolSpecifications.isEmpty() && !hasToolResult;

        ChatCompletionRequest.Builder builder = ChatCompletionRequest.builder()
                .model(modelName)
                .messages(InternalOpenAiHelper.toOpenAiMessages(messages))
                .temperature(temperature)
                // 强制返回 JSON，便于后续解析
                .responseFormat(ResponseFormatType.JSON_OBJECT)
                .parallelToolCalls(parallelToolCalls);

        if (toolSpecifications != null && !toolSpecifications.isEmpty()) {
            builder.tools(InternalOpenAiHelper.toTools(toolSpecifications, strictTools));
        }
        if (requireToolCall) {
            builder.toolChoice(ToolChoiceMode.REQUIRED);
        }

        ChatCompletionRequest request = builder.build();
        ChatCompletionResponse response = RetryUtils.withRetry(
                () -> client.chatCompletion(request).execute(),
                maxRetries);

        AiMessage aiMessage = InternalOpenAiHelper.aiMessageFrom(response);
        TokenUsage tokenUsage = InternalOpenAiHelper.tokenUsageFrom(response.usage());
        FinishReason finishReason = InternalOpenAiHelper.finishReasonFrom(
                response.choices().get(0).finishReason());
        return Response.from(aiMessage, tokenUsage, finishReason);
    }

    @Override
    public String toString() {
        return "DeepSeekChatModel{" +
                "modelName='" + modelName + '\'' +
                ", temperature=" + temperature +
                ", strictTools=" + strictTools +
                ", parallelToolCalls=" + parallelToolCalls +
                ", maxRetries=" + maxRetries +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName, temperature, strictTools, parallelToolCalls, maxRetries);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DeepSeekChatModel)) {
            return false;
        }
        DeepSeekChatModel other = (DeepSeekChatModel) obj;
        return Objects.equals(modelName, other.modelName)
                && Objects.equals(temperature, other.temperature)
                && strictTools == other.strictTools
                && Objects.equals(parallelToolCalls, other.parallelToolCalls)
                && Objects.equals(maxRetries, other.maxRetries);
    }
}
