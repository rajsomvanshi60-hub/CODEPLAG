// This module is used to identify longest matching string among two files.

import java.util.ArrayList;

public class LCSAlgorithm {

    public static int lcsLength(ArrayList<String> t1, ArrayList<String> t2) {
        int m = t1.size(), n = t2.size();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) 
            {
            if (t1.get(i - 1).equals(t2.get(j - 1)))
                dp[i][j] = dp[i - 1][j - 1] + 1;
            else
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
        return dp[m][n];
    }

    public static double getSimilarity(ArrayList<String> t1, ArrayList<String> t2) 
    {
        int max = Math.max(t1.size(), t2.size());
        if (max == 0) return 0.0;
        return ((double) lcsLength(t1, t2) / max) * 100.0;
    }
}
