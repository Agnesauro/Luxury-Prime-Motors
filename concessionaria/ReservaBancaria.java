package concessionaria;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Caixa da loja: acumula o que foi efetivamente recebido. */
public class ReservaBancaria {

    private BigDecimal total = BigDecimal.ZERO.setScale(2);

    public void creditar(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Crédito inválido.");
        }
        total = total.add(valor).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getFaturamento() {
        return total;
    }
}
