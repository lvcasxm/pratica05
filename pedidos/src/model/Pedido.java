package model;

import enums.Categoria;
import enums.StatusPedido;
import exceptions.PedidoInvalidoException;
import exceptions.ValorInvalidoException;
import interfaces.Processavel;

public abstract class Pedido implements Processavel {

    private static int contadorId = 1;

    private int id;
    private String nomeCliente;
    private double valor;
    private StatusPedido status;
    private Categoria categoria;

    public Pedido(String nomeCliente, double valor, Categoria categoria) throws ValorInvalidoException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor do pedido deve ser maior que zero. Valor informado: " + valor);
        }
        this.id = contadorId++;
        this.nomeCliente = nomeCliente;
        this.valor = valor;
        this.status = StatusPedido.PENDENTE;
        this.categoria = categoria;
    }

    @Override
    public void processarPedido() throws PedidoInvalidoException {
        if (this.status == StatusPedido.CANCELADO) {
            throw new PedidoInvalidoException("Pedido #" + id + " está cancelado e não pode ser processado.");
        }
        if (this.status == StatusPedido.ENTREGUE) {
            throw new PedidoInvalidoException("Pedido #" + id + " já foi entregue e não pode mudar de status.");
        }
        this.status = StatusPedido.PROCESSANDO;
        System.out.println("Pedido #" + id + " de " + nomeCliente + " processado com sucesso.");
    }

    public void alterarStatus(StatusPedido novoStatus) throws PedidoInvalidoException {
        if (this.status == StatusPedido.CANCELADO) {
            throw new PedidoInvalidoException("Pedido #" + id + " está cancelado e não pode mudar de status.");
        }
        if (this.status == StatusPedido.ENTREGUE) {
            throw new PedidoInvalidoException("Pedido #" + id + " já foi entregue e não pode mudar de status.");
        }
        this.status = novoStatus;
        System.out.println("Status do pedido #" + id + " alterado para: " + novoStatus);
    }

    // Getters
    public int getId() { return id; }
    public String getNomeCliente() { return nomeCliente; }
    public double getValor() { return valor; }
    public StatusPedido getStatus() { return status; }
    public Categoria getCategoria() { return categoria; }

    @Override
    public String toString() {
        return String.format("Pedido #%d | Cliente: %s | Categoria: %s | Valor: R$ %.2f | Valor Final: R$ %.2f | Status: %s",
                id, nomeCliente, categoria, valor, calcularValorFinal(), status);
    }
}
