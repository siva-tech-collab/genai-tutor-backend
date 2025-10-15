package com.genai.tutor.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CodeExecutionResponse {
    
    private String output;
    private String errorOutput;
    private Long executionTime; // in milliseconds
    private Long memoryUsed; // in KB
    private int exitCode;
    private String compilationErrors;
    private boolean success;

    public CodeExecutionResponse() {}

    public CodeExecutionResponse(String output, String errorOutput, Long executionTime, Long memoryUsed, int exitCode) {
        this.output = output;
        this.errorOutput = errorOutput;
        this.executionTime = executionTime;
        this.memoryUsed = memoryUsed;
        this.exitCode = exitCode;
        this.success = (exitCode == 0 && (errorOutput == null || errorOutput.trim().isEmpty()));
    }

    // Getters and Setters
    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }

    public String getErrorOutput() { return errorOutput; }
    public void setErrorOutput(String errorOutput) { this.errorOutput = errorOutput; }

    public Long getExecutionTime() { return executionTime; }
    public void setExecutionTime(Long executionTime) { this.executionTime = executionTime; }

    public Long getMemoryUsed() { return memoryUsed; }
    public void setMemoryUsed(Long memoryUsed) { this.memoryUsed = memoryUsed; }

    public int getExitCode() { return exitCode; }
    public void setExitCode(int exitCode) { 
        this.exitCode = exitCode;
        this.success = (exitCode == 0 && (errorOutput == null || errorOutput.trim().isEmpty()));
    }

    public String getCompilationErrors() { return compilationErrors; }
    public void setCompilationErrors(String compilationErrors) { this.compilationErrors = compilationErrors; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}