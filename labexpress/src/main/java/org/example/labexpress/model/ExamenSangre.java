package org.example.labexpress.model;

public class ExamenSangre extends ExamenDomiciliario implements PreparacionExamen {
    private static final int ARANCEL_BASE_SANGRE = 15000;
    private static final int COSTO_POR_TUBO = 2500;
    private static final int TUBOS_MINIMO = 1;
    private static final int TUBOS_MAXIMO = 10;
    private static final int ENTREGA_AYUNO = 24;
    private static final int ENTREGA_SIN_AYUNO = 12;

    private int cantidadTubos;
    private boolean requiereAyuno;

    public ExamenSangre(String codigo, String rutPaciente, String padecimiento, String urgencia,
                        double distanciaTraslado, String fechaSolicitud, int arancelTotal, String estado,
                        int cantidadTubos, boolean requiereAyuno) {
        super(codigo, rutPaciente, padecimiento, urgencia, distanciaTraslado, fechaSolicitud, arancelTotal, estado);
        setCantidadTubos(cantidadTubos);
        setRequiereAyuno(requiereAyuno);
    }

    public int getCantidadTubos() { return cantidadTubos; }

    public void setCantidadTubos(int cantidadTubos) {
        if (cantidadTubos < TUBOS_MINIMO || cantidadTubos > TUBOS_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de tubos debe estar entre 1 y 10.");
        }
        this.cantidadTubos = cantidadTubos;
    }

    public boolean isRequiereAyuno() { return requiereAyuno; }

    @Override
    public void setRequiereAyuno(boolean requiereAyuno) {
        this.requiereAyuno = requiereAyuno;
    }

    @Override
    public boolean siRequiereAyuno(){
        return requiereAyuno;
    }

    @Override
    public int calculoArancelTotal() {
        return ARANCEL_BASE_SANGRE + (cantidadTubos * COSTO_POR_TUBO) + calculoRecargoComun();
    }

    @Override
    public String obtenerIndicaciones() {
        if (requiereAyuno) {
            return "El paciente debe mantener ayuno de 8 a 12 horas previo a la toma de muestra.";
        }
        return "No requiere ayuno previo. Mantener hidratación normal.";
    }

    @Override
    public int calculoTiempoEntrega() {
        return requiereAyuno ? ENTREGA_AYUNO : ENTREGA_SIN_AYUNO;
    }
}