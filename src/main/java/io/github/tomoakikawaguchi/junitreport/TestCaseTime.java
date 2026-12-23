package io.github.tomoakikawaguchi.junitreport;

// 1件のテストと、その実行時間
public record TestCaseTime(String className, String testName, double timeSeconds) {
}