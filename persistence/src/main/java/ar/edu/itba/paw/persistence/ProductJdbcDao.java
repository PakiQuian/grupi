package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.models.Company;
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
                                        rs.getString("description"), rs.getDouble("price"),
                                        rs.getLong("company_id"));

        private final static RowMapper<Product> ROW_MAPPER_FULL = (rs, rowNum) -> new Product(
                        rs.getLong("id"), rs.getString("name"), rs.getString("description"),
                        rs.getDouble("price"),
                        new Company(rs.getLong("company_id"), rs.getString("company_name")));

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
                final List<Product> list = jdbcTemplate.query(
                                "SELECT p.id, p.name, p.description, p.price, "
                                                + "c.id company_id, c.name company_name FROM "
                                                + "product p JOIN company c ON p.company_id = c.id",
                                ROW_MAPPER_FULL);
                if (list.isEmpty())
                        return null;
                return list;
        }

        @Override
        public List<Product> findProducts(final String name) {
                final List<Product> list =
                                jdbcTemplate.query("SELECT p.id, p.name, p.description, p.price, "
                                                + "c.id company_id, c.name company_name FROM "
                                                + "product p JOIN company c ON p.company_id = c.id "
                                                + "WHERE p.name LIKE ?", ROW_MAPPER_FULL, "%" + name + "%");
                if (list.isEmpty())
                        return null;
                return list;
        }

        @Override
        public Optional<Product> findById(final long id) {
                final List<Product> products =
                                jdbcTemplate.query("SELECT p.id, p.name, p.description, p.price, "
                                                + "c.id company_id, c.name company_name FROM "
                                                + "product p JOIN company c ON p.company_id = c.id "
                                                + "WHERE p.id=?", ROW_MAPPER_FULL, id);
                return products.stream().findFirst();
        }
}
