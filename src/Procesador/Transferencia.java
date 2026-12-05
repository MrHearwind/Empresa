package Procesador;

/*
 * Representa una transferencia del fichero.
 * Recibe una cuenta bancaria y un importe. No produce salidas por pantalla.
 */
public class Transferencia {
    private String cuenta;
    private double importe;

    public Transferencia(String cuenta, double importe) {
        this.cuenta = cuenta;
        this.importe = importe;
    }

    /* Devuelve la cuenta bancaria. */
    public String getCuenta() {
        return cuenta;
    }

    /* Devuelve el importe de la transferencia. */
    public double getImporte() {
        return importe;
    }

    /* Devuelve true si la transferencia es interna (empieza por 1). */
    public boolean esInterna() {
        return cuenta.startsWith("1");
    }
}
