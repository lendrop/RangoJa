package rangoja.pedido.canal;

import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class PedidoTelefone extends Pedido {

    private static final BigDecimal TAXA_ENTREGA = new BigDecimal("5.00");

    private final BigDecimal taxaAtendimento;

    public PedidoTelefone(String id, Cliente cliente, Restaurante restaurante, BigDecimal taxaAtendimento) {
        super(id, cliente, restaurante);
        exigirEnderecoDeEntrega(cliente);
        this.taxaAtendimento = taxaAtendimento;
    }

    @Override
    public CanalVenda getCanal() {
        return CanalVenda.TELEFONE;
    }

    @Override
    public boolean temEntrega() {
        return true;
    }

    @Override
    public BigDecimal getTaxaEntrega() {
        return TAXA_ENTREGA;
    }

    @Override
    public BigDecimal getTaxaAtendimento() {
        return taxaAtendimento;
    }
}