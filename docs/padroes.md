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
