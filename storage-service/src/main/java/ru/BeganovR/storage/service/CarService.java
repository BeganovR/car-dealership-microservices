package ru.BeganovR.storage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.domain.Component;
import ru.BeganovR.storage.domain.Engine;
import ru.BeganovR.storage.domain.EngineVolume;
import ru.BeganovR.storage.domain.HorsePower;
import ru.BeganovR.storage.domain.enums.Status;
import ru.BeganovR.storage.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.storage.dto.CarDTO;
import ru.BeganovR.storage.dto.CreateCarDTO;
import ru.BeganovR.storage.mapper.CarMapper;
import ru.BeganovR.storage.repository.CarRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CarService {

    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final ComponentService componentService;

    @Transactional(readOnly = true)
    public Car getById(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Машина с id=" + id + " не найдена"));
    }

    @Transactional(readOnly = true)
    public List<Car> findAllAvailable() {
        return carRepository.findAllByStatus(Status.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public Optional<Car> findAvailableById(UUID id) {
        return carRepository.findByIdAndStatus(id, Status.AVAILABLE);
    }

    @Transactional(readOnly = true)
    public List<CarDTO> getCatalog(String brand, String model) {
        Specification<Car> spec = buildSpec(brand, model);
        List<Car> cars = spec == null ? carRepository.findAll() : carRepository.findAll(spec);
        return cars.stream().map(carMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public CarDTO getCarDTO(UUID id) {
        return carMapper.toDTO(getById(id));
    }

    public CarDTO create(CreateCarDTO dto) {
        Component wheels = componentService.getById(dto.wheelsId());
        Component transmission = componentService.getById(dto.transmissionId());
        Component steering = componentService.getById(dto.steeringId());
        Component interior = componentService.getById(dto.interiorId());
        Engine engine = Engine.builder()
                .name(dto.engineName())
                .fuelType(dto.fuelType())
                .horsePower(new HorsePower(dto.horsePower()))
                .volume(new EngineVolume(dto.engineVolume()))
                .build();
        Car car = new Car.CarBuilder(dto.brand(), dto.model())
                .status(Status.AVAILABLE)
                .body(dto.body())
                .drive(dto.drive())
                .color(dto.color())
                .transmissionType(dto.transmissionType())
                .price(dto.price())
                .engine(engine)
                .wheels(wheels)
                .transmission(transmission)
                .steering(steering)
                .interior(interior)
                .build();
        return carMapper.toDTO(carRepository.save(car));
    }

    public void setTestDriveAvailability(UUID carId, boolean available) {
        Car car = getById(carId);
        carRepository.save(car.withAvailableForTestDrive(available));
    }

    public void delete(UUID id) {
        Car car = getById(id);
        carRepository.delete(car);
    }

    public Car reserveCar(UUID carId) {
        Car car = getById(carId);
        car.requireAvailable();
        return carRepository.save(car.withStatus(Status.RESERVED));
    }

    public Car releaseCar(UUID carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Машина с id=" + carId + " не найдена"));
        return carRepository.save(car.withStatus(Status.AVAILABLE));
    }

    private Specification<Car> buildSpec(String brand, String model) {
        Specification<Car> spec = null;
        if (brand != null && !brand.isBlank())
            spec = (root, q, cb) -> cb.equal(root.get("brand"), brand);
        if (model != null && !model.isBlank()) {
            Specification<Car> ms = (root, q, cb) -> cb.equal(root.get("model"), model);
            spec = spec == null ? ms : spec.and(ms);
        }
        return spec;
    }
}
