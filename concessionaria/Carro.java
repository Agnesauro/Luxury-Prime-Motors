package concessionaria;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

public abstract class Carro {

    public static final String DISPONIVEL = "Disponível";
    public static final String VENDIDO = "Vendido";
    public static final String RESERVADO = "Reservado";

    // Filtros aceitos por consultar()
    public static final int FILTRO_TIPO = 1;
    public static final int FILTRO_MARCA = 2;
    public static final int FILTRO_TEXTO = 3;

    private static final ArrayList<Carro> estoque = new ArrayList<>();

    private final int id;
    private final String marca;
    private final String modelo;
    private final String placa;
    private final BigDecimal valor;
    private String status;
    private String msg = "";

    protected Carro(int id, String marca, String modelo, String placa, BigDecimal valor) {
        if (id <= 0) {
            throw new IllegalArgumentException("O id deve ser maior que zero.");
        }
        if (marca == null || marca.isBlank() || modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("Marca e modelo são obrigatórios.");
        }
        String placaFormatada = placa == null ? "" : placa.trim().toUpperCase(Locale.ROOT);
        // Aceita o padrão antigo (ABC1234) e o Mercosul (ABC1D23)
        if (!placaFormatada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new IllegalArgumentException("Placa inválida. Use ABC1234 ou ABC1D23.");
        }
        if (valor == null || valor.setScale(2, RoundingMode.HALF_UP).signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        this.id = id;
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.placa = placaFormatada;
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
        this.status = DISPONIVEL;
    }

    /** Cada subclasse informa o próprio tipo (polimorfismo). */
    public abstract String getTipo();

    // ---------- Estoque ----------

    public static void adicionar(Carro novo) {
        for (Carro carro : estoque) {
            if (carro.id == novo.id) {
                throw new IllegalArgumentException("Já existe um carro com o id " + novo.id + ".");
            }
            if (carro.placa.equals(novo.placa)) {
                throw new IllegalArgumentException("Já existe um carro com a placa " + novo.placa + ".");
            }
        }
        estoque.add(novo);
    }

    public static List<Carro> listarDisponiveis() {
        List<Carro> disponiveis = new ArrayList<>();
        for (Carro carro : estoque) {
            if (carro.isDisponivel()) {
                disponiveis.add(carro);
            }
        }
        return disponiveis;
    }

    /** Busca pelo texto em marca ou modelo, sem diferenciar maiúsculas. */
    public static List<Carro> buscar(String texto) {
        String termo = texto.trim().toLowerCase(Locale.ROOT);
        List<Carro> achados = new ArrayList<>();
        for (Carro carro : listarDisponiveis()) {
            boolean combina = carro.marca.toLowerCase(Locale.ROOT).contains(termo)
                    || carro.modelo.toLowerCase(Locale.ROOT).contains(termo);
            if (!termo.isEmpty() && combina) {
                achados.add(carro);
            }
        }
        return exigirResultado(achados);
    }

    private static List<Carro> filtrarPorTipo(String tipo) {
        List<Carro> achados = new ArrayList<>();
        for (Carro carro : listarDisponiveis()) {
            if (carro.getTipo().equalsIgnoreCase(tipo.trim())) {
                achados.add(carro);
            }
        }
        return exigirResultado(achados);
    }

    private static List<Carro> filtrarPorMarca(String marca) {
        List<Carro> achados = new ArrayList<>();
        for (Carro carro : listarDisponiveis()) {
            if (carro.marca.equalsIgnoreCase(marca.trim())) {
                achados.add(carro);
            }
        }
        return exigirResultado(achados);
    }

    private static List<Carro> exigirResultado(List<Carro> achados) {
        if (achados.isEmpty()) {
            throw new NoSuchElementException("Nenhum carro encontrado.");
        }
        return achados;
    }

    /** Aplica o filtro pedido. Se nada for encontrado, devolve uma lista vazia. */
    public static List<Carro> consultar(int filtro, String termo) {
        try {
            return switch (filtro) {
                case FILTRO_TIPO -> filtrarPorTipo(termo);
                case FILTRO_MARCA -> filtrarPorMarca(termo);
                case FILTRO_TEXTO -> buscar(termo);
                default -> throw new IllegalArgumentException("Filtro inválido.");
            };
        } catch (NoSuchElementException e) {
            return new ArrayList<>();
        }
    }

    public static Carro buscarPorId(int id) {
        for (Carro carro : estoque) {
            if (carro.id == id && carro.isDisponivel()) {
                return carro;
            }
        }
        throw new NoSuchElementException("Nenhum carro encontrado.");
    }

    // ---------- Situação do carro ----------

    public boolean isDisponivel() {
        return DISPONIVEL.equals(status);
    }

    public void marcarComoVendido() {
        exigirDisponivel();
        status = VENDIDO;
    }

    public void marcarComoReservado() {
        exigirDisponivel();
        status = RESERVADO;
    }

    private void exigirDisponivel() {
        if (!isDisponivel()) {
            throw new IllegalStateException("Este carro não está disponível.");
        }
    }

    // ---------- Getters e setter ----------

    public int getId() {
        return id;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public String getPlaca() {
        return placa;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getStatus() {
        return status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    /** Todas as informações, com o valor destacado (msg vem de CashIn). */
    public String getDetalhes() {
        return this + System.lineSeparator() + msg;
    }

    @Override
    public String toString() {
        return id + " | " + getTipo() + " | " + marca + " | " + modelo + " | " + placa;
    }
}
