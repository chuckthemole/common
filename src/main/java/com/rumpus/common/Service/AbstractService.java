package com.rumpus.common.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Dao.IDao;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Model.AbstractModel;

abstract public class AbstractService<MODEL extends AbstractModel<MODEL, ID>, ID,
        DAO extends IDao<MODEL, ID>>
        implements
            IService<MODEL, ID> {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(AbstractService.class);

    /**
     * The data access object for this service.
     */
    final protected DAO dao;

    public AbstractService(DAO dao) {
        this.dao = dao;
    }

    @Override
    public MODEL getById(ID id) {
        LOGGER.infoLevel("getById(id)");
        return this.dao.getById(id).orElseThrow();
    }

    @Override
    public List<MODEL> getAll() {
        LOGGER.infoLevel("getAll()");

        List<MODEL> models = this.dao.getAll();

        return models == null
                ? List.of()
                : models;
    }

    @Override
    public Page<MODEL> getAll(Pageable pageable) {
        LOGGER.infoLevel("getAll(pageable)");
        return dao.findAll(pageable);
    }

    @Override
    public MODEL add(MODEL rumpusModel) {
        LOGGER.infoLevel("add()");
        return this.dao.add(rumpusModel);
    }

    @Override
    public boolean remove(ID id) {
        LOGGER.infoLevel("remove(id)");
        return this.dao.remove(id);
    }

    @Override
    public MODEL update(ID id, MODEL updatedModel) {
        LOGGER.infoLevel("update()");
        return this.dao.update(id, updatedModel);
    }
}
