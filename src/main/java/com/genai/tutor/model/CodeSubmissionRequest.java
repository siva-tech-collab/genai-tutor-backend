package com.genai.tutor.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CodeSubmissionRequest {
    
    @NotBlank(message = "Code cannot be blank")
    @Size(max = 10000, message = "Code too long (max 10,000 characters)")
    private String code;
    
    @NotNull(message = "Language must be specified")
    private String language;
    
    private String studentId;

    // New: optional input for programs that need user input
    private String programInput;

    public CodeSubmissionRequest() {}

    public CodeSubmissionRequest(String code, String language) {
        this.code = code;
        this.language = language;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getProgramInput() { return programInput; }
    public void setProgramInput(String programInput) { this.programInput = programInput; }
}
