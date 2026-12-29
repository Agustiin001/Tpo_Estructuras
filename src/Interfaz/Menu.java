package Interfaz;

import java.text.Normalizer;
import java.util.NoSuchElementException;
import java.util.Scanner;

import Dominio.Ciudad;
import Dominio.Tuberia;
import Estructuras.Lineales.Dinamicas.Lista;
import Sistema.TransporteAgua;

/*
 * Menu de consola. Solo se ocupa de pedir datos, llamar al sistema y mostrar resultados:
 * no hace calculos ni conoce el AVL, el grafo ni el HashMap.
 * Todas las lecturas se hacen con nextLine() para no dejar saltos de linea sin consumir.
 */
public class Menu {

    private TransporteAgua sistema;
    private Scanner scanner;

    public Menu(TransporteAgua sistema){
        this.sistema=sistema;
        this.scanner=new Scanner(System.in);
    }

    // ------------------------------------------------------------ BUCLE PRINCIPAL

    public void iniciar(){
        int opcion=-1;
        try {
            do {
                mostrarOpciones();
                opcion=leerEntero("\nIngrese una opcion: ", 0, 16);
                procesarOpcion(opcion);
            } while (opcion != 0);
        } catch (NoSuchElementException e) {
            //se cerro la entrada de datos (por ejemplo Ctrl+D): se termina como si se hubiera elegido salir
            System.out.println("\nEntrada cerrada.");
        }
        this.sistema.finalizar();   //el sistema deja en el log el estado final
        System.out.println("Sistema cerrado.");
    }

    private void mostrarOpciones(){
        System.out.println("\n=========================================");
        System.out.println("      TRANSPORTE DE AGUA - MENU");
        System.out.println("=========================================");
        System.out.println("-- Ciudades --");
        System.out.println(" 1) Alta de ciudad");
        System.out.println(" 2) Baja de ciudad");
        System.out.println(" 3) Modificacion de ciudad");
        System.out.println("-- Tuberias --");
        System.out.println(" 4) Alta de tuberia");
        System.out.println(" 5) Baja de tuberia");
        System.out.println(" 6) Modificacion de tuberia");
        System.out.println("-- Habitantes --");
        System.out.println(" 7) Cargar habitantes de una ciudad");
        System.out.println("-- Consultas sobre ciudades --");
        System.out.println(" 8) Habitantes y volumen de agua de una ciudad");
        System.out.println(" 9) Ciudades por rango de nombre y de volumen");
        System.out.println("-- Consultas sobre transporte de agua --");
        System.out.println("10) Camino de caudal pleno minimo");
        System.out.println("11) Camino con menos ciudades (recorrido en profundidad)");
        System.out.println("12) (*) Camino de menor peso evitando una ciudad");
        System.out.println("13) (*) Todos los caminos y los que transportan agua");
        System.out.println("-- Reportes --");
        System.out.println("14) Ranking de consumo anual");
        System.out.println("15) Mostrar sistema");
        System.out.println("16) Cargar datos desde archivos");
        System.out.println(" 0) Salir");
    }

    private void procesarOpcion(int opcion){
        switch (opcion) {
            case 1: altaCiudad(); break;
            case 2: bajaCiudad(); break;
            case 3: modificarCiudad(); break;
            case 4: altaTuberia(); break;
            case 5: bajaTuberia(); break;
            case 6: modificarTuberia(); break;
            case 7: cargarHabitantes(); break;
            case 8: consultarCiudad(); break;
            case 9: consultarRango(); break;
            case 10: consultarCaudalPlenoMinimo(); break;
            case 11: consultarMenosCiudades(); break;
            case 12: consultarEvitando(); break;
            case 13: consultarTodosLosCaminos(); break;
            case 14: mostrarRanking(); break;
            case 15: System.out.println("\n" + this.sistema.mostrarSistema()); break;
            case 16: cargarArchivos(); break;
            case 0: break;
        }
    }

    // ------------------------------------------------------------------ CIUDADES

    private void altaCiudad(){
        System.out.println("\n--- ALTA DE CIUDAD ---");
        String nombre=leerNombre("Nombre: ");
        String nomenclatura=leerTexto("Nomenclatura (formato CI1234, numero entre 3000 y 4000): ").toUpperCase();
        while (!Ciudad.nomenclaturaValida(nomenclatura)) {
            System.out.println("-> Nomenclatura invalida.");
            nomenclatura=leerTexto("Nomenclatura (formato CI1234, numero entre 3000 y 4000): ").toUpperCase();
        }
        double superficie=leerDoublePositivo("Superficie (m2): ");
        double consumo=leerDoublePositivo("Consumo promedio (m3 por persona por dia): ");

        if (nombre.isEmpty()) {
            System.out.println("-> El nombre no puede estar vacio.");
        }else if (this.sistema.altaCiudad(nombre, nomenclatura, superficie, consumo)) {
            System.out.println("-> Se agrego la ciudad " + nombre + ".");
        }else{
            System.out.println("-> No se pudo agregar: ya existe una ciudad con ese nombre o esa nomenclatura.");
        }
    }

