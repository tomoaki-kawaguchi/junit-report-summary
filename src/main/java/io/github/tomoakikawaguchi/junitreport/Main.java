package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception{
        if (args.length == 0) {
            System.out.println("Usage: junit-report-summary <report-directory>");
            return;
        }

        ReportParser parser = new ReportParser();
        TestSummary summary = parser.parseDirectory(Path.of(args[0]));

        System.out.printf("Tests: %d   Passed: %d   Failed: %d  Errors: %d  Skipped: %d%n",
                summary.total(), summary.passed(), summary.failures(), summary.errors(), summary.skipped());
        System.out.printf("Pass rate: %.1f%%   Time: %.2fs%n",
                summary.passRate(), summary.timeSeconds());
        // 失敗したテストの一覧を表示する
        List<FailedTest> failedTests = parser.parseFailedTestsInDirectory(Path.of(args[0]));
        if (!failedTests.isEmpty()) {
            System.out.println();
            System.out.println("Failed tests:");
            for (FailedTest test : failedTests){
                System.out.printf("  - %s#%s : %s%n", test.className(), test.testName(), test.message());
            }
        }       
        // 失敗があれば、終了コード1で終わる
        if (summary.hasFailures()) {
            System.exit(1);            
        }
    }
}