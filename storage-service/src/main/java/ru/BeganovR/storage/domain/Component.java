package ru.BeganovR.storage.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.BeganovR.storage.domain.converter.ComponentTypeConverter;
import ru.BeganovR.storage.domain.exceptions.DomainValidationException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "components")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Component extends BaseEntity {

    @Convert(converter = ComponentTypeConverter.class)
    @Column(name = "type", nullable = false)
    private ComponentType type;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "component_models", joinColumns = @JoinColumn(name = "component_id"))
    private List<CompatibleModel> compatibleModels = new ArrayList<>();

    private Component(ComponentBuilder builder) {
        this.type = builder.type;
        this.name = builder.name;
        this.price = builder.price;
        this.compatibleModels = new ArrayList<>(builder.compatibleModels);
    }

    public boolean isAvailable(String brand, String model) {
        return compatibleModels.stream()
                .anyMatch(m -> m.getBrand().equals(brand) && m.getModelName().equals(model));
    }

    public static class ComponentBuilder {
        private final ComponentType type;
        private String name;
        private BigDecimal price;
        private final List<CompatibleModel> compatibleModels = new ArrayList<>();

        public ComponentBuilder(ComponentType type) {
            if (type == null) throw new DomainValidationException("Type не может быть null");
            this.type = type;
        }

        public ComponentBuilder name(String name) { this.name = name; return this; }
        public ComponentBuilder price(BigDecimal price) { this.price = price; return this; }

        public ComponentBuilder models(String brand, String... models) {
            for (String model : models) compatibleModels.add(new CompatibleModel(brand, model));
            return this;
        }

        public Component build() {
            if (name == null) throw new DomainValidationException("Отсутствует обязательный узел: name");
            if (price == null) throw new DomainValidationException("Отсутствует обязательный узел: price");
            return new Component(this);
        }
    }
}
