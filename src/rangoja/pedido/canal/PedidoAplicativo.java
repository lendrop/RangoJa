package rangoja.pedido.canal;

import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class PedidoAplicativo extends Pedido {

    private static final BigDecimal TAXA_ENTREGA = new BigDecimal("5.00");

    public PedidoAplicativo(String id, Cliente cliente, Restaurante restaurante) {
        super(id, cliente, restaurante);
        exigirEnderecoDeEntrega(cliente);
    }

    @Override
    public CanalVenda getCanal() {
        return CanalVenda.APLICATIVO;
    }

    @Override
    public boolean temEntrega() {
        return true;
    }

    @Override
    public BigDecimal getTaxaEntrega() {
        return TAXA_ENTREGA;
    }
}