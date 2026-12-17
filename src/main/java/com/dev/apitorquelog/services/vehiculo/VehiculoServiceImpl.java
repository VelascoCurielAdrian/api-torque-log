package com.dev.apitorquelog.services.vehiculo;

import com.dev.apitorquelog.dto.vehiculo.VehiculoRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoResponse;
import com.dev.apitorquelog.entities.Cliente;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Vehiculo;
import com.dev.apitorquelog.exceptions.ClienteNoEncontradoException;
import com.dev.apitorquelog.exceptions.VehiculoNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.pagination.Especificaciones;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.repositories.ClienteRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import com.dev.apitorquelog.services.taller.TallerSesion;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehiculoServiceImpl implements VehiculoService {

    private static final Set<String> CAMPOS_ORDENABLES = Set.of(
            "id", "marca", "modelo", "anio", "placa", "numeroEconomico", "activo", "creadoEn");

    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;
    private final TallerSesion tallerSesion;

    public VehiculoServiceImpl(
            VehiculoRepository vehiculoRepository,
            ClienteRepository clienteRepository,
            TallerSesion tallerSesion) {
        this.vehiculoRepository = vehiculoRepository;
        this.clienteRepository = clienteRepository;
        this.tallerSesion = tallerSesion;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar(String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        return vehiculoRepository.findAllByTaller_IdOrderByIdAsc(taller.getId()).stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<VehiculoResponse> listarPaginado(PaginacionRequest paginacion, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Specification<Vehiculo> filtro = Specification.allOf(
                Especificaciones.delTaller(taller.getId()),
                Especificaciones.contieneTexto(
                        paginacion.textoBusqueda(),
                        "marca", "modelo", "placa", "vin", "numeroEconomico"));
        Pageable pageable = paginacion.aPageable(CAMPOS_ORDENABLES, Sort.by("id"));
        return Pagina.de(vehiculoRepository.findAll(filtro, pageable), this::aRespuesta);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoResponse obtener(Long id, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        return aRespuesta(buscarVehiculoPropio(id, taller.getId()));
    }

    @Override
    @Transactional
    public VehiculoResponse crear(VehiculoRequest solicitud, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Cliente cliente = buscarClientePropio(solicitud.clienteId(), taller.getId());
        Vehiculo vehiculo = Vehiculo.nuevo(taller, cliente);
        aplicarCambios(vehiculo, solicitud, cliente);
        return aRespuesta(vehiculoRepository.save(vehiculo));
    }

    @Override
    @Transactional
    public VehiculoResponse actualizar(Long id, VehiculoRequest solicitud, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Vehiculo vehiculo = buscarVehiculoPropio(id, taller.getId());
        Cliente cliente = buscarClientePropio(solicitud.clienteId(), taller.getId());
        aplicarCambios(vehiculo, solicitud, cliente);
        return aRespuesta(vehiculoRepository.save(vehiculo));
    }

    @Override
    @Transactional
    public void eliminar(Long id, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        vehiculoRepository.delete(buscarVehiculoPropio(id, taller.getId()));
    }

    private Vehiculo buscarVehiculoPropio(Long id, Long tallerId) {
        return vehiculoRepository.findByIdAndTaller_Id(id, tallerId)
                .orElseThrow(() -> new VehiculoNoEncontradoException(id));
    }

    private Cliente buscarClientePropio(Long clienteId, Long tallerId) {
        return clienteRepository.findByIdAndTaller_Id(clienteId, tallerId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
    }

    private void aplicarCambios(Vehiculo vehiculo, VehiculoRequest solicitud, Cliente cliente) {
        vehiculo.setCliente(cliente);
        vehiculo.setNumeroEconomico(solicitud.numeroEconomico());
        vehiculo.setMarca(solicitud.marca().trim());
        vehiculo.setModelo(solicitud.modelo().trim());
        vehiculo.setAnio(solicitud.anio());
        vehiculo.setColor(solicitud.color());
        vehiculo.setTipoCombustible(solicitud.tipoCombustible());
        vehiculo.setEspecificacionMotor(solicitud.especificacionMotor());
        vehiculo.setTransmision(solicitud.transmision());
        vehiculo.setTraccion(solicitud.traccion());
        vehiculo.setVin(solicitud.vin());
        vehiculo.setPlaca(solicitud.placa());
        vehiculo.setUnidadOdometro(solicitud.unidadOdometro());
        vehiculo.setOdometroActual(solicitud.odometroActual());
        vehiculo.setNotasGenerales(solicitud.notasGenerales());
        vehiculo.setActivo(solicitud.activo());
    }

    private VehiculoResponse aRespuesta(Vehiculo vehiculo) {
        return new VehiculoResponse(
                vehiculo.getId(),
                vehiculo.getTaller().getId(),
                vehiculo.getCliente().getId(),
                vehiculo.getNumeroEconomico(),
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getColor(),
                vehiculo.getTipoCombustible(),
                vehiculo.getEspecificacionMotor(),
                vehiculo.getTransmision(),
                vehiculo.getTraccion(),
                vehiculo.getVin(),
                vehiculo.getPlaca(),
                vehiculo.getUnidadOdometro(),
                vehiculo.getOdometroActual(),
                vehiculo.getNotasGenerales(),
                vehiculo.getActivo(),
                vehiculo.getCreadoEn(),
                vehiculo.getActualizadoEn());
    }
}
