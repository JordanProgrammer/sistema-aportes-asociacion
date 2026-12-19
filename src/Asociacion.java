/**
 * Clase Asociacion.
 * Administra la informacion con las estructuras de datos de la Unidad I:
 *  - Vector  Integrante[] integrantes  : lista de integrantes (tamano fijo).
 *  - Vector  Aporte[]     aportes      : historial de aportes registrados.
 *  - Matriz  double[][]   montos       : filas = integrantes, columnas = meses.
 *  - Matriz  char[][]     estados      : '-' sin registro, 'A' al dia, 'P' pendiente.
 * Todos los atributos son privados; el acceso se hace mediante metodos.
 */
public class Asociacion {

    public static final int MAX_INTEGRANTES = 30;
    public static final int MESES = 12;
    public static final int MAX_APORTES = MAX_INTEGRANTES * MESES;

    public static final char SIN_REGISTRO = '-';
    public static final char AL_DIA = 'A';
    public static final char PENDIENTE = 'P';

    private static final String[] NOMBRES_MES = {
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    };

    private final String nombre;
    private final int periodo;

    private final Integrante[] integrantes = new Integrante[MAX_INTEGRANTES];
    private int numIntegrantes = 0;

    private final Aporte[] aportes = new Aporte[MAX_APORTES];
    private int numAportes = 0;

    private final double[][] montos = new double[MAX_INTEGRANTES][MESES];
    private final char[][] estados = new char[MAX_INTEGRANTES][MESES];

    public Asociacion(String nombre, int periodo) {
        this.nombre = nombre;
        this.periodo = periodo;
        // Recorrido completo de la matriz para inicializarla.
        for (int f = 0; f < MAX_INTEGRANTES; f++) {
            for (int c = 0; c < MESES; c++) {
                estados[f][c] = SIN_REGISTRO;
            }
        }
    }

    // ===================== Registro =====================

    public void registrarIntegrante(Integrante nuevo) {
        if (estaLlena()) {
            throw new IllegalStateException("Capacidad maxima alcanzada (" + MAX_INTEGRANTES + " integrantes).");
        }
        if (buscarIndice(nuevo.getCedula()) != -1) {
            throw new IllegalArgumentException("Ya existe un integrante con la cedula " + nuevo.getCedula() + ".");
        }
        integrantes[numIntegrantes] = nuevo;
        numIntegrantes++;
    }

    public void registrarAporte(Aporte aporte) {
        int fila = buscarIndice(aporte.cedula());
        if (fila == -1) {
            throw new IllegalArgumentException("No existe un integrante con la cedula " + aporte.cedula() + ".");
        }
        int columna = aporte.mes() - 1;   // el mes 1 ocupa la columna 0
        if (estados[fila][columna] != SIN_REGISTRO) {
            throw new IllegalArgumentException("Ese integrante ya tiene un aporte en " + nombreMes(aporte.mes()) + ".");
        }
        if (numAportes >= MAX_APORTES) {
            throw new IllegalStateException("No hay espacio para mas aportes.");
        }
        aportes[numAportes] = aporte;
        numAportes++;
        montos[fila][columna] = aporte.valor();
        estados[fila][columna] = aporte.alDia() ? AL_DIA : PENDIENTE;
    }

    // ===================== Consultas =====================

    /** Busqueda secuencial en el vector de integrantes. Devuelve -1 si no existe. */
    public int buscarIndice(String cedula) {
        for (int i = 0; i < numIntegrantes; i++) {
            if (integrantes[i].getCedula().equals(cedula)) {
                return i;
            }
        }
        return -1;
    }

    public boolean existeAporte(String cedula, int mes) {
        int fila = buscarIndice(cedula);
        return fila != -1 && estados[fila][mes - 1] != SIN_REGISTRO;
    }

    public boolean estaLlena() {
        return numIntegrantes >= MAX_INTEGRANTES;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPeriodo() {
        return periodo;
    }

    public int getNumIntegrantes() {
        return numIntegrantes;
    }

    public int getNumAportes() {
        return numAportes;
    }

    public Integrante getIntegrante(int indice) {
        validarFila(indice);
        return integrantes[indice];
    }

    public Aporte getAporte(int indice) {
        if (indice < 0 || indice >= numAportes) {
            throw new IndexOutOfBoundsException("Indice de aporte fuera de rango: " + indice);
        }
        return aportes[indice];
    }

    public double getMonto(int fila, int columna) {
        validarFila(fila);
        return montos[fila][columna];
    }

    public char getEstado(int fila, int columna) {
        validarFila(fila);
        return estados[fila][columna];
    }

    public static String nombreMes(int mes) {
        return NOMBRES_MES[mes - 1];
    }

    // ===================== Reporte de resumen =====================

    /** Suma de los aportes al dia de un integrante (recorre una fila). */
    public double totalRecaudadoIntegrante(int fila) {
        validarFila(fila);
        double total = 0;
        for (int c = 0; c < MESES; c++) {
            if (estados[fila][c] == AL_DIA) {
                total += montos[fila][c];
            }
        }
        return total;
    }

    /** Promedio de los aportes al dia de un integrante. */
    public double promedioIntegrante(int fila) {
        validarFila(fila);
        int cantidad = 0;
        for (int c = 0; c < MESES; c++) {
            if (estados[fila][c] == AL_DIA) {
                cantidad++;
            }
        }
        // Conversion explicita int -> double para obtener un promedio real.
        return cantidad == 0 ? 0.0 : totalRecaudadoIntegrante(fila) / (double) cantidad;
    }

    public double totalPendienteIntegrante(int fila) {
        validarFila(fila);
        double total = 0;
        for (int c = 0; c < MESES; c++) {
            if (estados[fila][c] == PENDIENTE) {
                total += montos[fila][c];
            }
        }
        return total;
    }

    /** Suma de los aportes al dia de un mes (recorre una columna). */
    public double totalRecaudadoMes(int columna) {
        double total = 0;
        for (int f = 0; f < numIntegrantes; f++) {
            if (estados[f][columna] == AL_DIA) {
                total += montos[f][columna];
            }
        }
        return total;
    }

    public double promedioMes(int columna) {
        int cantidad = 0;
        for (int f = 0; f < numIntegrantes; f++) {
            if (estados[f][columna] == AL_DIA) {
                cantidad++;
            }
        }
        return cantidad == 0 ? 0.0 : totalRecaudadoMes(columna) / (double) cantidad;
    }

    public double totalRecaudadoGeneral() {
        double total = 0;
        for (int f = 0; f < numIntegrantes; f++) {
            total += totalRecaudadoIntegrante(f);
        }
        return total;
    }

    public double totalPendienteGeneral() {
        double total = 0;
        for (int f = 0; f < numIntegrantes; f++) {
            total += totalPendienteIntegrante(f);
        }
        return total;
    }

    /** Cuenta las celdas de la matriz que tienen el estado indicado. */
    public int contarPorEstado(char estado) {
        int cantidad = 0;
        for (int f = 0; f < numIntegrantes; f++) {
            for (int c = 0; c < MESES; c++) {
                if (estados[f][c] == estado) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    private void validarFila(int fila) {
        if (fila < 0 || fila >= numIntegrantes) {
            throw new IndexOutOfBoundsException("Indice de integrante fuera de rango: " + fila);
        }
    }
}
