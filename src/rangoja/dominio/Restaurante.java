package rangoja.dominio;

import java.util.ArrayList;
import java.util.List;

public class Restaurante {

    private String nome;
    private String endereco;
    private List<ItemCardapio> cardapio = new ArrayList<>();

    public Restaurante(String nome, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do restaurante é obrigatório.");
        }
        this.nome = nome;
        this.endereco = endereco;
    }

    public void adicionarItem(ItemCardapio item) {
        cardapio.add(item);
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public List<ItemCardapio> getCardapio() {
        return cardapio;
    }

    @Override
    public String toString() {
        return nome + " - " + endereco;
    }
}
