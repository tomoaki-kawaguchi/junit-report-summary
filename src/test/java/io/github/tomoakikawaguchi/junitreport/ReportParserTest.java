package io.github.tomoakikawaguchi.junitreport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportParserTest{

    @Test
    void readsNumbersReport() throws Exception{
        ReportParser parser = new ReportParser();

        TestSummary summary = parser.parse(Path.of("src/test/resources/sample-report.xml"));

        assertEquals(new TestSummary(10, 1, 2, 3, 1.5), summary);
    }

    @Test
    void parseDirectoryAddsAllReports() throws Exception {
        ReportParser parser = new ReportParser();

        TestSummary summary = parser.parseDirectory(Path.of("src/test/resources/reports"));

        assertEquals(new TestSummary(14, 1, 2, 3, 2.0),summary);
    }
    @Test
    void findFailedAndErrorTests() throws Exception {
        // 準備：読み取り係を用意する
        ReportParser parser = new ReportParser();

        // 実行：成功1件、失敗1件、エラー1件のXMLを読ませる
        List<FailedTest> failedTests = parser.parseFailedTests(Path.of("src/test/resources/failed-report.xml"));

        // 確認：成功した add は入らず、失敗とエラーの2件だけが入る
        assertEquals(List.of(
                new FailedTest("CalculatorTest", "divide", "expected 2 but was 3"),
                new FailedTest("CalculatorTest", "divideByZero", "/ by zero")), failedTests);
    }
    @Test
    void parseFailedTestsInDirectoryCollectsAllFailures() throws Exception{
        ReportParser parser = new ReportParser();

        List<FailedTest> failedTests = parser.parseFailedTestsInDirectory(Path.of("src/test/resources/failed-reports"));

        assertEquals(2, failedTests.size());   // 失敗1件 + エラー1件
    }
    @Test
    void brokenXmlThrowsException() {
        ReportParser parser = new ReportParser();

        // 壊れたXMLを読むと、IllegalArgumentException が投げられることを確かめる
        assertThrows(IllegalArgumentException.class,
            () -> parser.parse(Path.of("src/test/resources/broken-reports/TEST-Broken.xml")));
    }
    @Test
    void parseTestTimesReadsAllTestCases() throws Exception {
        ReportParser parser = new ReportParser();

        List<TestCaseTime> times = parser.parseTestTimes(Path.of("src/test/resources/slow-reports/TEST-Slow.xml"));

        assertEquals(7, times.size());                                       // 7件すべて読めている
        assertEquals(new TestCaseTime("SlowTest", "testA", 0.1), times.get(0)); // 1件目の中身も正しい
    }
    @Test
    void findSlowestTestsReturnsTop5InOrder() throws Exception {
        ReportParser parser = new ReportParser();

        List<TestCaseTime> slowest = parser.findSlowestTests(Path.of("src/test/resources/slow-reports"), 5); 

        assertEquals(5, slowest.size());                                         // 7件のうち5件だけ
        assertEquals(new TestCaseTime("SlowTest", "testB", 0.7), slowest.get(0)); // 1位は一番遅い testB
        assertEquals(new TestCaseTime("SlowTest", "testC", 0.3), slowest.get(4)); // 5位は testC
    }
}