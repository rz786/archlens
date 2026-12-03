package io.archlens.logging;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.OutputStreamAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.layout.template.json.JsonTemplateLayout;

/**
 * Captures JSON log output for one logger name using the production event template.
 */
final class JsonLogCapture implements AutoCloseable {

    static final String EVENT_TEMPLATE_URI = "classpath:archlens-log-layout.json";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final LoggerContext context;
    private final String loggerName;
    private final OutputStreamAppender appender;

    private JsonLogCapture(String loggerName) {
        this.context = (LoggerContext) LogManager.getContext(false);
        this.loggerName = loggerName;
        Configuration configuration = context.getConfiguration();
        JsonTemplateLayout layout = JsonTemplateLayout.newBuilder()
                .setConfiguration(configuration)
                .setEventTemplateUri(EVENT_TEMPLATE_URI)
                .build();
        this.appender = OutputStreamAppender.newBuilder()
                .setName("capture-" + loggerName)
                .setTarget(output)
                .setLayout(layout)
                .build();
        appender.start();
        LoggerConfig loggerConfig = new LoggerConfig(loggerName, Level.ALL, false);
        loggerConfig.addAppender(appender, null, null);
        configuration.addLogger(loggerName, loggerConfig);
        context.updateLoggers();
    }

    static JsonLogCapture forLogger(String loggerName) {
        return new JsonLogCapture(loggerName);
    }

    List<JsonNode> records() {
        String text = output.toString(StandardCharsets.UTF_8);
        return text.lines()
                .filter(line -> !line.isBlank())
                .map(JsonLogCapture::parse)
                .toList();
    }

    JsonNode singleRecord() {
        List<JsonNode> records = records();
        if (records.size() != 1) {
            throw new AssertionError("Expected exactly one log record but found " + records.size());
        }
        return records.getFirst();
    }

    private static JsonNode parse(String line) {
        try {
            return MAPPER.readTree(line);
        } catch (Exception e) {
            throw new AssertionError("Log line is not valid JSON: " + line, e);
        }
    }

    @Override
    public void close() {
        context.getConfiguration().removeLogger(loggerName);
        context.updateLoggers();
        appender.stop();
    }
}
