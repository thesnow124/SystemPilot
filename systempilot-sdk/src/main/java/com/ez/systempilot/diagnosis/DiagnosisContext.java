package com.ez.systempilot.diagnosis;

public class DiagnosisContext {

    private String exceptionType;
    private String message;
    private String filteredStack;
    private String topClassName;
    private Integer topLineNumber;

    public DiagnosisContext() {
    }

    public DiagnosisContext(String exceptionType, String message, String filteredStack, String topClassName,
            Integer topLineNumber) {
        this.exceptionType = exceptionType;
        this.message = message;
        this.filteredStack = filteredStack;
        this.topClassName = topClassName;
        this.topLineNumber = topLineNumber;
    }

    public String exceptionType() {
        return exceptionType;
    }

    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }

    public String message() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String filteredStack() {
        return filteredStack;
    }

    public void setFilteredStack(String filteredStack) {
        this.filteredStack = filteredStack;
    }

    public String topClassName() {
        return topClassName;
    }

    public void setTopClassName(String topClassName) {
        this.topClassName = topClassName;
    }

    public Integer topLineNumber() {
        return topLineNumber;
    }

    public void setTopLineNumber(Integer topLineNumber) {
        this.topLineNumber = topLineNumber;
    }
}
