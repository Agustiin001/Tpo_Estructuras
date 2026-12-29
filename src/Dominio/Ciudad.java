package Dominio;

import java.time.YearMonth;

public class Ciudad implements Comparable<Ciudad> {

    // Periodo que cubren las estadisticas: los ultimos 10 anios (de ANIO_INICIAL a ANIO_INICIAL + 9)
    public static final int ANIO_INICIAL = 2015;
    public static final int CANT_ANIOS = 10;
    public static final int CANT_MESES = 12;

    private String nombre;          //clave del AVL: no se modifica (cambiarlo seria dar de baja y de alta)
    private String nomenclatura;    //formato CI1234, no se modifica
    private double superficie;      //metros cuadrados
    private double consumoPromedio; //metros cubicos por persona por dia

    // Estadisticas mensuales: fila = anio - ANIO_INICIAL, columna = mes - 1
    private int[][] habitantes;
    private double[][] aprovisionamiento; //metros cubicos de agua que realmente llegaron a la ciudad

    // Constructor completo. Lanza IllegalArgumentException si algun dato no es valido
    public Ciudad(String nombre, String nomenclatura, double superficie, double consumoPromedio){
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        if (!nomenclaturaValida(nomenclatura)) {
            throw new IllegalArgumentException("Nomenclatura invalida (formato CI1234, numero entre 3000 y 4000): " + nomenclatura);
        }
        if (superficie <= 0) {
            throw new IllegalArgumentException("La superficie debe ser mayor a 0");
        }
        if (consumoPromedio <= 0) {
            throw new IllegalArgumentException("El consumo promedio debe ser mayor a 0");
        }
        this.nombre=nombre.trim();
        this.nomenclatura=nomenclatura;
        this.superficie=superficie;
        this.consumoPromedio=consumoPromedio;
        this.habitantes=new int[CANT_ANIOS][CANT_MESES];
        this.aprovisionamiento=new double[CANT_ANIOS][CANT_MESES];
    }

    // Constructor "de busqueda": solo con el nombre, sirve para buscar en el AVL con obtener(new Ciudad("NEUFUEN"))
    public Ciudad(String nombre){
        this.nombre=nombre;
    }

    // Formato CI1234: dos letras mayusculas y un numero de 4 cifras entre 3000 y 4000
    public static boolean nomenclaturaValida(String nomenclatura){
        boolean valida=false;
        if (nomenclatura != null && nomenclatura.matches("[A-Z]{2}[0-9]{4}")) {
            int numero=Integer.parseInt(nomenclatura.substring(2));
            valida=numero >= 3000 && numero <= 4000;
        }
        return valida;
    }

    public static boolean fechaValida(int anio, int mes){
        return anio >= ANIO_INICIAL && anio < ANIO_INICIAL + CANT_ANIOS && mes >= 1 && mes <= CANT_MESES;
    }

    // ------------------------------------------------------------ HABITANTES

    public boolean setHabitantes(int anio, int mes, int cantidad){
        boolean exito=false;
        if (fechaValida(anio, mes) && cantidad >= 0) {
            this.habitantes[anio - ANIO_INICIAL][mes - 1]=cantidad;
            exito=true;
        }
        return exito;
    }

    // Devuelve -1 si el anio o el mes no son validos
    public int getHabitantes(int anio, int mes){
        int cantidad=-1;
        if (fechaValida(anio, mes)) {
            cantidad=this.habitantes[anio - ANIO_INICIAL][mes - 1];
        }
        return cantidad;
    }

    // ------------------------------------------------------- APROVISIONAMIENTO

    public boolean setAprovisionamiento(int anio, int mes, double metrosCubicos){
        boolean exito=false;
        if (fechaValida(anio, mes) && metrosCubicos >= 0) {
            this.aprovisionamiento[anio - ANIO_INICIAL][mes - 1]=metrosCubicos;
            exito=true;
        }
        return exito;
    }

    // Devuelve -1 si el anio o el mes no son validos
    public double getAprovisionamiento(int anio, int mes){
        double metrosCubicos=-1;
        if (fechaValida(anio, mes)) {
            metrosCubicos=this.aprovisionamiento[anio - ANIO_INICIAL][mes - 1];
        }
        return metrosCubicos;
    }

    public void aprovisionar(double caudalPorHora) {
        for (int a = 0; a < CANT_ANIOS; a++) {
            for (int m = 1; m <= CANT_MESES; m++) {
                int anio = ANIO_INICIAL + a;
                int dias = YearMonth.of(anio, m).lengthOfMonth();
                double transportable = caudalPorHora * 24 * dias;
                double demanda = this.volumenAgua(anio, m);
                this.aprovisionamiento[a][m - 1] = Math.min(transportable, demanda);
            }
        }
    }
    // ----------------------------------------------------------------- CONSUMO

    // Volumen de agua (m3) que consume la ciudad en un mes: habitantes x consumo por persona por dia x dias del mes
    // Devuelve -1 si el anio o el mes no son validos
    public double volumenAgua(int anio, int mes){
        double volumen=-1;
        if (fechaValida(anio, mes)) {
            int dias=YearMonth.of(anio, mes).lengthOfMonth();   //28, 29, 30 o 31 segun el mes y si el anio es bisiesto
            volumen=this.getHabitantes(anio, mes) * this.consumoPromedio * dias;
        }
        return volumen;
    }

    // Consumo anual (m3): suma de los consumos de los 12 meses. Devuelve -1 si el anio no es valido
    public double consumoAnual(int anio){
        double total=-1;
        if (fechaValida(anio, 1)) {
            total=0;
            for (int mes=1; mes<=CANT_MESES; mes++) {
                total=total + this.volumenAgua(anio, mes);
            }
        }
        return total;
    }

    // ---------------------------------------------------------- GETTERS/SETTERS

    public String getNombre(){
        return this.nombre;
    }
    public String getNomenclatura(){
        return this.nomenclatura;
    }
    public double getSuperficie(){
        return this.superficie;
    }
    public double getConsumoPromedio(){
        return this.consumoPromedio;
    }

    public boolean setSuperficie(double superficie){
        boolean exito=false;
        if (superficie > 0) {
            this.superficie=superficie;
            exito=true;
        }
        return exito;
    }

    public boolean setConsumoPromedio(double consumoPromedio){
        boolean exito=false;
        if (consumoPromedio > 0) {
            this.consumoPromedio=consumoPromedio;
            exito=true;
        }
        return exito;
    }

    // ------------------------------------------- ORDEN E IGUALDAD (por nombre)
    // El AVL ordena y compara las ciudades por nombre, sin distinguir mayusculas de minusculas

    @Override
    public int compareTo(Ciudad otra){
        return this.nombre.compareToIgnoreCase(otra.nombre);
    }

    @Override
    public boolean equals(Object obj){
        boolean iguales=false;
        if (this == obj) {
            iguales=true;
        }else if (obj != null && this.getClass() == obj.getClass()) {
            iguales=this.nombre.equalsIgnoreCase(((Ciudad) obj).nombre);
        }
        return iguales;
    }

    @Override
    public int hashCode(){
        return this.nombre.toUpperCase().hashCode();
    }

   @Override
    public String toString(){
        return this.nombre;
    }

    // Datos completos de la ciudad, para mostrarla en consultas
    public String detalle(){
        return this.nombre + " [" + this.nomenclatura + "] Sup: " + this.superficie
                + " m2, Consumo: " + this.consumoPromedio + " m3/persona/dia";
    }
}