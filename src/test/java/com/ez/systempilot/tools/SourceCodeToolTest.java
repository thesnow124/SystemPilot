package com.ez.systempilot.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class SourceCodeToolTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldReadContextWithHighlights() throws IOException {
        Path file = tempDir.resolve("com/example/Demo.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                line1
                line2
                target
                line4
                line5
                """);

        SourceCodeTool tool = new SourceCodeTool(tempDir.toString(), 1);
        String output = tool.readSourceCode(new SourceRequest("com.example.Demo", 3, 1));

        assertThat(output).contains(">>   3: target");
        assertThat(output).contains("   2: line2");
        assertThat(output).contains("   4: line4");
    }

    @Test
    void shouldReportMissingFile() {
        SourceCodeTool tool = new SourceCodeTool(tempDir.toString(), 1);
        String output = tool.readSourceCode(new SourceRequest("com.example.Missing", 1, 1));
        assertThat(output).contains("Source file not found");
    }

    @Test
    void shouldReportOutOfRangeLine() throws IOException {
        Path file = tempDir.resolve("com/example/Short.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "only one line");

        SourceCodeTool tool = new SourceCodeTool(tempDir.toString(), 1);
        String output = tool.readSourceCode(new SourceRequest("com.example.Short", 5, 1));
        assertThat(output).contains("out of range");
    }

    @Test
    void shouldValidateLineNumber() {
        SourceCodeTool tool = new SourceCodeTool(tempDir.toString(), 1);
        String output = tool.readSourceCode(new SourceRequest("com.example.Any", 0, 1));
        assertThat(output).contains("must be positive");
    }
}
