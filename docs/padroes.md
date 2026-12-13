# Padrões de Projeto – RangoJá

## Diagrama de classes geral

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members
title RangoJá - Diagrama de Classes (E1)

class Main

package config {
  class ConfiguracaoPlataforma <<Singleton>> {
    - {static} INSTANCIA : ConfiguracaoPlataforma
    - taxaServicoPercentual : BigDecimal
    - taxaAtendimentoTelefone : BigDecimal
    - raioMaximoEntregaKm : double
    - ConfiguracaoPlataforma()
    + {static} getInstance() : ConfiguracaoPlataforma
  }
  class GeradorIdPedido <<Singleton>> {
    - {static} instancia : GeradorIdPedido
    - contador : int
    - GeradorIdPedido()
    + {static} synchronized getInstance() : GeradorIdPedido
    + synchronized proximoId() : String
  }
}

package dominio {
  class Restaurante {
    - nome : String
    - endereco : String
    + adicionarItem(item) : void
  }
  class ItemCardapio {
    - nome : String
    - descricao : String
    - preco : BigDecimal
    - tempoPreparoMinutos : int
  }
  enum Categoria {
    LANCHE
    PIZZA
    PRATO
    BEBIDA
    SOBREMESA
  }
  class Cliente {
    - nome : String
    - endereco : String
  }
  class Entregador {
    - codigo : long
    - nome : String
  }
}

package pedido {
  abstract class Pedido {
    - id : String
    + adicionarItem(item, quantidade) : void
    + getSubtotal() : BigDecimal
    + getTaxaEntrega() : BigDecimal
    + getTaxaAtendimento() : BigDecimal
    + getTotal() : BigDecimal
    + {abstract} getCanal() : CanalVenda
    + {abstract} temEntrega() : boolean
  }
  class ItemPedido {
    - quantidade : int
    + getSubtotal() : BigDecimal
  }
}

package "pedido.canal" as canal {
  enum CanalVenda {
    APLICATIVO
    BALCAO
    TELEFONE
  }
  class PedidoAplicativo
  class PedidoBalcao
  class PedidoTelefone
  abstract class CriadorPedido {
    - geradorId : Supplier<String>
    + novoPedido(cliente, restaurante) : Pedido
    # {abstract} criarPedido(id, cliente, restaurante) : Pedido
    + {abstract} getCanal() : CanalVenda
  }
  class CriadorPedidoAplicativo
  class CriadorPedidoBalcao
  class CriadorPedidoTelefone
}

package pagamento {
  class ServicoPagamento {
    + pagar(pedido) : String
  }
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
  class PagFacilFactory
  class BancoDoValeFactory
}

note bottom of BancoDoValeFactory
  Cada fábrica cria a família do seu provedor:
  PagFacil: ProcessadorPagFacil, ComprovantePagFacil, AntifraudePagFacil
  BancoDoVale: ProcessadorBancoDoVale, ComprovanteBancoDoVale, AntifraudeBancoDoVale
end note

Main ..> ConfiguracaoPlataforma : getInstance()
Main ..> GeradorIdPedido : getInstance()
Main ..> CriadorPedido : cria e injeta
Main ..> ServicoPagamento : cria e injeta

Restaurante "1" *-- "0..*" ItemCardapio
ItemCardapio --> Categoria

Pedido "1" *-- "1..*" ItemPedido
ItemPedido --> ItemCardapio
Pedido --> Cliente
Pedido --> Restaurante
Pedido ..> CanalVenda

Pedido <|-- PedidoAplicativo
Pedido <|-- PedidoBalcao
Pedido <|-- PedidoTelefone
CriadorPedido <|-- CriadorPedidoAplicativo
CriadorPedido <|-- CriadorPedidoBalcao
CriadorPedido <|-- CriadorPedidoTelefone
CriadorPedidoTelefone --> ConfiguracaoPlataforma
CriadorPedidoAplicativo ..> PedidoAplicativo : <<cria>>
CriadorPedidoBalcao ..> PedidoBalcao : <<cria>>
CriadorPedidoTelefone ..> PedidoTelefone : <<cria>>

