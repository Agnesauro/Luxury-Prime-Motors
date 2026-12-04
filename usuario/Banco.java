package usuario;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/* VERSAO PROVISORIA: substitua pela sua classe. */
public class Banco {

    private final ArrayList<ContaBancaria> contas = new ArrayList<>();

    public void adicionarConta(ContaBancaria conta) {
        contas.add(conta);
    }

    public ContaBancaria buscarConta(int numero) {
        for (ContaBancaria conta : contas) {
            if (conta.getNumero() == numero) {
                return conta;
            }
        }
        throw new NoSuchElementException("Conta não encontrada.");
    }
}
