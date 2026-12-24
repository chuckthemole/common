package com.rumpus.common.Model;

/**
 * Parent class for AbstractMetaData.
 * <p>
 * Currently using this as a buffer between AbstractMetaData and
 * AbstractCommonObject.
 * <p>
 * This is needed since AbstractMetaData is Serializable. The parent class above
 * the last Serializable class needs to have a no-arg constructor and
 * AbstractCommonObject does not.
 * <p>
 * TODO: Update - removed AbstractCommonObject so do we still need this? Look
 * into.
 */
abstract public class AbstractMeta {
    public AbstractMeta() {
    }
}
