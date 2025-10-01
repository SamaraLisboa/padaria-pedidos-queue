package padaria.padariaqueue.model;

import java.util.List;

public class Pedido {

    private String nomeCliente;
    private String tipo;
    private Double valor;
    private String data;
    private List<Itens> itensPedido;

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public List<Itens> getItensPedido() {
        return itensPedido;
    }

    public void setItensPedido(List<Itens> itensPedido) {
        this.itensPedido = itensPedido;
    }
}
