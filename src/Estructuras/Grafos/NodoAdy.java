package Estructuras.Grafos;

public class NodoAdy {
    // Nodo de la lista de adyacentes de un vertice: representa un arco que SALE de ese vertice
    private NodoVert vertice;   //vertice al que llega el arco (destino)
    private NodoAdy sigAdyacente;
    private double etiqueta;    //en el TPO es el caudal maximo de la tuberia

    public NodoAdy(NodoVert vertice, NodoAdy sigAdyacente, double etiqueta){
        this.vertice=vertice;
        this.sigAdyacente=sigAdyacente;
        this.etiqueta=etiqueta;
    }

    public NodoVert getVertice(){
        return this.vertice;
    }
    public NodoAdy getSigAdyacente(){
        return this.sigAdyacente;
    }
    public double getEtiqueta(){
        return this.etiqueta;
    }
    public void setVertice(NodoVert vertice){
        this.vertice=vertice;
    }
    public void setSigAdyacente(NodoAdy sigAdyacente){
        this.sigAdyacente=sigAdyacente;
    }
    public void setEtiqueta(double etiqueta){
        this.etiqueta=etiqueta;
    }

}
