package concessionaria;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import usuario.Banco;
import usuario.ContaBancaria;
import usuario.ContaCorrente;

/** Única classe que lê o teclado e exibe os menus. */
public class InterfaceC {

    // Ao criar uma nova subclasse de Carro, inclua aqui e em criarCarro()
    private static final String[] TIPOS = { "Hatch", "Sedan", "SUV" };

    private final Scanner scanner;
    private final CashIn cashIn;
    private final ReservaBancaria reserva;
    private final Banco banco;
    private String nomeCliente;
    private ContaBancaria conta;

    public InterfaceC(Scanner scanner, CashIn cashIn, ReservaBancaria reserva, Banco banco) {
        this.scanner = scanner;
        this.cashIn = cashIn;
        this.reserva = reserva;
        this.banco = banco;
    }

    public void exibirMenu() {
        identificarCliente();
        boolean executando = true;
        while (executando) {
            System.out.println("\n===== CONCESSIONÁRIA =====");
            System.out.println("Cliente: " + nomeCliente
                    + " | Saldo: " + CashIn.formatar(conta.getSaldo()));
            System.out.println("1 - Escolher o carro");
            System.out.println("2 - Adicionar novo carro");
            System.out.println("3 - Listar filtros");
            System.out.println("4 - Faturamento da loja");
            System.out.println("0 - Sair do programa");

            try {
                switch (lerInteiro("Opção: ")) {
                    case 1 -> escolherCarro();
                    case 2 -> adicionarCarro();
                    case 3 -> listarFiltros();
                    case 4 -> mostrarFaturamento();
                    case 0 -> executando = false;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                // Precisa vir antes de IllegalArgumentException (é filha dela)
                System.out.println("Digite um número válido.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println("Programa encerrado.");
    }

    // ---------- Identificação do cliente ----------

    private void identificarCliente() {
        System.out.println("\n===== BEM-VINDO À CONCESSIONÁRIA =====");

        nomeCliente = lerTexto("Nome do cliente: ");
        while (nomeCliente.isEmpty()) {
            System.out.println("O nome não pode ficar em branco.");
            nomeCliente = lerTexto("Nome do cliente: ");
        }

        BigDecimal saldo = null;
        while (saldo == null) {
            try {
                saldo = lerValor("Saldo em conta (ex.: 25000,00): ");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }

        banco.adicionarConta(new ContaCorrente(1, saldo));
        conta = banco.buscarConta(1);

        System.out.println("\nOlá, " + nomeCliente + "! Seu saldo é "
                + CashIn.formatar(conta.getSaldo()) + ".");
    }

    // ---------- Opção 1 ----------

    private void escolherCarro() {
        List<Carro> disponiveis = Carro.listarDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum carro disponível.");
            return;
        }
        System.out.println("\n--- Carros disponíveis ---");
        imprimir(disponiveis);

        System.out.println("\n1 - Listar filtros");
        System.out.println("2 - Selecionar id do carro");
        System.out.println("0 - Voltar");

        switch (lerInteiro("Opção: ")) {
            case 1 -> {
                System.out.println("\n1 - Adicionar filtro por tipo");
                System.out.println("2 - Adicionar filtro por marca");
                System.out.println("3 - Buscar por texto (marca ou modelo)");
                System.out.println("0 - Voltar");
                int filtro = lerInteiro("Filtro: ");
                if (filtro != 0 && aplicarFiltro(filtro)) {
                    selecionarCarro(); // depois de filtrar, volta para a seleção do id
                }
            }
            case 2 -> selecionarCarro();
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    /** Mostra o resultado do filtro. Retorna true se encontrou algum carro. */
    private boolean aplicarFiltro(int filtro) {
        String termo = switch (filtro) {
            case Carro.FILTRO_TIPO -> escolherTipo();
            case Carro.FILTRO_MARCA -> lerTexto("Marca: ");
            case Carro.FILTRO_TEXTO -> lerTexto("Digite o nome: ");
            default -> throw new IllegalArgumentException("Filtro inválido.");
        };

        List<Carro> achados = Carro.consultar(filtro, termo);
        if (achados.isEmpty()) {
            System.out.println("Nenhum carro encontrado.");
            return false;
        }
        System.out.println("\n--- Resultado ---");
        imprimir(achados);
        return true;
    }

    private void selecionarCarro() {
        int id = lerInteiro("\nId do carro (0 para voltar): ");
        if (id != 0) {
            comprar(id);
        }
    }

    private void comprar(int id) {
        Carro carro = Carro.buscarPorId(id);
        cashIn.lerValor(carro);
        System.out.println("\n" + carro.getDetalhes());
        System.out.println("Situação: " + carro.getStatus());

        System.out.println("\n1 - Realizar pagamento");
        System.out.println("0 - Voltar");
        int opcao = lerInteiro("Opção: ");
        if (opcao != 1) {
            if (opcao != 0) {
                System.out.println("Opção inválida.");
            }
            return;
        }

        System.out.println("\n1 - Financiamento");
        System.out.println("2 - Consórcio");
        System.out.println("0 - Voltar");
        CashIn.Forma forma;
        switch (lerInteiro("Forma de pagamento: ")) {
            case 1 -> forma = CashIn.Forma.FINANCIAMENTO;
            case 2 -> forma = CashIn.Forma.CONSORCIO;
            case 0 -> {
                return;
            }
            default -> {
                System.out.println("Opção inválida.");
                return;
            }
        }

        System.out.println("\n" + cashIn.descreverCondicoes(carro, forma));
        System.out.println("Seu saldo: " + CashIn.formatar(conta.getSaldo()));
        if (!lerTexto("Confirmar? (S/N): ").equalsIgnoreCase("S")) {
            System.out.println("Compra cancelada.");
            return;
        }

        BigDecimal cobranca = cashIn.calcularCobranca(carro, forma);
        if (!cashIn.receber(conta, cobranca)) {
            System.out.println("Saldo insuficiente. Nada foi alterado.");
            return;
        }

        if (forma == CashIn.Forma.FINANCIAMENTO) {
            carro.marcarComoVendido();
        } else {
            carro.marcarComoReservado();
        }
        System.out.println("Pagamento aprovado! Carro " + carro.getStatus().toLowerCase() + ".");
        System.out.println("Novo saldo: " + CashIn.formatar(conta.getSaldo()));
    }

    // ---------- Opção 2 ----------

    private void adicionarCarro() {
        System.out.println("\n--- Novo carro ---");
        int id = lerInteiro("Id: ");
        String tipo = escolherTipo();
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        String placa = lerTexto("Placa: ");
        BigDecimal valor = lerValor("Valor (ex.: 85000,00): ");

        Carro.adicionar(criarCarro(tipo, id, marca, modelo, placa, valor));
        System.out.println("Carro cadastrado com sucesso.");
    }

    private Carro criarCarro(String tipo, int id, String marca, String modelo,
                             String placa, BigDecimal valor) {
        return switch (tipo) {
            case "Hatch" -> new Hatch(id, marca, modelo, placa, valor);
            case "Sedan" -> new Sedan(id, marca, modelo, placa, valor);
            case "SUV" -> new SUV(id, marca, modelo, placa, valor);
            default -> throw new IllegalArgumentException("Tipo inválido.");
        };
    }

    // ---------- Opção 3 ----------

    private void listarFiltros() {
        System.out.println("\n1 - Por tipo (Hatch, Sedan, SUV)");
        System.out.println("2 - Por marca");
        System.out.println("0 - Voltar");
        switch (lerInteiro("Filtro: ")) {
            case 1 -> aplicarFiltro(Carro.FILTRO_TIPO);
            case 2 -> aplicarFiltro(Carro.FILTRO_MARCA);
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    // ---------- Opção 4 ----------

    private void mostrarFaturamento() {
        System.out.println("\n--- Faturamento da loja ---");
        System.out.println("Faturamento total: " + CashIn.formatar(reserva.getFaturamento()));
        lerTexto("\nPressione Enter para voltar ao menu...");
    }

    // ---------- Leitura e apoio ----------

    private String escolherTipo() {
        for (int i = 0; i < TIPOS.length; i++) {
            System.out.println((i + 1) + " - " + TIPOS[i]);
        }
        int opcao = lerInteiro("Tipo: ");
        if (opcao < 1 || opcao > TIPOS.length) {
            throw new IllegalArgumentException("Tipo inválido.");
        }
        return TIPOS[opcao - 1];
    }

    private void imprimir(List<Carro> carros) {
        System.out.println("ID | TIPO | MARCA | MODELO | PLACA");
        for (Carro carro : carros) {
            System.out.println(carro);
        }
    }

    private String lerTexto(String rotulo) {
        System.out.print(rotulo);
        if (!scanner.hasNextLine()) {
            // Entrada fechada (Ctrl+D / Ctrl+Z): encerra em vez de repetir o menu para sempre
            System.out.println("\nEntrada encerrada.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String rotulo) {
        return Integer.parseInt(lerTexto(rotulo));
    }

    /** Aceita 85000, 85000,00, 85000.00, 85.000 e 85.000,00. */
    private BigDecimal lerValor(String rotulo) {
        String texto = lerTexto(rotulo);
        if (texto.matches("\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?")) {
            texto = texto.replace(".", "");
        } else if (!texto.matches("\\d+([.,]\\d{1,2})?")) {
            throw new NumberFormatException("Valor inválido.");
        }
        return new BigDecimal(texto.replace(",", "."));
    }
}