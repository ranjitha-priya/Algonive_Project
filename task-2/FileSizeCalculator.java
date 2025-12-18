
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.OptionalInt;

public class FileSizeCalculator extends JFrame {

    private JLabel fileNameLabel;
    private JLabel fileSizeLabel;
    private JLabel wordCountLabel;
    private JLabel charCountLabel;
    private JLabel longestWordLabel;
    private JLabel avgWordLenLabel;
    private JTextArea previewArea;
    private JPanel statsPanel;

    public FileSizeCalculator() {
        setTitle("File Statistics Calculator");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set Look and Feel to Nimbus for a more modern look
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fallback to default
        }

        initComponents();
    }

    private void initComponents() {
        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(new Color(245, 247, 250)); // Light gray background
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Document Analyzer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel);

        // File Selection Area
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.setOpaque(false);
        JButton uploadButton = new JButton("Select Document (.txt)");
        uploadButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        uploadButton.setBackground(new Color(52, 152, 219));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setFocusPainted(false);
        uploadButton.setPreferredSize(new Dimension(220, 45));
        uploadButton.addActionListener(e -> selectFile());
        topPanel.add(uploadButton);

        // Stats Display Area (Grid of Cards)
        statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setOpaque(false);

        fileNameLabel = createStatCard("File Name", "-");
        fileSizeLabel = createStatCard("File Size", "-");
        wordCountLabel = createStatCard("Word Count", "-");
        charCountLabel = createStatCard("Character Count", "-");
        longestWordLabel = createStatCard("Longest Word", "-");
        avgWordLenLabel = createStatCard("Avg Word Length", "-");

        // Preview Area
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setOpaque(false);
        previewPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)), "File Preview (First 500 chars)"));
        ((javax.swing.border.TitledBorder) previewPanel.getBorder()).setTitleFont(new Font("Segoe UI", Font.BOLD, 14));

        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewPanel.add(new JScrollPane(previewArea), BorderLayout.CENTER);
        previewPanel.setPreferredSize(new Dimension(0, 150));

        // Assembly
        JPanel centerContainer = new JPanel(new BorderLayout(0, 20));
        centerContainer.setOpaque(false);
        centerContainer.add(topPanel, BorderLayout.NORTH);
        centerContainer.add(statsPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerContainer, BorderLayout.CENTER);
        mainPanel.add(previewPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JLabel createStatCard(String title, String initialValue) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224), 1),
                new EmptyBorder(15, 15, 15, 15)));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(new Color(127, 140, 141));

        JLabel valueLbl = new JLabel(initialValue);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Slightly bigger for value
        valueLbl.setForeground(new Color(44, 62, 80));
        valueLbl.setHorizontalAlignment(SwingConstants.LEFT);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);

        statsPanel.add(card);
        return valueLbl;
    }

    private void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser
                .setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files & PDF", "txt", "pdf"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            processFile(selectedFile);
        }
    }

    private void processFile(File file) {
        // Basic Stats
        fileNameLabel.setText(file.getName());
        fileSizeLabel.setText(formatFileSize(file.length()));
        previewArea.setText("");

        // Reset Text Stats
        wordCountLabel.setText("...");
        charCountLabel.setText("...");
        longestWordLabel.setText("...");
        avgWordLenLabel.setText("...");

        if (file.getName().toLowerCase().endsWith(".txt")) {
            analyzeTextFile(file);
        } else if (file.getName().toLowerCase().endsWith(".pdf")) {
            previewArea.setText("[PDF Analysis Not Supported in this version. File Size only.]");
            wordCountLabel.setText("N/A");
            charCountLabel.setText("N/A");
            longestWordLabel.setText("N/A");
            avgWordLenLabel.setText("N/A");
        } else {
            previewArea.setText("[Unsupported File Type]");
        }
    }

    private String formatFileSize(long size) {
        if (size <= 0)
            return "0 B";
        final String[] units = new String[] { "B", "KB", "MB", "GB", "TB" };
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }

    private void analyzeTextFile(File file) {
        SwingWorker<DocumentAnalyzer.Stats, Void> worker = new SwingWorker<>() {
            @Override
            protected DocumentAnalyzer.Stats doInBackground() throws Exception {
                return DocumentAnalyzer.analyze(file);
            }

            @Override
            protected void done() {
                try {
                    DocumentAnalyzer.Stats stats = get();
                    wordCountLabel.setText(String.valueOf(stats.wordCount));
                    charCountLabel.setText(String.valueOf(stats.charCount));
                    longestWordLabel.setText(stats.longestWord);
                    avgWordLenLabel.setText(String.format("%.1f", stats.avgWordLen));
                    previewArea.setText(stats.preview);
                } catch (Exception e) {
                    previewArea.setText("Error analyzing file: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FileSizeCalculator().setVisible(true);
        });
    }
}
