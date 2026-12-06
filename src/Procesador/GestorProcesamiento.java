package Procesador;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/*
 * Comparte la lista de transferencias, el saldo y los archivos entre los hilos.
 * Recibe la lista, el saldo inicial y los nombres de los tres archivos de salida.
 */
public class GestorProcesamiento {
private List<Transferencia> lista;
    private int posicion = 0;
    private double saldo;
    private PrintWriter internas;
    private PrintWriter externas;
    private PrintWriter sinSaldo;

    public GestorProcesamiento(List<Transferencia> lista, double saldoInicial,
            String archivoInternas, String archivoExternas, String archivoSinSaldo) throws IOException {
        this.lista = lista;
        this.saldo = saldoInicial;
        internas = new PrintWriter(new FileWriter(archivoInternas));
        externas = new PrintWriter(new FileWriter(archivoExternas));
        sinSaldo = new PrintWriter(new FileWriter(archivoSinSaldo));
    }

    // Entrega la siguiente transferencia. synchronized evita que dos hilos cojan la misma//
    public synchronized Transferencia siguiente() {
        if (posicion >= lista.size()) return null;
        Transferencia t = lista.get(posicion);
        posicion++;
        return t;
    }

    //Comprueba el saldo y escribe la transferencia en el archivo que corresponda y devuelve si se pago o no //
    public synchronized boolean pagar(Transferencia t) {
        if (saldo < t.getImporte()) {
            sinSaldo.println(t.getCuenta() + ";" + t.getImporte());
            return false;
        }

        saldo -= t.getImporte();
        if (t.esInterna()) internas.println(t.getCuenta() + ";" + t.getImporte());
        else externas.println(t.getCuenta() + ";" + t.getImporte());
        return true;
    }

    // Devuelve el saldo que queda //
    public synchronized double getSaldo() { return saldo; }

    // Cierra los tres archivos cuando ya han terminado todos los hilos //
    public void cerrarArchivos() {
        internas.close();
        externas.close();
        sinSaldo.close();
    }
}
