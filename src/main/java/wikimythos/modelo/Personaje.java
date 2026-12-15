package wikimythos.modelo;

public class Personaje {

    private final int id;
    private final String nombreGriego;
    private final String nombreLatino;
    private final String tipo;
    private final String region;   // nombre de la región; null dioses

    public Personaje(int id, String nombreGriego, String nombreLatino, String tipo, String region) {
        this.id = id;
        this.nombreGriego = nombreGriego;
        this.nombreLatino = nombreLatino;
        this.tipo = tipo;
        this.region = region;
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

    @Override
    public String toString() {
        return nombreGriego;
    }
}