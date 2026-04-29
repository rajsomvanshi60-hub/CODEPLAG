// This module is to handle API calls and to verdict plagiarism.
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class GroqClient {

    private static final String API_KEY = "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";  //This is the API Key

    private static final String ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";

    private static final String MODEL = "llama-3.3-70b-versatile"; //This is the AI model we are using

    public static String analyse(ComparisonResult result) 
    {

        if (result.avgScore < 40) 
        {
        return "Similarity score is " + String.format("%.1f", result.avgScore) + "% — "
            + "below the suspicious threshold.\n\n"
            + "These files appear sufficiently different. No strong evidence of plagiarism.";
        }

        if (!API_KEY.equals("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")) 
        {
        return " API key not set.\n\n" + "Please open GroqClient.java and paste your Groq API key.\n";
        }

        try {

            String prompt = buildPrompt(result);

            // Wrapping prompt in the JSON format
            String requestBody = "{"
                + "\"model\": \"" + MODEL + "\","
                + "\"messages\": ["
                + "  {"
                + "    \"role\": \"system\","
                + "    \"content\": \"You are an academic plagiarism analyst. "
                +                    "Be factual, clear, and helpful. "
                +                    "Keep answers under 220 words.\""
                + "  },"
                + "  {"
                + "    \"role\": \"user\","
                + "    \"content\": " + toJsonString(prompt)
                + "  }"
                + "],"
                + "\"max_tokens\": 350,"
                + "\"temperature\": 0.3"
                + "}";

            // Sending the HTTP POST request

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)   // Groq needs this header
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();


            HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());


            if (response.statusCode() == 429) 
            {
                return "⚠  Rate limit hit (HTTP 429).\n\n"
                + "You have exceeded Groq's free tier limit for now.\n";
            }

            if (response.statusCode() != 200) 
            {
            return "⚠  API error (HTTP " + response.statusCode() + ").\n\n"
                    + "Check your API key in GroqClient.java.\n\n"
                    + "Raw response:\n" + response.body().substring(0,
                    Math.min(300, response.body().length()));
            }

            return parseGroqResponse(response.body());

        } catch (Exception e) 
        {
            return "⚠  Could not reach Groq API.\n\n"
                + "Check your internet connection.\n"
                + "Error: " + e.getMessage();
        }
    }

    private static String buildPrompt(ComparisonResult r) {
        FileEntry a = r.fileA;
        FileEntry b = r.fileB;

        int uniqueA = a.uniqueTokenCount(b);   // tokens of File A
        int uniqueB = b.uniqueTokenCount(a);   // tokens of File B

        return "Two Java assignment files have been flagged for plagiarism. "
             + "Analyse the evidence below and answer the 3 questions at the end.\n\n"

             + "=== SIMILARITY SCORES ===\n"
             + "LCS Similarity    : " + String.format("%.1f", r.lcsScore)     + "%\n"
             + "Jaccard Similarity: " + String.format("%.1f", r.jaccardScore) + "%\n"
             + "Average Score     : " + String.format("%.1f", r.avgScore)     + "% — " + r.verdict + "\n\n"

             + "=== FILE METADATA ===\n"
             + "File A : " + a.fileName + "\n"
             + "  Last modified  : " + formatTime(a.lastModified) + "\n"
             + "  Total tokens   : " + a.tokens.size() + "\n"
             + "  Unique tokens (not in B): " + uniqueA + "\n\n"
             + "File B : " + b.fileName + "\n"
             + "  Last modified  : " + formatTime(b.lastModified) + "\n"
             + "  Total tokens   : " + b.tokens.size() + "\n"
             + "  Unique tokens (not in A): " + uniqueB + "\n\n"

             + "=== FILE A CODE (first 700 chars) ===\n"
             + truncate(a.rawCode, 700) + "\n\n"

             + "=== FILE B CODE (first 700 chars) ===\n"
             + truncate(b.rawCode, 700) + "\n\n"

             + "Answer these 3 questions clearly:\n"
             + "1. What specific patterns suggest plagiarism? "
             +    "(mention structure, logic, or token patterns)\n"
             + "2. Which file is likely the ORIGINAL and which is likely the COPY? "
             +    "Use the timestamps and unique token counts as evidence — "
             +    "the older file and the one with more unique tokens is usually the original.\n"
             + "3. What changes did the copier make to try to hide it? "
             +    "(e.g., renamed variables, changed formatting, reordered blocks)\n\n"
             + "Be specific. Mention file names directly. Keep answer under 220 words.";
    }

    private static String parseGroqResponse(String json) {
        try {

            int idx = json.indexOf("\"content\":");
            if (idx == -1) {
                return "Could not find answer in API response.\nRaw: "
                     + json.substring(0, Math.min(400, json.length()));
            }

            int start = json.indexOf("\"", idx + 10) + 1;

            int end = start;
            while (end < json.length()) {
                if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
                end++;
            }

            String text = json.substring(start, end);

            text = text.replace("\\n", "\n")
                       .replace("\\\"", "\"")
                       .replace("\\\\", "\\")
                       .replace("\\t", "    ");

            return text.trim();

        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage()
                 + "\nRaw:\n" + json.substring(0, Math.min(400, json.length()));
        }
    }


    private static String formatTime(long epochMs) {
        if (epochMs == 0) return "Unknown";
        Instant instant = Instant.ofEpochMilli(epochMs);
        DateTimeFormatter fmt = DateTimeFormatter
            .ofPattern("dd MMM yyyy  HH:mm:ss")
            .withZone(ZoneId.systemDefault());
        return fmt.format(instant);
    }

    private static String truncate(String text, int max) {
        if (text == null) return "";
        if (text.length() <= max) return text;
        return text.substring(0, max) + "\n... [truncated]";
    }

    private static String toJsonString(String s) {
        s = s.replace("\\", "\\\\")   
             .replace("\"", "\\\"")   
             .replace("\n",  "\\n") 
             .replace("\r",  "\\r") 
             .replace("\t",  "\\t");  
        return "\"" + s + "\"";
    }
}
