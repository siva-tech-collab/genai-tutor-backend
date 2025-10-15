package com.genai.tutor.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.genai.tutor.model.CodeFeedbackResponse;

@Service
public class CodeValidationService {

    // =========================
    // ✅ Public Methods
    // =========================

    // Basic validation
    public ValidationResult validateCode(String code, String language) {
        List<String> errors = new ArrayList<>();

        if (code == null || code.trim().isEmpty()) {
            errors.add("Code cannot be empty");
            return new ValidationResult(false, errors);
        }

        switch (language.toLowerCase()) {
            case "java":
                validateJavaCode(code, errors);
                break;
            case "python":
                validatePythonCode(code, errors);
                break;
            case "c":
                validateCCode(code, errors);
                break;
            default:
                errors.add("Unsupported language: " + language);
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    // Extended analysis
    public CodeFeedbackResponse analyzeCode(String code, String language) {
        ValidationResult validationResult = validateCode(code, language);
        if (!validationResult.isValid()) {
            return new CodeFeedbackResponse(
                    "❌ Code validation failed",
                    true,
                    validationResult.getErrors(),
                    0,
                    null
            );
        }

        // Perform analysis
        CodeFeedbackResponse.CodeAnalysis analysis = performCodeAnalysis(code, language);
        int score = calculateScore(analysis);
        String message = generateFeedbackMessage(score, analysis);

        return new CodeFeedbackResponse(
                message,
                false,
                generateSuggestions(code, language),
                score,
                analysis
        );
    }

    // =========================
    // 🔹 Validation Helpers
    // =========================
    private void validateJavaCode(String code, List<String> errors) {
        if (!code.contains("public static void main(String[] args)")) {
            errors.add("Java code must contain a main method");
        }

        long openBraces = code.chars().filter(ch -> ch == '{').count();
        long closeBraces = code.chars().filter(ch -> ch == '}').count();
        if (openBraces != closeBraces) {
            errors.add("Mismatched number of opening and closing braces");
        }
    }

    private void validateCCode(String code, List<String> errors) {
        if (!code.contains("int main(") && !code.contains("void main(")) {
            errors.add("C code must contain a main function");
        }
    }

    private void validatePythonCode(String code, List<String> errors) {
        if (!code.contains("def") || !code.contains(":")) {
            errors.add("Python code must contain at least one function definition");
        }
    }

    // =========================
    // 🔹 Analysis Helpers
    // =========================
    private CodeFeedbackResponse.CodeAnalysis performCodeAnalysis(String code, String language) {
        // Dummy implementation – replace with real logic later
        return new CodeFeedbackResponse.CodeAnalysis(
                "Low",
                8,
                8,
                List.of("Proper indentation")
        );
    }

    private int calculateScore(CodeFeedbackResponse.CodeAnalysis analysis) {
        return Math.min(100, analysis.getReadability() * 5 + analysis.getPerformance() * 5);
    }

    private String generateFeedbackMessage(int score, CodeFeedbackResponse.CodeAnalysis analysis) {
        if (score >= 80) return "🎉 Excellent work! Your code demonstrates strong practices.";
        if (score >= 60) return "👍 Good job! Your code is solid with room for improvements.";
        return "💡 Your code works but could benefit from enhancements.";
    }

    private List<String> generateSuggestions(String code, String language) {
        List<String> suggestions = new ArrayList<>();
        suggestions.add("Add comments for better maintainability");
        return suggestions;
    }

    // =========================
    // 🔹 Inner Class
    // =========================
    public static class ValidationResult {
        private boolean valid;
        private List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
}
