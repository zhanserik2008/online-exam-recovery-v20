public class ExamResult {
    public String studentName;
    public double score;
    public double passThreshold = 60.0;

    public boolean isPassed() {
        return score >= passThreshold;
    }
}
