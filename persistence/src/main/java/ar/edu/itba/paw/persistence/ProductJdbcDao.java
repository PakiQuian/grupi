package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.models.Product;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

@Repository
public class ProductJdbcDao implements ProductDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Product> ROW_MAPPER =
            (rs, rowNum) -> new Product(rs.getLong("id"), rs.getString("name"),
                    rs.getString("description"), rs.getDouble("price"), rs.getLong("company_id"));

    @Autowired
    public ProductJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("product")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Product create(final String name, final String description, final double price,
            final long companyId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("description", description);
        args.put("price", price);
        args.put("company_id", companyId);

        final Number productId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Product(productId.longValue(), name, description, price, companyId);
    }

    @Override
    public List<Product> findProducts() {
        final List<Product> list = jdbcTemplate.query("SELECT * FROM product", ROW_MAPPER);
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProducts(final String name) {
        final List<Product> list = jdbcTemplate.query("SELECT * FROM product WHERE name LIKE ?",
                ROW_MAPPER, "%" + name + "%");
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public Optional<Product> findById(final long id) {
        final List<Product> products =
                jdbcTemplate.query("SELECT * FROM product WHERE id=?", ROW_MAPPER, id);
        return products.stream().findFirst();
    }
}
