package com.rumpus.common.Service;

import com.rumpus.common.Manager.IManageable;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rumpus.common.Model.AbstractModel;

/**
 * Service interface
 * <p>
 * This interface defines the methods that all services must implement
 * <p>
 * This interface is used by the {@link AbstractService} class
 */
@Service
public interface IService<MODEL extends AbstractModel<MODEL, ID>, ID> extends IManageable {

    /**
     * Get the MODEL with the given id
     *
     * @param id
     *            MODEL id to look for
     * @return MODEL if found, null if not
     */
    public MODEL getById(ID id);

    /**
     * Get all the MODELs from this service
     *
     * @return List of MODELs
     */
    public List<MODEL> getAll();

    /**
     * Get all models using pagination and sorting.
     *
     * @param pageable
     *            pagination and sorting configuration
     * @return page of models
     */
    Page<MODEL> getAll(Pageable pageable);

    /**
     * Add a MODEL using this service
     *
     * @param rumpusModel
     *            MODEL to add
     * @return MODEL if added, null if not
     */
    @Transactional(rollbackFor = Exception.class)
    public MODEL add(MODEL rumpusModel);

    /**
     * Remove a MODEL using this service
     *
     * @param id
     *            MODEL id to remove
     * @return true if removed, false if not
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean remove(ID id);

    /**
     * Update a MODEL using this service
     *
     * @param id
     *            MODEL id to update
     * @param updatedModel
     *            MODEL to update with
     * @return MODEL if updated, null if not
     */
    @Transactional(rollbackFor = Exception.class)
    public MODEL update(ID id, MODEL updatedModel);
}
