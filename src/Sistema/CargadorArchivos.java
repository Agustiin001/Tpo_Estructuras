package Sistema;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

import Dominio.Tuberia;
import Estructuras.Lineales.Dinamicas.Lista;

/*
 * Carga por lote de ciudades, habitantes y tuberias desde archivos de texto.
 * Los campos se separan con ';'. Las lineas vacias y las que empiezan con '#' se ignoran.
 * Una linea con errores se informa (con su numero) y se sigue con las demas.
 *
 * Archivo de ciudades:
 *     C;nombre;nomenclatura;superficie;consumoPromedio
 *     H;nombre;anio;mes1;mes2;...;mes12          (habitantes de cada mes de ese anio)
 * Archivo de tuberias:
 *     T;ciudadOrigen;ciudadDestino;caudalMin;caudalMax;diametro;estado
 *
 * Todas las altas se hacen a traves del sistema, asi que se cumplen las mismas validaciones
 * y se mantienen sincronizadas las estructuras.
 */
public class CargadorArchivos {

    public static Lista cargar(TransporteAgua sistema, String rutaCiudades, String rutaTuberias){
        Lista mensajes=new Lista();
        procesarArchivo(sistema, rutaCiudades, mensajes);
        procesarArchivo(sistema, rutaTuberias, mensajes);
        return mensajes;
    }

    private static void agregar(Lista mensajes, String texto){
        mensajes.insertar(texto, mensajes.longitud() + 1);
    }

    private static void procesarArchivo(TransporteAgua sistema, String ruta, Lista mensajes){
        int correctas=0;
        int conError=0;
        try {
            //pasos del apunte: crear el canal (BufferedReader), abrirlo (FileInputStream), leer y cerrar
            //se usa InputStreamReader con UTF-8 para que las tildes se lean bien
            BufferedReader lector=new BufferedReader(new InputStreamReader(new FileInputStream(ruta), "UTF-8"));
            String linea=lector.readLine();
            int numero=1;
            while (linea != null) {
                linea=linea.trim();
                if (!linea.isEmpty() && !linea.startsWith("#")) {
                    String error=procesarLinea(sistema, linea);
                    if (error == null) {
                        correctas++;
                    }else{
                        conError++;
                        agregar(mensajes, "  " + ruta + ", linea " + numero + ": " + error);
                    }
                }
                linea=lector.readLine();
                numero++;
            }
            lector.close();
            agregar(mensajes, "Archivo " + ruta + ": " + correctas + " lineas cargadas, " + conError + " con error.");
        } catch (IOException e) {
            agregar(mensajes, "No se pudo leer el archivo " + ruta + ": " + e.getMessage());
        }
    }

    //procesa una linea y devuelve null si salio bien, o el texto del error
    private static String procesarLinea(TransporteAgua sistema, String linea){
        String error=null;
        String[] campos=linea.split(";", -1);
        for (int i=0; i<campos.length; i++) {
            campos[i]=campos[i].trim();
        }
        try {
            if (campos[0].equalsIgnoreCase("C")) {
                error=cargarCiudad(sistema, campos);
            }else if (campos[0].equalsIgnoreCase("H")) {
                error=cargarHabitantes(sistema, campos);
            }else if (campos[0].equalsIgnoreCase("T")) {
                error=cargarTuberia(sistema, campos);
            }else{
                error="tipo de linea desconocido (se esperaba C, H o T)";
            }
        } catch (NumberFormatException e) {
            error="hay un numero mal escrito";
        }
        return error;
    }

    private static String cargarCiudad(TransporteAgua sistema, String[] campos){
        String error=null;
        if (campos.length != 5) {
            error="una ciudad necesita 5 campos: C;nombre;nomenclatura;superficie;consumo";
        }else if (!sistema.altaCiudad(campos[1], campos[2].toUpperCase(), numero(campos[3]), numero(campos[4]))) {
            error="no se pudo agregar la ciudad " + campos[1] + " (datos invalidos, nombre o nomenclatura repetidos)";
        }
        return error;
    }

    private static String cargarHabitantes(TransporteAgua sistema, String[] campos){
        String error=null;
        if (campos.length != 15) {
            error="los habitantes necesitan 15 campos: H;nombre;anio;mes1;...;mes12";
        }else{
            int anio=Integer.parseInt(campos[2]);
            int mes=1;
            while (error == null && mes <= 12) {
                if (!sistema.cargarHabitantes(campos[1], anio, mes, Integer.parseInt(campos[2 + mes]))) {
                    error="no se pudieron cargar los habitantes de " + campos[1] + " (ciudad inexistente, anio fuera de rango o cantidad negativa)";
                }
                mes++;
            }
        }
        return error;
    }

    private static String cargarTuberia(TransporteAgua sistema, String[] campos){
        String error=null;
        if (campos.length != 7) {
            error="una tuberia necesita 7 campos: T;origen;destino;caudalMin;caudalMax;diametro;estado";
        }else{
            Tuberia.Estado estado=Tuberia.Estado.desdeTexto(campos[6]);
            if (estado == null) {
                error="estado invalido: " + campos[6];
            }else if (!sistema.altaTuberia(campos[1], campos[2], numero(campos[3]), numero(campos[4]), numero(campos[5]), estado)) {
                error="no se pudo agregar la tuberia " + campos[1] + " -> " + campos[2]
                        + " (ciudades inexistentes, datos invalidos o tuberia repetida)";
            }
        }
        return error;
    }

    //convierte texto a numero aceptando coma o punto decimal
    private static double numero(String texto){
        return Double.parseDouble(texto.replace(',', '.'));
    }
}
