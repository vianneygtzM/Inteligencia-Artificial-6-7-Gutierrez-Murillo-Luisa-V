import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class Busquedas {

    static final String META = "12345678 ";

    // ------------------------------------------------------------ resultado
    static class Resultado {
        String nombre;
        boolean solucion;
        boolean corte;          // solo para profundidad limitada
        int costo = -1;         // número de movimientos de la solución
        long expandidos;
        long generados;
        long memoria;           // máx. de nodos guardados a la vez
        double segundos;

        Resultado(String nombre) { this.nombre = nombre; }
    }

    static Resultado cerrar(Resultado r, int costo, long t0) {
        r.costo = costo;
        r.solucion = costo >= 0;
        r.segundos = (System.nanoTime() - t0) / 1e9;
        return r;
    }

    /** Cuenta los pasos desde el estado hasta la raíz siguiendo los padres. */
    static int costoDe(Map<String, String> padre, String estado) {
        int pasos = 0;
        while (padre.get(estado) != null) {
            estado = padre.get(estado);
            pasos++;
        }
        return pasos;
    }

    /** Un 8puzzle tiene solución si el número de inversiones es par. */
    static boolean esResoluble(String tablero) {
        String fichas = tablero.replace(" ", "");
        int inversiones = 0;
        for (int i = 0; i < fichas.length(); i++)
            for (int j = i + 1; j < fichas.length(); j++)
                if (fichas.charAt(i) > fichas.charAt(j)) inversiones++;
        return inversiones % 2 == 0;
    }

    // -------------------------------------------------------- 1. Anchura
    static Resultado anchura(String inicio) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Primero en anchura");
        Map<String, String> padre = new HashMap<>();
        padre.put(inicio, null);
        Deque<String> frontera = new ArrayDeque<>();
        frontera.add(inicio);
        r.generados = 1;
        r.memoria = 1;
        if (inicio.equals(META)) return cerrar(r, 0, t0);

        while (!frontera.isEmpty()) {
            String actual = frontera.poll();
            r.expandidos++;
            for (String v : puzzle8.vecinos(actual)) {
                if (padre.containsKey(v)) continue;
                r.generados++;
                padre.put(v, actual);
                if (v.equals(META)) {                  // prueba al generar
                    r.memoria = Math.max(r.memoria, padre.size());
                    return cerrar(r, costoDe(padre, v), t0);
                }
                frontera.add(v);
            }
            r.memoria = Math.max(r.memoria, padre.size());
        }
        return cerrar(r, -1, t0);
    }

    // ---------------------------------------------------- 2. Costo uniforme
    static class Nodo {
        final String estado;
        final int g;
        Nodo(String estado, int g) { this.estado = estado; this.g = g; }
    }

    /** Cada movimiento cuesta 1; prueba el objetivo al EXPANDIR. */
    static Resultado costoUniforme(String inicio) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Costo uniforme");
        Map<String, String> padre = new HashMap<>();
        Map<String, Integer> mejor = new HashMap<>();
        padre.put(inicio, null);
        mejor.put(inicio, 0);
        PriorityQueue<Nodo> frontera =
                new PriorityQueue<>((a, b) -> Integer.compare(a.g, b.g));
        frontera.add(new Nodo(inicio, 0));
        r.generados = 1;
        r.memoria = 1;

        while (!frontera.isEmpty()) {
            Nodo n = frontera.poll();
            if (n.g > mejor.get(n.estado)) continue;   // entrada vieja
            if (n.estado.equals(META)) {
                return cerrar(r, costoDe(padre, n.estado), t0);
            }
            r.expandidos++;
            for (String v : puzzle8.vecinos(n.estado)) {
                int nuevoG = n.g + 1;
                if (!mejor.containsKey(v) || nuevoG < mejor.get(v)) {
                    mejor.put(v, nuevoG);
                    padre.put(v, n.estado);
                    r.generados++;
                    frontera.add(new Nodo(v, nuevoG));
                }
            }
            r.memoria = Math.max(r.memoria, frontera.size() + mejor.size());
        }
        return cerrar(r, -1, t0);
    }

    // ------------------------------------------------- 3. Profundidad (DFS)
    /** DFS con conjunto de visitados (sin él se cicla). No es óptimo. */
    static Resultado profundidad(String inicio) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Primero en profund.");
        Map<String, String> padre = new HashMap<>();
        padre.put(inicio, null);
        Deque<String> pila = new ArrayDeque<>();
        Set<String> visitados = new HashSet<>();
        pila.push(inicio);
        r.generados = 1;
        r.memoria = 1;

        while (!pila.isEmpty()) {
            String actual = pila.pop();
            if (!visitados.add(actual)) continue;
            r.expandidos++;
            if (actual.equals(META)) {
                return cerrar(r, costoDe(padre, actual), t0);
            }
            for (String v : puzzle8.vecinos(actual)) {
                if (visitados.contains(v)) continue;
                r.generados++;
                padre.putIfAbsent(v, actual);
                pila.push(v);
            }
            r.memoria = Math.max(r.memoria, pila.size() + visitados.size());
        }
        return cerrar(r, -1, t0);
    }

    // --------------------------------------------- 4. Profundidad limitada
    static final int ENCONTRADO = 1, CORTE = 0, FALLO = -1;

    /** DLS recursivo: solo evita ciclos dentro de la rama actual. */
    static int dls(String estado, int prof, int limite,
                   Set<String> enRama, Resultado r) {
        r.expandidos++;
        if (estado.equals(META)) {
            r.costo = prof;
            return ENCONTRADO;
        }
        if (prof == limite) return CORTE;
        boolean huboCorte = false;
        for (String v : puzzle8.vecinos(estado)) {
            if (enRama.contains(v)) continue;
            r.generados++;
            enRama.add(v);
            r.memoria = Math.max(r.memoria, enRama.size());
            int res = dls(v, prof + 1, limite, enRama, r);
            enRama.remove(v);
            if (res == ENCONTRADO) return ENCONTRADO;
            if (res == CORTE) huboCorte = true;
        }
        return huboCorte ? CORTE : FALLO;
    }

    static Resultado profundidadLimitada(String inicio, int limite) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Profund. limitada (l=" + limite + ")");
        r.generados = 1;
        r.memoria = 1;
        Set<String> enRama = new HashSet<>();
        enRama.add(inicio);
        int res = dls(inicio, 0, limite, enRama, r);
        r.corte = (res == CORTE);
        return cerrar(r, res == ENCONTRADO ? r.costo : -1, t0);
    }

    // ---------------------------------------------- 5. Profundidad iterativa
    static Resultado profundidadIterativa(String inicio, int maxProf) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Profund. iterativa");
        r.generados = 1;
        r.memoria = 1;
        for (int limite = 0; limite <= maxProf; limite++) {
            Set<String> enRama = new HashSet<>();
            enRama.add(inicio);
            int res = dls(inicio, 0, limite, enRama, r);
            if (res == ENCONTRADO) return cerrar(r, r.costo, t0);
            if (res == FALLO) break;                   // espacio agotado
        }
        return cerrar(r, -1, t0);
    }

    // ------------------------------------------- 6. Bidireccional
    /** Expande una capa completa; devuelve el estado de encuentro o null. */
    static String expandirCapa(Deque<String> cola, Map<String, String> mios,
                               Map<String, String> otros, Resultado r) {
        int n = cola.size();
        for (int i = 0; i < n; i++) {
            String actual = cola.poll();
            r.expandidos++;
            for (String v : puzzle8.vecinos(actual)) {
                if (mios.containsKey(v)) continue;
                r.generados++;
                mios.put(v, actual);
                if (otros.containsKey(v)) return v;
                cola.add(v);
            }
        }
        return null;
    }

    static Resultado bidireccional(String inicio) {
        long t0 = System.nanoTime();
        Resultado r = new Resultado("Bidireccional (opc.)");
        if (inicio.equals(META)) { r.generados = r.memoria = 1; return cerrar(r, 0, t0); }
        Map<String, String> pf = new HashMap<>();   // desde el inicio
        Map<String, String> pb = new HashMap<>();   // desde la meta
        pf.put(inicio, null);
        pb.put(META, null);
        Deque<String> qf = new ArrayDeque<>(), qb = new ArrayDeque<>();
        qf.add(inicio);
        qb.add(META);
        r.generados = 2;
        r.memoria = 2;

        while (!qf.isEmpty() && !qb.isEmpty()) {
            String encuentro = expandirCapa(qf, pf, pb, r);
            if (encuentro == null) encuentro = expandirCapa(qb, pb, pf, r);
            r.memoria = Math.max(r.memoria, pf.size() + pb.size());
            if (encuentro != null) {
                return cerrar(r, costoDe(pf, encuentro) + costoDe(pb, encuentro), t0);
            }
        }
        return cerrar(r, -1, t0);
    }

    // ---------------------------------------------------------------- main
    static void imprimir(List<Resultado> filas) {
        String cab = String.format("%-28s %-7s %6s %10s %10s %10s %11s",
                "Algoritmo", "¿Sol.?", "Costo", "Expand.", "Generad.", "Memoria", "Tiempo(s)");
        System.out.println(cab);
        System.out.println("-".repeat(cab.length()));
        for (Resultado r : filas) {
            String sol = r.solucion ? "Sí" : (r.corte ? "Corte" : "No");
            String costo = r.solucion ? String.valueOf(r.costo) : "-";
            System.out.printf("%-28s %-7s %6s %10d %10d %10d %11.4f%n",
                    r.nombre, sol, costo, r.expandidos, r.generados, r.memoria, r.segundos);
        }
    }

    public static void main(String[] args) {
        // Estado inicial de ejemplo (solución óptima a 12 movimientos).
        String inicio = "2361 7485";
        int limite = 12;           // límite de profundidad para Profund. limitada

        System.out.println("Estado inicial: [" + inicio + "]\n");
        if (!esResoluble(inicio)) {
            System.out.println("Este estado NO tiene solución (inversiones impares).");
            return;
        }
        imprimir(List.of(
                anchura(inicio),
                costoUniforme(inicio),
                profundidad(inicio),
                profundidadLimitada(inicio, limite),
                profundidadIterativa(inicio, 40),
                bidireccional(inicio)));
    }
}