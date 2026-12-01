import java.util.List;

public class ResBusqueda {

    private List<Integer> visitados;
    private List<Integer> camino;
    private boolean solucionEncontrada;
    private long tiempoNanos;

    public ResBusqueda(List<Integer> visitados, List<Integer> camino, boolean solucionEncontrada, long tiempoNanos) {
        this.visitados = visitados;
        this.camino = camino;
        this.solucionEncontrada = solucionEncontrada;
        this.tiempoNanos = tiempoNanos;
    }

    public List<Integer> getVisitados() {
        return visitados;
    }

    public List<Integer> getCamino() {
        return camino;
    }

    public boolean isSolucionEncontrada() {
        return solucionEncontrada;
    }

    public long getTiempoNanos() {
        return tiempoNanos;
    }
}