package com.stefhany.graphql_grpc_firebase.model;

import java.math.BigDecimal;

// Puedes usar Lombok si quieres (@Data, @AllArgsConstructor, @NoArgsConstructor)
public class Producto {
  private String id;
  private String nombre;
  private String descripcion;
  private BigDecimal precio;

  public Producto() {}

  public Producto(String id, String nombre, String descripcion, BigDecimal precio) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.precio = precio;
  }

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }

  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

  public BigDecimal getPrecio() { return precio; }
  public void setPrecio(BigDecimal precio) { this.precio = precio; }
}
