// This module takes cleaned code and give tokens.
import java.util.ArrayList;

public class Tokenizer {
    public static ArrayList<String> tokenize(String cleanedCode) {
        ArrayList<String> tokens = new ArrayList<>();
        String[] parts = cleanedCode.split("[\\s,;(){}\\[\\]<>+\\-*/%=&|!^~?.:#@]+");
        for (String part : parts) {
            if (!part.isEmpty()) tokens.add(part);
        }
        return tokens;
    }
}
