package Estructuras.Grafos;

import Estructuras.Lineales.Dinamicas.Lista;

/*
 * Digrafo etiquetado: los arcos tienen direccion (A->B no implica B->A)
 * y cada arco tiene una etiqueta numerica (en el TPO, el caudal maximo de la tuberia).
 * Los vertices se guardan en una lista enlazada en el orden en que se insertan,
 * y cada vertice tiene su propia lista de arcos que salen de el.
 */
public class Grafo {

    private NodoVert inicio;

    public Grafo(){
        this.inicio=null;
    }

    // ---------------------------------------------------------------- VERTICES

    public boolean insertarVertice(Object elem){
        boolean exito=false;
        if (elem != null && this.ubicarVertice(elem) == null) {
            //el vertice no existe, lo agrego al final para mantener el orden de insercion
            NodoVert nuevo=new NodoVert(elem, null);
            if (this.inicio == null) {
                this.inicio=nuevo;
            }else{
                NodoVert aux=this.inicio;
                while (aux.getSigVertice() != null) {
                    aux=aux.getSigVertice();
                }
                aux.setSigVertice(nuevo);          
            }
            exito=true;
        }
        return exito;
    }

    public boolean eliminarVertice(Object elem){
        boolean exito=false;
        NodoVert aEliminar=this.ubicarVertice(elem);
        if (aEliminar != null) {
            //1) saco el vertice de la lista de vertices
            if (this.inicio == aEliminar) {
                this.inicio=aEliminar.getSigVertice();
            }else{
                NodoVert anterior=this.inicio;
                while (anterior.getSigVertice() != aEliminar) {
                    anterior=anterior.getSigVertice();
                }
                anterior.setSigVertice(aEliminar.getSigVertice());
            }
            //2) elimino todos los arcos que llegaban a ese vertice desde los demas
            NodoVert aux=this.inicio;
            while (aux != null) {
                this.eliminarArcoHacia(aux, aEliminar);
                aux=aux.getSigVertice();
            }
            //los arcos que salian del vertice eliminado desaparecen con el
            exito=true;
        }
        return exito;
    }

    public boolean existeVertice(Object elem){
        return this.ubicarVertice(elem) != null;
    }

    private NodoVert ubicarVertice(Object buscado){
        NodoVert aux=this.inicio;
        while (aux != null && !aux.getElem().equals(buscado)) {
            aux=aux.getSigVertice();
        }
        return aux;
    }
    /*
    private NodoVert ubicarVertice(Object buscado) {
    if (buscado == null) {
        return null;
    }
    NodoVert aux = this.inicio;
    while (aux != null && !aux.getElem().equals(buscado)) {
        aux = aux.getSigVertice();
    }
    return aux;
} */

    // ------------------------------------------------------------------- ARCOS

    public boolean insertarArco(Object origen, Object destino, double etiqueta){
        //solo se permite un arco por par (origen, destino) en ese sentido
        boolean exito=false;
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        if (vOrigen != null && vDestino != null && this.ubicarArco(vOrigen, vDestino) == null) {
            NodoAdy nuevo=new NodoAdy(vDestino, null, etiqueta);
            if (vOrigen.getPrimerAdy() == null) {
                vOrigen.setPrimerAdy(nuevo);
            }else{
                NodoAdy aux=vOrigen.getPrimerAdy();
                while (aux.getSigAdyacente() != null) {
                    aux=aux.getSigAdyacente();
                }
                aux.setSigAdyacente(nuevo);
            }
            exito=true;
        }
        return exito;
    }
    

    public boolean eliminarArco(Object origen, Object destino){
        boolean exito=false;
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        if (vOrigen != null && vDestino != null) {
            exito=this.eliminarArcoHacia(vOrigen, vDestino);
        }
        return exito;
    }

    public boolean existeArco(Object origen, Object destino){
        boolean existe=false;
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        if (vOrigen != null && vDestino != null) {
            existe=this.ubicarArco(vOrigen, vDestino) != null;
        }
        return existe;
    }

    //devuelve la etiqueta del arco, o null si el arco no existe
    public Double obtenerEtiqueta(Object origen, Object destino){
        Double etiqueta=null;
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        if (vOrigen != null && vDestino != null) {
            NodoAdy arco=this.ubicarArco(vOrigen, vDestino);
            if (arco != null) {
                etiqueta=arco.getEtiqueta();
            }
        }
        return etiqueta;
    }

    public boolean modificarEtiqueta(Object origen, Object destino, double nuevaEtiqueta){
        boolean exito=false;
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        if (vOrigen != null && vDestino != null) {
            NodoAdy arco=this.ubicarArco(vOrigen, vDestino);
            if (arco != null) {
                arco.setEtiqueta(nuevaEtiqueta);
                exito=true;
            }
        }
        return exito;
    }

    //busca en la lista de adyacentes de vOrigen el arco que llega a vDestino
    private NodoAdy ubicarArco(NodoVert vOrigen, NodoVert vDestino){
        NodoAdy aux=vOrigen.getPrimerAdy();
        while (aux != null && aux.getVertice() != vDestino) {
            aux=aux.getSigAdyacente();
        }
        return aux;
    }

    //saca de la lista de adyacentes de vOrigen el arco que llega a vDestino (si existe)
    private boolean eliminarArcoHacia(NodoVert vOrigen, NodoVert vDestino){
        boolean exito=false;
        NodoAdy aux=vOrigen.getPrimerAdy();
        if (aux != null) {
            if (aux.getVertice() == vDestino) {
                vOrigen.setPrimerAdy(aux.getSigAdyacente());
                exito=true;
            }else{
                while (aux.getSigAdyacente() != null && aux.getSigAdyacente().getVertice() != vDestino) {
                    aux=aux.getSigAdyacente();
                }
                if (aux.getSigAdyacente() != null) {
                    aux.setSigAdyacente(aux.getSigAdyacente().getSigAdyacente());
                    exito=true;
                }
            }
        }
        return exito;
    }

