
package com.rumpus.common.Scheduled.Dao.jdbc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.sql.DataSource;

import org.jooq.Condition;
import org.jooq.Query;
import org.jooq.impl.DSL;

import com.rumpus.common.Dao.TableDefinition;
import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Scheduled.Dao.IScheduledJobDao;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJob;
import com.rumpus.common.Scheduled.ScheduledJob.ScheduledJobRowMapper;
import com.rumpus.common.util.JsonUtils;

/**
 * JDBC implementation of {@link IScheduledJobDao}.
 *
 * Provides persistence and retrieval operations for scheduled jobs.
 *
 * Job-specific configuration is stored as JSON in the config column.
 *
 * @see IScheduledJobDao
 * @see ScheduledJob
 */
public class ScheduledJobDao
        extends
        AbstractApiDBJdbc<ScheduledJob, UUID>
        implements
        IScheduledJobDao {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ScheduledJobDao.class);

    // =========================================================================
    // Database Columns
    // =========================================================================

    private static final String ID = "id";
    private static final String JOB_KEY = "job_key";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String ENABLED = "enabled";
    private static final String SCHEDULE_TYPE = "schedule_type";
    private static final String CRON_EXPRESSION = "cron_expression";
    private static final String TIMEZONE = "timezone";
    private static final String ALLOW_CONCURRENT = "allow_concurrent";
    private static final String CONFIG = "config";
    private static final String CREATED_AT = "created_at";
    private static final String UPDATED_AT = "updated_at";

    // =========================================================================
    // Constructor
    // =========================================================================

    public ScheduledJobDao(
            DataSource dataSource,
            String scheduledJobTable) {

        super(
                dataSource,
                TableDefinition.builder()
                        .main(scheduledJobTable)
                        .build(),
                ScheduledJobRowMapper.create(),
                UUID.class);
    }

    // =========================================================================
    // Queries
    // =========================================================================

    /**
     * Retrieve a scheduled job by its unique application-level key.
     *
     * @param jobKey
     *               stable job identifier
     * @return matching job, if found
     */
    @Override
    public Optional<ScheduledJob> getByJobKey(String jobKey) {

        LOGGER.infoLevel("ScheduledJobDao::getByJobKey()");

        if (jobKey == null || jobKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Job key must not be null or blank.");
        }

        final Condition condition = DSL.field(JOB_KEY, String.class)
                .eq(jobKey.trim());

        final Query query = this.dslContext
                .select()
                .from(DSL.table(this.mainTable()))
                .where(condition);

        LOGGER.infoLevel(query.getSQL());

        final List<ScheduledJob> results = this.jdbc.query(
                query.getSQL(),
                this.mapper,
                query.getBindValues().toArray());

        LOGGER.infoLevel("Rows returned: " + results.size());

        return results.stream().findFirst();
    }

    /**
     * Retrieve all enabled scheduled jobs.
     *
     * @return enabled scheduled jobs
     */
    @Override
    public List<ScheduledJob> findEnabled() {

        LOGGER.infoLevel("ScheduledJobDao::findEnabled()");

        final Condition condition = DSL.field(ENABLED, Boolean.class)
                .eq(true);

        final Query query = this.dslContext
                .select()
                .from(DSL.table(this.mainTable()))
                .where(condition);

        LOGGER.infoLevel(query.getSQL());

        final List<ScheduledJob> results = this.jdbc.query(
                query.getSQL(),
                this.mapper,
                query.getBindValues().toArray());

        LOGGER.infoLevel("Enabled jobs returned: " + results.size());

        return results;
    }

    /**
     * Enable or disable a scheduled job.
     *
     * @param id
     *                scheduled job ID
     * @param enabled
     *                whether the job should be enabled
     * @return updated scheduled job, or empty if not found
     */
    @Override
    public Optional<ScheduledJob> setJobEnabled(UUID id, boolean enabled) {

        LOGGER.infoLevel("ScheduledJobDao::setJobEnabled(id, enabled)");

        final Condition condition = DSL.field(ID, UUID.class)
                .eq(id);

        final Query query = this.dslContext
                .update(DSL.table(this.mainTable()))
                .set(DSL.field(ENABLED, Boolean.class), enabled)
                .where(condition);

        LOGGER.debugLevel("Scheduled job enabled-state update SQL: "
                + query.getSQL());

        // Keep JdbcTemplate, but bind the UUID as a CHAR(36) string.
        final Object[] params = {
                enabled,
                id.toString()
        };

        final int updated = this.jdbc.update(
                query.getSQL(),
                params);

        LOGGER.infoLevel("Scheduled job update affected rows: " + updated);

        // MySQL can return 0 when the row exists but already has this value.
        // Therefore, verify existence independently of the update count.
        final Optional<ScheduledJob> scheduledJob = this.getById(id);

        if (scheduledJob.isEmpty()) {
            LOGGER.warnLevel("Scheduled job not found after enabled-state update: "
                    + id);
            return Optional.empty();
        }

        if (updated == 0) {
            LOGGER.debugLevel("Scheduled job exists, but its enabled state "
                    + "was already " + enabled);
        }

        LOGGER.infoLevel("Scheduled job enabled state verified: "
                + id + ", enabled=" + enabled);

        return scheduledJob;
    }

    // =========================================================================
    // Create
    // =========================================================================

    /**
     * Insert a new scheduled job.
     *
     * UUID and timestamps are initialized when they have not already been supplied.
     *
     * @param scheduledJob
     *                     scheduled job to persist
     * @return persisted scheduled job
     */
    @Override
    protected ScheduledJob doAdd(ScheduledJob scheduledJob) {

        LOGGER.infoLevel("ScheduledJobDao::doAdd()");

        validateModel(scheduledJob);

        final Instant now = Instant.now();

        if (scheduledJob.getId() == null) {
            scheduledJob.setId(UUID.randomUUID());
        }

        if (scheduledJob.getCreatedAt() == null) {
            scheduledJob.setCreatedAt(now);
        }

        if (scheduledJob.getUpdatedAt() == null) {
            scheduledJob.setUpdatedAt(scheduledJob.getCreatedAt());
        }

        final Query query = this.dslContext
                .insertInto(
                        DSL.table(this.mainTable()),
                        DSL.field(ID),
                        DSL.field(JOB_KEY),
                        DSL.field(NAME),
                        DSL.field(DESCRIPTION),
                        DSL.field(ENABLED),
                        DSL.field(SCHEDULE_TYPE),
                        DSL.field(CRON_EXPRESSION),
                        DSL.field(TIMEZONE),
                        DSL.field(ALLOW_CONCURRENT),
                        DSL.field(CONFIG),
                        DSL.field(CREATED_AT),
                        DSL.field(UPDATED_AT))
                .values(
                        DSL.val(scheduledJob.getId().toString()),
                        DSL.val(scheduledJob.getJobKey()),
                        DSL.val(scheduledJob.getName()),
                        DSL.val(scheduledJob.getDescription()),
                        DSL.val(scheduledJob.isEnabled()),
                        DSL.val(scheduledJob.getScheduleType().name()),
                        DSL.val(scheduledJob.getCronExpression(), String.class),
                        DSL.val(scheduledJob.getTimezone()),
                        DSL.val(scheduledJob.isAllowConcurrent()),
                        DSL.val(JsonUtils.writeMap(scheduledJob.getConfig())),
                        DSL.val(scheduledJob.getCreatedAt()),
                        DSL.val(scheduledJob.getUpdatedAt()));

        LOGGER.infoLevel(query.getSQL());

        final int rows = this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());

        if (rows != 1) {
            throw new IllegalStateException(
                    "Failed to insert scheduled job: " + scheduledJob.getId());
        }

        return scheduledJob;
    }

    // =========================================================================
    // Update
    // =========================================================================

    /**
     * Update an existing scheduled job.
     *
     * The supplied ID is authoritative. The original createdAt timestamp is
     * preserved, while updatedAt is refreshed.
     *
     * @param id
     *                     scheduled job UUID
     * @param scheduledJob
     *                     updated job data
     * @return updated scheduled job
     */
    @Override
    protected ScheduledJob doUpdate(
            UUID id,
            ScheduledJob scheduledJob) {

        LOGGER.infoLevel("ScheduledJobDao::doUpdate()");

        if (id == null) {
            throw new IllegalArgumentException(
                    "Scheduled job ID must not be null.");
        }

        validateModel(scheduledJob);

        /*
         * The supplied ID is authoritative. Do not allow the scheduledJob to change the
         * persisted primary key.
         */
        scheduledJob.setId(id);
        scheduledJob.setUpdatedAt(Instant.now());

        final Query query = this.dslContext
                .update(DSL.table(this.mainTable()))
                .set(
                        DSL.field(JOB_KEY),
                        scheduledJob.getJobKey())
                .set(
                        DSL.field(NAME),
                        scheduledJob.getName())
                .set(
                        DSL.field(DESCRIPTION),
                        scheduledJob.getDescription())
                .set(
                        DSL.field(ENABLED),
                        scheduledJob.isEnabled())
                .set(
                        DSL.field(SCHEDULE_TYPE),
                        scheduledJob.getScheduleType().name())
                .set(
                        DSL.field(CRON_EXPRESSION),
                        scheduledJob.getCronExpression())
                .set(
                        DSL.field(TIMEZONE),
                        scheduledJob.getTimezone())
                .set(
                        DSL.field(ALLOW_CONCURRENT),
                        scheduledJob.isAllowConcurrent())
                .set(
                        DSL.field(CONFIG),
                        JsonUtils.writeMap(scheduledJob.getConfig()))
                .set(
                        DSL.field(UPDATED_AT),
                        scheduledJob.getUpdatedAt())
                .where(
                        DSL.field(ID, String.class)
                                .eq(id.toString()));

        LOGGER.infoLevel(query.getSQL());

        final int rows = this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "Unable to update scheduled job: " + id);
        }

        return scheduledJob;
    }

    // =========================================================================
    // Validation
    // =========================================================================

    /**
     * Validate required scheduled job properties.
     *
     * @param scheduledJob
     *                     scheduled job being validated
     */
    private void validateModel(ScheduledJob scheduledJob) {

        if (scheduledJob == null) {
            throw new IllegalArgumentException(
                    "Scheduled job must not be null.");
        }

        scheduledJob.validate();
    }
}