ServicoPagamento --> ProvedorPagamentoFactory
ServicoPagamento ..> Pedido
ProvedorPagamentoFactory ..> ProcessadorPagamento
ProvedorPagamentoFactory ..> GeradorComprovante
ProvedorPagamentoFactory ..> ValidadorAntifraude
ProvedorPagamentoFactory <|.. PagFacilFactory
ProvedorPagamentoFactory <|.. BancoDoValeFactory
@enduml
```

## Singleton – RF03 (configurações da plataforma e gerador de ids)

### Problema

A plataforma tem dois recursos que precisam ser **únicos** no sistema inteiro:

- o **gerador de identificadores**: se existissem dois geradores, cada um teria o seu contador, e dois pedidos diferentes poderiam receber o mesmo `PED-000001`;
- as **configurações globais** (taxa de serviço, taxa de atendimento por telefone e raio máximo de entrega): todas as partes do sistema precisam enxergar os mesmos valores.

### Solução

Foi usado o **Singleton** clássico: construtor privado, campo `static` com a instância e método `getInstance()`. Usamos as duas formas seguras para threads:

| Classe | Forma | Por que é segura para threads |
|---|---|---|
| `ConfiguracaoPlataforma` | Inicialização ansiosa (`private static final ... INSTANCIA = new ...`) | A JVM carrega a classe uma única vez, então só existe uma criação. Os valores são `final` e nunca mudam |
| `GeradorIdPedido` | `getInstance()` `synchronized`, cria no primeiro uso | Só uma thread por vez passa pelo `if (instancia == null)` |

No gerador, o `proximoId()` também é `synchronized`. Ter uma instância só não basta: sem isso, duas threads poderiam somar o contador ao mesmo tempo e receber o mesmo id.

### Participantes

| Papel no padrão | Classe | Caminho |
|---|---|---|
| Singleton | `ConfiguracaoPlataforma` | [src/rangoja/config/ConfiguracaoPlataforma.java](../src/rangoja/config/ConfiguracaoPlataforma.java) |
| Singleton | `GeradorIdPedido` | [src/rangoja/config/GeradorIdPedido.java](../src/rangoja/config/GeradorIdPedido.java) |
| Quem chama `getInstance()` | `Main` | [src/rangoja/Main.java](../src/rangoja/Main.java) |
| Recebe o gerador de ids | `CriadorPedido` e subclasses | [src/rangoja/pedido/canal/CriadorPedido.java](../src/rangoja/pedido/canal/CriadorPedido.java) |
| Recebe a configuração | `CriadorPedidoTelefone` | [src/rangoja/pedido/canal/CriadorPedidoTelefone.java](../src/rangoja/pedido/canal/CriadorPedidoTelefone.java) |

Para demonstrar, use a opção **4 - Criar pedido** (ids em sequência) e a opção **7 - Ver configurações da plataforma**.

### Diagrama de classes

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

package config {
  class ConfiguracaoPlataforma <<Singleton>> {
    - {static} INSTANCIA : ConfiguracaoPlataforma
    - taxaServicoPercentual : BigDecimal
    - taxaAtendimentoTelefone : BigDecimal
    - raioMaximoEntregaKm : double
    - ConfiguracaoPlataforma()
    + {static} getInstance() : ConfiguracaoPlataforma
  }
  class GeradorIdPedido <<Singleton>> {
    - {static} instancia : GeradorIdPedido
    - contador : int
    - GeradorIdPedido()
    + {static} synchronized getInstance() : GeradorIdPedido
    + synchronized proximoId() : String
  }
}
class Main
abstract class CriadorPedido {
  - geradorId : Supplier<String>
}
class CriadorPedidoTelefone {
  - configuracao : ConfiguracaoPlataforma
}

CriadorPedido <|-- CriadorPedidoTelefone
Main ..> ConfiguracaoPlataforma : getInstance()
Main ..> GeradorIdPedido : getInstance()
Main ..> CriadorPedido : cria e injeta
CriadorPedidoTelefone --> ConfiguracaoPlataforma
@enduml
```

