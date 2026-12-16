package dev.lab;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
class Comparison {
    record Request(String resume, String jobDescription) {}
    record Coverage(List<String> matched, List<String> missing, Integer coveragePercent,
                    List<String> questions) {}

    private final Analyzer analyzer;

    Comparison(Analyzer analyzer) {
        this.analyzer = analyzer;
    }

    @PostMapping("/compare")
    Coverage compare(@RequestBody Request request) {
        String job = request.jobDescription();
        if (job == null || job.isBlank() || job.length() > 12000)
            throw new ResponseStatusException(BAD_REQUEST, "Supply a job description");
        var skills = analyzer.analyze(new Analyzer.Input(request.resume())).findValuesAsText("name");
        var required = Model.SKILLS.stream().filter(s -> Model.contains(job, s)).toList();
        var matched = required.stream().filter(skills::contains).toList();
        var missing = required.stream().filter(s -> !skills.contains(s)).toList();
        Integer percent = required.isEmpty() ? null : Math.round(100f * matched.size() / required.size());
        var questions = missing.stream()
            .map(s -> "How would you introduce " + s + " into a service and verify its behavior?")
            .toList();
        return new Coverage(matched, missing, percent, questions);
    }
}
