package com.rumpus.common.Service.DtoService;

import java.util.List;
import java.util.Objects;

import com.rumpus.common.DTO.ICreateRequest;
import com.rumpus.common.DTO.IResponse;
import com.rumpus.common.DTO.IResponseFactory;
import com.rumpus.common.DTO.IUpdateRequest;
import com.rumpus.common.Dao.IDao;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Model.AbstractModel;
import com.rumpus.common.Service.AbstractService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public abstract class AbstractDtoService<MODEL extends AbstractModel<MODEL, ID>, ID,
        DAO extends IDao<MODEL, ID>, CREATE extends ICreateRequest<MODEL>,
        UPDATE extends IUpdateRequest<MODEL>, RESPONSE extends IResponse<MODEL>>
        extends
            AbstractService<MODEL, ID, DAO>
        implements
            IDtoService<MODEL, ID, CREATE, UPDATE, RESPONSE> {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(AbstractDtoService.class);

    /**
     * Converts models into response DTOs.
     */
    protected final IResponseFactory<MODEL, RESPONSE> responseFactory;

    protected AbstractDtoService(
            DAO dao,
            IResponseFactory<MODEL, RESPONSE> responseFactory) {

        super(dao);

        this.responseFactory = responseFactory;
    }

    /**
     * Persists a new model and converts it to its response DTO.
     *
     * Intended for internal workflows where a model has already been constructed
     * and initialized.
     *
     * @param model
     *            model to persist
     * @return persisted model as a response DTO
     */
    protected RESPONSE createFromModel(MODEL model) {
        Objects.requireNonNull(model, "Model cannot be null");

        return this.toResponse(super.add(model));
    }

    /**
     * Updates an existing model and converts it to its response DTO.
     *
     * Intended for internal workflows where a model has already been constructed
     * and initialized.
     *
     * @param id
     *            model identifier
     * @param model
     *            updated model
     * @return updated model as a response DTO
     */
    protected RESPONSE updateFromModel(ID id, MODEL model) {
        Objects.requireNonNull(id, "Model ID cannot be null");
        Objects.requireNonNull(model, "Model cannot be null");

        return this.toResponse(super.update(id, model));
    }

    /**
     * Convert a model into a response DTO.
     */
    protected RESPONSE toResponse(MODEL model) {
        return responseFactory.from(model);
    }

    /**
     * Convert a list of models into response DTOs.
     */
    protected List<RESPONSE> toResponses(List<MODEL> models) {
        return models.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RESPONSE create(CREATE request) {
        Objects.requireNonNull(request, "Create request cannot be null");

        MODEL model = request.toModel();

        // Allow subclasses to perform additional model initialization.
        this.initializeForCreate(model, request);

        return this.toResponse(super.add(model));
    }

    /**
     * Performs additional initialization of a model before persistence.
     *
     * Subclasses may override this method when model creation requires additional
     * information that is not supplied by the create request.
     *
     * @param model
     *            model created from the request
     * @param request
     *            original create request
     */
    protected void initializeForCreate(MODEL model, CREATE request) {
        // Default implementation intentionally does nothing.
    }

    @Override
    public RESPONSE getResponseById(ID id) {
        return toResponse(super.getById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RESPONSE updateResponse(ID id, UPDATE request) {
        MODEL existingModel = super.getById(id);

        MODEL updatedModel = request.toModel(existingModel);

        return toResponse(super.update(id, updatedModel));
    }

    @Override
    public Page<RESPONSE> getAllResponses(Pageable pageable) {
        LOGGER.infoLevel("getAll(pageable)");

        return super.getAll(pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(ID id) {
        return super.remove(id);
    }
}
