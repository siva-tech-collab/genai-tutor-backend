package com.genai.tutor.service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genai.tutor.model.CodeExecutionResponse;
import com.genai.tutor.model.CodeSubmissionRequest;
import com.genai.tutor.repository.CodeSubmissionRepository;

@Service
public class CodeExecutionService {

    private static final long MAX_EXECUTION_TIME = 10; // seconds

    @Autowired
    private CodeSubmissionRepository codeSubmissionRepository;

    public CodeExecutionResponse executeCode(CodeSubmissionRequest request) {
        try {
            if (request == null) return errorResponse("Request is null");
            if (containsRestrictedCode(request.getCode())) return errorResponse("Restricted code detected. Unsafe operations not allowed.");

            CodeExecutionResponse response;
            String lang = request.getLanguage() == null ? "" : request.getLanguage().toLowerCase();
            switch (lang) {
                case "java":
                    response = executeJavaCode(request.getCode(), request.getProgramInput());
                    break;
                case "python":
                case "py":
                    response = executePythonCode(request.getCode(), request.getProgramInput());
                    break;
                case "c":
                    response = executeCCode(request.getCode(), request.getProgramInput());
                    break;
                default:
                    return errorResponse("Unsupported language: " + request.getLanguage());
            }

            // Save submission result (non-blocking)
            try {
                String resultSummary = response.isSuccess() ? response.getOutput() : response.getErrorOutput();
                codeSubmissionRepository.saveSubmission(request.getCode(), request.getLanguage(), resultSummary);
            } catch (Exception ignored) {}

            return response;

        } catch (Exception e) {
            return errorResponse("Execution error: " + e.getMessage());
        }
    }

    public String validateCode(CodeSubmissionRequest request) {
        if (request == null) return "Request is null";
        String code = request.getCode() == null ? "" : request.getCode();
        String language = request.getLanguage() == null ? "" : request.getLanguage().toLowerCase();

        switch (language) {
            case "java":
                if (!code.contains("public static void main")) return "Java code must contain main method";
                if (!code.contains("public class")) return "Java code must contain public class";
                break;
            case "python":
                if (code.trim().isEmpty()) return "Python code cannot be empty";
                break;
            case "c":
                if (!code.contains("main(")) return "C code must contain main function";
                break;
        }
        return "Code validation passed";
    }

    private boolean containsRestrictedCode(String code) {
        if (code == null) return false;
        String[] restrictedKeywords = {
                "System.exit", "Runtime.getRuntime", "ProcessBuilder", "java.io.File",
                "java.nio.file", "Thread.sleep", "while(true)", "for(;;)"
        };
        for (String keyword : restrictedKeywords) if (code.contains(keyword)) return true;
        return false;
    }

    // --- Java Execution ---
    private CodeExecutionResponse executeJavaCode(String code, String programInput) throws Exception {
        long startTime = System.currentTimeMillis();
        String className = extractClassName(code);
        if (className == null) return errorResponse("No public class found");

        Path tempDir = Files.createTempDirectory("java_exec_");
        try {
            Path javaFile = tempDir.resolve(className + ".java");
            Files.write(javaFile, code.getBytes());

            Process compile = new ProcessBuilder("javac", javaFile.toString())
                    .directory(tempDir.toFile())
                    .redirectErrorStream(true)
                    .start();

            if (!compile.waitFor(MAX_EXECUTION_TIME, TimeUnit.SECONDS)) {
                compile.destroyForcibly();
                return errorResponse("Java compilation timeout");
            }

            if (compile.exitValue() != 0) return errorResponse("Java compilation error:\n" + readProcessOutput(compile));

            Process exec = new ProcessBuilder("java", "-cp", tempDir.toString(), className)
                    .directory(tempDir.toFile())
                    .start();

            writeProgramInput(exec, programInput);

            if (!exec.waitFor(MAX_EXECUTION_TIME, TimeUnit.SECONDS)) {
                exec.destroyForcibly();
                return errorResponse("Java execution timeout");
            }

            String output = readProcessOutput(exec);
            String errorOutput = readProcessError(exec);

            return buildResponse(exec.exitValue(), output, errorOutput, startTime);
        } finally {
            try { deleteDirectory(tempDir); } catch (IOException ignored) {}
        }
    }

