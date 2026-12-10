package rangoja.dominio;

import java.math.BigDecimal;

public class ItemCardapio {

    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Categoria categoria;
    private int tempoPreparoMinutos;

    public ItemCardapio(String nome, String descricao, BigDecimal preco, Categoria categoria, int tempoPreparoMinutos) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do item é obrigatório.");
        }
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }
        if (tempoPreparoMinutos < 0) {
            throw new IllegalArgumentException("O tempo de preparo não pode serr negativo.");
        }
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    @Override
    public String toString() {
        return nome + " (" + categoria + ") - R$ " + preco + " - " + tempoPreparoMinutos + " min - " + descricao;
    }
}
