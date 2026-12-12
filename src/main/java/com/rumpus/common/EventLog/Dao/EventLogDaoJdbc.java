
package com.rumpus.common.EventLog.Dao;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Query;
import org.jooq.SortField;
import org.jooq.impl.DSL;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.rumpus.common.ICommon;
import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.EventLog.EventLog;
import com.rumpus.common.EventLog.EventLogRowMapper;
import com.rumpus.common.EventLog.DTO.EventLogFilter;

/**
 * JDBC implementation of {@link IEventLogDao} for persisting and querying
 * application event logs.
 *
 * <p>
 * This DAO extends {@link AbstractApiDBJdbc} to reuse the common JDBC
 * persistence infrastructure while providing event-specific operations such as
 * filtered searching and expiration management.
 * </p>
 *
 * <p>
 * The DAO uses jOOQ to construct SQL queries and Spring's JdbcTemplate for
 * query execution. Values are parameterized to prevent SQL injection.
 * </p>
 *
 * <p>
 * The context and metadata properties are persisted as JSON strings. This
 * allows event logs to contain flexible application specific data without
 * requiring additional database columns for every property.
 * </p>
 *
 * <p>
 * Event expiration is determined by the event's original timestamp. Updating an
 * event does not extend its retention period.
 * </p>
 *
 * @see IEventLogDao
 * @see EventLog
 * @see EventLogFilter
 */
