import java.io.IOException;
import java.util.Scanner;
 
public class proyecto_grafos {
 
    private static final String RUTA_LABERINTO =
            "src/laberintos/LABERINTO_1.txt";
 
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        Laberinto laberintoActual = null;
        Grafos grafoActual = null;
 
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String textoOpcion = teclado.nextLine();
            int opcion;
 
            try {
                opcion = Integer.parseInt(textoOpcion.trim());
            } catch (NumberFormatException e) {
                System.out.println("Opcion invalida: debe ser un numero del 1 al 6.\n");
                continue;
            }
 
            switch (opcion) {
                case 1: {
                    Laberinto nuevo = cargarLaberinto(laberintoActual);
                    if (nuevo != laberintoActual) {
                        laberintoActual = nuevo;
                        grafoActual = new Grafos(laberintoActual);
                    }
                    break;
                }
                case 2:
                    if (grafoActual == null) {
                        System.out.println("No hay ningún laberinto cargado.\n");
                    } else {
                        ejecutarAlgoritmo(teclado, grafoActual, laberintoActual, "DFS");
                    }
                    break;
                case 3:
                    if (grafoActual == null) {
                        System.out.println("No hay ningún laberinto cargado.\n");
                    } else {
                        ejecutarAlgoritmo(teclado, grafoActual, laberintoActual, "BFS");
                    }
                    break;
                case 4:
                    if (grafoActual == null) {
                        System.out.println("No hay ningún laberinto cargado.\n");
                    } else {
                        ejecutarAlgoritmo(teclado, grafoActual, laberintoActual, "Dijkstra");
                    }
                    break;
                case 5:
                    if (grafoActual == null) {
                        System.out.println("No hay ningún laberinto cargado.\n");
                    } else {
                        mostrarComparacion(grafoActual, laberintoActual);
                    }
                    break;
                case 6:
                    salir = true;
                    System.out.println("Nos vemos........");
                    break;
                default:
                    System.out.println("Opcion inválida: debe ser un numero del 1 al 6.\n");
            }
        }
 
        teclado.close();
    }
 
    private static void mostrarMenu() {
        System.out.println("\n===== LABERINTO - GRAFOS =====");
        System.out.println("1. Mostrar laberinto");
        System.out.println("2. Resolver laberinto con DFS");
        System.out.println("3. Resolver laberinto con BFS");
        System.out.println("4. Resolver laberinto por Dijkstra");
        System.out.println("5. Mostrar las tres soluciones");
        System.out.println("6. Salir");
        System.out.print("Elija una opción: ");
    }
 
    private static Laberinto cargarLaberinto(Laberinto laberintoAnterior) {
        try {
            Laberinto nuevo = Laberinto.cargarDesdeArchivo(RUTA_LABERINTO);
            System.out.println("Laberinto cargado correctamente...");
            nuevo.imprimir();
            System.out.println();
            return nuevo;
        } catch (IOException e) {
            System.out.println("No se pudo cargar el laberinto: " + e.getMessage());
            System.out.println("Se conserva el laberinto anterior.\n");
            return laberintoAnterior;
        }
    }
 
    private static long pedirPausa(Scanner teclado) {
        System.out.print("Dale al Enter para mostrar el siguiente paso...");
        String texto = teclado.nextLine().trim();
        if (texto.isEmpty()) {
            return -1;
        }
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
 
    private static void ejecutarAlgoritmo(Scanner teclado, Grafos grafo, Laberinto laberinto, String tipo) {
        long pausaMs = pedirPausa(teclado);
        ResBusqueda resultado;
 
        switch (tipo) {
            case "DFS":
                grafo.DFS();
                resultado = grafo.getUltimoResultadoDFS();
                break;
            case "BFS":
                grafo.BFS();
                resultado = grafo.getUltimoResultadoBFS();
                break;
            default:
                grafo.caminoMasCorto();
                resultado = grafo.getUltimoResultadoDijkstra();
                break;
        }
 
        System.out.println();
        System.out.println("===== " + tipo + " =====");
        Visisi.mostrarPasoAPaso(teclado, laberinto, resultado, pausaMs);
        System.out.println("Tiempo de búsqueda: " + resultado.getTiempoNanos() + " ns");
        System.out.println();
    }
 
    private static void mostrarComparacion(Grafos grafo, Laberinto laberinto) {
        if (grafo.getUltimoResultadoDFS() == null) {
            grafo.DFS();
        }
        if (grafo.getUltimoResultadoBFS() == null) {
            grafo.BFS();
        }
        if (grafo.getUltimoResultadoDijkstra() == null) {
            grafo.caminoMasCorto();
        }
 
        mostrarResumen("DFS", laberinto, grafo.getUltimoResultadoDFS());
        mostrarResumen("BFS", laberinto, grafo.getUltimoResultadoBFS());
        mostrarResumen("Dijkstra", laberinto, grafo.getUltimoResultadoDijkstra());
    }
 
    private static void mostrarResumen(String nombre, Laberinto laberinto, ResBusqueda resultado) {
        System.out.println();
        System.out.println("===== " + nombre + " =====");
        Visisi.mostrarResultadoFinal(laberinto, resultado);
        System.out.println("Vertices visitados: " + resultado.getVisitados().size());
        if (resultado.isSolucionEncontrada()) {
            System.out.println("Longitud del camino: " + (resultado.getCamino().size() - 1) + " movimientos");
        } else {
            System.out.println("No existe camino entre la entrada y la salida.");
        }
        System.out.println("Tiempo: " + resultado.getTiempoNanos() + " ns");
    }
}
 