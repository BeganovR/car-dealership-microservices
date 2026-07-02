package ru.BeganovR.storage.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.BeganovR.grpc.CarCatalogServiceGrpc;
import ru.BeganovR.grpc.CarResponse;
import ru.BeganovR.grpc.GetAvailableCarByIdRequest;
import ru.BeganovR.grpc.GetAvailableCarsRequest;
import ru.BeganovR.grpc.GetAvailableCarsResponse;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.service.CarService;

import java.util.List;
import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class CarCatalogGrpcService extends CarCatalogServiceGrpc.CarCatalogServiceImplBase {

    private final CarService carService;

    @Override
    public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {
        log.info("gRPC getAvailableCars called");
        List<Car> cars = carService.findAllAvailable();
        List<CarResponse> responses = cars.stream().map(this::toCarResponse).toList();
        log.info("gRPC getAvailableCars returning {} cars", responses.size());
        responseObserver.onNext(GetAvailableCarsResponse.newBuilder().addAllCars(responses).build());
        responseObserver.onCompleted();
    }

    @Override
    public void getAvailableCarById(GetAvailableCarByIdRequest request, StreamObserver<CarResponse> responseObserver) {
        UUID id;
        try {
            id = UUID.fromString(request.getId());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    io.grpc.Status.INVALID_ARGUMENT
                            .withDescription("Invalid car id format: " + request.getId())
                            .asRuntimeException()
            );
            return;
        }
        log.info("gRPC getAvailableCarById called, id={}", id);
        carService.findAvailableById(id)
                .ifPresentOrElse(
                        car -> {
                            log.info("gRPC getAvailableCarById returning car id={}", id);
                            responseObserver.onNext(toCarResponse(car));
                            responseObserver.onCompleted();
                        },
                        () -> {
                            log.warn("gRPC getAvailableCarById: car id={} not found or unavailable", id);
                            responseObserver.onError(
                                    io.grpc.Status.NOT_FOUND
                                            .withDescription("Car with id=" + id + " not found or unavailable")
                                            .asRuntimeException()
                            );
                        }
                );
    }

    private CarResponse toCarResponse(Car car) {
        return CarResponse.newBuilder()
                .setId(car.getId().toString())
                .setStatus(car.getStatus().name())
                .setBrand(car.getBrand())
                .setModel(car.getModel())
                .setBody(car.getBody().name())
                .setDrive(car.getDrive().name())
                .setColor(car.getColor().name())
                .setTransmissionType(car.getTransmissionType().name())
                .setPrice(car.getPrice().toPlainString())
                .setAvailableForTestDrive(car.isAvailableForTestDrive())
                .setEngineName(car.getEngine().getName())
                .setEngineFuelType(car.getEngine().getFuelType().name())
                .setEngineHorsePower(car.getEngine().getHorsePower().value())
                .setEngineVolume(car.getEngine().getVolume().value())
                .build();
    }
}
