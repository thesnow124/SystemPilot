package com.ez.systempilot.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.ez.systempilot.detective.tools.DocReaderTool;
import com.ez.systempilot.detective.tools.DocRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class DocReaderToolTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldReadDocWithinRoot() throws IOException {
        Path docRoot = tempDir.resolve("doc");
        Files.createDirectories(docRoot);
        Files.writeString(docRoot.resolve("rules.md"), "hello doc");

        DocReaderTool tool = new DocReaderTool(docRoot.toString(), docRoot.resolve("README.md").toString(), 10, 20,
                1024);
        String output = tool.read(new DocRequest("rules.md", 5));

        assertThat(output).contains("hello doc");
    }

    @Test
    void shouldRejectOutsideDocRoot() {
        DocReaderTool tool = new DocReaderTool(tempDir.resolve("doc").toString(),
                tempDir.resolve("README.md").toString(), 10, 20, 1024);
        String output = tool.read(new DocRequest("../../etc/passwd", 5));
        assertThat(output).contains("not allowed");
    }
}
