package ru.BeganovR.order.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.order.domain.TestDriveRequest;
import ru.BeganovR.order.domain.User;
import ru.BeganovR.order.domain.enums.Role;
import ru.BeganovR.order.dto.TestDriveRequestDTO;
import ru.BeganovR.order.mapper.TestDriveRequestMapper;
import ru.BeganovR.order.repository.TestDriveRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TestDriveService {

    private final TestDriveRepository testDriveRepository;
    private final TestDriveRequestMapper mapper;

    public void requestTestDrive(UUID carId, User client, LocalDateTime startTime) {
        client.requireAnyRole(Role.CLIENT, Role.SYSTEM_ADMIN);
        testDriveRepository.save(new TestDriveRequest(carId, client, startTime));
    }

    @Transactional(readOnly = true)
    public List<TestDriveRequestDTO> getRequestsDTO(User user) {
        List<TestDriveRequest> requests = switch (user.getRole()) {
            case CLIENT -> testDriveRepository.findByClient(user);
            case MANAGER, SYSTEM_ADMIN -> testDriveRepository.findAll();
            default -> List.of();
        };
        return requests.stream().map(mapper::toDTO).toList();
    }
}
