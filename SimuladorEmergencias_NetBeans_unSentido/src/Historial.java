public class Historial {
    private class Nodo {
        RegistroEmergencia registro;
        Nodo sig, ant;

        Nodo(RegistroEmergencia registro) {
            this.registro = registro;
        }
    }

    private Nodo primerNodo;
    private Nodo nodoActual;
    private int totalRegistros;

    public void agregar(RegistroEmergencia registro) {
        Nodo nuevoNodo = new Nodo(registro);

        if (primerNodo == null) {
            primerNodo = nuevoNodo;
            nuevoNodo.sig = nuevoNodo;
            nuevoNodo.ant = nuevoNodo;
        } else {
            Nodo ultimoNodo = primerNodo.ant;

            nuevoNodo.sig = primerNodo;
            nuevoNodo.ant = ultimoNodo;
            ultimoNodo.sig = nuevoNodo;
            primerNodo.ant = nuevoNodo;
        }

        totalRegistros++;
        nodoActual = nuevoNodo;
    }

    public RegistroEmergencia primero() {
        if (primerNodo == null) return null;
        nodoActual = primerNodo;
        return nodoActual.registro;
    }

    public RegistroEmergencia ultimo() {
        if (primerNodo == null) return null;
        nodoActual = primerNodo.ant;
        return nodoActual.registro;
    }

    public RegistroEmergencia siguiente() {
        if (nodoActual == null) return null;
        nodoActual = nodoActual.sig;
        return nodoActual.registro;
    }

    public RegistroEmergencia anterior() {
        if (nodoActual == null) return null;
        nodoActual = nodoActual.ant;
        return nodoActual.registro;
    }

    public int cantidad() {
        return totalRegistros;
    }
}
