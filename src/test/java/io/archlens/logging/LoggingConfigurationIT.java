package io.archlens.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.ConsoleAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.layout.template.json.JsonTemplateLayout;
import org.apache.logging.log4j.message.SimpleMessage;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * Verifies the packaged production logging configuration and SLF4J binding.
 */
class LoggingConfigurationIT {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void slf4jIsBoundToLog4j() {
        assertEquals("org.apache.logging.slf4j.Log4jLoggerFactory",
                LoggerFactory.getILoggerFactory().getClass().getName());
    }

    @Test
    void productionConfigurationWritesJsonToConsole() throws Exception {
        LoggerContext context = (LoggerContext) LogManager.getContext(false);
        Configuration configuration = context.getConfiguration();

        assertNotNull(configuration.getConfigurationSource().getLocation());
        assertTrue(configuration.getConfigurationSource().getLocation().endsWith("log4j2.xml"),
                configuration.getConfigurationSource().getLocation());
        assertEquals(Level.INFO, configuration.getRootLogger().getLevel());

        Map<String, Appender> appenders = configuration.getRootLogger().getAppenders();
        ConsoleAppender console = assertInstanceOf(ConsoleAppender.class, appenders.get("Console"));
        JsonTemplateLayout layout = assertInstanceOf(JsonTemplateLayout.class, console.getLayout());

        LogEvent event = Log4jLogEvent.newBuilder()
                .setLoggerName("io.archlens.it")
                .setLevel(Level.WARN)
                .setMessage(new SimpleMessage("configured"))
                .build();
        JsonNode record = MAPPER.readTree(layout.toSerializable(event));

        assertEquals("WARN", record.path("level").asText());
        assertEquals("archlens", record.path("service").asText());
        assertEquals("io.archlens.it", record.path("logger").asText());
        assertEquals("unspecified", record.path("event").asText());
        assertEquals("configured", record.path("message").asText());
        assertTrue(record.path("timestamp").asText().endsWith("Z"));
        assertFalse(record.has("analysisId"), record.toString());
        assertFalse(record.has("exception"), record.toString());
    }
}
