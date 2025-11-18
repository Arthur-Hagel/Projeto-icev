package br.icev.vendas;

import br.icev.vendas.excecoes.QuantidadeInvalidaException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Carrinho {
    
    // O mapa armazena o Produto (chave) e a quantidade (valor)
    private final Map<Produto, Integer> itens = new HashMap<>();

    /**
     * Adiciona uma quantidade de um Produto ao carrinho.
     * @param produto O produto a ser adicionado.
     * @param quantidade A quantidade a ser adicionada (deve ser > 0).
     * @throws QuantidadeInvalidaException se a quantidade for menor ou igual a zero.
     */
    public void adicionar(Produto produto, int quantidade) throws QuantidadeInvalidaException {
        if (quantidade <= 0) {
            throw new QuantidadeInvalidaException("Quantidade inválida: deve ser maior que zero.");
        }
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }

        int atual = itens.getOrDefault(produto, 0);
        itens.put(produto, atual + quantidade);
    }

    /**
     * Calcula o valor total dos produtos no carrinho antes de qualquer desconto.
     * @return O subtotal com 2 casas decimais.
     */
    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Produto, Integer> e : itens.entrySet()) {
            Produto p = e.getKey();
            int q = e.getValue();
            BigDecimal linha = p.getPrecoUnitario().multiply(BigDecimal.valueOf(q));
            subtotal = subtotal.add(linha);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula o total a ser pago após a aplicação de uma PolíticaDesconto.
     * @param politica A estratégia de desconto a ser aplicada.
     * @return O valor final do pedido.
     */
    public BigDecimal getTotalCom(PoliticaDesconto politica) {
        BigDecimal subtotal = getSubtotal();
        BigDecimal total = politica.aplicarDesconto(subtotal);
        
        if (total == null) total = BigDecimal.ZERO;
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Retorna a soma de todas as quantidades de produtos no carrinho.
     * @return O número total de itens.
     */
    public int getTotalItens() {
        int soma = 0;
        for (int q : itens.values()) soma += q;
        return soma;
    }

    // --- MÉTODOS ADICIONADOS PARA INTERAÇÃO COM CHECKOUT/ESTOQUE ---

    /**
     * Fornece acesso ao mapa interno de itens. Essencial para que a classe Checkout 
     * possa iterar e reservar o estoque.
     * @return Uma view não modificável do mapa de itens (Produto -> Quantidade).
     */
    public Map<Produto, Integer> getItens() {
        return Collections.unmodifiableMap(itens);
    }

    /**
     * Converte o mapa de Produto -> Quantidade para Código (String) -> Quantidade (Integer).
     * Essencial para a construção do objeto Pedido final e para a reserva no Estoque.
     * @return O mapa de itens no formato que o Estoque/Pedido exige.
     */
    public Map<String, Integer> getItensParaPedido() {
        Map<String, Integer> itensParaPedido = new HashMap<>();
        for (Map.Entry<Produto, Integer> e : itens.entrySet()) {
            itensParaPedido.put(e.getKey().getCodigo(), e.getValue());
        }
        return itensParaPedido;
    }
}