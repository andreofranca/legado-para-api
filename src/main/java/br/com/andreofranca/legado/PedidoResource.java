package br.com.andreofranca.legado;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/pedidos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PedidoResource {
    private final PedidoService service;
    public PedidoResource(PedidoService service) { this.service = service; }

    @POST
    public Response criar(PedidoDTO dto) {
        try {
            return Response.status(Response.Status.CREATED).entity(service.criar(dto)).build();
        } catch (RegraNegocioException e) {
            return Response.status(422).entity(Map.of("erro", e.getMessage())).build();
        }
    }
}
