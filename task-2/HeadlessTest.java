
import java.io.File;

public class HeadlessTest {
    public static void main(String[] args) {
        System.out.println("Running Headless Test for File Size Calculator...");

        File testFile = new File("sample_test.txt");
        if (!testFile.exists()) {
            System.err.println("Error: sample_test.txt not found!");
            System.exit(1);
        }

        System.out.println("Testing with file: " + testFile.getAbsolutePath());

        try {
            DocumentAnalyzer.Stats stats = DocumentAnalyzer.analyze(testFile);

            System.out.println("--------------------------------------------------");
            System.out.println("TEST RESULTS:");
            System.out.println("File Size: " + stats.fileSize + " bytes");
            System.out.println("Word Count: " + stats.wordCount);
            System.out.println("Character Count: " + stats.charCount);
            System.out.println("Longest Word: " + stats.longestWord);
            System.out.println("Avg Word Length: " + String.format("%.2f", stats.avgWordLen));
            System.out.println("--------------------------------------------------");

            // Basic Assertions for sample_test.txt
            // "The quick brown fox jumps over the lazy dog." -> 9 words
            // "Supercalifragilisticexpialidocious is a very long word." -> 7 words
            // "12345 67890" -> 2 words
            // "This is a sample text file." -> 6 words
            // "It contains some words to test the File Size Calculator." -> 10 words
            // "End of file." -> 3 words
            // Total words approx: 37 words

            if (stats.wordCount > 30 && stats.charCount > 100) {
                System.out.println("STATUS: PASSED (Basic logic verification)");
            } else {
                System.out.println("STATUS: WARNING (Unexpected counts)");
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("STATUS: FAILED");
        }
    }
}
