package com.dev.apitorquelog.services.lecturaodometro;

import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroRequest;
import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroResponse;
import com.dev.apitorquelog.entities.LecturaOdometro;
import com.dev.apitorquelog.entities.Vehiculo;
import com.dev.apitorquelog.exceptions.LecturaOdometroNoEncontradaException;
import com.dev.apitorquelog.exceptions.VehiculoNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.LecturaOdometroRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LecturaOdometroServiceImpl implements LecturaOdometroService {

    private final LecturaOdometroRepository lecturaRepository;
    private final VehiculoRepository vehiculoRepository;

    public LecturaOdometroServiceImpl(
            LecturaOdometroRepository lecturaRepository,
            VehiculoRepository vehiculoRepository) {
        this.lecturaRepository = lecturaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LecturaOdometroResponse> listar(Long vehiculoId, String subject) {
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        List<LecturaOdometro> lecturas;
        if (vehiculoId == null) {
            lecturas = lecturaRepository.findAllByVehiculo_Usuario_IdOrderByRegistradaElDescIdDesc(usuarioId);
        } else {
            buscarVehiculoPropio(vehiculoId, usuarioId);
            lecturas = lecturaRepository.findAllByVehiculo_IdAndVehiculo_Usuario_IdOrderByRegistradaElDescIdDesc(
                    vehiculoId,
                    usuarioId);
        }
        return lecturas.stream().map(this::aRespuesta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LecturaOdometroResponse obtener(Long id, String subject) {
        return aRespuesta(buscarLecturaPropia(id, UsuarioSesionUtils.obtenerUsuarioId(subject)));
    }

    @Override
    @Transactional
    public LecturaOdometroResponse crear(LecturaOdometroRequest solicitud, String subject) {
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        Vehiculo vehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), usuarioId);
        LecturaOdometro lectura = LecturaOdometro.nueva(
                vehiculo,
                solicitud.lectura(),
                fechaRegistrada(solicitud.registradaEl()),
                solicitud.notas());
        LecturaOdometro guardada = lecturaRepository.save(lectura);
        sincronizarOdometro(vehiculo);
        return aRespuesta(guardada);
    }

    @Override
    @Transactional
    public LecturaOdometroResponse actualizar(Long id, LecturaOdometroRequest solicitud, String subject) {
        Long usuarioId = UsuarioSesionUtils.obtenerUsuarioId(subject);
        LecturaOdometro lectura = buscarLecturaPropia(id, usuarioId);
        Vehiculo vehiculoAnterior = lectura.getVehiculo();
        Vehiculo nuevoVehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), usuarioId);

        lectura.setVehiculo(nuevoVehiculo);
        lectura.setLectura(solicitud.lectura());
        lectura.setRegistradaEl(fechaRegistrada(solicitud.registradaEl()));
        lectura.setNotas(solicitud.notas());
        LecturaOdometro actualizada = lecturaRepository.save(lectura);

        sincronizarOdometro(vehiculoAnterior);
        if (!vehiculoAnterior.getId().equals(nuevoVehiculo.getId())) {
            sincronizarOdometro(nuevoVehiculo);
        }
        return aRespuesta(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id, String subject) {
        LecturaOdometro lectura = buscarLecturaPropia(id, UsuarioSesionUtils.obtenerUsuarioId(subject));
        Vehiculo vehiculo = lectura.getVehiculo();
        lecturaRepository.delete(lectura);
        sincronizarOdometro(vehiculo);
    }

    private LecturaOdometro buscarLecturaPropia(Long id, Long usuarioId) {
        return lecturaRepository.findByIdAndVehiculo_Usuario_Id(id, usuarioId)
                .orElseThrow(() -> new LecturaOdometroNoEncontradaException(id));
    }

    private Vehiculo buscarVehiculoPropio(Long id, Long usuarioId) {
        return vehiculoRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new VehiculoNoEncontradoException(id));
    }

    private void sincronizarOdometro(Vehiculo vehiculo) {
        lecturaRepository.findFirstByVehiculo_IdOrderByRegistradaElDescIdDesc(vehiculo.getId())
                .ifPresent(lectura -> {
                    vehiculo.setOdometroActual(lectura.getLectura());
                    vehiculoRepository.save(vehiculo);
                });
    }

    private LocalDate fechaRegistrada(LocalDate fecha) {
        return fecha != null ? fecha : LocalDate.now(ZoneId.systemDefault());
    }

    private LecturaOdometroResponse aRespuesta(LecturaOdometro lectura) {
        return new LecturaOdometroResponse(
                lectura.getId(),
                lectura.getVehiculo().getId(),
                lectura.getLectura(),
                lectura.getRegistradaEl(),
                lectura.getNotas(),
                lectura.getCreadoEn());
    }
}
