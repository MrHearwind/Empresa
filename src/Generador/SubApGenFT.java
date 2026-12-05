package Generador;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Random;

import Utilidades.Configuracion;
/*
 * Genera el CSV de transferencias.
 * Recibe por la entrada estandar la ruta, el nombre y el numero de transferencias.
 * Devuelve 0 si termina bien, -1 si hay error aleatorio y -2 si falla al crear el archivo.
 */
public class SubApGenFT {

public static void main(String[] args) {
    String ruta,nombre;
    int cantidad;
    File bloqueo = null;
    int codigo = 0;
    Configuracion config = new Configuracion();


    //datos se recibiran por app pricipal
    try {
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in, "UTF-8"));
            ruta = teclado.readLine();
            nombre = teclado.readLine();
            cantidad = Integer.parseInt(teclado.readLine());

            // Simula el tiempo que tarda en llegar el fichero.
            Thread.sleep(new Random().nextInt(5) * 1000 + 1000);

            //numero generado y si esta entre 31 y 100
            if (new Random().nextInt(100) + 1 <= 30) {
                System.out.println("Error al generar el fichero de transferencias");
                throw new Exception("ERROR_GENERACION");
            }

            // se crea un nuevo archivo ,si no existe mkdirs la crea 
            File carpeta = new File(ruta);
            if (!carpeta.exists()) carpeta.mkdirs();
            // añadimos referencias  el csv y archivo bloqueo
            File archivo = new File(carpeta, nombre);
            bloqueo = new File(carpeta, config.getBloqueo());

            //se comprueba si existe previamente tranferencias
            if (archivo.exists()) {
                System.out.println("El fichero ya existe. No se va a sobrescribir.");
                throw new Exception("ERROR_ARCHIVO");
            }

            // Se crea bloqueo antes de empezar a escribir el CSV.
            if (!bloqueo.createNewFile()) {
                System.out.println("No se pudo crear el archivo de bloqueo");
                throw new Exception("ERROR_ARCHIVO");
            }


    }catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
        codigo = -1;
    } finally {
        System.exit(codigo);
    }


}

}
