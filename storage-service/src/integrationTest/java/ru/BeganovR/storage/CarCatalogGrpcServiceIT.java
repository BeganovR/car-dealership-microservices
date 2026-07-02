package ru.BeganovR.storage;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.server.serverfactory.GrpcServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import ru.BeganovR.grpc.CarCatalogServiceGrpc;
import ru.BeganovR.grpc.GetAvailableCarByIdRequest;
import ru.BeganovR.grpc.GetAvailableCarsRequest;
import ru.BeganovR.grpc.GetAvailableCarsResponse;
import ru.BeganovR.storage.domain.Car;
import ru.BeganovR.storage.domain.Engine;
import ru.BeganovR.storage.domain.EngineVolume;
import ru.BeganovR.storage.domain.HorsePower;
import ru.BeganovR.storage.domain.enums.BodyType;
import ru.BeganovR.storage.domain.enums.Colors;
import ru.BeganovR.storage.domain.enums.Drive;
import ru.BeganovR.storage.domain.enums.FuelType;
import ru.BeganovR.storage.domain.enums.Status;
import ru.BeganovR.storage.domain.enums.TransmissionType;
import ru.BeganovR.storage.repository.CarRepository;
import ru.BeganovR.storage.repository.ComponentRepository;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CarCatalogGrpcServiceIT extends BaseIntegrationTest {

    private static final UUID WHEELS_ID      = UUID.fromString("a1000000-0000-0000-0000-000000000001");
    private static final UUID TRANSMISSION_ID = UUID.fromString("a1000000-0000-0000-0000-000000000002");
    private static final UUID STEERING_ID    = UUID.fromString("a1000000-0000-0000-0000-000000000003");
    private static final UUID INTERIOR_ID    = UUID.fromString("a1000000-0000-0000-0000-000000000004");

    @Autowired
    private GrpcServerFactory grpcServerFactory;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private ComponentRepository componentRepository;

    private ManagedChannel channel;
    private CarCatalogServiceGrpc.CarCatalogServiceBlockingStub stub;

    @BeforeAll
    void setUpChannel() {
        int port = grpcServerFactory.getPort();
        channel = ManagedChannelBuilder.forAddress("localhost", port)
                .usePlaintext()
                .build();
        stub = CarCatalogServiceGrpc.newBlockingStub(channel);
    }

    @AfterAll
    void tearDownChannel() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @BeforeEach
    void clearCars() {
        carRepository.deleteAll();
    }

    @Test
    void getAvailableCars_emptyDb_returnsEmptyList() {
        GetAvailableCarsResponse response = stub.getAvailableCars(GetAvailableCarsRequest.getDefaultInstance());
        assertThat(response.getCarsList()).isEmpty();
    }

    @Test
    void getAvailableCars_withAvailableCar_returnsCarWithCorrectFields() {
        Car car = new Car.CarBuilder("Toyota", "Camry")
                .status(Status.AVAILABLE)
                .price(new BigDecimal("2500000.00"))
                .body(BodyType.SEDAN)
                .engine(Engine.builder()
                        .name("2.5 VVT-i")
                        .fuelType(FuelType.GASOLINE)
                        .horsePower(new HorsePower(181))
                        .volume(new EngineVolume(2.5))
                        .build())
                .drive(Drive.FRONT_WHEEL)
                .color(Colors.WHITE)
                .transmissionType(TransmissionType.AUTOMATIC)
                .wheels(componentRepository.findById(WHEELS_ID).orElseThrow())
                .transmission(componentRepository.findById(TRANSMISSION_ID).orElseThrow())
                .steering(componentRepository.findById(STEERING_ID).orElseThrow())
                .interior(componentRepository.findById(INTERIOR_ID).orElseThrow())
                .build();
        carRepository.save(car);

        GetAvailableCarsResponse response = stub.getAvailableCars(GetAvailableCarsRequest.getDefaultInstance());

        assertThat(response.getCarsList()).hasSize(1);
        var returned = response.getCars(0);
        assertThat(returned.getBrand()).isEqualTo("Toyota");
        assertThat(returned.getModel()).isEqualTo("Camry");
        assertThat(returned.getStatus()).isEqualTo("AVAILABLE");
        assertThat(returned.getEngineName()).isEqualTo("2.5 VVT-i");
        assertThat(returned.getEngineHorsePower()).isEqualTo(181);
        assertThat(returned.getEngineVolume()).isEqualTo(2.5);
        assertThat(returned.getPrice()).isEqualTo("2500000.00");
    }

    @Test
    void getAvailableCarById_notFound_throwsStatusNotFound() {
        String nonExistentId = UUID.randomUUID().toString();
        assertThatThrownBy(() ->
                stub.getAvailableCarById(
                        GetAvailableCarByIdRequest.newBuilder().setId(nonExistentId).build()
                )
        )
                .isInstanceOf(StatusRuntimeException.class)
                .satisfies(e -> assertThat(((StatusRuntimeException) e).getStatus().getCode())
                        .isEqualTo(io.grpc.Status.Code.NOT_FOUND));
    }

    @Test
    void getAvailableCarById_invalidUuid_throwsStatusInvalidArgument() {
        assertThatThrownBy(() ->
                stub.getAvailableCarById(
                        GetAvailableCarByIdRequest.newBuilder().setId("not-a-uuid").build()
                )
        )
                .isInstanceOf(StatusRuntimeException.class)
                .satisfies(e -> assertThat(((StatusRuntimeException) e).getStatus().getCode())
                        .isEqualTo(io.grpc.Status.Code.INVALID_ARGUMENT));
    }
}
