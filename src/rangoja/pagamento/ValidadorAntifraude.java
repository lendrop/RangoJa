package rangoja.pagamento;

import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public interface ValidadorAntifraude {

    boolean validar(Pedido pedido, BigDecimal valor);
}
