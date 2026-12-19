# Sistema de Aportes de una Asociación de Empleados

Práctica Experimental 01 de **Estructura de Datos (UEA-L-UFB-032)**, Unidad I: *Tipos de datos*.
Universidad Estatal Amazónica, Carrera de Tecnologías de la Información.

Autores:

- Jordan Leonel Valderramo Solórzano
- Karelys Estefania Cedeño Alcivar
- Arelys Dayana Pezo Yagual

Es una aplicación de consola en Java para registrar a los integrantes de una asociación de empleados y sus aportes mensuales. Genera un reporte en forma de **matriz integrante × mes**, con totales y promedios.

---

## Requisitos

- **JDK 17 o superior** (el código usa `record` y `switch` con flechas).
  Para comprobar la versión: `java -version` y `javac -version`.
- No usa librerías externas.

## Estructura del repositorio

```
.
├── README.md
├── docs/capturas/      # Capturas de la ejecución (Figuras B1-B9)
└── src/
    ├── Main.java         # Menú principal y presentación en consola
    ├── Asociacion.java   # Clase con vectores y matrices (lógica del sistema)
    ├── Integrante.java   # Clase con atributos encapsulados y validación de cédula
    ├── Aporte.java       # Registro (record) de un aporte mensual
    └── Entrada.java      # Lectura de teclado con validación y reintento
```

## Cómo compilar y ejecutar

Abra una terminal en la carpeta raíz del repositorio.

**Windows (CMD o PowerShell), Linux o macOS:**

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

> En Windows CMD, si `src/*.java` no funciona, use `src\*.java`.

**Con datos de prueba precargados** (5 integrantes y 24 aportes ficticios):

```bash
java -cp out Main --demo
```

**Desde un IDE (NetBeans, IntelliJ IDEA o VS Code):** abra la carpeta, marque `src` como carpeta de código fuente y ejecute la clase `Main`. Para cargar los datos de prueba, agregue `--demo` en los argumentos del programa.

## Opciones del menú

| Opción | Función |
|---|---|
| 1. Registrar | Registra un integrante (cédula, nombres, cargo) o un aporte (cédula, mes, valor, estado) |
| 2. Visualizar | Muestra el vector de integrantes y el vector de aportes |
| 3. Consultar | Busca por cédula (detalle, totales y estado de cada mes) o por estado (al día / pendiente) |
| 4. Reporte de resumen | Matriz de aportes por integrante y mes, con totales y promedios por fila y columna, total recaudado y total pendiente |
| 5. Salir | Termina el programa |

## Estructuras de datos y tipos utilizados

| Elemento | Estructura o tipo en Java | Ubicación |
|---|---|---|
| Lista de integrantes | Vector `Integrante[]` de tamaño fijo (30) | `Asociacion` |
| Historial de aportes | Vector `Aporte[]` de tamaño fijo (360) | `Asociacion` |
| Montos por integrante y mes | Matriz `double[30][12]` | `Asociacion` |
| Estado por integrante y mes | Matriz `char[30][12]` (`-`, `A`, `P`) | `Asociacion` |
| Aporte | Registro `record Aporte` | `Aporte` |
| Cédula, nombres | `String` (texto) | `Integrante` |
| Código de cargo | `char` (carácter) | `Integrante` |
| Mes | `int` (entero) | `Aporte` |
| Valor del aporte | `double` (real) | `Aporte` |
| Estado al día / pendiente | `boolean` (lógico) | `Aporte` |

**Conversiones de tipo explícitas:** `Integer.parseInt` (String→int), `Double.parseDouble` (String→double), `Character.getNumericValue` y `c - '0'` (char→int), `(double)` para calcular promedios (int→double), `Math.round` con conversión de long a double, y `String.format` (double→String).

**Programación orientada a objetos:** clases `Integrante`, `Asociacion` y `Entrada`, con atributos `private` y métodos de acceso; registro `Aporte`.

**Validaciones:** cédula ecuatoriana (módulo 10), cédulas duplicadas, nombres solo con letras, cargo dentro del vector de códigos, mes entre 1 y 12, un solo aporte por integrante y mes, valor entre 1,00 y 500,00 con un máximo de dos decimales, y respuestas S/N. Si el dato es incorrecto, el programa muestra el error y vuelve a pedirlo. Las excepciones (`NumberFormatException`, `IllegalArgumentException`, `IllegalStateException`, `IndexOutOfBoundsException`, `NoSuchElementException`) se capturan para que el programa no se detenga.

## Datos de prueba

Todas las cédulas son **ficticias**: se generaron solo para cumplir el algoritmo de validación.

- Cédula válida libre para registrar en vivo: `2126281944`
- Cédula con dígito verificador incorrecto (para probar el error): `2122601815`

## Capturas de ejecución

| Figura | Contenido |
|---|---|
| [B1](docs/capturas/Figura_B1.png) | Menú y entradas inválidas (`abc`, `9`) |
| [B2](docs/capturas/Figura_B2.png) | Registro de integrante con cédulas y datos inválidos |
| [B3](docs/capturas/Figura_B3.png) | Registro de aporte con mes, valor y respuesta inválidos |
| [B4](docs/capturas/Figura_B4.png) | Visualización de los vectores |
| [B5](docs/capturas/Figura_B5.png) | Consulta por cédula |
| [B6](docs/capturas/Figura_B6.png) | Consulta por estado (pendientes) |
| [B7](docs/capturas/Figura_B7.png) | Reporte de resumen, enero a junio |
| [B8](docs/capturas/Figura_B8.png) | Reporte de resumen, julio a diciembre, con totales |
| [B9](docs/capturas/Figura_B9.png) | Salida del programa |

## Uso de inteligencia artificial

Este proyecto se desarrolló con ayuda de **Claude** (Anthropic), un asistente de inteligencia artificial. Se usó para analizar la guía y la rúbrica, y para generar el código, este README, el borrador del informe y el guion del video. Las instrucciones principales pidieron resolver el Sistema C en Java con vectores, matrices y registros de tamaño fijo, al menos dos clases con atributos privados, los cinco tipos de datos con conversiones explícitas, un menú de cinco opciones y validaciones con reintento. Para verificar el resultado, el código se compiló sin advertencias (`javac -Xlint:all`), se probó cada opción con entradas válidas e inválidas y los totales del reporte se comprobaron a mano. El autor es responsable de revisar, ejecutar y explicar la solución.
