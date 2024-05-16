package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.utils.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class RequestJdbcDao implements RequestDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Request> ROW_MAPPER_FULL = (rs, rowNum) -> new Request(
            rs.getInt("id"),
            rs.getInt("quantity"),
            new User(
                    rs.getInt("user_id"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    null,
                    new Location(
                            rs.getInt("user_location_id"),
                            rs.getString("user_location_name")
                    )
            ),
            new Pool(
                    rs.getInt("pool_id"),
                    rs.getInt("min_quantity"),
                    new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getDouble("price"),
                            new Company(
                                    rs.getInt("company_id"),
                                    rs.getString("company_name"),
                                    rs.getString("company_email"),
                                    rs.getString("address"),
                                    rs.getString("phone"),
                                    rs.getBoolean("company_active"),
                                    rs.getInt("image_id")
                            ),
                            rs.getInt("image_id"),
                            new Category(
                                    rs.getInt("category_id"),
                                    rs.getString("category_name"),
                                    rs.getString("icon_name")
                            )
                    ),
                    new Location(
                            rs.getInt("pool_location_id"),
                            rs.getString("pool_location_name")
                    ),
                    rs.getBoolean("finished"),
                    rs.getInt("products_requested_count"),
                    rs.getBoolean("canceled")

            ),
            rs.getBoolean("delivered"),
            rs.getBoolean("accepted"),
            rs.getBoolean("rejected")
    );

    private static final String BASE_QUERY = "SELECT re.id, re.quantity, re.delivered, re.accepted, re.rejected, " +
            "u.id AS user_id, u.email, u.password, u.first_name, u.last_name, u.company_id AS user_company_id, " +
            "l.id AS user_location_id, l.name AS user_location_name, " +
            "x.id AS pool_id, x.min_quantity, x.finished, x.canceled, " +
            "x.product_id, x.name AS product_name, x.description, x.price, x.image_id, " +
            "x.company_id, x.company_name, x.email AS company_email, x.address, x.phone, x.company_active, " +
            "x.category_id, x.category_name, x.icon_name, " +
            "x.location_id AS pool_location_id, x.location_name AS pool_location_name, " +
            "x.products_requested_count " +
            "FROM requests re, users u, locations l, (" +
            String.format(PoolJdbcDao.BASE_QUERY, "") +
            ") x " +
            "WHERE re.user_id = u.id AND u.location_id = l.id AND re.pool_id = x.id %s " +
            "ORDER BY re.id DESC";

    @Autowired
    public RequestJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("requests")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Request create(final int quantity, final int userId, final int poolId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("quantity", quantity);
        args.put("user_id", userId);
        args.put("pool_id", poolId);
        args.put("delivered", false);
        args.put("accepted", false);
        args.put("rejected", false);

        final Number requestId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Request(requestId.intValue(), quantity, userId, poolId, false, false, false);
    }

    @Override
    public void edit(final int id, final long quantity) {
        jdbcTemplate.update("UPDATE requests SET quantity=? WHERE id=?", quantity, id);
    }

    @Override
    public void delete(final int id) {
        jdbcTemplate.update("DELETE FROM requests WHERE id=?", id);
    }

    @Override
    public Optional<Request> findById(final int id) {
        String query = String.format(BASE_QUERY, "AND re.id=?");
        final List<Request> requests = jdbcTemplate.query(query, ROW_MAPPER_FULL, id);
        return requests.stream().findFirst();
    }

    @Override
    public Optional<Request> findByUserAndPool(final int userId, final int poolId) {
        String query = String.format(BASE_QUERY, "AND re.user_id=? AND re.pool_id=?");
        final List<Request> requests = jdbcTemplate.query(query, ROW_MAPPER_FULL, userId, poolId);
        return requests.stream().findFirst();
    }

    @Override
    public List<Request> getAll() {
        String query = String.format(BASE_QUERY, "");
        return jdbcTemplate.query(query, ROW_MAPPER_FULL);
    }

    @Override
    public List<Request> filter(final HashMap<String, Object> conditions) {
        final String query = String.format(BASE_QUERY, QueryBuilder.buildWhereQuery(conditions, true));
        return jdbcTemplate.query(query, ROW_MAPPER_FULL);
    }

    @Override
    public void setDelivered(final int id, final boolean delivered) {
        jdbcTemplate.update("UPDATE requests SET delivered=? WHERE id=?", delivered, id);
    }

    @Override
    public void accept(final int id) {
        jdbcTemplate.update("UPDATE requests SET accepted=true WHERE id=?", id);
    }

    @Override
    public void reject(final int id) {
        jdbcTemplate.update("UPDATE requests SET rejected=true WHERE id=?", id);
    }

}
