// This module return intersection/union of tokens.

import java.util.ArrayList;
import java.util.HashSet;

public class JaccardSimilarity {

    public static double getSimilarity(ArrayList<String> t1, ArrayList<String> t2) {
        HashSet<String> set1 = new HashSet<>(t1);
        HashSet<String> set2 = new HashSet<>(t2);

        HashSet<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        HashSet<String> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) return 0.0;
        return ((double) intersection.size() / union.size()) * 100.0;
    }
}
