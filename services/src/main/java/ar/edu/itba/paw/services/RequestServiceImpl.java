package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.RequestDao;
import ar.edu.itba.paw.interfaces.RequestService;
import ar.edu.itba.paw.models.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RequestServiceImpl implements RequestService {

    @Autowired
    private RequestDao requestDao;

    @Override
    public Request create(final long quantity, final long customerId, final long poolId) {
        return requestDao.create(quantity, customerId, poolId);
    }

    @Override
    public Optional<Request> findById(final long id) {
        return requestDao.findById(id);
    }
}
