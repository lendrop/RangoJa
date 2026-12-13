package rangoja.pedido.canal;

import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;

import java.util.function.Supplier;

public class CriadorPedidoBalcao extends CriadorPedido {

    public CriadorPedidoBalcao(Supplier<String> geradorId) {
        super(geradorId);
    }

    @Override
    protected Pedido criarPedido(String id, Cliente cliente, Restaurante restaurante) {
        return new PedidoBalcao(id, cliente, restaurante);
    }

    @Override
    public CanalVenda getCanal() {
        return CanalVenda.BALCAO;
    }
}