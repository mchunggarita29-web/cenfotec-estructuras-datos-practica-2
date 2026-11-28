import java.util.Scanner;

/**
 * Programa de consola para interactuar con un árbol B+.
 * <p>
 * Al iniciar, solicita el orden del árbol y luego muestra un menú que permite insertar,
 * eliminar, buscar, recorrer rangos y visualizar la estructura. Toda la entrada del
 * usuario se valida antes de usarse.
 *
 * @author Mathias Chung Garita
 */
public class Main {

    /** Lector único de la entrada estándar. */
    private static final Scanner ENTRADA = new Scanner(System.in);

    /** Orden mínimo permitido para el árbol. */
    private static final int ORDEN_MINIMO = 3;
    /** Orden máximo permitido (límite razonable para visualizar el árbol en consola). */
    private static final int ORDEN_MAXIMO = 20;

    /** Árbol con el que trabaja el programa. */
    private static ArbolBMas arbol;

    /**
     * Punto de entrada del programa.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        // 1. Presentación del programa
        mostrarBienvenida();

        // 2. Creación del árbol con el orden elegido por el usuario
        int orden = leerEnteroEnRango("Ingrese el orden del árbol (" + ORDEN_MINIMO + " a " + ORDEN_MAXIMO + "): ",
                ORDEN_MINIMO, ORDEN_MAXIMO);
        arbol = new ArbolBMas(orden);
        System.out.println("Árbol B+ de orden " + orden + " creado. Cada nodo tendrá como máximo "
                + orden + " hijos y " + (orden - 1) + " claves.");

        // 3. Ciclo principal: el menú se repite hasta que el usuario elija salir
        menu();

        // 4. Cierre ordenado del programa
        System.out.println("\n¡Gracias por usar el programa! Hasta pronto.");
        ENTRADA.close();
    }

    /**
     * Muestra el menú principal y ejecuta la opción elegida hasta que el usuario decida salir.
     */
    private static void menu() {
        int opcion;
        do {
            System.out.println();
            System.out.println("================ MENÚ ÁRBOL B+ (orden " + arbol.getOrden() + ") ================");
            System.out.println("  1. Insertar una clave con su dato");
            System.out.println("  2. Eliminar una clave");
            System.out.println("  3. Buscar una clave");
            System.out.println("  4. Recorrer un rango (n elementos desde una clave)");
            System.out.println("  5. Mostrar el árbol (vista jerárquica)");
            System.out.println("  6. Mostrar el árbol por niveles");
            System.out.println("  7. Mostrar las hojas enlazadas");
            System.out.println("  8. Cargar datos de ejemplo");
            System.out.println("  0. Salir");
            System.out.println("==========================================================");
            opcion = leerEnteroEnRango("Seleccione una opción: ", 0, 8);
            System.out.println();

            switch (opcion) {
                case 1 -> opcionInsertar();
                case 2 -> opcionEliminar();
                case 3 -> opcionBuscar();
                case 4 -> opcionRecorrerRango();
                case 5 -> arbol.imprimirArbol();
                case 6 -> arbol.imprimirPorNiveles();
                case 7 -> arbol.imprimirHojas();
                case 8 -> opcionCargarEjemplo();
                default -> { /* 0: salir */ }
            }
        } while (opcion != 0);
    }

    // ------------------------------------------------------------------
    // Opciones del menú
    // ------------------------------------------------------------------

    /**
     * Solicita una clave y un dato y los inserta en el árbol.
     */
    private static void opcionInsertar() {
        int clave = leerEntero("Clave a insertar (número entero): ");
        if (arbol.buscar(clave)) {
            System.out.println("La clave " + clave + " ya existe con el dato \"" + arbol.obtenerDato(clave)
                    + "\". No se permiten claves repetidas.");
            return;
        }
        String dato = leerTextoNoVacio("Dato asociado a la clave " + clave + ": ");
        arbol.insertar(clave, dato);
        System.out.println("Se insertó la clave " + clave + " con el dato \"" + dato + "\".");
        arbol.imprimirArbol();
    }

    /**
     * Solicita una clave y la elimina del árbol si existe.
     */
    private static void opcionEliminar() {
        if (avisarSiVacio()) {
            return;
        }
        int clave = leerEntero("Clave a eliminar: ");
        if (arbol.eliminar(clave)) {
            System.out.println("Se eliminó la clave " + clave + ". El árbol quedó así:");
            arbol.imprimirArbol();
        } else {
            System.out.println("La clave " + clave + " no existe en el árbol.");
        }
    }

