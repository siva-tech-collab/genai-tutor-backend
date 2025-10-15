package com.genai.tutor.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.genai.tutor.model.CodeFeedbackResponse;
import com.genai.tutor.model.CodeFeedbackResponse.CodeAnalysis;
import com.genai.tutor.model.CodeSubmissionRequest;

@Service
public class CodeFeedbackService {

    public CodeFeedbackResponse analyzeCode(CodeSubmissionRequest request) {
        String code = request.getCode();
        String lang = request.getLanguage().toLowerCase();

        switch (lang) {
            case "java":
                return analyzeJava(code);
            case "python":
                return analyzePython(code);
            case "c":
                return analyzeC(code);
            default:
                return new CodeFeedbackResponse(
                        "⚠ Unsupported language for AI feedback.",
                        true,
                        Collections.singletonList("Only Java, Python, and C are supported."),
                        0,
                        null
                );
        }
    }

    private CodeFeedbackResponse analyzeJava(String code) {
        if (!code.contains("public static void main")) {
            return buildResponse(
                "⚠ Missing main method.",
                true,
                Arrays.asList("Add: public static void main(String[] args) { ... }"),
                40,
                "High",
                4,
                5,
                Arrays.asList("Follow Java entry-point conventions")
            );
        }
        if (code.contains("System.exit")) {
            return buildResponse(
                "⚠ Avoid using System.exit(); it terminates the JVM abruptly.",
                true,
                Arrays.asList("Use proper return statements instead of System.exit()."),
                50,
                "Medium",
                6,
                6,
                Arrays.asList("Graceful termination improves stability")
            );
        }
        return buildResponse(
            "✅ Java code looks fine.",
            false,
            Arrays.asList("Good use of Java syntax."),
            90,
            "Low",
            8,
            9,
            Arrays.asList("Readable naming", "Proper method structure")
        );
    }

    private CodeFeedbackResponse analyzePython(String code) {
        if (code.trim().isEmpty()) {
            return buildResponse(
                "⚠ Python code is empty.",
                true,
                Arrays.asList("Write at least one function or print statement."),
                0,
                "High",
                1,
                1,
                Arrays.asList("Start with basic structure")
            );
        }
        if (code.contains("while True")) {
            return buildResponse(
                "⚠ Be careful with infinite loops.",
                true,
                Arrays.asList("Add a break condition to your while loop."),
                60,
                "High",
                5,
                4,
                Arrays.asList("Avoid infinite loops")
            );
        }
        return buildResponse(
            "✅ Python code looks fine.",
            false,
            Arrays.asList("Consider adding comments for readability."),
            85,
            "Low",
            8,
            8,
            Arrays.asList("PEP8 style followed", "Readable variable names")
        );
    }

    private CodeFeedbackResponse analyzeC(String code) {
        if (!code.contains("main(")) {
            return buildResponse(
                "⚠ Missing main() function in C.",
                true,
                Arrays.asList("Add: int main() { ... }"),
                40,
                "High",
                3,
                4,
                Arrays.asList("Follow C entry-point conventions")
            );
        }
        if (code.contains("gets(")) {
            return buildResponse(
                "⚠ Avoid using gets(), it is unsafe.",
                true,
                Arrays.asList("Use fgets() instead of gets()."),
                50,
                "Medium",
                6,
                5,
                Arrays.asList("Use safe input handling functions")
            );
        }
        return buildResponse(
            "✅ C code looks fine.",
            false,
            Arrays.asList("Good use of printf for output."),
            85,
            "Low",
            8,
            8,
            Arrays.asList("Proper use of main()", "Safe syntax")
        );
    }

    // ✅ Helper to build full response with analysis
    private CodeFeedbackResponse buildResponse(
            String message,
            boolean error,
            List<String> suggestions,
            int score,
            String complexity,
            int readability,
            int performance,
            List<String> bestPractices
    ) {
        CodeAnalysis analysis = new CodeAnalysis(complexity, readability, performance, bestPractices);
        return new CodeFeedbackResponse(message, error, suggestions, score, analysis);
    }
}
