package com.duoc.pasteleria.boleta.client;

import com.duoc.pasteleria.boleta.dto.ProductoRemotoResponse;
import com.duoc.pasteleria.boleta.dto.StockRequest;
import com.duoc.pasteleria.boleta.exception.BadRequestException;
import com.duoc.pasteleria.boleta.exception.ConflictException;
import com.duoc.pasteleria.boleta.exception.ServicioNoDisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class ProductoClient {

    private static final String SERVICIO_NO_DISPONIBLE = "El servicio de productos no está disponible";

    private final RestClient restClient;

    public ProductoClient(@Qualifier("productoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ProductoRemotoResponse obtener(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/productos/{id}", id)
                    .retrieve()
                    .body(ProductoRemotoResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new BadRequestException("El producto " + id + " no existe");
        } catch (RestClientException e) {
            log.error("Error al consultar el producto {}: {}", id, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }

    public void descontar(Long id, Integer cantidad) {
        try {
            restClient.patch()
                    .uri("/api/v1/internal/productos/{id}/stock/descontar", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new StockRequest(cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictException("Stock insuficiente para el producto " + id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new BadRequestException("El producto " + id + " no existe");
        } catch (RestClientException e) {
            log.error("Error al descontar stock del producto {}: {}", id, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }

    public void reponer(Long id, Integer cantidad) {
        try {
            restClient.patch()
                    .uri("/api/v1/internal/productos/{id}/stock/reponer", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new StockRequest(cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Error al reponer stock del producto {}: {}", id, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }
}
