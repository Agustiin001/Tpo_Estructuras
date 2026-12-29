package Sistema;



import java.text.Normalizer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import Dominio.Ciudad;
import Dominio.ClaveTuberia;
import Dominio.Tuberia;
import Estructuras.Conjuntistas.Dinamicas.ArbolAVL;
import Estructuras.Conjuntistas.Estaticas.HeapMax;
import Estructuras.Grafos.Grafo;
import Estructuras.Lineales.Dinamicas.Lista;

/*
 * Clase principal del sistema. Coordina tres estructuras que siempre tienen que estar sincronizadas:
 *   - ciudades:  AVL ordenado por nombre (tabla de busqueda de ciudades)
 *   - grafo:     digrafo etiquetado; sus vertices son las NOMENCLATURAS de las ciudades
 *                y la etiqueta de cada arco es el caudal maximo de la tuberia
 *   - tuberias:  HashMap que, dada la clave (nomenclatura origen, nomenclatura destino),
 *                devuelve los datos completos de la tuberia
 * Ademas hay un HashMap auxiliar (nomenclatura -> nombre) para mostrar caminos con nombres de ciudad
 * y para detectar nomenclaturas repetidas.
 *
 * Los nombres de ciudad se guardan en mayusculas y sin tildes ("Neufuén" se guarda como "NEUFUEN").
 * Esta clase no imprime nada por pantalla: devuelve datos y el menu decide como mostrarlos.
 */
public class TransporteAgua {

    private ArbolAVL ciudades;
    private Grafo grafo;
    private HashMap<ClaveTuberia, Tuberia> tuberias;
    private HashMap<String, String> nombrePorNomenclatura;
    private Registro registro;
    private boolean cargandoLote;   //mientras es true no se registra cada operacion, solo el resumen de la carga

    public TransporteAgua(){
        this("transporte.log");
    }

    public TransporteAgua(String archivoLog){
        this.ciudades=new ArbolAVL();
        this.grafo=new Grafo();
        this.tuberias=new HashMap<ClaveTuberia, Tuberia>();
        this.nombrePorNomenclatura=new HashMap<String, String>();
        this.registro=new Registro(archivoLog);
        this.cargandoLote=false;
        this.registro.registrar("Se inicio el sistema");
    }

    // ===================================================================== CARGA

    //devuelve los mensajes para mostrar (resumen y lineas con error)
    public Lista cargarDatos(String rutaCiudades, String rutaTuberias){
        Lista mensajes;
        this.cargandoLote=true;
        try {
            mensajes=CargadorArchivos.cargar(this, rutaCiudades, rutaTuberias);
        } finally {
            //el finally se ejecuta siempre, aunque haya un error, para no dejar el sistema sin registrar
            this.cargandoLote=false;
        }
        this.registro.registrar("Carga inicial desde " + rutaCiudades + " y " + rutaTuberias);
        for (int i=1; i<=mensajes.longitud(); i++) {
            this.registro.registrar((String) mensajes.recuperar(i));
        }
        this.registro.registrar("Estado del sistema al terminar la carga inicial:\n" + this.mostrarSistema());
        return mensajes;
    }

    //deja en el log el estado final de las estructuras
    public void finalizar(){
        this.registro.registrar("Estado del sistema al finalizar:\n" + this.mostrarSistema());
        this.registro.registrar("Fin de la ejecucion");
    }

    // ==================================================================== CIUDADES

    //false si los datos son invalidos o si ya existe una ciudad con ese nombre o esa nomenclatura
    public boolean altaCiudad(String nombre, String nomenclatura, double superficie, double consumoPromedio){
        boolean exito=false;
        if (nombre != null && nomenclatura != null && !this.nombrePorNomenclatura.containsKey(nomenclatura)) {
            String nombreNormalizado=normalizar(nombre);
            try {
                Ciudad nueva=new Ciudad(nombreNormalizado, nomenclatura, superficie, consumoPromedio);
                if (this.ciudades.insertar(nueva)) {
                    //solo si el AVL la acepto (no estaba repetida por nombre) se agrega al resto
                    this.grafo.insertarVertice(nomenclatura);
                    this.nombrePorNomenclatura.put(nomenclatura, nombreNormalizado);
                    exito=true;
                    registrar("Se inserto la ciudad " + nombreNormalizado + " (" + nomenclatura + ")");
                }
            } catch (IllegalArgumentException e) {
                //el constructor de Ciudad rechazo los datos: no se agrega nada
            }
        }
        return exito;
    }