    private void bajaCiudad(){
        System.out.println("\n--- BAJA DE CIUDAD ---");
        String nombre=leerNombre("Nombre de la ciudad: ");
        if (this.sistema.bajaCiudad(nombre)) {
            System.out.println("-> Se elimino la ciudad " + nombre + " junto con sus tuberias.");
        }else{
            System.out.println("-> La ciudad no existe.");
        }
    }

    private void modificarCiudad(){
        System.out.println("\n--- MODIFICACION DE CIUDAD ---");
        String nombre=leerNombre("Nombre de la ciudad: ");
        Ciudad ciudad=this.sistema.obtenerCiudad(nombre);
        if (ciudad == null) {
            System.out.println("-> La ciudad no existe.");
        }else{
            System.out.println("Datos actuales: " + ciudad.detalle());
            System.out.println("(el nombre y la nomenclatura no se pueden modificar)");
            double superficie=leerDoublePositivo("Nueva superficie (m2): ");
            double consumo=leerDoublePositivo("Nuevo consumo promedio (m3 por persona por dia): ");
            if (this.sistema.modificarCiudad(nombre, superficie, consumo)) {
                System.out.println("-> Ciudad modificada.");
            }else{
                System.out.println("-> No se pudo modificar la ciudad.");
            }
        }
    }

    // ----------------------------------------------------------------- TUBERIAS

    private void altaTuberia(){
        System.out.println("\n--- ALTA DE TUBERIA ---");
        String origen=leerNombre("Ciudad de origen: ");
        String destino=leerNombre("Ciudad de destino: ");
        if (this.sistema.obtenerCiudad(origen) == null || this.sistema.obtenerCiudad(destino) == null) {
            System.out.println("-> Alguna de las ciudades no existe.");
        }else if (origen.equals(destino)) {
            System.out.println("-> El origen y el destino deben ser distintos.");
        }else if (this.sistema.obtenerTuberia(origen, destino) != null) {
            System.out.println("-> Ya existe una tuberia de " + origen + " a " + destino + ".");
        }else{
            double caudalMin=leerDoubleNoNegativo("Caudal minimo (m3/h): ");
            double caudalMax=leerDoubleNoNegativo("Caudal maximo (m3/h): ");
            while (caudalMax < caudalMin) {
                System.out.println("-> El caudal maximo no puede ser menor al minimo.");
                caudalMax=leerDoubleNoNegativo("Caudal maximo (m3/h): ");
            }
            double diametro=leerDoublePositivo("Diametro (mm): ");
            Tuberia.Estado estado=leerEstado("Estado");
            if (this.sistema.altaTuberia(origen, destino, caudalMin, caudalMax, diametro, estado)) {
                System.out.println("-> Se agrego la tuberia de " + origen + " a " + destino + ".");
            }else{
                System.out.println("-> No se pudo agregar la tuberia.");
            }
        }
    }

    private void bajaTuberia(){
        System.out.println("\n--- BAJA DE TUBERIA ---");
        String origen=leerNombre("Ciudad de origen: ");
        String destino=leerNombre("Ciudad de destino: ");
        if (this.sistema.bajaTuberia(origen, destino)) {
            System.out.println("-> Se elimino la tuberia de " + origen + " a " + destino + ".");
        }else{
            System.out.println("-> No existe esa tuberia.");
        }
    }

