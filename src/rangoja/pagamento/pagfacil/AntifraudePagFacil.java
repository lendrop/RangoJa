package rangoja.pagamento.pagfacil;

import rangoja.pagamento.ValidadorAntifraude;
import rangoja.pedido.Pedido;

import java.math.BigDecimal;

public class AntifraudePagFacil implements ValidadorAntifraude {

    private static final BigDecimal LIMITE = new BigDecimal("500.00");

    @Override
    public boolean validar(Pedido pedido, BigDecimal valor) {
        return valor.compareTo(LIMITE) <= 0;
    }
}
