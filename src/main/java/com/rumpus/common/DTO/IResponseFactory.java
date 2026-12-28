package com.rumpus.common.DTO;

import java.util.Objects;

/**
 * Factory contract for creating response DTOs from domain models.
 *
 * @param <MODEL>
 *            source model type
 * @param <RESPONSE>
 *            response DTO type
 */
public interface IResponseFactory<MODEL, RESPONSE> {

    /**
     * Creates a response DTO from a validated domain model. Prefer using
     * {@link #from(Object)} over this for null validation.
     *
     * @param model
     *            source model
     * @return response DTO
     */
    RESPONSE create(MODEL model);

    /**
     * Validates the supplied model and creates its response DTO.
     *
     * @param model
     *            source model
     * @return response DTO
     */
    default RESPONSE from(MODEL model) {
        Objects.requireNonNull(model, "Model cannot be null");
        return create(model);
    }
}
