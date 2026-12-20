
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class DictionaryImporter {

    private static final String FILE_PATH =
            "src/Dataset/words_alpha.txt";

    private static final int MAX_WORDS = Integer.MAX_VALUE;
    private static final int BATCH_SIZE = 1000;

    public static void importWords() {

        String sql = "INSERT IGNORE INTO dictionary (word) VALUES (?)";

        Set<String> uniqueWords = new HashSet<>();

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Database connection failed.");
                return;
            }

            connection.setAutoCommit(false);

            try (BufferedReader reader =
                         new BufferedReader(new FileReader(FILE_PATH));
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                String word;
                int count = 0;
                int batchCount = 0;

                while ((word = reader.readLine()) != null
                        && count < MAX_WORDS) {

                    word = word.trim().toLowerCase();

                    if (word.isEmpty()
                            || !word.matches("[a-z]+")
                            || !uniqueWords.add(word)) {
                        continue;
                    }

                    statement.setString(1, word);
                    statement.addBatch();

                    count++;
                    batchCount++;

                    if (batchCount == BATCH_SIZE) {
                        statement.executeBatch();
                        batchCount = 0;

                        System.out.println(
                                "Processed: " + count + " words"
                        );
                    }
                }

                if (batchCount > 0) {
                    statement.executeBatch();
                }

                connection.commit();

                System.out.println("\nImport completed!");
                System.out.println(
                        "Unique words processed: " + count
                );

            } catch (Exception e) {

                connection.rollback();
                System.out.println("Import failed. Changes rolled back.");
                e.printStackTrace();
            }

        } catch (SQLException e) {

            System.out.println("Database error during import.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        importWords();
    }
}
