package dev.lab;

import java.util.*;
import java.util.regex.Pattern;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

interface Model {
    List<String> SKILLS = List.of("Java", "Spring Boot", "AWS", "Kafka", "Python",
        "Docker", "PostgreSQL", "Redis", "Kubernetes", "SQL");
    String extract(String resume) throws Exception;

    static boolean contains(String text, String skill) {
        return Pattern.compile("(?i)\\b" + Pattern.quote(skill) + "\\b").matcher(text).find();
    }
}

@Component
@Profile("!bedrock")
class LocalModel implements Model {
    private final ObjectMapper json;
    LocalModel(ObjectMapper json) { this.json = json; }

    public String extract(String resume) throws Exception {
        var matches = new ArrayList<Map<String,String>>();
        for (String skill : SKILLS) {
            resume.lines().filter(line -> Model.contains(line, skill)).findFirst()
                .ifPresent(line -> matches.add(Map.of("name", skill, "evidence", line)));
        }
        return json.writeValueAsString(Map.of("skills", matches));
    }
}
