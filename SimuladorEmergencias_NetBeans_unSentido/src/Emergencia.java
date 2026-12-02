public class Emergencia {
    int id;
    String tipo;
    Lugar lugar;
    String estado;
    Sede sedeSalida;
    Sede sedeRegreso;
    String rutaIda = "No calculada";
    String rutaVuelta = "No calculada";

    public Emergencia(int id, String tipo, Lugar lugar) {
        this.id = id;
        this.tipo = tipo;
        this.lugar = lugar;
        this.estado = "Generada";
    }

    public String servicioNecesario() {
        if (tipo.equals("ACCIDENTE")) {
            return "HOSPITAL";
        } else if (tipo.equals("INCENDIO")) {
            return "BOMBEROS";
        } else {
            return "POLICIA";
        }
    }

    public String nombreUnidad() {
        if (tipo.equals("ACCIDENTE")) {
            return "Ambulancia";
        } else if (tipo.equals("INCENDIO")) {
            return "Camion de bomberos";
        } else {
            return "Patrulla";
        }
    }
}
