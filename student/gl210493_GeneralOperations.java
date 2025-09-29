package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.DB;
import rs.ac.bg.etf.sab.operations.GeneralOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class gl210493_GeneralOperations implements GeneralOperations {

    Connection conn = DB.getInstance().getConnection();
    @Override
    public void eraseAll() {
        String[] tabele = {"Ocena","Lista", "Zanr_Filma", "Tag", "Zanr", "Korisnik","Film"};

        try (Statement stmt = conn.createStatement()) {
            for (String tabela: tabele) {
                stmt.executeUpdate("DELETE FROM " + tabela);
                if (tabela.equals("Korisnik") || tabela.equals("Film") || tabela.equals("Zanr") || tabela.equals("Tag")) {
                    stmt.executeUpdate("DBCC CHECKIDENT ('" + tabela + "', RESEED, 0)");
                }
            }
        } catch (SQLException er) {
            er.printStackTrace();
        }
    }
}
