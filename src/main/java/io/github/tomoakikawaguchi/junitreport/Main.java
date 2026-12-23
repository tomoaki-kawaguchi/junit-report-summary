package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.Path;
import java.util.List;
import java.nio.file.Files;

public class Main {

    public static void main(String[] args) throws Exception{
        if (args.length == 0) {
            System.out.println("Usage: junit-report-summary <report-directory>");
            return;
        }
        // 指定されたフォルダが存在しなければ、メッセージを出して終わる
        Path directory = Path.of(args[0]);
        if (!Files.isDirectory(directory)){
            System.err.println("Error: directory not found: " + directory);
            System.exit(2);
        }

        ReportParser parser = new ReportParser();
        // XMLが壊れていたら、メッセージを出して終わる
        TestSummary summary;
        try{
            summary = parser.parseDirectory(directory);
        }catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
            return;
        }

        // テスト結果が1件もなければ、メッセージを出して終わる
        if (summary.total() == 0) {
            System.err.println("Error: no test results found in: " + directory);
            System.exit(2);
        }

        System.out.printf("Tests: %d   Passed: %d   Failed: %d  Errors: %d  Skipped: %d%n",
                summary.total(), summary.passed(), summary.failures(), summary.errors(), summary.skipped());
        System.out.printf("Pass rate: %.1f%%   Time: %.2fs%n",
                summary.passRate(), summary.timeSeconds());
        // 失敗したテストの一覧を表示する
        List<FailedTest> failedTests = parser.parseFailedTestsInDirectory(directory);
        if (!failedTests.isEmpty()) {
            System.out.println();
            System.out.println("Failed tests:");
            for (FailedTest test : failedTests){
                System.out.printf("  - %s#%s : %s%n", test.className(), test.testName(), test.message());
            }
        }
        // 実行時間の長いテストを、上位5件まで表示する
        List<TestCaseTime> slowest = parser.findSlowestTests(directory, 5);
        System.out.println();
        System.out.println("Slowest tests:");
        for (TestCaseTime test : slowest){
            System.out.printf("  - %s#%s : %.2fs%n", test.className(), test.testName(), test.timeSeconds());
        }
        // 失敗があれば、終了コード1で終わる
        if (summary.hasFailures()) {
            System.exit(1);            
        }
    }
}