package eus.liburutegia.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * MySQLrekin konexioa irekitzen du.
 *
 * Datuak (url, erabiltzailea, pasahitza) ez daude kodean: src/main/resources/konexioa.properties
 * fitxategian daude, eta fitxategi hori ez da GitHubera igotzen (.gitignore).
 */
public final class Konexioa {

    private static final String FITXATEGIA = "/konexioa.properties";

    private Konexioa() {
        // Ez da instantziatzen: metodo estatikoak bakarrik.
    }

    /** Konexio berri bat. Deitzaileak itxi behar du (try-with-resources). */
    public static Connection konektatu() throws SQLException {
        Properties datuak = irakurriDatuak();
        return DriverManager.getConnection(
                datuak.getProperty("url"),
                datuak.getProperty("erabiltzailea"),
                datuak.getProperty("pasahitza"));
    }

    private static Properties irakurriDatuak() {
        try (InputStream sarrera = Konexioa.class.getResourceAsStream(FITXATEGIA)) {
            if (sarrera == null) {
                throw new IllegalStateException("Ez da aurkitu konexioa.properties. "
                        + "Kopiatu src/main/resources/konexioa.properties.adibidea, "
                        + "izena aldatu (konexioa.properties) eta jarri zure pasahitza.");
            }
            Properties datuak = new Properties();
            datuak.load(sarrera);
            return datuak;
        } catch (IOException e) {
            throw new UncheckedIOException("Ezin izan da irakurri konexioa.properties", e);
        }
    }
}
