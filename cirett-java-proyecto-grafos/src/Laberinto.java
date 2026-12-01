import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Laberinto {

    private static final String CARACTERES_VALIDOS = "+-| #";

    private char[][] mapa;
    private int numFilas;
    private int numColumnas;
    private int[] entrada;
    private int[] salida;

    private Laberinto() {
    }

    public static Laberinto cargarDesdeArchivo(String ruta) throws IOException {
        List<String> lineas = leerLineas(ruta);

        if (lineas.isEmpty()) {
            throw new IOException("El archivo esta vacío o está corrupto.");
        }

        int filas = lineas.size();
        int columnas = lineas.get(0).length();

        if (columnas == 0) {
            throw new IOException("Los renglones del laberinto no pueden tener longitud cero.");
        }

        for (int f = 0; f < filas; f++) {
            if (lineas.get(f).length() != columnas) {
                throw new IOException("Todos los renglones deben medir lo mismo.");
            }
        }

        char[][] mapaTemp = new char[filas][columnas];
        for (int f = 0; f < filas; f++) {
            String linea = lineas.get(f);
            for (int c = 0; c < columnas; c++) {
                char ch = linea.charAt(c);
                if (CARACTERES_VALIDOS.indexOf(ch) < 0) {
                    throw new IOException("Caracter invalido en el área del laberinto.");
                }
                mapaTemp[f][c] = ch;
            }
        }

        int[][] aberturas = encontrarAberturasDePerimetro(mapaTemp, filas, columnas);
        if (aberturas.length < 2) {
            throw new IOException("El perimetro no tiene los dos agujeros de Entrada y Salida.");
        }
        int[] entradaTemp = aberturas[0];
        int[] salidaTemp = aberturas[1];

        Laberinto laberinto = new Laberinto();
        laberinto.mapa = mapaTemp;
        laberinto.numFilas = filas;
        laberinto.numColumnas = columnas;
        laberinto.entrada = entradaTemp;
        laberinto.salida = salidaTemp;
        return laberinto;
    }

    private static List<String> leerLineas(String ruta) throws IOException {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        } catch (IOException e) {
            throw new IOException("No se pudo leer el archivo '" + ruta + "': " + e.getMessage());
        }
        return lineas;
    }

    public static boolean esTransitable(char ch) {
        return ch == ' ' || ch == '#';
    }

    private static int[][] encontrarAberturasDePerimetro(char[][] mapa, int filas, int columnas) {
        List<int[]> aberturas = new ArrayList<>();

        if (filas == 1) {
            for (int c = 0; c < columnas; c++) {
                if (esTransitable(mapa[0][c])) {
                    aberturas.add(new int[]{0, c});
                }
            }
            return aberturas.toArray(new int[0][]);
        }

        for (int c = 0; c < columnas; c++) {
            if (esTransitable(mapa[0][c])) {
                aberturas.add(new int[]{0, c});
            }
        }

        for (int f = 1; f < filas - 1; f++) {
            if (esTransitable(mapa[f][0])) {
                aberturas.add(new int[]{f, 0});
            }
            if (columnas > 1 && esTransitable(mapa[f][columnas - 1])) {
                aberturas.add(new int[]{f, columnas - 1});
            }
        }

        for (int c = 0; c < columnas; c++) {
            if (esTransitable(mapa[filas - 1][c])) {
                aberturas.add(new int[]{filas - 1, c});
            }
        }

        return aberturas.toArray(new int[0][]);
    }

    public int getNumFilas() {
        return numFilas;
    }

    public int getNumColumnas() {
        return numColumnas;
    }

    public char[][] getMapa() {
        return mapa;
    }

    public int[] getEntrada() {
        return entrada;
    }

    public int[] getSalida() {
        return salida;
    }

    public void imprimir() {
        for (int f = 0; f < numFilas; f++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < numColumnas; c++) {
                sb.append(mapa[f][c]);
            }
            System.out.println(sb.toString());
        }
    }
}