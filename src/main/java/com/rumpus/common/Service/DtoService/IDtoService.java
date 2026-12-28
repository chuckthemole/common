package com.rumpus.common.Service.DtoService;

import com.rumpus.common.Model.AbstractModel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.DTO.ICreateRequest;
import com.rumpus.common.DTO.IResponse;
import com.rumpus.common.DTO.IUpdateRequest;
import com.rumpus.common.Manager.IManageable;

public interface IDtoService<MODEL extends AbstractModel<MODEL, ID>, ID,
        CREATE extends ICreateRequest<MODEL>, UPDATE extends IUpdateRequest<MODEL>,
        RESPONSE extends IResponse<MODEL>>
        extends
            IManageable {

    RESPONSE create(CREATE request);

    RESPONSE getResponseById(ID id);

    RESPONSE updateResponse(ID id, UPDATE request);

    Page<RESPONSE> getAllResponses(Pageable pageable);

    boolean delete(ID id);
}
