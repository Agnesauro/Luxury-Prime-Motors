package concessionaria;

import java.math.BigDecimal;

public class Hatch extends Carro {

    public Hatch(int id, String marca, String modelo, String placa, BigDecimal valor) {
        super(id, marca, modelo, placa, valor);
    }

    @Override
    public String getTipo() {
        return "Hatch";
    }
}
