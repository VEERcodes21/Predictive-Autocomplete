import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SearchDAO {

    // Record a new search
    public void recordSearch(String word) {

        if (word == null || word.trim().isEmpty()) {
            return;
        }

        word = word.trim().toLowerCase();

        String historyQuery =
                "INSERT INTO search_history (search_term) VALUES (?)";

        String frequencyQuery =
                "INSERT INTO search_frequency (search_term, frequency) " +
                "VALUES (?, 1) " +
                "ON DUPLICATE KEY UPDATE " +
                "frequency = frequency + 1, " +
                "last_searched = CURRENT_TIMESTAMP";

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement historyStatement =
                        connection.prepareStatement(historyQuery)) {

                    historyStatement.setString(1, word);
                    historyStatement.executeUpdate();
                }

                try (PreparedStatement frequencyStatement =
                        connection.prepareStatement(frequencyQuery)) {

                    frequencyStatement.setString(1, word);
                    frequencyStatement.executeUpdate();
                }

                connection.commit();

                System.out.println("Search recorded: " + word);

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error recording search!");
            e.printStackTrace();
        }
    }

    // Load saved search frequencies from MySQL
    public void loadSearchHistory(SearchHistory history) {

        String query =
                "SELECT search_term, frequency FROM search_frequency";

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            if (connection == null) {
                return;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(query);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    String word = resultSet.getString("search_term");

                    int frequency = resultSet.getInt("frequency");

                    history.setFrequency(word, frequency);
                }
            }

            System.out.println("Search history loaded successfully!");

        } catch (SQLException e) {
            System.out.println("Error loading search history!");
            e.printStackTrace();
        }
    }
}