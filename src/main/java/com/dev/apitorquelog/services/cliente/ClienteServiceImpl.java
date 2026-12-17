package com.dev.apitorquelog.services.cliente;

import com.dev.apitorquelog.dto.cliente.ClienteRequest;
import com.dev.apitorquelog.dto.cliente.ClienteResponse;
import com.dev.apitorquelog.entities.Cliente;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.exceptions.ClienteNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteServiceImpl implements ClienteService {

    private static final Set<String> CAMPOS_ORDENABLES = Set.of(
            "id", "nombreCompleto", "nombreEmpresa", "correo", "telefonoPrincipal", "activo", "creadoEn");

    private final ClienteRepository clienteRepository;
    private final VehiculoRepository vehiculoRepository;
    private final TallerSesion tallerSesion;

    public ClienteServiceImpl(
            ClienteRepository clienteRepository,
            VehiculoRepository vehiculoRepository,
            TallerSesion tallerSesion) {
        this.clienteRepository = clienteRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.tallerSesion = tallerSesion;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        return clienteRepository.findAllByTaller_IdOrderByNombreCompletoAsc(taller.getId()).stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<ClienteResponse> listarPaginado(PaginacionRequest paginacion, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Specification<Cliente> filtro = Specification.allOf(
                Especificaciones.delTaller(taller.getId()),
                Especificaciones.contieneTexto(
                        paginacion.textoBusqueda(),
                        "nombreCompleto", "nombreEmpresa", "correo", "telefonoPrincipal", "identificacionFiscal"));
        Pageable pageable = paginacion.aPageable(CAMPOS_ORDENABLES, Sort.by("nombreCompleto"));
        return Pagina.de(clienteRepository.findAll(filtro, pageable), this::aRespuesta);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        return aRespuesta(buscarClientePropio(id, taller.getId()));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest solicitud, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Cliente cliente = Cliente.nuevo(taller);
        aplicarCambios(cliente, solicitud);
        return aRespuesta(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest solicitud, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Cliente cliente = buscarClientePropio(id, taller.getId());
        aplicarCambios(cliente, solicitud);
        return aRespuesta(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public void eliminar(Long id, String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Cliente cliente = buscarClientePropio(id, taller.getId());
        if (vehiculoRepository.existsByCliente_Id(id)) {
            throw new DomainException(
                    "CLIENT_IN_USE",
                    "No se puede eliminar un cliente que tiene vehículos registrados",
                    "El cliente con ID " + id + " está asociado a uno o más vehículos",
                    HttpStatus.CONFLICT);
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscarClientePropio(Long id, Long tallerId) {
        return clienteRepository.findByIdAndTaller_Id(id, tallerId)
                .orElseThrow(() -> new ClienteNoEncontradoException(id));
    }

    private void aplicarCambios(Cliente cliente, ClienteRequest solicitud) {
        cliente.setTipoCliente(solicitud.tipoCliente());
        cliente.setNombreCompleto(solicitud.nombreCompleto().trim());
        cliente.setNombreEmpresa(solicitud.nombreEmpresa());
        cliente.setIdentificacionFiscal(solicitud.identificacionFiscal());
        cliente.setTelefonoPrincipal(solicitud.telefonoPrincipal().trim());
        cliente.setTelefonoSecundario(solicitud.telefonoSecundario());
        cliente.setCorreo(solicitud.correo());
        cliente.setDireccion(solicitud.direccion());
        cliente.setNotas(solicitud.notas());
        cliente.setActivo(solicitud.activo());
    }

    private ClienteResponse aRespuesta(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getTaller().getId(),
                cliente.getTipoCliente(),
                cliente.getNombreCompleto(),
                cliente.getNombreEmpresa(),
                cliente.getIdentificacionFiscal(),
                cliente.getTelefonoPrincipal(),
                cliente.getTelefonoSecundario(),
                cliente.getCorreo(),
                cliente.getDireccion(),
                cliente.getNotas(),
                cliente.getActivo(),
                cliente.getCreadoEn(),
                cliente.getActualizadoEn());
    }
}
