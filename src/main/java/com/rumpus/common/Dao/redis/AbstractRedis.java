package com.rumpus.common.Dao.redis;

import java.util.Optional;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Model.AbstractModel;

public class AbstractRedis<MODEL extends AbstractModel<MODEL, ?>> {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(AbstractRedis.class);

    IRedisRepository<MODEL> repository;

    public AbstractRedis(IRedisRepository<MODEL> repository) {
        this.repository = repository;
    }

    public Optional<MODEL> get(String id) {
        LOGGER.infoLevel("AbstractRedis::get(id)");
        return this.repository.findById(id);
    }

    public MODEL save(MODEL model) {
        LOGGER.infoLevel("AbstractRedis::save()");
        return this.repository.save(model);
    }

    public void delete(String id) {
        LOGGER.infoLevel("AbstractRedis::delete(id)");
        this.repository.deleteById(id);
    }

    public Iterable<MODEL> getAll() {
        LOGGER.infoLevel("AbstractRedis::getAll()");
        return this.repository.findAll();
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
