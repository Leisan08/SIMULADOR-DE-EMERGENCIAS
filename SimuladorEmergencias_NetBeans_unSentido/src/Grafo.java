import java.util.Random;

public class Grafo {
    private Lugar primerLugar;
    private int totalLugares;

    private Sede primeraSede;

    private Random random = new Random();

    public Grafo(int cantidadLugares, int probabilidadCalle) {
        this(cantidadLugares, probabilidadCalle, 0);
    }

    public Grafo(int cantidadLugares, int probabilidadCalle, int probabilidadUnSentido) {
        if (cantidadLugares < 6) {
            cantidadLugares = 6;
        }

        generarLugares(cantidadLugares);
        generarCalles(probabilidadCalle);
        generarCallesUnSentido(probabilidadUnSentido);
        generarSedes();
    }

    private void generarLugares(int cantidad) {
        int columnas = (int) Math.ceil(Math.sqrt(cantidad * 1.4));
        int filas = (int) Math.ceil((double) cantidad / columnas);
        int espacioX = columnas == 1 ? 0 : 800 / (columnas - 1);
        int espacioY = filas == 1 ? 0 : 500 / (filas - 1);

        for (int i = 0; i < cantidad; i++) {
            Lugar nuevoLugar = new Lugar("L" + (i + 1));

            int columna = i % columnas;
            int fila = i / columnas;

            nuevoLugar.x = 100 + columna * espacioX
                    + random.nextInt(61) - 30;
            nuevoLugar.y = 100 + fila * espacioY
                    + random.nextInt(61) - 30;

            agregarLugar(nuevoLugar);
        }

        mezclarPosiciones();
    }

    private void agregarLugar(Lugar nuevoLugar) {
        if (primerLugar == null) {
            primerLugar = nuevoLugar;
            nuevoLugar.sig = nuevoLugar;
            nuevoLugar.ant = nuevoLugar;
        } else {
            Lugar ultimoLugar = primerLugar.ant;

            nuevoLugar.sig = primerLugar;
            nuevoLugar.ant = ultimoLugar;
            ultimoLugar.sig = nuevoLugar;
            primerLugar.ant = nuevoLugar;
        }
        totalLugares++;
    }

    private void mezclarPosiciones() {
        for (int i = totalLugares - 1; i > 0; i--) {
            Lugar lugarA = lugarEnPosicion(i);
            Lugar lugarB = lugarEnPosicion(random.nextInt(i + 1));

            int xTemporal = lugarA.x;
            int yTemporal = lugarA.y;
            lugarA.x = lugarB.x;
            lugarA.y = lugarB.y;
            lugarB.x = xTemporal;
            lugarB.y = yTemporal;
        }
    }

    private Lugar lugarEnPosicion(int posicion) {
        Lugar lugar;

        if (posicion < totalLugares / 2) {
            lugar = primerLugar;
            for (int i = 0; i < posicion; i++) {
                lugar = lugar.sig;
            }
        } else {
            lugar = primerLugar.ant;
            for (int i = totalLugares - 1; i > posicion; i--) {
                lugar = lugar.ant;
            }
        }
        return lugar;
    }

    public Lugar lugarAleatorio() {
        return lugarEnPosicion(random.nextInt(totalLugares));
    }

    public Lugar getPrimerLugar() {
        return primerLugar;
    }

    public int getTotalLugares() {
        return totalLugares;
    }

    private void generarCalles(int probabilidadCalle) {
        Lugar lugarNuevo = primerLugar.sig;
        for (int i = 1; i < totalLugares; i++) {
            Lugar lugarConectado = lugarEnPosicion(random.nextInt(i));
            int distancia = random.nextInt(20) + 1;
            agregarCalle(lugarNuevo, lugarConectado, distancia);
            agregarCalle(lugarConectado, lugarNuevo, distancia);
            lugarNuevo = lugarNuevo.sig;
        }

        Lugar lugarA = primerLugar;
        do {
            Lugar lugarB = lugarA.sig;
            while (lugarB != primerLugar) {
                if (!existeCalle(lugarA, lugarB)
                        && random.nextInt(100) < probabilidadCalle) {
                    int distancia = random.nextInt(20) + 1;
                    agregarCalle(lugarA, lugarB, distancia);
                    agregarCalle(lugarB, lugarA, distancia);
                }
                lugarB = lugarB.sig;
            }
            lugarA = lugarA.sig;
        } while (lugarA != primerLugar);
    }

