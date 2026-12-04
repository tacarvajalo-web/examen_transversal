package org.example.labexpress.model;

public class ExamenMicrobiologico extends ExamenDomiciliario{
    private static final int ARANCEL_BASE_MICROBIOLOGIA = 25000;


    public ExamenMicrobiologico(int id, String codigo, String padecimiento, String urgencia, double distanciaTraslado, String estado) {
        super(id, codigo, padecimiento, urgencia, distanciaTraslado, estado);
    }

}
