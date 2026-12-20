import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SuggestionRanker {

private SearchHistory searchHistory;

// Constructor
public SuggestionRanker(SearchHistory searchHistory) {
    this.searchHistory = searchHistory;
}

// Rank suggestions based on search frequency
public List<String> rankSuggestions(List<String> suggestions) {

    List<String> rankedSuggestions = new ArrayList<>(suggestions);

    rankedSuggestions.sort(
        Comparator
            .comparingInt(
                (String word) ->
                    searchHistory.getFrequency(word)
            )
            .reversed()
            .thenComparing(String.CASE_INSENSITIVE_ORDER)
    );

    return rankedSuggestions;
}

// Return only the top K ranked suggestions
public List<String> getTopRankedSuggestions(
        List<String> suggestions, int k) {

    if (k <= 0) {
        return new ArrayList<>();
    }

    List<String> ranked = rankSuggestions(suggestions);

    if (ranked.size() > k) {
        return new ArrayList<>(ranked.subList(0, k));
    }

    return ranked;
}

}