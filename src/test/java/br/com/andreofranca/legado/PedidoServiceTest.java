package br.com.andreofranca.legado;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PedidoServiceTest {
    private PedidoDTO dto(String cliente, List<PedidoDTO.ItemDTO> itens) {
        return new PedidoDTO(cliente, BigDecimal.TEN, itens);
    }
    private PedidoDTO.ItemDTO item() {
        return new PedidoDTO.ItemDTO("Item", BigDecimal.valueOf(2), BigDecimal.valueOf(50));
    }

    @Test void pedidoValidoPassa() {
        assertDoesNotThrow(() -> PedidoService.validar(dto("Exemplo", List.of(item()))));
    }
    @Test void semClienteFalha() {
        assertThrows(RegraNegocioException.class,
            () -> PedidoService.validar(dto(" ", List.of(item()))));
    }
    @Test void semItensFalha() {
        assertThrows(RegraNegocioException.class,
            () -> PedidoService.validar(dto("Exemplo", List.of())));
    }
    @Test void quantidadeNegativaFalha() {
        var ruim = new PedidoDTO.ItemDTO("Item", BigDecimal.valueOf(-1), BigDecimal.TEN);
        assertThrows(RegraNegocioException.class,
            () -> PedidoService.validar(dto("Exemplo", List.of(ruim))));
    }
}
