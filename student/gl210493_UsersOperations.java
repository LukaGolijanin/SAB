package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class gl210493_UsersOperations implements UsersOperations {

    private final Connection conn = DB.getInstance().getConnection();

    @Override
    public Integer addUser(String s) {
        String query = "INSERT INTO Korisnik (kor_ime) VALUES (?)";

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
    public Integer updateUser(Integer integer, String s) {
        String query = "UPDATE Korisnik SET kor_ime = ? WHERE IdK = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, s);
            ps.setInt(2, integer);

            return ps.executeUpdate() == 1 ? integer : null;
        } catch (Exception e) {
            return null;
        }

    }

    @Override
    public Integer removeUser(Integer integer) {
        String query = "DELETE FROM Korisnik WHERE IdK = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);

            if (ps.executeUpdate() == 0)
                return null;
            else
                return integer;
        } catch (Exception e) {
            return null;
        }

    }

    @Override
    public boolean doesUserExist(String s) {
        String query = "SELECT * FROM Korisnik WHERE kor_ime = ?";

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
    public Integer getUserId(String s) {
        String query = "SELECT IdK FROM Korisnik WHERE kor_ime = ?";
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
    public List<Integer> getAllUserIds() {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT IdK FROM Korisnik";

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
    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer integer) {
        List<Integer> list = new ArrayList<>();
        String query = "select f.IdF\n" +
                "from Film f join Zanr_Filma zf on f.IdF=zf.IdF\n" +
                "join dbo.OmiljeniZanrovi(?) o on zf.IdZ=o.IdZ\n" +
                "join Ocena occ on occ.IdF=f.IdF\n" +
                "where f.IdF not in (\n" +
                "\tselect oc.IdF\n" +
                "\tfrom Ocena oc\n" +
                "\twhere oc.IdK=?)\n" +
                "and f.IdF not in (\n" +
                "\tselect l.IdF\n" +
                "\tfrom Lista l\n" +
                "\twhere l.IdK=?)\n" +
                "group by f.IdF\n" +
                "having (count(*) >= 4 and avg(occ.ocena) >= 7.5)\n" +
                "\tor (count(*) < 4 and avg(occ.ocena) >= 9)\n" +
                "order by avg(occ.ocena) desc, f.IdF asc";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            ps.setInt(2, integer);
            ps.setInt(3, integer);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
                return Collections.emptyList();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
        //return Collections.emptyList();

    }

    @Override
    public Integer getRewards(Integer integer) {
       String query = "SELECT br_nagrada FROM Korisnik WHERE IdK = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
                return 0;
            } catch (Exception e) {
                return 0;
            }
        } catch (SQLException e) {
            return 0;
        }

    }

    @Override
    public List<String> getThematicSpecializations(Integer integer) {
        String query = """
                SELECT t.opis
                FROM Ocena o
                JOIN Zanr_Filma zf ON o.IdF=zf.IdF
                JOIN Tag t ON o.IdF=t.IdF
                WHERE o.IdK = ? AND o.ocena >= 8
                GROUP BY t.opis
                HAVING COUNT(*) >= 2
                """;

        List<String> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString(1));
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
    public String getUserDescription(Integer integer) {
        String query = """
                SELECT count(DISTINCT o.IdF) AS br_filmova,
                       count(DISTINCT t.opis) AS br_tagova
                FROM Ocena o LEFT JOIN Tag t on o.IdF=t.IdF
                WHERE o.IdK = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, integer);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int br_filmova = rs.getInt(1);
                    int br_tagova = rs.getInt(2);

                    if (br_filmova < 10) return "undefined";
                    else if (br_tagova < 10) return "focused";
                    else return "curious";
                }
            }
        } catch (SQLException e) {
            return "undefined";
        }

        return "undefined";
    }
}