    private void agregarCalle(Lugar origen, Lugar destino, int distancia) {
        Calle nuevaCalle = new Calle(distancia);
        nuevaCalle.destino = destino;

        if (origen.primeraCalle == null) {
            origen.primeraCalle = nuevaCalle;
        } else {
            Calle ultimaCalle = origen.primeraCalle;
            while (ultimaCalle.sig != null) ultimaCalle = ultimaCalle.sig;
            ultimaCalle.sig = nuevaCalle;
            nuevaCalle.ant = ultimaCalle;
        }
    }

    private Calle buscarCalle(Lugar origen, Lugar destino) {
        Calle calle = origen.primeraCalle;
        while (calle != null) {
            if (calle.destino == destino) return calle;
            calle = calle.sig;
        }
        return null;
    }

    private boolean existeCalle(Lugar origen, Lugar destino) {
        return buscarCalle(origen, destino) != null;
    }

    // Quita de la lista de 'origen' la calle que llega a 'destino'
    // y devuelve su distancia (0 si no existia).
    private int quitarCalle(Lugar origen, Lugar destino) {
        Calle calle = buscarCalle(origen, destino);
        if (calle == null) return 0;

        if (calle.ant != null) {
            calle.ant.sig = calle.sig;
        } else {
            origen.primeraCalle = calle.sig;
        }
        if (calle.sig != null) {
            calle.sig.ant = calle.ant;
        }
        return calle.distancia;
    }

    // Convierte algunas calles de doble sentido en calles de un solo sentido.
    // Solo se deja la conversion si todos los lugares siguen alcanzables entre si;
    // si no, la calle vuelve a ser de doble sentido.
    private void generarCallesUnSentido(int probabilidadUnSentido) {
        if (probabilidadUnSentido <= 0) return;

        Lugar lugarA = primerLugar;
        do {
            Lugar lugarB = lugarA.sig;
            while (lugarB != primerLugar) {
                if (existeCalle(lugarA, lugarB)
                        && random.nextInt(100) < probabilidadUnSentido) {
                    Lugar origen = lugarA;
                    Lugar destino = lugarB;
                    if (random.nextBoolean()) {
                        origen = lugarB;
                        destino = lugarA;
                    }

                    // Se conserva origen -> destino y se elimina destino -> origen
                    int distancia = quitarCalle(destino, origen);

                    if (esFuertementeConexo()) {
                        buscarCalle(origen, destino).unSentido = true;
                    } else {
                        agregarCalle(destino, origen, distancia);
                    }
                }
                lugarB = lugarB.sig;
            }
            lugarA = lugarA.sig;
        } while (lugarA != primerLugar);
    }

    // Verdadero si desde el primer lugar se llega a todos los demas
    // y desde todos los demas se puede volver al primero.
    private boolean esFuertementeConexo() {
        Lugar lugar = primerLugar.sig;
        while (lugar != primerLugar) {
            if (rutaMinima(primerLugar, lugar) == null
                    || rutaMinima(lugar, primerLugar) == null) {
                return false;
            }
            lugar = lugar.sig;
        }
        return true;
    }

    public int cantidadCallesUnSentido() {
        int total = 0;
        Lugar lugar = primerLugar;
        do {
            Calle calle = lugar.primeraCalle;
            while (calle != null) {
                if (calle.unSentido) total++;
                calle = calle.sig;
            }
            lugar = lugar.sig;
        } while (lugar != primerLugar);
        return total;
    }

    private void generarSedes() {
        int cantidadHospitales = random.nextInt(2) + 1;
        int cantidadBomberos = random.nextInt(2) + 1;
        int cantidadPolicias = random.nextInt(2) + 1;

        for (int i = 0; i < cantidadHospitales; i++) {
            agregarSede(new Sede("Hospital " + (i + 1),
                    "HOSPITAL", lugarSinSede()));
        }
        for (int i = 0; i < cantidadBomberos; i++) {
            agregarSede(new Sede("Bomberos " + (i + 1),
                    "BOMBEROS", lugarSinSede()));
        }
        for (int i = 0; i < cantidadPolicias; i++) {
            agregarSede(new Sede("Policia " + (i + 1),
                    "POLICIA", lugarSinSede()));
        }
    }

