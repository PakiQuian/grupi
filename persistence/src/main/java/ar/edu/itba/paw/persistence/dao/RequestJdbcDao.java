package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.RequestDao;
import ar.edu.itba.paw.models.Request;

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
public class RequestJdbcDao implements RequestDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Request> ROW_MAPPER = (rs, rowNum) -> new Request(
            rs.getInt("id"),
            rs.getInt("quantity"),
            rs.getInt("user_id"),
            rs.getInt("pool_id")
    );

    @Autowired
    public RequestJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("requests")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Request create(final int quantity, final int userId, final int poolId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("quantity", quantity);
        args.put("user_id", userId);
        args.put("pool_id", poolId);

        final Number requestId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Request(requestId.intValue(), quantity, userId, poolId);
    }

    @Override
    public Optional<Request> findById(final int id) {
        final List<Request> requests = jdbcTemplate.query("SELECT * FROM requests WHERE id=?", ROW_MAPPER, id);
        return requests.stream().findFirst();
    }

    @Override
    public List<Request> getRequests(final int poolId){
        final List<Request> list = jdbcTemplate.query("SELECT * FROM requests WHERE pool_id=? ", ROW_MAPPER, poolId);
        if (list.isEmpty())
            return null;
        return list;
    }

    @Override
    public boolean delete(final long requestId) {
        final String deleteQuery = "DELETE FROM request WHERE id=?";
        int deletedRows = jdbcTemplate.update(deleteQuery, requestId);
        return deletedRows > 0;
    }

    @Override
    public boolean update(final long requestId, final long quantity){
        final String updateQuery = "UPDATE request SET quantity=? WHERE id=?";
        int updatedRows = jdbcTemplate.update(updateQuery, quantity, requestId);
        return updatedRows > 0;
    }
}
