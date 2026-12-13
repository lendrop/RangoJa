package rangoja.pagamento.pagfacil;

import rangoja.pagamento.GeradorComprovante;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class ComprovantePagFacil implements GeradorComprovante {

    @Override
    public String gerar(Pedido pedido, BigDecimal valor, String codigoTransacao) {
        if (codigoTransacao == null || !codigoTransacao.startsWith(ProcessadorPagFacil.PREFIXO)) {
            throw new IllegalStateException("Código de transação incompatível com o PagFácil: " + codigoTransacao);
        }
        return "PagFácil | " + codigoTransacao + " | Pedido " + pedido.getId() + " | R$ " + valor + " | APROVADO";
    }
}
