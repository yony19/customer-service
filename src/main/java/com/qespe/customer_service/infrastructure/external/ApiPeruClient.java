package com.qespe.customer_service.infrastructure.external;

import com.qespe.customer_service.core.customer.dto.DocumentLookupResponse;
import com.qespe.customer_service.shared.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Cliente del proveedor de consulta de documentos (apiperu.dev). Se llama
 * server-side para no exponer el token en el navegador. Devuelve un DTO
 * normalizado; ante "no encontrado" lanza NotFoundException (-> 404).
 */
@Component
public class ApiPeruClient {

    private final RestClient client;

    public ApiPeruClient(
            @Value("${apiperu.base-url:https://apiperu.dev/api}") String baseUrl,
            @Value("${apiperu.token:}") String token
    ) {
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .defaultHeader("Accept", "application/json")
                // apiperu responde JSON tambien en errores (success:false); no
                // dejamos que RestClient lance por status, parseamos el body.
                .defaultStatusHandler(status -> true, (request, response) -> { })
                .build();
    }

    public DocumentLookupResponse lookupRuc(String ruc) {
        Map<String, Object> data = call("/ruc", Map.of("ruc", ruc));
        return new DocumentLookupResponse(
                "RUC",
                ruc,
                str(data.get("nombre_o_razon_social")),
                firstNonBlank(str(data.get("direccion_completa")), str(data.get("direccion")))
        );
    }

    public DocumentLookupResponse lookupDni(String dni) {
        Map<String, Object> data = call("/dni", Map.of("dni", dni));
        String fromParts = (str(data.get("nombres")) + " "
                + str(data.get("apellido_paterno")) + " "
                + str(data.get("apellido_materno"))).trim();
        return new DocumentLookupResponse(
                "DNI",
                dni,
                firstNonBlank(str(data.get("nombre_completo")), fromParts),
                null
        );
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> call(String uri, Map<String, Object> requestBody) {
        Map<String, Object> body;
        try {
            body = client.post().uri(uri).body(requestBody).retrieve().body(Map.class);
        } catch (RuntimeException ex) {
            throw new NotFoundException("No se pudo consultar el documento. Intenta de nuevo.");
        }
        if (body == null || !Boolean.TRUE.equals(body.get("success"))) {
            Object msg = body == null ? null : body.get("message");
            throw new NotFoundException(msg != null ? String.valueOf(msg) : "Documento no encontrado");
        }
        Object data = body.get("data");
        if (!(data instanceof Map)) {
            throw new NotFoundException("Respuesta invalida del servicio de documentos");
        }
        return (Map<String, Object>) data;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : b;
    }
}
