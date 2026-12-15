package wikimythos.modelo;

public class Epiteto {

    private final String original;
    private final String enEspanol;

    public Epiteto(String original, String enEspanol) {
        this.original = original;
        this.enEspanol = enEspanol;
    }

    public String getOriginal() {
        return original;
    }

    public String getEnEspanol() {
        return enEspanol;
    }

    // La lista de la ficha muestra esto
    @Override
    public String toString() {
        return original + " — " + enEspanol;
    }
}