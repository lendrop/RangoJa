package rangoja.pedido;

import rangoja.dominio.Cliente;
import rangoja.dominio.ItemCardapio;
import rangoja.dominio.Restaurante;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private String id;
    private Cliente cliente;

    private Restaurante restaurante;
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido(String id, Cliente cliente, Restaurante restaurante) {
        if (cliente == null || restaurante == null) {
            throw new IllegalArgumentException("O pedido precisa de um cliente e de um restaurante.");
        }
        this.id = id;
        this.cliente = cliente;
        this.restaurante = restaurante;
    }

    public void adicionarItem(ItemCardapio item, int quantidade) {
        if (!restaurante.getCardapio().contains(item)) {
            throw new IllegalArgumentException("O item não pertence ao cardápio de " + restaurante.getNome() + ".");
        }
        itens.add(new ItemPedido(item, quantidade));
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemPedido itemPedido : itens) {
            subtotal = subtotal.add(itemPedido.getSubtotal());
        }
        return subtotal;
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }
}