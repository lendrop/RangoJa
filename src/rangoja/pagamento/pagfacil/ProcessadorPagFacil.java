package rangoja.pagamento.pagfacil;

import rangoja.pagamento.ProcessadorPagamento;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;
import java.util.UUID;

public class ProcessadorPagFacil implements ProcessadorPagamento {

    static final String PREFIXO = "PF-";

    @Override
    public String processar(Pedido pedido, BigDecimal valor) {
        System.out.println("[PagFácil] Cobrando R$ " + valor + " do pedido " + pedido.getId() + "...");
        return PREFIXO + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
