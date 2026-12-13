package rangoja.pedido.canal;

import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;

import java.util.function.Supplier;
public abstract class CriadorPedido {

    private final Supplier<String> geradorId;

    //Esse gerador é recebido no construtor (injeção de dependecia) assim o criador n depende do Singleton do Le
    protected CriadorPedido(Supplier<String> geradorId) {
        if (geradorId == null) {
            throw new IllegalArgumentException("O gerador de identificadores é obrigatório.");
        }
        this.geradorId = geradorId;
    }

    public Pedido novoPedido(Cliente cliente, Restaurante restaurante) {
        String id = geradorId.get();
        return criarPedido(id, cliente, restaurante);
    }

    protected abstract Pedido criarPedido(String id, Cliente cliente, Restaurante restaurante);

    public abstract CanalVenda getCanal();
}