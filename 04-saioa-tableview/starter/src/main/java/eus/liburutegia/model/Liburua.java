package eus.liburutegia.model;

/**
 * Liburu bat: datu-baseko "liburua" taulako errenkada bat.
 *
 * TableView-ak getter-ak erabiltzen ditu gelaxkak betetzeko:
 * FXMLko property="izenburua" → getIzenburua().
 */
public class Liburua {

    private int id;
    private String izenburua;
    private String egilea;
    private int urtea;
    private String generoa;
    private String formatua;
    private boolean eskuragarri;

    /** Datu-basetik irakurritako liburu bat (DAOak erabiltzen du). */
    public Liburua(int id, String izenburua, String egilea, int urtea,
                   String generoa, String formatua, boolean eskuragarri) {
        this.id = id;
        this.izenburua = izenburua;
        this.egilea = egilea;
        this.urtea = urtea;
        this.generoa = generoa;
        this.formatua = formatua;
        this.eskuragarri = eskuragarri;
    }

    /** Liburu berri bat, formulariotik. Oraindik ez du id-rik (datu-baseak emango dio). */
    public Liburua(String izenburua, String egilea, int urtea,
                   String generoa, String formatua, boolean eskuragarri) {
        this(0, izenburua, egilea, urtea, generoa, formatua, eskuragarri);
    }

    public int getId() { return id; }

    public String getIzenburua() { return izenburua; }

    public void setIzenburua(String izenburua) { this.izenburua = izenburua; }

    public String getEgilea() { return egilea; }

    public void setEgilea(String egilea) { this.egilea = egilea; }

    public int getUrtea() { return urtea; }

    public void setUrtea(int urtea) { this.urtea = urtea; }

    public String getGeneroa() { return generoa; }

    public void setGeneroa(String generoa) { this.generoa = generoa; }

    public String getFormatua() { return formatua; }

    public void setFormatua(String formatua) { this.formatua = formatua; }

    public boolean isEskuragarri() { return eskuragarri; }

    public void setEskuragarri(boolean eskuragarri) { this.eskuragarri = eskuragarri; }

    @Override
    public String toString() {
        return izenburua + " (" + egilea + ", " + urtea + ")";
    }
}
