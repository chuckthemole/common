package com.rumpus.common.Dao.User.jdbc;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.sql.DataSource;

import com.rumpus.common.ICommon;
import com.rumpus.common.Blob.BlobUtil;
import com.rumpus.common.Dao.TableDefinition;
import com.rumpus.common.Dao.User.IUserDao;
import com.rumpus.common.Dao.jdbc.AbstractApiDBJdbc;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.User.AbstractCommonUser;
import com.rumpus.common.User.AbstractCommonUserMetaData;

import org.jooq.Condition;
import org.jooq.Table;
import org.jooq.Field;
import org.jooq.Query;
import org.jooq.conf.ParamType;
import org.jooq.impl.DSL;
import org.springframework.jdbc.core.RowMapper;

public class UserDaoJdbc<USER extends AbstractCommonUser<USER, META>,
        META extends AbstractCommonUserMetaData<META>>
        extends
            AbstractApiDBJdbc<USER, UUID>
        implements
            IUserDao<USER, META> {

    /**
     * The authorities table key used in the table definition.
     */
    public static final String USER_DETAILS_DEFINITION_TABLE = "user_details_definition";

    public UserDaoJdbc(
            DataSource dataSource,
            String usersTable,
            String userDetailsTable,
            RowMapper<USER> mapper) {
        super(
                dataSource,
                TableDefinition
                        .builder()
                        .main(usersTable)
                        .table(USER_DETAILS_DEFINITION_TABLE, userDetailsTable)
                        .build(),
                mapper,
                UUID.class);
    }

    @Override
    public Optional<USER> getByUsername(String username) {
        LOG_THIS("getByUsername(username)");

        final Field<String> userUsername = DSL.field(
                DSL.name(
                        this.mainTable(),
                        ICommon.USERNAME),
                String.class);
        final Field<String> detailsUsername = DSL.field(
                DSL.name(
                        this.tableDefinition.get(USER_DETAILS_DEFINITION_TABLE),
                        ICommon.USERNAME),
                String.class);

        final Query query = super.dslContext
                .select(DSL.asterisk())
                .from(DSL.table(this.mainTable()))
                .join(DSL.table(this.tableDefinition.get(USER_DETAILS_DEFINITION_TABLE)))
                .on(userUsername.eq(detailsUsername))
                .where(userUsername.eq(username));

        LOG_THIS(query.getSQL(ParamType.INLINED));

        final String sql = query.getSQL();
        final Object[] params = query.getBindValues().toArray();
        final List<USER> users = this.jdbc.query(sql, this.mapper, params);

        if (users.size() == 1) {
            USER user = users.get(0);
            return Optional.of(user);
        } else if (users.size() == 0) {
            LOG_THIS("No user found with username: " + username);
        } else {
            LOG_THIS("More than one user found with username: " + username);
        }
        return Optional.empty();
    }

    @Override
    public boolean existsByUsername(String username) {
        LOG_THIS("existsByUsername(username)");

        final Query query = super.dslContext
                .selectOne()
                .from(DSL.table(this.mainTable()))
                .where(DSL.field(ICommon.USERNAME).eq(username));

        LOG_THIS(query.getSQL(ParamType.INLINED));

        final List<Integer> rows = this.jdbc.query(
                query.getSQL(),
                (rs, rowNum) -> 1,
                query.getBindValues().toArray());

        return !rows.isEmpty();
    }

    @Override
    public USER doAdd(USER newUser) {

        LOG_THIS("ApiDBJdbcUsers::doAdd()");

        final Query query = this.dslContext
                .insertInto(DSL.table(this.mainTable()))
                .columns(
                        DSL.field(ICommon.ID),
                        DSL.field(ICommon.USER_META_DATA),
                        DSL.field(ICommon.EMAIL),
                        DSL.field(ICommon.USERNAME))
                .values(
                        newUser.getId(),
                        newUser.getMetaData(),
                        newUser.getEmail(),
                        newUser.getUsername());

        LOG_THIS(query.getSQL(ParamType.INLINED));

        int rows = this.jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query.getSQL());

            ps.setString(1, newUser.getId().toString());
            ps.setBytes(2, BlobUtil.serialize(newUser.getMetaData()));
            ps.setString(3, newUser.getEmail());
            ps.setString(4, newUser.getUsername());

            return ps;
        });

        return rows == 1 ? newUser : null;
    }

    @Override
    public USER doUpdate(UUID id, USER newUser) {

        LOG_THIS("ApiDBJdbcUsers::doUpdate()");

        final Query query = this.dslContext
                .update(DSL.table(this.mainTable()))
                .set(DSL.field(ICommon.USER_META_DATA), newUser.getMetaData())
                .set(DSL.field(ICommon.EMAIL), newUser.getEmail())
                .set(DSL.field(ICommon.USERNAME), newUser.getUsername())
                .where(DSL.field(ICommon.ID).eq(id));

        LOG_THIS(query.getSQL(ParamType.INLINED));

        int rows = this.jdbc.update(
                query.getSQL(),
                query.getBindValues().toArray());

        return rows == 1 ? newUser : null;
    }

    @Override
    protected Optional<USER> doGetById(UUID id) {
        LOG_THIS("UserDaoJdbc::getById()");

        final String userDetailsTableString = this.tableDefinition
                .get(USER_DETAILS_DEFINITION_TABLE);
        final Table<?> userTable = DSL.table(this.mainTable());
        final Table<?> userDetailsTable = DSL.table(userDetailsTableString);

        /* Users table */
        final Field<String> userUsername = DSL.field(
                DSL.name(this.mainTable(), ICommon.USERNAME), String.class);
        final Field<String> userId = DSL.field(DSL.name(this.mainTable(), ICommon.ID),
                String.class);
        final Field<String> userEmail = DSL.field(DSL.name(this.mainTable(), ICommon.EMAIL),
                String.class);
        // final Field<Blob> userMetaData = DSL.field(DSL.name(this.mainTable(),
        // ICommon.USER_META_DATA), Blob.class);
        final Field<byte[]> userMetaData = DSL.field(
                DSL.name(this.mainTable(), ICommon.USER_META_DATA),
                byte[].class);

        /* User Details table */
        final Field<String> userDetailsUsername = DSL.field(
                DSL.name(userDetailsTableString, ICommon.USERNAME),
                String.class);
        final Field<String> userDetailsPassword = DSL.field(
                DSL.name(userDetailsTableString, ICommon.PASSWORD),
                String.class);

        /*
         * UUIDs in this schema are stored as VARCHAR(36), not as a native UUID type.
         * Use String.class and UUID.toString() so JDBC binds the parameter as text,
         * matching the database column's storage type.
         */
        final Field<String> userIdField = DSL.field(DSL.name(this.mainTable(), ICommon.ID),
                String.class);

        final Condition idCondition = userIdField.eq(id.toString());

        final Query query = this.dslContext
                .select(
                        userId,
                        userEmail,
                        userUsername,
                        userDetailsPassword,
                        userMetaData)
                .from(userTable)
                .join(userDetailsTable)
                .on(userUsername.eq(userDetailsUsername))
                .where(idCondition);

        final String sql = query.getSQL();
        final Object[] params = query.getBindValues().toArray();

        LOG_THIS(query.getSQL(ParamType.INLINED));

        List<USER> results = this.jdbc.query(sql, this.mapper, params);

        LOG_THIS("Rows returned by getById query: " + results.size());

        return results.stream().findFirst();
    }

    @Override
    protected List<USER> doGetAll() {
        LOG_THIS("UserDaoJdbc::getAll()");

        final String userDetailsTableString = this.tableDefinition
                .get(USER_DETAILS_DEFINITION_TABLE);

        final Table<?> userTable = DSL.table(this.mainTable());
        final Table<?> userDetailsTable = DSL.table(userDetailsTableString);

        /* Users table */
        final Field<String> userUsername = DSL.field(
                DSL.name(this.mainTable(), ICommon.USERNAME),
                String.class);

        final Field<String> userId = DSL.field(
                DSL.name(this.mainTable(), ICommon.ID),
                String.class);

        final Field<String> userEmail = DSL.field(
                DSL.name(this.mainTable(), ICommon.EMAIL),
                String.class);

        final Field<byte[]> userMetaData = DSL.field(
                DSL.name(this.mainTable(), ICommon.USER_META_DATA),
                byte[].class);

        /* User details table */
        final Field<String> userDetailsUsername = DSL.field(
                DSL.name(userDetailsTableString, ICommon.USERNAME),
                String.class);

        final Field<String> userDetailsPassword = DSL.field(
                DSL.name(userDetailsTableString, ICommon.PASSWORD),
                String.class);

        final Query query = this.dslContext
                .select(
                        userId,
                        userEmail,
                        userUsername,
                        userDetailsPassword,
                        userMetaData)
                .from(userTable)
                .join(userDetailsTable)
                .on(userUsername.eq(userDetailsUsername));

        LOG_THIS(query.getSQL(ParamType.INLINED));

        final String sql = query.getSQL();
        final Object[] params = query.getBindValues().toArray();

        List<USER> results = this.jdbc.query(sql, this.mapper, params);

        LOG_THIS("Rows returned by getAll query: " + results.size());

        return results;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "[table=" + this.mainTable() + "]";
    }

    private static void LOG_THIS(String... args) {
        ICommon.LOG(UserDaoJdbc.class, args);
    }

    private static void LOG_THIS(LogLevel level, String... args) {
        ICommon.LOG(UserDaoJdbc.class, level, args);
    }
}
