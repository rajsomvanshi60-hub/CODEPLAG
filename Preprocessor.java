// This module cleans source code by removing all comments, spaces and identation from it.

public class Preprocessor {
    public static String clean(String code) {
        code = code.replaceAll("//[^\n]*", "");
        code = code.replaceAll("/\\*.*?\\*/", " ");
        code = code.replaceAll("\".*?\"", "\"STR\"");
        code = code.replaceAll("\\s+", " ").trim();
        return code;
    }
}
