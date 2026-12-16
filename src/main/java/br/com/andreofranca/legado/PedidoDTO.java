package br.com.andreofranca.legado;

import java.math.BigDecimal;
import java.util.List;

public record PedidoDTO(String cliente, BigDecimal descontoPct, List<ItemDTO> itens) {
    public record ItemDTO(String descricao, BigDecimal quantidade, BigDecimal precoUnitario) {}
    public record PedidoCriado(long id, String status, BigDecimal total) {}
}
