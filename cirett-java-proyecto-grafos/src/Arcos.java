public class Arcos {

    private int origen;
    private int destino;
    private int costo;

    public Arcos(int origen, int destino, int costo) {
        this.origen = origen;
        this.destino = destino;
        this.costo = costo;
    }

    public int getOrigen() {
        return origen;
    }

    public int getDestino() {
        return destino;
    }

    public int getCosto() {
        return costo;
    }

    public int obtenerOtroExtremo(int desde) {
        return desde == origen ? destino : origen;
    }
}