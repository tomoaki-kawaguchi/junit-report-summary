package io.github.tomoakikawaguchi.junitreport;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: junit-report-summary <report-directory>");
            return;
        }

        String reportDirectory = args[0];
        System.out.println("Report directory: " + reportDirectory);
    }
}