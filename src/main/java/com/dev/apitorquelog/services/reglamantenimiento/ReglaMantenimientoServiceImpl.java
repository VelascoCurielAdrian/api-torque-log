package com.dev.apitorquelog.services.reglamantenimiento;

import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoRequest;
import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoResponse;
import com.dev.apitorquelog.entities.CategoriaMantenimiento;
import com.dev.apitorquelog.entities.ReglaMantenimiento;
import com.dev.apitorquelog.entities.Vehiculo;
import com.dev.apitorquelog.entities.enums.TipoRegla;
import com.dev.apitorquelog.exceptions.CategoriaMantenimientoNoEncontradaException;
import com.dev.apitorquelog.exceptions.ReglaMantenimientoNoEncontradaException;
import com.dev.apitorquelog.exceptions.VehiculoNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.CategoriaMantenimientoRepository;
import com.dev.apitorquelog.repositories.ReglaMantenimientoRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReglaMantenimientoServiceImpl implements ReglaMantenimientoService {

    private final ReglaMantenimientoRepository reglaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final CategoriaMantenimientoRepository categoriaRepository;

    public ReglaMantenimientoServiceImpl(
            ReglaMantenimientoRepository reglaRepository,
            VehiculoRepository vehiculoRepository,
            CategoriaMantenimientoRepository categoriaRepository) {
        this.reglaRepository = reglaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReglaMantenimientoResponse> listar(Long vehiculoId, String subject) {
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        List<ReglaMantenimiento> reglas;
        if (vehiculoId == null) {
            reglas = reglaRepository.findAllByVehiculo_Usuario_IdOrderByIdAsc(usuarioId);
        } else {
            buscarVehiculoPropio(vehiculoId, usuarioId);
            reglas = reglaRepository.findAllByVehiculo_IdAndVehiculo_Usuario_IdOrderByIdAsc(
                    vehiculoId,
                    usuarioId);
        }
        return reglas.stream().map(this::aRespuesta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReglaMantenimientoResponse obtener(Long id, String subject) {
        return aRespuesta(buscarReglaPropia(id, UsuarioSesionUtils.obtenerUsuarioId(subject)));
    }

    @Override
    @Transactional
    public ReglaMantenimientoResponse crear(ReglaMantenimientoRequest solicitud, String subject) {
        validarTipoRegla(solicitud);
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        Vehiculo vehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), usuarioId);
        ReglaMantenimiento regla = ReglaMantenimiento.nueva(vehiculo);
        aplicarCambios(regla, solicitud, vehiculo);
        return aRespuesta(reglaRepository.save(regla));
    }

    @Override
    @Transactional
    public ReglaMantenimientoResponse actualizar(Long id, ReglaMantenimientoRequest solicitud, String subject) {
        validarTipoRegla(solicitud);
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        ReglaMantenimiento regla = buscarReglaPropia(id, usuarioId);
        Vehiculo vehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), usuarioId);
        aplicarCambios(regla, solicitud, vehiculo);
        return aRespuesta(reglaRepository.save(regla));
    }

    @Override
    @Transactional
    public void eliminar(Long id, String subject) {
        reglaRepository.delete(buscarReglaPropia(id, UsuarioSesionUtils.obtenerUsuarioId(subject)));
    }

    private void validarTipoRegla(ReglaMantenimientoRequest solicitud) {
        if (solicitud.tipoRegla() == TipoRegla.RECURRENTE
                && solicitud.intervaloDistancia() == null
                && solicitud.intervaloMeses() == null) {
            throw new DomainException("MAINTENANCE_RULE_INTERVAL_REQUIRED", "Una regla recurrente requiere un intervalo de distancia o meses", "Se debe definir intervaloDistancia, intervaloMeses o ambos");
        }
        if (solicitud.tipoRegla() == TipoRegla.UNICA
                && solicitud.odometroObjetivo() == null
                && solicitud.fechaObjetivo() == null) {
            throw new DomainException("MAINTENANCE_RULE_TARGET_REQUIRED", "Una regla única requiere un objetivo de odómetro o fecha", "Se debe definir odometroObjetivo, fechaObjetivo o ambos");
        }
    }

    private ReglaMantenimiento buscarReglaPropia(Long id, Long usuarioId) {
        return reglaRepository.findByIdAndVehiculo_Usuario_Id(id, usuarioId)
                .orElseThrow(() -> new ReglaMantenimientoNoEncontradaException(id));
    }

    private Vehiculo buscarVehiculoPropio(Long id, Long usuarioId) {
        return vehiculoRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new VehiculoNoEncontradoException(id));
    }

    private CategoriaMantenimiento buscarCategoria(Short id) {
        if (id == null) {
            return null;
        }
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaMantenimientoNoEncontradaException(id));
    }

    private void aplicarCambios(
            ReglaMantenimiento regla,
            ReglaMantenimientoRequest solicitud,
            Vehiculo vehiculo) {
        regla.setVehiculo(vehiculo);
        CategoriaMantenimiento categoria = buscarCategoria(solicitud.categoriaId());
        regla.setCategoria(categoria);
        regla.setNombreTarea(solicitud.nombreTarea().trim());
        regla.setDescripcion(solicitud.descripcion());
        regla.setTipoRegla(solicitud.tipoRegla());
        regla.setIntervaloDistancia(solicitud.intervaloDistancia());
        regla.setIntervaloMeses(solicitud.intervaloMeses());
        regla.setDistanciaAviso(solicitud.distanciaAviso());
        regla.setDiasAviso(solicitud.diasAviso());
        regla.setUltimoServicioOdometro(solicitud.ultimoServicioOdometro());
        regla.setUltimaFechaServicio(solicitud.ultimaFechaServicio());
        regla.setOdometroObjetivo(solicitud.odometroObjetivo());
        regla.setFechaObjetivo(solicitud.fechaObjetivo());
        regla.setPrioridad(solicitud.prioridad());
        regla.setActivo(solicitud.activo());
    }

    private ReglaMantenimientoResponse aRespuesta(ReglaMantenimiento regla) {
        return new ReglaMantenimientoResponse(
                regla.getId(),
                regla.getVehiculo().getId(),
                regla.getCategoria() != null ? regla.getCategoria().getId() : null,
                regla.getNombreTarea(),
                regla.getDescripcion(),
                regla.getTipoRegla(),
                regla.getIntervaloDistancia(),
                regla.getIntervaloMeses(),
                regla.getDistanciaAviso(),
                regla.getDiasAviso(),
                regla.getUltimoServicioOdometro(),
                regla.getUltimaFechaServicio(),
                regla.getOdometroObjetivo(),
                regla.getFechaObjetivo(),
                regla.getPrioridad(),
                regla.getActivo(),
                regla.getCreadoEn(),
                regla.getActualizadoEn());
    }
}
