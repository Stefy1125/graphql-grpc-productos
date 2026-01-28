package com.stefhany.graphql_grpc_firebase.grpc;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.stream.Collectors;

@GrpcService
public class ProductoGrpcService extends ProductoServiceGrpc.ProductoServiceImplBase {

    private final Firestore db = FirestoreClient.getFirestore();

    // 📌 LIST
    @Override
    public void listarProductos(
            ListarRequest request,
            StreamObserver<ListarResponse> responseObserver) {

        try {
            List<Producto> productos = db.collection("productos")
                    .get()
                    .get()
                    .getDocuments()
                    .stream()
                    .map(doc -> Producto.newBuilder()
                            .setId(doc.getId())
                            .setNombre(doc.getString("nombre"))
                            .setDescripcion(doc.getString("descripcion"))
                            .setPrecio(doc.getDouble("precio"))
                            .build())
                    .collect(Collectors.toList());

            ListarResponse response = ListarResponse.newBuilder()
                    .addAllProductos(productos)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // 📌 BY ID
    @Override
    public void obtenerProducto(
            IdRequest request,
            StreamObserver<ProductoResponse> responseObserver) {

        try {
            var doc = db.collection("productos")
                    .document(request.getId())
                    .get()
                    .get();

            if (!doc.exists()) {
                responseObserver.onError(
                        new RuntimeException("Producto no encontrado"));
                return;
            }

            Producto producto = Producto.newBuilder()
                    .setId(doc.getId())
                    .setNombre(doc.getString("nombre"))
                    .setDescripcion(doc.getString("descripcion"))
                    .setPrecio(doc.getDouble("precio"))
                    .build();

            responseObserver.onNext(
                    ProductoResponse.newBuilder()
                            .setProducto(producto)
                            .build());

            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // 📌 CREATE
    @Override
    public void crearProducto(
            CrearProductoRequest request,
            StreamObserver<ProductoResponse> responseObserver) {

        try {
            var docRef = db.collection("productos").document();

            docRef.set(
                    java.util.Map.of(
                            "nombre", request.getNombre(),
                            "descripcion", request.getDescripcion(),
                            "precio", request.getPrecio()
                    )
            ).get();

            Producto producto = Producto.newBuilder()
                    .setId(docRef.getId())
                    .setNombre(request.getNombre())
                    .setDescripcion(request.getDescripcion())
                    .setPrecio(request.getPrecio())
                    .build();

            responseObserver.onNext(
                    ProductoResponse.newBuilder()
                            .setProducto(producto)
                            .build());

            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // 📌 UPDATE
    @Override
    public void actualizarProducto(
            ActualizarProductoRequest request,
            StreamObserver<ProductoResponse> responseObserver) {

        try {
            var docRef = db.collection("productos")
                    .document(request.getId());

            if (!docRef.get().get().exists()) {
                responseObserver.onError(
                        new RuntimeException("Producto no encontrado"));
                return;
            }

            docRef.update(
                    "nombre", request.getNombre(),
                    "descripcion", request.getDescripcion(),
                    "precio", request.getPrecio()
            ).get();

            Producto producto = Producto.newBuilder()
                    .setId(request.getId())
                    .setNombre(request.getNombre())
                    .setDescripcion(request.getDescripcion())
                    .setPrecio(request.getPrecio())
                    .build();

            responseObserver.onNext(
                    ProductoResponse.newBuilder()
                            .setProducto(producto)
                            .build());

            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // 📌 DELETE
    @Override
    public void eliminarProducto(
            IdRequest request,
            StreamObserver<EliminarResponse> responseObserver) {

        try {
            db.collection("productos")
                    .document(request.getId())
                    .delete()
                    .get();

            responseObserver.onNext(
                    EliminarResponse.newBuilder()
                            .setEliminado(true)
                            .build());

            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
