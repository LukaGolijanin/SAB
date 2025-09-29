package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_WatchlistsOperations implements WatchlistsOperations {

    Connection conn = DB.getInstance().getConnection();

    @Override
    public boolean addMovieToWatchlist(Integer userId, Integer movieId) {
        String query = "INSERT INTO Lista (IdK, IdF) VALUES (?,?)";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean removeMovieFromWatchlist(Integer userId, Integer movieId) {
        String query = "DELETE FROM Lista WHERE IdK = ? and IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);

            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean isMovieInWatchlist(Integer userId, Integer movieId) {
        String query = "SELECT IdK FROM Lista WHERE IdK = ? and IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            } catch (SQLException e) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public List<Integer> getMoviesInWatchlist(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdF FROM Lista WHERE IdK = ?";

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
    public List<Integer> getUsersWithMovieInWatchlist(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdK FROM Lista WHERE IdF = ?";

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
