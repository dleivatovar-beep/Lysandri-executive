package com.lysandri.exception;

public class WebSearchUnavailableException extends RagUnavailableException {
    public enum Motivo { CONEXION, TIEMPO_ESPERA, CUOTA, CREDENCIALES, SERVICIO }
    private final Motivo motivo;
    public WebSearchUnavailableException(String mensaje) { this(mensaje, Motivo.SERVICIO); }
    public WebSearchUnavailableException(String mensaje, Motivo motivo) {
        super(mensaje);
        this.motivo = motivo;
    }
    public Motivo getMotivo() { return motivo; }
}
