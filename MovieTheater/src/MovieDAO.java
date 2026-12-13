import java.sql.*;
import java.util.*;

public class MovieDAO {

    public List<Object[]> getMoviesWithHalls() throws SQLException {
        String sql = "SELECT m.MovieID, m.Title, m.Genre, m.Duration, m.AgeRestriction, m.Rating, s.ScreeningTime, s.HallNumber "
                +
                "FROM Movies m LEFT JOIN Screenings s ON m.MovieID = s.MovieID ORDER BY m.Title, s.HallNumber";
        Map<String, Object[]> movieMap = new LinkedHashMap<>();

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int movieId = rs.getInt("MovieID");
                String title = rs.getString("Title");
                String genre = rs.getString("Genre");
                double duration = rs.getDouble("Duration");
                int age = rs.getInt("AgeRestriction");
                double rating = rs.getDouble("Rating");
                String time = rs.getString("ScreeningTime");
                int hallNum = rs.getInt("HallNumber");

                String displayTime = (time != null) ? time : "Няма прожекции";
                String hall = (hallNum > 0) ? "Зала " + hallNum : "-";

                String key = movieId + "|" + displayTime;
                if (!movieMap.containsKey(key)) {
                    movieMap.put(key, new Object[] {
                            title, genre, duration + " мин.", age + "+", rating, displayTime, hall
                    });
                } else {
                    String existingHalls = movieMap.get(key)[6].toString();
                    if (!existingHalls.contains(hall) && !hall.equals("-")) {
                        movieMap.get(key)[6] = existingHalls + ", " + hall;
                    }
                }
            }
        }
        return new ArrayList<>(movieMap.values());
    }

    public List<String> getDistinctMovieTitles() throws SQLException {
        List<String> titles = new ArrayList<>();
        String sql = "SELECT Title FROM Movies ORDER BY Title";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                titles.add(rs.getString("Title"));
            }
        }
        return titles;
    }

    public Movie getMovieByTitle(String title) throws SQLException {
        String sql = "SELECT * FROM Movies WHERE Title = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Movie(
                            rs.getInt("MovieID"),
                            rs.getString("Title"),
                            rs.getString("Genre"),
                            rs.getDouble("Duration"),
                            rs.getInt("AgeRestriction"),
                            rs.getDouble("Rating"));
                }
            }
        }
        return null;
    }

    public int insertOrUpdateMovie(Movie movie) throws SQLException {
        Movie existing = getMovieByTitle(movie.getTitle());
        if (existing != null) {
            String updateSql = "UPDATE Movies SET Genre=?, Duration=?, AgeRestriction=?, Rating=? WHERE MovieID=?";
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setString(1, movie.getGenre());
                pstmt.setDouble(2, movie.getDuration());
                pstmt.setInt(3, movie.getAgeRestriction());
                pstmt.setDouble(4, movie.getRating());
                pstmt.setInt(5, existing.getId());
                pstmt.executeUpdate();
            }
            return existing.getId();
        } else {
            String insertSql = "INSERT INTO Movies (Title, Genre, Duration, AgeRestriction, Rating) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, movie.getTitle());
                pstmt.setString(2, movie.getGenre());
                pstmt.setDouble(3, movie.getDuration());
                pstmt.setInt(4, movie.getAgeRestriction());
                pstmt.setDouble(5, movie.getRating());
                pstmt.executeUpdate();

                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        return 0;
    }

    public void deleteMovieByTitle(String title) throws SQLException {
        String sql = "DELETE FROM Movies WHERE Title = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.executeUpdate();
        }
    }
}