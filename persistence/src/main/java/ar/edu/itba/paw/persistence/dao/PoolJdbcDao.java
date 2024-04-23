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
    public Pool create(final int minQuantity, final int productId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("min_quantity", minQuantity);
        args.put("product_id", productId);
        args.put("active", true);

        final Number poolId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Pool(poolId.intValue(), minQuantity, productId, true);
    }

    // TODO: editar pool
    @Override
    public Pool edit(final HashMap<String, Object> arguments, final int id) {
        return null;
//        ArrayList<Object> auxCol = new ArrayList<>(arguments.values());
//        auxCol.add((Object) id);
//        Object[] argArr = auxCol.toArray();
//        jdbcTemplate.update(
//                "UPDATE pool SET " +
//                        QueryBuilder.buildUpdateQuery(arguments) + " WHERE id=?",
////                        "WHERE LOWER(p.name) LIKE LOWER(?)",
//                (arguments != null)? argArr : null
//        );
//        Optional<Pool> pool = findById(id);
//        return new Pool(id, (int) arguments.get("min_quantity"), pool.get().getProductId());
    }

    @Override
    public Optional<Pool> findById(final int id) {
        final List<Pool> pools = jdbcTemplate.query("SELECT * FROM pools WHERE id=?", ROW_MAPPER, id);
        return pools.stream().findFirst();
    }

    @Override
    public List<Pool> getPools() {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
                        "FROM pools p JOIN products pr ON p.product_id = pr.id",
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    public List<Pool> getPools(final int productId) {
        final List<Pool> list = jdbcTemplate.query(
                "SELECT p.id, p.min_quantity, p.active, pr.id AS product_id, pr.name, pr.description, pr.price, pr.category_id, pr.company_id, pr.image_id " +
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