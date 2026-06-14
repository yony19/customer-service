package com.qespe.customer_service.core.customer.dto;

/**
 * Resultado normalizado de la consulta de un documento (RUC/DNI) contra el
 * proveedor externo (apiperu.dev). El frontend lo usa para autocompletar el
 * alta de cliente ingresando solo el numero de documento.
 */
public record DocumentLookupResponse(
        String documentType, // "RUC" | "DNI"
        String document,
        String name,         // razon social (RUC) o nombre completo (DNI)
        String address       // direccion fiscal (RUC); null para DNI
) {}