    //elimina la ciudad de las tres estructuras, junto con todas las tuberias que entran o salen de ella
    public boolean bajaCiudad(String nombre){
        boolean exito=false;
        Ciudad ciudad=this.obtenerCiudad(nombre);
        if (ciudad != null) {
            String nomenclatura=ciudad.getNomenclatura();
            //las ciudades a las que llegaban tuberias desde esta pierden una entrada: hay que recalcular su aprovisionamiento
            Lista afectadas=new Lista();
            Iterator<Map.Entry<ClaveTuberia, Tuberia>> it=this.tuberias.entrySet().iterator();
            while (it.hasNext()) {
                ClaveTuberia clave=it.next().getKey();
                if (clave.getNom1().equals(nomenclatura) || clave.getNom2().equals(nomenclatura)) {
                    if (clave.getNom1().equals(nomenclatura)) {
                        afectadas.insertar(clave.getNom2(), afectadas.longitud() + 1);
                    }
                    it.remove();
                }
            }
            this.ciudades.eliminar(ciudad);
            this.grafo.eliminarVertice(nomenclatura);   //tambien borra los arcos que llegaban a ella
            this.nombrePorNomenclatura.remove(nomenclatura);
            while (!afectadas.esVacia()) {
                this.recalcularAprovisionamiento((String) afectadas.recuperar(1));
                afectadas.eliminar(1);
            }
            exito=true;
            registrar("Se elimino la ciudad " + ciudad.getNombre() + " (" + nomenclatura + ") y sus tuberias");
        }
        return exito;
    }

    //null si no existe
    public Ciudad obtenerCiudad(String nombre){
        Ciudad ciudad=null;
        if (nombre != null && !nombre.trim().isEmpty()) {
            ciudad=(Ciudad) this.ciudades.obtener(new Ciudad(normalizar(nombre)));
        }
        return ciudad;
    }

    //el nombre y la nomenclatura no se modifican (el nombre es la clave del AVL)
    public boolean modificarCiudad(String nombre, double superficie, double consumoPromedio){
        boolean exito=false;
        Ciudad ciudad=this.obtenerCiudad(nombre);
        if (ciudad != null && superficie > 0 && consumoPromedio > 0) {
            ciudad.setSuperficie(superficie);
            ciudad.setConsumoPromedio(consumoPromedio);
            this.recalcularAprovisionamiento(ciudad.getNomenclatura());   //cambio su demanda de agua
            exito=true;
            registrar("Se modificaron los datos de la ciudad " + ciudad.getNombre());
        }
        return exito;
    }

    // ==================================================================== TUBERIAS

    //false si las ciudades no existen, son la misma, los datos son invalidos o la tuberia ya existe
    public boolean altaTuberia(String origen, String destino, double caudalMin, double caudalMax,
                               double diametro, Tuberia.Estado estado){
        boolean exito=false;
        Ciudad ciudadOrigen=this.obtenerCiudad(origen);
        Ciudad ciudadDestino=this.obtenerCiudad(destino);
        if (ciudadOrigen != null && ciudadDestino != null && ciudadOrigen != ciudadDestino) {
            String nomOrigen=ciudadOrigen.getNomenclatura();
            String nomDestino=ciudadDestino.getNomenclatura();
            ClaveTuberia clave=new ClaveTuberia(nomOrigen, nomDestino);
            if (!this.tuberias.containsKey(clave)) {
                try {
                    //se crea primero la tuberia: si los datos son invalidos lanza la excepcion y no se toca el grafo
                    Tuberia nueva=new Tuberia("(" + nomOrigen + ", " + nomDestino + ")", caudalMin, caudalMax, diametro, estado);
                    if (this.grafo.insertarArco(nomOrigen, nomDestino, caudalMax)) {
                        this.tuberias.put(clave, nueva);
                        this.recalcularAprovisionamiento(nomDestino);
                        exito=true;
                        registrar("Se inserto la tuberia " + nueva.getNomenclatura() + " de " + ciudadOrigen.getNombre()
                                + " a " + ciudadDestino.getNombre());
                    }
                } catch (IllegalArgumentException e) {
                    //datos de tuberia invalidos: no se agrega nada
                }
            }
        }
        return exito;
    }

