#### Proyecto_LaberintoGrafos_desh

## Autores
- Briseño Sabori Adrián Alberto
- Méndez Rendón José Obetd

# Proyecto de laberintos con grafos (DFS, BFS, Dijkstra)

Carga un laberinto desde un archivo de texto, lo representa como un grafo no dirigido y lo resuelve con tres algoritmos distintos (DFS, BFS y Dijkstra), mostrando la exploración paso a paso y comparando los resultados.

## Requisitos

- JDK 21 (usado para compilar y probar este proyecto). El código no usa ninguna característica reciente del lenguaje, y compila también con cualquier JDK 8 o superior.
- No tiene dependencias externas: solo usa clases de `java.util` y `java.io` de la biblioteca estándar de Java (Scanner, Hashtable, ArrayDeque, LinkedList, etc.).
- Se ejecuta por consola (terminal). No tiene interfaz gráfica.

## Estructura del proyecto

```
proyecto_grafos.java     Punto de entrada: contiene el menú principal
Laberinto.java           Lectura y validación del archivo del laberinto
Vertice.java             Una posición individual (id, fila, columna)
Vertices.java            Administra los Vertice mediante una Hashtable
Arcos.java                Una conexión entre dos vértices, con su costo
Grafo.java                Construye el grafo y expone DFS(), BFS(), caminoMasCorto()
ResBusqueda.java    	Guarda la lista de visita, el camino, si hubo solución y el tiempo
Visisi.java         	Dibuja el laberinto paso a paso y el resultado final
```

## Cómo compilar

Desde la carpeta donde están todos los archivos `.java`:

```
javac *.java
```

Esto genera un `.class` por cada clase en la misma carpeta.

## Cómo ejecutar

```
java proyecto_grafos
```

Se mostrará el menú principal, que se repite hasta elegir la opción de salir.

## Formato del archivo del laberinto

- El archivo contiene nomás el dibujo del laberinto.
- Cada línea del archivo es un renglón del laberinto. El número de renglones y de columnas se obtiene al leer el archivo; el laberinto puede ser rectangular (no es obligatorio que sea cuadrado), pero **todos los renglones deben medir exactamente lo mismo**.
- No se les aplica `trim()` a las líneas: los espacios iniciales y finales de cada renglón se conservan tal cual, porque forman parte del laberinto.
- Caracteres válidos:
  - `+` — intersección o esquina de paredes.
  - `-` — pared horizontal.
  - `|` — pared vertical.
  - ` ` (espacio) — posición transitable.
  - `#` — posición transitable marcada como parte de un recorrido; para los algoritmos se trata exactamente igual que un espacio (no es pared ni indica un camino obligatorio).
  - Cualquier otro carácter (incluidas tabulaciones) hace que el archivo se rechace, indicando el renglón y la columna donde apareció.

### Entrada y salida: solo por perímetro

Este proyecto reconoce la entrada y la salida **únicamente** mediante el mecanismo de perímetro (no se usan marcas `E`/`S` en el archivo):

1. Se recorre el borde del laberinto de arriba hacia abajo y, dentro de cada renglón, de izquierda a derecha.
2. La primera posición transitable que se encuentra en ese recorrido es la **entrada**; la segunda es la **salida**.
3. Cada esquina se cuenta una sola vez.
4. Si el perímetro no tiene al menos dos posiciones transitables, el archivo se rechaza explicando el motivo.

Entrada y salida se guardan internamente (como coordenadas fila/columna) porque los algoritmos las necesitan para saber dónde empezar y dónde detenerse, pero **no se marcan con ningún símbolo especial** al mostrar el laberinto en la terminal.

### Ejemplo

```
+-+-+-+-+-+
    |   | |
+-+ +-+ + +
|   |   | |
+ +-+ +-+ +
| |     | |
+ + + + + +
| | | |   |
+ + + +-+-+
|   |      
+-+-+-+-+-+
```

Aquí el primer y el último renglón son todo paredes, así que no aportan aberturas de perímetro. Al recorrer las columnas 0 y 10 de los renglones intermedios (de arriba hacia abajo), la primera posición transitable que aparece es el renglón 1, columna 0 (un espacio) — esa es la **entrada**. Siguiendo el recorrido, la segunda posición transitable del borde es el renglón 9, columna 10 — esa es la **salida**.

### Validaciones del archivo

El archivo se rechaza, explicando el motivo, si:

- No existe, no se puede leer o está vacío.
- Algún renglón mide distinto que los demás, o mide 0.
- Contiene algún carácter fuera del conjunto válido (`+ - | espacio #`).
- El perímetro no tiene al menos dos posiciones transitables.

Si la carga falla, el programa conserva el laberinto cargado anteriormente (si había uno) y sigue funcionando; no se cierra.

Un laberinto válido puede no tener solución (una zona completamente aislada de la entrada o la salida): eso **no** es un error de carga, se detecta al correr los algoritmos.

## El menú

```
===== Menu del laberinto =====
1. Cargar laberinto
2. Resolver laberinto con DFS
3. Resolver laberinto con BFS
4. Resolver laberinto con Dijkstra (camino mas corto)
5. Mostrar las tres soluciones
6. Salir
```

- El menú se repite hasta elegir la opción 6.
- Si se escribe algo que no es un número del 1 al 6, se informa el error y se vuelve a mostrar el menú, sin cerrar el programa.
- Las opciones 2 a 5 revisan primero si hay un laberinto cargado; si no lo hay, lo indican y no hacen nada más.
- Cargar un laberinto nuevo con éxito reemplaza por completo el grafo anterior (se crea uno nuevo desde cero), así que los resultados de DFS/BFS/Dijkstra de la carga previa dejan de existir automáticamente. Si la carga falla, el laberinto y los resultados previos se conservan intactos.

