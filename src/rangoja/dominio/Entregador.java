package rangoja.dominio;

public class Entregador {

    private long codigo;
    private String nome;

    public Entregador(long codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public long getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome + " (código " + codigo + ")";
    }
}