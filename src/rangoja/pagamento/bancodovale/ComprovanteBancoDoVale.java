package rangoja.pagamento.bancodovale;

import rangoja.pagamento.GeradorComprovante;
import rangoja.pedido.ItemPedido;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class ComprovanteBancoDoVale implements GeradorComprovante {

    @Override
    public String gerar(Pedido pedido, BigDecimal valor, String codigoTransacao) {
        if (codigoTransacao == null || !codigoTransacao.startsWith(ProcessadorBancoDoVale.PREFIXO)) {
            throw new IllegalStateException("Código de transação incompatível com o Banco do Vale: " + codigoTransacao);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("========= BANCO DO VALE =========\n");
        sb.append("Transação: ").append(codigoTransacao).append('\n');
        sb.append("Pedido:    ").append(pedido.getId()).append('\n');
        sb.append("Cliente:   ").append(pedido.getCliente().getNome()).append('\n');
        sb.append("Itens:\n");
        for (ItemPedido item : pedido.getItens()) {
            sb.append("  ").append(item).append('\n');
        }
        sb.append("Valor pago: R$ ").append(valor).append('\n');
        sb.append("=================================");
        return sb.toString();
    }
}
