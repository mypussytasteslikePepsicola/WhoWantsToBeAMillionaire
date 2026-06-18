package millionaire;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {
    private static final String URL = "jdbc:sqlite:WhoWantsToBeAMillionaire.db";

    public Database() {
        createScoresTableIfNotExists();
    }

    private void createScoresTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS scores (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_name TEXT NOT NULL,
                    prize INTEGER NOT NULL,
                    level_reached INTEGER NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Question getRandomQuestion(int level) {
        String sql = """
                SELECT text, answer1, answer2, answer3, answer4, right_answer, level
                FROM questions
                WHERE level = ?
                ORDER BY RANDOM()
                LIMIT 1
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, level);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readQuestionFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Question getRandomQuestionExcept(int level, String oldText) {
        String sql = """
                SELECT text, answer1, answer2, answer3, answer4, right_answer, level
                FROM questions
                WHERE level = ? AND text <> ?
                ORDER BY RANDOM()
                LIMIT 1
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, level);
            statement.setString(2, oldText);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readQuestionFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Question readQuestionFromResultSet(ResultSet rs) throws SQLException {
        return new Question(
                rs.getString("text"),
                rs.getString("answer1"),
                rs.getString("answer2"),
                rs.getString("answer3"),
                rs.getString("answer4"),
                rs.getInt("right_answer"),
                rs.getInt("level")
        );
    }

    public void saveScore(String playerName, int prize, int levelReached) {
        String sql = """
                INSERT INTO scores(player_name, prize, level_reached)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playerName);
            statement.setInt(2, prize);
            statement.setInt(3, levelReached);
            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<String> getTop10() {
        List<String> top = new ArrayList<>();

        String sql = """
                SELECT player_name, prize, level_reached, created_at
                FROM scores
                ORDER BY prize DESC, level_reached DESC, created_at ASC
                LIMIT 10
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            int place = 1;

            while (rs.next()) {
                top.add(place + ". " +
                        rs.getString("player_name") +
                        " — " +
                        formatMoney(rs.getInt("prize")) +
                        ", уровень " +
                        rs.getInt("level_reached"));
                place++;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return top;
    }

    private String formatMoney(int value) {
        return String.format("%,d руб.", value).replace(',', ' ');
    }
}