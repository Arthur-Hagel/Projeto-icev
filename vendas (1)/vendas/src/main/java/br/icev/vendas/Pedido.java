package br.icev.vendas;

import java.math.BigDecimal;
import java.util.Map;

public class Pedido {

    public enum Status {
        PENDENTE,
        PAGO,
        CANCELADO
    }
    
    private final Map<String, Integer> itens;
    private final BigDecimal total;
    private final String autorizacaoPagamento;
    private final Status status;

    public Pedido(Map<String, Integer> itens, BigDecimal total, String autorizacaoPagamento, Status status) {
        this.itens = itens;
        this.total = total.setScale(2, BigDecimal.ROUND_HALF_UP);
        this.autorizacaoPagamento = autorizacaoPagamento;
        this.status = status;
    }

    // Getters para checagem em testes (necessários para o CheckoutTeste)

    public BigDecimal getTotal() {
        return total;
    }

    // Nome esperado pelos testes: getTotalPago()
    public BigDecimal getTotalPago() {
        return total;
    }

    public Status getStatus() {
        return status;
    }

    // Nome esperado pelos testes: getCodigoAutorizacao()
    public String getCodigoAutorizacao() {
        return this.autorizacaoPagamento;
    }

    // Mantém compatibilidade com possíveis usos antigos
    public String getAutorizacaoPagamento() {
        return autorizacaoPagamento;
    }

    // Retorna a quantidade do item pelo código
    public int getQuantidadeItem(String codigo) {
        if (codigo == null) return 0;
        return itens.getOrDefault(codigo, 0);
    }

}