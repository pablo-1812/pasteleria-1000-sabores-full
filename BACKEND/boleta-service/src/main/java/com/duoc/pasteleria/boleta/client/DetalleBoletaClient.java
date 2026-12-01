package com.duoc.pasteleria.boleta.client;

import com.duoc.pasteleria.boleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.boleta.dto.DetalleItemRequest;
import com.duoc.pasteleria.boleta.dto.DetalleLoteRequest;
import com.duoc.pasteleria.boleta.exception.ConflictException;
import com.duoc.pasteleria.boleta.exception.ServicioNoDisponibleException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class DetalleBoletaClient {

    private static final String SERVICIO_NO_DISPONIBLE = "El servicio de detalles de boleta no está disponible";

    private final RestClient restClient;

    public DetalleBoletaClient(@Qualifier("detalleRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public List<DetalleBoletaResponse> crear(Long boletaId, List<DetalleItemRequest> items) {
        try {
            return restClient.post()
                    .uri("/api/v1/internal/detalles-boleta")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new DetalleLoteRequest(boletaId, items))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DetalleBoletaResponse>>() {
                    });
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictException("No se pudieron guardar los detalles de la boleta " + boletaId);
        } catch (RestClientException e) {
            log.error("Error al guardar los detalles de la boleta {}: {}", boletaId, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }

    public List<DetalleBoletaResponse> listarPorBoleta(Long boletaId) {
        try {
            return restClient.get()
                    .uri("/api/v1/internal/detalles-boleta/boleta/{boletaId}", boletaId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DetalleBoletaResponse>>() {
                    });
        } catch (RestClientException e) {
            log.error("Error al consultar los detalles de la boleta {}: {}", boletaId, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }

    public void eliminarPorBoleta(Long boletaId) {
        try {
            restClient.delete()
                    .uri("/api/v1/internal/detalles-boleta/boleta/{boletaId}", boletaId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Error al borrar los detalles de la boleta {}: {}", boletaId, e.getMessage());
            throw new ServicioNoDisponibleException(SERVICIO_NO_DISPONIBLE);
        }
    }
}
