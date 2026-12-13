package rangoja.pedido.canal;

import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;
import rangoja.pedido.canal.CanalVenda;

public class PedidoBalcao extends Pedido {

    public PedidoBalcao(String id, Cliente cliente, Restaurante restaurante) {
        super(id, cliente, restaurante);
    }

    @Override
    public CanalVenda getCanal() {
        return CanalVenda.BALCAO;
    }

    @Override
    public boolean temEntrega() {
        return false;
    }
}