    // ---------------------------------------------------------------- CAMINOS

    /*
     * Devuelve una lista con TODOS los caminos simples (sin repetir vertices) de origen a destino.
     * Cada elemento de la lista es a su vez una Lista con los vertices del camino, en orden.
     * Si no hay ningun camino (o algun vertice no existe) devuelve una lista vacia.
     */
    public Lista listarCaminos(Object origen, Object destino){
        return this.listarCaminosEvitando(origen, destino, null);
    }

    /*
     * Igual que listarCaminos pero ningun camino puede pasar por el vertice 'evitado'.
     * Si evitado es null no se evita ningun vertice.
     */
    public Lista listarCaminosEvitando(Object origen, Object destino, Object evitado){
        Lista caminos=new Lista();
        NodoVert vOrigen=this.ubicarVertice(origen);
        NodoVert vDestino=this.ubicarVertice(destino);
        boolean evitaExtremos= evitado != null && (evitado.equals(origen) || evitado.equals(destino));
        if (vOrigen != null && vDestino != null && !evitaExtremos) {
            this.caminosAux(vOrigen, destino, evitado, new Lista(), caminos);
        }
        return caminos;
    }

    private void caminosAux(NodoVert n, Object destino, Object evitado, Lista actual, Lista caminos){
        //agrego el vertice al camino que estoy armando
        actual.insertar(n.getElem(), actual.longitud() + 1);
        if (n.getElem().equals(destino)) {
            //llegue al destino: guardo una copia del camino
            caminos.insertar(actual.clone(), caminos.longitud() + 1);
        }else{
            NodoAdy ady=n.getPrimerAdy();
            while (ady != null) {
                Object siguiente=ady.getVertice().getElem();
                //sigo solo si el vertice no esta ya en el camino y no es el que hay que evitar
                if (actual.localizar(siguiente) < 0 && !siguiente.equals(evitado)) {
                    this.caminosAux(ady.getVertice(), destino, evitado, actual, caminos);
                }
                ady=ady.getSigAdyacente();
            }
        }
        //backtracking: saco el vertice para probar otros caminos
        actual.eliminar(actual.longitud());
    }

    /*
     * Camino de origen a destino que pasa por la menor cantidad de vertices,
     * encontrado con un recorrido en profundidad. Lista vacia si no hay camino.
     */
    public Lista caminoMenosVertices(Object origen, Object destino){
        Lista caminos=this.listarCaminos(origen, destino);
        Lista mejor=new Lista();
        int cantCaminos=caminos.longitud();
        for (int i=1; i<=cantCaminos; i++) {
            Lista camino=(Lista) caminos.recuperar(i);
            if (mejor.esVacia() || camino.longitud() < mejor.longitud()) {
                mejor=camino;
            }
        }
        return mejor;
    }

    /*
     * Camino de peso minimo (suma de las etiquetas de sus arcos) de origen a destino
     * que no pasa por el vertice 'evitado' (null si no hay que evitar ninguno).
     * Lista vacia si no hay camino.
     */
    public Lista caminoMenorPeso(Object origen, Object destino, Object evitado){
        Lista caminos=this.listarCaminosEvitando(origen, destino, evitado);
        Lista mejor=new Lista();
        double pesoMejor=0;
        int cantCaminos=caminos.longitud();
        for (int i=1; i<=cantCaminos; i++) {
            Lista camino=(Lista) caminos.recuperar(i);
            double peso=this.pesoCamino(camino);
            if (mejor.esVacia() || peso < pesoMejor) {
                mejor=camino;
                pesoMejor=peso;
            }
        }
        return mejor;
    }

    //suma de las etiquetas de los arcos de un camino (lista de vertices en orden)
    public double pesoCamino(Lista camino){
        double suma=0;
        int cant=camino.longitud();
        for (int i=1; i<cant; i++) {
            Double etiqueta=this.obtenerEtiqueta(camino.recuperar(i), camino.recuperar(i + 1));
            if (etiqueta != null) {
                suma=suma + etiqueta;
            }
        }
        return suma;
    }

    // ------------------------------------------------------------------- OTROS

    public boolean esVacio(){
        return this.inicio == null;
    }

    public void vaciar(){
        this.inicio=null;
    }

    //un vertice por fila, en el orden en que estan almacenados, con los arcos que salen de el
    //ejemplo:  a -> c (2), b (3), e (6)
    @Override
    public String toString(){
        String retorno="";
        NodoVert aux=this.inicio;
        while (aux != null) {
            retorno=retorno + aux.getElem().toString() + " ->";
            NodoAdy ady=aux.getPrimerAdy();
            boolean primero=true;
            while (ady != null) {
                if (!primero) {
                    retorno=retorno + ",";
                }
                retorno=retorno + " " + ady.getVertice().getElem().toString() + " (" + this.formatear(ady.getEtiqueta()) + ")";
                primero=false;
                ady=ady.getSigAdyacente();
            }
            retorno=retorno + "\n";
            aux=aux.getSigVertice();
        }
        return retorno;
    }

    //muestra 300 en lugar de 300.0 cuando la etiqueta es un numero entero
    private String formatear(double valor){
        String texto;
        if (valor == Math.rint(valor)) {
            texto=String.valueOf((long) valor);
        }else{
            texto=String.valueOf(valor);
        }
        return texto;
    }
}