package model;

import enums.Categoria;
import exceptions.ValorInvalidoException;

public class PedidoAlimento extends Pedido {

    private static final double FRETE = 5.0;

    public PedidoAlimento(String nomeCliente, double valor) throws ValorInvalidoException {
        super(nomeCliente, valor, Categoria.ALIMENTO);
    }

    @Override
    public double calcularValorFinal() {
        // Sem desconto, mas inclui frete interno (retirada no local ou taxa fixa)
        return getValor() + FRETE;
    }

    @Override
    public String toString() {
        return super.toString() + " | Frete: R$ 5,00 (fixo)";
    }
}
