package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

// JUnit / Surefire のテスト結果XML（TEST-*.xml）を読み取る
public class ReportParser {

    // XML 1つの集計値（testsuite 要素の属性）を読む
    public TestSummary parse(Path file) throws Exception {
        Element suite = openSuite(file);

        int total = Integer.parseInt(suite.getAttribute("tests"));
        int failures = Integer.parseInt(suite.getAttribute("failures"));
        int errors = Integer.parseInt(suite.getAttribute("errors"));
        int skipped = Integer.parseInt(suite.getAttribute("skipped"));
        double timeSeconds = Double.parseDouble(suite.getAttribute("time"));

        return new TestSummary(total, failures, errors, skipped, timeSeconds);
    }

    // フォルダ内の全XMLの集計値を合計する
    public TestSummary parseDirectory(Path directory) throws Exception {
        TestSummary sum = new TestSummary(0, 0, 0, 0, 0.0);

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")) {
            for (Path file : files) {
                sum = sum.plus(parse(file));
            }
        }
        return sum;
    }

    // XML 1つから、失敗・エラーになったテストの一覧を返す
    public List<FailedTest> parseFailedTests(Path file) throws Exception {
        List<FailedTest> failedTests = new ArrayList<>();

        NodeList testCases = openSuite(file).getElementsByTagName("testcase");
        for (int i = 0; i < testCases.getLength(); i++) {
            Element testCase = (Element) testCases.item(i);
            Element problem = findProblem(testCase);
            if (problem != null) {
                failedTests.add(new FailedTest(
                        testCase.getAttribute("classname"),
                        testCase.getAttribute("name"),
                        problem.getAttribute("message")));
            }
        }
        return failedTests;
    }

    // フォルダ内の全XMLから、失敗・エラーになったテストを集める
    public List<FailedTest> parseFailedTestsInDirectory(Path directory) throws Exception {
        List<FailedTest> failedTests = new ArrayList<>();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")) {
            for (Path file : files) {
                failedTests.addAll(parseFailedTests(file));
            }
        }
        return failedTests;
    }

    // XML 1つから、全テストの実行時間を返す
    public List<TestCaseTime> parseTestTimes(Path file) throws Exception {
        List<TestCaseTime> times = new ArrayList<>();

        NodeList testCases = openSuite(file).getElementsByTagName("testcase");
        for (int i = 0; i < testCases.getLength(); i++) {
            Element testCase = (Element) testCases.item(i);
            times.add(new TestCaseTime(
                    testCase.getAttribute("classname"),
                    testCase.getAttribute("name"),
                    Double.parseDouble(testCase.getAttribute("time"))));
        }
        return times;
    }

    // フォルダ内の全XMLから、実行時間の長いテストを上位 limit 件まで返す
    public List<TestCaseTime> findSlowestTests(Path directory, int limit) throws Exception {
        List<TestCaseTime> all = new ArrayList<>();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")) {
            for (Path file : files) {
                all.addAll(parseTestTimes(file));
            }
        }

        all.sort(Comparator.comparingDouble(TestCaseTime::timeSeconds).reversed());
        // テストが limit 件より少ない場合は、全件を返す
        return all.subList(0, Math.min(limit, all.size()));
    }

    private Element openSuite(Path file) throws Exception {
        try {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(file.toFile());
            return document.getDocumentElement();
        } catch (SAXException e) {
            // どのファイルが壊れているか分かるよう、ファイル名を付けて投げ直す
            throw new IllegalArgumentException("Invalid XML file: " + file, e);
        }
    }

    // testcase 内の failure を優先して返し、なければ error を返す（どちらもなければ null）
    private Element findProblem(Element testCase) {
        Element failure = (Element) testCase.getElementsByTagName("failure").item(0);
        if (failure != null) {
            return failure;
        }
        return (Element) testCase.getElementsByTagName("error").item(0);
    }
}