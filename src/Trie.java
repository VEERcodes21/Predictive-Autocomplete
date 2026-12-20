import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class Trie {

private TrieNode root = new TrieNode();

// Insert a word into the Trie
public void insert(String word) {

    if (word == null || word.trim().isEmpty()) {
        return;
    }

    word = word.trim().toLowerCase();

    TrieNode current = root;

    for (int i = 0; i < word.length(); i++) {

        char ch = word.charAt(i);

        if (!current.children.containsKey(ch)) {
            current.children.put(ch, new TrieNode());
        }

        current = current.children.get(ch);
    }

    current.isEndOfWord = true;
}

// Check whether a prefix exists
public boolean searchPrefix(String prefix) {

    if (prefix == null) {
        return false;
    }

    prefix = prefix.trim().toLowerCase();

    TrieNode current = root;

    for (int i = 0; i < prefix.length(); i++) {

        char ch = prefix.charAt(i);

        if (!current.children.containsKey(ch)) {
            return false;
        }

        current = current.children.get(ch);
    }

    return true;
}

// Find the node corresponding to a prefix
private TrieNode findPrefixNode(String prefix) {

    TrieNode current = root;

    for (int i = 0; i < prefix.length(); i++) {

        char ch = prefix.charAt(i);

        if (!current.children.containsKey(ch)) {
            return null;
        }

        current = current.children.get(ch);
    }

    return current;
}

// Generate autocomplete suggestions
public List<String> autocomplete(String prefix) {

    List<String> suggestions = new ArrayList<>();

    if (prefix == null) {
        return suggestions;
    }

    prefix = prefix.trim().toLowerCase();

    TrieNode prefixNode = findPrefixNode(prefix);

    if (prefixNode == null) {
        return suggestions;
    }

    dfs(prefixNode, prefix, suggestions);

    Collections.sort(suggestions);

    return suggestions;
}

// Depth First Search to collect matching words
private void dfs(TrieNode node, String currentWord,
                 List<String> suggestions) {

    if (node.isEndOfWord) {
        suggestions.add(currentWord);
    }

    for (Map.Entry<Character, TrieNode> entry
            : node.children.entrySet()) {

        char ch = entry.getKey();

        TrieNode child = entry.getValue();

        dfs(child, currentWord + ch, suggestions);
    }
}

// Return only the top K suggestions
public List<String> getTopSuggestions(String prefix, int k) {

    List<String> suggestions = autocomplete(prefix);

    if (k <= 0) {
        return new ArrayList<>();
    }

    if (suggestions.size() > k) {
        return new ArrayList<>(suggestions.subList(0, k));
    }

    return suggestions;
}

// Check whether a complete word exists
public boolean searchWord(String word) {

    if (word == null || word.trim().isEmpty()) {
        return false;
    }

    word = word.trim().toLowerCase();

    TrieNode current = findPrefixNode(word);

    return current != null && current.isEndOfWord;
}

}