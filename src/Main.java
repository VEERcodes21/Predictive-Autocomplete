import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Initialize Trie
        Trie trie = new Trie();

        // 2. Load dictionary from MySQL
        DictionaryDAO dictionaryDAO = new DictionaryDAO();

        List<String> words = dictionaryDAO.getAllWords();

        for (String word : words) {
            trie.insert(word);
        }

        // 3. Initialize search history
        SearchHistory history = new SearchHistory();

        // 4. Connect search DAO
        SearchDAO searchDAO = new SearchDAO();

        // 5. Restore previous search frequencies
        searchDAO.loadSearchHistory(history);

        // 6. Initialize ranking engine
        SuggestionRanker ranker = new SuggestionRanker(history);

        System.out.println("===== PREDICTIVE AUTOCOMPLETE SYSTEM =====");

        System.out.println("\nDictionary words loaded: " + words.size());

        // 7. Generate suggestions
        String prefix = "comp";

        List<String> suggestions = trie.autocomplete(prefix);

        // 8. Rank suggestions using saved search history
        List<String> rankedSuggestions =
                ranker.rankSuggestions(suggestions);
        if (rankedSuggestions.size() > 10) {
    rankedSuggestions = rankedSuggestions.subList(0, 10);
}

        System.out.println("\nSearch prefix: " + prefix);

        System.out.println("\nPersonalized Suggestions:");

        int position = 1;

        for (String word : rankedSuggestions) {

            System.out.println(
                position + ". " + word +
                " (Searches: " + history.getFrequency(word) + ")"
            );

            position++;
        }

        System.out.println("\n===== SEARCH ANALYTICS =====");

        System.out.println(
            "Total searches: " + history.getTotalSearches()
        );

        System.out.println(
            "Unique searched words: " + history.getUniqueSearches()
        );

        System.out.println(
            "Most searched word: " + history.getMostSearchedWord()
        );

        System.out.println("\n===== TEST COMPLETED =====");
    }
}