package Principal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
/*
 * Es el programa principal. Pide los datos y arranca el procesador y el generador.
 * Recibe los datos por teclado y muestra el resultado de los programas secundarios.
 */
public class ApPrinc {
 public static void main(String[] args) {

    //recogemos los datos del entrada
        try {
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            
            // mensaje y guardamos el nombre del archivo 
            System.out.print("Nombre del fichero (transfer_data por defecto): ");
            String nombre = teclado.readLine();

            //se comprueba si se ha dejado vacio y si lo esta se queda ese nombre
            if (nombre.trim().isEmpty()) nombre = "transfer_data";

            // se pide ubicacion donde se guarde
            System.out.print("Ruta (./ por defecto): ");
            String ruta = teclado.readLine();
            // si se deja vacio se utiliza la carpeta actual
            if (ruta.trim().isEmpty()) ruta = ".";

            // pedimos el numero de trasnferencias
            System.out.print("Numero de transferencias: ");
            int cantidad = Integer.parseInt(teclado.readLine());
 
            // pedimos el numero de hilos que queremos usar
            System.out.print("Numero de hilos: ");
            int hilos = Integer.parseInt(teclado.readLine());

            // se comprueban el numero de trasnferencias e hilos 
            if (cantidad <= 0 || hilos <= 0) {
                System.out.println("El numero de transferencias y de hilos debe ser mayor que cero");
                return;
            }

            // sacamos rutas de clases compiladas
            String classpath = System.getProperty("java.class.path");


            // Primero arranca el procesador, que se queda esperando el archivo.

            // le pasamos los datos a procesar como ruta,nombre,numero de transferencias e hilos 
            // y se inicia 
            Process procesador = new ProcessBuilder("java", "-cp", classpath,
                    "Procesador.SubApProcFT", ruta, nombre, String.valueOf(cantidad), String.valueOf(hilos))
                    .redirectErrorStream(true).start();

            // Despues arranca el generador y le pasa sus datos por la entrada estandar.
            Process generador = new ProcessBuilder("java", "-cp", classpath, "Generador.SubApGenFT")
                    .redirectErrorStream(true).start();

            // se crea un writer para enviar la informacion al generador
            BufferedWriter salida = new BufferedWriter(new OutputStreamWriter(generador.getOutputStream(), StandardCharsets.UTF_8));
            salida.write(ruta); salida.newLine();
            salida.write(nombre); salida.newLine();
            salida.write(String.valueOf(cantidad)); salida.newLine();
            salida.flush();
            salida.close();

            // Mostramos lo que va escribiendo el generador.
            BufferedReader salidaGen = new BufferedReader(new InputStreamReader(generador.getInputStream(), StandardCharsets.UTF_8));
            String linea;
        
            while ((linea = salidaGen.readLine()) != null) System.out.println(linea);
            
            // espera a que terminey recogemos el codigo de salida
            int resultadoGen = generador.waitFor();

            // codigo salida distinto de 0 fallo
            if (resultadoGen != 0) {
                System.out.println("La generacion ha fallado. Se detiene el procesador.");
                procesador.destroyForcibly();
                return;
            }

            // si termina correctamente el generador recogemos procesador y lo mostramos
            BufferedReader salidaProc = new BufferedReader(new InputStreamReader(procesador.getInputStream(), StandardCharsets.UTF_8));
            while ((linea = salidaProc.readLine()) != null) System.out.println(linea);

            // esperamos a que termine y comprobamos si ha habido algun error
            int resultadoProc = procesador.waitFor();
            if (resultadoProc != 0) System.out.println("Error en el procesamiento");
        } catch (Exception e) {
            System.out.println("Ha ocurrido un error: " + e.getMessage());
        }
    }
}
