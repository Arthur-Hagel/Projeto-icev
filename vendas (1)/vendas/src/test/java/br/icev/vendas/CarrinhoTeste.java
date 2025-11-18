package br.icev.vendas;

import br.icev.vendas.excecoes.QuantidadeInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/** NÃO ALTERE ESTES TESTES. Implemente as classes de produção para fazê-los passar. */
class CarrinhoTeste {

    private static Produto p(String codigo, String nome, String preco) {
        return new Produto(codigo, nome, new BigDecimal(preco));
    }

    @Test
    void somaItensComArredondamentos() throws QuantidadeInvalidaException {
        Carrinho carrinho = new Carrinho();
        Produto p1 = p("A", "Item A", "10.3333");
        Produto p2 = p("B", "Item B", "5.5555");
        // 1. Adicionar itens
        carrinho.adicionar(p1, 3); // Valor da linha: 10.33 * 3 = 30.99
        carrinho.adicionar(p2, 2); // Valor da linha: 5.56 * 2 = 11.12

        // 2. Calcular o resultado esperado: 30.99 + 11.12 = 42.11
        BigDecimal esperado = new BigDecimal("42.11").setScale(2, RoundingMode.HALF_UP);
        
        // 3. Verificar o subtotal do carrinho
        BigDecimal resultado = carrinho.getSubtotal();
        
        // Assegurar que o valor calculado é igual ao esperado, tanto em valor quanto em escala (2 casas decimais)
        assertEquals(esperado, resultado, "O subtotal deve ser 42.11 e ter escala 2.");
    }

    @Test
    void naoPermiteQuantidadeInvalida() {
        Carrinho c = new Carrinho();
        assertThrows(QuantidadeInvalidaException.class, () -> c.adicionar(p("A","Item A","10.00"), 0));
        assertThrows(QuantidadeInvalidaException.class, () -> c.adicionar(p("A","Item A","10.00"), -1));
    }

    @Test
    void acumulaQuantidadeMesmoCodigo() throws QuantidadeInvalidaException {
        Carrinho c = new Carrinho();
        c.adicionar(p("A","Item A","5.00"), 1);
        c.adicionar(p("A","Item A","5.00"), 3);
        assertEquals(4, c.getTotalItens());
        assertEquals(new BigDecimal("20.00"), c.getSubtotal());
    }

    @Test
    void aplicaDescontoUmaUnicaVezENuncaNegativo() throws QuantidadeInvalidaException {
        Carrinho c = new Carrinho();
        c.adicionar(p("A","Item A","50.00"), 1);

        PoliticaDesconto dezPorCento = subtotal -> subtotal.multiply(new BigDecimal("0.90"));
        assertEquals(new BigDecimal("45.00"), c.getTotalCom(dezPorCento));

        PoliticaDesconto louco = subtotal -> new BigDecimal("-9999");
        assertEquals(new BigDecimal("0.00"), c.getTotalCom(louco));
    }
}
