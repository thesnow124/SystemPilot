package com.ez.systempilot.test;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Minimal Spring Boot configuration used by systempilot-sdk integration tests.
 * Scans SDK packages so auto-configured beans are available to tests.
 */
@SpringBootApplication(scanBasePackages = "com.ez.systempilot")
public class SystemPilotTestApplication {
}
