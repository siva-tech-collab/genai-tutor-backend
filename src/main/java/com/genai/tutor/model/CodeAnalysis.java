package com.genai.tutor.model;

import java.util.List;

public class CodeAnalysis {

    public enum Complexity {
        LOW, MEDIUM, HIGH
    }

    private Complexity complexity;
    private int readability;     // 1–10
    private int performance;     // 1–10
    private List<String> bestPractices;

    public CodeAnalysis() {}

    public CodeAnalysis(Complexity complexity, int readability, int performance, List<String> bestPractices) {
        this.complexity = complexity;
        this.readability = readability;
        this.performance = performance;
        this.bestPractices = bestPractices;
    }

    // Getters and Setters
    public Complexity getComplexity() {
        return complexity;
    }
    public void setComplexity(Complexity complexity) {
        this.complexity = complexity;
    }

    public int getReadability() {
        return readability;
    }
    public void setReadability(int readability) {
        this.readability = readability;
    }

    public int getPerformance() {
        return performance;
    }
    public void setPerformance(int performance) {
        this.performance = performance;
    }

    public List<String> getBestPractices() {
        return bestPractices;
    }
    public void setBestPractices(List<String> bestPractices) {
        this.bestPractices = bestPractices;
    }
}
