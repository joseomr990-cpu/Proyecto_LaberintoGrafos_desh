import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;

public class Vertices {

    private Hashtable<Integer, Vertice> tabla;

    public Vertices() {
        tabla = new Hashtable<>();
    }

    public void agregar(Vertice vertice) {
        tabla.put(vertice.getId(), vertice);
    }

    public Vertice obtener(int id) {
        return tabla.get(id);
    }

    public boolean contiene(int id) {
        return tabla.containsKey(id);
    }

    public int cantidad() {
        return tabla.size();
    }

    public List<Integer> obtenerIdsOrdenados() {
        List<Integer> ids = new ArrayList<>(tabla.keySet());
        Collections.sort(ids);
        return ids;
    }
}