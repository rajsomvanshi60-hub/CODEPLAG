// This module handles the result of two file.

public class ComparisonResult {

    public FileEntry fileA;
    public FileEntry fileB;
    public double    lcsScore;
    public double    jaccardScore;
    public double    avgScore;
    public String    verdict;
    public String    aiExplanation;

    public ComparisonResult(FileEntry a, FileEntry b) 
    {
        this.fileA         = a;
        this.fileB         = b;
        this.lcsScore      = LCSAlgorithm.getSimilarity(a.tokens, b.tokens);
        this.jaccardScore  = JaccardSimilarity.getSimilarity(a.tokens, b.tokens);
        this.avgScore      = (lcsScore + jaccardScore) / 2.0;
        this.verdict       = computeVerdict();
        this.aiExplanation = "Click 'Ask AI' to get the analysis.";
    }

    private String computeVerdict() 
    {
        if (avgScore >= 70) return "PLAGIARISED";
        if (avgScore >= 40) return "SUSPICIOUS";
        return "ORIGINAL";
    }

    public String shortLabel() 
    {
        return String.format("%.0f%%", avgScore);
    }
}
