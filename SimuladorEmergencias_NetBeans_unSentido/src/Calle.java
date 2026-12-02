public class Calle {
    int distancia;
    Calle sig, ant;
    Lugar destino;
    boolean unSentido;

    public Calle(int distancia) {
        this.distancia = distancia;
    }
}
