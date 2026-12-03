package io.archlens.logging;

import org.slf4j.MDC;

/**
 * Binds an {@code analysisId} to the current thread's logging context for the lifetime of a
 * try-with-resources block and restores the previous value when closed.
 *
 * <p>Scopes are thread-confined: open and close a scope on the same thread, and open a new scope
 * on any other thread, such as an executor task, that must log with the same {@code analysisId}.
 * Nested scopes must be closed in reverse order of opening, as try-with-resources does.
 */
public final class AnalysisLogScope implements AutoCloseable {

    private final String previousAnalysisId;
    private boolean closed;

    private AnalysisLogScope(String previousAnalysisId) {
        this.previousAnalysisId = previousAnalysisId;
    }

    /**
     * Opens a scope that sets {@code analysisId} for the current thread.
     *
     * @param analysisId analysis correlation identifier; must not be blank
     * @return scope that restores the previous identifier when closed
     * @throws IllegalArgumentException if {@code analysisId} is null or blank
     */
    public static AnalysisLogScope open(String analysisId) {
        if (analysisId == null || analysisId.isBlank()) {
            throw new IllegalArgumentException("analysisId must not be null or blank");
        }
        String previous = MDC.get(LogFields.ANALYSIS_ID);
        MDC.put(LogFields.ANALYSIS_ID, analysisId);
        return new AnalysisLogScope(previous);
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (previousAnalysisId == null) {
            MDC.remove(LogFields.ANALYSIS_ID);
        } else {
            MDC.put(LogFields.ANALYSIS_ID, previousAnalysisId);
        }
    }
}
