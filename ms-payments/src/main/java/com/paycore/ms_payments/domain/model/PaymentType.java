package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

public enum PaymentType {

    DEBITO("VD", "Venta Debito"),
    CREDITO("VN", "Venta Normal (Credito)"),
    CREDITO_CUOTAS("VC", "Venta en Cuotas"),
    SIN_INTERES_3_CUOTAS("SI", "3 Cuotas Sin Interes"),
    SIN_INTERES_2_CUOTAS("S2", "2 Cuotas Sin Interes"),
    SIN_INTERES_NO_CONCILIADA("NC", "Cuotas Sin Interes No Conciliada");

    private final String code;
    private final String description;

    PaymentType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String code() {
        return code;
    }

    public String description() {
        return description;
    }

    public static PaymentType fromCode(String code) {
        if (code == null) {
            return null;
        }
        String normalized = code.trim().toUpperCase();
        for (PaymentType type : values()) {
            if (type.code.equals(normalized)) {
                return type;
            }
        }
        throw new InvalidPaymentException("Codigo de tipo de pago desconocido: " + code);
    }
}
