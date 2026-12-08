package org.example.labexpress.model;

public class ExamenMicrobiologico extends ExamenDomiciliario {
    private static final int ARANCEL_BASE_MICROBIOLOGIA = 25000;
    private static final int HORAS_INCUBACION_MINIMA = 12;
    private static final int HORAS_INCUBACION_MAXIMA = 168;
    private static final int RECARGO_INCUBACION = 5000;
    private static final int UMBRAL_HORAS_INCUBACION = 48;
    private static final int MARGEN_ENTREGA_HORAS = 2;

    private String tipoMuestra;
    private int horasIncubacion;

    public ExamenMicrobiologico(String codigo, String rutPaciente, String padecimiento, String urgencia,
                                double distanciaTraslado, String fechaSolicitud, int arancelTotal, String estado,
                                String tipoMuestra, int horasIncubacion) {
        super(codigo, rutPaciente, padecimiento, urgencia, distanciaTraslado, fechaSolicitud, arancelTotal, estado);
        setTipoMuestra(tipoMuestra);
        setHorasIncubacion(horasIncubacion);
    }

    public String getTipoMuestra() { return tipoMuestra; }

    public void setTipoMuestra(String tipoMuestra) {
        if (tipoMuestra == null || tipoMuestra.isBlank()) {
            throw new IllegalArgumentException("El tipo de muestra no puede estar vacío.");
        }
        String m = tipoMuestra.trim();
        boolean valida = m.equals("Hisopado") || m.equals("Orina")
                || m.equals("Secreción") || m.equals("Secrecion") || m.equals("Tejido");
        if (!valida) {
            throw new IllegalArgumentException("Tipo de muestra no válido. Use: Hisopado, Orina, Secreción o Tejido.");
        }
        this.tipoMuestra = m.equals("Secrecion") ? "Secreción" : m;
    }

    public int getHorasIncubacion() { return horasIncubacion; }

    public void setHorasIncubacion(int horasIncubacion) {
        if (horasIncubacion < HORAS_INCUBACION_MINIMA || horasIncubacion > HORAS_INCUBACION_MAXIMA) {
            throw new IllegalArgumentException("Las horas de incubación deben estar entre 12 y 168.");
        }
        this.horasIncubacion = horasIncubacion;
    }

    @Override
    public int calculoArancelTotal() {
        int total = ARANCEL_BASE_MICROBIOLOGIA + calculoRecargoComun();
        if (horasIncubacion > UMBRAL_HORAS_INCUBACION) {
            total += RECARGO_INCUBACION;
        }
        return total;
    }

    @Override
    public String obtenerIndicaciones() {
        String muestra;
        if(tipoMuestra == null){
            muestra = "";
        }
        else{
            muestra = tipoMuestra.trim();
        }
        return switch (muestra) {
            case "Hisopado" ->
                    "Evitar enjuagues, colutorios o aplicación de productos locales antes de la toma de muestra, mantener frasco o medio estéril";
            case "Orina" ->
                    "Realizar higiene previa, recolectar segundo chorro en frasco estéril y entregar o refrigerar según indicación.";
            case "Secrecion" ->
                    "No aplicar cremas, pomadas ni antisépticos en la zona antes de tomar la muestra; evitar antibióticos previos si no están indicados.";
            case "Tejido" ->
                    "Mantener la muestra en envase estéril sellado y rotulado, evitando contaminación y respetando el traslado indicado.";
            default ->
                    "Recolectar la muestra en envase estéril rotulado y seguir las instrucciones del protocolo clínico.";
        };
    }

    @Override
    public int calculoTiempoEntrega() {
        return horasIncubacion + MARGEN_ENTREGA_HORAS;
    }
}