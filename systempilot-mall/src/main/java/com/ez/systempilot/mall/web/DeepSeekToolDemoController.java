package com.ez.systempilot.mall.web;

import java.util.Map;

import com.ez.systempilot.mall.service.DeepSeekToolDemoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 手工验证 DeepSeek + 工具调用的示例接口：
 * GET /api/demo/deepseek-tool?text=hello
 */
@RestController
public class DeepSeekToolDemoController {

    private final DeepSeekToolDemoService service;

    public DeepSeekToolDemoController(DeepSeekToolDemoService service) {
        this.service = service;
    }

    @GetMapping("/api/demo/deepseek-tool")
    public ResponseEntity<Map<String, Object>> demo(@RequestParam(defaultValue = "测试工具调用") String text) {
        return ResponseEntity.ok(service.echoWithTool(text));
    }
}
