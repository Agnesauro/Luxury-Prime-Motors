package concessionaria;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import usuario.ContaBancaria;
import usuario.Pagamento;

/** Lê o valor, envia a msg, calcula a cobrança e coordena o recebimento. */
public class CashIn {

    public enum Forma { FINANCIAMENTO, CONSORCIO }

    // Valores fictícios, só para o exercício
    private static final BigDecimal PERCENTUAL_ENTRADA = new BigDecimal("0.20");
    private static final BigDecimal JUROS_AO_MES = new BigDecimal("0.015");
    private static final int PARCELAS_FINANCIAMENTO = 48;
    private static final BigDecimal TAXA_ADMINISTRACAO = new BigDecimal("0.15");
    private static final int PARCELAS_CONSORCIO = 60;

    private final ReservaBancaria reserva;
    private final Pagamento pagamento;

    public CashIn(ReservaBancaria reserva, Pagamento pagamento) {
        this.reserva = reserva;
        this.pagamento = pagamento;
    }

    public static String formatar(BigDecimal valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"));
        return "R$ " + new DecimalFormat("#,##0.00", simbolos).format(valor);
    }

    /** Lê o valor do carro e envia a variável msg para a classe Carro. */
    public void lerValor(Carro carro) {
        String msg = ">>> VALOR: " + formatar(carro.getValor()) + " <<<";
        carro.setMsg(msg);
    }

    /** Valor debitado na hora: entrada (financiamento) ou 1ª parcela (consórcio). */
    public BigDecimal calcularCobranca(Carro carro, Forma forma) {
        if (forma == Forma.FINANCIAMENTO) {
            return dinheiro(carro.getValor().multiply(PERCENTUAL_ENTRADA));
        }
        return totalConsorcio(carro)
                .divide(BigDecimal.valueOf(PARCELAS_CONSORCIO), 2, RoundingMode.HALF_UP);
    }

    /** Texto com as condições, exibido antes da confirmação. */
    public String descreverCondicoes(Carro carro, Forma forma) {
        BigDecimal agora = calcularCobranca(carro, forma);

        if (forma == Forma.FINANCIAMENTO) {
            BigDecimal parcela = parcelaPrice(carro.getValor().subtract(agora));
            BigDecimal total = agora.add(parcela.multiply(BigDecimal.valueOf(PARCELAS_FINANCIAMENTO)));
            return "Entrada (debitada agora): " + formatar(agora)
                    + "\nRestante: " + PARCELAS_FINANCIAMENTO + " parcelas de " + formatar(parcela)
                    + "\nTotal do contrato: " + formatar(total);
        }

        BigDecimal total = totalConsorcio(carro);
        // A última parcela absorve a diferença de arredondamento
        BigDecimal ultima = total.subtract(agora.multiply(BigDecimal.valueOf(PARCELAS_CONSORCIO - 1)));
        return "1ª parcela (debitada agora): " + formatar(agora)
                + "\nRestante: " + (PARCELAS_CONSORCIO - 1) + " parcelas, a última de " + formatar(ultima)
                + "\nTotal do contrato: " + formatar(total);
    }

    /** Debita a conta do usuário e, se der certo, credita a loja. */
    public boolean receber(ContaBancaria conta, BigDecimal valor) {
        if (!pagamento.pagar(conta, valor)) {
            return false;
        }
        reserva.creditar(valor);
        return true;
    }

    // Tabela Price: F * i * (1+i)^n / ((1+i)^n - 1)
    private BigDecimal parcelaPrice(BigDecimal financiado) {
        BigDecimal fator = BigDecimal.ONE.add(JUROS_AO_MES).pow(PARCELAS_FINANCIAMENTO);
        return financiado.multiply(JUROS_AO_MES).multiply(fator)
                .divide(fator.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal totalConsorcio(Carro carro) {
        return dinheiro(carro.getValor().multiply(BigDecimal.ONE.add(TAXA_ADMINISTRACAO)));
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
