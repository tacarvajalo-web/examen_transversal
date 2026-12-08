package org.example.labexpress.model;

public class ExamenImagenologia extends ExamenDomiciliario {
    private static final int ARANCEL_BASE_IMAGENOLOGIA = 35000;
    private static final int RECARGO_CONTRASTE = 10000;
    private static final int HORAS_CON_PREPARACION = 24;
    private static final int HORAS_SIN_PREPARACION = 12;

    private String zonaAnatomica;
    private boolean requiereContraste;

    public ExamenImagenologia(String codigo, String rutPaciente, String padecimiento, String urgencia,
                              double distanciaTraslado, String fechaSolicitud, int arancelTotal, String estado,
                              String zonaAnatomica, boolean requiereContraste) {
        super(codigo, rutPaciente, padecimiento, urgencia, distanciaTraslado, fechaSolicitud, arancelTotal, estado);
        setZonaAnatomica(zonaAnatomica);
        this.requiereContraste = requiereContraste;
    }

    public String getZonaAnatomica() { return zonaAnatomica; }

    public void setZonaAnatomica(String zonaAnatomica) {
        if (zonaAnatomica == null || zonaAnatomica.isBlank()) {
            throw new IllegalArgumentException("La zona anatómica no puede estar vacía.");
        }
        String z = zonaAnatomica.trim();
        boolean valida = z.equals("Abdominal") || z.equals("Torácica")
                || z.equals("Articular") || z.equals("Cardiovascular");
        if (!valida) {
            throw new IllegalArgumentException("Zona anatómica no válida. Use: Abdominal, Torácica, Articular o Cardiovascular.");
        }
        this.zonaAnatomica = z;
    }

    public boolean isRequiereContraste() { return requiereContraste; }

    public void setRequiereContraste(boolean requiereContraste) {
        this.requiereContraste = requiereContraste;
    }

    @Override
    public int calculoArancelTotal() {
        int total = ARANCEL_BASE_IMAGENOLOGIA + calculoRecargoComun();
        if (requiereContraste) {
            total += RECARGO_CONTRASTE;
        }
        return total;
    }

    @Override
    public String obtenerIndicaciones() {
        if (requiereContraste) {
            return "Requiere ayuno de 6 a 8 horas y examen de creatinina vigente por administración de medio de contraste.";
        }
        return "Usar ropa cómoda y retirar objetos metálicos en la zona " + zonaAnatomica.toLowerCase() + ".";
    }

    @Override
    public int calculoTiempoEntrega() {
        return requiereContraste ? HORAS_CON_PREPARACION : HORAS_SIN_PREPARACION;
    }
}