package org.example.labexpress.model;

public class ExamenSangre extends ExamenDomiciliario implements PreparacionExamen{
    public static final String TIPO = "Examen de Sangre";
    private static final int ARANCEL_BASE = 15000;
    private static final int COSTO_POR_TUBO = 2500;
    private static final int TUBOS_MINIMO = 1;
    private static final int TUBOS_MAXIMO = 10;

    private int cantidadTubos;
    private boolean requiereAyuno;

    public ExamenSangre(int id, String codigo, String padecimiento, String urgencia, double distanciaTraslado, String estado, int cantidadTubos, boolean requiereAyuno) {
        super(id, codigo, padecimiento, urgencia, distanciaTraslado, estado);
        this.cantidadTubos = cantidadTubos;
        this.requiereAyuno = requiereAyuno;
    }

    public int getCantidadTubos() {
        return cantidadTubos;
    }

    public void setCantidadTubos(int cantidadTubos) {
        if (cantidadTubos < TUBOS_MINIMO || cantidadTubos > TUBOS_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de tubos  debe estar entre 1 y 10.");
        }
        this.cantidadTubos = cantidadTubos;
    }

    public boolean isRequiereAyuno() {
        return requiereAyuno;
    }

    public void setRequiereAyuno(boolean requiereAyuno) {
        this.requiereAyuno = requiereAyuno;
    }
    @Override
    public int calculoRecargoComun(){

    }
}
