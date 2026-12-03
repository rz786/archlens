package io.archlens.logging;

/**
 * Names of the contextual structured log fields defined by the engineering standards.
 */
public final class LogFields {

    /** Stable event identifier, supplied as an SLF4J key-value pair. */
    public static final String EVENT = "event";

    /** Analysis correlation identifier, supplied through {@link AnalysisLogScope}. */
    public static final String ANALYSIS_ID = "analysisId";

    private LogFields() {
    }
}
