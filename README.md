# Luxury Prime Motors

Sistema de gerenciamento de concessionária em Java via terminal, desenvolvido com foco em Programação Orientada a Objetos (herança, polimorfismo e encapsulamento). Permite cadastrar veículos, consultar o estoque com filtros, simular condições de pagamento e processar compras com controle de saldo do cliente e faturamento da loja.

## Funcionalidades

* **Identificação do cliente:** cadastro rápido de nome e saldo inicial em conta corrente antes de acessar o menu.
* **Listagem e filtros de estoque:** consulta de veículos disponíveis por **tipo** (`Hatch`, `Sedan`, `SUV`), **marca** ou **busca por texto** (marca ou modelo).
* **Cadastro de novos veículos:** adição de carros ao estoque com validação de ID único, placa (padrão antigo `ABC1234` ou Mercosul `ABC1D23`) e valor positivo.
* **Simulação e compra:**
  * **Financiamento:** entrada de 20% debitada na hora e restante em 48 parcelas com juros de 1,5% ao mês (Tabela Price). Ao confirmar, o veículo passa para o status **Vendido**.
  * **Consórcio:** taxa de administração de 15% dividida em 60 parcelas, com débito imediato da 1ª parcela. Ao confirmar, o veículo passa para o status **Reservado**.
* **Faturamento da loja:** acompanhamento do total efetivamente recebido pela concessionária (`ReservaBancaria`).

## Estrutura do Projeto

```text
src/
├── concessionaria/
│   ├── Main.java             # Ponto de entrada e carga inicial de veículos
│   ├── InterfaceC.java       # Menus e leitura de dados via terminal
│   ├── Carro.java            # Classe abstrata base, regras de estoque e filtros
│   ├── Hatch.java            # Subclasse de Carro (tipo Hatch)
│   ├── Sedan.java            # Subclasse de Carro (tipo Sedan)
│   ├── SUV.java              # Subclasse de Carro (tipo SUV)
│   ├── CashIn.java           # Cálculo de condições, cobrança e recebimento
│   └── ReservaBancaria.java  # Controle do faturamento total da loja
└── usuario/
    ├── Banco.java            # Armazenamento e busca de contas
    └── ContaBancaria.java    # Classe abstrata de conta com saldo e débito
