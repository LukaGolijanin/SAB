package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_GenresOperations implements GenresOperations {

    Connection conn = DB.getInstance().getConnection();

    @Override
    public Integer addGenre(String s) {

        String query = "INSERT INTO Zanr(zanr_naziv) VALUES (?)";

        String duplikat  = "SELECT IdZ FROM Zanr WHERE zanr_naziv = ?";

        try (PreparedStatement ps= conn.prepareStatement(duplikat)) {
            ps.setString(1, s);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s);

            if (ps.executeUpdate() == 0)
                return null;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    return rs.getInt(1);
                else
                    return null;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public Integer updateGenre(Integer integer, String s) {
        String query = "UPDATE Zanr SET zanr_naziv = ? WHERE IdZ = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            ps.setInt(2, integer);

            return ps.executeUpdate() == 1 ? integer : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Integer removeGenre(Integer integer) {
        String  query = "DELETE FROM Zanr WHERE IdZ=?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);

            if (ps.executeUpdate() == 0)
                return null;
            else  return integer;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean doesGenreExist(String s) {
        String query = "SELECT IdZ FROM Zanr WHERE zanr_naziv = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    @Override
    public Integer getGenreId(String s) {
        String query = "SELECT IdZ FROM Zanr WHERE zanr_naziv = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdZ FROM Zanr";

        try (
                PreparedStatement ps = conn.prepareStatement(query))
        {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));
                }
                return list;
            } catch (SQLException e) {
                return Collections.emptyList();
            }
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }
}
