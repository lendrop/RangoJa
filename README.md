# PADRÕES DE PROJETO - RangoJá
 
## Integrantes
 
- Leandro da Silva
- Jader César Vanderlinde
- Daniel Felipe Coelho
 
---
 
## Sobre o projeto
 
O RangoJá é o núcleo de uma plataforma de pedidos e delivery, feito em Java puro e usado por um menu no terminal. Os dados ficam em memória. Esta entrega (E1) cobre os requisitos RF01 a RF05:
 
| Opção do menu | O que faz | Requisito |
|---|---|---|
| 1 | Cadastrar restaurante | RF01 |
| 2 | Adicionar item ao cardápio | RF01 |
| 3 | Listar restaurantes e cardápios | RF01 |
| 4 | Criar pedido, escolhendo o canal de venda | RF02, RF03 e RF04 |
| 5 | Listar pedidos | RF02 |
| 6 | Pagar pedido, escolhendo o provedor | RF05 |
| 7 | Ver configurações da plataforma | RF03 |
 
A documentação completa dos padrões e o diagrama de classes estão em [docs/padroes.md](docs/padroes.md).
 
---
 
## Como compilar e executar
 
É necessário o Java 17 ou superior. Não há bibliotecas externas.
 
**No IntelliJ:** abra a pasta do projeto, marque `src` como *Sources Root* e execute a classe `rangoja.Main`.
 
**No terminal**, na pasta do projeto:
 
```
javac -encoding UTF-8 -d out -sourcepath src src/rangoja/Main.java
java -cp out rangoja.Main
```
 
No Windows, se os acentos aparecerem errados, execute `chcp 65001` antes.
 
---
 
## RF01 – Cadastro de restaurantes e cardápio (package `rangoja.dominio`)
 
**Classes:** `Restaurante`, `ItemCardapio`, `Categoria`
 
**Padrão utilizado:** nenhum. O RF01 é a base do domínio: cada `Restaurante` guarda a sua lista de `ItemCardapio`, e cada item tem nome, descrição, preço (`BigDecimal`), categoria e tempo de preparo.
 
**Validações:** o nome do restaurante e o do item são obrigatórios, o preço deve ser maior que zero e o tempo de preparo não pode ser negativo.
 
**No menu:** opções 1 (cadastrar restaurante), 2 (adicionar item ao cardápio) e 3 (listar restaurantes e cardápios). Os dados ficam em memória, e o programa já inicia com dois restaurantes de exemplo.
 
---
 
## RF02 – Criação de pedidos
 
**Classes:** `Pedido`, `ItemPedido`, `Cliente`, `Entregador`
 
**Padrão utilizado:** nenhum. O RF02 é a base do pedido: cliente, restaurante, itens e subtotal. Essa base é usada depois pelo Factory Method do RF04.
 
---
 
## RF03 – Configurações e identificadores (package `rangoja.config`)
 
**Padrão utilizado:** Singleton
 
| Classe | O que guarda | Inicialização |
|---|---|---|
| `ConfiguracaoPlataforma` | taxa de serviço, taxa de atendimento por telefone e raio máximo de entrega | ansiosa (campo `static final`) |
| `GeradorIdPedido` | contador dos ids (`PED-000001`, `PED-000002`...) | no primeiro uso, com `getInstance()` `synchronized` |
 
**Por que usamos:** a plataforma tem uma configuração só, e dois geradores de id poderiam repetir o número de um pedido.
 
**Como evitamos a dependência escondida:** só o `Main` chama `getInstance()`. As outras classes recebem o gerador e a configuração pelo construtor.
 
---
 
## RF04 – Canais de venda (package `rangoja.pedido.canal`)
 
**Padrão utilizado:** Factory Method
 
| Papel | Classe |
|---|---|
| Produto | `Pedido` (passou a ser abstrata) |
| Produtos concretos | `PedidoAplicativo`, `PedidoBalcao`, `PedidoTelefone` |
| Criador | `CriadorPedido` (abstrata) |
| Criadores concretos | `CriadorPedidoAplicativo`, `CriadorPedidoBalcao`, `CriadorPedidoTelefone` |
| Apoio | `CanalVenda` (enum com os canais) |
 
**Como funciona:** o `CriadorPedido.novoPedido(...)` gera o id e chama o método fábrica `criarPedido(...)`. Cada criador concreto implementa esse método e devolve o tipo certo de pedido. O `Main` só escolhe o criador do canal e chama `novoPedido`, sem dar `new` em nenhum pedido concreto.
 
**Por que usamos:** cada canal tem regras próprias:
 
- **Aplicativo:** exige endereço e cobra taxa de entrega de R$ 5,00.
- **Telefone:** exige endereço, cobra taxa de entrega de R$ 5,00 e taxa de atendimento de R$ 2,00.
- **Balcão:** retirada no local, sem taxas.
 
Para criar um canal novo basta adicionar um novo pedido e um novo criador, sem alterar a lógica do `Main`.
 
**Ligação com o Singleton (RF03):** o gerador de id é passado no construtor do criador (`Supplier<String>`), em vez de o criador chamar o Singleton direto. Assim o criador não tem uma dependência escondida e não precisa saber de onde vem o id.
 
---
 
## RF05 – Pagamento (package `rangoja.pagamento`)
 
**Padrão utilizado:** Abstract Factory
 
| Papel | Classe |
|---|---|
| Fábrica abstrata | `ProvedorPagamentoFactory` |
| Fábricas concretas | `PagFacilFactory`, `BancoDoValeFactory` |
| Produtos abstratos | `ProcessadorPagamento`, `GeradorComprovante`, `ValidadorAntifraude` |
| Produtos concretos | um de cada por provedor, nos packages `pagfacil` e `bancodovale` |
| Cliente | `ServicoPagamento` |
 
**Como funciona:** o `ServicoPagamento` recebe a fábrica do provedor escolhido, passa o pedido pelo antifraude, cobra o total e devolve o comprovante.
 
**Por que usamos:** os três objetos precisam ser do mesmo provedor. Como vêm sempre da mesma fábrica, não dá para misturar, por exemplo, uma cobrança do PagFácil com um comprovante do Banco do Vale.
 
- **PagFácil:** recusa pagamentos acima de R$ 500,00.
- **Banco do Vale:** recusa pagamentos acima de R$ 1.000,00 ou pedidos sem itens.
 
---
 
## Uso de IA
 
A IA foi usada apenas como apoio, de forma simples:
 
- para pedir a explicação de cada padrão;
- para validar se os padrões estavam sendo usados corretamente e se faziam sentido no projeto.
- ajuda da IA no desenvolvimento ao encontrar dificuldades que estavam nos travando
- escrever o README e o padroes.md
