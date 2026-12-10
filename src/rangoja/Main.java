package rangoja;

import rangoja.dominio.Categoria;
import rangoja.dominio.ItemCardapio;
import rangoja.dominio.Restaurante;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static List<Restaurante> restaurantes = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        carregarDadosIniciais();

        System.out.println("=== Olá, RangoJá! ===");

        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("1 - Cadastrar restaurante");
            System.out.println("2 - Adicionar item ao cardápio de um restaurante");
            System.out.println("3 - Listar restaurantes e cardápios");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarRestaurante();
                    case 2 -> adicionarItemCardapio();
                    case 3 -> listarRestaurantes();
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
