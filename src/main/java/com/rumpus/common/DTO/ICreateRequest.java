package com.rumpus.common.DTO;

/**
 * Common contract for DTOs that create domain models.
 *
 * @param <MODEL>
 *            model type produced by the request
 */
public interface ICreateRequest<MODEL> {

    /**
     * Converts this request into a model.
     *
     * @return model represented by this request
     */
    MODEL toModel();
}
