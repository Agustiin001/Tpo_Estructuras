package Sistema;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * Escribe el archivo .log del sistema: cada mensaje se agrega al final con la fecha y la hora.
 * Al crear el Registro el archivo se vacia, asi cada ejecucion del programa tiene su propio log.
 */
public class Registro {

    private String archivo;
    private DateTimeFormatter formato;

    public Registro(String archivo){
        this.archivo=archivo;
        this.formato=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        //el 'false' indica que se sobreescribe el archivo (lo deja vacio) en lugar de agregar al final
        try {
            //pasos del apunte: crear el canal (FileOutputStream), abrirlo (PrintWriter), escribir y cerrar
            PrintWriter salida=new PrintWriter(new FileOutputStream(this.archivo, false));
            salida.println("=== LOG DEL SISTEMA DE TRANSPORTE DE AGUA ===");
            salida.close();
        } catch (FileNotFoundException e) {
            System.out.println("No se pudo crear el archivo de log " + this.archivo + ": " + e.getMessage());
        }
    }

    public void registrar(String mensaje){
        //el 'true' indica que se agrega al final del archivo sin borrar lo anterior
        try {
            PrintWriter salida=new PrintWriter(new FileOutputStream(this.archivo, true));
            salida.println("[" + LocalDateTime.now().format(this.formato) + "] " + mensaje);
            salida.close();
        } catch (FileNotFoundException e) {
            System.out.println("No se pudo escribir en el log: " + e.getMessage());
        }
    }
}
