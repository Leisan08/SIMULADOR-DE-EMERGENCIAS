public class Sede {
    String nombre;
    String tipo;
    Lugar lugar;
    Sede sig, ant;

    public Sede(String nombre, String tipo, Lugar lugar) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.lugar = lugar;
    }
}
