# Padrões de Projeto – RangoJá

## Factory Method – RF04 (criação do pedido por canal de venda)

### Problema

O RangoJá recebe pedidos por três canais: **aplicativo**, **balcão** e **telefone**. Cada canal tem regras diferentes de entrega e de taxas. Se o `Main` criasse cada tipo de pedido com `new` e um `if`/`switch` por canal, toda vez que surgisse um canal novo seria preciso mexer nesse código.

### Solução

Foi usado o padrão **Factory Method**. A criação do pedido fica em uma classe criadora abstrata, e cada canal tem o seu criador concreto, que decide qual tipo de pedido instanciar.

### Classes utilizadas

| Papel no padrão | Classe | Responsabilidade |
|---|---|---|
| Produto | `Pedido` (abstrata) | Regras comuns: itens, subtotal, taxas e total |
| Produto concreto | `PedidoAplicativo` | Exige endereço; taxa de entrega de R$ 5,00 |
| Produto concreto | `PedidoTelefone` | Exige endereço; taxa de entrega de R$ 5,00 e taxa de atendimento de R$ 2,00 |
| Produto concreto | `PedidoBalcao` | Retirada no local; sem taxas |
| Criador | `CriadorPedido` (abstrata) | Define o método fábrica `criarPedido(...)` e o método `novoPedido(...)`, que gera o id e chama a fábrica |
| Criador concreto | `CriadorPedidoAplicativo` | Cria um `PedidoAplicativo` |
| Criador concreto | `CriadorPedidoBalcao` | Cria um `PedidoBalcao` |
| Criador concreto | `CriadorPedidoTelefone` | Cria um `PedidoTelefone` |
| Apoio | `CanalVenda` (enum) | Identifica os canais: Aplicativo, Balcão e Telefone |
| Cliente do padrão | `Main` | Escolhe o criador do canal e chama `novoPedido(...)` |

As classes do padrão ficam no package `rangoja.pedido.canal`, menos a `Pedido`, que fica em `rangoja.pedido`.

### Como funciona

1. O `Main` tem uma lista com um criador para cada canal.
2. O usuário escolhe o canal, e o `Main` pega o criador correspondente.
3. O `Main` chama `criador.novoPedido(cliente, restaurante)`.
4. O `novoPedido` gera o id e chama o método fábrica `criarPedido(id, cliente, restaurante)`.
5. O criador concreto devolve o pedido do seu canal (`PedidoAplicativo`, `PedidoBalcao` ou `PedidoTelefone`).
6. O `Main` trabalha apenas com o tipo `Pedido`, sem saber qual classe concreta foi criada.

### Vantagens

- O `Main` não dá `new` em nenhum pedido concreto e não precisa de `if`/`switch` por canal.
- As regras de cada canal ficam na classe daquele canal.
- Para adicionar um canal novo, basta criar um novo pedido e um novo criador, incluir o canal no enum `CanalVenda` e registrar o criador na lista do `Main`. A lógica de criação do pedido não muda.

### Ligação com o Singleton (RF03)

O `CriadorPedido` recebe o gerador de id pelo construtor (`Supplier<String>`), em vez de chamar o Singleton diretamente. Assim o criador não tem uma dependência escondida do Singleton, e o gerador pode ser trocado (por exemplo, em testes) sem alterar as classes do canal.

## Abstract Factory – RF05 (provedores de pagamento)

### Problema
O pedido pode ser pago por diferentes provedores (PagFácil e Banco do Vale). Cada pagamento precisa de **três objetos que trabalham juntos**: um processador, que cobra e gera o código da transação; um gerador de comprovante, que só entende o código do seu próprio provedor; e um validador antifraude, com as regras daquele provedor.

Se o código criasse cada peça separadamente com `new`, seria fácil misturar provedores, como cobrar no PagFácil e emitir o comprovante do Banco do Vale. Para escolher as peças seria preciso um `if/switch` por provedor, repetido em cada ponto do código.

### Solução
A interface `ProvedorPagamentoFactory` declara a criação das três peças. Cada **fábrica concreta** cria a **família completa** do seu provedor. O `ServicoPagamento` recebe a fábrica pelo construtor e trabalha só com as interfaces. Assim:
- é impossível misturar peças de provedores diferentes, porque as três vêm sempre da mesma fábrica;
- trocar de provedor é trocar a fábrica passada ao `ServicoPagamento`;
- um provedor novo exige uma fábrica e três classes novas, sem alterar o código existente (princípio Aberto/Fechado).

A compatibilidade dentro da família aparece no código: `ComprovantePagFacil` só aceita códigos `PF-` e `ComprovanteBancoDoVale` só aceita códigos `BV-`. Uma família misturada lançaria `IllegalStateException`.

| | PagFácil | Banco do Vale |
|---|---|---|
| Código da transação | `PF-XXXXXXXX` | `BV-XXXXXXXX` |
| Antifraude | recusa acima de R$ 500,00 | recusa acima de R$ 1.000,00 ou pedido sem itens |
| Comprovante | uma linha | detalhado, com os itens |

