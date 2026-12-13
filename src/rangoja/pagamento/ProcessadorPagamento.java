package rangoja.pagamento;

import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public interface ProcessadorPagamento {

    String processar(Pedido pedido, BigDecimal valor);
}
