package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ImageDao;
import ar.edu.itba.paw.models.db.Image;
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
public class ImageJdbcDao implements ImageDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Image> ROW_MAPPER = (rs, rowNum) -> new Image(
            rs.getInt("id"),
            rs.getBytes("bytes")
    );

    @Autowired
    public ImageJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("images")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Image create(final byte[] bytes) {
        final Map<String, Object> args = new HashMap<>();
        args.put("bytes", bytes);

        final Number imageId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Image(imageId.intValue(), bytes);
    }

    @Override
    public Optional<Image> findById(final int id) {
        final List<Image> images = jdbcTemplate.query("SELECT * FROM images WHERE id=?", ROW_MAPPER, id);
        return images.stream().findFirst();
    }

}
