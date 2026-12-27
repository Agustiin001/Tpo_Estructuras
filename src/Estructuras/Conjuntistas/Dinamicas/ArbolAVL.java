package Estructuras.Conjuntistas.Dinamicas;

import Estructuras.Lineales.Dinamicas.Lista;

public class ArbolAVL {
    
    private NodoAVL raiz;

    public ArbolAVL(){
        this.raiz=null;
    }

    //ANALIZAR DESPUES
    public boolean insertar(Comparable elemento){
        boolean exito = true;
        if(this.esVacio()){
            this.raiz = new NodoAVL(elemento, null, null);
        }else{
            exito = insertarAux(this.raiz, elemento);
            this.raiz = balancear(this.raiz);
        }
        return exito;
    }

    private boolean insertarAux(NodoAVL n, Comparable elemento){
        boolean exito = true;
        if (elemento.compareTo(n.getElemento()) == 0) {
            exito = false;
        }else if(elemento.compareTo(n.getElemento()) < 0){
            if(n.getIzquierdo() != null){
                exito = insertarAux(n.getIzquierdo(), elemento);
                n.setIzquierdo(balancear(n.getIzquierdo()));
            }else{
                n.setIzquierdo(new NodoAVL(elemento, null, null));
            }
        }else{
            if(n.getDerecho() != null){
                exito = insertarAux(n.getDerecho(), elemento);
                n.setDerecho(balancear(n.getDerecho()));
            }else{
                n.setDerecho(new NodoAVL(elemento, null, null));
            }
        }
        n.recalcularAltura();
        return exito;
    }

    public boolean eliminar(Comparable elemento){
        boolean exito = false;
        if (this.pertenece(elemento)) {
            exito = eliminarAux(this.raiz, elemento, null);
            if (this.raiz != null) {
                this.raiz = balancear(this.raiz);
            }
        }
        return exito;
    }

    private boolean eliminarAux(NodoAVL n, Comparable buscado, NodoAVL padre){
        boolean resultado;
        if (buscado.compareTo(n.getElemento()) == 0) {
            int hijos = calcularHijos(n);
            if(padre == null){
                switch (hijos) {
                    case 0: this.raiz = null; break;
                    case 1:
                        if (n.getIzquierdo() != null) 
                            this.raiz = n.getIzquierdo();
                        else 
                            this.raiz = n.getDerecho();
                        break;
                case 2: eliminarMetodo3(n); break;
            }
        }else{
            switch (hijos) {
                case 0: eliminarMetodo1(padre, n); break;
                case 1: eliminarMetodo2(padre, n); break;
                case 2: eliminarMetodo3(n); break;
            }
        }
        resultado = true;
        }else{
            if (buscado.compareTo(n.getElemento()) < 0) {
                resultado = eliminarAux(n.getIzquierdo(), buscado, n);
                if (n.getIzquierdo() != null) n.setIzquierdo(balancear(n.getIzquierdo()));
            }else{
                resultado = eliminarAux(n.getDerecho(), buscado, n);
            if(n.getDerecho() != null) n.setDerecho(balancear(n.getDerecho()));
            }
        }
        n.recalcularAltura();
        return resultado;
    }
    

    private void eliminarMetodo1(NodoAVL padre, NodoAVL hijo){
        if (padre.getIzquierdo() == hijo){
            padre.setIzquierdo(null);
        }else {
            padre.setDerecho(null);
        }
    }

    private void eliminarMetodo2(NodoAVL padre, NodoAVL hijo){
        NodoAVL nieto;
        if(hijo.getIzquierdo() != null){
            nieto = hijo.getIzquierdo();
        }else{
            nieto = hijo.getDerecho();
        }
        if(padre.getIzquierdo() == hijo){
            padre.setIzquierdo(nieto);
        }else{
            padre.setDerecho(nieto);
        } 
    }
    
