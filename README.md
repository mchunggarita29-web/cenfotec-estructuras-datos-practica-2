# Segunda práctica de implementación de estructuras de datos: Árbol B+

**Curso:** SOFT-10 Estructuras de Datos (Universidad CENFOTEC, C3-2026)
**Docente:** Romario Salas Cerdas
**Estudiante:** Mathias Chung Garita

Implementación en Java de un árbol B+ de orden configurable, desarrollada a partir del código base del curso.

## Estructura

| Archivo | Contenido |
|---|---|
| `src/NodoArbolBMas.java` | Nodo del árbol: `claves`, `esHoja`, `hijos` (vacía en hojas), `datos` (solo en hojas, alineados con las claves) y `siguiente` (enlace entre hojas, `null` en nodos internos). |
| `src/ArbolBMas.java` | Árbol B+ (atributos `raiz` y `orden`): inserción con división de nodos, búsqueda, `eliminar()` con rebalanceo automático y `recorrerRango()`. |
| `src/Main.java` | Programa de consola con menú interactivo y validación de entrada. |

## Funcionamiento

- **Inserción:** la clave y su dato se agregan en la hoja que corresponde. Si un nodo se llena, se divide; en las hojas, la nueva hoja se enlaza en la lista de hojas.
- **Eliminación:** la clave y su dato se eliminan de la hoja. Si un nodo queda con menos de ⌈m/2⌉ - 1 claves, pide una clave prestada a un hermano o se fusiona con él. Las claves separadoras de los nodos internos se actualizan, y si la raíz queda con un solo hijo, la altura del árbol baja un nivel.
- **Recorrido por rango:** busca la clave indicada (o la siguiente mayor si no existe) y muestra los siguientes `n` elementos avanzando por las hojas enlazadas.

## Ejecución

Desde IntelliJ IDEA, abrir la carpeta del proyecto y ejecutar `Main`. Desde la terminal:

```bash
javac -d out src/*.java
java -cp out Main
```

Requiere Java 21 o superior.
