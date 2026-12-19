/**
 * Registro (record) Aporte.
 * Equivale a un "registro" o "estructura" de la Unidad I: agrupa campos
 * de distinto tipo bajo un solo nombre. En Java, un record crea los
 * atributos como private final (inmutables y encapsulados) y genera
 * automaticamente constructor, metodos de acceso, equals, hashCode y toString.
 *
 * Campos y tipos:
 *  - cedula : String  -> enlaza el aporte con el integrante.
 *  - mes    : int     -> numero entero de 1 a 12.
 *  - valor  : double  -> cantidad en dolares con decimales.
 *  - alDia  : boolean -> true = al dia (pagado), false = pendiente.
 */
public record Aporte(String cedula, int mes, double valor, boolean alDia) {

    public static final int MES_MINIMO = 1;
    public static final int MES_MAXIMO = 12;
    public static final double VALOR_MINIMO = 1.00;
    public static final double VALOR_MAXIMO = 500.00;

    /** Constructor compacto: valida los datos antes de crear el registro. */
    public Aporte {
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cedula del aporte es obligatoria.");
        }
        if (mes < MES_MINIMO || mes > MES_MAXIMO) {
            throw new IllegalArgumentException("El mes debe estar entre 1 y 12.");
        }
        if (valor < VALOR_MINIMO || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException("El valor debe estar entre 1.00 y 500.00 dolares.");
        }
        // Redondeo a 2 decimales: Math.round devuelve long y se convierte a double.
        valor = (double) Math.round(valor * 100) / 100.0;
    }

    /** Traduce el valor logico a texto para mostrarlo. */
    public String estadoTexto() {
        return alDia ? "Al dia" : "Pendiente";
    }
}
