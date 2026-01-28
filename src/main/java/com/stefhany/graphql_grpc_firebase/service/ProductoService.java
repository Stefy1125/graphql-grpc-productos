package com.stefhany.graphql_grpc_firebase.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.stefhany.graphql_grpc_firebase.model.Producto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class ProductoService {

  private static final String COLLECTION = "productos";

  private Firestore db() {
    return FirestoreClient.getFirestore();
  }

  public List<Producto> listar(int limit, int offset)
      throws ExecutionException, InterruptedException {

    ApiFuture<QuerySnapshot> future = db().collection(COLLECTION)
        .limit(limit + offset)
        .get();

    List<QueryDocumentSnapshot> docs = future.get().getDocuments();

    if (docs == null || docs.isEmpty()) {
      return List.of();
    }

    return docs.stream()
        .skip(offset)
        .map(doc -> toProducto(doc.getId(), doc.getData()))
        .toList();
  }

  public Producto obtenerPorId(String id)
      throws ExecutionException, InterruptedException {

    DocumentSnapshot doc = db().collection(COLLECTION).document(id).get().get();
    if (!doc.exists()) return null;

    return toProducto(doc.getId(), doc.getData());
  }

  public Producto crear(String nombre, String descripcion, BigDecimal precio)
      throws ExecutionException, InterruptedException {

    Map<String, Object> data = new HashMap<>();
    data.put("nombre", nombre);
    data.put("descripcion", descripcion);
    data.put("precio", precio.doubleValue());

    DocumentReference ref = db().collection(COLLECTION).add(data).get();
    DocumentSnapshot snap = ref.get().get();

    return toProducto(ref.getId(), snap.getData());
  }

  public Producto actualizar(String id, String nombre, String descripcion, BigDecimal precio)
      throws ExecutionException, InterruptedException {

    Map<String, Object> updates = new HashMap<>();
    if (nombre != null) updates.put("nombre", nombre);
    if (descripcion != null) updates.put("descripcion", descripcion);
    if (precio != null) updates.put("precio", precio.doubleValue());

    db().collection(COLLECTION).document(id)
        .set(updates, SetOptions.merge())
        .get();

    DocumentSnapshot doc = db().collection(COLLECTION).document(id).get().get();
    if (!doc.exists()) return null;

    return toProducto(doc.getId(), doc.getData());
  }

  public boolean eliminar(String id)
      throws ExecutionException, InterruptedException {

    var docRef = db().collection(COLLECTION).document(id);
    var snapshot = docRef.get().get();

    if (!snapshot.exists()) return false;

    docRef.delete().get();
    return true;
  }

  private Producto toProducto(String id, Map<String, Object> data) {
    String nombre = (String) data.get("nombre");
    String descripcion = (String) data.getOrDefault("descripcion", null);

    Object p = data.get("precio");
    BigDecimal precio =
        (p instanceof Number n) ? BigDecimal.valueOf(n.doubleValue()) : BigDecimal.ZERO;

    return new Producto(id, nombre, descripcion, precio);
  }
}
