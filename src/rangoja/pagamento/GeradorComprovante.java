package rangoja.pagamento;

import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public interface GeradorComprovante {

    String gerar(Pedido pedido, BigDecimal valor, String codigoTransacao);
}
