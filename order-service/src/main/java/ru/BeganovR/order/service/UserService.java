package ru.BeganovR.order.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.Role;
import ru.BeganovR.order.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.order.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Optional<User> findManager() {
        return userRepository.findFirstByRole(Role.MANAGER);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User save(User user) {
        return userRepository.save(user);
    }
}
