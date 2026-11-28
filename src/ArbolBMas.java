import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Árbol B+ de orden {@code m}.
 * <p>
 * Reglas que la estructura mantiene después de cada inserción y eliminación:
 * <ul>
 *     <li>Cada nodo tiene entre ⌈m/2⌉ y m hijos, excepto la raíz, que tiene entre 2 y m
 *     (o es una hoja cuando el árbol tiene a lo sumo una hoja).</li>
 *     <li>Cada nodo guarda como máximo {@code m - 1} claves y, salvo la raíz,
 *     como mínimo {@code ⌈m/2⌉ - 1}.</li>
 *     <li>Los datos solo se guardan en las hojas; los nodos internos (incluida la raíz)
 *     solo contienen claves separadoras.</li>
 *     <li>Todas las hojas están a la misma profundidad y enlazadas en orden ascendente
 *     mediante {@code siguiente}.</li>
 *     <li>Cada clave separadora de un nodo interno es igual a la menor clave del subárbol
 *     que queda a su derecha.</li>
 * </ul>
 *
 * @author Mathias Chung Garita
 */
public class ArbolBMas {

    // Atributos
    /** Orden del árbol: cantidad máxima de hijos por nodo. */
    private final int orden;
    /** Raíz del árbol. */
    private NodoArbolBMas raiz;

    // Métodos
    /**
     * Crea un árbol B+ vacío. La raíz inicia como una hoja sin claves.
     *
     * @param orden cantidad máxima de hijos por nodo (debe ser al menos 3)
     * @throws IllegalArgumentException si el orden es menor que 3
     */
    public ArbolBMas(int orden) {
        if (orden < 3) {
            throw new IllegalArgumentException("El orden de un árbol B+ debe ser al menos 3.");
        }
        this.orden = orden;
        raiz = new NodoArbolBMas(true);
    }

    /**
     * @return el orden del árbol
     */
    public int getOrden() {
        return orden;
    }

    /**
     * @return la raíz del árbol
     */
    public NodoArbolBMas getRaiz() {
        return raiz;
    }

    /**
     * @return {@code true} si el árbol no tiene ningún elemento
     */
    public boolean estaVacio() {
        return raiz.esHoja() && raiz.getClaves().isEmpty();
    }

    /**
     * Cantidad mínima de claves que debe tener cualquier nodo distinto de la raíz
     * (equivale a tener ⌈m/2⌉ hijos en un nodo interno).
     *
     * @return el mínimo de claves por nodo
     */
    private int minimoClaves() {
        return (orden + 1) / 2 - 1;
    }

    // ------------------------------------------------------------------
    // Inserción
    // ------------------------------------------------------------------

    /**
     * Inserta una clave con un dato genérico asociado.
     *
     * @param clave clave a insertar
     * @return {@code true} si se insertó, {@code false} si la clave ya existía
     */
    public boolean insertar(int clave) {
        return insertar(clave, "Dato " + clave);
    }