    public boolean bajaTuberia(String origen, String destino){
        boolean exito=false;
        Ciudad ciudadOrigen=this.obtenerCiudad(origen);
        Ciudad ciudadDestino=this.obtenerCiudad(destino);
        if (ciudadOrigen != null && ciudadDestino != null) {
            String nomOrigen=ciudadOrigen.getNomenclatura();
            String nomDestino=ciudadDestino.getNomenclatura();
            Tuberia eliminada=this.tuberias.remove(new ClaveTuberia(nomOrigen, nomDestino));
            if (eliminada != null) {
                this.grafo.eliminarArco(nomOrigen, nomDestino);
                this.recalcularAprovisionamiento(nomDestino);
                exito=true;
                registrar("Se elimino la tuberia " + eliminada.getNomenclatura());
            }
        }
        return exito;
    }

    //null si no existe
    public Tuberia obtenerTuberia(String origen, String destino){
        Tuberia tuberia=null;
        Ciudad ciudadOrigen=this.obtenerCiudad(origen);
        Ciudad ciudadDestino=this.obtenerCiudad(destino);
        if (ciudadOrigen != null && ciudadDestino != null) {
            tuberia=this.tuberias.get(new ClaveTuberia(ciudadOrigen.getNomenclatura(), ciudadDestino.getNomenclatura()));
        }
        return tuberia;
    }

    //reemplaza la tuberia por una con los datos nuevos y actualiza la etiqueta del arco (caudal maximo)
    public boolean modificarTuberia(String origen, String destino, double caudalMin, double caudalMax,
                                    double diametro, Tuberia.Estado estado){
        boolean exito=false;
        Ciudad ciudadOrigen=this.obtenerCiudad(origen);
        Ciudad ciudadDestino=this.obtenerCiudad(destino);
        if (ciudadOrigen != null && ciudadDestino != null) {
            String nomOrigen=ciudadOrigen.getNomenclatura();
            String nomDestino=ciudadDestino.getNomenclatura();
            ClaveTuberia clave=new ClaveTuberia(nomOrigen, nomDestino);
            Tuberia actual=this.tuberias.get(clave);
            if (actual != null) {
                try {
                    Tuberia nueva=new Tuberia(actual.getNomenclatura(), caudalMin, caudalMax, diametro, estado);
                    this.tuberias.put(clave, nueva);
                    this.grafo.modificarEtiqueta(nomOrigen, nomDestino, caudalMax);
                    this.recalcularAprovisionamiento(nomDestino);
                    exito=true;
                    registrar("Se modificaron los datos de la tuberia " + nueva.getNomenclatura());
                } catch (IllegalArgumentException e) {
                    //datos invalidos: la tuberia queda como estaba
                }
            }
        }
        return exito;
    }

    // ================================================================== HABITANTES

    public boolean cargarHabitantes(String nombre, int anio, int mes, int cantidad){
        boolean exito=false;
        Ciudad ciudad=this.obtenerCiudad(nombre);
        if (ciudad != null && ciudad.setHabitantes(anio, mes, cantidad)) {
            this.recalcularAprovisionamiento(ciudad.getNomenclatura());
            exito=true;
            registrar("Se cargaron " + cantidad + " habitantes de " + ciudad.getNombre() + " para " + mes + "/" + anio);
        }
        return exito;
    }

