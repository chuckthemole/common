package com.rumpus.common.Log.Execution.Dao.jdbc;

import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import org.jooq.Condition;
import org.jooq.Query;
import org.jooq.impl.DSL;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.rumpus.common.Dao.TableDefinition;
import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.Execution.Dao.IExecutionLogDao;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntry;
import com.rumpus.common.Log.Execution.ExecutionLogEntry.ExecutionLogEntryRowMapper;

/**
 * JDBC implementation of {@link IExecutionLogDao}.
 *
 * Provides persistence and retrieval operations for execution log entries.
 *
 * Execution log entries are append-only. Existing entries cannot be updated.
 *
 * @see IExecutionLogDao
 * @see ExecutionLogEntry
 */
public class ExecutionLogDao
        extends AbstractApiDBJdbc<ExecutionLogEntry, UUID>
        implements IExecutionLogDao {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ExecutionLogDao.class);

    // =========================================================================
    // Database Columns
    // =========================================================================

    private static final String ID = "id";
    private static final String EXECUTION_ID = "execution_id";
    private static final String TIMESTAMP = "timestamp";
    private static final String LEVEL = "level";
    private static final String LOGGER_NAME = "logger_name";
    private static final String THREAD_NAME = "thread_name";
    private static final String MESSAGE = "message";
    private static final String THROWABLE = "throwable";

    // =========================================================================
    // Constructor
    // =========================================================================

    public ExecutionLogDao(
            DataSource dataSource,
            String executionLogTable) {

        super(
                dataSource,
                TableDefinition.builder()
                        .main(executionLogTable)
                        .build(),
                ExecutionLogEntryRowMapper.create(),
                UUID.class);
    }

    // =========================================================================
    // Queries
    // =========================================================================

    /**
     * Retrieve all log entries belonging to a specific execution.
     *
     * Results are ordered chronologically, oldest first. The entry ID
     * provides a deterministic secondary ordering for matching timestamps.
     *
     * @param executionId execution UUID
     * @param pageable    pagination configuration
     * @return page of execution log entries
     */
    @Override
    public Page<ExecutionLogEntry> findAllByExecutionId(
            UUID executionId,
            Pageable pageable) {

        LOGGER.infoLevel("ExecutionLogDao::findAllByExecutionId()");

        if (executionId == null) {
            throw new IllegalArgumentException(
                    "Execution ID must not be null.");
        }

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Pageable must not be null.");
        }

        final Condition condition = DSL.field(EXECUTION_ID, String.class)
                .eq(executionId.toString());

        // ---------------------------------------------------------------------
        // Count matching entries
        // ---------------------------------------------------------------------

        final Query countQuery = this.dslContext
                .selectCount()
                .from(DSL.table(this.mainTable()))
                .where(condition);

        LOGGER.infoLevel(
                "Execution log count SQL: " + countQuery.getSQL());

        final Long total = this.jdbc.queryForObject(
                countQuery.getSQL(),
                Long.class,
                countQuery.getBindValues().toArray());

        final long totalElements = total != null ? total : 0L;

        LOGGER.infoLevel(
                "Total execution log entries: " + totalElements);

        // ---------------------------------------------------------------------
        // Retrieve requested page
        // ---------------------------------------------------------------------

        var baseQuery = this.dslContext
                .select()
                .from(DSL.table(this.mainTable()))
                .where(condition)
                .orderBy(
                        DSL.field(TIMESTAMP).desc(),
                        DSL.field(ID).desc());

        var query = pageable.isPaged()
                ? baseQuery.limit(pageable.getPageSize())
                        .offset(Math.toIntExact(pageable.getOffset()))
                : baseQuery;

        LOGGER.infoLevel(
                "Execution log retrieval SQL: " + query.getSQL());

        final List<ExecutionLogEntry> results = this.jdbc.query(
                query.getSQL(),
                this.mapper,
                query.getBindValues().toArray());

        LOGGER.infoLevel(
                "Execution log entries returned: " + results.size());

        return new PageImpl<>(
                results,
                pageable,
                totalElements);
    }

    // =========================================================================
    // Create
    // =========================================================================

    /**
     * Insert a new execution log entry.
     *
     * Execution log entries are immutable. An ID must be assigned before
     * persistence, normally when the entry is created by the appender.
     *
     * @param model execution log entry to persist
     * @return persisted execution log entry
     */
    @Override
    protected ExecutionLogEntry doAdd(ExecutionLogEntry model) {

        LOGGER.infoLevel("ExecutionLogDao::doAdd() - Starting.");

        try {
            LOGGER.infoLevel("ExecutionLogDao::doAdd() - Validating model.");

            validateModel(model);

            LOGGER.infoLevel(
                    "ExecutionLogDao::doAdd() - Model validated. ID: "
                            + model.getId()
                            + ", Execution ID: "
                            + model.getExecutionId());

            LOGGER.infoLevel("ExecutionLogDao::doAdd() - Building insert query.");

            final Query query = this.dslContext
                    .insertInto(
                            DSL.table(this.mainTable()),
                            DSL.field(ID),
                            DSL.field(EXECUTION_ID),
                            DSL.field(TIMESTAMP),
                            DSL.field(LEVEL),
                            DSL.field(LOGGER_NAME),
                            DSL.field(THREAD_NAME),
                            DSL.field(MESSAGE),
                            DSL.field(THROWABLE))
                    .values(
                            DSL.val(model.getId().toString()),
                            DSL.val(model.getExecutionId().toString()),
                            DSL.val(model.getTimestamp()),
                            DSL.val(model.getLevel()),
                            DSL.val(model.getLoggerName()),
                            DSL.val(model.getThreadName()),
                            DSL.val(model.getMessage()),
                            DSL.val(model.getThrowable(), String.class));

            LOGGER.infoLevel(
                    "Execution log insert SQL: " + query.getSQL());

            final int rows = this.jdbc.update(
                    query.getSQL(),
                    query.getBindValues().toArray());

            LOGGER.infoLevel(
                    "Execution log insert affected rows: " + rows);

            if (rows != 1) {
                throw new IllegalStateException(
                        "Failed to insert execution log entry: "
                                + model.getId());
            }

            LOGGER.infoLevel(
                    "Execution log entry persisted: " + model.getId());

            return model;

        } catch (RuntimeException ex) {

            LOGGER.errorLevel(
                    "ExecutionLogDao::doAdd() failed: "
                            + ex.getClass().getName()
                            + " - "
                            + ex.getMessage());

            throw ex;
        }
    }

    // =========================================================================
    // Update
    // =========================================================================

    /**
     * Execution log entries are immutable and cannot be updated.
     *
     * @param id    execution log entry UUID
     * @param model replacement model
     * @return never returns
     */
    @Override
    protected ExecutionLogEntry doUpdate(
            UUID id,
            ExecutionLogEntry model) {

        LOGGER.warnLevel(
                "Attempted to update immutable execution log entry: " + id);

        throw new UnsupportedOperationException(
                "Execution log entries are immutable and cannot be updated.");
    }

    // =========================================================================
    // Validation
    // =========================================================================

    /**
     * Validate required execution log entry properties.
     *
     * @param model execution log entry being validated
     */
    private void validateModel(ExecutionLogEntry model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "Execution log entry must not be null.");
        }

        if (model.getId() == null) {
            throw new IllegalArgumentException(
                    "Execution log entry ID must not be null.");
        }

        if (model.getExecutionId() == null) {
            throw new IllegalArgumentException(
                    "Execution ID must not be null.");
        }

        if (model.getTimestamp() == null) {
            throw new IllegalArgumentException(
                    "Execution log timestamp must not be null.");
        }

        if (model.getMessage() == null) {
            throw new IllegalArgumentException(
                    "Execution log message must not be null.");
        }
    }
}