    private void modificarTuberia(){
        System.out.println("\n--- MODIFICACION DE TUBERIA ---");
        String origen=leerNombre("Ciudad de origen: ");
        String destino=leerNombre("Ciudad de destino: ");
        Tuberia tuberia=this.sistema.obtenerTuberia(origen, destino);
        if (tuberia == null) {
            System.out.println("-> No existe esa tuberia.");
        }else{
            System.out.println("Datos actuales: " + tuberia);
            System.out.println("(presione Enter para dejar un dato sin cambios)");
            double caudalMin=leerDoubleOpcional("Caudal minimo (m3/h)", tuberia.getCaudalMin());
            double caudalMax=leerDoubleOpcional("Caudal maximo (m3/h)", tuberia.getCaudalMax());
            while (caudalMin < 0 || caudalMax < caudalMin) {
                System.out.println("-> Se requiere 0 <= minimo <= maximo. Vuelva a ingresar los caudales.");
                caudalMin=leerDoubleOpcional("Caudal minimo (m3/h)", tuberia.getCaudalMin());
                caudalMax=leerDoubleOpcional("Caudal maximo (m3/h)", tuberia.getCaudalMax());
            }
            double diametro=leerDoubleOpcional("Diametro (mm)", tuberia.getDiametro());
            while (diametro <= 0) {
                System.out.println("-> El diametro debe ser mayor a 0.");
                diametro=leerDoubleOpcional("Diametro (mm)", tuberia.getDiametro());
            }
            Tuberia.Estado estado=leerEstadoOpcional("Estado", tuberia.getEstado());
            if (this.sistema.modificarTuberia(origen, destino, caudalMin, caudalMax, diametro, estado)) {
                System.out.println("-> Tuberia modificada.");
            }else{
                System.out.println("-> No se pudo modificar la tuberia.");
            }
        }
    }

    // --------------------------------------------------------------- HABITANTES

    private void cargarHabitantes(){
        System.out.println("\n--- CARGA DE HABITANTES ---");
        String nombre=leerNombre("Nombre de la ciudad: ");
        if (this.sistema.obtenerCiudad(nombre) == null) {
            System.out.println("-> La ciudad no existe.");
        }else{
            int anio=leerAnio();
            System.out.println("Ingrese los habitantes de " + nombre + " para cada mes de " + anio + ":");
            int cargados=0;
            for (int mes=1; mes<=Ciudad.CANT_MESES; mes++) {
                int cantidad=leerEntero("  Mes " + mes + ": ", 0, Integer.MAX_VALUE);
                if (this.sistema.cargarHabitantes(nombre, anio, mes, cantidad)) {
                    cargados++;
                }
            }
            System.out.println("-> Se cargaron " + cargados + " meses del anio " + anio + ".");
        }
    }

    // ----------------------------------------------------- CONSULTAS DE CIUDADES

    private void consultarCiudad(){
        System.out.println("\n--- HABITANTES Y VOLUMEN DE AGUA ---");
        String nombre=leerNombre("Nombre de la ciudad: ");
        Ciudad ciudad=this.sistema.obtenerCiudad(nombre);
        if (ciudad == null) {
            System.out.println("-> La ciudad no existe.");
        }else{
            int anio=leerAnio();
            int mes=leerEntero("Mes (1 a 12): ", 1, Ciudad.CANT_MESES);
            System.out.println("\n" + ciudad + " en " + mes + "/" + anio + ":");
            System.out.println("- Habitantes: " + ciudad.getHabitantes(anio, mes));
            System.out.println("- Volumen de agua distribuido: " + formatear(ciudad.volumenAgua(anio, mes)) + " m3");
        }
    }

    private void consultarRango(){
        System.out.println("\n--- CIUDADES POR RANGO DE NOMBRE Y VOLUMEN ---");
        String minNomb=leerNombre("Nombre minimo (minNomb): ");
        String maxNomb=leerNombre("Nombre maximo (maxNomb): ");
        int anio=leerAnio();
        int mes=leerEntero("Mes (1 a 12): ", 1, Ciudad.CANT_MESES);
        double minVol=leerDoubleNoNegativo("Volumen minimo (minVol, m3): ");
        double maxVol=leerDoubleNoNegativo("Volumen maximo (maxVol, m3): ");
        if (minNomb.compareTo(maxNomb) > 0 || minVol > maxVol) {
            System.out.println("-> Los rangos son invalidos: el minimo no puede ser mayor al maximo.");
        }else{
            Lista ciudades=this.sistema.ciudadesEnRango(minNomb, maxNomb, anio, mes, minVol, maxVol);
            if (ciudades.esVacia()) {
                System.out.println("-> Ninguna ciudad cumple con los criterios.");
            }else{
                System.out.println("\nCiudades que cumplen en " + mes + "/" + anio + ":");
                for (int i=1; i<=ciudades.longitud(); i++) {
                    Ciudad c=(Ciudad) ciudades.recuperar(i);
                    System.out.println("- " + c + ": " + formatear(c.volumenAgua(anio, mes)) + " m3");
                }
            }
        }
    }

    // ----------------------------------------------------- CONSULTAS DE TRANSPORTE