    /*
     * Aprovisionamiento de agua de una ciudad (se guarda en la propia ciudad).
     * Camino elegido: el camino ACTIVO que llega a la ciudad con mayor caudal. Como el caudal de un camino
     * es el de su tuberia mas chica, nunca supera al de su ultima tuberia; por eso el mejor camino posible es
     * directamente la tuberia ACTIVA de mayor caudal maximo que llega a la ciudad. Si no llega ninguna, no hay agua.
     * El agua aprovisionada de cada mes es el minimo entre la demanda y lo que transporta ese caudal
     * sin interrupciones durante los dias del mes (lo calcula Ciudad.aprovisionar).
     */
    private void recalcularAprovisionamiento(String nomenclatura){
        String nombre=this.nombrePorNomenclatura.get(nomenclatura);
        Ciudad ciudad=this.obtenerCiudad(nombre);
        if (ciudad != null) {
            double mejorCaudal=0;
            for (Map.Entry<ClaveTuberia, Tuberia> entrada : this.tuberias.entrySet()) {
                Tuberia tuberia=entrada.getValue();
                if (entrada.getKey().getNom2().equals(nomenclatura) && tuberia.getEstado() == Tuberia.Estado.ACTIVO
                        && tuberia.getCaudalMax() > mejorCaudal) {
                    mejorCaudal=tuberia.getCaudalMax();
                }
            }
            ciudad.aprovisionar(mejorCaudal);
        }
    }

    // ========================================================= CONSULTAS DE CIUDADES

    //ciudades con nombre en [minNomb, maxNomb] cuyo volumen de agua en ese mes y anio esta en [minVol, maxVol]
    public Lista ciudadesEnRango(String minNomb, String maxNomb, int anio, int mes, double minVol, double maxVol){
        Lista resultado=new Lista();
        if (minNomb != null && maxNomb != null && Ciudad.fechaValida(anio, mes)) {
            Lista enRango=this.ciudades.listarRango(new Ciudad(normalizar(minNomb)), new Ciudad(normalizar(maxNomb)));
            while (!enRango.esVacia()) {
                Ciudad ciudad=(Ciudad) enRango.recuperar(1);
                enRango.eliminar(1);
                double volumen=ciudad.volumenAgua(anio, mes);
                if (volumen >= minVol && volumen <= maxVol) {
                    resultado.insertar(ciudad, resultado.longitud() + 1);
                }
            }
        }
        return resultado;
    }

    // ================================================== CONSULTAS DE TRANSPORTE DE AGUA
    // Los caminos se reciben y se devuelven como listas de NOMBRES de ciudad. Una lista vacia significa
    // que no hay camino (o que alguna ciudad no existe, o que origen y destino son la misma).

    //camino de A a B cuyo caudal pleno (el de su tuberia mas chica) es el minimo entre todos los caminos posibles
    public Lista caminoCaudalPlenoMinimo(String origen, String destino){
        Lista mejor=new Lista();
        Lista caminos=this.caminosEntre(origen, destino);
        double menorCaudal=0;
        while (!caminos.esVacia()) {
            Lista camino=(Lista) caminos.recuperar(1);
            caminos.eliminar(1);
            double caudal=this.caudalPlenoNom(camino);
            if (mejor.esVacia() || caudal < menorCaudal) {
                mejor=camino;
                menorCaudal=caudal;
            }
        }
        return this.aNombres(mejor);
    }

    //camino de A a B con la menor cantidad de ciudades (recorrido en profundidad del grafo)
    public Lista caminoMenosCiudades(String origen, String destino){
        Lista camino=new Lista();
        String nomOrigen=this.nomenclaturaDe(origen);
        String nomDestino=this.nomenclaturaDe(destino);
        if (nomOrigen != null && nomDestino != null && !nomOrigen.equals(nomDestino)) {
            camino=this.grafo.caminoMenosVertices(nomOrigen, nomDestino);
        }
        return this.aNombres(camino);
    }

