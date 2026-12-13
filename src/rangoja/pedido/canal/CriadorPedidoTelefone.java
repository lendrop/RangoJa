package rangoja.pedido.canal;

import rangoja.config.ConfiguracaoPlataforma;
import rangoja.dominio.Cliente;
import rangoja.dominio.Restaurante;
import rangoja.pedido.Pedido;

import java.util.function.Supplier;

public class CriadorPedidoTelefone extends CriadorPedido {

    private final ConfiguracaoPlataforma configuracao;

    public CriadorPedidoTelefone(Supplier<String> geradorId, ConfiguracaoPlataforma configuracao) {
        super(geradorId);
        if (configuracao == null) {
            throw new IllegalArgumentException("A configuração da plataforma é obrigatória.");
        }
        this.configuracao = configuracao;
    }

    @Override
    protected Pedido criarPedido(String id, Cliente cliente, Restaurante restaurante) {
        return new PedidoTelefone(id, cliente, restaurante, configuracao.getTaxaAtendimentoTelefone());
    }

    @Override
    public CanalVenda getCanal() {
        return CanalVenda.TELEFONE;
    }
}
