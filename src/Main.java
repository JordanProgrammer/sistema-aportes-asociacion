import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Sistema de Aportes de una Asociacion de Empleados.
 * Asignatura: Estructura de Datos (UEA-L-UFB-032) - Unidad I: Tipos de datos.
 *
 * Menu principal:
 *   1. Registrar   (integrantes y aportes)
 *   2. Visualizar  (vectores de integrantes y de aportes)
 *   3. Consultar   (por cedula o por estado)
 *   4. Reporte de resumen (matriz integrante x mes, con totales y promedios)
 *   5. Salir
 *
 * Ejecucion con datos de prueba: java -cp out Main --demo
 */
public class Main {

    private static final String LINEA = "=".repeat(92);
    private static final String GUION = "-".repeat(92);

    public static void main(String[] args) {
        Asociacion asociacion = new Asociacion("ASOCIACION DE EMPLEADOS", 2026);

        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            cargarDatosDemo(asociacion);
            System.out.println("Datos de prueba cargados: " + asociacion.getNumIntegrantes()
                    + " integrantes y " + asociacion.getNumAportes() + " aportes.");
        }

        try (Scanner scanner = new Scanner(System.in)) {
            Entrada entrada = new Entrada(scanner);
            int opcion;
            do {
                mostrarMenu(asociacion);
                opcion = entrada.leerEntero("Seleccione una opcion (1-5): ", 1, 5);
                try {
                    switch (opcion) {
                        case 1 -> menuRegistrar(asociacion, entrada);
                        case 2 -> visualizar(asociacion);
                        case 3 -> consultar(asociacion, entrada);
                        case 4 -> mostrarReporte(asociacion);
                        case 5 -> System.out.println("Gracias por usar el sistema. Hasta pronto.");
                        default -> System.out.println("Opcion no reconocida.");
                    }
                } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
                    // Control de errores de negocio: el programa informa y continua.
                    System.out.println("   [ERROR] " + e.getMessage());
                }
            } while (opcion != 5);
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Se cerro la entrada de datos. Programa finalizado.");
        }
    }

    // ============================ MENU ============================

    private static void mostrarMenu(Asociacion a) {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("  SISTEMA DE APORTES - " + a.getNombre() + " - PERIODO " + a.getPeriodo());
        System.out.println(LINEA);
        System.out.println("  1. Registrar (integrante / aporte)");
        System.out.println("  2. Visualizar integrantes y aportes");
        System.out.println("  3. Consultar (por cedula / por estado)");
        System.out.println("  4. Reporte de resumen (aportes por integrante y mes)");
        System.out.println("  5. Salir");
        System.out.println(GUION);
    }

    // ============================ 1. REGISTRAR ============================

    private static void menuRegistrar(Asociacion a, Entrada in) {
        System.out.println();
        System.out.println("  REGISTRAR");
        System.out.println("  1. Nuevo integrante");
        System.out.println("  2. Nuevo aporte");
        System.out.println("  0. Volver");
        int opcion = in.leerEntero("  Opcion (0-2): ", 0, 2);
        if (opcion == 1) {
            registrarIntegrante(a, in);
        } else if (opcion == 2) {
            registrarAporte(a, in);
        }
    }

    private static void registrarIntegrante(Asociacion a, Entrada in) {
        if (a.estaLlena()) {
            System.out.println("   [AVISO] Se alcanzo el maximo de " + Asociacion.MAX_INTEGRANTES + " integrantes.");
            return;
        }
        String cedula;
        while (true) {
            cedula = in.leerCedula("  Cedula (10 digitos, 0 para cancelar): ");
            if (cedula == null) {
                System.out.println("   Registro cancelado.");
                return;
            }
            if (a.buscarIndice(cedula) == -1) {
                break;
            }
            System.out.println("   [ERROR] Ya existe un integrante con esa cedula. Intente nuevamente.");
        }
        String nombres = in.leerTexto("  Nombres y apellidos: ", "[\\p{L} ]{3,60}",
                "Use solo letras y espacios (de 3 a 60 caracteres).");
        char cargo = in.leerCaracter("  Cargo (" + Integrante.descripcionCargos() + "): ",
                Integrante.getCodigosCargo());

        Integrante nuevo = new Integrante(cedula, nombres, cargo);
        a.registrarIntegrante(nuevo);
        System.out.println("   [OK] Integrante registrado: " + nuevo);
    }

    private static void registrarAporte(Asociacion a, Entrada in) {
        if (a.getNumIntegrantes() == 0) {
            System.out.println("   [AVISO] Primero registre al menos un integrante.");
            return;
        }
        String cedula;
        while (true) {
            cedula = in.leerCedula("  Cedula del integrante (0 para cancelar): ");
            if (cedula == null) {
                System.out.println("   Registro cancelado.");
                return;
            }
            if (a.buscarIndice(cedula) != -1) {
                break;
            }
            System.out.println("   [ERROR] No existe un integrante con esa cedula. Intente nuevamente.");
        }
        Integrante integrante = a.getIntegrante(a.buscarIndice(cedula));
        System.out.println("   Integrante: " + integrante.getNombres());

        int mes;
        while (true) {
            mes = in.leerEntero("  Mes (1-12): ", Aporte.MES_MINIMO, Aporte.MES_MAXIMO);
            if (!a.existeAporte(cedula, mes)) {
                break;
            }
            System.out.println("   [ERROR] Ya hay un aporte registrado en " + Asociacion.nombreMes(mes)
                    + " para este integrante. Elija otro mes.");
        }
        double valor = in.leerReal("  Valor del aporte en USD (1.00 - 500.00): ",
                Aporte.VALOR_MINIMO, Aporte.VALOR_MAXIMO);
        boolean alDia = in.leerSiNo("  El aporte esta al dia (pagado)? (S/N): ");

        Aporte aporte = new Aporte(cedula, mes, valor, alDia);
        a.registrarAporte(aporte);
        System.out.printf("   [OK] Aporte registrado: %s | %s | $%.2f | %s%n",
                integrante.getNombres(), Asociacion.nombreMes(mes), aporte.valor(), aporte.estadoTexto());
    }

    // ============================ 2. VISUALIZAR ============================

    private static void visualizar(Asociacion a) {
        System.out.println();
        System.out.println("  INTEGRANTES REGISTRADOS (vector Integrante[]): " + a.getNumIntegrantes()
                + " de " + Asociacion.MAX_INTEGRANTES);
        if (a.getNumIntegrantes() == 0) {
            System.out.println("   No hay integrantes registrados.");
            return;
        }
        System.out.println(GUION);
        System.out.printf("  %-4s %-12s %-40s %-16s%n", "N.", "CEDULA", "NOMBRES", "CARGO");
        System.out.println(GUION);
        for (int i = 0; i < a.getNumIntegrantes(); i++) {
            Integrante it = a.getIntegrante(i);
            System.out.printf("  %-4d %-12s %-40s %-16s%n",
                    i + 1, it.getCedula(), recortar(it.getNombres(), 40), it.getCargoTexto());
        }

        System.out.println();
        System.out.println("  APORTES REGISTRADOS (vector Aporte[]): " + a.getNumAportes());
        if (a.getNumAportes() == 0) {
            System.out.println("   No hay aportes registrados.");
            return;
        }
        imprimirEncabezadoAportes();
        for (int i = 0; i < a.getNumAportes(); i++) {
            imprimirAporte(a, i + 1, a.getAporte(i));
        }
    }

    // ============================ 3. CONSULTAR ============================

    private static void consultar(Asociacion a, Entrada in) {
        if (a.getNumIntegrantes() == 0) {
            System.out.println("   [AVISO] No hay datos para consultar.");
            return;
        }
        System.out.println();
        System.out.println("  CONSULTAR");
        System.out.println("  1. Por cedula del integrante");
        System.out.println("  2. Por estado del aporte (al dia / pendiente)");
        System.out.println("  0. Volver");
        int opcion = in.leerEntero("  Opcion (0-2): ", 0, 2);
        if (opcion == 1) {
            consultarPorCedula(a, in);
        } else if (opcion == 2) {
            consultarPorEstado(a, in);
        }
    }

    private static void consultarPorCedula(Asociacion a, Entrada in) {
        String cedula = in.leerCedula("  Cedula a consultar (0 para cancelar): ");
        if (cedula == null) {
            return;
        }
        int fila = a.buscarIndice(cedula);
        if (fila == -1) {
            System.out.println("   [AVISO] No se encontro un integrante con la cedula " + cedula + ".");
            return;
        }
        Integrante it = a.getIntegrante(fila);
        System.out.println(GUION);
        System.out.println("  Cedula : " + it.getCedula());
        System.out.println("  Nombres: " + it.getNombres());
        System.out.println("  Cargo  : " + it.getCargoTexto() + " (" + it.getCodigoCargo() + ")");
        System.out.println(GUION);
        System.out.print("  Meses  :");
        for (int c = 0; c < Asociacion.MESES; c++) {
            System.out.print(" " + Asociacion.nombreMes(c + 1) + "=" + a.getEstado(fila, c));
        }
        System.out.println();
        System.out.printf("  Total al dia: $%.2f | Promedio: $%.2f | Pendiente: $%.2f%n",
                a.totalRecaudadoIntegrante(fila), a.promedioIntegrante(fila), a.totalPendienteIntegrante(fila));
    }

    private static void consultarPorEstado(Asociacion a, Entrada in) {
        boolean buscarAlDia = in.leerCaracter("  Estado a consultar (A = al dia, P = pendiente): ",
                new char[]{'A', 'P'}) == 'A';
        System.out.println("  Aportes en estado: " + (buscarAlDia ? "AL DIA" : "PENDIENTE"));
        imprimirEncabezadoAportes();
        int encontrados = 0;
        double suma = 0;
        for (int i = 0; i < a.getNumAportes(); i++) {
            Aporte ap = a.getAporte(i);
            if (ap.alDia() == buscarAlDia) {
                encontrados++;
                suma += ap.valor();
                imprimirAporte(a, encontrados, ap);
            }
        }
        if (encontrados == 0) {
            System.out.println("   No hay aportes con ese estado.");
        } else {
            System.out.printf("  Encontrados: %d | Suma: $%.2f%n", encontrados, suma);
        }
    }

    // ============================ 4. REPORTE ============================

    private static void mostrarReporte(Asociacion a) {
        if (a.getNumIntegrantes() == 0) {
            System.out.println("   [AVISO] No hay integrantes para generar el reporte.");
            return;
        }
        System.out.println();
        System.out.println(LINEA);
        System.out.println("  REPORTE DE RESUMEN - APORTES POR INTEGRANTE Y MES (matriz "
                + a.getNumIntegrantes() + " x " + Asociacion.MESES + ") - PERIODO " + a.getPeriodo());
        System.out.println("  Valores en USD. '*' = aporte pendiente (no suma al total). '-' = sin registro.");
        System.out.println(LINEA);

        // La matriz se imprime en dos bloques de 6 meses para que quepa en la consola.
        imprimirBloque(a, 0, 6, false);
        System.out.println();
        imprimirBloque(a, 6, 12, true);

        System.out.println(GUION);
        System.out.printf("  Total recaudado (al dia): $%.2f%n", a.totalRecaudadoGeneral());
        System.out.printf("  Total pendiente         : $%.2f%n", a.totalPendienteGeneral());
        int alDia = a.contarPorEstado(Asociacion.AL_DIA);
        int pendientes = a.contarPorEstado(Asociacion.PENDIENTE);
        System.out.printf("  Aportes al dia: %d | Pendientes: %d%n", alDia, pendientes);
        if (alDia > 0) {
            System.out.printf("  Promedio general por aporte al dia: $%.2f%n",
                    a.totalRecaudadoGeneral() / (double) alDia);
        }
        System.out.println(LINEA);
    }

    private static void imprimirBloque(Asociacion a, int desde, int hasta, boolean conTotales) {
        System.out.printf("  %-18s", "INTEGRANTE");
        for (int c = desde; c < hasta; c++) {
            System.out.printf("%9s", Asociacion.nombreMes(c + 1));
        }
        if (conTotales) {
            System.out.printf("%10s%10s", "TOTAL", "PROM.");
        }
        System.out.println();
        System.out.println(GUION);

        for (int f = 0; f < a.getNumIntegrantes(); f++) {
            System.out.printf("  %-18s", recortar(a.getIntegrante(f).getNombres(), 18));
            for (int c = desde; c < hasta; c++) {
                System.out.printf("%9s", celda(a, f, c));
            }
            if (conTotales) {
                System.out.printf("%10.2f%10.2f", a.totalRecaudadoIntegrante(f), a.promedioIntegrante(f));
            }
            System.out.println();
        }

        System.out.println(GUION);
        System.out.printf("  %-18s", "TOTAL MES");
        for (int c = desde; c < hasta; c++) {
            System.out.printf("%9.2f", a.totalRecaudadoMes(c));
        }
        System.out.println();
        System.out.printf("  %-18s", "PROMEDIO MES");
        for (int c = desde; c < hasta; c++) {
            System.out.printf("%9.2f", a.promedioMes(c));
        }
        System.out.println();
    }

    /** Convierte una celda de la matriz a texto (double -> String). */
    private static String celda(Asociacion a, int fila, int columna) {
        char estado = a.getEstado(fila, columna);
        if (estado == Asociacion.SIN_REGISTRO) {
            return "-";
        }
        String monto = String.format("%.2f", a.getMonto(fila, columna));
        return estado == Asociacion.PENDIENTE ? monto + "*" : monto;
    }

    // ============================ Utilidades ============================

    private static void imprimirEncabezadoAportes() {
        System.out.println(GUION);
        System.out.printf("  %-4s %-12s %-30s %-5s %10s  %-10s%n", "N.", "CEDULA", "NOMBRES", "MES", "VALOR", "ESTADO");
        System.out.println(GUION);
    }

    private static void imprimirAporte(Asociacion a, int numero, Aporte ap) {
        String nombres = a.getIntegrante(a.buscarIndice(ap.cedula())).getNombres();
        System.out.printf("  %-4d %-12s %-30s %-5s %10.2f  %-10s%n", numero, ap.cedula(),
                recortar(nombres, 30), Asociacion.nombreMes(ap.mes()), ap.valor(), ap.estadoTexto());
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + ".";
    }

    /** Datos ficticios para pruebas y capturas (se activan con el argumento --demo). */
    private static void cargarDatosDemo(Asociacion a) {
        a.registrarIntegrante(new Integrante("2122601814", "Maria Fernanda Lopez Cedeno", 'D'));
        a.registrarIntegrante(new Integrante("2129083016", "Carlos Andres Guaman Tapia", 'A'));
        a.registrarIntegrante(new Integrante("1536131863", "Rosa Elena Grefa Shiguango", 'O'));
        a.registrarIntegrante(new Integrante("1709139099", "Luis Alberto Moreira Vera", 'T'));
        a.registrarIntegrante(new Integrante("2246030825", "Ana Lucia Paredes Mora", 'O'));

        String[] cedulas = {"2122601814", "2129083016", "1536131863", "1709139099", "2246030825"};
        double[] cuotas = {30.00, 25.00, 20.00, 25.00, 20.00};
        // Matriz de prueba: 'A' al dia, 'P' pendiente, '-' sin registro (meses 1 a 6).
        char[][] patron = {
            {'A', 'A', 'A', 'A', 'A', 'A'},
            {'A', 'A', 'P', 'A', 'A', '-'},
            {'A', 'P', 'P', 'A', '-', '-'},
            {'A', 'A', 'A', 'A', 'A', 'P'},
            {'A', 'A', 'A', '-', '-', '-'}
        };
        for (int f = 0; f < cedulas.length; f++) {
            for (int c = 0; c < patron[f].length; c++) {
                if (patron[f][c] != '-') {
                    a.registrarAporte(new Aporte(cedulas[f], c + 1, cuotas[f], patron[f][c] == 'A'));
                }
            }
        }
    }
}
