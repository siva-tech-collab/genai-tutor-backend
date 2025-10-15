package com.genai.tutor.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class CodeParserService {

    public List<String> extractInputs(String language, String code) {
        List<String> inputs = new ArrayList<>();

        if (language.equalsIgnoreCase("java")) {
            // Detect Scanner usage (basic version)
            Pattern pattern = Pattern.compile("sc\\.next(\\w+)\\s*\\(\\)");
            Matcher matcher = pattern.matcher(code);
            while (matcher.find()) {
                String type = matcher.group(1);
                inputs.add(type);
            }
        } 
        else if (language.equalsIgnoreCase("python")) {
            // Detect input() or int(input())
            Pattern pattern = Pattern.compile("(input\\(\\))|(int\\(input\\(\\)\\))");
            Matcher matcher = pattern.matcher(code);
            while (matcher.find()) {
                inputs.add("input");
            }
        } 
        else if (language.equalsIgnoreCase("cpp") || language.equalsIgnoreCase("c++")) {
            // Detect std::cin >>
            Pattern pattern = Pattern.compile("cin\\s*>>");
            Matcher matcher = pattern.matcher(code);
            while (matcher.find()) {
                inputs.add("cin");
            }
        }

        return inputs;
    }
}
