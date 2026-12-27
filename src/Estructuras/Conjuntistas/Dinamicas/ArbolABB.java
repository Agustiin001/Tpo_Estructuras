package Estructuras.Conjuntistas.Dinamicas;

import Estructuras.Lineales.Dinamicas.Lista;

public class ArbolABB {
    private NodoABB raiz;

    public ArbolABB(){
        this.raiz=null;
    }

    public boolean insertar(Comparable elemento){
        boolean exito = true;
        if(this.esVacio()){
            //si el arbol esta vacio entonces lo inserto en la raiz
            this.raiz= new NodoABB(elemento);
        }else{
            exito=insertarAux(this.raiz, elemento);
        }
        return exito;
    }
    private boolean insertarAux(NodoABB n, Comparable elemento){
        boolean exito=true;
        if (elemento.compareTo(n.getElemento()) == 0) {
            //si comparando el elemento con el elemento n da 0 quiere decir que el elemento ya existe dentro del arbol
            exito=false;
        }else if(elemento.compareTo(n.getElemento())<0){
            //el elemento es menor que n
            //busco si tiene hijo izquierdo o no
            if(n.getIzquierdo() != null){
                //si tiene hijo izquierdo, bajo de manera recursiva a ese hijo
                exito = insertarAux(n.getIzquierdo(), elemento);
            }else{
                //si no tiene hijo izquierdo inserto el elemento 
                n.setIzquierdo(new NodoABB(elemento));
            }

        }else{
            //el elemento es mayor que n y aplico el mismo razonamiento pero con el lado derecho
            if(n.getDerecho() != null){
                exito = insertarAux(n.getDerecho(), elemento);
            }else{
                n.setDerecho(new NodoABB(elemento));
            }
        }
        return exito;
    }

    public boolean eliminar(Comparable elemento){
        boolean exito=false;

        if (this.pertenece(elemento)) {
            //para que el elemento sea eliminado, el elemento deberia existir en el arbol, si pertenece el arbol no esta vacio
            exito=eliminarAux(this.raiz, elemento, null); //el primer padre sera nulo porque entramos en la raiz
            
        }
        return exito;
    }
    private boolean eliminarAux(NodoABB n, Comparable buscado, NodoABB padre){
        boolean resultado;
        if (buscado.compareTo(n.getElemento()) == 0) {
            int hijos=calcularHijos(n);
            if(padre==null){
                //caso especial en donde el metodo a eliminar sea la raiz
                switch (hijos) {
                    case 0: this.raiz=null; break; //caso que no tiene hijos entonces solo se borra el nodo
                    case 1: 
                        if (n.getIzquierdo()!=null) {
                            this.raiz=n.getIzquierdo();
                            
                        }else{
                            this.raiz=n.getDerecho();
                        }
                        break;

                    case 2: eliminarMetodo3(n); break;
                }
            }
            else{
                switch (hijos) {
                    case 0:eliminarMetodo1(padre, n); break;
                    case 1:eliminarMetodo2(padre, n); break;
                    case 2:eliminarMetodo3(n); break;
                }
            }
          resultado=true;

        }else{
            //recorro el arbol en busca del elemento
            if (buscado.compareTo(n.getElemento()) <0) {
                resultado = eliminarAux(n.getIzquierdo(), buscado, n);
            }else{
                resultado = eliminarAux(n.getDerecho(), buscado, n);
            }
        }
        return resultado;
    }
    
    private void eliminarMetodo1(NodoABB padre, NodoABB hijo){
        //el caso en el cual se elimina una hoja que seria hijo
        if (padre.getIzquierdo() == hijo) {
            //comparo los nodos directamente (si el padre no tiene hijo izquierdo da false y no hay error)
            //el elemento a eliminar es el hijo izquierdo
            padre.setIzquierdo(null);
        }else{
            //el elemento a eliminar es el hijo derecho
            padre.setDerecho(null);
        }
    }
    
