package com.restaurante.menu.menu.service;

import com.restaurante.menu.config.RabbitMQConfig;
import com.restaurante.menu.menu.dto.PlatoCreateDto;
import com.restaurante.menu.menu.dto.PlatoDetalleDto;
import com.restaurante.menu.menu.dto.PlatoDto;
import com.restaurante.menu.menu.dto.PlatoUpdateDto;
import com.restaurante.menu.menu.entity.Plato;
import com.restaurante.menu.menu.entity.PlatoDetalle;
import com.restaurante.menu.menu.repository.PlatoRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlatoService {

    private final PlatoRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public PlatoService(PlatoRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<PlatoDto> obtenerTodos() {
        return repository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PlatoDto obtenerPorId(Long id) {
        Plato plato = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plato no encontrado con ID: " + id));
        return mapToDto(plato);
    }

    @Transactional
    public PlatoDto guardar(PlatoCreateDto dto) {

        Plato plato = new Plato();
        plato.setNombre(dto.getNombre());
        plato.setDescripcion(dto.getDescripcion());
        plato.setPrecio(dto.getPrecio());
        plato.setEstado("DISPONIBLE");

        if (dto.getDetalles() != null && !dto.getDetalles().isEmpty()) {
            for (PlatoDetalleDto detalleDto : dto.getDetalles()) {
                PlatoDetalle detalle = new PlatoDetalle();
                detalle.setIngrediente(detalleDto.getIngrediente());
                detalle.setCantidad(detalleDto.getCantidad());

                detalle.setPlato(plato);
                plato.getDetalles().add(detalle);
            }
        }

        Plato guardado = repository.save(plato);

        String mensaje = "¡Nuevo plato disponible! " + guardado.getNombre() + " - $" + guardado.getPrecio();
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_MENU,
                "menu.key.nuevo",
                mensaje
        );

        return mapToDto(guardado);
    }

    @Transactional
    public PlatoDto actualizar(Long id, PlatoUpdateDto dto) {
        Plato plato = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plato no encontrado con ID: " + id));

        plato.setNombre(dto.getNombre());
        plato.setDescripcion(dto.getDescripcion());
        plato.setPrecio(dto.getPrecio());
        plato.setEstado(dto.getEstado());

        Plato actualizado = repository.save(plato);
        return mapToDto(actualizado);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar. Plato no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private PlatoDto mapToDto(Plato plato) {
        PlatoDto dto = new PlatoDto();
        dto.setId(plato.getId());
        dto.setNombre(plato.getNombre());
        dto.setDescripcion(plato.getDescripcion());
        dto.setPrecio(plato.getPrecio());
        dto.setEstado(plato.getEstado());

        if (plato.getDetalles() != null) {
            dto.setDetalles(plato.getDetalles().stream()
                    .map(d -> d.getIngrediente() + " (" + d.getCantidad() + ")")
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}