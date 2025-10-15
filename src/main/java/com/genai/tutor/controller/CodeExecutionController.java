package com.genai.tutor.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.genai.tutor.model.CodeExecutionResponse;
import com.genai.tutor.model.CodeSubmissionRequest;
import com.genai.tutor.model.CodeFeedbackResponse;
import com.genai.tutor.service.CodeExecutionService;
import com.genai.tutor.service.CodeFeedbackService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/code")
@CrossOrigin(origins = "http://localhost:3000")
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;
    private final CodeFeedbackService codeFeedbackService;

    public CodeExecutionController(CodeExecutionService codeExecutionService,
                                   CodeFeedbackService codeFeedbackService) {
        this.codeExecutionService = codeExecutionService;
        this.codeFeedbackService = codeFeedbackService;
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Backend is healthy 🚀");
    }

    // Submit endpoint (runs the code) - expects JSON
    @PostMapping(value = "/submit", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CodeExecutionResponse> submitCode(@Valid @RequestBody(required = false) CodeSubmissionRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return executeCode(request);
    }

    // Execute code endpoint
    @PostMapping(value = "/execute", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CodeExecutionResponse> executeCode(@Valid @RequestBody(required = false) CodeSubmissionRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(codeExecutionService.executeCode(request));
    }

    // Validate endpoint (basic static validation)
    @PostMapping(value = "/validate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> validateCode(@Valid @RequestBody(required = false) CodeSubmissionRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Request body is required");
        }
        return ResponseEntity.ok(codeExecutionService.validateCode(request));
    }

    // Feedback endpoint (returns structured JSON)
    @PostMapping(value = "/feedback", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CodeFeedbackResponse> feedback(@Valid @RequestBody(required = false) CodeSubmissionRequest request) {
        if (request == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CodeFeedbackResponse("Request body is required", true));
        }
        return ResponseEntity.ok(codeFeedbackService.analyzeCode(request));
    }
}