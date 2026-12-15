package wikimythos.modelo;

// Fila de lista de eventos: obra y canto y título
public class Evento {

    private final int id;
    private final String obra;
    private final int canto;
    private final String titulo;

    public Evento(int id, String obra, int canto, String titulo) {
        this.id = id;
        this.obra = obra;
        this.canto = canto;
        this.titulo = titulo;
    }

    public int getId() {
        return id;
    }

    public String getObra() {
        return obra;
    }

    public int getCanto() {
        return canto;
    }

    public String getTitulo() {
        return titulo;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
