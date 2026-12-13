import java.sql.*;
import java.util.*;

public class ScreeningDAO {

    public List<Screening> getAllScreenings() throws SQLException {
        List<Screening> list = new ArrayList<>();
        String sql = "SELECT s.ID, s.ScreeningTime, s.HallNumber, s.CustomerName, s.SeatsCount, " +
                "m.MovieID, m.Title, m.Genre, m.Duration, m.AgeRestriction, m.Rating " +
                "FROM Screenings s INNER JOIN Movies m ON s.MovieID = m.MovieID " +
                "ORDER BY s.HallNumber, s.ScreeningTime";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Movie movie = new Movie(
                        rs.getInt("MovieID"),
                        rs.getString("Title"),
                        rs.getString("Genre"),
                        rs.getDouble("Duration"),
                        rs.getInt("AgeRestriction"),
                        rs.getDouble("Rating"));

                Screening s = new Screening(
                        rs.getInt("ID"),
                        movie,
                        rs.getString("ScreeningTime"),
                        rs.getInt("HallNumber"),
                        rs.getString("CustomerName"),
                        rs.getInt("SeatsCount"));
                list.add(s);
            }
        }
        return list;
    }

    public Screening getScreeningById(int id) throws SQLException {
        String sql = "SELECT s.ID, s.ScreeningTime, s.HallNumber, s.CustomerName, s.SeatsCount, " +
                "m.MovieID, m.Title, m.Genre, m.Duration, m.AgeRestriction, m.Rating " +
                "FROM Screenings s INNER JOIN Movies m ON s.MovieID = m.MovieID WHERE s.ID = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Movie movie = new Movie(
                            rs.getInt("MovieID"),
                            rs.getString("Title"),
                            rs.getString("Genre"),
                            rs.getDouble("Duration"),
                            rs.getInt("AgeRestriction"),
                            rs.getDouble("Rating"));
                    return new Screening(
                            rs.getInt("ID"),
                            movie,
                            rs.getString("ScreeningTime"),
                            rs.getInt("HallNumber"),
                            rs.getString("CustomerName"),
                            rs.getInt("SeatsCount"));
                }
            }
        }
        return null;
    }

    public List<String> getShowtimesForMovie(String movieTitle) throws SQLException {
        Set<String> times = new LinkedHashSet<>();
        String sql = "SELECT DISTINCT s.ScreeningTime FROM Screenings s " +
                "INNER JOIN Movies m ON s.MovieID = m.MovieID WHERE m.Title = ? ORDER BY s.ScreeningTime";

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

    public int getDefaultHallForMovie(String movieTitle) throws SQLException {
        String sql = "SELECT TOP 1 s.HallNumber FROM Screenings s " +
                "INNER JOIN Movies m ON s.MovieID = m.MovieID WHERE m.Title = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, movieTitle);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("HallNumber");
                }
            }
        }
        return 0;
    }

    public void insertScreening(Screening s) throws SQLException {
        String sql = "INSERT INTO Screenings (MovieID, ScreeningTime, HallNumber, CustomerName, SeatsCount) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, s.getMovie().getId());
            pstmt.setString(2, s.getScreeningTime());
            pstmt.setInt(3, s.getHallNumber());
            pstmt.setString(4, s.getCustomerName());
            pstmt.setInt(5, s.getSeatsCount());

            pstmt.executeUpdate();
        }
    }

    public void updateScreening(Screening s) throws SQLException {
        String sql = "UPDATE Screenings SET MovieID=?, ScreeningTime=?, HallNumber=?, CustomerName=?, SeatsCount=? WHERE ID=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, s.getMovie().getId());
            pstmt.setString(2, s.getScreeningTime());
            pstmt.setInt(3, s.getHallNumber());
            pstmt.setString(4, s.getCustomerName());
            pstmt.setInt(5, s.getSeatsCount());
            pstmt.setInt(6, s.getId());

            pstmt.executeUpdate();
        }
    }

    public void deleteScreening(int id) throws SQLException {
        String sql = "DELETE FROM Screenings WHERE ID=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}