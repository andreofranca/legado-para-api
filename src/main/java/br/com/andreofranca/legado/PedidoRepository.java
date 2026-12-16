package br.com.andreofranca.legado;

import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/** SQL parametrizado; a regra fina continua na package pedido_pkg. */
@ApplicationScoped
public class PedidoRepository {
    private final DataSource ds;
    public PedidoRepository(DataSource ds) { this.ds = ds; }

    public long inserir(PedidoDTO dto) {
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            long id;
            try (PreparedStatement ps = c.prepareStatement(
                    "insert into pedido (cliente, desconto_pct) values (?, ?)",
                    new String[]{"ID"})) {
                ps.setString(1, dto.cliente());
                ps.setBigDecimal(2, dto.descontoPct() == null ? BigDecimal.ZERO : dto.descontoPct());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); id = rs.getLong(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "insert into pedido_item (pedido_id, descricao, quantidade, preco_unitario) values (?,?,?,?)")) {
                for (var item : dto.itens()) {
                    ps.setLong(1, id);
                    ps.setString(2, item.descricao());
                    ps.setBigDecimal(3, item.quantidade());
                    ps.setBigDecimal(4, item.precoUnitario());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            // mesma regra que a tela Forms chama: confirmar valida e recalcula
            try (var cs = c.prepareCall("{call pedido_pkg.confirmar(?)}")) {
                cs.setLong(1, id); cs.execute();
            }
            c.commit();
            return id;
        } catch (Exception e) {
            throw new RegraNegocioException("Falha ao gravar pedido: " + e.getMessage());
        }
    }

    public BigDecimal total(long id) {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("select total from pedido where id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new RegraNegocioException("Pedido inexistente: " + id);
                return rs.getBigDecimal(1);
            }
        } catch (RegraNegocioException e) { throw e; }
          catch (Exception e) { throw new RegraNegocioException(e.getMessage()); }
    }
}
