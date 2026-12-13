package rangoja.pagamento.bancodovale;

import rangoja.pagamento.GeradorComprovante;
import rangoja.pagamento.ProcessadorPagamento;
import rangoja.pagamento.ProvedorPagamentoFactory;
import rangoja.pagamento.ValidadorAntifraude;

public class BancoDoValeFactory implements ProvedorPagamentoFactory {

    @Override
    public String getNome() {
        return "Banco do Vale";
    }

    @Override
    public ProcessadorPagamento criarProcessador() {
        return new ProcessadorBancoDoVale();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovanteBancoDoVale();
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudeBancoDoVale();
    }
}