    private void consultarCaudalPlenoMinimo(){
        System.out.println("\n--- CAMINO DE CAUDAL PLENO MINIMO ---");
        String origen=leerNombre("Ciudad A (origen): ");
        String destino=leerNombre("Ciudad B (destino): ");
        if (ciudadesValidas(origen, destino)) {
            mostrarCamino(this.sistema.caminoCaudalPlenoMinimo(origen, destino));
        }
    }

    private void consultarMenosCiudades(){
        System.out.println("\n--- CAMINO CON MENOS CIUDADES ---");
        String origen=leerNombre("Ciudad A (origen): ");
        String destino=leerNombre("Ciudad B (destino): ");
        if (ciudadesValidas(origen, destino)) {
            mostrarCamino(this.sistema.caminoMenosCiudades(origen, destino));
        }
    }

    private void consultarEvitando(){
        System.out.println("\n--- CAMINO DE MENOR PESO EVITANDO UNA CIUDAD ---");
        String origen=leerNombre("Ciudad A (origen): ");
        String destino=leerNombre("Ciudad B (destino): ");
        String evitada=leerNombre("Ciudad C (a evitar): ");
        if (ciudadesValidas(origen, destino) && ciudadesValidas(evitada, evitada)) {
            mostrarCamino(this.sistema.caminoMenorPesoEvitando(origen, destino, evitada));
        }
    }

