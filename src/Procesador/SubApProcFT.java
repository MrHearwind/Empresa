package Procesador;


/*
 * Espera el CSV, lo lee y reparte sus transferencias entre varios hilos.
 * Recibe: ruta, nombre, numero de transferencias y numero de hilos como argumentos.
 * Devuelve 0 si termina bien, -1 si encuentra un error.
 */
public class SubApProcFT {

    public static void main(String[] args) {

        //recibimos argumentos como ruta, nombre , cantidad e hilos
         if (args.length < 4) {
            System.out.println("Faltan argumentos para el procesador");
            System.exit(-1);
        }
        String ruta = args[0];
        String nombre = args[1];
        int cantidad = Integer.parseInt(args[2]);
        int numeroHilos = Integer.parseInt(args[3]);









    }


}
