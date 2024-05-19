package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ImageDao;
import ar.edu.itba.paw.models.db.Image;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Optional;

@Repository
public class ImageDaoJpa implements ImageDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Image create(byte[] bytes) {
        final Image image = new Image(bytes);
        entityManager.persist(image);
        return image;
    }

    @Override
    public Optional<Image> findById(int id) {
        return Optional.ofNullable(entityManager.find(Image.class, id));
    }

}
