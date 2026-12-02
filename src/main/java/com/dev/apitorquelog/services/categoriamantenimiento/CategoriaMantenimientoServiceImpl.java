package com.dev.apitorquelog.services.categoriamantenimiento;

import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoRequest;
import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoResponse;
import com.dev.apitorquelog.entities.CategoriaMantenimiento;
import com.dev.apitorquelog.exceptions.CategoriaMantenimientoNoEncontradaException;
import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import com.dev.apitorquelog.repositories.CategoriaMantenimientoRepository;
import com.dev.apitorquelog.repositories.ReglaMantenimientoRepository;
import com.dev.apitorquelog.repositories.RegistroServicioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaMantenimientoServiceImpl implements CategoriaMantenimientoService {

    private final CategoriaMantenimientoRepository categoriaRepository;
    private final ReglaMantenimientoRepository reglaRepository;
    private final RegistroServicioRepository registroServicioRepository;

    public CategoriaMantenimientoServiceImpl(
            CategoriaMantenimientoRepository categoriaRepository,
            ReglaMantenimientoRepository reglaRepository,
            RegistroServicioRepository registroServicioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.reglaRepository = reglaRepository;
        this.registroServicioRepository = registroServicioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaMantenimientoResponse> listar() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaMantenimientoResponse obtener(Short id) {
        return aRespuesta(buscarCategoria(id));
    }

    @Override
    @Transactional
    public CategoriaMantenimientoResponse crear(CategoriaMantenimientoRequest solicitud) {
        String nombre = solicitud.nombre().trim();
        if (categoriaRepository.existsByNombre(nombre)) {
            throw categoriaDuplicada(nombre);
        }
        CategoriaMantenimiento categoria = CategoriaMantenimiento.nueva(nombre, solicitud.nombreIcono());
        return aRespuesta(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaMantenimientoResponse actualizar(Short id, CategoriaMantenimientoRequest solicitud) {
        CategoriaMantenimiento categoria = buscarCategoria(id);
        String nombre = solicitud.nombre().trim();
        if (categoriaRepository.existsByNombreAndIdNot(nombre, id)) {
            throw categoriaDuplicada(nombre);
        }
        categoria.setNombre(nombre);
        categoria.setNombreIcono(solicitud.nombreIcono());
        return aRespuesta(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public void eliminar(Short id) {
        CategoriaMantenimiento categoria = buscarCategoria(id);
        if (reglaRepository.existsByCategoria_Id(id) || registroServicioRepository.existsByCategoria_Id(id)) {
            throw new DomainException(
                    "MAINTENANCE_CATEGORY_IN_USE",
                    "No se puede eliminar una categoría que está en uso",
                    "La categoría con ID " + id + " está asociada a reglas o registros de servicio",
                    HttpStatus.CONFLICT);
        }
        categoriaRepository.delete(categoria);
    }

    private CategoriaMantenimiento buscarCategoria(Short id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaMantenimientoNoEncontradaException(id));
    }

    private DomainException categoriaDuplicada(String nombre) {
        return new DomainException(
                "MAINTENANCE_CATEGORY_ALREADY_EXISTS",
                "Ya existe una categoría con ese nombre",
                "El nombre de categoría ya está registrado: " + nombre,
                HttpStatus.CONFLICT);
    }

    private CategoriaMantenimientoResponse aRespuesta(CategoriaMantenimiento categoria) {
        return new CategoriaMantenimientoResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getNombreIcono());
    }
}
