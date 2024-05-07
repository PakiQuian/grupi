package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.PoolDao;
import ar.edu.itba.paw.models.Pool;

import java.util.*;
import javax.sql.DataSource;

import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.persistence.utils.QueryBuilder;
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
            rs.getInt("id"),
            rs.getInt("min_quantity"),
            rs.getInt("product_id"),
            rs.getInt("location_id"),
            rs.getBoolean("active")
    );

    private final static RowMapper<Pool> ROW_MAPPER_FULL = (rs, rowNum) -> new Pool(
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
    public Pool create(final int minQuantity, final int productId, final int locationId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("min_quantity", minQuantity);
        args.put("product_id", productId);
        args.put("location_id", locationId);
        args.put("active", true);

        final Number poolId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Pool(poolId.intValue(), minQuantity, productId, locationId, true);
    }

    @Override
    public void edit(final int id, final int minQuantity) {
        jdbcTemplate.update("UPDATE pools SET min_quantity=? WHERE id=?", minQuantity, id);
    }

    @Override
    public Optional<Pool> findById(final int id) {
        final List<Pool> pools = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id " +
                        "WHERE p.id=?",
                ROW_MAPPER_FULL,
                id
        );
        return pools.stream().findFirst();
    }


    @Override
    public List<Pool> getPools() {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, p.location_id, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id",
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    public List<Pool> getPools(final int productId) {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, p.location_id, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id " +
                        "WHERE product_id=?",
                ROW_MAPPER_FULL,
                productId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    public List<Pool> getPoolsFromCompany(final int companyId) {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, p.location_id, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id " +
                        "WHERE pr.company_id=?",
                ROW_MAPPER_FULL,
                companyId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    public List<Pool> getPools(final HashMap<String, Object> conditions) {
        final String query = String.format(
                "SELECT p.id, p.min_quantity, p.active, p.location_id, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id %s",
                QueryBuilder.buildWhereQuery(conditions, false)
        );
        return jdbcTemplate.query(query, ROW_MAPPER_FULL);
    }
}