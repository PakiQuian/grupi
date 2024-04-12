package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Category;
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
public class CategoryJdbcDao implements CategoryDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Category> ROW_MAPPER =
            (rs, rowNum) -> new Category(rs.getLong("id"), rs.getString("name"));

    @Autowired
    public CategoryJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("category")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Category create(final String name) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);

        final Number categoryId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Category(categoryId.longValue(), name);
    }

    @Override
    public Optional<Category> findById(final long id) {
        final List<Category> categories =
                jdbcTemplate.query("SELECT * FROM category WHERE id=?", ROW_MAPPER, id);
        return categories.stream().findFirst();
    }

    @Override
    public Optional<Category> findByName(final String category) {
        final List<Category> categories =
                jdbcTemplate.query("SELECT * FROM category WHERE name=?", ROW_MAPPER, category);
        return categories.stream().findFirst();
    }
    @Override
    public List<Category> getAll(){
        final List<Category> list = jdbcTemplate.query("SELECT * FROM category", ROW_MAPPER);
        if (list.isEmpty())
            return null;
        return list;
    }
}
