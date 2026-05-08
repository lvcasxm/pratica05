package model;

import enums.Categoria;
import exceptions.ValorInvalidoException;
import interfaces.Entregavel;

public class PedidoRoupa extends Pedido implements Entregavel {

    private static final double DESCONTO = 0.20;
    private static final double LIMITE_DESCONTO = 200.0;
    private static final double FRETE = 10.0;

    public PedidoRoupa(String nomeCliente, double valor) throws ValorInvalidoException {
        super(nomeCliente, valor, Categoria.ROUPA);
    }

    @Override
    public double calcularValorFinal() {
        double valorComDesconto = getValor();
        if (getValor() > LIMITE_DESCONTO) {
            valorComDesconto = getValor() * (1 - DESCONTO);
        }
        return valorComDesconto + calcularFrete();
    }

    @Override
    public double calcularFrete() {
        return FRETE;
    }

    @Override
    public String toString() {
        String desconto = getValor() > LIMITE_DESCONTO ? "20%" : "Sem desconto";
        return super.toString() + String.format(" | Desconto: %s | Frete: R$ %.2f", desconto, calcularFrete());
    }
}
