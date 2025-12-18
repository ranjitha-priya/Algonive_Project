
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.OptionalInt;

public class DocumentAnalyzer {

    public static class Stats {
        public long fileSize;
        public int wordCount;
        public int charCount;
        public String longestWord = "-";
        public double avgWordLen = 0;
        public String preview = "";
    }

    public static Stats analyze(File file) throws IOException {
        Stats stats = new Stats();
        stats.fileSize = file.length();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        String text = sb.toString();

        // Analysis
        stats.charCount = text.length();

        String[] words = text.split("\\s+");
        words = Arrays.stream(words)
                .filter(w -> !w.trim().isEmpty())
                .toArray(String[]::new);

        stats.wordCount = words.length;

        if (stats.wordCount > 0) {
            OptionalInt maxLen = Arrays.stream(words).mapToInt(String::length).max();
            int max = maxLen.orElse(0);
            for (String w : words) {
                if (w.length() == max) {
                    stats.longestWord = w;
                    break;
                }
            }

            double totalLen = Arrays.stream(words).mapToInt(String::length).sum();
            stats.avgWordLen = totalLen / stats.wordCount;
        }

        if (text.length() > 500) {
            stats.preview = text.substring(0, 500) + "...";
        } else {
            stats.preview = text;
        }

        return stats;
    }
}
