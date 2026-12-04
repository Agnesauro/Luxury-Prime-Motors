package usuario;

import java.math.BigDecimal;

/* VERSAO PROVISORIA: substitua pela sua classe. */
public class Pagamento {

    /** Confere o saldo e debita. Retorna false sem alterar nada se não der. */
    public boolean pagar(ContaBancaria conta, BigDecimal valor) {
        if (valor.signum() <= 0 || conta.getSaldo().compareTo(valor) < 0) {
            return false;
        }
        conta.debitar(valor);
        return true;
    }
}
