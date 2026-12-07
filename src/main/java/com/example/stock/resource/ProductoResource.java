package com.example.stock.resource;

import com.example.stock.dto.StockProductoResponse;
import com.example.stock.entity.Producto;
import com.example.stock.repository.ProductoRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/productos")
@Produces(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    ProductoRepository productoRepository;

    @GET
    public List<Producto> listarProductos() {
        return productoRepository.listAll();
    }

    @GET
    @Path("/{sku}/stock")
    public StockProductoResponse consultarStockPorSku(@PathParam("sku") String sku) {
        Producto p = productoRepository.buscarPorSku(sku)
                .orElseThrow(() -> new NotFoundException("No existe el SKU " + sku));
        return new StockProductoResponse(p.getSku(), p.getNombre(), p.getStock(), p.getPrecio());
    }

    @GET
    @Path("/stock-bajo/{umbral}")
    public List<StockProductoResponse> listarStockBajo(@PathParam("umbral") Integer umbral) {
        return productoRepository.listarConStockMenorIgualA(umbral)
                .stream()
                .map(p -> new StockProductoResponse(p.getSku(), p.getNombre(), p.getStock(), p.getPrecio()))
                .toList();
    }
}
