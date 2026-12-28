package com.rumpus.common.Service;

import java.util.List;

import com.rumpus.common.Dao.IDaoJpa;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Model.AbstractModel;

abstract public class AbstractServiceJpa<MODEL extends AbstractModel<MODEL, ID>, ID,
        DAO extends IDaoJpa<MODEL, ID>>
        implements
            IService<MODEL, ID> {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(AbstractService.class);

    /**
     * The data access object for this service.
     */
    protected DAO daoJpa;

    public AbstractServiceJpa(DAO daoJpa) {
        this.daoJpa = daoJpa;
    }

    @Override
    public MODEL getById(ID id) {
        LOGGER.infoLevel("getById(id)");
        return this.daoJpa.getReferenceById(id);
    }

    @Override
    public List<MODEL> getAll() {
        LOGGER.infoLevel("getAll()");
        return this.daoJpa.findAll();
    }

    @Override
    public MODEL add(MODEL rumpusModel) {
        LOGGER.infoLevel("add()");
        return this.daoJpa.save(rumpusModel);
    }

    @Override
    public boolean remove(ID id) {
        LOGGER.infoLevel("remove(id)");
        this.daoJpa.deleteById(id);
        return true; // TODO: obvious hack for now
    }

    @Override
    public MODEL update(ID id, MODEL updatedModel) { // TODO: doesn't need id
        LOGGER.infoLevel("update()");
        return this.daoJpa.save(updatedModel);
    }
}