    //camino de A a B de peso minimo (suma de caudales maximos de sus tuberias) que no pasa por la ciudad evitada
    public Lista caminoMenorPesoEvitando(String origen, String destino, String evitada){
        Lista camino=new Lista();
        String nomOrigen=this.nomenclaturaDe(origen);
        String nomDestino=this.nomenclaturaDe(destino);
        String nomEvitada=this.nomenclaturaDe(evitada);
        if (nomOrigen != null && nomDestino != null && nomEvitada != null && !nomOrigen.equals(nomDestino)) {
            camino=this.grafo.caminoMenorPeso(nomOrigen, nomDestino, nomEvitada);
        }
        return this.aNombres(camino);
    }

    //todos los caminos de A a B: una lista de caminos (cada camino es una lista de nombres)
    public Lista todosLosCaminos(String origen, String destino){
        Lista caminos=this.caminosEntre(origen, destino);
        Lista resultado=new Lista();
        while (!caminos.esVacia()) {
            resultado.insertar(this.aNombres((Lista) caminos.recuperar(1)), resultado.longitud() + 1);
            caminos.eliminar(1);
        }
        return resultado;
    }

    //caudal pleno de un camino (lista de nombres): el caudal maximo de su tuberia mas chica
    public double caudalPleno(Lista camino){
        return this.caudalPlenoNom(this.aNomenclaturas(camino));
    }

    /*
     * Estado de un camino segun el estado de todas sus tuberias:
     *   - si hay alguna en DISEÑO, el camino esta en diseño
     *   - si no, y hay alguna INACTIVA, el camino esta inactivo (aunque otra este en reparacion)
     *   - si no, y hay alguna EN REPARACION, el camino esta en reparacion
     *   - si todas estan activas, el camino esta activo
     */
    public Tuberia.Estado estadoCamino(Lista camino){
        return this.estadoCaminoNom(this.aNomenclaturas(camino));
    }

    // ============================================================= RANKING DE CONSUMO

    //ciudades ordenadas por consumo de agua anual de mayor a menor. El heap se crea, se usa y se descarta.
    public Lista ranking(int anio){
        Lista resultado=new Lista();
        if (Ciudad.fechaValida(anio, 1)) {
            Lista todas=this.ciudades.listar();
            HeapMax heap=new HeapMax(todas.longitud());   //con capacidad para todas las ciudades
            while (!todas.esVacia()) {
                Ciudad ciudad=(Ciudad) todas.recuperar(1);
                todas.eliminar(1);
                heap.insertar(new RegistroConsumo(ciudad, ciudad.consumoAnual(anio)));
            }
            while (!heap.esVacio()) {
                resultado.insertar(((RegistroConsumo) heap.recuperarCima()).ciudad, resultado.longitud() + 1);
                heap.eliminarCima();
            }
        }
        return resultado;
    }

    // ============================================================== MOSTRAR SISTEMA

    public String mostrarSistema(){
        String grafoTexto=this.grafo.toString();
        if (grafoTexto.isEmpty()) {
            grafoTexto="GRAFO VACIO\n";
        }
        String mapeo="";
        for (Map.Entry<ClaveTuberia, Tuberia> entrada : this.tuberias.entrySet()) {
            mapeo=mapeo + entrada.getKey() + " -> " + entrada.getValue() + "\n";
        }
        if (mapeo.isEmpty()) {
            mapeo="MAPEO VACIO\n";
        }
        return "=== CIUDADES (AVL) ===\n" + this.ciudades + "\n"
                + "=== RED DE TUBERIAS (GRAFO) ===\n" + grafoTexto
                + "=== DATOS DE TUBERIAS (MAPEO) ===\n" + mapeo;
    }

    // ================================================================== AUXILIARES

    private void registrar(String mensaje){
        if (!this.cargandoLote) {
            this.registro.registrar(mensaje);
        }
    }

    //mayusculas y sin tildes, para que "Neufuén", "neufuen" y "NEUFUEN" sean la misma ciudad
    private static String normalizar(String texto){
        String sinTildes=Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.toUpperCase().trim();
    }

    //nomenclatura de la ciudad con ese nombre, o null si no existe
    private String nomenclaturaDe(String nombre){
        String nomenclatura=null;
        Ciudad ciudad=this.obtenerCiudad(nombre);
        if (ciudad != null) {
            nomenclatura=ciudad.getNomenclatura();
        }
        return nomenclatura;
    }

