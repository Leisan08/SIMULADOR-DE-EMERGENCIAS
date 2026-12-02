public class Lugar {
    String nombre;
    Lugar sig, ant;
    Calle primeraCalle;

    int x, y;

    int distanciaAcumulada;
    Lugar lugarAnterior;
    boolean visitado;

    public Lugar(String nombre) {
        this.nombre = nombre;
    }
}
