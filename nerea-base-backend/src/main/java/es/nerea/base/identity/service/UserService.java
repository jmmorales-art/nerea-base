package es.nerea.base.identity.service;

import es.nerea.base.identity.entity.user.UserEntity;
import es.nerea.base.identity.mapper.UserMapper;
import es.nerea.base.identity.repository.UserRepository;
import es.nerea.base.identity.user.User;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getById(UUID id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + id
                ));

        return UserMapper.toDomain(entity);
    }

    public User getByUsername(String username) {
        UserEntity entity = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + username
                ));

        return UserMapper.toDomain(entity);
    }

    public User getByEmail(String email) {
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + email
                ));

        return UserMapper.toDomain(entity);
    }

    public User save(User user) {
        UserEntity entity = UserMapper.toEntity(user);

        UserEntity savedEntity = userRepository.save(entity);

        return UserMapper.toDomain(savedEntity);
    }
}