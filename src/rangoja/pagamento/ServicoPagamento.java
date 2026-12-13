package rangoja.pagamento;

import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class ServicoPagamento {

    private final ProvedorPagamentoFactory fabrica;

    public ServicoPagamento(ProvedorPagamentoFactory fabrica) {
        if (fabrica == null) {
            throw new IllegalArgumentException("A fábrica do provedor de pagamento é obrigatória.");
        }
        this.fabrica = fabrica;
    }

    public String pagar(Pedido pedido) {
        BigDecimal valor = pedido.getTotal();

        ValidadorAntifraude antifraude = fabrica.criarValidadorAntifraude();
        if (!antifraude.validar(pedido, valor)) {
            throw new PagamentoRecusadoException(
                    "Pagamento do pedido " + pedido.getId() + " recusado pelo antifraude do " + fabrica.getNome() + ".");
        }

        String codigoTransacao = fabrica.criarProcessador().processar(pedido, valor);
        return fabrica.criarGeradorComprovante().gerar(pedido, valor, codigoTransacao);
    }
}