    private Lugar lugarSinSede() {
        Lugar lugar;
        do {
            lugar = lugarAleatorio();
        } while (lugarTieneSede(lugar));
        return lugar;
    }

    private boolean lugarTieneSede(Lugar lugar) {
        Sede sede = primeraSede;
        while (sede != null) {
            if (sede.lugar == lugar) return true;
            sede = sede.sig;
        }
        return false;
    }

    private void agregarSede(Sede nuevaSede) {
        if (primeraSede == null) {
            primeraSede = nuevaSede;
        } else {
            Sede ultimaSede = primeraSede;
            while (ultimaSede.sig != null) ultimaSede = ultimaSede.sig;
            ultimaSede.sig = nuevaSede;
            nuevaSede.ant = ultimaSede;
        }
    }

    public Sede getPrimeraSede() {
        return primeraSede;
    }

    // synchronized: Dijkstra deja datos temporales dentro de cada Lugar, y varios
    // hilos de emergencia pueden consultar rutas al mismo tiempo.
    public synchronized Ruta rutaMinima(Lugar origen, Lugar destino) {
        if (origen == null || destino == null) return null;

        reiniciarCalculoDeRuta();
        origen.distanciaAcumulada = 0;

        while (true) {
            Lugar lugarActual = lugarNoVisitadoMasCercano();

            if (lugarActual == null) break;
            if (lugarActual == destino) break;

            lugarActual.visitado = true;
            Calle calle = lugarActual.primeraCalle;

            while (calle != null) {
                Lugar vecino = calle.destino;

                if (!vecino.visitado) {
                    int nuevaDistancia = lugarActual.distanciaAcumulada + calle.distancia;

                    if (nuevaDistancia < vecino.distanciaAcumulada) {
                        vecino.distanciaAcumulada = nuevaDistancia;
                        vecino.lugarAnterior = lugarActual;
                    }
                }

                calle = calle.sig;
            }
        }

        if (destino.distanciaAcumulada == Integer.MAX_VALUE) return null;

        PasoRuta primerPaso = null;
        Lugar cursor = destino;
        while (cursor != null) {
            PasoRuta nuevoPaso = new PasoRuta(cursor);
            nuevoPaso.sig = primerPaso;
            if (primerPaso != null) primerPaso.ant = nuevoPaso;
            primerPaso = nuevoPaso;
            cursor = cursor.lugarAnterior;
        }

        return new Ruta(primerPaso, destino.distanciaAcumulada);
    }

    private void reiniciarCalculoDeRuta() {
        Lugar lugar = primerLugar;
        do {
            lugar.distanciaAcumulada = Integer.MAX_VALUE;
            lugar.lugarAnterior = null;
            lugar.visitado = false;
            lugar = lugar.sig;
        } while (lugar != primerLugar);
    }

    private Lugar lugarNoVisitadoMasCercano() {
        Lugar masCercano = null;
        int menorDistancia = Integer.MAX_VALUE;

        Lugar lugar = primerLugar;
        do {
            if (!lugar.visitado && lugar.distanciaAcumulada < menorDistancia) {
                menorDistancia = lugar.distanciaAcumulada;
                masCercano = lugar;
            }
            lugar = lugar.sig;
        } while (lugar != primerLugar);

        return masCercano;
    }

    public synchronized Sede sedeMasCercana(Lugar origen, String tipo) {
        Sede mejorSede = null;
        int menorCosto = Integer.MAX_VALUE;

        Sede sede = primeraSede;
        while (sede != null) {
            if (sede.tipo.equals(tipo)) {
                Ruta ruta = rutaMinima(origen, sede.lugar);

                if (ruta != null && ruta.costo < menorCosto) {
                    menorCosto = ruta.costo;
                    mejorSede = sede;
                }
            }
            sede = sede.sig;
        }
        return mejorSede;
    }

    public synchronized Sede sedeDeSalidaMasCercana(Lugar incidente, String tipo) {
        Sede mejorSede = null;
        int menorCosto = Integer.MAX_VALUE;

        Sede sede = primeraSede;
        while (sede != null) {
            if (sede.tipo.equals(tipo)) {
                Ruta ruta = rutaMinima(sede.lugar, incidente);

                if (ruta != null && ruta.costo < menorCosto) {
                    menorCosto = ruta.costo;
                    mejorSede = sede;
                }
            }
            sede = sede.sig;
        }
        return mejorSede;
    }
}
