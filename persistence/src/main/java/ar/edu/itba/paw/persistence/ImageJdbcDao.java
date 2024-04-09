package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.models.Image;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class ImageJdbcDao implements ImageDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Image> ROW_MAPPER = (rs, rowNum) -> new Image(rs.getLong("id"), rs.getBytes("bytes"));

    @Autowired
    public ImageJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("image")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Image create(final byte[] bytes) {
        final Map<String, Object> args = new HashMap<>();
        args.put("bytes", bytes);

        final Number imageId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Image(imageId.longValue(), bytes);
    }

    @Override
    public Optional<Image> findById(final long id) {
        final Image image = jdbcTemplate.queryForObject("SELECT id, bytes AS bytes FROM image WHERE id=?", ROW_MAPPER, id);
        return Optional.ofNullable(image);
    }

}
