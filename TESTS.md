# Verification record

The Java 21 build passed 18 tests with Maven 3.9.9 and the default local extractor.

| Check | Result | What it exercises |
| --- | --- | --- |
| Labeled résumés | 10/10 | Exact skill sets including a JavaScript distractor |
| Failure handling | 5/5 | Blank and oversized input, invalid shape, fabricated evidence and timeout |
| Spring MVC comparison | 3/3 | Repeated job terms, unknown skills and a missing job description |
| HTTP against the packaged application | 10/10 | All ten cases accepted with exact skill sets |

Run `mvn clean verify` to repeat the automated suite. Start the server with `mvn spring-boot:run`, then run `python evaluate.py` from a second terminal. The HTTP check uses the server's active profile. CI only runs Maven. Bedrock quality, throughput and cloud cost still need separate measurements.
