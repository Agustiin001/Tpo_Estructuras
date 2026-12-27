package Dominio;

import java.util.Objects;

/*Clase auxiliar utilizada como KEY en el HashMap de tuberías.
  Representa un par único (Origen, Destino).*/
public class ClaveTuberia {
    

    private String nom1;
    private String nom2;

    public ClaveTuberia(String nom1, String nom2) {
        this.nom1 = nom1;
        this.nom2 = nom2;
    }

    public String getNom1() {
        return this.nom1;
    }

    public String getNom2() {
        return this.nom2;
    }

    /*Sobreescritura obligatoria para uso en HashMap.
    Dos claves son iguales si sus strings origen y destino coinciden.*/
    @Override
    public boolean equals(Object obj) {
        boolean sonIguales = false;
        if (this == obj) {
            sonIguales = true;
        } else {
            if (obj != null && this.getClass() == obj.getClass()) {
                ClaveTuberia otraClave = (ClaveTuberia) obj;
                sonIguales = Objects.equals(this.nom1, otraClave.nom1) &&
                        Objects.equals(this.nom2, otraClave.nom2);
            }
        }
        return sonIguales;
    }

    public String toString() {
        return this.nom1 + " - " + this.nom2;
    }

    /**
     * Genera un hash único basado en los dos nombres.
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.nom1, this.nom2);
    }

}
