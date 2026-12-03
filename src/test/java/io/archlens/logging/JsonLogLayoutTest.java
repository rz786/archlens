package io.archlens.logging;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

class JsonLogLayoutTest {

    private static final String UNSPECIFIED_EVENT = "unspecified";
    private static final List<String> MANDATORY_FIELDS =
            List.of("timestamp", "level", "service", "logger", "event", "message");

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void rendersMandatoryFieldsWithExplicitEvent(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            Logger logger = LoggerFactory.getLogger(loggerName);

            logger.atInfo()
                    .addKeyValue(LogFields.EVENT, "analysis.started")
                    .log("Analysis started for {} files", 3);

            JsonNode record = capture.singleRecord();
            assertEquals("INFO", record.path("level").asText());
            assertEquals("archlens", record.path("service").asText());
            assertEquals(loggerName, record.path("logger").asText());
            assertEquals("analysis.started", record.path("event").asText());
            assertEquals("Analysis started for 3 files", record.path("message").asText());

            String timestamp = record.path("timestamp").asText();
            assertTrue(timestamp.endsWith("Z"), "timestamp must be UTC: " + timestamp);
            assertDoesNotThrow(() -> Instant.parse(timestamp));
        }
    }

    @Test
    void defaultsEventWhenNotSupplied(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            LoggerFactory.getLogger(loggerName).info("plain");

            assertEquals(UNSPECIFIED_EVENT, capture.singleRecord().path("event").asText());
        }
    }

    @Test
    void eventKeyValueDoesNotLeakIntoThreadContext(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            Logger logger = LoggerFactory.getLogger(loggerName);

            logger.atInfo().addKeyValue(LogFields.EVENT, "analysis.started").log("first");
            logger.info("second");

            assertNull(MDC.get(LogFields.EVENT));
            var records = capture.records();
            assertEquals("analysis.started", records.get(0).path("event").asText());
            assertEquals(UNSPECIFIED_EVENT, records.get(1).path("event").asText(),
                    "event must not leak into later records");
        }
    }

    @Test
    void thirdPartyRecordsConformToRequiredStructure() {
        String loggerName = "org.example.thirdparty.Library";
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            LogManager.getLogger(loggerName)
                    .warn("library warning", new IllegalArgumentException("bad input"));

            JsonNode record = capture.singleRecord();
            for (String field : MANDATORY_FIELDS) {
                assertTrue(record.hasNonNull(field), "missing mandatory field " + field + ": " + record);
            }
            assertEquals("WARN", record.path("level").asText());
            assertEquals(loggerName, record.path("logger").asText());
            assertEquals(UNSPECIFIED_EVENT, record.path("event").asText());
            assertEquals("library warning", record.path("message").asText());
            assertFalse(record.has("analysisId"), record.toString());
            assertEquals(IllegalArgumentException.class.getName(),
                    record.path("exception").path("type").asText());
        }
    }

    @Test
    void includesAnalysisIdWithinScopeOnly(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            Logger logger = LoggerFactory.getLogger(loggerName);

            try (AnalysisLogScope ignored = AnalysisLogScope.open("analysis-42")) {
                logger.info("inside");
            }
            logger.info("outside");

            var records = capture.records();
            assertEquals("analysis-42", records.get(0).path("analysisId").asText());
            assertFalse(records.get(1).has("analysisId"), "analysisId must be omitted outside a scope");
        }
    }

    @Test
    void omitsAnalysisIdAndExceptionWhenNotApplicable(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            LoggerFactory.getLogger(loggerName).info("plain");

            JsonNode record = capture.singleRecord();
            for (String field : MANDATORY_FIELDS) {
                assertTrue(record.hasNonNull(field), "missing mandatory field " + field + ": " + record);
            }
            assertFalse(record.has("analysisId"), record.toString());
            assertFalse(record.has("exception"), record.toString());
        }
    }

    @Test
    void rendersStructuredException(TestInfo testInfo) {
        String loggerName = loggerName(testInfo);
        try (JsonLogCapture capture = JsonLogCapture.forLogger(loggerName)) {
            Logger logger = LoggerFactory.getLogger(loggerName);

            logger.atError()
                    .addKeyValue(LogFields.EVENT, "analysis.failed")
                    .setCause(new IllegalStateException("parse failure"))
                    .log("Analysis failed");

            JsonNode record = capture.singleRecord();
            assertEquals("analysis.failed", record.path("event").asText());
            JsonNode exception = record.path("exception");
            assertEquals(IllegalStateException.class.getName(), exception.path("type").asText());
            assertEquals("parse failure", exception.path("message").asText());
            assertTrue(exception.path("stackTrace").asText().contains("JsonLogLayoutTest"));
        }
    }

    private static String loggerName(TestInfo testInfo) {
        return "io.archlens.test." + testInfo.getTestMethod().orElseThrow().getName();
    }
}