    private void consultarTodosLosCaminos(){
        System.out.println("\n--- TODOS LOS CAMINOS ---");
        String origen=leerNombre("Ciudad A (origen): ");
        String destino=leerNombre("Ciudad B (destino): ");
        if (ciudadesValidas(origen, destino)) {
            Lista caminos=this.sistema.todosLosCaminos(origen, destino);
            if (caminos.esVacia()) {
                System.out.println("-> No hay ningun camino de " + origen + " a " + destino + ".");
            }else{
                System.out.println("\nCaminos posibles (" + caminos.longitud() + "):");
                int activos=0;
                for (int i=1; i<=caminos.longitud(); i++) {
                    Lista camino=(Lista) caminos.recuperar(i);
                    System.out.println(i + ") " + formatearCamino(camino) + "  [estado: "
                            + this.sistema.estadoCamino(camino) + "]");
                    if (this.sistema.estadoCamino(camino) == Tuberia.Estado.ACTIVO) {
                        activos++;
                    }
                }
                System.out.println("\nCaminos por los que se puede transportar agua (todas sus tuberias activas): " + activos);
                for (int i=1; i<=caminos.longitud(); i++) {
                    Lista camino=(Lista) caminos.recuperar(i);
                    if (this.sistema.estadoCamino(camino) == Tuberia.Estado.ACTIVO) {
                        System.out.println("- " + formatearCamino(camino) + "  [caudal pleno: "
                                + formatear(this.sistema.caudalPleno(camino)) + " m3/h]");
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ REPORTES

    private void mostrarRanking(){
        System.out.println("\n--- RANKING DE CONSUMO ANUAL ---");
        int anio=leerAnio();
        Lista ranking=this.sistema.ranking(anio);
        if (ranking.esVacia()) {
            System.out.println("-> No hay ciudades cargadas.");
        }else{
            System.out.println("\nConsumo de agua en " + anio + " (de mayor a menor):");
            for (int i=1; i<=ranking.longitud(); i++) {
                Ciudad c=(Ciudad) ranking.recuperar(i);
                System.out.println(i + ". " + c + ": " + formatear(c.consumoAnual(anio)) + " m3");
            }
        }
    }

    private void cargarArchivos(){
        System.out.println("\n--- CARGA DE DATOS DESDE ARCHIVOS ---");
        String rutaCiudades=leerTexto("Archivo de ciudades [ciudades.txt]: ");
        if (rutaCiudades.isEmpty()) {
            rutaCiudades="ciudades.txt";
        }
        String rutaTuberias=leerTexto("Archivo de tuberias [tuberias.txt]: ");
        if (rutaTuberias.isEmpty()) {
            rutaTuberias="tuberias.txt";
        }
        Lista mensajes=this.sistema.cargarDatos(rutaCiudades, rutaTuberias);
        for (int i=1; i<=mensajes.longitud(); i++) {
            System.out.println(mensajes.recuperar(i));
        }
    }

    // ------------------------------------------------------- AUXILIARES DE SALIDA

    private boolean ciudadesValidas(String a, String b){
        boolean validas=true;
        if (this.sistema.obtenerCiudad(a) == null) {
            System.out.println("-> La ciudad " + a + " no existe.");
            validas=false;
        }else if (this.sistema.obtenerCiudad(b) == null) {
            System.out.println("-> La ciudad " + b + " no existe.");
            validas=false;
        }
        return validas;
    }

    //muestra un camino con su caudal pleno y su estado, o avisa que no hay camino
    private void mostrarCamino(Lista camino){
        if (camino.esVacia()) {
            System.out.println("-> No hay camino que cumpla la condicion.");
        }else{
            System.out.println("\nCamino: " + formatearCamino(camino));
            System.out.println("Caudal pleno: " + formatear(this.sistema.caudalPleno(camino)) + " m3/h");
            System.out.println("Estado del camino: " + this.sistema.estadoCamino(camino));
        }
    }

    private String formatearCamino(Lista camino){
        String texto="";
        int cant=camino.longitud();
        for (int i=1; i<=cant; i++) {
            texto=texto + camino.recuperar(i);
            if (i < cant) {
                texto=texto + " -> ";
            }
        }
        return texto;
    }

    private String formatear(double valor){
        return String.format("%.2f", valor);
    }

    // ------------------------------------------------------- AUXILIARES DE ENTRADA

    private String leerTexto(String mensaje){
        System.out.print(mensaje);
        return this.scanner.nextLine().trim();
    }

    //lee un nombre de ciudad y lo deja en mayusculas y sin tildes (asi se guardan en el sistema)
    private String leerNombre(String mensaje){
        return normalizar(leerTexto(mensaje));
    }

    private String normalizar(String texto){
        String sinTildes=Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.toUpperCase().trim();
    }

    //repite la pregunta hasta que se ingrese un entero entre min y max (inclusive)
    private int leerEntero(String mensaje, int min, int max){
        int valor=0;
        boolean valido=false;
        while (!valido) {
            String texto=leerTexto(mensaje);
            try {
                valor=Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    valido=true;
                }else{
                    System.out.println("-> El valor debe estar entre " + min + " y " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("-> Debe ingresar un numero entero.");
            }
        }
        return valor;
    }

    private int leerAnio(){
        int primero=Ciudad.ANIO_INICIAL;
        int ultimo=Ciudad.ANIO_INICIAL + Ciudad.CANT_ANIOS - 1;
        return leerEntero("Anio (" + primero + " a " + ultimo + "): ", primero, ultimo);
    }

    private double leerDouble(String mensaje){
        double valor=0;
        boolean valido=false;
        while (!valido) {
            String texto=leerTexto(mensaje).replace(',', '.');
            try {
                valor=Double.parseDouble(texto);
                valido=true;
            } catch (NumberFormatException e) {
                System.out.println("-> Debe ingresar un numero.");
            }
        }
        return valor;
    }

    private double leerDoublePositivo(String mensaje){
        double valor=leerDouble(mensaje);
        while (valor <= 0) {
            System.out.println("-> El valor debe ser mayor a 0.");
            valor=leerDouble(mensaje);
        }
        return valor;
    }

    private double leerDoubleNoNegativo(String mensaje){
        double valor=leerDouble(mensaje);
        while (valor < 0) {
            System.out.println("-> El valor no puede ser negativo.");
            valor=leerDouble(mensaje);
        }
        return valor;
    }

    //muestra el valor actual y lo conserva si se presiona Enter sin escribir nada
    private double leerDoubleOpcional(String mensaje, double actual){
        double valor=actual;
        boolean valido=false;
        while (!valido) {
            String texto=leerTexto(mensaje + " [" + actual + "]: ").replace(',', '.');
            if (texto.isEmpty()) {
                valido=true;
            }else{
                try {
                    valor=Double.parseDouble(texto);
                    valido=true;
                } catch (NumberFormatException e) {
                    System.out.println("-> Debe ingresar un numero.");
                }
            }
        }
        return valor;
    }

    private Tuberia.Estado leerEstado(String mensaje){
        Tuberia.Estado estado=null;
        while (estado == null) {
            estado=Tuberia.Estado.desdeTexto(leerTexto(mensaje + " (ACTIVO, EN REPARACION, EN DISENIO, INACTIVO): "));
            if (estado == null) {
                System.out.println("-> Estado invalido.");
            }
        }
        return estado;
    }

    private Tuberia.Estado leerEstadoOpcional(String mensaje, Tuberia.Estado actual){
        Tuberia.Estado estado=null;
        while (estado == null) {
            String texto=leerTexto(mensaje + " [" + actual + "] (ACTIVO, EN REPARACION, EN DISENIO, INACTIVO): ");
            if (texto.isEmpty()) {
                estado=actual;
            }else{
                estado=Tuberia.Estado.desdeTexto(texto);
                if (estado == null) {
                    System.out.println("-> Estado invalido.");
                }
            }
        }
        return estado;
    }
}