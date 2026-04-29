// This modules handles all uploaded files.

import java.util.ArrayList;
import java.util.HashSet;

public class FileEntry {

    public String            fileName;
    public String            rawCode;
    public String            cleanedCode;
    public ArrayList<String> tokens;
    public long              lastModified; 

    public FileEntry(String fileName, String rawCode, long lastModified) {
        this.fileName     = fileName;
        this.rawCode      = rawCode;
        this.lastModified = lastModified;
        this.cleanedCode  = Preprocessor.clean(rawCode);
        this.tokens       = Tokenizer.tokenize(this.cleanedCode);
    }

    public int uniqueTokenCount(FileEntry other) {
        HashSet<String> mine   = new HashSet<>(this.tokens);
        HashSet<String> theirs = new HashSet<>(other.tokens);
        mine.removeAll(theirs);
        return mine.size();
    }
}
