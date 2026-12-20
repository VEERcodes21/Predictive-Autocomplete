import java.util.HashMap;
import java.util.Map;

public class SearchHistory {

    private Map<String, Integer> searchFrequency = new HashMap<>();

    // Record a search
    public void recordSearch(String word) {

        if (word == null || word.trim().isEmpty()) {
            return;
        }

        word = word.trim().toLowerCase();

        searchFrequency.put(
            word,
            searchFrequency.getOrDefault(word, 0) + 1
        );
    }

    // Load an existing frequency from the database
    public void setFrequency(String word, int frequency) {

        if (word == null || word.trim().isEmpty()) {
            return;
        }

        searchFrequency.put(word.trim().toLowerCase(), frequency);
    }

    // Get frequency of a particular search
    public int getFrequency(String word) {

        if (word == null) {
            return 0;
        }

        return searchFrequency.getOrDefault(
            word.trim().toLowerCase(), 0
        );
    }

    // Get all searched words
    public Map<String, Integer> getAllSearches() {
        return new HashMap<>(searchFrequency);
    }

    // Get total number of searches
    public int getTotalSearches() {

        int total = 0;

        for (int frequency : searchFrequency.values()) {
            total += frequency;
        }

        return total;
    }

    // Get number of unique searches
    public int getUniqueSearches() {
        return searchFrequency.size();
    }

    // Clear search history
    public void clearHistory() {
        searchFrequency.clear();
    }

    // Get most searched word
    public String getMostSearchedWord() {

        String mostSearched = "";
        int highestFrequency = 0;

        for (Map.Entry<String, Integer> entry :
                searchFrequency.entrySet()) {

            if (entry.getValue() > highestFrequency) {
                highestFrequency = entry.getValue();
                mostSearched = entry.getKey();
            }
        }

        return mostSearched;
    }
}