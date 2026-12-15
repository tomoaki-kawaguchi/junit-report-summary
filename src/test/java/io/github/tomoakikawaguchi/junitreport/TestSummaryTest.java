package io.github.tomoakikawaguchi.junitreport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TestSummaryTest {

    @Test
    void passedIsTotalMinusFailuresErrorsAndSkipped() {
        TestSummary summary = new TestSummary(120, 3, 1, 1, 12.34);

        assertEquals(115, summary.passed());
    }

    @Test
    void passRateIsZeroWhenThereAreNoTests() {
        TestSummary summary = new TestSummary(0, 0, 0, 0, 0.0);

        assertEquals(0.0, summary.passRate());
    }

    @Test
    void passRateIsOneHundredWhenAllTestsPass() {
        TestSummary summary = new TestSummary(1, 0, 0, 0, 1.0);

        assertEquals(100.0, summary.passRate());
    }

    @Test
    void passRateKeepsDecimalPlaces() {
        TestSummary summary = new TestSummary(3, 1, 0, 0, 1.0);

        assertEquals(66.67, summary.passRate(), 0.01);
    }
}