    private void eliminarMetodo3(NodoAVL hijo){
        NodoAVL candidato = buscarCandidato(hijo.getDerecho());
        hijo.setElemento(candidato.getElemento());
        hijo.setDerecho(eliminarMinimo(hijo.getDerecho()));
    }

    // borra el minimo del subarbol y devuelve la nueva raiz del subarbol, ya balanceada
    private NodoAVL eliminarMinimo(NodoAVL n){
        NodoAVL resultado;
        if (n.getIzquierdo() == null) {
            resultado = n.getDerecho();
        }else{
            n.setIzquierdo(eliminarMinimo(n.getIzquierdo()));
            n.recalcularAltura();
            resultado = balancear(n);
        }
        return resultado;
    }
//ASTA ACA TENGO QUE ANALIZAR DESPUES
    private NodoAVL balancear(NodoAVL nodo){
        NodoAVL nuevaRaiz = nodo;
        int balance = calcularBalance(nodo);
        if(balance == -2){
            if (calcularBalance(nodo.getDerecho()) == 1) {
                nodo.setDerecho(rotarDerecha(nodo.getDerecho()));
            }
            nuevaRaiz = rotarIzquierda(nodo);
        }else if(balance == 2){
            if (calcularBalance(nodo.getIzquierdo()) == -1) {
                nodo.setIzquierdo(rotarIzquierda(nodo.getIzquierdo()));
            }
            nuevaRaiz = rotarDerecha(nodo);
        }
        return nuevaRaiz;
    }



    private NodoAVL buscarPadre(NodoAVL n){
        //metodo que buscara el padre del elemento minimo
        NodoAVL padre=n;
        NodoAVL actual=n.getIzquierdo();
        
        while(actual.getIzquierdo() != null){
            //bajara asta que actual sea nulo
            padre=actual;//guardara el padre de actual
            actual=actual.getIzquierdo();
        }
        return padre;
    }
    private NodoAVL buscarCandidato(NodoAVL nodo){
        //busco al minimo del subArbol derecho que es el nodo de mas a la izquierda
        NodoAVL candidato=nodo;
        while (candidato.getIzquierdo() != null) { 
            candidato=candidato.getIzquierdo();
        }
        return candidato;
    }
    private int calcularHijos(NodoAVL n){
        int cant=0;
        if (n.getIzquierdo()!=null) {
            cant++;
        }
        if(n.getDerecho() != null){
            cant++;
        }
        return cant;
    }
    
   
    //r representa la raiz
    //h representa el hijo de la raiz
    //temp representa el hijo de h
    private NodoAVL rotarIzquierda(NodoAVL r){
        NodoAVL h = r.getDerecho();
        NodoAVL temp = h.getIzquierdo();
        h.setIzquierdo(r);
        r.setDerecho(temp);
        r.recalcularAltura();   // primero r (ahora es hijo)
        h.recalcularAltura();   // despues h (ahora es la raiz)
        return h;
    }

    private NodoAVL rotarDerecha(NodoAVL r){
        NodoAVL h = r.getIzquierdo();
        NodoAVL temp = h.getDerecho();
        h.setDerecho(r);
        r.setIzquierdo(temp);
        r.recalcularAltura();
        h.recalcularAltura();
        return h;
    }

    private int calcularBalance(NodoAVL nodo){
        int alturaIzquierdo = -1;
        int alturaDerecho = -1;
        if(nodo.getIzquierdo() != null){
            alturaIzquierdo = nodo.getIzquierdo().getAltura();
        }
        if(nodo.getDerecho() != null){
            alturaDerecho = nodo.getDerecho().getAltura();
        }
        return alturaIzquierdo - alturaDerecho;
    }

