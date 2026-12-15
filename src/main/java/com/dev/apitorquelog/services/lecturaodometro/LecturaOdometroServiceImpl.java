package com.dev.apitorquelog.services.lecturaodometro;

import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroRequest;
import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroResponse;
import com.dev.apitorquelog.entities.LecturaOdometro;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Vehiculo;
import com.dev.apitorquelog.exceptions.LecturaOdometroNoEncontradaException;
import com.dev.apitorquelog.exceptions.VehiculoNoEncontradoException;
import com.dev.apitorquelog.repositories.LecturaOdometroRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import com.dev.apitorquelog.services.taller.TallerSesion;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LecturaOdometroServiceImpl implements LecturaOdometroService {

    private final LecturaOdometroRepository lecturaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final TallerSesion tallerSesion;

    public LecturaOdometroServiceImpl(
            LecturaOdometroRepository lecturaRepository,
            VehiculoRepository vehiculoRepository,
            TallerSesion tallerSesion) {
        this.lecturaRepository = lecturaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.tallerSesion = tallerSesion;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LecturaOdometroResponse> listar(Long vehiculoId, String subject) {
        Long tallerId = tallerSesion.obtenerTaller(subject).getId();
        List<LecturaOdometro> lecturas;
        if (vehiculoId == null) {
            lecturas = lecturaRepository.findAllByVehiculo_Taller_IdOrderByRegistradaElDescIdDesc(tallerId);
        } else {
            buscarVehiculoPropio(vehiculoId, tallerId);
            lecturas = lecturaRepository.findAllByVehiculo_IdAndVehiculo_Taller_IdOrderByRegistradaElDescIdDesc(
                    vehiculoId,
                    tallerId);
        }
        return lecturas.stream().map(this::aRespuesta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LecturaOdometroResponse obtener(Long id, String subject) {
        Long tallerId = tallerSesion.obtenerTaller(subject).getId();
        return aRespuesta(buscarLecturaPropia(id, tallerId));
    }

    @Override
    @Transactional
    public LecturaOdometroResponse crear(LecturaOdometroRequest solicitud, String subject) {
        Long tallerId = tallerSesion.obtenerTaller(subject).getId();
        Vehiculo vehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), tallerId);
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
        Long tallerId = tallerSesion.obtenerTaller(subject).getId();
        LecturaOdometro lectura = buscarLecturaPropia(id, tallerId);
        Vehiculo vehiculoAnterior = lectura.getVehiculo();
        Vehiculo nuevoVehiculo = buscarVehiculoPropio(solicitud.vehiculoId(), tallerId);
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
        Long tallerId = tallerSesion.obtenerTaller(subject).getId();
        LecturaOdometro lectura = buscarLecturaPropia(id, tallerId);
        Vehiculo vehiculo = lectura.getVehiculo();
        lecturaRepository.delete(lectura);
        sincronizarOdometro(vehiculo);
    }

    private LecturaOdometro buscarLecturaPropia(Long id, Long tallerId) {
        return lecturaRepository.findByIdAndVehiculo_Taller_Id(id, tallerId)
                .orElseThrow(() -> new LecturaOdometroNoEncontradaException(id));
    }

    private Vehiculo buscarVehiculoPropio(Long id, Long tallerId) {
        return vehiculoRepository.findByIdAndTaller_Id(id, tallerId)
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
