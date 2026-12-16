package dev.lab;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class AnalyzerTest {
    final ObjectMapper mapper = new ObjectMapper();
    final Analyzer.Input input = new Analyzer.Input("Built Java APIs.");

    @TestFactory
    List<DynamicTest> labeledExamples() throws Exception {
        var tests = new ArrayList<DynamicTest>();
        var api = new Analyzer(new LocalModel(mapper), mapper);
        for (var row : mapper.readTree(Files.readString(Path.of("src/test/resources/cases.json")))) {
            var text = row.get("resume").asText();
            tests.add(DynamicTest.dynamicTest(text, () -> {
                var result = api.analyze(new Analyzer.Input(text));
                assertEquals(new TreeSet<>(Arrays.asList(mapper.convertValue(row.get("expected"), String[].class))),
                    new TreeSet<>(result.findValuesAsText("name")));
            }));
        }
        return tests;
    }

    void check(Model model, Analyzer.Input request, int status) {
        var error = assertThrows(ResponseStatusException.class, () -> new Analyzer(model, mapper).analyze(request));
        assertEquals(status, error.getStatusCode().value());
    }
    @Test void timeout() { check(t -> {throw new java.net.SocketTimeoutException();}, input, 504); }
    @Test void invalidShape() { check(t -> "{}", input, 502); }
    @Test void inventedEvidence() {
        check(t -> """
            {"skills":[{"name":"Java","evidence":"Java expert"}]}
            """, input, 502);
    }
    @Test void blank() { check(t -> fail(), new Analyzer.Input(" "), 400); }
    @Test void tooLong() { check(t -> fail(), new Analyzer.Input("x".repeat(12001)), 400); }
}
