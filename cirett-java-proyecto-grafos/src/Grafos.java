import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class Grafos {

    private Vertices vertices;
    private Hashtable<Integer, List<Arcos>> adyacencia;
    private int idEntrada;
    private int idSalida;
    private ResBusqueda ultimoResultadoDFS;
    private ResBusqueda ultimoResultadoBFS;
    private ResBusqueda ultimoResultadoDijkstra;

    public Grafos(Laberinto laberinto) {
        vertices = new Vertices();
        adyacencia = new Hashtable<>();

        int numFilas = laberinto.getNumFilas();
        int numColumnas = laberinto.getNumColumnas();
        char[][] mapa = laberinto.getMapa();

        for (int f = 0; f < numFilas; f++) {
            for (int c = 0; c < numColumnas; c++) {
                if (Laberinto.esTransitable(mapa[f][c])) {
                    vertices.agregar(new Vertice(calcularId(f, c, numColumnas), f, c));
                }
            }
        }

        int[][] direcciones = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

        for (int f = 0; f < numFilas; f++) {
            for (int c = 0; c < numColumnas; c++) {
                if (!Laberinto.esTransitable(mapa[f][c])) {
                    continue;
                }
                int id = calcularId(f, c, numColumnas);
                List<Arcos> lista = new ArrayList<>();
                for (int[] dir : direcciones) {
                    int nf = f + dir[0];
                    int nc = c + dir[1];
                    if (nf >= 0 && nf < numFilas && nc >= 0 && nc < numColumnas
                            && Laberinto.esTransitable(mapa[nf][nc])) {
                        lista.add(new Arcos(id, calcularId(nf, nc, numColumnas), 1));
                    }
                }
                adyacencia.put(id, lista);
            }
        }

        int[] entrada = laberinto.getEntrada();
        int[] salida = laberinto.getSalida();
        idEntrada = calcularId(entrada[0], entrada[1], numColumnas);
        idSalida = calcularId(salida[0], salida[1], numColumnas);
    }

    public static int calcularId(int fila, int columna, int numColumnas) {
        return fila * numColumnas + columna;
    }

    public int getIdEntrada() {
        return idEntrada;
    }

    public int getIdSalida() {
        return idSalida;
    }

    public Vertices getVertices() {
        return vertices;
    }

    public ResBusqueda getUltimoResultadoDFS() {
        return ultimoResultadoDFS;
    }

    public ResBusqueda getUltimoResultadoBFS() {
        return ultimoResultadoBFS;
    }

    public ResBusqueda getUltimoResultadoDijkstra() {
        return ultimoResultadoDijkstra;
    }

    public List<Integer> DFS() {
        long inicio = System.nanoTime();

        List<Integer> visita = new ArrayList<>();
        Set<Integer> visitado = new HashSet<>();
        Hashtable<Integer, Integer> predecesor = new Hashtable<>();
        Deque<Integer> pilaVertices = new ArrayDeque<>();
        Deque<Integer> pilaOrigen = new ArrayDeque<>();

        pilaVertices.push(idEntrada);
        pilaOrigen.push(-1);
        boolean encontrado = false;

        while (!pilaVertices.isEmpty()) {
            int actual = pilaVertices.pop();
            int origen = pilaOrigen.pop();

            if (visitado.contains(actual)) {
                continue;
            }

            visitado.add(actual);
            if (origen != -1) {
                predecesor.put(actual, origen);
            }
            visita.add(actual);

            if (actual == idSalida) {
                encontrado = true;
                break;
            }

            List<Arcos> vecinos = adyacencia.get(actual);
            for (int i = vecinos.size() - 1; i >= 0; i--) {
                int vecino = vecinos.get(i).obtenerOtroExtremo(actual);
                if (!visitado.contains(vecino)) {
                    pilaVertices.push(vecino);
                    pilaOrigen.push(actual);
                }
            }
        }

        List<Integer> camino = reconstruirCamino(encontrado, predecesor);
        long fin = System.nanoTime();
        ultimoResultadoDFS = new ResBusqueda(visita, camino, encontrado, fin - inicio);
        return visita;
    }

    public List<Integer> BFS() {
        long inicio = System.nanoTime();

        List<Integer> visita = new ArrayList<>();
        Set<Integer> visitado = new HashSet<>();
        Hashtable<Integer, Integer> predecesor = new Hashtable<>();
        Queue<Integer> cola = new LinkedList<>();

        cola.add(idEntrada);
        visitado.add(idEntrada);
        boolean encontrado = false;

        while (!cola.isEmpty()) {
            int actual = cola.poll();
            visita.add(actual);

            if (actual == idSalida) {
                encontrado = true;
                break;
            }

            List<Arcos> vecinos = adyacencia.get(actual);
            for (Arcos arco : vecinos) {
                int vecino = arco.obtenerOtroExtremo(actual);
                if (!visitado.contains(vecino)) {
                    visitado.add(vecino);
                    predecesor.put(vecino, actual);
                    cola.add(vecino);
                }
            }
        }

        List<Integer> camino = reconstruirCamino(encontrado, predecesor);
        long fin = System.nanoTime();
        ultimoResultadoBFS = new ResBusqueda(visita, camino, encontrado, fin - inicio);
        return visita;
    }

    public List<Integer> caminoMasCorto() {
        long inicio = System.nanoTime();

        List<Integer> idsOrdenados = vertices.obtenerIdsOrdenados();
        Hashtable<Integer, Integer> distancia = new Hashtable<>();
        Hashtable<Integer, Integer> predecesor = new Hashtable<>();
        Set<Integer> procesado = new HashSet<>();
        List<Integer> visita = new ArrayList<>();

        for (int id : idsOrdenados) {
            distancia.put(id, Integer.MAX_VALUE);
        }
        distancia.put(idEntrada, 0);
        boolean encontrado = false;

        while (true) {
            int actual = -1;
            int mejorDistancia = Integer.MAX_VALUE;
            for (int id : idsOrdenados) {
                if (!procesado.contains(id) && distancia.get(id) < mejorDistancia) {
                    mejorDistancia = distancia.get(id);
                    actual = id;
                }
            }

            if (actual == -1) {
                break;
            }

            procesado.add(actual);
            visita.add(actual);

            if (actual == idSalida) {
                encontrado = true;
                break;
            }

            List<Arcos> vecinos = adyacencia.get(actual);
            for (Arcos arco : vecinos) {
                int vecino = arco.obtenerOtroExtremo(actual);
                if (!procesado.contains(vecino)) {
                    int nuevaDistancia = distancia.get(actual) + arco.getCosto();
                    if (nuevaDistancia < distancia.get(vecino)) {
                        distancia.put(vecino, nuevaDistancia);
                        predecesor.put(vecino, actual);
                    }
                }
            }
        }

        List<Integer> camino = reconstruirCamino(encontrado, predecesor);
        long fin = System.nanoTime();
        ultimoResultadoDijkstra = new ResBusqueda(visita, camino, encontrado, fin - inicio);
        return visita;
    }

    private List<Integer> reconstruirCamino(boolean encontrado, Hashtable<Integer, Integer> predecesor) {
        List<Integer> camino = new ArrayList<>();
        if (!encontrado) {
            return camino;
        }

        int actual = idSalida;
        camino.add(actual);
        while (actual != idEntrada) {
            Integer anterior = predecesor.get(actual);
            if (anterior == null) {
                return new ArrayList<>();
            }
            actual = anterior;
            camino.add(actual);
        }

        Collections.reverse(camino);
        return camino;
    }
}