import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DictionaryDAO {

    // Fetch all words stored in the MySQL dictionary table
    public List<String> getAllWords() {

        List<String> words = new ArrayList<>();

        String query = "SELECT word FROM dictionary ORDER BY word";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return words;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(query);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    words.add(resultSet.getString("word"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching dictionary words!");
            e.printStackTrace();
        }

        return words;
    }
}