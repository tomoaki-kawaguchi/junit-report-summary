package io.github.tomoakikawaguchi.junitreport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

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
}