    /**
     * Inserta una clave con su dato asociado. Las claves no se repiten: si la clave
     * ya existe, el árbol no se modifica.
     *
     * @param clave clave a insertar
     * @param dato  dato que se guardará en la hoja junto con la clave
     * @return {@code true} si se insertó, {@code false} si la clave ya existía
     */
    public boolean insertar(int clave, String dato) {
        if (buscar(clave)) {
            return false;
        }

        // Se inserta primero de forma recursiva
        insertarRecursivo(this.raiz, clave, dato);

        // Se verifica si la raíz se desbordó; de ser así, el árbol crece un nivel
        if (this.raiz.getClaves().size() == orden) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.getHijos().add(this.raiz);
            dividirHijo(nuevaRaiz, 0);
            this.raiz = nuevaRaiz;
        }
        return true;
    }

    /**
     * Inserción recursiva de una clave.
     * Permite que los nodos se desborden temporalmente y los divide al regresar de la recursión.
     *
     * @param nodo  nodo donde se inserta
     * @param clave clave a insertar
     * @param dato  dato asociado a la clave
     */
    private void insertarRecursivo(NodoArbolBMas nodo, int clave, String dato) {
        int i = nodo.getClaves().size() - 1;

        if (nodo.esHoja()) {
            while (i >= 0 && clave < nodo.getClaves().get(i)) {
                i--;
            }
            // La clave y su dato se insertan en la misma posición para mantenerlos alineados
            nodo.getClaves().add(i + 1, clave);
            nodo.getDatos().add(i + 1, dato);
        } else {
            while (i >= 0 && clave < nodo.getClaves().get(i)) {
                i--;
            }
            i++;
            NodoArbolBMas hijo = nodo.getHijos().get(i);

            // Llamada recursiva para insertar la clave primero en el hijo correspondiente
            insertarRecursivo(hijo, clave, dato);

            // Evaluación de desbordamiento al retornar de la recursividad
            if (hijo.getClaves().size() == orden) {
                dividirHijo(nodo, i);
            }
        }
    }

    /**
     * Divide un hijo que está lleno en dos nodos y sube una clave separadora al padre.
     *
     * @param padre  nodo padre del hijo lleno
     * @param indice posición del hijo lleno dentro de la lista de hijos del padre
     */
    private void dividirHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas nodoLleno = padre.getHijos().get(indice);
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(nodoLleno.esHoja());
        int mitad = orden / 2;

        if (nodoLleno.esHoja()) {
            // En hojas, la mitad derecha de claves y datos pasa al nuevo nodo
            int total = nodoLleno.getClaves().size();
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad, total)));
            nuevoNodo.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(mitad, total)));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));
            nodoLleno.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(0, mitad)));

            // El nuevo nodo se intercala en la lista enlazada de hojas
            nuevoNodo.setSiguiente(nodoLleno.getSiguiente());
            nodoLleno.setSiguiente(nuevoNodo);

            // El padre recibe como separador una copia de la primera clave del nuevo nodo
            int claveMedia = nuevoNodo.getClaves().getFirst();
            padre.getClaves().add(indice, claveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        } else {
            // En nodos internos, la clave media sube y se elimina del hijo
            int claveMedia = nodoLleno.getClaves().get(mitad);
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad + 1, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Mover los hijos del nodo dividido
            nuevoNodo.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(mitad + 1, nodoLleno.getHijos().size())));
            nodoLleno.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(0, mitad + 1)));

            padre.getClaves().add(indice, claveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
    }

    // ------------------------------------------------------------------
    // Búsqueda
    // ------------------------------------------------------------------

    /**
     * Calcula a cuál hijo de un nodo interno se debe descender para encontrar una clave.
     * Las claves iguales al separador están en el subárbol derecho.
     *
     * @param nodo  nodo interno
     * @param clave clave buscada
     * @return la posición del hijo por el que se debe continuar
     */
    private int indiceHijo(NodoArbolBMas nodo, int clave) {
        int i = 0;
        while (i < nodo.getClaves().size() && clave >= nodo.getClaves().get(i)) {
            i++;
        }
        return i;
    }

    /**
     * Desciende desde la raíz hasta la hoja donde está (o debería estar) una clave.
     *
     * @param clave clave buscada
     * @return la hoja correspondiente
     */
    private NodoArbolBMas buscarHoja(int clave) {
        NodoArbolBMas actual = raiz;
        while (!actual.esHoja()) {
            actual = actual.getHijos().get(indiceHijo(actual, clave));
        }
        return actual;
    }

    /**
     * Indica si una clave está almacenada en el árbol. Como los datos solo viven en las
     * hojas, la búsqueda siempre termina en una hoja.
     *
     * @param clave clave buscada
     * @return {@code true} si la clave existe
     */
    public boolean buscar(int clave) {
        return buscarHoja(clave).posicionDe(clave) != -1;
    }

    /**
     * Obtiene el dato asociado a una clave.
     *
     * @param clave clave buscada
     * @return el dato asociado, o {@code null} si la clave no existe
     */
    public String obtenerDato(int clave) {
        NodoArbolBMas hoja = buscarHoja(clave);
        int posicion = hoja.posicionDe(clave);
        return posicion == -1 ? null : hoja.getDatos().get(posicion);
    }

    /**
     * Obtiene la menor clave de un subárbol (la primera clave de su hoja más a la izquierda).
     *
     * @param nodo raíz del subárbol
     * @return la menor clave del subárbol
     */
    private int primeraClave(NodoArbolBMas nodo) {
        NodoArbolBMas actual = nodo;
        while (!actual.esHoja()) {
            actual = actual.getHijos().getFirst();
        }
        return actual.getClaves().getFirst();
    }

    // ------------------------------------------------------------------
    // Eliminación
    // ------------------------------------------------------------------

    /**
     * Elimina una clave y su dato asociado. Si la eliminación deja algún nodo por debajo
     * de la ocupación mínima, el árbol se rebalancea automáticamente (préstamo de un
     * hermano o fusión de nodos) y, si la raíz queda con un único hijo, la altura disminuye.
     *
     * @param clave clave a eliminar
     * @return {@code true} si la clave existía y se eliminó, {@code false} en caso contrario
     */
    public boolean eliminar(int clave) {
        boolean eliminada = eliminarRecursivo(raiz, clave);

        // Si la raíz interna se quedó sin claves (un solo hijo), ese hijo pasa a ser la raíz
        if (eliminada && !raiz.esHoja() && raiz.getClaves().isEmpty()) {
            raiz = raiz.getHijos().getFirst();
        }
        return eliminada;
    }

    /**
     * Eliminación recursiva. Baja hasta la hoja que contiene la clave, la elimina y, al
     * regresar de la recursión, corrige los nodos que quedaron con menos claves de las
     * permitidas y actualiza las claves separadoras que hacían referencia a la clave eliminada.
     *
     * @param nodo  nodo actual
     * @param clave clave a eliminar
     * @return {@code true} si la clave se encontró y se eliminó
     */
    private boolean eliminarRecursivo(NodoArbolBMas nodo, int clave) {
        if (nodo.esHoja()) {
            int posicion = nodo.posicionDe(clave);
            if (posicion == -1) {
                return false;
            }
            // La clave y su dato se eliminan juntos para mantenerlos alineados
            nodo.getClaves().remove(posicion);
            nodo.getDatos().remove(posicion);
            return true;
        }

        int i = indiceHijo(nodo, clave);
        NodoArbolBMas hijo = nodo.getHijos().get(i);
        if (!eliminarRecursivo(hijo, clave)) {
            return false;
        }

        // Evaluación de subdesbordamiento al retornar de la recursividad
        if (hijo.getClaves().size() < minimoClaves()) {
            rebalancear(nodo, i);
        }

        // Si la clave eliminada se usaba como separador, se reemplaza por la nueva
        // menor clave del subárbol derecho
        for (int j = 0; j < nodo.getClaves().size(); j++) {
            if (nodo.getClaves().get(j) == clave) {
                nodo.getClaves().set(j, primeraClave(nodo.getHijos().get(j + 1)));
            }
        }
        return true;
    }

    /**
     * Corrige un hijo que quedó con menos claves del mínimo. Primero intenta pedir prestada
     * una clave al hermano izquierdo, luego al derecho y, si ninguno puede prestar,
     * fusiona el hijo con uno de sus hermanos.
     *
     * @param padre  padre del hijo con subdesbordamiento
     * @param indice posición del hijo dentro de la lista de hijos del padre
     */
    private void rebalancear(NodoArbolBMas padre, int indice) {
        List<NodoArbolBMas> hijos = padre.getHijos();
        NodoArbolBMas izquierdo = indice > 0 ? hijos.get(indice - 1) : null;
        NodoArbolBMas derecho = indice < hijos.size() - 1 ? hijos.get(indice + 1) : null;

        if (izquierdo != null && izquierdo.getClaves().size() > minimoClaves()) {
            prestarDeIzquierdo(padre, indice);
        } else if (derecho != null && derecho.getClaves().size() > minimoClaves()) {
            prestarDeDerecho(padre, indice);
        } else if (izquierdo != null) {
            fusionar(padre, indice - 1);
        } else {
            fusionar(padre, indice);
        }
    }

    /**
     * Mueve la última clave del hermano izquierdo al inicio del hijo indicado.
     *
     * @param padre  padre de ambos nodos
     * @param indice posición del hijo que recibe la clave
     */
    private void prestarDeIzquierdo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);
        NodoArbolBMas izquierdo = padre.getHijos().get(indice - 1);

        if (hijo.esHoja()) {
            // Se mueve el último par (clave, dato) del hermano y el separador pasa a ser esa clave
            int clave = izquierdo.getClaves().removeLast();
            String dato = izquierdo.getDatos().removeLast();
            hijo.getClaves().addFirst(clave);
            hijo.getDatos().addFirst(dato);
            padre.getClaves().set(indice - 1, clave);
        } else {
            // Rotación a la derecha: el separador baja al hijo y la última clave del hermano sube
            hijo.getClaves().addFirst(primeraClave(hijo));
            hijo.getHijos().addFirst(izquierdo.getHijos().removeLast());
            padre.getClaves().set(indice - 1, izquierdo.getClaves().removeLast());
        }
    }

    /**
     * Mueve la primera clave del hermano derecho al final del hijo indicado.
     *
     * @param padre  padre de ambos nodos
     * @param indice posición del hijo que recibe la clave
     */
    private void prestarDeDerecho(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);
        NodoArbolBMas derecho = padre.getHijos().get(indice + 1);

        if (hijo.esHoja()) {
            // Se mueve el primer par (clave, dato) del hermano y el separador pasa a ser su nueva primera clave
            hijo.getClaves().add(derecho.getClaves().removeFirst());
            hijo.getDatos().add(derecho.getDatos().removeFirst());
            padre.getClaves().set(indice, derecho.getClaves().getFirst());
        } else {
            // Rotación a la izquierda: el separador baja al hijo y la primera clave del hermano sube
            hijo.getClaves().add(primeraClave(derecho));
            hijo.getHijos().add(derecho.getHijos().removeFirst());
            padre.getClaves().set(indice, derecho.getClaves().removeFirst());
        }
    }

    /**
     * Fusiona dos hijos consecutivos en el de la izquierda y elimina del padre
     * el separador que había entre ellos.
     *
     * @param padre     padre de ambos nodos
     * @param izquierda posición del hijo izquierdo (el derecho está en {@code izquierda + 1})
     */
    private void fusionar(NodoArbolBMas padre, int izquierda) {
        NodoArbolBMas izquierdo = padre.getHijos().get(izquierda);
        NodoArbolBMas derecho = padre.getHijos().get(izquierda + 1);

        if (izquierdo.esHoja()) {
            // Las hojas se unen y la lista enlazada salta la hoja que desaparece
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getDatos().addAll(derecho.getDatos());
            izquierdo.setSiguiente(derecho.getSiguiente());
        } else {
            // En nodos internos, el separador baja y queda entre los hijos de ambos nodos
            izquierdo.getClaves().add(primeraClave(derecho));
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getHijos().addAll(derecho.getHijos());
        }

        padre.getClaves().remove(izquierda);
        padre.getHijos().remove(izquierda + 1);
    }

    // ------------------------------------------------------------------
    // Recorrido por rango
    // ------------------------------------------------------------------

    /**
     * Busca una clave y, a partir de ella, imprime los siguientes {@code n} elementos
     * (clave y dato) recorriendo las hojas enlazadas. Si la clave no existe, el recorrido
     * inicia en la primera clave mayor que ella.
     *
     * @param clave clave desde la cual inicia el recorrido
     * @param n     cantidad de elementos que se desea mostrar
     * @return la cantidad de elementos que realmente se imprimieron
     */
    public int recorrerRango(int clave, int n) {
        if (n <= 0) {
            System.out.println("La cantidad de elementos debe ser mayor que cero.");
            return 0;
        }

        NodoArbolBMas hoja = buscarHoja(clave);
        if (hoja.posicionDe(clave) == -1) {
            System.out.println("La clave " + clave + " no existe; el recorrido inicia en la siguiente clave mayor.");
        }

        // Primera posición de la hoja con una clave mayor o igual a la buscada
        int posicion = 0;
        while (posicion < hoja.getClaves().size() && hoja.getClaves().get(posicion) < clave) {
            posicion++;
        }

        int impresos = 0;
        while (hoja != null && impresos < n) {
            if (posicion >= hoja.getClaves().size()) {
                // Se terminó la hoja actual: se continúa con la siguiente hoja enlazada
                hoja = hoja.getSiguiente();
                posicion = 0;
                continue;
            }
            impresos++;
            System.out.printf("  %d. Clave %d -> %s%n", impresos, hoja.getClaves().get(posicion), hoja.getDatos().get(posicion));
            posicion++;
        }

        if (impresos == 0) {
            System.out.println("No hay elementos a partir de la clave " + clave + ".");
        } else if (impresos < n) {
            System.out.println("Se llegó al final del árbol: solo había " + impresos + " elemento(s) en el rango.");
        }
        return impresos;
    }

    // ------------------------------------------------------------------
    // Impresión
    // ------------------------------------------------------------------

    /**
     * Imprime el árbol de forma jerárquica, con sangría según el nivel de cada nodo.
     */
    public void imprimirArbol() {
        if (estaVacio()) {
            System.out.println("(El árbol está vacío)");
            return;
        }
        imprimirNodo(raiz, "", true);
    }

    /**
     * Impresión recursiva de los nodos a partir de uno inicial.
     *
     * @param nodo        nodo a imprimir
     * @param indentacion sangría acumulada
     * @param esUltimo    indica si el nodo es el último hijo de su padre
     */
    private void imprimirNodo(NodoArbolBMas nodo, String indentacion, boolean esUltimo) {
        System.out.println(indentacion + "+- " + (nodo.esHoja() ? "Hoja > " + describirHoja(nodo) : "Interno > " + nodo.getClaves()));
        indentacion += esUltimo ? "   " : "|  ";
        for (int i = 0; i < nodo.getHijos().size(); i++) {
            imprimirNodo(nodo.getHijos().get(i), indentacion, i == (nodo.getHijos().size() - 1));
        }
    }

    /**
     * Imprime el árbol nivel por nivel (recorrido en anchura), desde la raíz hasta las hojas.
     */
    public void imprimirPorNiveles() {
        if (estaVacio()) {
            System.out.println("(El árbol está vacío)");
            return;
        }
        Queue<NodoArbolBMas> cola = new ArrayDeque<>();
        cola.add(raiz);
        int nivel = 0;

        while (!cola.isEmpty()) {
            int nodosEnNivel = cola.size();
            StringBuilder linea = new StringBuilder("Nivel " + nivel + ": ");
            for (int i = 0; i < nodosEnNivel; i++) {
                NodoArbolBMas nodo = cola.poll();
                linea.append(nodo.getClaves()).append("  ");
                cola.addAll(nodo.getHijos());
            }
            System.out.println(linea.toString().stripTrailing());
            nivel++;
        }
    }

    /**
     * Imprime todas las hojas siguiendo los enlaces {@code siguiente}, desde la hoja
     * más a la izquierda, mostrando cada clave con su dato.
     */
    public void imprimirHojas() {
        if (estaVacio()) {
            System.out.println("(El árbol está vacío)");
            return;
        }
        NodoArbolBMas hoja = raiz;
        while (!hoja.esHoja()) {
            hoja = hoja.getHijos().getFirst();
        }

        StringBuilder linea = new StringBuilder();
        while (hoja != null) {
            linea.append(describirHoja(hoja)).append(" -> ");
            hoja = hoja.getSiguiente();
        }
        linea.append("null");
        System.out.println(linea);
    }

    /**
     * Construye el texto de una hoja con sus pares clave:dato.
     *
     * @param hoja hoja a describir
     * @return texto con el formato {@code [clave:dato, ...]}
     */
    private String describirHoja(NodoArbolBMas hoja) {
        StringBuilder texto = new StringBuilder("[");
        for (int i = 0; i < hoja.getClaves().size(); i++) {
            if (i > 0) {
                texto.append(", ");
            }
            texto.append(hoja.getClaves().get(i)).append(':').append(hoja.getDatos().get(i));
        }
        return texto.append(']').toString();
    }
}
