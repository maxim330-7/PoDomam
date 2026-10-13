package io.github.maxim.database.dao;

import io.github.maxim.AbstractDao;
import io.github.maxim.database.UserRepository;
import io.github.maxim.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryJpaImpl extends AbstractDao<User, Long> implements UserRepository {

    public UserRepositoryJpaImpl() {
        super(User.class);
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    public void deleteById(Long id) {
        super.delete(id);
    }

    @Override
    public User save(User entity) {
        if (entity.getUserId() == null) {
            return super.save(entity);
        }
        return super.update(entity);
    }

    @Override
    public List<User> findAll() {
        return super.findAll();
    }
}
