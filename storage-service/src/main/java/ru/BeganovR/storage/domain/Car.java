package ru.BeganovR.storage.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.storage.domain.enums.*;
import ru.BeganovR.storage.domain.exceptions.DomainValidationException;
import ru.BeganovR.storage.domain.exceptions.IncompatibleComponentException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "cars")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Car extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "body", nullable = false)
    private BodyType body;

    @Embedded
    private Engine engine;

    @Enumerated(EnumType.STRING)
    @Column(name = "drive", nullable = false)
    private Drive drive;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private Colors color;

    @Enumerated(EnumType.STRING)
    @Column(name = "transmission_type", nullable = false)
    private TransmissionType transmissionType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "wheels_id")
    private Component wheels;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "transmission_id")
    private Component transmission;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "steering_id")
    private Component steering;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "interior_id")
    private Component interior;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(name = "available_for_test_drive", nullable = false)
    private boolean availableForTestDrive = false;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "car_optional_components",
            joinColumns = @JoinColumn(name = "car_id"),
            inverseJoinColumns = @JoinColumn(name = "component_id")
    )
    @MapKeyColumn(name = "component_type_name")
    private Map<String, Component> optionalComponentsRaw = new HashMap<>();

    private Car(CarBuilder builder) {
        if (builder.id != null) this.setId(builder.id);
        this.status = builder.status;
        this.brand = builder.brand;
        this.model = builder.model;
        this.price = builder.price;
        this.body = builder.body;
        this.engine = builder.engine;
        this.drive = builder.drive;
        this.color = builder.color;
        this.wheels = builder.wheels;
        this.transmissionType = builder.transmissionType;
        this.transmission = builder.transmission;
        this.steering = builder.steering;
        this.interior = builder.interior;
        this.availableForTestDrive = builder.availableForTestDrive;
        this.optionalComponentsRaw = builder.optionalComponents.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue, (a, b) -> b, HashMap::new));
    }

    public Map<ComponentType, Component> getOptionalComponents() {
        return optionalComponentsRaw.entrySet().stream()
                .collect(Collectors.toMap(e -> ComponentType.of(e.getKey()), Map.Entry::getValue));
    }

    private CarBuilder toBuilder() {
        CarBuilder b = new CarBuilder(this.brand, this.model)
                .status(this.status).price(this.price).body(this.body).engine(this.engine)
                .drive(this.drive).color(this.color).wheels(this.wheels)
                .transmissionType(this.transmissionType).transmission(this.transmission)
                .steering(this.steering).interior(this.interior);
        b.id = this.getId();
        b.availableForTestDrive = this.availableForTestDrive;
        b.optionalComponents = new HashMap<>(this.getOptionalComponents());
        return b;
    }

    public void requireAvailable() {
        if (!this.status.equals(Status.AVAILABLE))
            throw new DomainValidationException("Машина недоступна для заказа");
    }

    private void validateComponent(Component component, ComponentType expectedType) {
        if (component.getType() != expectedType)
            throw new DomainValidationException("Ожидался тип " + expectedType + ", а получен " + component.getType());
        if (!component.isAvailable(this.brand, this.model))
            throw new IncompatibleComponentException("Компонент " + component.getName() + " не совместим с " + this.brand + " " + this.model);
    }

    public Car withStatus(Status newStatus) { return this.toBuilder().status(newStatus).build(); }
    public Car withAvailableForTestDrive(boolean available) { return this.toBuilder().availableForTestDrive(available).build(); }

    public Car withWheels(Component c) { validateComponent(c, ComponentType.WHEELS); return toBuilder().wheels(c).price(price.add(c.getPrice().subtract(wheels.getPrice()))).build(); }
    public Car withTransmission(Component c) { validateComponent(c, ComponentType.TRANSMISSION); return toBuilder().transmission(c).price(price.add(c.getPrice().subtract(transmission.getPrice()))).build(); }
    public Car withSteering(Component c) { validateComponent(c, ComponentType.STEERING_WHEEL); return toBuilder().steering(c).price(price.add(c.getPrice().subtract(steering.getPrice()))).build(); }
    public Car withInterior(Component c) { validateComponent(c, ComponentType.INTERIOR); return toBuilder().interior(c).price(price.add(c.getPrice().subtract(interior.getPrice()))).build(); }

    public Car withOptionalComponent(ComponentType type, Component component) {
        validateComponent(component, type);
        CarBuilder b = this.toBuilder();
        b.optionalComponents.put(type, component);
        return b.build();
    }

    public static class CarBuilder {
        private java.util.UUID id;
        private final String brand;
        private final String model;
        private Status status;
        private BigDecimal price;
        private BodyType body;
        private Engine engine;
        private Drive drive;
        private Colors color;
        private TransmissionType transmissionType;
        private Component wheels;
        private Component transmission;
        private Component steering;
        private Component interior;
        private boolean availableForTestDrive = false;
        private Map<ComponentType, Component> optionalComponents = new HashMap<>();
        private static final Set<ComponentType> requiredOptionalTypes = new LinkedHashSet<>();

        public static void requireComponentType(ComponentType type) { requiredOptionalTypes.add(type); }

        public CarBuilder(String brand, String model) {
            if (brand == null) throw new DomainValidationException("Не указан параметр brand");
            if (model == null) throw new DomainValidationException("Не указан параметр model");
            this.brand = brand;
            this.model = model;
        }

        public CarBuilder status(Status s) { this.status = s; return this; }
        public CarBuilder transmissionType(TransmissionType t) { this.transmissionType = t; return this; }
        public CarBuilder price(BigDecimal p) { this.price = p; return this; }
        public CarBuilder body(BodyType b) { this.body = b; return this; }
        public CarBuilder engine(Engine e) { this.engine = e; return this; }
        public CarBuilder drive(Drive d) { this.drive = d; return this; }
        public CarBuilder color(Colors c) { this.color = c; return this; }
        public CarBuilder wheels(Component w) { this.wheels = w; return this; }
        public CarBuilder transmission(Component t) { this.transmission = t; return this; }
        public CarBuilder steering(Component s) { this.steering = s; return this; }
        public CarBuilder interior(Component i) { this.interior = i; return this; }
        public CarBuilder availableForTestDrive(boolean v) { this.availableForTestDrive = v; return this; }
        public CarBuilder optionalComponent(ComponentType type, Component c) { this.optionalComponents.put(type, c); return this; }

        public Car build() {
            if (status == null) throw new DomainValidationException("Отсутствует обязательный узел: status");
            if (transmissionType == null) throw new DomainValidationException("Отсутствует обязательный узел: transmissionType");
            if (price == null) throw new DomainValidationException("Отсутствует обязательный узел: price");
            if (body == null) throw new DomainValidationException("Отсутствует обязательный узел: body");
            if (engine == null) throw new DomainValidationException("Отсутствует обязательный узел: engine");
            if (drive == null) throw new DomainValidationException("Отсутствует обязательный узел: drive");
            if (color == null) throw new DomainValidationException("Отсутствует обязательный узел: color");
            if (wheels == null) throw new DomainValidationException("Отсутствует обязательный узел: wheels");
            if (transmission == null) throw new DomainValidationException("Отсутствует обязательный узел: transmission");
            if (steering == null) throw new DomainValidationException("Отсутствует обязательный узел: steering");
            if (interior == null) throw new DomainValidationException("Отсутствует обязательный узел: interior");
            for (ComponentType t : requiredOptionalTypes) {
                if (!optionalComponents.containsKey(t))
                    throw new DomainValidationException("Отсутствует обязательный компонент: " + t);
            }
            return new Car(this);
        }
    }
}
