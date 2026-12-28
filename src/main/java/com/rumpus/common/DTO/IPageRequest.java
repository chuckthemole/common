package com.rumpus.common.DTO;

public interface IPageRequest {

    int getPage();

    int getSize();

    default String getSortBy() {
        return null;
    }

    default boolean isDescending() {
        return false;
    }
}
