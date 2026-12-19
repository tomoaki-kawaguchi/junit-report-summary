package io.github.tomoakikawaguchi.junitreport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.Transient;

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

    @Test
    void plusAddsEachCount (){
        TestSummary a = new TestSummary(4, 0, 0, 0, 0.5);
        TestSummary b = new TestSummary(10, 1, 2, 3, 1.5);

        assertEquals(new  TestSummary(14, 1, 2, 3, 2.0), a.plus(b));
    }

    @Test
    void hasFailuresWhenAnyTestFailedOrErrored(){
        assertTrue(new TestSummary(3, 1, 0, 0, 1.0).hasFailures());   // 失敗だけ
        assertTrue(new TestSummary(3, 0, 1, 0, 1.0).hasFailures());   // エラーだけ
        assertFalse(new TestSummary(3, 0, 0, 1, 1.0).hasFailures());  // スキップだけ
    }
}