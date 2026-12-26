
package com.rumpus.common.Scheduled.Dao.jdbc;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import javax.sql.DataSource;

import org.jooq.DSLContext;
import org.jooq.Query;
import org.jooq.impl.DSL;

import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.ScheduledJobExecution;
import com.rumpus.common.Scheduled.ScheduledJobExecution.Status;
import com.rumpus.common.Scheduled.Dao.IScheduledJobExecutionDao;
import com.rumpus.common.util.JsonUtils;
import com.rumpus.common.Scheduled.ScheduledJobExecutionRowMapper;

public class ScheduledJobExecutionDao
        extends AbstractApiDBJdbc<ScheduledJobExecution, UUID>
        implements IScheduledJobExecutionDao {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ScheduledJobExecutionDao.class);

    private static final String ID = "id";
    private static final String JOB_ID = "job_id";
    private static final String JOB_KEY = "job_key";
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
                    query.getBindValues());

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
                    query.getBindValues());

        } catch (Exception e) {
            LOGGER.errorLevel(
                    "Failed to find scheduled job executions with status: {}",
                    status.toString(),
                    e.toString());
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
     * Inserts a new scheduled job execution.
     */
    @Override
    protected ScheduledJobExecution doAdd(ScheduledJobExecution scheduledJobExecution) {
        Objects.requireNonNull(scheduledJobExecution, "ScheduledJobExecution cannot be null");

        LOGGER.debugLevel("Adding scheduled job execution: {}", scheduledJobExecution.toString());

        try {
            if (scheduledJobExecution.getJobId() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a job ID");
            }

            if (scheduledJobExecution.getStatus() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a status");
            }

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

            DSLContext dsl = DSL.using(dslContext.configuration());

            Query query = dsl.insertInto(DSL.table(DSL.name(mainTable())))
                    .columns(
                            DSL.field(DSL.name(ID)),
                            DSL.field(DSL.name(JOB_ID)),
                            DSL.field(DSL.name(JOB_KEY)),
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
                            scheduledJobExecution.getJobKey(),
                            scheduledJobExecution.getStatus().name(),
                            toTimestamp(scheduledJobExecution.getStartedAt()),
                            toTimestamp(scheduledJobExecution.getCompletedAt()),
                            toTimestamp(scheduledJobExecution.getCreatedAt()),
                            JsonUtils.writeMap(scheduledJobExecution.getResult()),
                            scheduledJobExecution.getErrorMessage(),
                            scheduledJobExecution.getDurationMs());

            int rows = jdbc.update(query.getSQL(), query.getBindValues());

            if (rows != 1) {
                throw new IllegalStateException(
                        "Failed to insert scheduled job execution. Rows affected: "
                                + rows);
            }

            LOGGER.debugLevel("Successfully added scheduled job execution: {}", id.toString());

            return scheduledJobExecution;

        } catch (Exception e) {
            LOGGER.errorLevel(
                    "Failed to add scheduled job execution: {}",
                    scheduledJobExecution.toString(),
                    e.toString());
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
        Objects.requireNonNull(scheduledJobExecution, "ScheduledJobExecution cannot be null");

        LOGGER.debugLevel("Updating scheduled job execution: {}", id.toString());

        try {
            if (scheduledJobExecution.getStatus() == null) {
                throw new IllegalArgumentException(
                        "Scheduled job execution must have a status");
            }

            scheduledJobExecution.setId(id);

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
                            JsonUtils.writeMap(scheduledJobExecution.getResult()))
                    .set(
                            DSL.field(DSL.name(ERROR_MESSAGE)),
                            scheduledJobExecution.getErrorMessage())
                    .set(
                            DSL.field(DSL.name(DURATION_MS)),
                            scheduledJobExecution.getDurationMs())
                    .where(
                            DSL.field(DSL.name(ID), String.class)
                                    .eq(id.toString()));

            int rows = jdbc.update(query.getSQL(), query.getBindValues());

            if (rows != 1) {
                throw new IllegalStateException(
                        "Failed to update scheduled job execution " + id
                                + ". Rows affected: " + rows);
            }

            LOGGER.debugLevel("Successfully updated scheduled job execution: {}", id.toString());

            return scheduledJobExecution;

        } catch (Exception e) {
            LOGGER.errorLevel("Failed to update scheduled job execution: {}", id.toString(), e.toString());
            throw e;
        }
    }

    /**
     * Converts an Instant to a JDBC Timestamp.
     */
    private Timestamp toTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    @Override
    public String toString() {
        return "ScheduledJobExecutionDao [table=" + mainTable() + "]";
    }
}
