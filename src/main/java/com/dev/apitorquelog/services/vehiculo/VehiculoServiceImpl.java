package com.dev.apitorquelog.services.vehiculo;

import com.dev.apitorquelog.dto.vehiculo.VehiculoRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoResponse;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.entities.Vehiculo;
import com.dev.apitorquelog.exceptions.VehiculoNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehiculoServiceImpl implements VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final UsuarioRepository usuarioRepository;

    public VehiculoServiceImpl(VehiculoRepository vehiculoRepository, UsuarioRepository usuarioRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar(String subject) {
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        return vehiculoRepository.findAllByUsuario_IdOrderByIdAsc(usuarioId).stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoResponse obtener(Long id, String subject) {
        return aRespuesta(buscarVehiculoPropio(id, UsuarioSesionUtils.obtenerUsuarioId(subject)));
    }

    @Override
    @Transactional
    public VehiculoResponse crear(VehiculoRequest solicitud, String subject) {
        Usuario usuario = usuarioRepository.findById(UsuarioSesionUtils.obtenerUsuarioId(subject))
                .orElseThrow(UsuarioSesionUtils::sesionSinUsuario);
        Vehiculo vehiculo = Vehiculo.nuevo(usuario);
        aplicarCambios(vehiculo, solicitud);
        return aRespuesta(vehiculoRepository.save(vehiculo));
    }

    @Override
    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest solicitud, String subject) {
        Vehiculo vehiculo = buscarVehiculoPropio(id, UsuarioSesionUtils.obtenerUsuarioId(subject));
        aplicarCambios(vehiculo, solicitud);
        return aRespuesta(vehiculoRepository.save(vehiculo));
    }

    @Override
    @Transactional
    public void eliminar(Long id, String subject) {
        vehiculoRepository.delete(buscarVehiculoPropio(id, UsuarioSesionUtils.obtenerUsuarioId(subject)));
    }

    private Vehiculo buscarVehiculoPropio(Long id, Long usuarioId) {
        return vehiculoRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new VehiculoNoEncontradoException(id));
    }

    private void aplicarCambios(Vehiculo vehiculo, VehiculoRequest solicitud) {
        vehiculo.setAlias(solicitud.alias());
        vehiculo.setMarca(solicitud.marca());
        vehiculo.setModelo(solicitud.modelo());
        vehiculo.setAnio(solicitud.anio());
        vehiculo.setEspecificacionMotor(solicitud.especificacionMotor());
        vehiculo.setTransmision(solicitud.transmision());
        vehiculo.setVin(solicitud.vin());
        vehiculo.setPlaca(solicitud.placa());
        vehiculo.setUnidadOdometro(solicitud.unidadOdometro());
        vehiculo.setOdometroActual(solicitud.odometroActual());
        vehiculo.setActivo(solicitud.activo());
    }

    private VehiculoResponse aRespuesta(Vehiculo vehiculo) {
        return new VehiculoResponse(
                vehiculo.getId(),
                vehiculo.getUsuario().getId(),
                vehiculo.getAlias(),
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getEspecificacionMotor(),
                vehiculo.getTransmision(),
                vehiculo.getVin(),
                vehiculo.getPlaca(),
                vehiculo.getUnidadOdometro(),
                vehiculo.getOdometroActual(),
                vehiculo.getActivo(),
                vehiculo.getCreadoEn(),
                vehiculo.getActualizadoEn());
    }
}
