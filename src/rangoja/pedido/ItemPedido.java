package rangoja.pedido;

import rangoja.dominio.ItemCardapio;

import java.math.BigDecimal;

public class ItemPedido {

    private ItemCardapio item;
    private int quantidade;

    public ItemPedido(ItemCardapio item, int quantidade) {
        if (item == null) {
            throw new IllegalArgumentException("O item é obrigatório.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        this.item = item;
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return item.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }

    public ItemCardapio getItem() {
        return item;
    }

    public int getQuantidade() {
        return quantidade;
    }

    @Override
    public String toString() {
        return quantidade + "x " + item.getNome() + " (R$ " + item.getPreco() + ") = R$ " + getSubtotal();
    }
}