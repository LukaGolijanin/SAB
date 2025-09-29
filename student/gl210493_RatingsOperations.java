package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_RatingsOperations implements RatingsOperations {
    Connection conn = DB.getInstance().getConnection();

    @Override
    public boolean addRating(Integer integer, Integer integer1, Integer integer2) {

        String query = "INSERT INTO Ocena (IdK, IdF, ocena) VALUES (?,?,?)";
        if (integer2 == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.setInt(3, integer2);

            if (ps.executeUpdate() == 0)
                return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                String procedura = "{call dbo.SP_REWARD_USER_gl210493(?,?)}";

                try (CallableStatement cs = conn.prepareCall(procedura)) {
                    cs.setInt(1, integer);
                    cs.setInt(2, integer1);
                    cs.execute();
                }
                return rs.next();
            }

        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean updateRating(Integer userId, Integer movieId, Integer newScore) {
        String query = "UPDATE Ocena SET ocena = ? where IdK = ? and IdF = ?";

        if  (newScore == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, newScore);
            ps.setInt(2, userId);
            ps.setInt(3, movieId);

            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean removeRating(Integer userId, Integer movieId) {
        String query = "DELETE FROM Ocena WHERE IdK = ? and IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);

            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Integer getRating(Integer userId, Integer movieId) {
        String query = "SELECT ocena FROM Ocena WHERE IdK = ? and IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
                else
                    return null;
            } catch (SQLException e) {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdF FROM Ocena WHERE IdK = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));
                }
                return  list;

            } catch (SQLException e) {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdK FROM Ocena WHERE IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));
                }
                return  list;

            } catch (SQLException e) {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
