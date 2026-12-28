package com.rumpus.common.DTO;

import java.util.List;

public interface IPageResponse<MODEL> {

    List<MODEL> getContent();

    int getPage();

    int getSize();

    long getTotalElements();

    int getTotalPages();
}
