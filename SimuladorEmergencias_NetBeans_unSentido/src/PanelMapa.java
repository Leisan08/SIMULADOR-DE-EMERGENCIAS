import javax.swing.*;
import java.awt.*;

public class PanelMapa extends JPanel {
    private Lugar primerLugar;
    private Sede primeraSede;

    private UnidadVisual primeraUnidad;

    public PanelMapa(Lugar primerLugar, Sede primeraSede) {
        this.primerLugar = primerLugar;
        this.primeraSede = primeraSede;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 450));
    }

    // Las unidades se agregan, se quitan y se dibujan siempre desde el hilo
    // de eventos de Swing (los hilos de emergencia usan SwingUtilities.invokeLater).
    public void agregarUnidad(UnidadVisual unidad) {
        if (primeraUnidad == null) {
            primeraUnidad = unidad;
        } else {
            UnidadVisual ultimaUnidad = primeraUnidad;
            while (ultimaUnidad.sig != null) ultimaUnidad = ultimaUnidad.sig;
            ultimaUnidad.sig = unidad;
            unidad.ant = ultimaUnidad;
        }
        repaint();
    }

    public void quitarUnidad(UnidadVisual unidad) {
        if (unidad.ant != null) {
            unidad.ant.sig = unidad.sig;
        } else {
            primeraUnidad = unidad.sig;
        }
        if (unidad.sig != null) {
            unidad.sig.ant = unidad.ant;
        }
        unidad.sig = null;
        unidad.ant = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarCalles(g2);
        dibujarRutasActivas(g2);
        dibujarLugares(g2);
        dibujarSedes(g2);
        dibujarUnidades(g2);
        dibujarLeyenda(g2);
    }

    private void dibujarCalles(Graphics2D g) {
        g.setStroke(new BasicStroke(1f));

        Lugar lugar = primerLugar;
        do {
            Calle calle = lugar.primeraCalle;
            while (calle != null) {
                // Doble sentido: existe en ambos lugares, se dibuja una sola vez.
                // Un solo sentido: solo existe en el origen, siempre se dibuja.
                if (calle.unSentido
                        || lugar.nombre.compareTo(calle.destino.nombre) < 0) {
                    int x1 = convertirX(lugar.x);
                    int y1 = convertirY(lugar.y);
                    int x2 = convertirX(calle.destino.x);
                    int y2 = convertirY(calle.destino.y);

                    if (calle.unSentido) {
                        g.setColor(Color.ORANGE);
                    } else {
                        g.setColor(Color.LIGHT_GRAY);
                    }
                    g.drawLine(x1, y1, x2, y2);

                    if (calle.unSentido) {
                        dibujarFlecha(g, x1, y1, x2, y2);
                    }

                    g.setColor(Color.BLACK);
                    g.drawString("" + calle.distancia, (x1 + x2) / 2, (y1 + y2) / 2);
                }
                calle = calle.sig;
            }
            lugar = lugar.sig;
        } while (lugar != primerLugar);
    }

    // Dibuja el tramo que le falta recorrer a cada unidad, siguiendo la ruta.
    private void dibujarRutasActivas(Graphics2D g) {
        g.setStroke(new BasicStroke(4f));

        UnidadVisual unidad = primeraUnidad;
        while (unidad != null) {
            if (unidad.lugarActual != null) {
                Color c = colorServicio(unidad.emergencia.servicioNecesario());
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));

                Lugar desde = unidad.lugarActual;
                PasoRuta paso = unidad.pasoActual;
                while (paso != null) {
                    g.drawLine(convertirX(desde.x), convertirY(desde.y),
                            convertirX(paso.lugar.x), convertirY(paso.lugar.y));
                    desde = paso.lugar;
                    paso = paso.sig;
                }
            }
            unidad = unidad.sig;
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void dibujarLugares(Graphics2D g) {
        Lugar lugar = primerLugar;
        do {
            int x = convertirX(lugar.x);
            int y = convertirY(lugar.y);
            g.setColor(Color.BLUE);
            g.fillOval(x - 12, y - 12, 24, 24);
            g.setColor(Color.WHITE);
            g.drawString(lugar.nombre, x - 9, y + 4);
            lugar = lugar.sig;
        } while (lugar != primerLugar);
    }

    // Cada sede es una insignia cuadrada con la letra y el color de su servicio.
    private void dibujarSedes(Graphics2D g) {
        Sede sede = primeraSede;
        while (sede != null) {
            int x = convertirX(sede.lugar.x);
            int y = convertirY(sede.lugar.y);
            String letra = "P";
            if (sede.tipo.equals("HOSPITAL")) letra = "H";
            if (sede.tipo.equals("BOMBEROS")) letra = "B";

            g.setColor(colorServicio(sede.tipo));
            g.fillRoundRect(x + 10, y - 24, 17, 17, 5, 5);
            g.setColor(Color.BLACK);
            g.drawRoundRect(x + 10, y - 24, 17, 17, 5, 5);
            g.setColor(Color.WHITE);
            dibujarTextoCentrado(g, letra, x + 10, y - 24, 17, 17);
            sede = sede.sig;
        }
    }

    // Emergencia: circulo del color del servicio con la letra del tipo (A, I, S).
    // Unidad: cuadrado del color del servicio sobre el lugar donde va.
    private void dibujarUnidades(Graphics2D g) {
        UnidadVisual unidad = primeraUnidad;
        while (unidad != null) {
            Color color = colorServicio(unidad.emergencia.servicioNecesario());

            int xEmergencia = convertirX(unidad.emergencia.lugar.x);
            int yEmergencia = convertirY(unidad.emergencia.lugar.y);
            g.setColor(color);
            g.fillOval(xEmergencia - 30, yEmergencia - 24, 20, 20);
            g.setColor(Color.BLACK);
            g.drawOval(xEmergencia - 30, yEmergencia - 24, 20, 20);
            g.setColor(Color.WHITE);
            dibujarTextoCentrado(g, letraEmergencia(unidad.emergencia.tipo),
                    xEmergencia - 30, yEmergencia - 24, 20, 20);

            if (unidad.lugarActual != null) {
                int xUnidad = convertirX(unidad.lugarActual.x);
                int yUnidad = convertirY(unidad.lugarActual.y);
                g.setColor(color);
                g.fillRect(xUnidad - 7, yUnidad - 7, 14, 14);
                g.setColor(Color.BLACK);
                g.drawRect(xUnidad - 7, yUnidad - 7, 14, 14);
            }
            unidad = unidad.sig;
        }
    }

    private void dibujarLeyenda(Graphics2D g) {
        int y = getHeight() - 24;
        g.setColor(Color.DARK_GRAY);
        g.drawString("Sedes: H = Hospital   B = Bomberos   P = Policia", 15, y);
        g.drawString("Emergencias: A = Accidente   I = Incendio   S = Asalto   |   "
                + "Naranja con flecha = calle de un solo sentido", 15, y + 14);
    }

    // Punta de flecha sobre la calle, apuntando de (x1,y1) hacia (x2,y2).
    private void dibujarFlecha(Graphics2D g, int x1, int y1, int x2, int y2) {
        double angulo = Math.atan2(y2 - y1, x2 - x1);

        // Punto de la flecha: 65% del camino (el 50% lo ocupa la distancia)
        int xp = x1 + (int) ((x2 - x1) * 0.65);
        int yp = y1 + (int) ((y2 - y1) * 0.65);

        int largo = 12;
        int[] xs = {
            xp,
            xp - (int) (largo * Math.cos(angulo - Math.PI / 7)),
            xp - (int) (largo * Math.cos(angulo + Math.PI / 7))
        };
        int[] ys = {
            yp,
            yp - (int) (largo * Math.sin(angulo - Math.PI / 7)),
            yp - (int) (largo * Math.sin(angulo + Math.PI / 7))
        };

        g.setColor(Color.ORANGE);
        g.fillPolygon(xs, ys, 3);
    }

    private void dibujarTextoCentrado(Graphics2D g, String texto, int x, int y, int ancho, int alto) {
        FontMetrics fm = g.getFontMetrics();
        int xTexto = x + (ancho - fm.stringWidth(texto)) / 2;
        int yTexto = y + (alto - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(texto, xTexto, yTexto);
    }

    private Color colorServicio(String servicio) {
        if (servicio.equals("HOSPITAL")) return new Color(0, 150, 60);
        if (servicio.equals("BOMBEROS")) return new Color(220, 40, 30);
        return new Color(120, 40, 160);
    }

    private String letraEmergencia(String tipo) {
        if (tipo.equals("ACCIDENTE")) return "A";
        if (tipo.equals("INCENDIO")) return "I";
        return "S";
    }

    private int convertirX(int x) {
        return 25 + (int)(x * (getWidth() - 50) / 1000.0);
    }

    private int convertirY(int y) {
        return 25 + (int)(y * (getHeight() - 50) / 700.0);
    }
}