### Riscos do padrão

- **Dependência escondida**: se qualquer classe puder chamar `getInstance()`, o construtor dela não mostra do que ela precisa. Só se descobre lendo o código por dentro.
- **Estado global**: se o Singleton puder ser alterado, uma mudança feita em um ponto afeta o sistema todo, e fica difícil saber quem mudou.
- **Dificulta testes**: a instância continua viva durante toda a execução. O contador de ids, por exemplo, não volta para zero entre um teste e outro.
- **Concorrência**: sem cuidado, duas threads podem criar duas instâncias ou gerar ids repetidos.
- **Único só dentro da execução**: ao reiniciar o programa, o contador recomeça do 1. Como os dados ficam em memória, isso não é um problema aqui, mas seria com banco de dados.

### Como evitamos a dependência escondida

Só o `Main` chama `getInstance()`. Ele pega as duas instâncias e passa para quem precisa pelo construtor:

```java
new CriadorPedidoTelefone(geradorId::proximoId, configuracao)
```

Assim o construtor deixa claro do que cada classe depende. O `CriadorPedido` recebe apenas um `Supplier<String>`, então nem sabe que existe um Singleton por trás, e em um teste daria para passar um gerador falso. O `PedidoTelefone` recebe só o valor da taxa. Já o estado global foi reduzido deixando a `ConfiguracaoPlataforma` sem nenhum `set`.

### Alternativas descartadas

- **Classe só com métodos e campos `static`**: também teria um contador único, mas não existe um objeto para passar pelo construtor. Todas as classes teriam que chamar a classe direto, criando a dependência escondida.
- **Contador dentro do `Main`** (como era até o RF02): funcionava, mas misturava a regra de formação do id com o menu, e não era seguro para threads.

## Factory Method – RF04 (criação do pedido por canal de venda)

### Problema

O RangoJá recebe pedidos por três canais: **aplicativo**, **balcão** e **telefone**. Cada canal tem regras diferentes de entrega e de taxas. Se o `Main` criasse cada tipo de pedido com `new` e um `if`/`switch` por canal, toda vez que surgisse um canal novo seria preciso mexer nesse código.

### Solução

Foi usado o padrão **Factory Method**. A criação do pedido fica em uma classe criadora abstrata, e cada canal tem o seu criador concreto, que decide qual tipo de pedido instanciar.

### Classes utilizadas

| Papel no padrão | Classe | Responsabilidade | Caminho |
|---|---|---|---|
| Produto | `Pedido` (abstrata) | Regras comuns: itens, subtotal, taxas e total | [src/rangoja/pedido/Pedido.java](../src/rangoja/pedido/Pedido.java) |
| Produto concreto | `PedidoAplicativo` | Exige endereço; taxa de entrega de R$ 5,00 | [src/rangoja/pedido/canal/PedidoAplicativo.java](../src/rangoja/pedido/canal/PedidoAplicativo.java) |
| Produto concreto | `PedidoTelefone` | Exige endereço; taxa de entrega de R$ 5,00 e taxa de atendimento de R$ 2,00 (vinda da `ConfiguracaoPlataforma`) | [src/rangoja/pedido/canal/PedidoTelefone.java](../src/rangoja/pedido/canal/PedidoTelefone.java) |
| Produto concreto | `PedidoBalcao` | Retirada no local; sem taxas | [src/rangoja/pedido/canal/PedidoBalcao.java](../src/rangoja/pedido/canal/PedidoBalcao.java) |
| Criador | `CriadorPedido` (abstrata) | Define o método fábrica `criarPedido(...)` e o método `novoPedido(...)`, que gera o id e chama a fábrica | [src/rangoja/pedido/canal/CriadorPedido.java](../src/rangoja/pedido/canal/CriadorPedido.java) |
| Criador concreto | `CriadorPedidoAplicativo` | Cria um `PedidoAplicativo` | [src/rangoja/pedido/canal/CriadorPedidoAplicativo.java](../src/rangoja/pedido/canal/CriadorPedidoAplicativo.java) |
| Criador concreto | `CriadorPedidoBalcao` | Cria um `PedidoBalcao` | [src/rangoja/pedido/canal/CriadorPedidoBalcao.java](../src/rangoja/pedido/canal/CriadorPedidoBalcao.java) |
| Criador concreto | `CriadorPedidoTelefone` | Cria um `PedidoTelefone` | [src/rangoja/pedido/canal/CriadorPedidoTelefone.java](../src/rangoja/pedido/canal/CriadorPedidoTelefone.java) |
| Apoio | `CanalVenda` (enum) | Identifica os canais: Aplicativo, Balcão e Telefone | [src/rangoja/pedido/canal/CanalVenda.java](../src/rangoja/pedido/canal/CanalVenda.java) |
| Cliente do padrão | `Main` | Escolhe o criador do canal e chama `novoPedido(...)` | [src/rangoja/Main.java](../src/rangoja/Main.java) |

