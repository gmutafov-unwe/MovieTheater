import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScreeningDAO {

    public List<Screening> getAllScreenings() throws SQLException {
        List<Screening> list = new ArrayList<>();
        String sql = "SELECT * FROM Screenings ORDER BY HallNumber, ScreeningTime";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Movie movie = new Movie(
                        rs.getString("MovieTitle"),
                        rs.getString("Genre"),
                        rs.getDouble("Duration"),
                        rs.getInt("AgeRestriction"),
                        rs.getDouble("Rating")
                );

                Screening s = new Screening(
                        rs.getInt("ID"),
                        movie,
                        rs.getString("ScreeningTime"),
                        rs.getInt("HallNumber"),
                        rs.getString("CustomerName"),
                        rs.getInt("SeatsCount")
                );
                list.add(s);
            }
        }
        return list;
    }

    public Screening getScreeningById(int id) throws SQLException {
        String sql = "SELECT * FROM Screenings WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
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

    public void insertScreening(Screening s) throws SQLException {
        String sql = "INSERT INTO Screenings (MovieTitle, Genre, Duration, AgeRestriction, Rating, ScreeningTime, HallNumber, CustomerName, SeatsCount) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            Movie m = s.getMovie();
            pstmt.setString(1, m.getTitle());
            pstmt.setString(2, m.getGenre());
            pstmt.setDouble(3, m.getDuration());
            pstmt.setInt(4, m.getAgeRestriction());
            pstmt.setDouble(5, m.getRating());
            pstmt.setString(6, s.getScreeningTime());
            pstmt.setInt(7, s.getHallNumber());
            pstmt.setString(8, s.getCustomerName());
            pstmt.setInt(9, s.getSeatsCount());

            pstmt.executeUpdate();
        }
    }

    public void updateScreening(Screening s) throws SQLException {
        String sql = "UPDATE Screenings SET MovieTitle=?, Genre=?, Duration=?, AgeRestriction=?, Rating=?, " +
                     "ScreeningTime=?, HallNumber=?, CustomerName=?, SeatsCount=? WHERE ID=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            Movie m = s.getMovie();
            pstmt.setString(1, m.getTitle());
            pstmt.setString(2, m.getGenre());
            pstmt.setDouble(3, m.getDuration());
            pstmt.setInt(4, m.getAgeRestriction());
            pstmt.setDouble(5, m.getRating());
            pstmt.setString(6, s.getScreeningTime());
            pstmt.setInt(7, s.getHallNumber());
            pstmt.setString(8, s.getCustomerName());
            pstmt.setInt(9, s.getSeatsCount());
            pstmt.setInt(10, s.getId());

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