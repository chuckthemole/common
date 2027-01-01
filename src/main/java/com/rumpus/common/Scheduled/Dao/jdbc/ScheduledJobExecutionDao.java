
package com.rumpus.common.Scheduled.Dao.jdbc;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.Map;

import javax.sql.DataSource;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.jooq.SortField;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecutionRowMapper;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecutionStatusCount;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecutionStatusCountRowMapper;
import com.rumpus.common.Scheduled.ScheduledJobExecution.ScheduledJobExecution.Status;
import com.rumpus.common.util.JsonUtils;

public class ScheduledJobExecutionDao
        extends
        AbstractApiDBJdbc<ScheduledJobExecution, UUID>
        implements
        IScheduledJobExecutionDao {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(ScheduledJobExecutionDao.class);

    private static final String ID = "id";
    private static final String JOB_ID = "job_id";
    private static final String STATUS = "status";
    private static final String STARTED_AT = "started_at";
    private static final String COMPLETED_AT = "completed_at";
    private static final String CREATED_AT = "created_at";
    private static final String RESULT = "result";
    private static final String ERROR_MESSAGE = "error_message";
    private static final String DURATION_MS = "duration_ms";

    public ScheduledJobExecutionDao(
            DataSource dataSource,
            String scheduledJobExecutionTable) {

        super(
                dataSource,
                scheduledJobExecutionTable,
                ScheduledJobExecutionRowMapper.create(),
                UUID.class);
    }

    /**
     * Finds all executions associated with a scheduled job.
     *
     * Results are ordered newest first.
     */
    @Override
    public List<ScheduledJobExecution> findByJobId(UUID jobId) {
        Objects.requireNonNull(jobId, "jobId cannot be null");

        LOGGER.debugLevel("Finding scheduled job executions for job ID: {}", jobId.toString());

        try {
            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.selectFrom(DSL.table(DSL.name(mainTable())))
                    .where(DSL.field(DSL.name(JOB_ID), String.class)
                            .eq(jobId.toString()))
                    .orderBy(DSL.field(DSL.name(STARTED_AT)).desc());

            return jdbc.query(
                    query.getSQL(),
                    mapper,
                    query.getBindValues().toArray());

        } catch (Exception e) {
            LOGGER.errorLevel(
                    "Failed to find scheduled job executions for job ID: {}",
                    jobId.toString(),
                    e.toString());
            throw e;
        }
    }

    /**
     * Finds all executions matching the supplied status.
     *
     * Results are ordered newest first.
     */
    @Override
    public List<ScheduledJobExecution> findByStatus(Status status) {
        Objects.requireNonNull(status, "status cannot be null");

        LOGGER.debugLevel("Finding scheduled job executions with status: {}", status.toString());

        try {
            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.selectFrom(DSL.table(DSL.name(mainTable())))
                    .where(DSL.field(DSL.name(STATUS), String.class)
                            .eq(status.name()))
                    .orderBy(DSL.field(DSL.name(STARTED_AT)).desc());

            return jdbc.query(
                    query.getSQL(),
                    mapper,
                    query.getBindValues().toArray());

        } catch (Exception e) {
            LOGGER.errorLevel(
                    "Failed to find scheduled job executions with status: {}",
                    status.toString(),
                    e.toString());
            throw e;
        }
    }

    /**
     * Finds executions matching the supplied status using pagination.
     *
     * Filtering and pagination are performed by the database.
     * Results are ordered according to the supplied Pageable sort,
     * defaulting to newest first.
     *
     * @param status
     *                 execution status to search for
     * @param pageable
     *                 pagination and sorting configuration
     * @return page of matching executions
     */
    @Override
    public Page<ScheduledJobExecution> findAllByStatus(
            Status status,
            Pageable pageable) {

        Objects.requireNonNull(status, "status cannot be null");
        Objects.requireNonNull(pageable, "pageable cannot be null");

        if (pageable.isUnpaged()) {
            throw new IllegalArgumentException(
                    "Pageable must specify pagination.");
        }

        final String operation = "ScheduledJobExecutionDao::findAllByStatus()";

        LOGGER.debugLevel(
                operation,
                " - Finding executions by status: ",
                status.name(),
                ", Page: ",
                String.valueOf(pageable.getPageNumber()),
                ", Size: ",
                String.valueOf(pageable.getPageSize()));

        try {

            DSLContext dsl = DSL.using(dslContext.configuration());

            // ------------------------------------------------------------
            // 1. Build the status filter.
            // ------------------------------------------------------------

            Condition condition = DSL.field(
                    DSL.name(STATUS),
                    String.class).eq(status.name());

            // ------------------------------------------------------------
            // 2. Build sorting.
            // ------------------------------------------------------------

            List<SortField<?>> sortFields = new ArrayList<>();

            if (pageable.getSort().isSorted()) {

                for (Sort.Order order : pageable.getSort()) {

                    String column = this.toDatabaseColumn(order.getProperty());

                    SortField<?> sortField = order.isAscending()
                            ? DSL.field(DSL.name(column)).asc()
                            : DSL.field(DSL.name(column)).desc();

                    sortFields.add(sortField);
                }

            } else {

                // Default ordering: newest executions first.
                sortFields.add(
                        DSL.field(DSL.name(STARTED_AT)).desc());
            }

            // ------------------------------------------------------------
            // 3. Retrieve the requested page.
            // ------------------------------------------------------------

            Query dataQuery = dsl.selectFrom(
                    DSL.table(DSL.name(mainTable())))
                    .where(condition)
                    .orderBy(sortFields)
                    .limit(pageable.getPageSize())
                    .offset(pageable.getOffset());

            LOGGER.debugLevel(
                    operation,
                    " - Generated data SQL: ",
                    dataQuery.getSQL());

            List<ScheduledJobExecution> executions = jdbc.query(
                    dataQuery.getSQL(),
                    mapper,
                    dataQuery.getBindValues().toArray());

            // ------------------------------------------------------------
            // 4. Retrieve the total matching record count.
            // ------------------------------------------------------------

            Query countQuery = dsl.select(DSL.count())
                    .from(DSL.table(DSL.name(mainTable())))
                    .where(condition);

            LOGGER.debugLevel(
                    operation,
                    " - Generated count SQL: ",
                    countQuery.getSQL());

            Long total = jdbc.queryForObject(
                    countQuery.getSQL(),
                    Long.class,
                    countQuery.getBindValues().toArray());

            long totalElements = Objects.requireNonNull(
                    total,
                    "Execution count query returned null.");

            // ------------------------------------------------------------
            // 5. Construct the Spring Data Page.
            // ------------------------------------------------------------

            Page<ScheduledJobExecution> result = new PageImpl<>(
                    executions,
                    pageable,
                    totalElements);

            LOGGER.infoLevel(
                    operation,
                    " - Executions retrieved. Status: ",
                    status.name(),
                    ", Returned: ",
                    String.valueOf(executions.size()),
                    ", Total: ",
                    String.valueOf(totalElements),
                    ", Total pages: ",
                    String.valueOf(result.getTotalPages()));

            return result;

        } catch (RuntimeException e) {

            LOGGER.errorLevel(
                    operation,
                    " - Failed to retrieve paginated executions. Status: ",
                    status.name());

            logDatabaseException(operation, e);

            throw e;
        }
    }

    /**
     * Finds all executions that are currently running.
     */
    @Override
    public List<ScheduledJobExecution> findRunning() {
        LOGGER.debugLevel("Finding running scheduled job executions");

        return findByStatus(Status.RUNNING);
    }

    /**
     * Deletes completed executions matching a status and retention cutoff.
     *
     * Deletion is limited to a specified batch size to avoid large database
     * operations during scheduled cleanup.
     *
     * Executions without a completion timestamp are never deleted.
     *
     * @param status
     *                        execution status to delete
     * @param completedBefore
     *                        completion timestamp cutoff
     * @param batchSize
     *                        maximum number of records to delete
     * @return number of deleted records
     */
    @Override
    public int deleteExpired(
            Status status,
            LocalDateTime completedBefore,
            int batchSize) {

        Objects.requireNonNull(
                status,
                "status cannot be null");
        Objects.requireNonNull(
                completedBefore,
                "completedBefore cannot be null");

        if (batchSize <= 0) {
            throw new IllegalArgumentException(
                    "batchSize must be greater than zero");
        }

        final String operation = "ScheduledJobExecutionDao::deleteExpired()";

        LOGGER.debugLevel(
                operation,
                " - Starting expired execution cleanup. Status: {}, Cutoff: {}, Batch size: {}",
                status.name(),
                completedBefore.toString(),
                String.valueOf(batchSize));

        final String sql = "DELETE FROM " + mainTable()
                + " WHERE status = ?"
                + " AND completed_at IS NOT NULL"
                + " AND completed_at < ?"
                + " LIMIT ?";

        try {

            LOGGER.debugLevel(
                    operation,
                    " - Executing cleanup SQL: ",
                    sql);

            int deleted = jdbc.update(
                    sql,
                    status.name(),
                    Timestamp.valueOf(completedBefore),
                    batchSize);

            LOGGER.infoLevel(
                    operation,
                    " - Cleanup batch completed. Status: ",
                    status.name(),
                    ", Deleted: ",
                    String.valueOf(deleted));

            return deleted;

        } catch (RuntimeException e) {

            LOGGER.errorLevel(
                    operation,
                    " - Failed to delete expired executions. Status: ",
                    status.name(),
                    ", Cutoff: ",
                    completedBefore.toString(),
                    ", Batch size: ",
                    String.valueOf(batchSize));

            logDatabaseException(operation, e);

            throw e;
        }
    }

    /**
     * Retrieves aggregate execution counts grouped by execution status.
     *
     * Uses a database aggregation query rather than retrieving individual
     * execution records.
     *
     * Statuses with no matching executions are omitted from the returned map.
     * The service layer initializes missing statuses to zero.
     *
     * @return map of execution statuses to their execution counts
     */
    @Override
    public Map<Status, Long> countByStatus() {

        final String operation = "ScheduledJobExecutionDao::countByStatus()";

        LOGGER.debugLevel(
                operation,
                " - Retrieving scheduled job execution counts by status.");

        try {

            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.select(
                    DSL.field(DSL.name(STATUS), String.class),
                    DSL.count().as("execution_count"))
                    .from(DSL.table(DSL.name(mainTable())))
                    .groupBy(DSL.field(DSL.name(STATUS)));

            LOGGER.debugLevel(
                    operation,
                    " - Generated SQL: ",
                    query.getSQL());

            List<ScheduledJobExecutionStatusCount> results = jdbc.query(
                    query.getSQL(),
                    new ScheduledJobExecutionStatusCountRowMapper(),
                    query.getBindValues().toArray());

            Map<Status, Long> statusCounts = new EnumMap<>(Status.class);

            for (ScheduledJobExecutionStatusCount result : results) {
                statusCounts.put(result.status(), result.count());
            }

            LOGGER.infoLevel(
                    operation,
                    " - Execution statistics retrieved. Status groups: ",
                    String.valueOf(statusCounts.size()));

            return statusCounts;

        } catch (RuntimeException e) {

            LOGGER.errorLevel(
                    operation,
                    " - Failed to retrieve execution statistics.");

            logDatabaseException(operation, e);

            throw e;
        }
    }

    /**
     * Inserts a new scheduled job execution.
     *
     * Generates missing execution identifiers and timestamps before persistence.
     * Logs SQL and parameter diagnostics when an insertion fails.
     *
     * @param scheduledJobExecution
     *                              execution to persist
     * @return persisted execution
     */
    @Override
    protected ScheduledJobExecution doAdd(
            ScheduledJobExecution scheduledJobExecution) {

        Objects.requireNonNull(
                scheduledJobExecution,
                "ScheduledJobExecution cannot be null");

        final String operation = "ScheduledJobExecutionDao::doAdd()";

        LOGGER.debugLevel("{} - Starting execution insertion.", operation);

        String currentStage = "validation";
        String sql = null;

        try {
            // ------------------------------------------------------------
            // 1. Validate required execution properties.
            // ------------------------------------------------------------

            if (scheduledJobExecution.getJobId() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a job ID");
            }

            if (scheduledJobExecution.getStatus() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a status");
            }

            // ------------------------------------------------------------
            // 2. Initialize execution identity and timestamps.
            // ------------------------------------------------------------

            currentStage = "model initialization";

            UUID id = scheduledJobExecution.getId() != null
                    ? scheduledJobExecution.getId()
                    : UUID.randomUUID();

            scheduledJobExecution.setId(id);

            Instant now = Instant.now();

            if (scheduledJobExecution.getStartedAt() == null) {
                scheduledJobExecution.setStartedAt(now);
            }

            if (scheduledJobExecution.getCreatedAt() == null) {
                scheduledJobExecution.setCreatedAt(now);
            }

            LOGGER.debugLevel(
                    "{} - Execution initialized. ID: {}, Job ID: {}, Job Key: {}, Status: {}",
                    operation,
                    id.toString(),
                    scheduledJobExecution.getJobId().toString(),
                    scheduledJobExecution.getJobKey(),
                    scheduledJobExecution.getStatus().name());

            // ------------------------------------------------------------
            // 3. Serialize the execution result.
            // ------------------------------------------------------------

            currentStage = "result serialization";

            String serializedResult = JsonUtils.writeMap(
                    scheduledJobExecution.getResult());

            LOGGER.debugLevel(
                    "{} - Result serialization completed. Is null: {}, Length: {}",
                    operation,
                    String.valueOf(serializedResult == null),
                    serializedResult == null
                            ? String.valueOf(0)
                            : String.valueOf(serializedResult.length()));

            // ------------------------------------------------------------
            // 4. Construct the SQL insert.
            // ------------------------------------------------------------

            currentStage = "SQL construction";

            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.insertInto(
                    DSL.table(DSL.name(mainTable())))
                    .columns(
                            DSL.field(DSL.name(ID)),
                            DSL.field(DSL.name(JOB_ID)),
                            DSL.field(DSL.name(STATUS)),
                            DSL.field(DSL.name(STARTED_AT)),
                            DSL.field(DSL.name(COMPLETED_AT)),
                            DSL.field(DSL.name(CREATED_AT)),
                            DSL.field(DSL.name(RESULT)),
                            DSL.field(DSL.name(ERROR_MESSAGE)),
                            DSL.field(DSL.name(DURATION_MS)))
                    .values(
                            id.toString(),
                            scheduledJobExecution.getJobId().toString(),
                            scheduledJobExecution.getStatus().name(),
                            toTimestamp(scheduledJobExecution.getStartedAt()),
                            toTimestamp(scheduledJobExecution.getCompletedAt()),
                            toTimestamp(scheduledJobExecution.getCreatedAt()),
                            serializedResult,
                            scheduledJobExecution.getErrorMessage(),
                            scheduledJobExecution.getDurationMs());

            sql = query.getSQL();

            List<Object> bindValues = query.getBindValues();

            LOGGER.debugLevel(
                    "{} - SQL constructed for table: {}",
                    operation,
                    mainTable());

            LOGGER.debugLevel(
                    "{} - Generated SQL: {}",
                    operation,
                    sql);

            LOGGER.debugLevel(
                    "{} - Bind parameter count: {}",
                    operation,
                    String.valueOf(bindValues.size()));

            // ------------------------------------------------------------
            // 5. Execute the insert.
            // ------------------------------------------------------------

            currentStage = "database insertion";

            LOGGER.debugLevel(
                    "{} - Executing insert for execution ID: {}",
                    operation,
                    id.toString());

            int rows = jdbc.update(
                    sql,
                    bindValues.toArray());

            LOGGER.debugLevel(
                    "{} - Insert completed. Rows affected: {}",
                    operation,
                    String.valueOf(rows));

            if (rows != 1) {
                throw new IllegalStateException(
                        "Expected one inserted scheduled job execution, but "
                                + rows + " rows were affected.");
            }

            // ------------------------------------------------------------
            // 6. Return the persisted execution.
            // ------------------------------------------------------------

            LOGGER.debugLevel(
                    "{} - Successfully inserted execution. ID: {}",
                    operation,
                    id.toString());

            return scheduledJobExecution;

        } catch (RuntimeException e) {

            LOGGER.errorLevel(
                    "{} - Execution insertion failed. Stage: {}, Table: {}, "
                            + "Execution ID: {}, Job ID: {}, Job Key: {}, Status: {}",
                    operation,
                    currentStage,
                    mainTable(),
                    scheduledJobExecution.getId().toString(),
                    scheduledJobExecution.getJobId().toString(),
                    scheduledJobExecution.getJobKey(),
                    scheduledJobExecution.getStatus().toString());

            LOGGER.errorLevel(
                    "{} - Generated SQL: {}",
                    operation,
                    sql == null ? "<SQL not generated>" : sql);

            // Log the underlying exception and any nested SQL exceptions.
            logDatabaseException(operation, e);

            throw e;
        }
    }

    /**
     * Updates the outcome of an existing scheduled job execution.
     *
     * Execution identity and original timestamps are intentionally preserved.
     */
    @Override
    protected ScheduledJobExecution doUpdate(
            UUID id,
            ScheduledJobExecution scheduledJobExecution) {

        Objects.requireNonNull(id, "Execution ID cannot be null");
        Objects.requireNonNull(
                scheduledJobExecution,
                "ScheduledJobExecution cannot be null");

        final String operation = "ScheduledJobExecutionDao::doUpdate()";

        String currentStage = "validation";
        String sql = null;

        LOGGER.debugLevel("{} - Starting execution update. ID: {}",
                operation, id.toString());

        try {
            // ------------------------------------------------------------
            // 1. Validate required properties.
            // ------------------------------------------------------------

            if (scheduledJobExecution.getStatus() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a status");
            }

            // Preserve the existing execution identity.
            scheduledJobExecution.setId(id);

            // ------------------------------------------------------------
            // 2. Serialize result.
            // ------------------------------------------------------------

            currentStage = "result serialization";

            String serializedResult = JsonUtils.writeMap(
                    scheduledJobExecution.getResult());

            LOGGER.debugLevel(
                    "{} - Result serialized. Is null: {}, Length: {}",
                    operation,
                    String.valueOf(serializedResult == null),
                    String.valueOf(
                            serializedResult == null ? 0 : serializedResult.length()));

            // ------------------------------------------------------------
            // 3. Construct SQL.
            // ------------------------------------------------------------

            currentStage = "SQL construction";

            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.update(DSL.table(DSL.name(mainTable())))
                    .set(
                            DSL.field(DSL.name(STATUS)),
                            scheduledJobExecution.getStatus().name())
                    .set(
                            DSL.field(DSL.name(COMPLETED_AT)),
                            toTimestamp(scheduledJobExecution.getCompletedAt()))
                    .set(
                            DSL.field(DSL.name(RESULT)),
                            serializedResult)
                    .set(
                            DSL.field(DSL.name(ERROR_MESSAGE)),
                            scheduledJobExecution.getErrorMessage())
                    .set(
                            DSL.field(DSL.name(DURATION_MS)),
                            scheduledJobExecution.getDurationMs())
                    .where(
                            DSL.field(DSL.name(ID), String.class)
                                    .eq(id.toString()));

            sql = query.getSQL();

            List<Object> bindValues = query.getBindValues();

            LOGGER.debugLevel("{} - Table: {}", operation, mainTable());
            LOGGER.debugLevel("{} - Generated SQL: {}", operation, sql);
            LOGGER.debugLevel("{} - Bind parameter count: {}",
                    operation, String.valueOf(bindValues.size()));

            // Log parameter types without exposing potentially sensitive
            // result or error-message contents.
            for (int i = 0; i < bindValues.size(); i++) {
                Object value = bindValues.get(i);

                LOGGER.debugLevel(
                        "{} - Parameter [{}]: type={}, isNull={}",
                        operation,
                        String.valueOf(i + 1),
                        value == null ? "null" : value.getClass().getName(),
                        String.valueOf(value == null));
            }

            // ------------------------------------------------------------
            // 4. Execute update.
            // ------------------------------------------------------------

            currentStage = "database update";

            LOGGER.debugLevel("{} - Executing update. ID: {}",
                    operation, id.toString());

            int rows = jdbc.update(
                    sql,
                    bindValues.toArray());

            LOGGER.debugLevel("{} - Update completed. Rows affected: {}",
                    operation, String.valueOf(rows));

            if (rows != 1) {
                throw new IllegalStateException(
                        "Expected one updated scheduled job execution, but "
                                + rows + " rows were affected. Execution ID: " + id);
            }

            // ------------------------------------------------------------
            // 5. Return updated model.
            // ------------------------------------------------------------

            LOGGER.debugLevel("{} - Successfully updated execution: {}",
                    operation, id.toString());

            return scheduledJobExecution;

        } catch (RuntimeException e) {

            LOGGER.errorLevel(
                    "{} - Execution update failed. Stage: {}, Table: {}, ID: {}, "
                            + "Job ID: {}, Status: {}",
                    operation,
                    currentStage,
                    mainTable(),
                    id.toString(),
                    String.valueOf(scheduledJobExecution.getJobId()),
                    String.valueOf(scheduledJobExecution.getStatus()));

            LOGGER.errorLevel(
                    "{} - Generated SQL: {}",
                    operation,
                    sql == null ? "<SQL not generated>" : sql);

            logDatabaseException(operation, e);

            throw e;
        }
    }

    /**
     * Converts an Instant to a JDBC Timestamp.
     */
    private Timestamp toTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    /**
     * Logs the exception chain associated with a database operation.
     *
     * Includes SQLState and vendor error codes when the underlying exception is a
     * SQLException.
     *
     * Does not suppress or replace the original exception.
     *
     * @param operation
     *                  operation that failed
     * @param exception
     *                  exception thrown during the operation
     */
    private void logDatabaseException(
            String operation,
            Throwable exception) {

        Throwable current = exception;
        int depth = 0;

        while (current != null && depth < 10) {

            LOGGER.errorLevel(
                    "{} - Exception [{}]: {} - {}",
                    operation,
                    String.valueOf(depth),
                    current.getClass().getName(),
                    current.getMessage());

            if (current instanceof java.sql.SQLException sqlException) {

                LOGGER.errorLevel(
                        "{} - SQL diagnostics: SQLState={}, ErrorCode={}, Message={}",
                        operation,
                        sqlException.getSQLState(),
                        String.valueOf(sqlException.getErrorCode()),
                        sqlException.getMessage());
            }

            current = current.getCause();
            depth++;
        }
    }

    /**
     * Converts a supported Java property name into its database column name.
     *
     * Only explicitly supported properties may be used for sorting.
     *
     * @param property Java model property
     * @return corresponding database column
     */
    private String toDatabaseColumn(String property) {

        return switch (property) {
            case "id" -> ID;
            case "jobId" -> JOB_ID;
            case "status" -> STATUS;
            case "startedAt" -> STARTED_AT;
            case "completedAt" -> COMPLETED_AT;
            case "createdAt" -> CREATED_AT;
            case "durationMs" -> DURATION_MS;

            default -> throw new IllegalArgumentException(
                    "Unsupported execution sort property: " + property);
        };
    }

    @Override
    public String toString() {
        return "ScheduledJobExecutionDao [table=" + mainTable() + "]";
    }
}
