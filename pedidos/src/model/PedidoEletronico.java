package model;

import enums.Categoria;
import exceptions.ValorInvalidoException;
import interfaces.Entregavel;

public class PedidoEletronico extends Pedido implements Entregavel {

    private static final double DESCONTO = 0.10;
    private static final double FRETE = 20.0;

    public PedidoEletronico(String nomeCliente, double valor) throws ValorInvalidoException {
        super(nomeCliente, valor, Categoria.ELETRONICO);
    }

    @Override
    public double calcularValorFinal() {
        return getValor() * (1 - DESCONTO) + calcularFrete();
    }

    @Override
    public double calcularFrete() {
        return FRETE;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Frete: R$ %.2f", calcularFrete());
    }
}
