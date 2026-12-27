package Estructuras.Conjuntistas.Dinamicas;

public class NodoAVL {
    
    private Comparable elemento;
    private int altura;
    private NodoAVL izquierdo;
    private NodoAVL derecho;

    public NodoAVL (Comparable elemento, NodoAVL izquierdo, NodoAVL derecho){
        this.altura=0;
        this.elemento=elemento;
        this.izquierdo=izquierdo;
        this.derecho=derecho;
    }
    public Comparable getElemento(){
        return this.elemento;
    }
    public void setElemento(Comparable nuevoElemento){
        this.elemento=nuevoElemento;
    }

    public NodoAVL getIzquierdo(){
        return this.izquierdo;
    }
    public void setIzquierdo(NodoAVL nuevoIzquierdo){
        this.izquierdo=nuevoIzquierdo;
    }

    public NodoAVL getDerecho(){
        return this.derecho;
    }
    public void setDerecho(NodoAVL nuevoDerecho){
        this.derecho=nuevoDerecho;
    }

    public int getAltura(){
        return this.altura;
    }

    public void recalcularAltura() {
        int alturaDerecho;
        int alturaIzquierdo;

        if(this.derecho == null){
            alturaDerecho = -1;
        }else{
            alturaDerecho = this.derecho.getAltura();
        }

        if(this.izquierdo == null){
            alturaIzquierdo = -1;
        }else{
            alturaIzquierdo = this.izquierdo.getAltura();
        }

        this.altura = Math.max(alturaIzquierdo, alturaDerecho) + 1;
    }
}