    private void eliminarMetodo2(NodoABB padre, NodoABB hijo){
        //metodo el cual el nodo a eliminar tiene un hijo
         if (padre.getIzquierdo() == hijo) {
            //el elemento a eliminar es el hijo izquierdo
            if(hijo.getIzquierdo()!=null){
                //preguto si el nodo a eliminar tiene hijo izquiero para conectarlo directamente al padre
                padre.setIzquierdo(hijo.getIzquierdo());
            }else{
                //si no tiene hijo izquierdo entonces el hijo es derecho
                padre.setIzquierdo(hijo.getDerecho());
            }
        }else{

           if(hijo.getIzquierdo()!=null){
                
                padre.setDerecho(hijo.getIzquierdo());
            }else{
                
                padre.setDerecho(hijo.getDerecho());
            }
        }

    }
    private void eliminarMetodo3( NodoABB hijo){
        //metodo el cual el nodo a eliminar tiene 2 hijos y hay que reemplazarlo
        NodoABB nodo=buscarCandidato(hijo.getDerecho());
        hijo.setElemento(nodo.getElemento());
        NodoABB padre;
        if (nodo.equals(hijo.getDerecho())) {
            padre=hijo;
        }else{
            padre=buscarPadre(hijo.getDerecho());
        }

        //ahora eliminamos al candidato que tendra como maximo 1 hijo
        if (calcularHijos(nodo)== 0) {
            //el elemento a eliminar es el candidato, asique paso el padre del candidato y el mismo candidato
            eliminarMetodo1(padre, nodo);
        }else{
            eliminarMetodo2(padre, nodo);
        }
        
    }
    private NodoABB buscarPadre(NodoABB n){
        //metodo que buscara el padre del elemento minimo
        NodoABB padre=n;
        NodoABB actual=n.getIzquierdo();
        
        while(actual.getIzquierdo() != null){
            //bajara asta que actual sea nulo
            padre=actual;//guardara el padre de actual
            actual=actual.getIzquierdo();
        }
        return padre;
    }
    private NodoABB buscarCandidato(NodoABB nodo){
        //busco al minimo del subArbol derecho que es el nodo de mas a la izquierda
        NodoABB candidato=nodo;
        while (candidato.getIzquierdo() != null) { 
            candidato=candidato.getIzquierdo();
        }
        return candidato;
    }
    private int calcularHijos(NodoABB n){
        int cant=0;
        if (n.getIzquierdo()!=null) {
            cant++;
        }
        if(n.getDerecho() != null){
            cant++;
        }
        return cant;
    }
    public boolean pertenece(Comparable elemento){
        boolean resultado=false;
        if (!this.esVacio()) {
            //si el arbol no esta vacio busco usando un metodo privado auxiliar 
            resultado=perteneceAux(this.raiz, elemento);
        }
        return resultado;
    }
    private boolean perteneceAux(NodoABB n, Comparable buscado){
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
    private Comparable buscarMinimo(NodoABB n){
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
    
    private Comparable buscarMaximo(NodoABB n){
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
    public Lista listar(){
        Lista lista = new Lista();
        if(!this.esVacio()){
            listarAux(this.raiz, lista);
        }
        return lista;
    }
    private void listarAux(NodoABB n, Lista lis){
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

    private void listarRangoAux(NodoABB n,Comparable min, Comparable max, Lista lista) {
        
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
        } else {
            //en caso de que no este entre el rango
           if (min.compareTo(n.getElemento()) > 0 && n.getDerecho() != null) {
                //pregunto si el elemento minimo es mayor que n y si n tiene hijo derecho
                listarRangoAux(n.getDerecho(), min, max, lista);
            } else if (max.compareTo(n.getElemento()) < 0 && n.getIzquierdo() != null) {
                //pregunto si el elemento maximo es menor que n y si n tiene hijo izquierdo
                listarRangoAux(n.getIzquierdo(), min, max, lista);
            }
        }
    }

    

    public boolean esVacio(){
        return this.raiz==null;
    }
    public void vaciar(){
        this.raiz=null;
    }

    public ArbolABB clone(){
        ArbolABB clon = new ArbolABB();
        if (!this.esVacio()) {
            clon.raiz= new NodoABB(this.raiz.getElemento(), null, null);
            cloneAux(this.raiz, clon.raiz);
        
        }
        return clon;
    }
     private void cloneAux(NodoABB n, NodoABB nClon){
        if (n != null) {
                if (n.getIzquierdo() != null ) {
                    //la raiz n tiene hijo izquierdo. por lo que lo tengo que agregar el mismo hijo en la raiz nClon
                    nClon.setIzquierdo(new NodoABB(n.getIzquierdo().getElemento()));
                    //llamo recursivamente con ese hijo izquierdo de n
                    cloneAux(n.getIzquierdo(), nClon.getIzquierdo());
                }

                //lado derecho
                if (n.getDerecho() != null) {
                    nClon.setDerecho(new NodoABB(n.getDerecho().getElemento()));
                    cloneAux(n.getDerecho(), nClon.getDerecho());
                }
        }
    }

    /* 
    @Override
     public String toString() {
        //retornamos un string 
        String retorno = "";

        if (this.raiz != null) {
            retorno = auxToString(this.raiz);
        }

        return retorno;
    }*/

     private String auxToString(NodoABB raiz) {
        String retorno = "";
        if (raiz != null) {
            retorno = raiz.getElemento().toString() + "->";

            //dependiendo si la raiz tiene HI Y HD los agrega o pone un - en caso de que no tangan hijos
            if (raiz.getIzquierdo() != null) {
                retorno += " HI:" + raiz.getIzquierdo().getElemento().toString();
            } else {
                retorno +=" HI:-";
            }

            if (raiz.getDerecho() != null) {
                retorno += " HD:" + raiz.getDerecho().getElemento().toString();
            } else {
                retorno +=" HD:-";
            }

            retorno +="\n"; //salto de linea

            //recorrido del arbol
            //en caso de que exista hijo izquierdo baja recursivamente
            if (raiz.getIzquierdo() != null) {
                retorno += auxToString(raiz.getIzquierdo());
            }

            //en caso de que exista hijo derecho baja recursivamente
            if (raiz.getDerecho() != null) {
                retorno +=auxToString(raiz.getDerecho());
            }
        }
        return retorno;
    }


}
