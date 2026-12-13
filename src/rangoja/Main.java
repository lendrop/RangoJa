package rangoja;

import rangoja.config.ConfiguracaoPlataforma;
import rangoja.config.GeradorIdPedido;
import rangoja.dominio.Categoria;
import rangoja.dominio.Cliente;
import rangoja.dominio.ItemCardapio;
import rangoja.dominio.Restaurante;
import rangoja.pagamento.PagamentoRecusadoException;
import rangoja.pagamento.ProvedorPagamentoFactory;
import rangoja.pagamento.ServicoPagamento;
import rangoja.pagamento.bancodovale.BancoDoValeFactory;
import rangoja.pagamento.pagfacil.PagFacilFactory;
import rangoja.pedido.ItemPedido;
import rangoja.pedido.Pedido;
import rangoja.pedido.canal.CriadorPedido;
import rangoja.pedido.canal.CriadorPedidoAplicativo;
import rangoja.pedido.canal.CriadorPedidoBalcao;
import rangoja.pedido.canal.CriadorPedidoTelefone;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static List<Restaurante> restaurantes = new ArrayList<>();
    private static List<Pedido> pedidos = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    private static final List<ProvedorPagamentoFactory> provedoresPagamento =
            List.of(new PagFacilFactory(), new BancoDoValeFactory());

    private static final ConfiguracaoPlataforma configuracao = ConfiguracaoPlataforma.getInstance();
    private static final GeradorIdPedido geradorId = GeradorIdPedido.getInstance();

    private static List<CriadorPedido> criadores = List.of(
            new CriadorPedidoAplicativo(geradorId::proximoId),
            new CriadorPedidoBalcao(geradorId::proximoId),
            new CriadorPedidoTelefone(geradorId::proximoId, configuracao)
    );

    public static void main(String[] args) {
        carregarDadosIniciais();

        System.out.println("=== Olá, RangoJá! ===");

        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("1 - Cadastrar restaurante");
            System.out.println("2 - Adicionar item ao cardápio de um restaurante");
            System.out.println("3 - Listar restaurantes e cardápios");
            System.out.println("4 - Criar pedido");
            System.out.println("5 - Listar pedidos");
            System.out.println("6 - Pagar pedido");
            System.out.println("7 - Ver configurações da plataforma");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarRestaurante();
                    case 2 -> adicionarItemCardapio();
                    case 3 -> listarRestaurantes();
                    case 4 -> criarPedido();
                    case 5 -> listarPedidos();
                    case 6 -> pagarPedido();
                    case 7 -> mostrarConfiguracoes();
                    case 0 -> System.out.println("Até mais!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void carregarDadosIniciais() {
        Restaurante lanchonete = new Restaurante("Lanchonete do Zé", "Rua XV de Novembro, 100 - Ibirama");
        lanchonete.adicionarItem(new ItemCardapio("X-Salada", "Pão, hambúrguer, queijo, alface e tomate",
                new BigDecimal("22.90"), Categoria.LANCHE, 15));
        lanchonete.adicionarItem(new ItemCardapio("Refrigerante lata", "350 ml",
                new BigDecimal("6.00"), Categoria.BEBIDA, 0));

        Restaurante pizzaria = new Restaurante("Pizzaria Vale", "Av. Getúlio Vargas, 250 - Ibirama");
        pizzaria.adicionarItem(new ItemCardapio("Pizza Calabresa", "Grande, 8 fatias",
                new BigDecimal("59.90"), Categoria.PIZZA, 30));
        pizzaria.adicionarItem(new ItemCardapio("Pudim", "Fatia de pudim de leite",
                new BigDecimal("12.00"), Categoria.SOBREMESA, 5));

        restaurantes.add(lanchonete);
        restaurantes.add(pizzaria);
    }

    private static void cadastrarRestaurante() {
        String nome = lerTexto("Nome do restaurante: ");
        String endereco = lerTexto("Endereço: ");
        restaurantes.add(new Restaurante(nome, endereco));
        System.out.println("Restaurante cadastrado!");
    }

    private static void adicionarItemCardapio() {
        Restaurante restaurante = escolherRestaurante();
        if (restaurante == null) {
            return;
        }

        String nome = lerTexto("Nome do item: ");
        String descricao = lerTexto("Descrição: ");
        BigDecimal preco = lerPreco("Preço (ex: 19.90): ");
        Categoria categoria = escolherCategoria();
        int tempo = lerInteiro("Tempo de preparo (minutos): ");

        restaurante.adicionarItem(new ItemCardapio(nome, descricao, preco, categoria, tempo));
        System.out.println("Item adicionado ao cardápio de " + restaurante.getNome() + "!");
    }

    private static void listarRestaurantes() {
        if (restaurantes.isEmpty()) {
            System.out.println("Nenhum restaurante cadastrado.");
            return;
        }
        for (Restaurante restaurante : restaurantes) {
            System.out.println();
            System.out.println(restaurante);
            if (restaurante.getCardapio().isEmpty()) {
                System.out.println("   (cardápio vazio)");
            }
            for (ItemCardapio item : restaurante.getCardapio()) {
                System.out.println("   - " + item);
            }
        }
    }

    private static void criarPedido() {
        Restaurante restaurante = escolherRestaurante();
        if (restaurante == null) {
            return;
        }
        if (restaurante.getCardapio().isEmpty()) {
            System.out.println("O cardápio de " + restaurante.getNome() + " está vazio.");
            return;
        }

        CriadorPedido criador = escolherCanal();
        if (criador == null) {
            return;
        }

        String nomeCliente = lerTexto("Nome do cliente: ");
        String enderecoCliente = lerTexto("Endereço do cliente (vazio se for retirada no balcão): ");
        Cliente cliente = new Cliente(nomeCliente, enderecoCliente);

        Pedido pedido = criador.novoPedido(cliente, restaurante);

        List<ItemCardapio> cardapio = restaurante.getCardapio();
        while (true) {
            System.out.println();
            for (int i = 0; i < cardapio.size(); i++) {
                System.out.println((i + 1) + " - " + cardapio.get(i));
            }
            System.out.println("0 - Finalizar pedido");
            int escolha = lerInteiro("Escolha o item: ");

            if (escolha == 0) {
                if (pedido.getItens().isEmpty()) {
                    System.out.println("O pedido precisa ter pelo menos um item.");
                    continue;
                }
                break;
            }
            if (escolha < 1 || escolha > cardapio.size()) {
                System.out.println("Item inválido.");
                continue;
            }

            int quantidade = lerInteiro("Quantidade: ");
            try {
                pedido.adicionarItem(cardapio.get(escolha - 1), quantidade);
                System.out.println("Item adicionado. Subtotal até agora: R$ " + pedido.getSubtotal());
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }

        pedidos.add(pedido);
        System.out.println();
        System.out.println("Pedido criado!");
        mostrarPedido(pedido);
    }

    private static void listarPedidos() {
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido criado.");
            return;
        }
        for (Pedido pedido : pedidos) {
            System.out.println();
            mostrarPedido(pedido);
        }
    }

    private static void pagarPedido() {
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido criado.");
            return;
        }
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido p = pedidos.get(i);
            System.out.println((i + 1) + " - " + p.getId() + " (" + p.getRestaurante().getNome() + ") - R$ " + p.getTotal());
        }
        int escolhaPedido = lerInteiro("Escolha o pedido: ");
        if (escolhaPedido < 1 || escolhaPedido > pedidos.size()) {
            System.out.println("Pedido inválido.");
            return;
        }
        Pedido pedido = pedidos.get(escolhaPedido - 1);

        for (int i = 0; i < provedoresPagamento.size(); i++) {
            System.out.println((i + 1) + " - " + provedoresPagamento.get(i).getNome());
        }
        int escolhaProvedor = lerInteiro("Escolha o provedor de pagamento: ");
        if (escolhaProvedor < 1 || escolhaProvedor > provedoresPagamento.size()) {
            System.out.println("Provedor inválido.");
            return;
        }

        ServicoPagamento servico = new ServicoPagamento(provedoresPagamento.get(escolhaProvedor - 1));
        try {
            String comprovante = servico.pagar(pedido);
            System.out.println();
            System.out.println(comprovante);
        } catch (PagamentoRecusadoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void mostrarConfiguracoes() {
        System.out.println("Taxa de serviço: " + configuracao.getTaxaServicoPercentual() + "%");
        System.out.println("Taxa de atendimento por telefone: R$ " + configuracao.getTaxaAtendimentoTelefone());
        System.out.println("Raio máximo de entrega: " + configuracao.getRaioMaximoEntregaKm() + " km");
    }

    private static void mostrarPedido(Pedido pedido) {
        System.out.println("Pedido " + pedido.getId() + " (canal: " + pedido.getCanal() + ")");
        System.out.println("Restaurante: " + pedido.getRestaurante().getNome());
        System.out.println("Cliente: " + pedido.getCliente());
        for (ItemPedido itemPedido : pedido.getItens()) {
            System.out.println("   - " + itemPedido);
        }
        System.out.println("Subtotal: R$ " + pedido.getSubtotal());
        System.out.println("Entrega: " + (pedido.temEntrega() ? "sim" : "não (retirada no balcão)"));
        System.out.println("Taxa de entrega: R$ " + pedido.getTaxaEntrega());
        System.out.println("Taxa de atendimento: R$ " + pedido.getTaxaAtendimento());
        System.out.println("Total: R$ " + pedido.getTotal());
    }

    private static CriadorPedido escolherCanal() {
        for (int i = 0; i < criadores.size(); i++) {
            System.out.println((i + 1) + " - " + criadores.get(i).getCanal());
        }
        int escolha = lerInteiro("Escolha o canal de venda: ");
        if (escolha < 1 || escolha > criadores.size()) {
            System.out.println("Canal inválido.");
            return null;
        }
        return criadores.get(escolha - 1);
    }

    private static Restaurante escolherRestaurante() {
        if (restaurantes.isEmpty()) {
            System.out.println("Nenhum restaurante cadastrado.");
            return null;
        }
        for (int i = 0; i < restaurantes.size(); i++) {
            System.out.println((i + 1) + " - " + restaurantes.get(i).getNome());
        }
        int escolha = lerInteiro("Escolha o restaurante: ");
        if (escolha < 1 || escolha > restaurantes.size()) {
            System.out.println("Restaurante inválido.");
            return null;
        }
        return restaurantes.get(escolha - 1);
    }

    private static Categoria escolherCategoria() {
        Categoria[] categorias = Categoria.values();
        while (true) {
            for (int i = 0; i < categorias.length; i++) {
                System.out.println((i + 1) + " - " + categorias[i]);
            }
            int escolha = lerInteiro("Escolha a categoria: ");
            if (escolha >= 1 && escolha <= categorias.length) {
                return categorias[escolha - 1];
            }
            System.out.println("Categoria inválida.");
        }
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static BigDecimal lerPreco(String mensagem) {
        while (true) {
            try {
                return new BigDecimal(lerTexto(mensagem).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex: 19.90).");
            }
        }
    }
}