package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.persistence.utils.QueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.*;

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
                    rs.getBoolean("active"),
                    rs.getInt("image_id")
            ),
            rs.getInt("image_id"),
            new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("icon_name")
            )
    );

    private static final int PAGE_SIZE = 12;
    private static final String BASE_QUERY = "SELECT p.id, p.name, p.description, p.price, p.image_id, " +
            "c.id AS company_id, c.name AS company_name, c.address, c.email, c.phone, c.active, " +
            "ca.id AS category_id, ca.name AS category_name, ca.icon_name " +
            "FROM products p, companies c, categories ca " +
            "WHERE p.company_id = c.id AND p.category_id = ca.id %s " +
            "ORDER BY p.id DESC ";
    private static final String PAGINATE_QUERY = "LIMIT " + PAGE_SIZE + " OFFSET %d";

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
    public void delete(final int id) {
        jdbcTemplate.update("DELETE FROM products WHERE id=?", id);
    }

    @Override
    public Optional<Product> findById(final int id) {
        final String query = String.format(BASE_QUERY, "AND p.id=?");
        final List<Product> products = jdbcTemplate.query(query, ROW_MAPPER, id);
        return products.stream().findFirst();
    }

    @Override
    public Paginator<Product> getAll(final int page) {
        String query = String.format(BASE_QUERY, "");
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM products", Integer.class);
        return getProductPaginator(page, query, total);
    }

    public Paginator<Product> filter(final HashMap<String, Object> conditions, final int page) {
        String query = String.format(BASE_QUERY, QueryBuilder.buildWhereQuery(conditions, true));
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + query + ") AS q", Integer.class);
        return getProductPaginator(page, query, total);
    }

    @Override
    public Paginator<Product> filter(final QueryArguments conditions, final int page) {
        String query = String.format(BASE_QUERY, QueryBuilder.buildWhereQuery2(conditions, true));
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + query + ") AS q", Integer.class);
        return getProductPaginator(page, query, total);
    }

    private Paginator<Product> getProductPaginator(int page, String query, Integer total) {
        if (total == null)
            total = 0;
        if (page >= 0)
            query = query + String.format(PAGINATE_QUERY, page * PAGE_SIZE);
        final List<Product> products = jdbcTemplate.query(query, ROW_MAPPER);
        return new Paginator<>(products, page, PAGE_SIZE, total);
    }

}
