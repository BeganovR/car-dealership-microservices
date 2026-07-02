package ru.BeganovR.storage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.BeganovR.storage.domain.Component;
import ru.BeganovR.storage.domain.ComponentType;
import ru.BeganovR.storage.domain.CompatibleModel;
import ru.BeganovR.storage.domain.exceptions.EntityNotFoundException;
import ru.BeganovR.storage.dto.ComponentDTO;
import ru.BeganovR.storage.dto.CreateComponentDTO;
import ru.BeganovR.storage.mapper.ComponentMapper;
import ru.BeganovR.storage.repository.ComponentRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final ComponentMapper componentMapper;

    public Component getById(UUID id) {
        return componentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Компонент с id=" + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public List<ComponentDTO> findAll() {
        return componentRepository.findAll().stream().map(componentMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ComponentDTO findByIdDTO(UUID id) {
        return componentMapper.toDTO(getById(id));
    }

    public ComponentDTO create(CreateComponentDTO dto) {
        Component.ComponentBuilder builder = new Component.ComponentBuilder(ComponentType.of(dto.type()))
                .name(dto.name())
                .price(dto.price());
        if (dto.compatibleBrand() != null && dto.compatibleModels() != null) {
            builder.models(dto.compatibleBrand(), dto.compatibleModels().toArray(new String[0]));
        }
        return componentMapper.toDTO(componentRepository.save(builder.build()));
    }

    public void delete(UUID id) {
        Component component = getById(id);
        componentRepository.delete(component);
    }
}
