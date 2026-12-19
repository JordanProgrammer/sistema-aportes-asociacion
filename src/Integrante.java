/**
 * Clase Integrante.
 * Representa a un miembro de la asociacion de empleados.
 * Sus atributos son privados (encapsulamiento) y solo se modifican
 * mediante metodos que validan los datos antes de asignarlos.
 *
 * Tipos de datos empleados:
 *  - cedula      : String (texto). Tiene 10 digitos y puede empezar con 0,
 *                  no se usa en operaciones aritmeticas; por eso no es int.
 *  - nombres     : String (texto).
 *  - codigoCargo : char (caracter). Un solo simbolo: D, A, O o T.
 */
public final class Integrante {

    // Vectores paralelos: codigo de cargo (char) y su descripcion (String).
    private static final char[] CODIGOS_CARGO = {'D', 'A', 'O', 'T'};
    private static final String[] NOMBRES_CARGO = {"Directivo", "Administrativo", "Operativo", "Tecnico"};

    private String cedula;
    private String nombres;
    private char codigoCargo;

    public Integrante(String cedula, String nombres, char codigoCargo) {
        setCedula(cedula);
        setNombres(nombres);
        setCodigoCargo(codigoCargo);
    }

    // ----------------------- Getters -----------------------
    public String getCedula() {
        return cedula;
    }

    public String getNombres() {
        return nombres;
    }

    public char getCodigoCargo() {
        return codigoCargo;
    }

    /** Devuelve la descripcion del cargo buscando el codigo en el vector. */
    public String getCargoTexto() {
        return NOMBRES_CARGO[indiceCargo(codigoCargo)];
    }

    // ------------------ Setters con validacion ------------------
    public void setCedula(String cedula) {
        if (!esCedulaValida(cedula)) {
            throw new IllegalArgumentException("Cedula ecuatoriana no valida: " + cedula);
        }
        this.cedula = cedula;
    }

    public void setNombres(String nombres) {
        if (nombres == null || !nombres.trim().matches("[\\p{L} ]{3,60}")) {
            throw new IllegalArgumentException("Los nombres deben tener de 3 a 60 letras.");
        }
        // Se eliminan espacios repetidos y se guarda en mayusculas.
        this.nombres = nombres.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    public void setCodigoCargo(char codigoCargo) {
        char codigo = Character.toUpperCase(codigoCargo);
        if (indiceCargo(codigo) == -1) {
            throw new IllegalArgumentException("Codigo de cargo no valido: " + codigoCargo);
        }
        this.codigoCargo = codigo;
    }

    // ------------------ Metodos de clase (static) ------------------

    /** Busqueda secuencial del codigo en el vector CODIGOS_CARGO. */
    public static int indiceCargo(char codigo) {
        for (int i = 0; i < CODIGOS_CARGO.length; i++) {
            if (CODIGOS_CARGO[i] == codigo) {
                return i;
            }
        }
        return -1;
    }

    /** Devuelve una copia del vector de codigos (no se expone el original). */
    public static char[] getCodigosCargo() {
        return CODIGOS_CARGO.clone();
    }

    /** Texto de ayuda con los cargos disponibles, p. ej. "D=Directivo, A=Administrativo, ...". */
    public static String descripcionCargos() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODIGOS_CARGO.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(CODIGOS_CARGO[i]).append('=').append(NOMBRES_CARGO[i]);
        }
        return sb.toString();
    }

    /**
     * Valida una cedula ecuatoriana con el algoritmo de modulo 10:
     * 10 digitos, provincia 01-24 o 30, tercer digito menor que 6
     * y digito verificador correcto.
     */
    public static boolean esCedulaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return false;
        }
        // Conversion explicita String -> int
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) {
            return false;
        }
        // Conversion explicita char -> int (resta del codigo del caracter '0')
        int tercerDigito = cedula.charAt(2) - '0';
        if (tercerDigito >= 6) {
            return false;
        }
        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;
        for (int i = 0; i < coeficientes.length; i++) {
            // Conversion explicita char -> int con Character.getNumericValue
            int producto = Character.getNumericValue(cedula.charAt(i)) * coeficientes[i];
            if (producto > 9) {
                producto -= 9;
            }
            suma += producto;
        }
        int verificador = (10 - suma % 10) % 10;
        return verificador == Character.getNumericValue(cedula.charAt(9));
    }

    @Override
    public String toString() {
        return cedula + " | " + nombres + " | " + getCargoTexto();
    }
}
