package Estructuras.Conjuntistas.Dinamicas;

public class NodoABB {
    private Comparable elemento;
    private NodoABB izquierdo;
    private NodoABB derecho;

    public NodoABB(Comparable elemento, NodoABB izquierdo, NodoABB derecho){
        this.elemento=elemento;
        this.izquierdo=izquierdo;
        this.derecho=derecho;
    }

    public NodoABB(Comparable elemento){
        this.elemento=elemento;
    }
    
   public Comparable getElemento(){
    return this.elemento;
   }
   public void setElemento(Comparable elementoNuevo){
    this.elemento=elementoNuevo;
   }

   public NodoABB getDerecho(){
    return this.derecho;
   }
   public void setDerecho(NodoABB nuevoNodo){
    this.derecho=nuevoNodo;
   }

   public NodoABB getIzquierdo(){
    return this.izquierdo;
   }
   public void setIzquierdo(NodoABB nuevoNodo){
    this.izquierdo=nuevoNodo;
   }

}
