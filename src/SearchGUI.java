import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SearchGUI extends JFrame {

    

    private Trie trie;
    private SearchHistory history;
    private SuggestionRanker ranker;

    private DictionaryDAO dictionaryDAO;
    private SearchDAO searchDAO;

    private JTextField searchField;
    private JButton searchButton;
    private DefaultListModel<String> suggestionModel;
    private JList<String> suggestionList;
    private JLabel statusLabel;
    private JTextArea resultArea;

    private final Color BACKGROUND = new Color(20, 20, 26);
    private final Color PANEL = new Color(31, 31, 40);
    private final Color ACCENT = new Color(80, 140, 255);
    private final Color TEXT = new Color(235, 235, 245);

    public SearchGUI() {

        // Initialize backend components
        trie = new Trie();
        history = new SearchHistory();

        dictionaryDAO = new DictionaryDAO();
        searchDAO = new SearchDAO();

        // Load dictionary from MySQL
        List<String> words = dictionaryDAO.getAllWords();

        for (String word : words) {
            trie.insert(word);
        }

        // Load previous search history
        searchDAO.loadSearchHistory(history);

        // Initialize ranking engine
        ranker = new SuggestionRanker(history);

        // Configure window
        setTitle("Predictive Autocomplete System");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createInterface();

        statusLabel.setText(
            "Ready | " + words.size() + " dictionary words loaded"
        );
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // Application heading
        JLabel heading = new JLabel("SMART SEARCH");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Predictive Autocomplete & Prefix Search Intelligence"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.LIGHT_GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        mainPanel.add(header, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));
        centerPanel.setBackground(BACKGROUND);

        // Search bar
        searchField = new JTextField();

        searchField.setFont(new Font("Arial", Font.PLAIN, 17));
        searchField.setBackground(PANEL);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);

        searchField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
            )
        );

        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setBackground(ACCENT);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(BACKGROUND);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // Suggestions heading
        JLabel suggestionHeading = new JLabel(
            "AUTOCOMPLETE SUGGESTIONS"
        );

        suggestionHeading.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        suggestionHeading.setForeground(ACCENT);

        // Suggestions list
        suggestionModel = new DefaultListModel<>();

        suggestionList = new JList<>(suggestionModel);

        suggestionList.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        suggestionList.setBackground(PANEL);
        suggestionList.setForeground(TEXT);
        suggestionList.setSelectionBackground(ACCENT);
        suggestionList.setSelectionForeground(Color.WHITE);

        suggestionList.setFixedCellHeight(38);

        JScrollPane scrollPane = new JScrollPane(suggestionList);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 75))
        );

        JPanel suggestionPanel = new JPanel(new BorderLayout(0, 10));
        suggestionPanel.setBackground(BACKGROUND);

        suggestionPanel.add(
            suggestionHeading,
            BorderLayout.NORTH
        );

        suggestionPanel.add(
            scrollPane,
            BorderLayout.CENTER
        );

        centerPanel.add(suggestionPanel, BorderLayout.CENTER);

        // Search result area
        resultArea = new JTextArea(4, 20);

        resultArea.setEditable(false);
        resultArea.setFont(new Font("Arial", Font.PLAIN, 14));
        resultArea.setBackground(PANEL);
        resultArea.setForeground(TEXT);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        resultArea.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        JScrollPane resultScroll = new JScrollPane(resultArea);

        resultScroll.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(
                    new Color(60, 60, 75)
                ),
                "Search Result"
            )
        );

        centerPanel.add(resultScroll, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel("Initializing...");
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        add(mainPanel);

        // Live autocomplete
        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    updateSuggestions();
                }

                public void removeUpdate(DocumentEvent e) {
                    updateSuggestions();
                }

                public void changedUpdate(DocumentEvent e) {
                    updateSuggestions();
                }
            }
        );

        // Search button action
        searchButton.addActionListener(e -> performSearch());

        // Press Enter to search
        searchField.addActionListener(e -> performSearch());

        // Select a suggestion by clicking it
        suggestionList.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {

                    String selected =
                        suggestionList.getSelectedValue();

                    if (selected != null) {
                        searchField.setText(selected);
                        performSearch();
                    }
                }
            }
        });
    }

    // Generate and rank suggestions dynamically
    private void updateSuggestions() {

        String prefix = searchField.getText().trim();
        System.out.println("GUI received prefix: [" + prefix + "]");

        suggestionModel.clear();

        if (prefix.isEmpty()) {
            statusLabel.setText("Start typing to see suggestions...");
            return;
        }

        List<String> suggestions = trie.autocomplete(prefix);

        List<String> rankedSuggestions =
            ranker.getTopRankedSuggestions(suggestions, 8);

        for (String word : rankedSuggestions) {
            suggestionModel.addElement(word);
        }

        statusLabel.setText(
            rankedSuggestions.size() + " suggestions found"
        );
    }

    // Process a search
    private void performSearch() {

        String word = searchField.getText().trim().toLowerCase();

        if (word.isEmpty()) {
            statusLabel.setText("Please enter a search term.");
            return;
        }

        if (!trie.searchWord(word)) {

            resultArea.setText(
                "No exact match found for: " + word +
                "\n\nTry selecting one of the autocomplete suggestions."
            );

            statusLabel.setText("No exact match found.");
            return;
        }

        // Record search in MySQL
        searchDAO.recordSearch(word);

        // Update in-memory frequency
        history.recordSearch(word);

        // Refresh ranking engine
        ranker = new SuggestionRanker(history);

        resultArea.setText(
            "Search successful!\n\n" +
            "Search term: " + word + "\n" +
            "Total searches for this word: " +
            history.getFrequency(word)
        );

        statusLabel.setText("Search recorded successfully!");

        updateSuggestions();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            SearchGUI gui = new SearchGUI();

            gui.setVisible(true);
        });
    }
}