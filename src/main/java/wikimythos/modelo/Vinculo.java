package wikimythos.modelo;

// una arista del árbol: progenitor -> hijo, con su nivel
public class Vinculo {

    private final int nivel;
    private final int idProgenitor;
    private final String progenitor;
    private final int idHijo;
    private final String hijo;

    public Vinculo(int nivel, int idProgenitor, String progenitor, int idHijo, String hijo) {
        this.nivel = nivel;
        this.idProgenitor = idProgenitor;
        this.progenitor = progenitor;
        this.idHijo = idHijo;
        this.hijo = hijo;
    }

    public int getNivel() {
        return nivel;
    }

    public int getIdProgenitor() {
        return idProgenitor;
    }

    public String getProgenitor() {
        return progenitor;
    }

    public int getIdHijo() {
        return idHijo;
    }

    public String getHijo() {
        return hijo;
    }
}