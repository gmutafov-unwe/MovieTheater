import java.sql.*;
import java.util.*;

public class MovieDAO {

    public List<Object[]> getMoviesWithHalls() throws SQLException {
        String sql = "SELECT MovieTitle, Genre, Duration, AgeRestriction, Rating, ScreeningTime, HallNumber " +
                     "FROM Screenings ORDER BY MovieTitle, HallNumber";
        Map<String, Object[]> movieMap = new LinkedHashMap<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String title = rs.getString("MovieTitle");
                String genre = rs.getString("Genre");
                double duration = rs.getDouble("Duration");
                int age = rs.getInt("AgeRestriction");
                double rating = rs.getDouble("Rating");
                String time = rs.getString("ScreeningTime");
                String hall = "Зала " + rs.getInt("HallNumber");

                String key = title + "|" + time;
                if (!movieMap.containsKey(key)) {
                    movieMap.put(key, new Object[]{
                            title, genre, duration + " мин.", age + "+", rating, time, hall
                    });
                } else {
                    String existingHalls = movieMap.get(key)[6].toString();
                    if (!existingHalls.contains(hall)) {
                        movieMap.get(key)[6] = existingHalls + ", " + hall;
                    }
                }
            }
        }
        return new ArrayList<>(movieMap.values());
    }

    public List<String> getDistinctMovieTitles() throws SQLException {
        List<String> titles = new ArrayList<>();
        String sql = "SELECT DISTINCT MovieTitle FROM Screenings ORDER BY MovieTitle";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                titles.add(rs.getString("MovieTitle"));
            }
        }
        return titles;
    }

    // Извлича часовете на излъчване за конкретен филм
    public List<String> getShowtimesForMovie(String movieTitle) throws SQLException {
        Set<String> times = new LinkedHashSet<>();
        String sql = "SELECT DISTINCT ScreeningTime FROM Screenings WHERE MovieTitle = ? ORDER BY ScreeningTime";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, movieTitle);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String fullDateTime = rs.getString("ScreeningTime").trim();
                    if (fullDateTime.contains(" ")) {
                        times.add(fullDateTime.split("\\s+")[1]);
                    } else {
                        times.add(fullDateTime);
                    }
                }
            }
        }
        return new ArrayList<>(times);
    }

    public Screening getMovieDefaults(String movieTitle) throws SQLException {
        String sql = "SELECT TOP 1 * FROM Screenings WHERE MovieTitle = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, movieTitle);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Movie movie = new Movie(
                            rs.getString("MovieTitle"),
                            rs.getString("Genre"),
                            rs.getDouble("Duration"),
                            rs.getInt("AgeRestriction"),
                            rs.getDouble("Rating")
                    );
                    return new Screening(
                            rs.getInt("ID"),
                            movie,
                            rs.getString("ScreeningTime"),
                            rs.getInt("HallNumber"),
                            rs.getString("CustomerName"),
                            rs.getInt("SeatsCount")
                    );
                }
            }
        }
        return null;
    }
}