    //todos los caminos (de nomenclaturas) de A a B; lista vacia si alguna ciudad no existe o A es B
    private Lista caminosEntre(String origen, String destino){
        Lista caminos=new Lista();
        String nomOrigen=this.nomenclaturaDe(origen);
        String nomDestino=this.nomenclaturaDe(destino);
        if (nomOrigen != null && nomDestino != null && !nomOrigen.equals(nomDestino)) {
            caminos=this.grafo.listarCaminos(nomOrigen, nomDestino);
        }
        return caminos;
    }

    //pasa un camino de nomenclaturas a un camino de nombres
    private Lista aNombres(Lista nomenclaturas){
        Lista nombres=new Lista();
        for (int i=1; i<=nomenclaturas.longitud(); i++) {
            nombres.insertar(this.nombrePorNomenclatura.get((String) nomenclaturas.recuperar(i)), i);
        }
        return nombres;
    }

    //pasa un camino de nombres a un camino de nomenclaturas
    private Lista aNomenclaturas(Lista nombres){
        Lista nomenclaturas=new Lista();
        for (int i=1; i<=nombres.longitud(); i++) {
            nomenclaturas.insertar(this.nomenclaturaDe((String) nombres.recuperar(i)), i);
        }
        return nomenclaturas;
    }

    //recorre el camino de a pares de ciudades consecutivas y busca la tuberia de cada tramo en el HashMap
    private double caudalPlenoNom(Lista camino){
        double menor=0;
        boolean hayTramos=false;
        for (int i=1; i<camino.longitud(); i++) {
            Tuberia tuberia=this.tuberias.get(new ClaveTuberia((String) camino.recuperar(i), (String) camino.recuperar(i + 1)));
            if (tuberia != null && (!hayTramos || tuberia.getCaudalMax() < menor)) {
                menor=tuberia.getCaudalMax();
                hayTramos=true;
            }
        }
        return menor;
    }

    private Tuberia.Estado estadoCaminoNom(Lista camino){
        boolean hayDisenio=false;
        boolean hayInactiva=false;
        boolean hayReparacion=false;
        for (int i=1; i<camino.longitud(); i++) {
            Tuberia tuberia=this.tuberias.get(new ClaveTuberia((String) camino.recuperar(i), (String) camino.recuperar(i + 1)));
            if (tuberia != null) {
                Tuberia.Estado estado=tuberia.getEstado();
                if (estado == Tuberia.Estado.EN_DISENIO) {
                    hayDisenio=true;
                }else if (estado == Tuberia.Estado.INACTIVO) {
                    hayInactiva=true;
                }else if (estado == Tuberia.Estado.EN_REPARACION) {
                    hayReparacion=true;
                }
            }
        }
        Tuberia.Estado resultado=Tuberia.Estado.ACTIVO;
        if (hayDisenio) {
            resultado=Tuberia.Estado.EN_DISENIO;
        }else if (hayInactiva) {
            resultado=Tuberia.Estado.INACTIVO;
        }else if (hayReparacion) {
            resultado=Tuberia.Estado.EN_REPARACION;
        }
        return resultado;
    }

    //elemento del heap del ranking: una ciudad con su consumo anual, comparable por consumo
    private static class RegistroConsumo implements Comparable {
        Ciudad ciudad;
        double consumo;

        RegistroConsumo(Ciudad ciudad, double consumo){
            this.ciudad=ciudad;
            this.consumo=consumo;
        }

        @Override
        public int compareTo(Object otro){
            RegistroConsumo otroRegistro=(RegistroConsumo) otro;
            int resultado=Double.compare(this.consumo, otroRegistro.consumo);
            if (resultado == 0) {
                //con igual consumo sale primero la que va antes alfabeticamente (el heap saca el "mayor")
                resultado=otroRegistro.ciudad.compareTo(this.ciudad);
            }
            return resultado;
        }
    }
}

