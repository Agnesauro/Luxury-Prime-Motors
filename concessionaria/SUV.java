package concessionaria;

import java.math.BigDecimal;

public class SUV extends Carro {

    public SUV(int id, String marca, String modelo, String placa, BigDecimal valor) {
        super(id, marca, modelo, placa, valor);
    }

    @Override
    public String getTipo() {
        return "SUV";
    }
}