### Opciones 2, 3 y 4 — ejecutar un algoritmo

Cada una pide primero una pausa en milisegundos entre pasos:

```
Pausa en milisegundos entre pasos (Enter para avanzar manualmente):
```

- Si se deja vacío (solo Enter), el avance es manual: hay que presionar Enter después de cada paso para ver el siguiente.
- Si se escribe un número (por ejemplo `0` o `300`), el avance es automático con esa pausa en milisegundos entre cada paso (con `0` avanza de inmediato, sin pausa real, pero sin pedir Enter).

Después se muestra la leyenda de símbolos, la animación paso a paso, un mensaje de si se encontró o no un camino, el laberinto final con el camino marcado (o la exploración completa si no hubo solución), y el tiempo que tardó la búsqueda y la reconstrucción del camino (en nanosegundos).

### Opción 5 — comparar las tres soluciones

Ejecuta (o reutiliza, si ya se habían calculado para el laberinto actual) DFS, BFS y Dijkstra, y muestra para cada uno, sin animación: el nombre del algoritmo, el laberinto con el camino marcado (o el aviso de que no hay solución), el número de vértices visitados, la longitud del camino en movimientos (si existe) y el tiempo guardado de esa ejecución.

## Símbolos usados al mostrar el laberinto

| Símbolo | Significado |
|---|---|
| `+` `-` `\|` | Paredes, tal como vienen en el archivo original |
| ` ` (espacio) | Posición transitable que todavía no ha sido explorada |
| `*` | Vértice que se está procesando en el paso actual (solo durante la animación) |
| `.` | Posición ya explorada (visitada) en algún paso anterior |
| `o` | Posición que forma parte del camino final reconstruido (solo en el cuadro final) |

La entrada y la salida no se marcan con un símbolo propio: se ven igual que cualquier otra posición transitable, y se distinguen únicamente porque son el primer y el último vértice de la lista de visita (o, en el cuadro final, los extremos del camino marcado con `o`, si hay solución).

## Representación del grafo: lista de adyacencia

Se eligió implementar la adyacencia con **listas de adyacencia** (`Hashtable<Integer, List<Arcos>>` dentro de `Grafo`) en lugar de una matriz de adyacencia, porque:

- El grafo es disperso: cada vértice tiene como máximo 4 vecinos (arriba, derecha, abajo, izquierda), sin importar qué tan grande sea el laberinto. Una matriz de adyacencia de tamaño *V × V* estaría casi toda llena de ceros, desperdiciando memoria que crece de forma cuadrática con el número de posiciones transitables.
- Recorrer los vecinos de un vértice (lo único que necesitan DFS, BFS y Dijkstra) es igual de directo con una lista: se itera la lista de `Arcos` de ese vértice, sin tener que revisar una fila completa de la matriz buscando los `1`.
- La `Hashtable<Integer, Vertice>` dentro de `Vertices` sigue siendo la estructura obligatoria del enunciado para administrar los vértices por su identificador; la lista de adyacencia es una estructura aparte, dedicada a las conexiones.

Cada posición transitable tiene un identificador único calculado como `id = fila * numColumnas + columna` (método `Grafo.calcularId`), lo que garantiza que nunca se repita y que sea trivial ir de una posición a su id y viceversa.

## Orden de exploración y criterio de desempate

- En DFS y BFS, los vecinos se exploran siempre en el orden **arriba, derecha, abajo, izquierda**. Ese orden está codificado en el arreglo de direcciones `{-1,0}, {0,1}, {1,0}, {0,-1}` que usa `Grafos` al construir las listas de adyacencia.
  - En BFS esto es directo, porque la cola es FIFO: se encolan en ese orden y se procesan en ese mismo orden.
  - En DFS, como la pila es LIFO, los vecinos se empujan en **orden inverso** (izquierda, abajo, derecha, arriba) para que, al sacarlos, el primero en procesarse sea "arriba".
- En Dijkstra (`caminoMasCorto`), el criterio de desempate cuando dos vértices no procesados tienen la misma distancia es **elegir el de menor identificador**. Esto se logra recorriendo siempre los identificadores en orden ascendente (obtenidos con `Vertices.obtenerIdsOrdenados()`, que ordena explícitamente las llaves de la `Hashtable`) y quedándose con el primer candidato que tenga la distancia mínima vista hasta ese momento en el recorrido; como solo se reemplaza el mejor candidato cuando se encuentra una distancia estrictamente menor, un empate nunca desplaza al candidato de menor id ya encontrado. Esto evita depender del orden interno (no garantizado) de la `Hashtable`.

## Tiempos de ejecución

Cada uno de los métodos `DFS()`, `BFS()` y `caminoMasCorto()` mide su propio tiempo con `System.nanoTime()`, abarcando únicamente la búsqueda y la reconstrucción del camino. Quedan fuera de esa medición la lectura del archivo, la construcción del grafo, la impresión en pantalla, las pausas y la animación paso a paso, que ocurren fuera de `Grafo`. Si la opción 5 reutiliza un resultado ya calculado, muestra el tiempo que se guardó en esa ejecución anterior, no uno nuevo.

## Uso de Inteligencia Artificial (IA)

Se utilizaron las siguientes inteligencias artificiales como apoyo para desarrollar el proyecto:
- Claude: Se utilizó para desarrollar y ayudar con las explicaciones, así como en apoyo con el código de los métodos `mostrarResultadoFinal()`, `dibujarFrame()`, y con el contador de tiempos y cronómetros.
- Kimi AI: Se utilizó para redactar y otorgar de estructura al archivo `README.md`, y para guiar en dudas acerca del código y problemas del mismo. También se utilizó para pulir el código de las clases y corregir errores.

## Extras implementados

- Tiempos de solución.
- Archivo `README.md`
