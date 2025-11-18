package br.icev.vendas;

import br.icev.vendas.excecoes.QuantidadeInvalidaException;
import br.icev.vendas.excecoes.SemEstoqueException;
import br.icev.vendas.excecoes.ErroPagamentoException;

import java.math.BigDecimal;
import java.util.Map;

public class Checkout {

    /**
     * Processa a transação de venda, conforme a assinatura do CheckoutTeste.
     */
    public Pedido checkout(
            Estoque est, 
            Carrinho carrinho, 
            GatewayPagamento gateway, 
            PoliticaDesconto politica, 
            Map<String, Integer> itensPorCodigo // Mapa de itens para a checagem inicial
    ) throws SemEstoqueException, ErroPagamentoException, QuantidadeInvalidaException {
        
        // 1. Validação de Estoque (para falhar antes da cobrança, se necessário)
        for (Map.Entry<String, Integer> entry : itensPorCodigo.entrySet()) {
            String codigo = entry.getKey();
            int quantidadeRequerida = entry.getValue();
            
            if (quantidadeRequerida <= 0) {
                 throw new QuantidadeInvalidaException("Quantidade inválida para o código: " + codigo);
            }
            
            // Verifica o estoque usando o método do EstoqueTestado
            if (est.getDisponivel(codigo) < quantidadeRequerida) {
                throw new SemEstoqueException("Sem estoque para " + codigo);
            }
        }
        
        // 2. Cálculo do Total
        BigDecimal total = carrinho.getTotalCom(politica);
        
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            // Se o valor for zero, considera-se pago.
            return new Pedido(carrinho.getItensPorCodigo(), total, "N/A", Pedido.Status.PAGO);
        }

        // 3. Cobrança e tratamento de falha (para 'repropagaFalhaDePagamentoSemAlterarEstoque')
        String autorizacao = null;
        try {
            autorizacao = gateway.cobrar(total);
        } catch (ErroPagamentoException e) {
            // A exceção de pagamento deve ser propagada. O carrinho/estoque não é afetado.
            throw e;
        }

        // 4. Finalização (Reserva de Estoque e Limpeza do Carrinho)
        carrinho.fecharCompra();

        // 5. Criação do Pedido
        return new Pedido(carrinho.getItensPorCodigo(), total, autorizacao, Pedido.Status.PAGO);
    }
}