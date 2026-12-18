package es.nerea.base.identity.service;

import es.nerea.base.identity.application.exception.UserNotFoundException;
import es.nerea.base.identity.entity.user.UserEntity;
import es.nerea.base.identity.mapper.UserMapper;
import es.nerea.base.identity.repository.UserRepository;
import es.nerea.base.identity.user.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getById(UUID id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(Map.of("userId", id)));

        return UserMapper.toDomain(entity);
    }

    public User getByUsername(String username) {
        UserEntity entity = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(Map.of("username", username)));

        return UserMapper.toDomain(entity);
    }

    public User getByEmail(String email) {
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(Map.of("email", email)));

        return UserMapper.toDomain(entity);
    }

    public User save(User user) {
        UserEntity entity = UserMapper.toEntity(user);

        UserEntity savedEntity = userRepository.save(entity);

        return UserMapper.toDomain(savedEntity);
    }
}
