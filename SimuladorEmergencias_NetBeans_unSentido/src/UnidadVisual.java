public class UnidadVisual {
    Emergencia emergencia;
    Lugar lugarActual;
    boolean regresando;

    PasoRuta pasoActual;

    UnidadVisual sig, ant;

    public UnidadVisual(Emergencia emergencia, Lugar lugarInicial) {
        this.emergencia = emergencia;
        this.lugarActual = lugarInicial;
    }

    public void asignarRuta(Ruta ruta) {
        pasoActual = ruta.primerPaso;
    }
}
