package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PoolDao;
import ar.edu.itba.paw.models.Pool;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;

import ar.edu.itba.paw.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

@Repository
public class PoolJdbcDao implements PoolDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Pool> ROW_MAPPER = (rs, rowNum) -> new Pool(
            rs.getLong("id"),
            rs.getLong("min_quantity"),
            rs.getLong("product_id"),
            // TODO: cambiar a int
            rs.getLong("location_id"),
            rs.getBoolean("active")
    );

    private final static RowMapper<Pool> ROW_MAPPER_FULL = (rs, rowNum) -> new Pool(
            rs.getLong("id"),
            rs.getLong("min_quantity"),
            new Product(
                    rs.getLong("product_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getLong("company_id"),
                    rs.getLong("image_id"),
                    rs.getLong("category_id")
            ),
            // TODO: cambiar a int
            rs.getLong("location_id"),
            rs.getBoolean("active")
    );

    @Autowired
    public PoolJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("pools")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Pool create(final long minQuantity, final long productId, final long locationId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("min_quantity", minQuantity);
        args.put("product_id", productId);
        args.put("location_id", locationId);

        final Number poolId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Pool(poolId.longValue(), minQuantity, productId, locationId, true);
    }

    @Override
    public Optional<Pool> findById(final long id) {
        final List<Pool> pools = jdbcTemplate.query("SELECT * FROM pools WHERE id=?", ROW_MAPPER, id);
        return pools.stream().findFirst();
    }

    @Override
    public List<Pool> getPools() {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id",
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    public List<Pool> getPools(final long productId) {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id " +
                        "WHERE product_id=?",
                ROW_MAPPER_FULL,
                productId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

}