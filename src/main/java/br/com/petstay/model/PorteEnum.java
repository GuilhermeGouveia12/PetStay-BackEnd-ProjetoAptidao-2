package br.com.petstay.model;

import java.math.BigDecimal;

/**
 * Porte do cão. Cada porte já carrega o valor da sua diária.
 */
public enum PorteEnum {
    P(new BigDecimal("60.00")),
    M(new BigDecimal("80.00")),
    G(new BigDecimal("100.00"));

    private final BigDecimal valorDiaria;

    PorteEnum(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }
}
