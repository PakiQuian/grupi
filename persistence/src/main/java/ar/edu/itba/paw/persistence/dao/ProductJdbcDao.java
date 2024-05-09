package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Product;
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
public class ProductJdbcDao implements ProductDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Product> ROW_MAPPER = (rs, rowNum) -> new Product(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("price"),
            new Company(
                    rs.getInt("company_id"),
                    rs.getString("company_name"),
                    rs.getString("address"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getBoolean("active")
            ),
            rs.getInt("image_id"),
            new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("icon_name")
            )
    );

    private static final String BASE_QUERY = "SELECT p.id, p.name, p.description, p.price, p.image_id, " +
            "c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, c.active, " +
            "ca.id AS category_id, ca.name AS category_name, ca.icon_name " +
            "FROM products p, companies c, categories ca " +
            "WHERE p.company_id = c.id AND p.category_id = ca.id %s";

    @Autowired
    public ProductJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("products")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Product create(final String name, final String description, final double price, final int companyId, final int imageId, final int categoryId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("description", description);
        args.put("price", price);
        args.put("company_id", companyId);
        args.put("image_id", imageId);
        args.put("category_id", categoryId);

        final Number productId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Product(productId.intValue(), name, description, price, companyId, imageId, categoryId);
    }

    @Override
    public void edit(final int id, final String name, final String description, final double price, final int categoryId, final int imageId) {
        jdbcTemplate.update(
                "UPDATE products SET name=?, description=?, price=?, category_id=?, image_id=? WHERE id=?",
                name, description, price, categoryId, imageId, id
        );
    }

    @Override
    public Optional<Product> findById(final int id) {
        String query = String.format(BASE_QUERY, "AND p.id=?");
        final List<Product> products = jdbcTemplate.query(query, ROW_MAPPER, id);
        return products.stream().findFirst();
    }

    @Override
    public List<Product> findProducts() {
        String query = String.format(BASE_QUERY, "");
        return jdbcTemplate.query(query, ROW_MAPPER);
    }

    @Override
    public List<Product> findProducts(final String name) {
        String query = String.format(BASE_QUERY, "AND LOWER(p.name) LIKE LOWER(?)");
        return jdbcTemplate.query(query, ROW_MAPPER, "%" + name + "%");
    }

    @Override
    public List<Product> findProducts(final HashMap<String, Object> conditions) {
        final String query = String.format(BASE_QUERY, QueryBuilder.buildWhereQuery(conditions, true));
        return jdbcTemplate.query(query, ROW_MAPPER);
    }

    @Override
    public List<Product> findProductsByCat(final int categoryId) {
        String query = String.format(BASE_QUERY, "AND p.category_id=?");
        return jdbcTemplate.query(query, ROW_MAPPER, categoryId);
    }

    @Override
    public List<Product> getProductsByCompany(final int companyId) {
        String query = String.format(BASE_QUERY, "AND p.company_id=?");
        return jdbcTemplate.query(query, ROW_MAPPER, companyId);
    }

}
