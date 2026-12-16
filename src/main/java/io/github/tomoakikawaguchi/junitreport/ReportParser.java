package io.github.tomoakikawaguchi.junitreport;

import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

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
}