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
        String zona;
        if (this.zonaAnatomica == null) {
            zona = "";
        }
        else {
            zona = this.zonaAnatomica;
        }

        String textoContraste;
        if (this.requiereContraste) {
            textoContraste = "Incluye preparación y revisión previa por uso de medio de contraste.";
        }
        else {
            textoContraste = "Sin uso de medio de Contraste";
        }

        switch (zona){
            case "Abdominal":
                return "Ayuno previo de 6 a 8 horas para disminuir gases; acudir con ropa cómoda." + textoContraste;
            case "Toracica":
                return "Acudir con ropa cómoda y sin objetos metálicos ni joyas en el tórax." + textoContraste;
            case "Articular":
                return "Evitar cremas o lociones en la articulación y acudir con ropa cómoda que facilite el acceso." + textoContraste;
            case "Cardiovascular":
                return "Acudir con ropa cómoda y sin objetos metálicos; mantener medicación habitual salvo indicación médica." + textoContraste;
            default:
                return "Verificar indicaciones específicas según la zona anatómica registrada." + textoContraste;
        }
    }

    @Override
    public int calculoTiempoEntrega() {
        return requiereContraste ? HORAS_CON_PREPARACION : HORAS_SIN_PREPARACION;
    }
}