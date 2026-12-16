package wikimythos.modelo;

public class Personaje {

    private final int id;
    private final String nombreGriego;
    private final String nombreLatino;
    private final String tipo;
    private final String region;   // nombre de la región; null dioses

    // Solo para la ficha pantalla 2
    private final String genero;
    private final String descripcion;
    private final String pueblo;
    private final String bando;

    // Ficha completa q2.1
    public Personaje(int id, String nombreGriego, String nombreLatino, String tipo, String region,
                     String genero, String descripcion, String pueblo, String bando) {
        this.id = id;
        this.nombreGriego = nombreGriego;
        this.nombreLatino = nombreLatino;
        this.tipo = tipo;
        this.region = region;
        this.genero = genero;
        this.descripcion = descripcion;
        this.pueblo = pueblo;
        this.bando = bando;
    }

    // Fila de una lista (búsqueda, progenitores, hijos)
    public Personaje(int id, String nombreGriego, String nombreLatino, String tipo, String region) {
        this(id, nombreGriego, nombreLatino, tipo, region, null, null, null, null);
    }

    public int getId() {
        return id;
    }

    public String getNombreGriego() {
        return nombreGriego;
    }

    public String getNombreLatino() {
        return nombreLatino;
    }

    public String getTipo() {
        return tipo;
    }

    public String getRegion() {
        return region;
    }

    public String getGenero() {
        return genero;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getPueblo() {
        return pueblo;
    }

    public String getBando() {
        return bando;
    }

    //así se distingue a cada personaje por su región, com los dos Áyax!!
    @Override
    public String toString() {
        return region == null ? nombreGriego : nombreGriego + " (" + region + ")";
    }
}