package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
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
public class PoolJdbcDao implements PoolDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Pool> ROW_MAPPER = (rs, rowNum) -> new Pool(
            rs.getInt("id"),
            rs.getInt("min_quantity"),
            new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    new Company(
                            rs.getInt("company_id"),
                            rs.getString("company_name"),
                            rs.getString("email"),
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
                    rs.getInt("location_id"),
                    rs.getString("location_name")
            ),
            rs.getBoolean("finished"),
            rs.getInt("products_requested_count"),
            rs.getBoolean("canceled")
    );

    private static final int PAGE_SIZE = 12;
    public static final String BASE_QUERY = "SELECT p.id, p.min_quantity, p.finished, p.canceled, " +
            "pr.id AS product_id, pr.name, pr.description, pr.price, pr.image_id, " +
            "c.id AS company_id, c.name AS company_name, c.email, c.address, c.phone, c.active AS company_active, " +
            "ca.id AS category_id, ca.name AS category_name, ca.icon_name, " +
            "l.id AS location_id, l.name AS location_name, " +
            "COALESCE(SUM(CASE WHEN r.accepted = true THEN r.quantity ELSE 0 END), 0) AS products_requested_count " +
            "FROM products pr, companies c, categories ca, locations l, pools p " +
            "LEFT OUTER JOIN requests r ON p.id = r.pool_id " +
            "WHERE p.product_id = pr.id AND pr.company_id = c.id AND pr.category_id = ca.id AND p.location_id = l.id %s " +
            "GROUP BY p.id, pr.id, c.id, ca.id, l.id " +
            "ORDER BY p.id DESC ";
    private static final String PAGINATE_QUERY = "LIMIT " + PAGE_SIZE + " OFFSET %d";

    @Autowired
    public PoolJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("pools")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Pool create(final int minQuantity, final int productId, final int locationId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("min_quantity", minQuantity);
        args.put("product_id", productId);
        args.put("location_id", locationId);
        args.put("finished", false);
        args.put("canceled", false);
        final Number poolId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Pool(poolId.intValue(), minQuantity, productId, locationId, true, false);
    }

    @Override
    public void edit(final int id, final int minQuantity) {
        jdbcTemplate.update("UPDATE pools SET min_quantity=? WHERE id=?", minQuantity, id);
    }

    @Override
    public void updateFinished(int id, boolean finished) {
        jdbcTemplate.update("UPDATE pools SET finished=? WHERE id=?", finished, id);
    }

    @Override
    public void updateCanceled(int id) {
        jdbcTemplate.update("UPDATE pools SET canceled=true WHERE id=?", id);
    }

    @Override
    public Optional<Pool> findById(final int id) {
        String query = String.format(BASE_QUERY, "AND p.id=?");
        final List<Pool> pools = jdbcTemplate.query(query, ROW_MAPPER, id);
        return pools.stream().findFirst();
    }

    @Override
    public Paginator<Pool> getAll(final int page) {
        String query = String.format(BASE_QUERY, "");
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pools", Integer.class);
        return getPoolPaginator(page, query, total);
    }

    @Override
    public Paginator<Pool> filter(final HashMap<String, Object> conditions, final int page) {
        String query = String.format(BASE_QUERY, QueryBuilder.buildWhereQuery(conditions, true));
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + query + ") AS q", Integer.class);
        return getPoolPaginator(page, query, total);
    }

    private Paginator<Pool> getPoolPaginator(int page, String query, Integer total) {
        if (total == null)
            total = 0;
        if (page >= 0)
            query += String.format(PAGINATE_QUERY, page * PAGE_SIZE);
        final List<Pool> pools = jdbcTemplate.query(query, ROW_MAPPER);
        return new Paginator<>(pools, page, PAGE_SIZE, total);
    }

}