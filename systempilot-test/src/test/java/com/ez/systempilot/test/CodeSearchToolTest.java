package com.ez.systempilot.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.ez.systempilot.detective.tools.CodeSearchRequest;
import com.ez.systempilot.detective.tools.CodeSearchTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class CodeSearchToolTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldFindKeywordAcrossRoots() throws IOException {
        Path root1 = tempDir.resolve("r1/src/main/java");
        Path root2 = tempDir.resolve("r2/src/main/java");
        Files.createDirectories(root1.resolve("com/example"));
        Files.createDirectories(root2.resolve("com/example"));
        Files.writeString(root1.resolve("com/example/A.java"), "public class A { void ok(){} }");
        Files.writeString(root2.resolve("com/example/B.java"), "public class B { void keyword(){} }");

        CodeSearchTool tool = new CodeSearchTool(root1.toString() + "," + root2.toString(), 10, 3);
        String output = tool.search(new CodeSearchRequest("keyword", 5, 3, false));

        assertThat(output).contains("B.java");
        assertThat(output).doesNotContain("A.java"); // no keyword
    }
}
