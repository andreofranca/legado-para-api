package br.com.andreofranca.legado;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;

/** Validacao de borda + orquestracao. Regra de negocio: pedido_pkg no banco. */
@ApplicationScoped
public class PedidoService {
    private final PedidoRepository repo;
    public PedidoService(PedidoRepository repo) { this.repo = repo; }

    public PedidoDTO.PedidoCriado criar(PedidoDTO dto) {
        validar(dto);
        long id = repo.inserir(dto);
        return new PedidoDTO.PedidoCriado(id, "CONFIRMADO", repo.total(id));
    }

    static void validar(PedidoDTO dto) {
        if (dto == null || dto.cliente() == null || dto.cliente().isBlank())
            throw new RegraNegocioException("Cliente e obrigatorio.");
        if (dto.itens() == null || dto.itens().isEmpty())
            throw new RegraNegocioException("Pedido sem itens nao pode ser confirmado.");
        if (dto.descontoPct() != null
                && (dto.descontoPct().signum() < 0
                    || dto.descontoPct().compareTo(BigDecimal.valueOf(100)) > 0))
            throw new RegraNegocioException("Desconto percentual invalido.");
        for (var item : dto.itens()) {
            if (item.quantidade() == null || item.quantidade().signum() <= 0)
                throw new RegraNegocioException("Quantidade deve ser positiva.");
            if (item.precoUnitario() == null || item.precoUnitario().signum() < 0)
                throw new RegraNegocioException("Preco unitario invalido.");
        }
    }
}
