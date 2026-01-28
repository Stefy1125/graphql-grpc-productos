package com.stefhany.graphql_grpc_firebase.graphql;

import com.stefhany.graphql_grpc_firebase.model.Producto;
import com.stefhany.graphql_grpc_firebase.service.ProductoService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Controller
public class ProductoResolver {

  public record ProductoInput(String nombre, String descripcion, double precio) {}

  private final ProductoService service;

  public ProductoResolver(ProductoService service) {
    this.service = service;
  }

  // ---------------- Queries ----------------

  @QueryMapping
public List<Producto> productos(@Argument Integer limit, @Argument Integer offset)
    throws ExecutionException, InterruptedException {

  int l = (limit == null) ? 20 : limit;
  int o = (offset == null) ? 0 : offset;

  List<Producto> result = service.listar(l, o);

  // GraphQL JAMÁS debe recibir null
  return (result == null) ? List.of() : result;
}


  @QueryMapping
  public Producto productoPorId(@Argument String id)
      throws ExecutionException, InterruptedException {
    return service.obtenerPorId(id);
  }

  // ---------------- Mutations ----------------

  @MutationMapping
  public Producto crearProducto(@Argument ProductoInput input)
      throws ExecutionException, InterruptedException {
    try {
      if (input == null) {
        throw new IllegalArgumentException("El input es null");
      }
      if (input.nombre() == null || input.nombre().isBlank()) {
        throw new IllegalArgumentException("El nombre es requerido");
      }
      // Cuidado: si precio viene null desde el client, input.precio() puede dar NPE
      return service.crear(
          input.nombre(),
          input.descripcion(),
          BigDecimal.valueOf(input.precio())
      );
    } catch (Exception e) {
      // Log para ver la causa exacta
      System.err.println("[crearProducto] Error: " + e.getMessage());
      e.printStackTrace();
      // Re-lanza para que GraphQL lo reporte como error, en vez de devolver null
      throw e;
    }
  }


  @MutationMapping
  public Producto actualizarProducto(@Argument String id, @Argument ProductoInput input)
      throws ExecutionException, InterruptedException {
    return service.actualizar(
        id,
        input.nombre(),
        input.descripcion(),
        BigDecimal.valueOf(input.precio())
    );
  }

  @MutationMapping
  public Boolean eliminarProducto(@Argument String id)
      throws ExecutionException, InterruptedException {
    return service.eliminar(id);
  }

}