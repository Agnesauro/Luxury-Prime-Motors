package concessionaria;

import java.math.BigDecimal;
import java.util.Scanner;
import usuario.Banco;
import usuario.Pagamento;

public class Main {

    public static void main(String[] args) {
        // O nome e o saldo do cliente são pedidos pela InterfaceC
        Banco banco = new Banco();

        carregarCarros();

        ReservaBancaria reserva = new ReservaBancaria();
        CashIn cashIn = new CashIn(reserva, new Pagamento());

        try (Scanner scanner = new Scanner(System.in)) {
            new InterfaceC(scanner, cashIn, reserva, banco).exibirMenu();
        }
    }

    // Dados fictícios
    private static void carregarCarros() {
        Carro.adicionar(new Hatch(1, "Fiat", "Argo", "BRA2E19", new BigDecimal("82000")));
        Carro.adicionar(new Hatch(2, "Chevrolet", "Onix", "KXY4521", new BigDecimal("89000")));
        Carro.adicionar(new SUV(3, "Jeep", "Compass", "RIO3A45", new BigDecimal("180000")));
        Carro.adicionar(new SUV(4, "Hyundai", "Creta", "LPQ7B88", new BigDecimal("135000")));
        Carro.adicionar(new Sedan(5, "Toyota", "Corolla", "ABC1D23", new BigDecimal("100000")));
        Carro.adicionar(new Sedan(6, "Honda", "City", "MNO5678", new BigDecimal("118000")));
    }
}