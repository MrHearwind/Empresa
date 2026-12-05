package Utilidades;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/*
 * Lee los nombres de los ficheros y el delimitador desde transferencias.properties.
 * No recibe parametros. Si no encuentra el archivo, utiliza los nombres por defecto.
 */
public class Configuracion {
    private Properties propiedades = new Properties();


    public Configuracion(){
        try {
            // se crar un archivo que almacenepropierties
            FileInputStream entrada = new FileInputStream(Constantes.ARCHIVO_PROPIEDADES);
           
           // abrimos y cargamos el arhivo de guardado en constantes
            propiedades.load(entrada);
            entrada.close();
        } catch (IOException e) {
            System.out.println("No se ha encontrado el archivo propiedades");
        }
    }

        // devuelve el archivo interno
    public  String getInternas(){
        return propiedades.getProperty("internas",Constantes.INTERNAS_DEFECTO);
    }
    //Devuelve el nombre del archivo externo. 
    public String getExternas() {
        return propiedades.getProperty("externas", Constantes.EXTERNAS_DEFECTO);
    }

    // Devuelve el nombre del archivo de transferencias sin saldo. //
    public String getSinSaldo() {
        return propiedades.getProperty("sinSaldo", Constantes.SIN_SALDO_DEFECTO);
    }

    //Devuelve el nombre del archivo de bloqueo. //
    public String getBloqueo() {
        return propiedades.getProperty("bloqueo", Constantes.BLOQUEO_DEFECTO);
    }

    // Devuelve el delimitador que se usará en el CSV. //
    public String getDelimitador() {
        return propiedades.getProperty("delimitador", Constantes.DELIMITADOR_DEFECTO);
    }











}
