import java.util.ArrayList;
import java.util.List;

/**
 * Nodo de un árbol B+.
 * <p>
 * Un nodo puede ser interno o hoja:
 * <ul>
 *     <li><b>Interno:</b> contiene únicamente claves separadoras y referencias a sus hijos.
 *     Sus atributos {@code datos} y {@code siguiente} siempre son {@code null}.</li>
 *     <li><b>Hoja:</b> contiene las claves junto con los datos asociados a cada una
 *     (el dato de la posición {@code i} corresponde a la clave de la posición {@code i})
 *     y una referencia a la hoja siguiente, de modo que todas las hojas forman una lista
 *     enlazada ordenada. Su lista de hijos siempre está vacía.</li>
 * </ul>
 *
 * @author Mathias Chung Garita
 */
public class NodoArbolBMas {

    // Atributos
    /** Indica si el nodo es una hoja. */
    private boolean esHoja;
    /** Claves del nodo, siempre en orden ascendente. */
    private List<Integer> claves;
    /** Hijos del nodo. Vacía si es una hoja. */
    private List<NodoArbolBMas> hijos;
    /** Datos asociados a las claves. Solo existe en las hojas; es {@code null} en los nodos internos. */
    private List<String> datos;
    /** Referencia a la hoja siguiente. Solo se usa en las hojas; es {@code null} en los nodos internos. */
    private NodoArbolBMas siguiente;

    // Métodos
    /**
     * Crea un nodo vacío.
     * Si el nodo es una hoja, se prepara la lista de datos; si es interno, {@code datos} queda en {@code null}.
     *
     * @param esHoja {@code true} si el nodo será una hoja, {@code false} si será un nodo interno
     */
    public NodoArbolBMas(boolean esHoja) {
        this.esHoja = esHoja;
        this.claves = new ArrayList<>();
        this.hijos = new ArrayList<>();
        this.datos = esHoja ? new ArrayList<>() : null;
        this.siguiente = null;
    }

    // Getters
    /**
     * @return {@code true} si el nodo es una hoja
     */
    public boolean esHoja() {
        return esHoja;
    }

    /**
     * @return la lista de claves del nodo
     */
    public List<Integer> getClaves() {
        return claves;
    }

    /**
     * @return la lista de hijos del nodo (vacía si es una hoja)
     */
    public List<NodoArbolBMas> getHijos() {
        return hijos;
    }

    /**
     * @return la lista de datos asociados a las claves, o {@code null} si el nodo es interno
     */
    public List<String> getDatos() {
        return datos;
    }

    /**
     * @return la hoja siguiente, o {@code null} si es la última hoja o si el nodo es interno
     */
    public NodoArbolBMas getSiguiente() {
        return siguiente;
    }

    // Setters
    /**
     * @param claves nueva lista de claves del nodo
     */
    public void setClaves(List<Integer> claves) {
        this.claves = claves;
    }

    /**
     * @param hijos nueva lista de hijos del nodo
     */
    public void setHijos(List<NodoArbolBMas> hijos) {
        this.hijos = hijos;
    }

    /**
     * Reemplaza la lista de datos. Solo tiene efecto en las hojas, para garantizar
     * que los nodos internos nunca almacenen datos.
     *
     * @param datos nueva lista de datos
     */
    public void setDatos(List<String> datos) {
        if (esHoja) {
            this.datos = datos;
        }
    }

    /**
     * Enlaza esta hoja con la siguiente. Solo tiene efecto en las hojas, para garantizar
     * que los nodos internos siempre tengan {@code siguiente} en {@code null}.
     *
     * @param siguiente hoja que sigue a esta en el recorrido ordenado
     */
    public void setSiguiente(NodoArbolBMas siguiente) {
        if (esHoja) {
            this.siguiente = siguiente;
        }
    }

    /**
     * Busca la posición de una clave dentro del nodo.
     *
     * @param clave clave a buscar
     * @return la posición de la clave, o {@code -1} si no está en el nodo
     */
    public int posicionDe(int clave) {
        return claves.indexOf(clave);
    }

    /**
     * @return la cantidad de claves almacenadas en el nodo
     */
    public int cantidadClaves() {
        return claves.size();
    }
}