public class EventLogDaoJdbc
        extends
        AbstractApiDBJdbc<EventLog, UUID>
        implements
        IEventLogDao {

    /**
     * Database column names.
     */
    private static final String ID = "id";
    private static final String EVENT = "event";
    private static final String COMPONENT = "component";
    private static final String ACTION = "action";
    private static final String USER_ID = "user_id";
    private static final String TIMESTAMP = "timestamp";
    private static final String UPDATED_AT = "updated_at";
    private static final String CONTEXT = "context";
    private static final String METADATA = "metadata";

    /**
     * JSON property used when filtering events by application.
     */
    private static final String APPLICATION_JSON_PATH = "$.application";

    /**
     * JSON serializer used for context and metadata persistence.
     *
     * ObjectMapper is thread-safe after configuration and can safely be shared
     * between DAO operations.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    /**
     * Creates an EventLogDaoJdbc instance.
     *
     * @param dataSource
     *                   database connection source
     * @param table
     *                   database table containing event logs
     */
    public EventLogDaoJdbc(
            DataSource dataSource,
            String table) {

        super(
                dataSource,
                table,
                EventLogRowMapper.create(EventLogDaoJdbc.OBJECT_MAPPER),
                UUID.class);
    }

    // =====================================================================
    // Search
    // =====================================================================

    /**
     * Search event logs using the supplied filter and pagination settings.
     *
     * <p>
     * Supported filters include:
     * </p>
     *
     * <ul>
     * <li>Event name</li>
     * <li>Application component</li>
     * <li>Event action</li>
     * <li>Associated user UUID</li>
     * <li>Application name stored in context JSON</li>
     * <li>Inclusive timestamp range</li>
     * </ul>
     *
     * <p>
     * Null filter properties are ignored. Results are sorted by timestamp
     * descending when no explicit sort is supplied.
     * </p>
     *
     * @param filter
     *                 event search criteria; may be null
     * @param pageable
     *                 pagination and sorting configuration
     * @return page containing matching event logs
     * @throws IllegalArgumentException
     *                                  if the filter contains an invalid timestamp
     *                                  range or pageable is
     *                                  invalid
     */
    @Override
    public Page<EventLog> search(
            EventLogFilter filter,
            Pageable pageable) {

        LOG_THIS("EventLogDaoJdbc::search()");

        validatePageable(pageable);

        final Condition condition = buildSearchCondition(filter);

        return executePage(condition, pageable);
    }

    /**
     * Builds the WHERE condition for an event-log search.
     *
     * <p>
     * Each filter is optional. Only supplied values contribute to the resulting
     * condition.
     * </p>
     *
     * @param filter
     *               event search criteria
     * @return composed jOOQ condition
     */
    private Condition buildSearchCondition(EventLogFilter filter) {

        Condition condition = DSL.trueCondition();

        if (filter == null) {
            return condition;
        }

        if (filter.event() != null
                && !filter.event().isBlank()) {

            condition = condition.and(
                    DSL.field(EVENT, String.class)
                            .eq(filter.event().trim()));
        }

        if (filter.component() != null
                && !filter.component().isBlank()) {

            condition = condition.and(
                    DSL.field(COMPONENT, String.class)
                            .eq(filter.component().trim()));
        }

        if (filter.action() != null) {

            condition = condition.and(
                    DSL.field(ACTION, String.class)
                            .eq(filter.action().name()));
        }

        if (filter.userId() != null) {

            condition = condition.and(
                    DSL.field(USER_ID, String.class)
                            .eq(filter.userId().toString()));
        }

        if (filter.application() != null
                && !filter.application().isBlank()) {

            /*
             * Application is stored inside the context JSON document, rather than as a
             * dedicated database column.
             *
             * The JSON path is a constant, while the application value remains a bound SQL
             * parameter.
             */
            final Field<String> applicationField = DSL.field(
                    "JSON_UNQUOTE(JSON_EXTRACT({0}, {1}))",
                    String.class,
                    DSL.field(CONTEXT),
                    DSL.inline(APPLICATION_JSON_PATH));

            condition = condition.and(
                    applicationField.eq(filter.application().trim()));
        }

        if (filter.from() != null) {

            condition = condition.and(
                    DSL.field(TIMESTAMP, Instant.class)
                            .ge(filter.from()));
        }

        if (filter.to() != null) {

            condition = condition.and(
                    DSL.field(TIMESTAMP, Instant.class)
                            .le(filter.to()));
        }

        /*
         * Validate the range after reading both values.
         */
        if (filter.from() != null
                && filter.to() != null
                && filter.from().isAfter(filter.to())) {

            throw new IllegalArgumentException(
                    "Event log search start timestamp must not be "
                            + "after its end timestamp.");
        }

        return condition;
    }

    // =====================================================================
    // Expiration
    // =====================================================================

    /**
     * Retrieve event logs older than the supplied cutoff.
     *
     * <p>
     * Expiration is determined by the original event timestamp. An event is
     * considered expired when its timestamp is strictly before the cutoff.
     * </p>
     *
     * <p>
     * This method does not modify or delete any records. It is intended to support
     * retention management and archival workflows.
     * </p>
     *
     * @param cutoff
     *                 expiration cutoff timestamp
     * @param pageable
     *                 pagination and sorting configuration
     * @return page containing expired event logs
     * @throws IllegalArgumentException
     *                                  if cutoff is null or pageable is invalid
     */
    @Override
    public Page<EventLog> findExpired(
            Instant cutoff,
            Pageable pageable) {

        LOG_THIS("EventLogDaoJdbc::findExpired()");

        if (cutoff == null) {
            throw new IllegalArgumentException(
                    "Expiration cutoff must not be null.");
        }

        validatePageable(pageable);

        final Condition condition = DSL.field(
                TIMESTAMP,
                Instant.class).lt(cutoff);

        return executePage(condition, pageable);
    }

    /**
     * Permanently delete event logs older than the supplied cutoff.
     *
     * <p>
     * This operation is intended for scheduled retention cleanup. The deletion is
     * permanent and should only be invoked after any required archival operations
     * have completed.
     * </p>
     *
     * @param cutoff
     *               expiration cutoff timestamp
     * @return number of deleted records
     * @throws IllegalArgumentException
     *                                  if cutoff is null
     */
    @Override
    public long deleteExpired(Instant cutoff) {

        LOG_THIS("EventLogDaoJdbc::deleteExpired()");

        if (cutoff == null) {
            throw new IllegalArgumentException(
                    "Expiration cutoff must not be null.");
        }

        final Query query = this.dslContext
                .deleteFrom(DSL.table(this.mainTable()))
                .where(
                        DSL.field(TIMESTAMP, Instant.class)
                                .lt(cutoff));

        LOG_THIS(query.getSQL());

        return this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());
    }

    // =====================================================================
    // Pagination
    // =====================================================================

    /**
     * Execute a paginated event-log query.
     *
     * <p>
     * This helper executes two queries:
     * </p>
     *
     * <ol>
     * <li>A count query to determine the total number of matching rows.</li>
     * <li>A data query to retrieve the requested page.</li>
     * </ol>
     *
     * <p>
     * Both queries use the same WHERE condition to ensure the total count
     * accurately represents the result set.
     * </p>
     *
     * @param condition
     *                  query filtering condition
     * @param pageable
     *                  pagination and sorting configuration
     * @return populated page of event logs
     */
    private Page<EventLog> executePage(
            Condition condition,
            Pageable pageable) {

        final var table = DSL.table(this.mainTable());

        /*
         * Count matching records independently of pagination.
         */
        final Query countQuery = this.dslContext
                .selectCount()
                .from(table)
                .where(condition);

        LOG_THIS(countQuery.getSQL());

        final Long countResult = this.jdbc.queryForObject(
                countQuery.getSQL(),
                Long.class,
                countQuery.getBindValues().toArray());

        final long total = countResult != null
                ? countResult
                : 0L;

        /*
         * Avoid executing a data query when the requested page is outside the available
         * result set.
         */
        if (total == 0L || pageable.getOffset() >= total) {

            return new PageImpl<>(
                    List.of(),
                    pageable,
                    total);
        }

        /*
         * Construct the data query.
         */
        final var query = this.dslContext
                .selectFrom(table)
                .where(condition)
                .orderBy(buildSortFields(pageable))
                .limit(pageable.getPageSize())
                .offset((int) pageable.getOffset());

        LOG_THIS(query.getSQL());

        final List<EventLog> results = this.jdbc.query(
                query.getSQL(),
                this.mapper,
                query.getBindValues().toArray());

        return new PageImpl<>(
                results,
                pageable,
                total);
    }

    /**
     * Construct safe sorting fields from Spring's Pageable configuration.
     *
     * <p>
     * Only explicitly supported columns are allowed. This prevents arbitrary
     * client-supplied property names from becoming SQL identifiers.
     * </p>
     *
     * @param pageable
     *                 pagination configuration
     * @return jOOQ sorting fields
     */
    private List<SortField<?>> buildSortFields(Pageable pageable) {

        final List<SortField<?>> sortFields = new ArrayList<>();

        if (pageable.getSort().isSorted()) {

            for (Sort.Order order : pageable.getSort()) {

                final Field<?> field;

                switch (order.getProperty()) {

                    case EVENT:
                        field = DSL.field(EVENT);
                        break;

                    case COMPONENT:
                        field = DSL.field(COMPONENT);
                        break;

                    case ACTION:
                        field = DSL.field(ACTION);
                        break;

                    case USER_ID:
                        field = DSL.field(USER_ID);
                        break;

                    case TIMESTAMP:
                        field = DSL.field(TIMESTAMP);
                        break;

                    case UPDATED_AT:
                        field = DSL.field(UPDATED_AT);
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Unsupported event log sort property: "
                                        + order.getProperty());
                }

                sortFields.add(
                        order.isAscending()
                                ? field.asc()
                                : field.desc());
            }
        }

        /*
         * Always provide deterministic ordering.
         *
         * The UUID is a secondary sort key to ensure stable pagination when multiple
         * events share the same timestamp.
         */
        if (sortFields.isEmpty()) {

            sortFields.add(
                    DSL.field(TIMESTAMP).desc());
        }

        sortFields.add(
                DSL.field(ID).asc());

        return sortFields;
    }

    /**
     * Validate pagination settings.
     *
     * @param pageable
     *                 pagination configuration
     */
    private void validatePageable(Pageable pageable) {

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Pageable must not be null.");
        }

        if (pageable.isPaged()
                && pageable.getPageSize() <= 0) {

            throw new IllegalArgumentException(
                    "Page size must be greater than zero.");
        }

        if (pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Requested page offset exceeds the supported JDBC range.");
        }
    }

    // =====================================================================
    // Create
    // =====================================================================

    /**
     * Insert a new event log into the database.
     *
     * <p>
     * UUID generation is performed by the application when the model does not
     * already have an ID.
     * </p>
     *
     * <p>
     * The original event timestamp is preserved when supplied. Otherwise, the
     * current timestamp is used. The updated timestamp is initialized to the same
     * value.
     * </p>
     *
     * @param model
     *              event log to persist
     * @return persisted event log
     * @throws IllegalArgumentException
     *                                  if the model is null or invalid
     * @throws IllegalStateException
     *                                  if JSON serialization fails
     */
    @Override
    protected EventLog doAdd(EventLog model) {

        LOG_THIS("EventLogDaoJdbc::doAdd()");

        validateModel(model);

        final Instant now = Instant.now();

        if (model.getId() == null) {
            model.setId(UUID.randomUUID());
        }

        if (model.getTimestamp() == null) {
            model.setTimestamp(now);
        }

        if (model.getUpdatedAt() == null) {
            model.setUpdatedAt(model.getTimestamp());
        }

        final Query query = this.dslContext
                .insertInto(
                        DSL.table(this.mainTable()),
                        DSL.field(ID),
                        DSL.field(EVENT),
                        DSL.field(COMPONENT),
                        DSL.field(ACTION),
                        DSL.field(USER_ID),
                        DSL.field(TIMESTAMP),
                        DSL.field(UPDATED_AT),
                        DSL.field(CONTEXT),
                        DSL.field(METADATA))
                .values(
                        DSL.val(model.getId().toString()),
                        DSL.val(model.getEvent()),
                        DSL.val(model.getComponent()),
                        DSL.val(model.getAction().name()),
                        DSL.val(
                                model.getUserId() != null
                                        ? model.getUserId().toString()
                                        : null,
                                String.class),
                        DSL.val(model.getTimestamp()),
                        DSL.val(model.getUpdatedAt()),
                        DSL.val(serializeMap(model.getContext())),
                        DSL.val(serializeMap(model.getMetadata())));

        LOG_THIS(query.getSQL());

        final int rows = this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());

        if (rows != 1) {
            throw new IllegalStateException(
                    "Failed to insert event log: " + model.getId());
        }

        return model;
    }

    // =====================================================================
    // Update
    // =====================================================================

    /**
     * Update an existing event log.
     *
     * <p>
     * The event ID and original timestamp are preserved. The updatedAt timestamp is
     * refreshed automatically.
     * </p>
     *
     * <p>
     * All mutable event properties are updated, including context and metadata. The
     * user association can be cleared by supplying a null user ID.
     * </p>
     *
     * @param id
     *              UUID of the event log to update
     * @param model
     *              updated event log data
     * @return updated event log
     * @throws IllegalArgumentException
     *                                  if the ID or model is invalid, or if no
     *                                  matching event log exists
     * @throws IllegalStateException
     *                                  if JSON serialization fails
     */
    @Override
    protected EventLog doUpdate(
            UUID id,
            EventLog model) {

        LOG_THIS("EventLogDaoJdbc::doUpdate()");

        if (id == null) {
            throw new IllegalArgumentException(
                    "Event log ID must not be null.");
        }

        validateModel(model);

        final Instant updatedAt = Instant.now();

        /*
         * The supplied ID is authoritative. Do not allow the model to change the
         * persisted primary key.
         */
        model.setId(id);
        model.setUpdatedAt(updatedAt);

        final Query query = this.dslContext
                .update(DSL.table(this.mainTable()))
                .set(
                        DSL.field(EVENT),
                        model.getEvent())
                .set(
                        DSL.field(COMPONENT),
                        model.getComponent())
                .set(
                        DSL.field(ACTION),
                        model.getAction().name())
                .set(
                        DSL.field(USER_ID),
                        model.getUserId() != null
                                ? model.getUserId().toString()
                                : null)
                .set(
                        DSL.field(TIMESTAMP),
                        model.getTimestamp())
                .set(
                        DSL.field(UPDATED_AT),
                        updatedAt)
                .set(
                        DSL.field(CONTEXT),
                        serializeMap(model.getContext()))
                .set(
                        DSL.field(METADATA),
                        serializeMap(model.getMetadata()))
                .where(
                        DSL.field(ID, String.class)
                                .eq(id.toString()));

        LOG_THIS(query.getSQL());

        final int rows = this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "Unable to update event log: " + id);
        }

        return model;
    }

    // =====================================================================
    // Validation and Serialization
    // =====================================================================

    /**
     * Validate the required event-log properties.
     *
     * @param model
     *              event log being validated
     */
    private void validateModel(EventLog model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "Event log must not be null.");
        }

        if (model.getEvent() == null
                || model.getEvent().isBlank()) {

            throw new IllegalArgumentException(
                    "Event name must not be null or blank.");
        }

        if (model.getComponent() == null
                || model.getComponent().isBlank()) {

            throw new IllegalArgumentException(
                    "Event component must not be null or blank.");
        }

        if (model.getAction() == null) {
            throw new IllegalArgumentException(
                    "Event action must not be null.");
        }
    }

    /**
     * Serialize a map into its JSON representation.
     *
     * <p>
     * Null maps are represented as empty JSON objects to maintain a consistent
     * database representation.
     * </p>
     *
     * @param map
     *            map to serialize
     * @return JSON representation
     * @throws IllegalStateException
     *                               if serialization fails
     */
    private String serializeMap(Map<String, Object> map) {

        try {
            return OBJECT_MAPPER.writeValueAsString(
                    map != null
                            ? map
                            : new LinkedHashMap<String, Object>());

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "Failed to serialize event log data.", e);
        }
    }

    // =====================================================================
    // Logging
    // =====================================================================

    /**
     * Return a descriptive representation of this DAO.
     *
     * @return DAO description
     */
    @Override
    public String toString() {

        return "EventLogDaoJdbc{"
                + "table='" + this.mainTable() + '\''
                + '}';
    }

    /**
     * Log DAO operations using the application's common logger.
     *
     * @param args
     *             log message components
     */
    private static void LOG_THIS(String... args) {

        ICommon.LOG(EventLogDaoJdbc.class, args);
    }
}
