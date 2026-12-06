package Procesador;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import Utilidades.Configuracion;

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

        //cargamos la confirguracion y creamos referencias para el CSV
         Configuracion config = new Configuracion();
        File archivo = new File(ruta, nombre);
        File bloqueo = new File(ruta, config.getBloqueo());

         try {
            System.out.println("Esperando a que llegue el fichero de transferencias...");
            // Espera mientras no exista el CSV o siga existiendo el archivo de bloqueo.
            // espera mientras no existe CSV o siga existiendo bloque
            while (!archivo.exists() || bloqueo.exists()) Thread.sleep(1000);
            System.out.println("Ya llegó el fichero de transferencias...");

            // Lista para guardar las tranferencias 
            List<Transferencia> lista = new ArrayList<>();
            try (BufferedReader entrada = new BufferedReader(new FileReader(archivo))) {
                String linea;
                //abrimos el CSV
                while ((linea = entrada.readLine()) != null) {

                    // separamos lienas utilizando el delimitador designado
                    String[] datos = linea.split(java.util.regex.Pattern.quote(config.getDelimitador()));

                    //se comprueba que tiene dos campos numero y cantidad (123334344343:243433)
                    if (datos.length != 2) throw new Exception("Formato incorrecto");
                    // si todo correcto se crea objeto trasnferecia y se guarda en la lista
                    lista.add(new Transferencia(datos[0], Double.parseDouble(datos[1])));
                }
            }
                // se cormprueba si el numero de transferencias del archivo coincida sino lanza error 
            if (lista.size() != cantidad) throw new Exception("El numero de transferencias no coincide");
            
            //se recorre las tranferencias y se comprueba caracteres de la cuenta y que empiece por 1 o 2 sino lanza error
            for (Transferencia t : lista) {
                if (t.getCuenta().length() != 9 || (!t.getCuenta().startsWith("1") && !t.getCuenta().startsWith("2")))
                    throw new Exception("Cuenta bancaria incorrecta");
            }

            System.out.println("Procesando el fichero de transferencias...");

            //calculo saldo inicial de la empresa * cantidad de tranferencias 
            double saldoInicial = (1500 + new Random().nextDouble() * 1200) * cantidad;
            //redondeo de saldo a dos decimales
            saldoInicial = Math.round(saldoInicial * 100.0) / 100.0;

            // gestor al que pasaremos las lista de transferencias, el saldo inicial , rutas interna o externa y sin saldo 
            GestorProcesamiento gestor = new GestorProcesamiento(lista, saldoInicial,
                    new File(ruta, config.getInternas()).getPath(),
                    new File(ruta, config.getExternas()).getPath(),
                    new File(ruta, config.getSinSaldo()).getPath());

            // lista de hilos para las cuentas   
            List<HiloTransferencia> trabajadores = new ArrayList<>();
            // indica el grupo de hilos que se van a crear 
            ExecutorService pool = Executors.newFixedThreadPool(numeroHilos);

             // se van haciendo los hilos con el for  
             //  1 se crea el hilo 
             //  2 lo pasamos al gestor
             //  3 lo guardamos en lista
             //  4 se envia a ejecucion     
            for (int i = 0; i < numeroHilos; i++) {
                HiloTransferencia hilo = new HiloTransferencia(gestor);
                trabajadores.add(hilo);
                pool.execute(hilo);
            }

            // decimos que no queremos añadir mas hilos 
            pool.shutdown();
            // esperamos a que terminen  todos los hilos , el tiempo esta puesto en dias
            pool.awaitTermination(1, TimeUnit.DAYS);
            // cuando ha terminado cerramos los archivos 
            gestor.cerrarArchivos();


            // estadisticas de conteo 
            int procesadas = 0, internas = 0, externas = 0, sinSaldo = 0;
            double importeProcesado = 0, importePagado = 0;

            // se recorren la lista de los hilos para sacar las estadisticas generales
            for (int i = 0; i < trabajadores.size(); i++) {

                // por cada hilo sacamos las estadisticas y las sumamos  y luego se imprime el resultado
                Estadisticas e = trabajadores.get(i).getEstadisticas();
                procesadas += e.getProcesadas();
                internas += e.getInternas();
                externas += e.getExternas();
                sinSaldo += e.getSinSaldo();
                importeProcesado += e.getImporteProcesado();
                importePagado += e.getImportePagado();
                System.out.println("\nResumen del hilo " + (i + 1));
                System.out.println("Transferencias procesadas: " + e.getProcesadas());
                System.out.println("Internas: " + e.getInternas() + " | Externas: " + e.getExternas());
                System.out.println("Sin saldo: " + e.getSinSaldo());
                System.out.println("Importe procesado: " + e.getImporteProcesado());
                System.out.println("Importe pagado: " + e.getImportePagado());
            }
            // y aqui se imprime la suma total de todos los hilos 
            System.out.println("\nResumen general:");
            System.out.println("Saldo inicial: " + saldoInicial);
            System.out.println("Transferencias procesadas: " + procesadas);
            System.out.println("Internas: " + internas);
            System.out.println("Externas: " + externas);
            System.out.println("Sin saldo: " + sinSaldo);
            System.out.println("Importe procesado: " + importeProcesado);
            System.out.println("Importe pagado: " + importePagado);
            System.out.println("Saldo final: " + gestor.getSaldo());
            System.out.println("Procesado el fichero de transferencias");
        } catch (Exception e) {
            System.out.println("Error al procesar el fichero: " + e.getMessage());
            System.exit(-1);
        }





    }


}
