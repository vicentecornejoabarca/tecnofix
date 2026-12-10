package cl.duoc.tecnofix.model;

public interface Priorizable {

    double RECARGO_URGENCIA = 12000.0;

    boolean isUrgente();

    void setUrgente(boolean urgente);

    double calcularRecargoUrgencia();
}
