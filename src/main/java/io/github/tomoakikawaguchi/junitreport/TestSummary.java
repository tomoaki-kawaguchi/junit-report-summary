package io.github.tomoakikawaguchi.junitreport;

public record TestSummary(int total, int failures, int errors, int skipped, double timeSeconds) {
    public int passed() {
        return total - failures - errors - skipped;
    }

    public double passRate(){
        if(total == 0){
            return 0.0;
        }
        return passed() * 100.0 / total;
    }
}