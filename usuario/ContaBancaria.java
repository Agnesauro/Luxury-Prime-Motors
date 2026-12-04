package usuario;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * VERSAO PROVISORIA: o pacote "usuario" ja existe no seu projeto.
 * Este arquivo so esta aqui para o sistema compilar e rodar.
 */
public abstract class ContaBancaria {

    private final int numero;
    private BigDecimal saldo;

    protected ContaBancaria(int numero, BigDecimal saldoInicial) {
        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new IllegalArgumentException("Saldo inicial inválido.");
        }
        this.numero = numero;
        this.saldo = saldoInicial.setScale(2, RoundingMode.HALF_UP);
    }

    public int getNumero() {
        return numero;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void debitar(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0 || valor.compareTo(saldo) > 0) {
            throw new IllegalArgumentException("Débito inválido ou saldo insuficiente.");
        }
        saldo = saldo.subtract(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
