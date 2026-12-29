package Interfaz;

import Sistema.TransporteAgua;

public class Main {
    public static void main(String[] args){
        TransporteAgua sistema=new TransporteAgua();
        Menu menu=new Menu(sistema);
        menu.iniciar();
    }
}