package rangoja.pagamento.bancodovale;

import rangoja.pagamento.ValidadorAntifraude;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class AntifraudeBancoDoVale implements ValidadorAntifraude {

    private static final BigDecimal LIMITE = new BigDecimal("1000.00");

    @Override
    public boolean validar(Pedido pedido, BigDecimal valor) {
        return !pedido.getItens().isEmpty() && valor.compareTo(LIMITE) <= 0;
    }
}
