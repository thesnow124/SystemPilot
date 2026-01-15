package com.ez.systempilot.starter.analysis;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.UserMessage;

public interface AnalysisAssistant {

    Result<AnalysisAnswer> analyze(@UserMessage String prompt);
}
