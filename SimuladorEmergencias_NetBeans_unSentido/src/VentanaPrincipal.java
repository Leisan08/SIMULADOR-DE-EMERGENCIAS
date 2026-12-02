import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class VentanaPrincipal extends javax.swing.JFrame {
    private Grafo grafo;
    private PanelMapa panelMapa;
    private Historial historial = new Historial();

    // Estos contadores solo se tocan desde el hilo de eventos de Swing.
    private int emergenciasActivas = 0;
    private int siguienteIdEmergencia = 1;

    // Se pueden generar emergencias sin limite, pero solo 3 activas a la vez.
    private final int MAX_EMERGENCIAS_SIMULTANEAS = 3;
    private final int PAUSA_PASO_MS = 650;
    private final int PAUSA_ATENCION_MS = 1500;
    private Random random = new Random();

    public VentanaPrincipal() {
        initComponents();

        grafo = new Grafo(12, 20, 40);
        panelMapa = new PanelMapa(grafo.getPrimerLugar(), grafo.getPrimeraSede());
        jPanelMapa.setLayout(new BorderLayout());
        jPanelMapa.add(panelMapa, BorderLayout.CENTER);

        jTextAreaInfo.setLineWrap(true);
        jTextAreaInfo.setWrapStyleWord(true);

        mostrarSedes();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {
        jButtonGenerar = new javax.swing.JButton();
        jLabelEstado = new javax.swing.JLabel();
        jPanelMapa = new javax.swing.JPanel();
        jLabelInformacion = new javax.swing.JLabel();
        jScrollPaneInfo = new javax.swing.JScrollPane();
        jTextAreaInfo = new javax.swing.JTextArea();
        jButtonPrimera = new javax.swing.JButton();
        jButtonAnterior = new javax.swing.JButton();
        jButtonSiguiente = new javax.swing.JButton();
        jButtonUltima = new javax.swing.JButton();
        jLabelHistorial = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Simulador de emergencias");

        jButtonGenerar.setText("Generar emergencia");
        jButtonGenerar.addActionListener(this::jButtonGenerarActionPerformed);

        jLabelEstado.setText("Simulacion lista.");

        jPanelMapa.setBorder(javax.swing.BorderFactory.createTitledBorder("Mapa de la ciudad"));
        jPanelMapa.setPreferredSize(new java.awt.Dimension(650, 450));

        jLabelInformacion.setText("Informacion");

        jTextAreaInfo.setEditable(false);
        jTextAreaInfo.setColumns(20);
        jTextAreaInfo.setRows(5);
        jScrollPaneInfo.setViewportView(jTextAreaInfo);

        jButtonPrimera.setText("Primera");
        jButtonPrimera.addActionListener(this::jButtonPrimeraActionPerformed);

        jButtonAnterior.setText("Anterior");
        jButtonAnterior.addActionListener(this::jButtonAnteriorActionPerformed);

        jButtonSiguiente.setText("Siguiente");
        jButtonSiguiente.addActionListener(this::jButtonSiguienteActionPerformed);

        jButtonUltima.setText("\u00DAltima");
        jButtonUltima.addActionListener(this::jButtonUltimaActionPerformed);

        jLabelHistorial.setText("Historial:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButtonGenerar)
                        .addGap(18, 18, 18)
                        .addComponent(jLabelEstado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanelMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabelInformacion)
                            .addComponent(jScrollPaneInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabelHistorial)
                        .addGap(18, 18, 18)
                        .addComponent(jButtonPrimera)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonAnterior)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonSiguiente)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonUltima)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonGenerar)
                    .addComponent(jLabelEstado))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabelInformacion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPaneInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelHistorial)
                    .addComponent(jButtonPrimera)
                    .addComponent(jButtonAnterior)
                    .addComponent(jButtonSiguiente)
                    .addComponent(jButtonUltima))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>

    private void jButtonGenerarActionPerformed(java.awt.event.ActionEvent evt) {
        generarEmergencia();
    }

    private void jButtonPrimeraActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarRegistro(historial.primero());
    }

    private void jButtonAnteriorActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarRegistro(historial.anterior());
    }

    private void jButtonSiguienteActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarRegistro(historial.siguiente());
    }

    private void jButtonUltimaActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarRegistro(historial.ultimo());
    }

    private void mostrarSedes() {
        String texto = "Lugares: " + grafo.getTotalLugares() + "\n";
        texto += "Calles de un sentido: " + grafo.cantidadCallesUnSentido() + "\n\n";
        texto += "Sedes:\n";
        Sede sede = grafo.getPrimeraSede();
        while (sede != null) {
            texto += sede.nombre + " - " + sede.lugar.nombre + "\n";
            sede = sede.sig;
        }
        jTextAreaInfo.setText(texto);
    }

    // Se ejecuta en el hilo de eventos (clic del boton). Crea la emergencia y
    // lanza un hilo propio para atenderla, asi la ventana sigue respondiendo.
    private void generarEmergencia() {
        if (emergenciasActivas >= MAX_EMERGENCIAS_SIMULTANEAS) {
            jLabelEstado.setText("Hay " + MAX_EMERGENCIAS_SIMULTANEAS
                    + " emergencias activas. Espere a que finalice una.");
            return;
        }

        int numeroTipo = random.nextInt(3);
        String tipo;
        if (numeroTipo == 0) {
            tipo = "ACCIDENTE";
        } else if (numeroTipo == 1) {
            tipo = "INCENDIO";
        } else {
            tipo = "ASALTO";
        }
        Lugar lugar = grafo.lugarAleatorio();
        final Emergencia emergencia = new Emergencia(siguienteIdEmergencia++, tipo, lugar);

        emergenciasActivas++;

        // La unidad aun no sale de ninguna sede: solo se ve el punto de la emergencia.
        final UnidadVisual unidad = new UnidadVisual(emergencia, null);
        panelMapa.agregarUnidad(unidad);

        jLabelEstado.setText("Emergencia " + emergencia.id + " generada: " + tipo
                + " en " + lugar.nombre + " (activas: " + emergenciasActivas
                + "/" + MAX_EMERGENCIAS_SIMULTANEAS + ")");

        Thread hilo = new Thread(() -> atenderEmergencia(emergencia, unidad),
                "Emergencia-" + emergencia.id);
        hilo.setDaemon(true);
        hilo.start();
    }

    // Se ejecuta en el hilo propio de cada emergencia. Aqui se calculan las rutas
    // y se espera con sleep; todo cambio visible se hace con invokeLater.
    private void atenderEmergencia(Emergencia emergencia, UnidadVisual unidad) {
        try {
            String servicio = emergencia.servicioNecesario();

            // IDA: sede del servicio con menor costo de ruta hacia el incidente
            Sede sedeSalida = grafo.sedeDeSalidaMasCercana(emergencia.lugar, servicio);
            if (sedeSalida == null) {
                emergencia.rutaIda = "Sin ruta";
                finalizarAtencion(emergencia, unidad, "Sin sede o ruta de ida",
                        "Emergencia " + emergencia.id + ": ninguna sede de " + servicio
                        + " puede llegar al incidente.");
                return;
            }

            Ruta rutaIda = grafo.rutaMinima(sedeSalida.lugar, emergencia.lugar);
            if (rutaIda == null) {
                emergencia.rutaIda = "Sin ruta";
                finalizarAtencion(emergencia, unidad, "Sin ruta de ida",
                        "Emergencia " + emergencia.id + ": no hay ruta de ida desde "
                        + sedeSalida.nombre + ".");
                return;
            }

            emergencia.sedeSalida = sedeSalida;
            emergencia.rutaIda = textoRuta(rutaIda);
            emergencia.estado = "En camino";
            mostrarEstado("Emergencia " + emergencia.id + " (" + emergencia.tipo + " en "
                    + emergencia.lugar.nombre + "): sale " + sedeSalida.nombre
                    + ", ida costo " + rutaIda.costo);
            recorrer(unidad, rutaIda, false);

            emergencia.estado = "Atendiendo";
            mostrarEstado("Emergencia " + emergencia.id + ": atendiendo el incidente.");
            Thread.sleep(PAUSA_ATENCION_MS);

            // REGRESO: se recalcula desde el incidente hacia todas las sedes compatibles
            Sede sedeRegreso = grafo.sedeMasCercana(emergencia.lugar, servicio);
            if (sedeRegreso == null) {
                emergencia.rutaVuelta = "Sin ruta";
                finalizarAtencion(emergencia, unidad, "Atendida; sin sede de regreso",
                        "Emergencia " + emergencia.id + ": atendida, pero ninguna sede de "
                        + servicio + " es alcanzable para el regreso.");
                return;
            }

            Ruta rutaVuelta = grafo.rutaMinima(emergencia.lugar, sedeRegreso.lugar);
            if (rutaVuelta == null) {
                emergencia.rutaVuelta = "Sin ruta";
                finalizarAtencion(emergencia, unidad, "Atendida; sin ruta de regreso",
                        "Emergencia " + emergencia.id + ": atendida, pero no hay ruta de regreso.");
                return;
            }

            emergencia.sedeRegreso = sedeRegreso;
            emergencia.rutaVuelta = textoRuta(rutaVuelta);
            emergencia.estado = "Regresando";
            mostrarEstado("Emergencia " + emergencia.id + ": regresa a " + sedeRegreso.nombre
                    + ", regreso costo " + rutaVuelta.costo);
            recorrer(unidad, rutaVuelta, true);

            finalizarAtencion(emergencia, unidad, "Atendida y unidad regresada",
                    "Emergencia " + emergencia.id + " finalizada.");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            finalizarAtencion(emergencia, unidad, "Interrumpida",
                    "Emergencia " + emergencia.id + " interrumpida.");
        } catch (RuntimeException ex) {
            finalizarAtencion(emergencia, unidad, "Error inesperado",
                    "Emergencia " + emergencia.id + ": error inesperado, el programa continua.");
        }
    }

    // Mueve la unidad un lugar por paso, esperando entre pasos.
    private void recorrer(UnidadVisual unidad, Ruta ruta, boolean regresando)
            throws InterruptedException {
        SwingUtilities.invokeLater(() -> {
            unidad.regresando = regresando;
        });

        PasoRuta paso = ruta.primerPaso;
        while (paso != null) {
            final PasoRuta actual = paso;
            SwingUtilities.invokeLater(() -> {
                unidad.lugarActual = actual.lugar;
                unidad.pasoActual = actual.sig;
                panelMapa.repaint();
            });
            Thread.sleep(PAUSA_PASO_MS);
            paso = paso.sig;
        }
    }

    private String textoRuta(Ruta ruta) {
        String texto = "";
        PasoRuta paso = ruta.primerPaso;
        while (paso != null) {
            texto += paso.lugar.nombre;
            if (paso.sig != null) texto += " -> ";
            paso = paso.sig;
        }
        return texto + " (costo " + ruta.costo + ")";
    }

    // Puede llamarse desde cualquier hilo.
    private void mostrarEstado(String mensaje) {
        SwingUtilities.invokeLater(() -> jLabelEstado.setText(mensaje));
    }

    // Puede llamarse desde cualquier hilo; el cierre se hace en el hilo de Swing.
    private void finalizarAtencion(Emergencia emergencia, UnidadVisual unidad,
            String estadoFinal, String mensaje) {
        SwingUtilities.invokeLater(() -> {
            emergencia.estado = estadoFinal;
            emergenciasActivas--;
            historial.agregar(new RegistroEmergencia(emergencia));
            panelMapa.quitarUnidad(unidad);
            jLabelEstado.setText(mensaje + " (activas: " + emergenciasActivas
                    + "/" + MAX_EMERGENCIAS_SIMULTANEAS + ")");
            mostrarRegistro(historial.ultimo());
        });
    }

    private void mostrarRegistro(RegistroEmergencia registro) {
        if (registro == null) {
            jTextAreaInfo.setText("No hay emergencias registradas.");
        } else {
            jTextAreaInfo.setText(registro.toString());
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButtonGenerar;
    private javax.swing.JButton jButtonPrimera;
    private javax.swing.JButton jButtonAnterior;
    private javax.swing.JButton jButtonSiguiente;
    private javax.swing.JButton jButtonUltima;
    private javax.swing.JLabel jLabelEstado;
    private javax.swing.JLabel jLabelHistorial;
    private javax.swing.JLabel jLabelInformacion;
    private javax.swing.JPanel jPanelMapa;
    private javax.swing.JScrollPane jScrollPaneInfo;
    private javax.swing.JTextArea jTextAreaInfo;
    // End of variables declaration
}
