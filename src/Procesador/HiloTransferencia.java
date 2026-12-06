package Procesador;

/*
 * Es un hilo que procesa transferencias de la lista compartida.
 * Recibe el gestor y guarda sus propias estadisticas. No devuelve ningun valor.
 */
public class HiloTransferencia implements Runnable {
 private GestorProcesamiento gestor;
    private Estadisticas estadisticas = new Estadisticas();

    public HiloTransferencia(GestorProcesamiento gestor) {
        this.gestor = gestor;
    }

    // Va cogiendo transferencias hasta que no quedan mas. //
    @Override
    public void run() {
        Transferencia t;
        while ((t = gestor.siguiente()) != null) {
            try {
                // Las transferencias internas tardan un segundo por las validaciones del banco.
               // simula validaciones de banco 
                if (t.esInterna()) Thread.sleep(1000);

                // pagamos la transferencia mediante GestorTrasnferencias
                boolean pagada = gestor.pagar(t);
                estadisticas.anadir(t, pagada);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /* Devuelve las estadisticas de este hilo. */
    public Estadisticas getEstadisticas() {
        return estadisticas;
    }
}
