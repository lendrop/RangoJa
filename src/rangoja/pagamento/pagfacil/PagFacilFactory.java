package rangoja.pagamento.pagfacil;

import rangoja.pagamento.GeradorComprovante;
import rangoja.pagamento.ProcessadorPagamento;
import rangoja.pagamento.ProvedorPagamentoFactory;
import rangoja.pagamento.ValidadorAntifraude;

public class PagFacilFactory implements ProvedorPagamentoFactory {

    @Override
    public String getNome() {
        return "PagFácil";
    }

    @Override
    public ProcessadorPagamento criarProcessador() {
        return new ProcessadorPagFacil();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovantePagFacil();
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudePagFacil();
    }
}
