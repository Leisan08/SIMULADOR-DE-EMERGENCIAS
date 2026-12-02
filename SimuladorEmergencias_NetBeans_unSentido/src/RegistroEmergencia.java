public class RegistroEmergencia {
    int id;
    String tipo;
    String ubicacion;
    String sedeSalida;
    String sedeRegreso;
    String rutaIda;
    String rutaVuelta;
    String resultado;

    public RegistroEmergencia(Emergencia emergencia) {
        id = emergencia.id;
        tipo = emergencia.tipo;
        ubicacion = emergencia.lugar.nombre;
        sedeSalida = emergencia.sedeSalida == null ? "No asignada" : emergencia.sedeSalida.nombre;
        sedeRegreso = emergencia.sedeRegreso == null ? "No asignada" : emergencia.sedeRegreso.nombre;
        rutaIda = emergencia.rutaIda;
        rutaVuelta = emergencia.rutaVuelta;
        resultado = emergencia.estado;
    }

    public String toString() {
        return "Emergencia #" + id
                + "\nTipo: " + tipo
                + "\nUbicacion: " + ubicacion
                + "\nSede de salida: " + sedeSalida
                + "\nSede de regreso: " + sedeRegreso
                + "\nRuta de ida: " + rutaIda
                + "\nRuta de regreso: " + rutaVuelta
                + "\nResultado: " + resultado;
    }
}
