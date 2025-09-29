package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.MoviesOperations;

import javax.swing.plaf.nimbus.State;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_MoviesOperations implements MoviesOperations {

    Connection conn = DB.getInstance().getConnection();

    @Override
    public Integer addMovie(String name, Integer genreId, String director) {
        if (genreId == null) return null;
        String queryFilm = "INSERT INTO Film (naziv, reziser) VALUES (?, ?)";
        String queryZanr = "INSERT INTO Zanr_Filma (IdF, IdZ) VALUES (?, ?)";
        String zanrPostoji = "SELECT IdZ FROM Zanr WHERE IdZ = ?";

        int validGenreId;
        try (PreparedStatement pr = conn.prepareStatement(zanrPostoji)) {
            pr.setInt(1, genreId);

            try (ResultSet rs = pr.executeQuery()) {
                if (rs.next()) {
                    validGenreId = rs.getInt(1);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        try {
            conn.setAutoCommit(false); // start transaction

            int newIdF;

            try (PreparedStatement ps = conn.prepareStatement(queryFilm, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, director);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return null;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        newIdF = rs.getInt(1);
                    } else {
                        conn.rollback();
                        return null;
                    }
                }
            }

            // ubacujemo u Zanr_Filma
            try (PreparedStatement ps2 = conn.prepareStatement(queryZanr)) {
                ps2.setInt(1, newIdF);
                ps2.setInt(2, validGenreId);
                if (ps2.executeUpdate() == 0) {
                    conn.rollback();
                    return null;
                }
            }

            conn.commit(); // sve OK
            return newIdF;

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            return null;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }

    @Override
    public Integer updateMovieTitle(Integer integer, String s) {
        String query = "UPDATE Film SET naziv = ? WHERE IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            ps.setInt(2, integer);

            return ps.executeUpdate() == 0 ? null : integer;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Integer addGenreToMovie(Integer movieId, Integer genreId) {
        String provera = "SELECT 1 FROM Zanr_Filma WHERE IdF = ? and IdZ=?";
        String query = "INSERT INTO Zanr_Filma (IdF, IdZ) VALUES (?, ?)";

        try (PreparedStatement pr = conn.prepareStatement(provera)) {
            pr.setInt(1, movieId);
            pr.setInt(2, genreId);

            try (ResultSet rs = pr.executeQuery()) {
                if (rs.next()) {
                    return null;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, movieId);
            ps.setInt(2, genreId);

            ps.executeUpdate();

            return movieId;

        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public Integer removeGenreFromMovie(Integer integer, Integer integer1) {
        String query  = "DELETE FROM Zanr_Filma WHERE IdF = ? and  IdZ = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            ps.setInt(2, integer1);

            if (ps.executeUpdate() == 0)
                return null;
            else
                return integer;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Integer updateMovieDirector(Integer integer, String s) {
        String query = "UPDATE Film SET reziser = ? WHERE IdF = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            ps.setInt(2, integer);
            return ps.executeUpdate() == 0 ? null : integer;
        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public Integer removeMovie(Integer integer) {
        String query_pre = "DELETE FROM Zanr_Filma WHERE IdF = ?";
        String query = "DELETE FROM Film WHERE IdF = ?";

        try (PreparedStatement ps = conn.prepareStatement(query_pre)) {
            ps.setInt(1, integer);

            if (ps.executeUpdate() == 0)
                return null;
            else {
                try (PreparedStatement pst = conn.prepareStatement(query)) {
                    pst.setInt(1, integer);

                    if (pst.executeUpdate() == 0)
                        return null;
                    else
                        return integer;
                }
            }

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Integer> getMovieIds(String s, String s1) {
        String query = "SELECT IdF FROM Film WHERE naziv=? and reziser=?";
        List<Integer> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            ps.setString(2, s1);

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

    @Override
    public List<Integer> getAllMovieIds() {
        String query = "SELECT IdF FROM Film";
        List<Integer> list = new ArrayList<>();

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

    @Override
    public List<Integer> getMovieIdsByGenre(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdF FROM Zanr_Filma WHERE IdZ = ? ";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);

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

    @Override
    public List<Integer> getGenreIdsForMovie(Integer integer) {
        String query = "SELECT IdZ FROM Zanr_Filma WHERE IdF=?";
        List<Integer> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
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

    @Override
    public List<Integer> getMovieIdsByDirector(String s) {
        String query = "SELECT IdF FROM Film WHERE reziser=?";
        List<Integer> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1,s);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));

                }
                return list;
            }  catch (SQLException e) {
                return Collections.emptyList();
            }
        } catch (SQLException e) {
            return Collections.emptyList();
        }

    }
}
