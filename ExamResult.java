public class ExamResult {
    public String studentName;
    public double score;
    public double passThreshold = 99.0;

    public boolean isPassed() {
        return score >= passThreshold;
    }
}