As classes do padrão ficam no package `rangoja.pedido.canal`, menos a `Pedido`, que fica em `rangoja.pedido`.

### Como funciona

1. O `Main` tem uma lista com um criador para cada canal.
2. O usuário escolhe o canal, e o `Main` pega o criador correspondente.
3. O `Main` chama `criador.novoPedido(cliente, restaurante)`.
4. O `novoPedido` gera o id e chama o método fábrica `criarPedido(id, cliente, restaurante)`.
5. O criador concreto devolve o pedido do seu canal (`PedidoAplicativo`, `PedidoBalcao` ou `PedidoTelefone`).
6. O `Main` trabalha apenas com o tipo `Pedido`, sem saber qual classe concreta foi criada.

Para demonstrar, use a opção **4 - Criar pedido** e escolha canais diferentes: as taxas e a entrega mudam conforme o canal.

### Vantagens

- O `Main` não dá `new` em nenhum pedido concreto e não precisa de `if`/`switch` por canal.
- As regras de cada canal ficam na classe daquele canal.
- Para adicionar um canal novo, basta criar um novo pedido e um novo criador, incluir o canal no enum `CanalVenda` e registrar o criador na lista do `Main`. A lógica de criação do pedido não muda.

### Diagrama de classes

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

abstract class Pedido {
  + getTaxaEntrega() : BigDecimal
  + getTaxaAtendimento() : BigDecimal
  + getTotal() : BigDecimal
  + {abstract} getCanal() : CanalVenda
  + {abstract} temEntrega() : boolean
}
class PedidoAplicativo
class PedidoBalcao
class PedidoTelefone

abstract class CriadorPedido {
  - geradorId : Supplier<String>
  + novoPedido(cliente, restaurante) : Pedido
  # {abstract} criarPedido(id, cliente, restaurante) : Pedido
  + {abstract} getCanal() : CanalVenda
}
class CriadorPedidoAplicativo
class CriadorPedidoBalcao
class CriadorPedidoTelefone
class Main

Main --> CriadorPedido
CriadorPedido ..> Pedido
Pedido <|-- PedidoAplicativo
Pedido <|-- PedidoBalcao
Pedido <|-- PedidoTelefone
CriadorPedido <|-- CriadorPedidoAplicativo
CriadorPedido <|-- CriadorPedidoBalcao
CriadorPedido <|-- CriadorPedidoTelefone
CriadorPedidoAplicativo ..> PedidoAplicativo : <<cria>>
CriadorPedidoBalcao ..> PedidoBalcao : <<cria>>
CriadorPedidoTelefone ..> PedidoTelefone : <<cria>>
@enduml
```

### Alternativas descartadas

- **`if`/`switch` por canal dentro do `Main`**: cada canal novo obrigaria a editar o menu, e as regras dos canais ficariam misturadas com a leitura do teclado. O enunciado também pede para evitar condicionais extensas.
- **Uma única classe `Pedido` com um campo `canal`**: evitaria as subclasses, mas o cálculo das taxas viraria um `if` por canal dentro do próprio `Pedido`, que cresceria a cada canal novo.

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
