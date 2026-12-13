package rangoja.pagamento;

public interface ProvedorPagamentoFactory {

    String getNome();

    ProcessadorPagamento criarProcessador();

    GeradorComprovante criarGeradorComprovante();

    ValidadorAntifraude criarValidadorAntifraude();
}
