package com.rumpus.common.DTO;

/**
 * Contract for request DTOs that update existing domain models.
 *
 * @param MODEL
 *            domain model type
 */
public interface IUpdateRequest<MODEL> {

    /**
     * Applies the request data to an existing model.
     *
     * @param existingModel
     *            existing model to update
     * @return updated model
     */
    MODEL toModel(MODEL existingModel);
}
