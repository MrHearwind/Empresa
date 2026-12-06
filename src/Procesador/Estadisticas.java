package Procesador;


/*
 * Guarda los datos de las transferencias procesadas por un hilo.
 * No recibe parametros al crearse. Sus metodos permiten sumar los resultados.
 */
public class Estadisticas {
private int procesadas;
    private int internas;
    private int externas;
    private int sinSaldo;
    private double importeProcesado;
    private double importePagado;

    // Añade una transferencia a las estadisticas del hilo con un valor //
   // que indica si se ha pagado  //
    public void anadir(Transferencia t, boolean pagada) {
        procesadas++;
        importeProcesado += t.getImporte();

        // si se ha pagado:
        // 1 sumamos el importe pagado 
        // 2 comprobamos si es interna 
        // 3 si no es interna ,contamos como externa
        if (pagada) {
            importePagado += t.getImporte();
            if (t.esInterna()) internas++;
            else externas++;
        } else {
            sinSaldo++;
        }
    }

    public int getProcesadas() { return procesadas; }
    public int getInternas() { return internas; }
    public int getExternas() { return externas; }
    public int getSinSaldo() { return sinSaldo; }
    public double getImporteProcesado() { return importeProcesado; }
    public double getImportePagado() { return importePagado; }
}
