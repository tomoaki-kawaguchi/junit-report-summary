package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;

public  class ReportParser{
    public TestSummary parse(Path file) throws Exception{
        //　１．ファイルを開く
        Document document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(file.toFile());
        Element suite = document.getDocumentElement();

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

        try(DirectoryStream<Path> files = Files.newDirectoryStream(directory, "Test-*.xml")){
            for (Path file : files){
                sum = sum.plus(parse(file));
            }
        }

        return sum;
    }
}