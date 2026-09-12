package ar.edu.utn.frba.ddsi.utils;

public class GeneradorIDSecuencial {

    private long siguiente;

    public GeneradorIDSecuencial() {
        this(1L);
    }

    public GeneradorIDSecuencial(long valorInicial) {
        this.siguiente = valorInicial;
    }

    public long siguiente() {
        return siguiente++;
    }

}
