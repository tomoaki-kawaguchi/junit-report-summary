package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import java.util.Comparator;

public  class ReportParser{
    public TestSummary parse(Path file) throws Exception{
        //　１．ファイルを開く
        Element suite = openSuite(file);

        //　２．数字を取り出す
        int total = Integer.parseInt(suite.getAttribute("tests"));
        int failures = Integer.parseInt(suite.getAttribute("failures"));
        int errors = Integer.parseInt(suite.getAttribute("errors"));
        int skipped = Integer.parseInt(suite.getAttribute("skipped"));
        double timeSeconds = Double.parseDouble(suite.getAttribute("time"));

        //　３．　TestSummary に 入れて返す
        return new TestSummary(total, failures, errors, skipped, timeSeconds);
    }
    public TestSummary parseDirectory(Path directory) throws Exception {
        TestSummary sum = new TestSummary(0, 0 , 0, 0, 0.0);

        try(DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")){
            for (Path file : files){
                sum = sum.plus(parse(file));
            }
        }

        return sum;
    }
    private Element openSuite(Path file) throws Exception{
        try{
        
        Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(file.toFile());
                return document.getDocumentElement();
        } catch (SAXException e) {
            // XMLが壊れていたら、ファイル名入りの分かりやすいエラーに変える
            throw new IllegalArgumentException("Invalid XML file: " + file, e);
        }
    }
    // XMLを1つ読み、失敗・エラーになったテストの一覧を返す
    public List<FailedTest> parseFailedTests(Path file) throws Exception{
         // 見つけたテストを入れる、空のリストを用意する
        List<FailedTest> failedTests = new ArrayList<>();

        // <testcase> を全部取り出す
        NodeList testCases = openSuite(file).getElementsByTagName("testcase");

        // 0番目から順に、1件ずつ調べる
        for(int i = 0; i < testCases.getLength(); i++){
            // i番目の <testcase> を取り出す
            Element testCase = (Element) testCases.item(i);

            // 中の <failure> か <error> を探す（なければ null）
            Element problem = findProblem(testCase);

            // 見つかったときだけ、リストに追加する
            if(problem != null){
                failedTests.add(new FailedTest(
                        testCase.getAttribute("classname"),   // どのクラスの
                        testCase.getAttribute("name"),        // どのテストが
                        problem.getAttribute("message")));    // なぜ失敗したか
            }

        }
        // 集めた一覧を返す（失敗がなければ空のリスト）
        return failedTests;
    }

    // <testcase> の中から <failure> か <error> を探す。どちらもなければ null を返す
    private Element findProblem(Element testCase){
        // 最初の <failure> を取り出す（なければ null）
        Element failure = (Element) testCase.getElementsByTagName("failure").item(0);

        // <failure> があれば、それを返して終わる
        if(failure != null){
            return failure;
        }

        // なければ <error> を返す（これもなければ null）
        return (Element) testCase.getElementsByTagName("error").item(0);
    }
        // フォルダ内の全XMLから、失敗・エラーになったテストを集める
    public List<FailedTest> parseFailedTestsInDirectory(Path directory) throws Exception{
        List<FailedTest> failedTests = new ArrayList<>();

        try(DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")){
            for (Path file : files) {
                failedTests.addAll(parseFailedTests(file));   // 1ファイル分の一覧を、まとめて追加する
        }
    }
    
    return failedTests;
    }
    // XMLを1つ読み、全テストの実行時間を返す
    public List<TestCaseTime> parseTestTimes(Path file) throws Exception {
        List<TestCaseTime> times = new ArrayList<>();

        NodeList testCases = openSuite(file).getElementsByTagName("testcase");
        for(int i = 0; i < testCases.getLength(); i++){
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

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "TEST-*.xml")){
            for(Path file : files){
            all.addAll(parseTestTimes(file));
            }
        }
        // 実行時間の長い順に並べ替える
        all.sort(Comparator.comparingDouble(TestCaseTime::timeSeconds).reversed());

        // 先頭から limit 件だけ取り出す（全体が limit 件より少なければ全部）
        return all.subList(0, Math.min(limit, all.size()));
    }
}