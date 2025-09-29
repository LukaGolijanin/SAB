package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_TagsOperations implements TagsOperations {

    Connection conn = DB.getInstance().getConnection();

    @Override
    public Integer addTag(Integer integer, String s) {
        if (hasTag(integer,s)) return null;
        String query = "INSERT INTO Tag (IdF, opis) VALUES (?,?)";

        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, integer);
            ps.setString(2, s);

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
    public Integer removeTag(Integer integer, String s) {
        String query = "DELETE FROM Tag WHERE IdF = ? and opis = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            ps.setString(2, s);

            if (ps.executeUpdate() == 0)
                return null;
            else
                return integer;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public int removeAllTagsForMovie(Integer integer) {
        String query = "DELETE FROM Tag WHERE IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);

            return  ps.executeUpdate();
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public boolean hasTag(Integer integer, String s) {
        String query = "SELECT 1 FROM Tag WHERE IdF=? and opis=?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            ps.setString(2, s);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public List<String> getTagsForMovie(Integer integer) {
        List<String> list = new ArrayList<>();
        String query = "SELECT opis FROM Tag WHERE IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString(1));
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
    public List<Integer> getMovieIdsByTag(String s) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdF FROM Tag WHERE opis = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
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
    public List<String> getAllTags() {
        String query = "SELECT DISTINCT opis FROM Tag";
        List<String> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString(1));
                }
                return  list;

            } catch (SQLException e) {
                return Collections.emptyList();
            }
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }
}
