package ru.BeganovR.storage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CompatibleModel {

    @Column(name = "brand")
    private String brand;

    @Column(name = "model_name")
    private String modelName;
}
