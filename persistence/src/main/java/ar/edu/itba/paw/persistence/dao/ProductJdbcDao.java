package ar.edu.itba.paw.persistence.dao;

import java.util.*;
import javax.sql.DataSource;

import ar.edu.itba.paw.persistence.utils.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import ar.edu.itba.paw.interfaces.ProductDao;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Product;

@Repository
public class ProductJdbcDao implements ProductDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Product> ROW_MAPPER = (rs, rowNum) -> new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getInt("company_id"),
                rs.getInt("image_id"),
                rs.getInt("category_id")
    );

    private final static RowMapper<Product> ROW_MAPPER_FULL = (rs, rowNum) -> new Product(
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
            rs.getInt("category_id")
    );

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
    public Product edit(final HashMap<String, Object> arguments, final long id) {
        ArrayList<Object> auxCol = new ArrayList<>(arguments.values());
        auxCol.add((Object) id);
        Object[] argArr = auxCol.toArray();
        jdbcTemplate.update(
                    "UPDATE product SET " +
                        QueryBuilder.buildUpdateQuery(arguments) + " WHERE id=?",
//                        "WHERE LOWER(p.name) LIKE LOWER(?)",
                (arguments != null)? argArr : null
        );
        Optional<Product> product = findById(id);
        return new Product(id,
                (String)arguments.get("name"),
                (String)arguments.get("description"),
                (double)arguments.get("price"),
                product.get().getCompanyId(),
                (long)arguments.get("image_id"),
                product.get().getCategoryId());
    }

    @Override
    public List<Product> findProducts() {
        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id, c.active " +
                        "FROM products p JOIN companies c ON p.company_id = c.id",
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProducts(final String name) {
        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price,  p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, c.active, p.image_id, p.category_id " +
                        "FROM products p JOIN companies c ON p.company_id = c.id " +
                        "WHERE LOWER(p.name) LIKE LOWER(?)",
                ROW_MAPPER_FULL,
                "%" + name + "%"
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProducts(final HashMap<String, Object> conditions) {

        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price,  p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, c.active, p.image_id, p.category_id " +
                        "FROM products p JOIN companies c ON p.company_id = c.id " +
                        QueryBuilder.buildWhereQuery(conditions),
//                        "WHERE LOWER(p.name) LIKE LOWER(?)",
                (conditions != null)? conditions.values().toArray() : null,
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProductsByCat(final int categoryId) {
        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, c.active, p.image_id " +
                        "FROM products p JOIN companies c ON p.company_id = c.id " +
                        "WHERE p.category_id=?",
                ROW_MAPPER_FULL,
                categoryId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public Optional<Product> findById(final int id) {
        final List<Product> products = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id, c.active " +
                        "FROM products p JOIN companies c ON p.company_id = c.id " +
                        "WHERE p.id=?",
                ROW_MAPPER_FULL,
                id
        );
        return products.stream().findFirst();
    }

}
