package cl.duoc.tecnofix.model;

import java.util.Arrays;
import java.util.List;

public class Smartphone extends OrdenReparacion {

    public static final String TIPO = "Smartphone";
    public static final List<String> SISTEMAS_VALIDOS = Arrays.asList("Android", "iOS");

    private String sistemaOperativo;
    private boolean requiereCambioPantalla;

    public Smartphone(String codigo, String fallaReportada, double costoBaseRevision,
                      boolean urgente, Cliente cliente,
                      String sistemaOperativo, boolean requiereCambioPantalla) {
        this(codigo, fallaReportada, costoBaseRevision, ESTADO_RECIBIDO, urgente, cliente,
                sistemaOperativo, requiereCambioPantalla);
    }

    public Smartphone(String codigo, String fallaReportada, double costoBaseRevision,
                      String estado, boolean urgente, Cliente cliente,
                      String sistemaOperativo, boolean requiereCambioPantalla) {
        super(codigo, fallaReportada, costoBaseRevision, estado, urgente, cliente);
        setSistemaOperativo(sistemaOperativo);
        setRequiereCambioPantalla(requiereCambioPantalla);
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        if (sistemaOperativo == null || !SISTEMAS_VALIDOS.contains(sistemaOperativo)) {
            throw new IllegalArgumentException("El sistema operativo debe ser Android o iOS.");
        }
        this.sistemaOperativo = sistemaOperativo;
    }

    public boolean isRequiereCambioPantalla() {
        return requiereCambioPantalla;
    }

    public void setRequiereCambioPantalla(boolean requiereCambioPantalla) {
        this.requiereCambioPantalla = requiereCambioPantalla;
    }

    @Override
    public String getTipoEquipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTotal() {
        double total = getCostoBaseRevision();
        if ("iOS".equalsIgnoreCase(sistemaOperativo)) {
            total += 15000.0;
        }
        if (requiereCambioPantalla) {
            total += 35000.0;
        }
        total += calcularRecargoUrgencia();
        return total;
    }
}
