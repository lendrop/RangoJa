package rangoja.pedido.canal;

public enum CanalVenda {
    APLICATIVO("Aplicativo"),
    BALCAO("Balcão"),
    TELEFONE("Telefone");

    private final String descricao;

    CanalVenda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}