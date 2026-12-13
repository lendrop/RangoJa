package rangoja.config;

import java.math.BigDecimal;

public class ConfiguracaoPlataforma {

    private static final ConfiguracaoPlataforma INSTANCIA = new ConfiguracaoPlataforma();

    private final BigDecimal taxaServicoPercentual = new BigDecimal("10.00");
    private final BigDecimal taxaAtendimentoTelefone = new BigDecimal("2.00");
    private final double raioMaximoEntregaKm = 10.0;

    private ConfiguracaoPlataforma() {
    }

    public static ConfiguracaoPlataforma getInstance() {
        return INSTANCIA;
    }

    public BigDecimal getTaxaServicoPercentual() {
        return taxaServicoPercentual;
    }

    public BigDecimal getTaxaAtendimentoTelefone() {
        return taxaAtendimentoTelefone;
    }

    public double getRaioMaximoEntregaKm() {
        return raioMaximoEntregaKm;
    }
}
