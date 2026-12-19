import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Clase Entrada.
 * Centraliza la lectura del teclado con validacion y reintento:
 * si el dato no es valido, muestra el error y vuelve a pedirlo.
 * Todas las lecturas se hacen como texto (String) con nextLine()
 * y luego se convierten explicitamente al tipo requerido.
 */
public class Entrada {

    private final Scanner scanner;

    public Entrada(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Lee una linea completa. Si la entrada se cierra (Ctrl+Z / Ctrl+D) lanza una excepcion. */
    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Fin de la entrada estandar.");
        }
        return scanner.nextLine().trim();
    }

    /** Lee un entero (int) dentro de un rango. Conversion String -> int con Integer.parseInt. */
    public int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor < minimo || valor > maximo) {
                    error("El numero debe estar entre " + minimo + " y " + maximo + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                error("\"" + texto + "\" no es un numero entero valido.");
            }
        }
    }

    /**
     * Lee un real (double) con maximo 2 decimales. Acepta punto o coma decimal.
     * Conversion String -> double con Double.parseDouble.
     */
    public double leerReal(String mensaje, double minimo, double maximo) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (!texto.matches("\\d{1,6}([.,]\\d{1,2})?")) {
                error("\"" + texto + "\" no es un valor valido (ejemplo: 25.50).");
                continue;
            }
            try {
                double valor = Double.parseDouble(texto.replace(',', '.'));
                if (valor < minimo || valor > maximo) {
                    error(String.format("El valor debe estar entre %.2f y %.2f.", minimo, maximo));
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                error("No se pudo convertir \"" + texto + "\" a numero real.");
            }
        }
    }

    /** Lee un texto que cumpla una expresion regular. */
    public String leerTexto(String mensaje, String patron, String mensajeError) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (texto.matches(patron)) {
                return texto;
            }
            error(mensajeError);
        }
    }

    /**
     * Lee una cedula ecuatoriana valida. Devuelve null si el usuario escribe 0 para cancelar.
     */
    public String leerCedula(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (texto.equals("0")) {
                return null;
            }
            if (Integrante.esCedulaValida(texto)) {
                return texto;
            }
            error("Cedula no valida: debe tener 10 digitos y un digito verificador correcto.");
        }
    }

    /** Lee un solo caracter (char) que pertenezca al vector de opciones validas. */
    public char leerCaracter(String mensaje, char[] validos) {
        while (true) {
            String texto = leerLinea(mensaje);
            if (texto.length() == 1) {
                // Conversion String -> char
                char c = Character.toUpperCase(texto.charAt(0));
                for (char v : validos) {
                    if (v == c) {
                        return c;
                    }
                }
            }
            error("Opcion no valida. Escriba solo una de estas letras: " + new String(validos) + ".");
        }
    }

    /** Lee S o N y lo convierte a un valor logico (boolean). */
    public boolean leerSiNo(String mensaje) {
        char respuesta = leerCaracter(mensaje, new char[]{'S', 'N'});
        return respuesta == 'S';
    }

    private void error(String mensaje) {
        System.out.println("   [ERROR] " + mensaje + " Intente nuevamente.");
    }
}
