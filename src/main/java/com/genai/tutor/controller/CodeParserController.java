package com.genai.tutor.controller;

import com.genai.tutor.service.CodeParserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/parser")
@CrossOrigin(origins = "*")
public class CodeParserController {

    private final CodeParserService parserService;

    public CodeParserController(CodeParserService parserService) {
        this.parserService = parserService;
    }

    @PostMapping("/extract-inputs")
    public ResponseEntity<Map<String, Object>> extractInputs(@RequestBody Map<String, String> payload) {
        String language = payload.get("language");
        String code = payload.get("code");

        List<String> inputs = parserService.extractInputs(language, code);

        Map<String, Object> response = new HashMap<>();
        response.put("count", inputs.size());
        response.put("inputs", inputs);

        return ResponseEntity.ok(response);
    }
}
