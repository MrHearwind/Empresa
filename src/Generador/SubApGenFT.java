package Generador;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Random;

import Utilidades.Configuracion;

/*
 * Genera el CSV de transferencias.
 * Recibe por la entrada estandar la ruta, el nombre y el numero de transferencias.
 * Devuelve 0 si termina bien, -1 si hay error aleatorio y -2 si falla al crear el archivo.
 */
public class SubApGenFT {

    public static void main(String[] args) {
        String ruta, nombre;
        int cantidad;
        File bloqueo = null;
        int codigo = 0;
        Configuracion config = new Configuracion();

        // datos se recibiran por app pricipal
        try {
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in, "UTF-8"));
            ruta = teclado.readLine();
            nombre = teclado.readLine();
            cantidad = Integer.parseInt(teclado.readLine());

            // Simula el tiempo que tarda en llegar el fichero.
            Thread.sleep(new Random().nextInt(5) * 1000 + 1000);

            // numero generado y si esta entre 31 y 100
            if (new Random().nextInt(100) + 1 <= 30) {
                System.out.println("Error al generar el fichero de transferencias");
                throw new Exception("ERROR_GENERACION");
            }

            // se crea un nuevo archivo ,si no existe mkdirs la crea
            File carpeta = new File(ruta);
            if (!carpeta.exists())
                carpeta.mkdirs();
            // añadimos referencias el csv y archivo bloqueo
            File archivo = new File(carpeta, nombre);
            bloqueo = new File(carpeta, config.getBloqueo());

            // se comprueba si existe previamente tranferencias
            if (archivo.exists()) {
                System.out.println("El fichero ya existe. No se va a sobrescribir.");
                throw new Exception("ERROR_ARCHIVO");
            }

            // Se crea bloqueo antes de empezar a escribir el CSV.
            if (!bloqueo.createNewFile()) {
                System.out.println("No se pudo crear el archivo de bloqueo");
                throw new Exception("ERROR_ARCHIVO");
            }

            // Generar transferencias
            // abrimos el archivo
            try (PrintWriter salida = new PrintWriter(new FileWriter(archivo))) {

                Random azar = new Random();
                for (int i = 0; i < cantidad; i++) {

                    // 1 o 2 random para el numero de cuenta
                    int primerDigito = azar.nextBoolean() ? 1 : 2;

                    // el resto de numeros de cuenta
                    int resto = 10000000 + azar.nextInt(90000000);

                    // numero de cuenta entero
                    String cuenta = primerDigito + String.valueOf(resto);

                    // valor aleatorio para el dinero de la cuenta
                    double importe = 1500 + (3000 - 1500) * azar.nextDouble();

                    // redondeo de decimales
                    importe = Math.round(importe * 100.0) / 100.0;

                    // escritura de los datos en el csv
                    salida.println(
                            cuenta + config.getDelimitador() + String.format(java.util.Locale.US, "%.2f", importe));
                    Thread.sleep(10);
                }

            }
            System.out.println("Fichero de transferencias generado correctamente");

        } catch (Exception e) {
            if ("ERROR_GENERACION".equals(e.getMessage())) {
                codigo = -1;
            } else {
                codigo = -2;
                System.out.println("Error al crear el fichero: " + e.getMessage());
            }
        } finally {
            // si existe el archivo de bloqueo se elimina
            if (bloqueo != null && bloqueo.exists())
                bloqueo.delete();
        }
        // si hay error se finaliza el programa con el codigo correspondiente
        if (codigo != 0)
            System.exit(codigo);

    }

}