    public boolean pertenece(Comparable elemento){
        boolean resultado=false;
        if (!this.esVacio()) {
            //si el arbol no esta vacio busco usando un metodo privado auxiliar 
            resultado=perteneceAux(this.raiz, elemento);
        }
        return resultado;
    }
    private boolean perteneceAux(NodoAVL n, Comparable buscado){
        boolean respuesta=false;
        int aux= buscado.compareTo(n.getElemento()); //guardo el resultado de compareTo en una variable aux para no repetirlo
        if (aux == 0) {
            //en el caso que el elemento n sea el buscado
            respuesta=true;
        }else{
            if (aux < 0) {
                //si el elemento buscado es menor al elemento n, entonces bajo por la rama izquierda
                if (n.getIzquierdo() != null ) {
                    //si tiene hijo izquierdo entonces hace el llamado recursivo
                    respuesta = perteneceAux(n.getIzquierdo(), buscado);
                }
            
            }else{
                //si el elemento buscado es mayor que n entonces baja por la rama derecha
                if(n.getDerecho() != null){
                    respuesta = perteneceAux(n.getDerecho(), buscado);
                } 
            } 
        }
        return respuesta;
        
    }
    
    public Comparable minimoElemen(){
        Comparable resultado=null;
        if(!this.esVacio()){
            resultado=buscarMinimo(this.raiz);
        }
        return resultado;
    }
    private Comparable buscarMinimo(NodoAVL n){
        Comparable elemento=null;
        if(n != null){
            if(n.getIzquierdo() != null){
                //si tiene hijo izquierdo bajo hacia ese hijo
                elemento=buscarMinimo(n.getIzquierdo());
            }else{
                //cuando ya no tenga hijos izquierdo entonces quiere decir que ese es el elemento minimo
                elemento=n.getElemento();
            }
        }
        return elemento;
    }

    public Comparable maximoElemen(){
        Comparable resultado = null;
        if(!this.esVacio()){
            resultado=buscarMaximo(this.raiz);
        }
        return resultado;
    }
    
    private Comparable buscarMaximo(NodoAVL n){
        Comparable elemento=null;
        if(n != null){
            if(n.getDerecho() != null){
                elemento = buscarMaximo(n.getDerecho());
            }else{
                elemento = n.getElemento();
            }
        }
        return elemento;
    }
    public boolean esVacio(){
        return this.raiz==null;
    }
    public void vaciar(){
        this.raiz=null;
    }

    public Lista listar(){
        Lista lista = new Lista();
        if(!this.esVacio()){
            listarAux(this.raiz, lista);
        }
        return lista;
    }
    private void listarAux(NodoAVL n, Lista lis){
        if(n != null){
            if(n.getIzquierdo() != null){
                listarAux(n.getIzquierdo(), lis);
            }
            lis.insertar(n.getElemento(), lis.longitud()+1);
            if(n.getDerecho() != null){
                listarAux(n.getDerecho(), lis);
            }
        }

    }

     public Lista listarRango(Comparable minimo, Comparable maximo){
        //Metodo que crea una lista desde un elemento minimo asta un elemento maximo
        Lista list= new Lista();
        if (!this.esVacio()) {
            listarRangoAux(this.raiz, minimo, maximo, list);
        }
        return list;
    }

      private void listarRangoAux(NodoAVL n,Comparable min, Comparable max, Lista lista) { 
        if (min.compareTo(n.getElemento()) <= 0 && max.compareTo(n.getElemento()) >= 0) {
            //primero me fijo que estoy entre los valores min y max
            if (n.getIzquierdo() != null) {
                //tenemos un HI por lo cual vamos a recorrerlo de la misma forma
                listarRangoAux(n.getIzquierdo(), min, max, lista);
            }
            //insertamos el elemento actual en la lista
            lista.insertar(n.getElemento(), lista.longitud() + 1);
            //hacemos los mismo con el HD que es el mayor del subarbol actual
            if (n.getDerecho() != null) {
                //tenemos un HD y vamos a recorrerlo
                listarRangoAux(n.getDerecho(), min, max, lista);
            }
        }else{
            //en caso de que no este entre el rango
           if(min.compareTo(n.getElemento()) > 0 && n.getDerecho() != null) {
                //pregunto si el elemento minimo es mayor que n y si n tiene hijo derecho
                listarRangoAux(n.getDerecho(), min, max, lista);
            }else if(max.compareTo(n.getElemento()) < 0 && n.getIzquierdo() != null) {
                //pregunto si el elemento maximo es menor que n y si n tiene hijo izquierdo
                listarRangoAux(n.getIzquierdo(), min, max, lista);
            }
        }
    }

