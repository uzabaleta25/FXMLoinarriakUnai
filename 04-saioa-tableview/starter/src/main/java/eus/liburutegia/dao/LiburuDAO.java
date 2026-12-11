package eus.liburutegia.dao;

import eus.liburutegia.model.Liburua;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * "liburua" taularen DAOa. Kontrolatzaileek metodo hauei deitzen diete; ez dute SQLrik idazten.
 *
 * Metodoek List itzultzen dute, ez ObservableList: DAOak ez du JavaFX ezagutzen.
 * SQLException bat RuntimeException batean biltzen da, kontrolatzaileek try/catch behar ez izateko.
 */
public class LiburuDAO {

    private static final String HAUTATU =
            "SELECT id, izenburua, egilea, urtea, generoa, formatua, eskuragarri FROM liburua";

    /** Liburu guztiak, izenburuaren arabera ordenatuta. */
    public List<Liburua> getAll() {
        String sql = HAUTATU + " ORDER BY izenburua";
        try (Connection konexioa = Konexioa.konektatu();
             PreparedStatement agindua = konexioa.prepareStatement(sql);
             ResultSet emaitza = agindua.executeQuery()) {
            return zerrendaSortu(emaitza);
        } catch (SQLException e) {
            throw new RuntimeException("Errorea liburuak irakurtzean: " + e.getMessage(), e);
        }
    }

    /**
     * Bilaketa-pantailako irizpideekin bat datozen liburuak.
     *
     * @param testua      izenburuan edo egilean bilatzen da (zati bat nahikoa da; hutsik: guztiak)
     * @param generoa     "Guztiak" edo null bada, ez da generoaren arabera iragazten
     * @param urteMin     urte hau edo berriagoak
     * @param formatua    "Paperean" edo "Digitala" (RadioButton-aren testua)
     * @param eskuragarri true bada, eskuragarri daudenak bakarrik
     */
    public List<Liburua> bilatu(String testua, String generoa, int urteMin,
                                String formatua, boolean eskuragarri) {
        boolean generoaIragazi = generoa != null && !generoa.equals("Guztiak");

        String sql = HAUTATU
                + " WHERE (izenburua LIKE ? OR egilea LIKE ?) AND urtea >= ? AND formatua = ?"
                + (generoaIragazi ? " AND generoa = ?" : "")
                + (eskuragarri ? " AND eskuragarri = TRUE" : "")
                + " ORDER BY izenburua";

        // LIKE '%atxaga%': "atxaga" testua edozein lekutan
        String patroia = "%" + (testua == null ? "" : testua.trim()) + "%";

        try (Connection konexioa = Konexioa.konektatu();
             PreparedStatement agindua = konexioa.prepareStatement(sql)) {
            // ? bakoitzari balio bat, ordenan. Ez da testua SQLan zuzenean itsasten (SQL injekzioa).
            agindua.setString(1, patroia);
            agindua.setString(2, patroia);
            agindua.setInt(3, urteMin);
            agindua.setString(4, formatua);
            if (generoaIragazi) {
                agindua.setString(5, generoa);
            }
            try (ResultSet emaitza = agindua.executeQuery()) {
                return zerrendaSortu(emaitza);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errorea bilatzean: " + e.getMessage(), e);
        }
    }

    /** Liburu berri bat gordetzen du. Datu-baseak id berri bat ematen dio. */
    public void gehitu(Liburua liburua) {
        String sql = "INSERT INTO liburua (izenburua, egilea, urtea, generoa, formatua, eskuragarri)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection konexioa = Konexioa.konektatu();
             PreparedStatement agindua = konexioa.prepareStatement(sql)) {
            agindua.setString(1, liburua.getIzenburua());
            agindua.setString(2, liburua.getEgilea());
            agindua.setInt(3, liburua.getUrtea());
            agindua.setString(4, liburua.getGeneroa());
            agindua.setString(5, liburua.getFormatua());
            agindua.setBoolean(6, liburua.isEskuragarri());
            agindua.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errorea gordetzean: " + e.getMessage(), e);
        }
    }

    /** Lehendik dagoen liburu baten datuak aldatzen ditu. */
    public void eguneratu(Liburua liburua) {
        String sql = "UPDATE liburua SET izenburua = ?, egilea = ?, urtea = ?,"
                + " generoa = ?, formatua = ?, eskuragarri = ? WHERE id = ?";
        try (Connection konexioa = Konexioa.konektatu();
             PreparedStatement agindua = konexioa.prepareStatement(sql)) {
            agindua.setString(1, liburua.getIzenburua());
            agindua.setString(2, liburua.getEgilea());
            agindua.setInt(3, liburua.getUrtea());
            agindua.setString(4, liburua.getGeneroa());
            agindua.setString(5, liburua.getFormatua());
            agindua.setBoolean(6, liburua.isEskuragarri());
            agindua.setInt(7, liburua.getId());
            agindua.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errorea eguneratzean: " + e.getMessage(), e);
        }
    }

    /** Liburu bat ezabatzen du, bere id-aren arabera. */
    public void ezabatu(int id) {
        String sql = "DELETE FROM liburua WHERE id = ?";
        try (Connection konexioa = Konexioa.konektatu();
             PreparedStatement agindua = konexioa.prepareStatement(sql)) {
            agindua.setInt(1, id);
            agindua.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errorea ezabatzean: " + e.getMessage(), e);
        }
    }

    /** ResultSet-eko errenkada bakoitzetik Liburua objektu bat. */
    private List<Liburua> zerrendaSortu(ResultSet emaitza) throws SQLException {
        List<Liburua> liburuak = new ArrayList<>();
        while (emaitza.next()) {
            liburuak.add(new Liburua(
                    emaitza.getInt("id"),
                    emaitza.getString("izenburua"),
                    emaitza.getString("egilea"),
                    emaitza.getInt("urtea"),
                    emaitza.getString("generoa"),
                    emaitza.getString("formatua"),
                    emaitza.getBoolean("eskuragarri")));
        }
        return liburuak;
    }
}