    // --- Python Execution ---
    private CodeExecutionResponse executePythonCode(String code, String programInput) throws Exception {
        long startTime = System.currentTimeMillis();
        Path tempFile = Files.createTempFile("python_exec_", ".py");
        try {
            Files.write(tempFile, code.getBytes());

            Process process;
            try {
                process = new ProcessBuilder("python", "-S", tempFile.toString())
                        .redirectErrorStream(false)
                        .start();
            } catch (IOException e) {
                process = new ProcessBuilder("python3", "-S", tempFile.toString())
                        .redirectErrorStream(false)
                        .start();
            }

            writeProgramInput(process, programInput);

            if (!process.waitFor(MAX_EXECUTION_TIME, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return errorResponse("Python execution timeout");
            }

            String output = readProcessOutput(process);
            String errorOutput = readProcessError(process);

            return buildResponse(process.exitValue(), output, errorOutput, startTime);
        } finally {
            try { Files.deleteIfExists(tempFile); } catch (IOException ignored) {}
        }
    }

    // --- C Execution ---
    private CodeExecutionResponse executeCCode(String code, String programInput) throws Exception {
        long startTime = System.currentTimeMillis();
        Path tempDir = Files.createTempDirectory("c_exec_");
        try {
            Path sourceFile = tempDir.resolve("program.c");
            Path exeFile = tempDir.resolve("program.exe");
            Files.write(sourceFile, code.getBytes());

            Process compile = null;
            String msysGcc = "C:\\msys64\\mingw64\\bin\\gcc.exe";
            try {
                ProcessBuilder compilePb;
                if (Files.exists(Path.of(msysGcc))) {
                    compilePb = new ProcessBuilder(msysGcc, "-Wall", "-Wextra", "-std=c11", sourceFile.toString(), "-o", exeFile.toString());
                } else {
                    compilePb = new ProcessBuilder("gcc", "-Wall", "-Wextra", "-std=c11", sourceFile.toString(), "-o", exeFile.toString());
                }
                compilePb.directory(tempDir.toFile());
                compilePb.redirectErrorStream(true);
                compile = compilePb.start();

                if (!compile.waitFor(MAX_EXECUTION_TIME, TimeUnit.SECONDS)) {
                    compile.destroyForcibly();
                    String out = readProcessOutputQuiet(compile);
                    return errorResponse("C compilation timeout\n" + out);
                }

                String compileOutput = readProcessOutput(compile);
                if (compile.exitValue() != 0) return errorResponse("C compilation error (exit " + compile.exitValue() + "):\n" + compileOutput);

            } catch (IOException ioe) {
                if (compile != null) try { compile.destroyForcibly(); } catch (Exception ignored) {}
                return errorResponse("Failed to start C compiler. Ensure 'gcc' or msys2 is installed. Error: " + ioe.getMessage());
            }

            Process exec = new ProcessBuilder(exeFile.toString()).directory(tempDir.toFile()).start();
            writeProgramInput(exec, programInput);

            if (!exec.waitFor(MAX_EXECUTION_TIME, TimeUnit.SECONDS)) {
                exec.destroyForcibly();
                return errorResponse("C execution timeout");
            }

            String output = readProcessOutput(exec);
            String errorOutput = readProcessError(exec);

            return buildResponse(exec.exitValue(), output, errorOutput, startTime);
        } finally {
            try { deleteDirectory(tempDir); } catch (IOException ignored) {}
        }
    }

    // --- Shared Utilities ---
    private void writeProgramInput(Process process, String programInput) throws IOException {
        if (programInput != null && !programInput.isBlank()) {
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
                for (String line : programInput.split("\n")) {
                    writer.write(line);
                    writer.newLine(); // important for proper input
                    writer.flush();
                }
            } catch (IOException ignored) {}
        }
    }

    private CodeExecutionResponse buildResponse(int exitCode, String output, String errorOutput, long startTime) {
        CodeExecutionResponse response = new CodeExecutionResponse();
        response.setOutput(output == null ? "" : output);
        response.setErrorOutput(errorOutput == null ? "" : errorOutput);
        response.setExitCode(exitCode);
        response.setExecutionTime(System.currentTimeMillis() - startTime);
        response.setMemoryUsed(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        response.setSuccess(exitCode == 0);
        return response;
    }

    private String extractClassName(String code) {
        if (code == null) return null;
        for (String line : code.split("\\n")) {
            line = line.trim();
            if (line.startsWith("public class ")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 3) return parts[2].replaceAll("[{].*", "");
            }
        }
        return null;
    }

    private String readProcessOutput(Process process) throws IOException {
        if (process == null) return "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) output.append(line).append("\n");
            return output.toString();
        }
    }

    private String readProcessError(Process process) throws IOException {
        if (process == null) return "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
            StringBuilder error = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Picked up JAVA_TOOL_OPTIONS")) continue;
                if (line.toLowerCase().contains("could not find platform independent libraries")) continue;
                error.append(line).append("\n");
            }
            return error.toString();
        }
    }

    private String readProcessOutputQuiet(Process process) {
        try { return readProcessOutput(process); } catch (IOException e) { return ""; }
    }

    private void deleteDirectory(Path dir) throws IOException {
        if (dir == null) return;
        if (Files.exists(dir)) {
            Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try { Files.delete(path); } catch (IOException ignored) {}
                    });
        }
    }

    private CodeExecutionResponse errorResponse(String errorMsg) {
        CodeExecutionResponse response = new CodeExecutionResponse();
        response.setOutput("");
        response.setErrorOutput(errorMsg == null ? "" : errorMsg);
        response.setExitCode(-1);
        response.setExecutionTime(0L);
        response.setMemoryUsed(0L);
        response.setSuccess(false);
        return response;
    }
}
