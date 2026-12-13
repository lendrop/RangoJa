package rangoja.config;

public class GeradorIdPedido {

    private static GeradorIdPedido instancia;

    private int contador = 0;

    private GeradorIdPedido() {
    }

    public static synchronized GeradorIdPedido getInstance() {
        if (instancia == null) {
            instancia = new GeradorIdPedido();
        }
        return instancia;
    }

    public synchronized String proximoId() {
        contador++;
        return String.format("PED-%06d", contador);
    }
}
