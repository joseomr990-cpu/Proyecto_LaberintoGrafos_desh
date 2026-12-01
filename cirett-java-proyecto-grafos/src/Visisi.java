import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;

public class Visisi {

    private static final char SIMBOLO_VISITADO = '.';
    private static final char SIMBOLO_ACTUAL = '*';
    private static final char SIMBOLO_CAMINO = 'o';

    public static void mostrarPasoAPaso(Scanner teclado, Laberinto laberinto, ResBusqueda resultado, long pausaMs) {

        Set<Integer> procesados = new LinkedHashSet<>();

        for (int actual : resultado.getVisitados()) {
            dibujarFrame(laberinto, procesados, actual);
            procesados.add(actual);
            esperar(teclado, pausaMs);
        }

        System.out.println();
        if (resultado.isSolucionEncontrada()) {
            System.out.println("Se encontro un camino hasta la salida.");
        } else {
            System.out.println("No existe camino entre la entrada y la salida.");
        }
        mostrarResultadoFinal(laberinto, resultado);
    }

    public static void mostrarResultadoFinal(Laberinto laberinto, ResBusqueda resultado) {
        int numColumnas = laberinto.getNumColumnas();
        Set<Integer> camino = new HashSet<>(resultado.getCamino());
        Set<Integer> visitados = new HashSet<>(resultado.getVisitados());
        char[][] mapa = laberinto.getMapa();

        for (int f = 0; f < laberinto.getNumFilas(); f++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < numColumnas; c++) {
                int id = Grafos.calcularId(f, c, numColumnas);
                if (camino.contains(id)) {
                    sb.append(SIMBOLO_CAMINO);
                } else if (visitados.contains(id)) {
                    sb.append(SIMBOLO_VISITADO);
                } else {
                    sb.append(mapa[f][c]);
                }
            }
            System.out.println(sb.toString());
        }
    }

    private static void dibujarFrame(Laberinto laberinto, Set<Integer> procesados, int actual) {
        char[][] mapa = laberinto.getMapa();
        int numColumnas = laberinto.getNumColumnas();

        for (int f = 0; f < laberinto.getNumFilas(); f++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < numColumnas; c++) {
                int id = Grafos.calcularId(f, c, numColumnas);
                if (id == actual) {
                    sb.append(SIMBOLO_ACTUAL);
                } else if (procesados.contains(id)) {
                    sb.append(SIMBOLO_VISITADO);
                } else {
                    sb.append(mapa[f][c]);
                }
            }
            System.out.println(sb.toString());
        }
        System.out.println();
    }

    private static void esperar(Scanner teclado, long pausaMs) {
        if (pausaMs < 0) {
            System.out.print("Presione Enter para continuar...");
            teclado.nextLine();
        } else {
            try {
                Thread.sleep(pausaMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}