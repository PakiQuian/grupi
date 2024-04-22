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

    private final static RowMapper<Product> ROW_MAPPER =
            (rs, rowNum) -> new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getLong("company_id"),
                    rs.getLong("image_id"),
                    rs.getLong("category_id")
            );

    private final static RowMapper<Product> ROW_MAPPER_FULL =
            (rs, rowNum) -> new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    new Company(
                            rs.getLong("company_id"),
                            rs.getString("company_name"),
                            rs.getString("address"),
                            rs.getString("email"),
                            rs.getString("phone")
                    ),
                    rs.getLong("image_id"),
                    rs.getLong("category_id")
            );

    @Autowired
    public ProductJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("product")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Product create(final String name, final String description, final double price, final long companyId, final long imageId, final long categoryId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("description", description);
        args.put("price", price);
        args.put("company_id", companyId);
        args.put("image_id", imageId);
        args.put("category_id", categoryId);
        final Number productId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Product(productId.longValue(), name, description, price, companyId, imageId, categoryId);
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
        return new Product(product.get().getId(),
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
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id " +
                        "FROM product p JOIN company c ON p.company_id = c.id",
                ROW_MAPPER_FULL
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProducts(final String name) {
        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price,  p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id, p.category_id " +
                        "FROM product p JOIN company c ON p.company_id = c.id " +
                        "WHERE LOWER(p.name) LIKE LOWER(?)",
                ROW_MAPPER_FULL,
                "%" + name + "%"
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public List<Product> findProductsCat(final long categoryId) {
        final List<Product> list = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id " +
                        "FROM product p JOIN company c ON p.company_id = c.id " +
                        "WHERE p.category_id=?",
                ROW_MAPPER_FULL,
                categoryId
        );
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public Optional<Product> findById(final long id) {
        final List<Product> products = jdbcTemplate.query(
                "SELECT p.id, p.name, p.description, p.price, p.category_id, c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, p.image_id " +
                        "FROM product p JOIN company c ON p.company_id = c.id " +
                        "WHERE p.id=?",
                ROW_MAPPER_FULL,
                id
        );
        return products.stream().findFirst();
    }

}