    /**
     * Solicita una clave y muestra si existe y cuál es su dato.
     */
    private static void opcionBuscar() {
        if (avisarSiVacio()) {
            return;
        }
        int clave = leerEntero("Clave a buscar: ");
        String dato = arbol.obtenerDato(clave);
        if (dato != null) {
            System.out.println("Clave " + clave + " encontrada. Dato: \"" + dato + "\".");
        } else {
            System.out.println("La clave " + clave + " no existe en el árbol.");
        }
    }

    /**
     * Solicita una clave inicial y una cantidad, y recorre ese rango por las hojas enlazadas.
     */
    private static void opcionRecorrerRango() {
        if (avisarSiVacio()) {
            return;
        }
        int clave = leerEntero("Clave desde la cual iniciar el recorrido: ");
        int n = leerEnteroEnRango("Cantidad de elementos a mostrar (1 o más): ", 1, Integer.MAX_VALUE);
        System.out.println("Recorrido desde la clave " + clave + " (hasta " + n + " elemento(s)):");
        arbol.recorrerRango(clave, n);
    }

    /**
     * Inserta un conjunto de datos de ejemplo para probar el árbol rápidamente.
     */
    private static void opcionCargarEjemplo() {
        int[] claves = {10, 20, 5, 6, 15, 30, 25, 40, 45, 50};
        String[] datos = {"Ana", "Bruno", "Carla", "Diego", "Elena", "Fabián", "Gabriela", "Hugo", "Irene", "Jorge"};

        int insertadas = 0;
        for (int i = 0; i < claves.length; i++) {
            if (arbol.insertar(claves[i], datos[i])) {
                insertadas++;
            }
        }
        System.out.println("Se cargaron " + insertadas + " elemento(s) de ejemplo"
                + (insertadas < claves.length ? " (las claves repetidas se omitieron)." : "."));
        arbol.imprimirArbol();
    }

    /**
     * Informa al usuario si el árbol está vacío.
     *
     * @return {@code true} si el árbol está vacío
     */
    private static boolean avisarSiVacio() {
        if (arbol.estaVacio()) {
            System.out.println("El árbol está vacío. Inserte elementos primero (opción 1 u 8).");
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Utilidades de entrada y salida
    // ------------------------------------------------------------------

    /**
     * Muestra el encabezado del programa.
     */
    private static void mostrarBienvenida() {
        System.out.println("==========================================================");
        System.out.println("              SIMULADOR DE ÁRBOL B+ EN JAVA");
        System.out.println("     Estructuras de Datos - Universidad CENFOTEC");
        System.out.println("==========================================================");
        System.out.println("Los datos se guardan en las hojas, que están enlazadas entre sí;");
        System.out.println("los nodos internos solo guardan claves para guiar la búsqueda.");
        System.out.println();
    }

    /**
     * Lee una línea de la entrada estándar. Si la entrada se cierra, el programa termina
     * de forma ordenada.
     *
     * @param mensaje texto que se muestra al usuario
     * @return la línea leída, sin espacios al inicio ni al final
     */
    private static String leerLinea(String mensaje) {
        System.out.print(mensaje);
        if (!ENTRADA.hasNextLine()) {
            System.out.println("\nNo hay más entrada disponible. Saliendo del programa.");
            System.exit(0);
        }
        return ENTRADA.nextLine().trim();
    }

    /**
     * Lee un número entero, repitiendo la pregunta hasta que el valor sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return el entero leído
     */
    private static int leerEntero(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: \"" + texto + "\" no es un número entero. Intente de nuevo.");
            }
        }
    }

    /**
     * Lee un número entero dentro de un rango, repitiendo la pregunta hasta que sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @param minimo  valor mínimo aceptado (inclusive)
     * @param maximo  valor máximo aceptado (inclusive)
     * @return el entero leído
     */
    private static int leerEnteroEnRango(String mensaje, int minimo, int maximo) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            if (maximo == Integer.MAX_VALUE) {
                System.out.println("El valor debe ser mayor o igual a " + minimo + ". Intente de nuevo.");
            } else {
                System.out.println("El valor debe estar entre " + minimo + " y " + maximo + ". Intente de nuevo.");
            }
        }
    }

    /**
     * Lee un texto que no esté vacío, repitiendo la pregunta hasta que lo sea.
     *
     * @param mensaje texto que se muestra al usuario
     * @return el texto leído
     */
    private static String leerTextoNoVacio(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El dato no puede estar vacío. Intente de nuevo.");
        }
    }
}
