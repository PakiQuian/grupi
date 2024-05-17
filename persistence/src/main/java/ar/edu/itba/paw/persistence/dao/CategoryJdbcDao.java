package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.CategoryDao;
import ar.edu.itba.paw.models.db.Category;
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
public class CategoryJdbcDao implements CategoryDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Category> ROW_MAPPER = (rs, rowNum) -> new Category(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("icon_name")
    );

    @Autowired
    public CategoryJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("categories")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Category create(final String name, final String iconName) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("icon_name", iconName);

        final Number categoryId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Category(categoryId.intValue(), name, iconName);
    }

    @Override
    public Optional<Category> findById(final int id) {
        final List<Category> categories = jdbcTemplate.query("SELECT * FROM categories WHERE id=? ORDER BY id DESC", ROW_MAPPER, id);
        return categories.stream().findFirst();
    }

    @Override
    public List<Category> getAll() {
        return jdbcTemplate.query("SELECT * FROM categories ORDER BY id DESC", ROW_MAPPER);
    }

}