### Participantes
| Papel no padrão | Classe | Caminho |
|---|---|---|
| Abstract Factory | `ProvedorPagamentoFactory` | [src/rangoja/pagamento/ProvedorPagamentoFactory.java](../src/rangoja/pagamento/ProvedorPagamentoFactory.java) |
| Abstract Product | `ProcessadorPagamento` | [src/rangoja/pagamento/ProcessadorPagamento.java](../src/rangoja/pagamento/ProcessadorPagamento.java) |
| Abstract Product | `GeradorComprovante` | [src/rangoja/pagamento/GeradorComprovante.java](../src/rangoja/pagamento/GeradorComprovante.java) |
| Abstract Product | `ValidadorAntifraude` | [src/rangoja/pagamento/ValidadorAntifraude.java](../src/rangoja/pagamento/ValidadorAntifraude.java) |
| Concrete Factory | `PagFacilFactory` | [src/rangoja/pagamento/pagfacil/PagFacilFactory.java](../src/rangoja/pagamento/pagfacil/PagFacilFactory.java) |
| Concrete Products | `ProcessadorPagFacil`, `ComprovantePagFacil`, `AntifraudePagFacil` | [src/rangoja/pagamento/pagfacil/](../src/rangoja/pagamento/pagfacil/) |
| Concrete Factory | `BancoDoValeFactory` | [src/rangoja/pagamento/bancodovale/BancoDoValeFactory.java](../src/rangoja/pagamento/bancodovale/BancoDoValeFactory.java) |
| Concrete Products | `ProcessadorBancoDoVale`, `ComprovanteBancoDoVale`, `AntifraudeBancoDoVale` | [src/rangoja/pagamento/bancodovale/](../src/rangoja/pagamento/bancodovale/) |
| Client | `ServicoPagamento` | [src/rangoja/pagamento/ServicoPagamento.java](../src/rangoja/pagamento/ServicoPagamento.java) |

No `Main`, as fábricas disponíveis ficam numa lista (`provedoresPagamento`). O menu mostra a lista e passa a fábrica escolhida ao `ServicoPagamento`, sem `switch` por provedor. Para demonstrar, use a opção **6 - Pagar pedido**.

### Diagrama de classes
```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

interface ProvedorPagamentoFactory {
  + getNome() : String
  + criarProcessador() : ProcessadorPagamento
  + criarGeradorComprovante() : GeradorComprovante
  + criarValidadorAntifraude() : ValidadorAntifraude
}
interface ProcessadorPagamento {
  + processar(pedido, valor) : String
}
interface GeradorComprovante {
  + gerar(pedido, valor, codigoTransacao) : String
}
interface ValidadorAntifraude {
  + validar(pedido, valor) : boolean
}
class ServicoPagamento {
  - fabrica : ProvedorPagamentoFactory
  + pagar(pedido) : String
}

package pagfacil {
  class PagFacilFactory
  class ProcessadorPagFacil
  class ComprovantePagFacil
  class AntifraudePagFacil
}
package bancodovale {
  class BancoDoValeFactory
  class ProcessadorBancoDoVale
  class ComprovanteBancoDoVale
  class AntifraudeBancoDoVale
}

ServicoPagamento --> ProvedorPagamentoFactory
ServicoPagamento ..> ProcessadorPagamento
ServicoPagamento ..> GeradorComprovante
ServicoPagamento ..> ValidadorAntifraude

ProvedorPagamentoFactory <|.. PagFacilFactory
ProvedorPagamentoFactory <|.. BancoDoValeFactory

ProcessadorPagamento <|.. ProcessadorPagFacil
GeradorComprovante <|.. ComprovantePagFacil
ValidadorAntifraude <|.. AntifraudePagFacil
ProcessadorPagamento <|.. ProcessadorBancoDoVale
GeradorComprovante <|.. ComprovanteBancoDoVale
ValidadorAntifraude <|.. AntifraudeBancoDoVale

PagFacilFactory ..> ProcessadorPagFacil : <<cria>>
PagFacilFactory ..> ComprovantePagFacil : <<cria>>
PagFacilFactory ..> AntifraudePagFacil : <<cria>>
BancoDoValeFactory ..> ProcessadorBancoDoVale : <<cria>>
BancoDoValeFactory ..> ComprovanteBancoDoVale : <<cria>>
BancoDoValeFactory ..> AntifraudeBancoDoVale : <<cria>>
@enduml
```

### Alternativas descartadas
- **`if/switch` por provedor dentro do `ServicoPagamento`**: cada provedor novo obrigaria a editar o serviço, e nada impediria misturar peças de provedores diferentes. Também fere a regra do enunciado sobre condicionais extensas.
- **Factory Method separado para cada peça** (uma fábrica de processadores, outra de comprovantes, outra de antifraude): resolve a criação de cada objeto isoladamente, mas não garante que os três sejam do **mesmo** provedor. O problema aqui é criar **famílias** compatíveis, e é isso que a Abstract Factory resolve.
