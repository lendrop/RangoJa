package rangoja.pagamento.bancodovale;

import rangoja.pagamento.ProcessadorPagamento;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;
import java.util.UUID;

public class ProcessadorBancoDoVale implements ProcessadorPagamento {

    static final String PREFIXO = "BV-";

    @Override
    public String processar(Pedido pedido, BigDecimal valor) {
        System.out.println("[Banco do Vale] Debitando R$ " + valor + " referente ao pedido " + pedido.getId() + "...");
        return PREFIXO + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
