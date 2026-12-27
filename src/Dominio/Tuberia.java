package Dominio;

public class Tuberia {

    // Estados posibles de una tuberia
    public enum Estado {
        ACTIVO("ACTIVO"),
        EN_REPARACION("EN REPARACION"),
        EN_DISENIO("EN DISENIO"),
        INACTIVO("INACTIVO");

        private String texto;

        private Estado(String texto){
            this.texto=texto;
        }

        public String getTexto(){
            return this.texto;
        }

        // Convierte un texto (por ejemplo el leido de un archivo) en un Estado.
        // Acepta mayusculas/minusculas y tildes: "en reparación" -> EN_REPARACION, "EN DISEÑO" -> EN_DISENIO. Devuelve null si no es valido.
        public static Estado desdeTexto(String texto){
            Estado resultado=null;
            if (texto != null) {
                String normalizado=java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                        .trim().toUpperCase()
                        .replace("DISENO", "DISENIO");   //el enunciado escribe "DISEÑO": sin la tilde de la n queda DISENO
                Estado[] valores=Estado.values();
                int i=0;
                while (i < valores.length && resultado == null) {
                    if (valores[i].texto.equals(normalizado)) {
                        resultado=valores[i];
                    }
                    i++;
                }
            }
            return resultado;
        }

        @Override
        public String toString(){
            return this.texto;
        }
    }

    private String nomenclatura;   //por ejemplo "(NE3001, RI3009)"
    private double caudalMin;      //metros cubicos por hora
    private double caudalMax;      //metros cubicos por hora (es la etiqueta del arco en el grafo)
    private double diametro;       //milimetros
    private Estado estado;

    // Lanza IllegalArgumentException si algun dato no es valido
    public Tuberia(String nomenclatura, double caudalMin, double caudalMax, double diametro, Estado estado){
        //verifico que cada dato sea valido y si no lo es envio un mensaje avisando
        if (nomenclatura == null || nomenclatura.trim().isEmpty()) {
            throw new IllegalArgumentException("La nomenclatura no puede estar vacia");
        }
        if (caudalMin < 0 || caudalMax < caudalMin) {
            throw new IllegalArgumentException("Caudales invalidos: se requiere 0 <= minimo <= maximo");
        }
        if (diametro <= 0) {
            throw new IllegalArgumentException("El diametro debe ser mayor a 0");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }

        this.nomenclatura=nomenclatura;
        this.caudalMin=caudalMin;
        this.caudalMax=caudalMax;
        this.diametro=diametro;
        this.estado=estado;
    }

    // ---------------------------------------------------------------- GETTERS
    public String getNomenclatura(){
        return this.nomenclatura;
    }
    public double getCaudalMin(){
        return this.caudalMin;
    }
    public double getCaudalMax(){
        return this.caudalMax;
    }
    public double getDiametro(){
        return this.diametro;
    }
    public Estado getEstado(){
        return this.estado;
    }

    // ---------------------------------------------------------------- SETTERS
    // Devuelven true si el cambio se hizo y false si el valor no es valido (y no se modifica nada)

    public boolean setCaudalMin(double caudalMin){
        boolean exito=false;
        if (caudalMin >= 0 && caudalMin <= this.caudalMax) {
            this.caudalMin=caudalMin;
            exito=true;
        }
        return exito;
    }

    // Ojo: si se cambia el caudal maximo hay que actualizar tambien la etiqueta del arco en el grafo
    public boolean setCaudalMax(double caudalMax){
        boolean exito=false;
        if (caudalMax >= this.caudalMin) {
            this.caudalMax=caudalMax;
            exito=true;
        }
        return exito;
    }

    public boolean setDiametro(double diametro){
        boolean exito=false;
        if (diametro > 0) {
            this.diametro=diametro;
            exito=true;
        }
        return exito;
    }

    public boolean setEstado(Estado estado){
        boolean exito=false;
        if (estado != null) {
            this.estado=estado;
            exito=true;
        }
        return exito;
    }

    @Override
    public String toString(){
        return "Tuberia " + this.nomenclatura + " | Estado: " + this.estado
                + " | Caudal: " + this.caudalMin + " - " + this.caudalMax
                + " m3/h | Diametro: " + this.diametro + " mm";
    }

}
