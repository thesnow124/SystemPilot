package com.ez.systempilot.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.ez.systempilot.detective.tools.LogQuery;
import com.ez.systempilot.detective.tools.LogReaderTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class LogReaderToolTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldFilterByTraceAndKeyword() throws IOException {
        Path log = tempDir.resolve("app.log");
        Files.write(log, List.of(
                "2024 INFO [trace-a] hello",
                "2024 ERROR [trace-b] fail keyword",
                "2024 WARN [trace-b] another"
        ));
        LogReaderTool tool = new LogReaderTool(log.toString(), 200, 500, 10240);

        String result = tool.read(new LogQuery("trace-b", List.of("keyword"), 10));

        assertThat(result).contains("fail keyword");
        assertThat(result).doesNotContain("trace-a");
    }
}
