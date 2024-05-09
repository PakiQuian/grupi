package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.User;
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

    private final static RowMapper<Request> ROW_MAPPER = (rs, rowNum) -> new Request(
            rs.getInt("id"),
            rs.getInt("quantity"),
            rs.getInt("user_id"),
            rs.getInt("pool_id")
    );

    private final static RowMapper<Request> ROW_MAPPER_FULL = (rs, rowNum) -> new Request(
            rs.getInt("id"),
            rs.getInt("quantity"),
            rs.getInt("user_id"),
            new Pool(
                    rs.getInt("id"),
                    rs.getInt("min_quantity"),
                    new Product(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getDouble("price"),
                            rs.getInt("company_id"),
                            rs.getInt("image_id"),
                            rs.getInt("category_id")
                    ),
                    rs.getInt("location_id"),
                    rs.getBoolean("active"),
                    rs.getInt("requests_count")
            )
    );

    private final static RowMapper<Request> ROW_MAPPER_USER = (rs, rowNum) -> new Request(
            rs.getInt("id"),
            rs.getInt("quantity"),
            rs.getInt("user_id"),
            rs.getInt("pool_id"),
            new User(
                    rs.getInt("id"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    (Integer) rs.getObject("company_id"),
                    (Integer) rs.getObject("location_id")
            )
    );

    private static final String BASE_QUERY = "SELECT re.id, re.quantity, re.user_id, " +
            "x.pool_id, x.min_quantity, x.active, x.location_id, " +
            "x.product_id, x.name, x.description, x.price, x.category_id, x.company_id, x.image_id, " +
            "x.requests_count " +
            "FROM requests re, ( " +
            "   SELECT p.id AS pool_id, p.min_quantity, p.active, p.location_id, " +
            "   pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id, " +
            "   COALESCE(SUM(r.quantity), 0) AS requests_count " +
            "   FROM products pr, pools p " +
            "   LEFT OUTER JOIN requests r ON p.id = r.pool_id " +
            "   WHERE p.product_id = pr.id " +
            "   GROUP BY p.id, pr.id " +
            ") x " +
            "WHERE re.pool_id = x.pool_id ";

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

        final Number requestId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Request(requestId.intValue(), quantity, userId, poolId);
    }

    @Override
    public Optional<Request> findById(final int id) {
        final List<Request> requests = jdbcTemplate.query("SELECT * FROM requests WHERE id=?", ROW_MAPPER, id);
        return requests.stream().findFirst();
    }

    @Override
    public List<Request> getRequests(final int poolId) {
        final List<Request> list = jdbcTemplate.query("SELECT * FROM requests WHERE pool_id=? ", ROW_MAPPER, poolId);
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public void delete(final int id) {
        jdbcTemplate.update("DELETE FROM requests WHERE id=?", id);
    }

    @Override
    public void edit(final int id, final long quantity) {
        jdbcTemplate.update("UPDATE requests SET quantity=? WHERE id=?", quantity, id);
    }

    @Override
    public List<Request> getRequestsByUser(final int userId) {
        final List<Request> list = jdbcTemplate.query(BASE_QUERY + "AND re.user_id = ?", ROW_MAPPER_FULL, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list;
    }

    @Override
    public Request getRequestsByUserFromProduct(final int userId, final int productId) {
        final List<Request> list = jdbcTemplate.query("SELECT * FROM requests WHERE user_id=? AND pool_id IN (SELECT id FROM pools WHERE product_id=?)", ROW_MAPPER, userId, productId);
        if (list.isEmpty())
            return null;
        return list.getFirst();
    }

    // TODO: revisar queries
    @Override
    public List<Request> getRequestsWithUsers(int poolId) {
        final List<Request> list = jdbcTemplate.query(
                "SELECT r.id, r.quantity, r.user_id, r.pool_id, " +
                        "u.id, u.email, u.password, u.first_name, u.last_name, u.company_id, u.location_id " +
                        "FROM requests r " +
                        "JOIN users u ON r.user_id = u.id " +
                        "WHERE r.pool_id = ?",
                ROW_MAPPER_USER,
                poolId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

}
