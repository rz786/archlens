package io.archlens.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;

class AnalysisLogScopeTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void setsAnalysisIdWhileOpenAndRemovesItWhenClosed() {
        try (AnalysisLogScope ignored = AnalysisLogScope.open("analysis-1")) {
            assertEquals("analysis-1", MDC.get(LogFields.ANALYSIS_ID));
        }
        assertNull(MDC.get(LogFields.ANALYSIS_ID));
    }

    @Test
    void nestedScopeRestoresOuterAnalysisId() {
        try (AnalysisLogScope outer = AnalysisLogScope.open("outer")) {
            try (AnalysisLogScope inner = AnalysisLogScope.open("inner")) {
                assertEquals("inner", MDC.get(LogFields.ANALYSIS_ID));
            }
            assertEquals("outer", MDC.get(LogFields.ANALYSIS_ID));
        }
        assertNull(MDC.get(LogFields.ANALYSIS_ID));
    }

    @Test
    void restoresAnalysisIdWhenBlockThrows() {
        try (AnalysisLogScope outer = AnalysisLogScope.open("outer")) {
            assertThrows(IllegalStateException.class, () -> {
                try (AnalysisLogScope inner = AnalysisLogScope.open("inner")) {
                    throw new IllegalStateException("analysis failed");
                }
            });
            assertEquals("outer", MDC.get(LogFields.ANALYSIS_ID));
        }
        assertNull(MDC.get(LogFields.ANALYSIS_ID));
    }

    @Test
    void closeIsIdempotent() {
        try (AnalysisLogScope outer = AnalysisLogScope.open("outer")) {
            AnalysisLogScope inner = AnalysisLogScope.open("inner");
            inner.close();
            MDC.put(LogFields.ANALYSIS_ID, "changed-after-close");
            inner.close();
            assertEquals("changed-after-close", MDC.get(LogFields.ANALYSIS_ID));
        }
        assertNull(MDC.get(LogFields.ANALYSIS_ID));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsMissingAnalysisId(String analysisId) {
        assertThrows(IllegalArgumentException.class, () -> AnalysisLogScope.open(analysisId));
        assertNull(MDC.get(LogFields.ANALYSIS_ID));
    }
}
