package dev.lab;

import com.fasterxml.jackson.databind.*;
import com.networknt.schema.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.exception.*;
import static org.springframework.http.HttpStatus.*;

@RestController
public class Analyzer {
    record Input(String resume) {}
    private final Model model;
    private final ObjectMapper json;
    private final JsonSchema schema = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7)
        .getSchema(Analyzer.class.getResourceAsStream("/skills.schema.json"));

    Analyzer(Model model, ObjectMapper json) {
        this.model = model;
        this.json = json;
    }

    @PostMapping("/analyze")
    public JsonNode analyze(@RequestBody Input input) {
        String text = input.resume();
        if (text == null || text.isBlank() || text.length() > 12000)
            throw new ResponseStatusException(BAD_REQUEST, "Supply 1 to 12000 characters");
        try {
            var result = json.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .readTree(model.extract(text));
            if (result == null || !schema.validate(result).isEmpty())
                throw new IllegalArgumentException();
            var seen = new HashSet<String>();
            for (var item : result.path("skills")) {
                var name = item.path("name").asText();
                var quote = item.path("evidence").asText();
                if (!seen.add(name) || !text.contains(quote) || !Model.contains(quote, name))
                    throw new IllegalArgumentException();
            }
            return result;
        } catch (ApiCallTimeoutException | ApiCallAttemptTimeoutException | java.net.SocketTimeoutException e) {
            throw new ResponseStatusException(GATEWAY_TIMEOUT, "Model timed out");
        } catch (Exception e) {
            throw new ResponseStatusException(BAD_GATEWAY, "Model failed or returned invalid evidence");
        }
    }
}
