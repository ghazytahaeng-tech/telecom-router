package com.slicce.router;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MessageRouterTest {

    private MessageRouter router;

    private static final String SAMPLE_JSON = """
        {
          "rules": [
            { "id": 10, "from": "+33123456789", "to": "*",       "destination": "smpp://gw-a",       "enabled": false },
            { "id": 20, "from": "*",            "to": "+3312*",  "destination": "smpp://gw-b",       "enabled": true  },
            { "id": 20, "from": "+441234*",     "to": "*",       "destination": "http://api-c/sms",  "enabled": true  },
            { "id": 30, "from": "*",            "to": "*",       "destination": "smpp://gw-default", "enabled": true  },
            { "id": 5,  "from": "+33999",       "to": "+33888",  "destination": "http://api-vip/sms","enabled": true  }
          ]
        }
        """;

    @BeforeEach
    void setUp() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, List<Rule>> root = mapper.readValue(SAMPLE_JSON, new TypeReference<>() {});
        List<Rule> rules = root.get("rules");
        router = new MessageRouter(rules);
    }

    @ParameterizedTest(name = "from: {0}, to: {1} -> expected: {2}")
    @CsvSource({
            "+33999,      +33888,    http://api-vip/sms",
            "+33123456789, +33777000, smpp://gw-default",
            "+441234999,   +33121000, smpp://gw-b",
            "+15550001,    +15550002, smpp://gw-default"
    })
    @DisplayName("Sample test cases provided in prompt")
    void testSampleMessages(String from, String to, String expectedDestination) {
        Optional<String> result = router.findDestination(new Message(from.trim(), to.trim()));
        assertTrue(result.isPresent());
        assertEquals(expectedDestination, result.get());
    }

    @Test
    @DisplayName("Disabled rules (e.g. ID 10) are skipped")
    void testDisabledRuleSkipped() {
        Optional<String> result = router.findDestination(new Message("+33123456789", "+999999"));
        assertTrue(result.isPresent());
        assertEquals("smpp://gw-default", result.get());
    }

    @Test
    @DisplayName("Returns empty when no rules match (no catch-all rule)")
    void testNoMatchWithoutCatchAll() {
        List<Rule> rules = List.of(
                new Rule(5, "+33999", "+33888", "http://api-vip/sms", true)
        );
        MessageRouter restrictedRouter = new MessageRouter(rules);

        Optional<String> result = restrictedRouter.findDestination(new Message("+15550001", "+15550002"));
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Duplicate IDs maintain definition order (stable sorting)")
    void testDuplicateIdOrder() {
        Optional<String> result = router.findDestination(new Message("+441234999", "+33121000"));
        assertTrue(result.isPresent());
        assertEquals("smpp://gw-b", result.get());
    }

    @Test
    @DisplayName("Null message or null parameters return safely")
    void testNullHandling() {
        assertFalse(router.findDestination(null).isPresent());
        assertFalse(router.findDestination(new Message(null, "+33123")).isPresent());
    }
}