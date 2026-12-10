package cl.duoc.tecnofix.model;

import java.util.Arrays;
import java.util.List;

public class Notebook extends OrdenReparacion {

    public static final String TIPO = "Notebook";
    public static final List<String> MANTENCIONES_VALIDAS = Arrays.asList("Preventiva", "Correctiva");

    private int almacenamientoGb;
    private String tipoMantencion;

    public Notebook(String codigo, String fallaReportada, double costoBaseRevision,
                    boolean urgente, Cliente cliente,
                    int almacenamientoGb, String tipoMantencion) {
        this(codigo, fallaReportada, costoBaseRevision, ESTADO_RECIBIDO, urgente, cliente,
                almacenamientoGb, tipoMantencion);
    }

    public Notebook(String codigo, String fallaReportada, double costoBaseRevision,
                    String estado, boolean urgente, Cliente cliente,
                    int almacenamientoGb, String tipoMantencion) {
        super(codigo, fallaReportada, costoBaseRevision, estado, urgente, cliente);
        setAlmacenamientoGb(almacenamientoGb);
        setTipoMantencion(tipoMantencion);
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {
        if (almacenamientoGb < 128 || almacenamientoGb > 4096) {
            throw new IllegalArgumentException("El almacenamiento debe estar entre 128 y 4096 GB.");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public String getTipoMantencion() {
        return tipoMantencion;
    }

    public void setTipoMantencion(String tipoMantencion) {
        if (tipoMantencion == null || !MANTENCIONES_VALIDAS.contains(tipoMantencion)) {
            throw new IllegalArgumentException("El tipo de mantención debe ser Preventiva o Correctiva.");
        }
        this.tipoMantencion = tipoMantencion;
    }

    @Override
    public String getTipoEquipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTotal() {
        double total = getCostoBaseRevision();
        if ("Correctiva".equalsIgnoreCase(tipoMantencion)) {
            total += 20000.0;
        }
        if (almacenamientoGb > 1000) {
            total += 10000.0;
        }
        total += calcularRecargoUrgencia();
        return total;
    }
}
