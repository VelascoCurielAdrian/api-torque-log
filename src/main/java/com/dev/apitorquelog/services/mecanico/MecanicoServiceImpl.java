package com.dev.apitorquelog.services.mecanico;

import com.dev.apitorquelog.dto.mecanico.MecanicoRequest;
import com.dev.apitorquelog.dto.mecanico.MecanicoResponse;
import com.dev.apitorquelog.entities.Mecanico;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.entities.enums.RolUsuario;
import com.dev.apitorquelog.exceptions.MecanicoNoEncontradoException;
import com.dev.apitorquelog.exceptions.UsuarioNoAutorizadoException;
import com.dev.apitorquelog.infrastructure.shared.pagination.Especificaciones;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.MecanicoRepository;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import com.dev.apitorquelog.services.taller.TallerSesion;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MecanicoServiceImpl implements MecanicoService {

    private static final List<RolUsuario> ROLES_ADMINISTRATIVOS = List.of(RolUsuario.ADMIN, RolUsuario.SUPER_ADMIN);
    private static final Set<String> CAMPOS_ORDENABLES = Set.of(
            "id", "nombreCompleto", "especialidad", "telefono", "activo", "creadoEn");

    private final MecanicoRepository mecanicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TallerSesion tallerSesion;

    public MecanicoServiceImpl(
            MecanicoRepository mecanicoRepository,
            UsuarioRepository usuarioRepository,
            TallerSesion tallerSesion) {
        this.mecanicoRepository = mecanicoRepository;
        this.usuarioRepository = usuarioRepository;
        this.tallerSesion = tallerSesion;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MecanicoResponse> listar(String subject) {
        Taller taller = autorizarAdministrador(subject);
        return mecanicoRepository.findAllByTaller_IdOrderByNombreCompletoAsc(taller.getId()).stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<MecanicoResponse> listarPaginado(PaginacionRequest paginacion, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Specification<Mecanico> filtro = Specification.allOf(
                Especificaciones.delTaller(taller.getId()),
                Especificaciones.contieneTexto(
                        paginacion.textoBusqueda(), "nombreCompleto", "especialidad", "telefono"));
        Pageable pageable = paginacion.aPageable(CAMPOS_ORDENABLES, Sort.by("nombreCompleto"));
        return Pagina.de(mecanicoRepository.findAll(filtro, pageable), this::aRespuesta);
    }

    @Override
    @Transactional(readOnly = true)
    public MecanicoResponse obtener(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        return aRespuesta(buscarMecanicoPropio(id, taller.getId()));
    }

    @Override
    @Transactional
    public MecanicoResponse crear(MecanicoRequest solicitud, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Mecanico mecanico = Mecanico.nuevo(taller);
        aplicarCambios(mecanico, solicitud);
        return aRespuesta(mecanicoRepository.save(mecanico));
    }

    @Override
    @Transactional
    public MecanicoResponse actualizar(Long id, MecanicoRequest solicitud, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Mecanico mecanico = buscarMecanicoPropio(id, taller.getId());
        aplicarCambios(mecanico, solicitud);
        return aRespuesta(mecanicoRepository.save(mecanico));
    }

    @Override
    @Transactional
    public MecanicoResponse desactivar(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Mecanico mecanico = buscarMecanicoPropio(id, taller.getId());
        mecanico.setActivo(false);
        return aRespuesta(mecanicoRepository.save(mecanico));
    }

    @Override
    @Transactional
    public MecanicoResponse activar(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Mecanico mecanico = buscarMecanicoPropio(id, taller.getId());
        mecanico.setActivo(true);
        return aRespuesta(mecanicoRepository.save(mecanico));
    }

    /**
     * Verifica contra la base de datos que el actor esté activo y tenga un rol administrativo.
     * No confía en el rol del token, así un cambio de rol surte efecto de inmediato.
     */
    private Taller autorizarAdministrador(String subject) {
        Taller taller = tallerSesion.obtenerTaller(subject);
        Usuario actor = usuarioRepository.findById(UsuarioSesionUtils.obtenerUsuarioId(subject))
                .orElseThrow(UsuarioSesionUtils::sesionSinUsuario);
        if (!ROLES_ADMINISTRATIVOS.contains(actor.getRol())) {
            throw new UsuarioNoAutorizadoException();
        }
        return taller;
    }

    private Mecanico buscarMecanicoPropio(Long id, Long tallerId) {
        return mecanicoRepository.findByIdAndTaller_Id(id, tallerId)
                .orElseThrow(() -> new MecanicoNoEncontradoException(id));
    }

    private void aplicarCambios(Mecanico mecanico, MecanicoRequest solicitud) {
        mecanico.setNombreCompleto(solicitud.nombreCompleto().trim());
        mecanico.setEspecialidad(solicitud.especialidad());
        mecanico.setTelefono(solicitud.telefono());
        mecanico.setActivo(solicitud.activo());
    }

    private MecanicoResponse aRespuesta(Mecanico mecanico) {
        return new MecanicoResponse(
                mecanico.getId(),
                mecanico.getTaller().getId(),
                mecanico.getNombreCompleto(),
                mecanico.getEspecialidad(),
                mecanico.getTelefono(),
                mecanico.getActivo(),
                mecanico.getCreadoEn(),
                mecanico.getActualizadoEn());
    }
}
