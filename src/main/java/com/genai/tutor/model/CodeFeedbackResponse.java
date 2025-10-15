package com.genai.tutor.model;

import java.util.List;

public class CodeFeedbackResponse {
    private String message;
    private boolean isError;
    private List<String> suggestions;
    private Integer score;
    private CodeAnalysis codeAnalysis;

    // ✅ Default constructor (needed for JSON deserialization)
    public CodeFeedbackResponse() {}

    // ✅ Full constructor
    public CodeFeedbackResponse(String message, boolean isError, List<String> suggestions, Integer score, CodeAnalysis codeAnalysis) {
        this.message = message;
        this.isError = isError;
        this.suggestions = suggestions;
        this.score = score;
        this.codeAnalysis = codeAnalysis;
    }

    // ✅ Convenience constructor (fixes OpenAIServices error)
    public CodeFeedbackResponse(String message, boolean isError) {
        this.message = message;
        this.isError = isError;
        this.suggestions = null;
        this.score = null;
        this.codeAnalysis = null;
    }

    public static class CodeAnalysis {
        private String complexity; // Low | Medium | High
        private int readability;
        private int performance;
        private List<String> bestPractices;

        // ✅ Default constructor for JSON
        public CodeAnalysis() {}

        public CodeAnalysis(String complexity, int readability, int performance, List<String> bestPractices) {
            this.complexity = complexity;
            this.readability = readability;
            this.performance = performance;
            this.bestPractices = bestPractices;
        }

        // ✅ Getters + setters
        public String getComplexity() { return complexity; }
        public void setComplexity(String complexity) { this.complexity = complexity; }

        public int getReadability() { return readability; }
        public void setReadability(int readability) { this.readability = readability; }

        public int getPerformance() { return performance; }
        public void setPerformance(int performance) { this.performance = performance; }

        public List<String> getBestPractices() { return bestPractices; }
        public void setBestPractices(List<String> bestPractices) { this.bestPractices = bestPractices; }
    }

    // ✅ Getters + setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isError() { return isError; }
    public void setError(boolean error) { isError = error; }

    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public CodeAnalysis getCodeAnalysis() { return codeAnalysis; }
    public void setCodeAnalysis(CodeAnalysis codeAnalysis) { this.codeAnalysis = codeAnalysis; }
}