    public ArbolAVL clone(){
        ArbolAVL clon = new ArbolAVL();
        if (!this.esVacio()) {
            clon.raiz= new NodoAVL(this.raiz.getElemento(), null, null);
            cloneAux(this.raiz, clon.raiz);
        
        }
        return clon;
    }
    private void cloneAux(NodoAVL n, NodoAVL nClon){
        if (n.getIzquierdo() != null) {
            nClon.setIzquierdo(new NodoAVL(n.getIzquierdo().getElemento(), null, null));
            cloneAux(n.getIzquierdo(), nClon.getIzquierdo());
        }
        if (n.getDerecho() != null) {
            nClon.setDerecho(new NodoAVL(n.getDerecho().getElemento(), null, null));
            cloneAux(n.getDerecho(), nClon.getDerecho());
        }
        nClon.recalcularAltura();
    }

    
    //REPASAR Y ANALIZAR tanto el metodo To String como el auxiliar
    @Override
    public String toString() {
        //retornamos un string 
        String retorno = "ARBOL NULO";

        if (this.raiz != null) {
            retorno = auxToString(this.raiz);
        }

        return retorno;
    }

    private String auxToString(NodoAVL raiz) {
        String retorno = "arbol vacio";
        if (raiz != null) {
            //muestra la clave y la altura del nodo
            retorno = raiz.getElemento().toString() + " (alt: " + raiz.getAltura() + ")";   // <-- CAMBIO 1

            //dependiendo si la raiz tiene HI Y HD los agrega o pone un - en caso de que no tangan hijos
            if (raiz.getIzquierdo() != null) {
                retorno += " HI: " + raiz.getIzquierdo().getElemento().toString();          
            } else {
                retorno +=" HI: -";                                                          
            }

            if (raiz.getDerecho() != null) {
                retorno += " HD: " + raiz.getDerecho().getElemento().toString();             
            } else {
                retorno +=" HD: -";                                                         
            }

            retorno +="\n"; //salto de linea

            //recorrido del arbol en preorden: primero el nodo, despues el hijo izquierdo y despues el derecho
            //por eso el primer nodo que se muestra es siempre la raiz
            if (raiz.getIzquierdo() != null) {
                retorno += auxToString(raiz.getIzquierdo());
            }

            if (raiz.getDerecho() != null) {
                retorno +=auxToString(raiz.getDerecho());
            }
        }
        return retorno;
    }

    //otras
        public Comparable obtener(Comparable buscado){
        //devuelve el elemento almacenado en el arbol que es igual (compareTo==0) al buscado, o null si no esta
        Comparable resultado=null;
        if (!this.esVacio()) {
            resultado=obtenerAux(this.raiz, buscado);
        }
        return resultado;
    }
    private Comparable obtenerAux(NodoAVL n, Comparable buscado){
        Comparable resultado=null;
        int aux=buscado.compareTo(n.getElemento());
        if (aux == 0) {
            //es el elemento buscado, devuelvo el que esta guardado en el arbol
            resultado=n.getElemento();
        }else if (aux < 0) {
            if (n.getIzquierdo() != null) {
                resultado=obtenerAux(n.getIzquierdo(), buscado);
            }
        }else{
            if (n.getDerecho() != null) {
                resultado=obtenerAux(n.getDerecho(), buscado);
            }
        }
        return resultado;
    }
}
