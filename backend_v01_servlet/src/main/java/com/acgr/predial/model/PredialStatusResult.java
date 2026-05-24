package com.acgr.predial.model;

import java.math.BigDecimal;

public class PredialStatusResult {

    private final String codigoCatastral;
    private final String documentoIdentidad;
    private final String nombreContribuyente;
    private final BigDecimal valorDeuda;
    private final String estado;

    public PredialStatusResult(
            String codigoCatastral,
            String documentoIdentidad,
            String nombreContribuyente,
            BigDecimal valorDeuda,
            String estado) {
        this.codigoCatastral = codigoCatastral;
        this.documentoIdentidad = documentoIdentidad;
        this.nombreContribuyente = nombreContribuyente;
        this.valorDeuda = valorDeuda;
        this.estado = estado;
    }

    public String getCodigoCatastral() {
        return codigoCatastral;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public String getNombreContribuyente() {
        return nombreContribuyente;
    }

    public BigDecimal getValorDeuda() {
        return valorDeuda;
    }

    public String getEstado() {
        return estado;
    }
}
