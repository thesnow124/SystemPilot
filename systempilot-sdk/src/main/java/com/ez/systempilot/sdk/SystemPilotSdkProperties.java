package com.ez.systempilot.sdk;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "systempilot")
public class SystemPilotSdkProperties {

    private boolean diagnosisEnabled = true;
    private boolean detectiveEnabled = true;

    public boolean isDiagnosisEnabled() {
        return diagnosisEnabled;
    }

    public void setDiagnosisEnabled(boolean diagnosisEnabled) {
        this.diagnosisEnabled = diagnosisEnabled;
    }

    public boolean isDetectiveEnabled() {
        return detectiveEnabled;
    }

    public void setDetectiveEnabled(boolean detectiveEnabled) {
        this.detectiveEnabled = detectiveEnabled;
    }
}
