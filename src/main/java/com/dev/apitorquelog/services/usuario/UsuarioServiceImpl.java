package com.dev.apitorquelog.services.usuario;

import com.dev.apitorquelog.dto.usuario.UsuarioActualizarRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioAltaRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.entities.enums.RolUsuario;
import com.dev.apitorquelog.exceptions.CorreoYaRegistradoException;
import com.dev.apitorquelog.exceptions.UsuarioNoAutorizadoException;
import com.dev.apitorquelog.exceptions.UsuarioNoEncontradoException;
import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import com.dev.apitorquelog.infrastructure.shared.pagination.Especificaciones;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import com.dev.apitorquelog.services.taller.TallerSesion;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final List<RolUsuario> ROLES_ADMINISTRATIVOS = List.of(RolUsuario.ADMIN, RolUsuario.SUPER_ADMIN);
    private static final Set<String> CAMPOS_ORDENABLES = Set.of(
            "id", "nombreCompleto", "correo", "rol", "activo", "creadoEn", "ultimoAccesoEn");

    private final UsuarioRepository usuarioRepository;
    private final TallerSesion tallerSesion;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(
            UsuarioRepository usuarioRepository,
            TallerSesion tallerSesion,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.tallerSesion = tallerSesion;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String subject) {
        Taller taller = autorizarAdministrador(subject);
        return usuarioRepository.findAllByTaller_IdOrderByNombreCompletoAsc(taller.getId()).stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<UsuarioResponse> listarPaginado(PaginacionRequest paginacion, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Specification<Usuario> filtro = Specification.allOf(
                Especificaciones.delTaller(taller.getId()),
                Especificaciones.contieneTexto(paginacion.textoBusqueda(), "nombreCompleto", "correo"));
        Pageable pageable = paginacion.aPageable(CAMPOS_ORDENABLES, Sort.by("nombreCompleto"));
        return Pagina.de(usuarioRepository.findAll(filtro, pageable), this::aRespuesta);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        return aRespuesta(buscarUsuarioPropio(id, taller.getId()));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioAltaRequest solicitud, String subject) {
        Taller taller = autorizarAdministrador(subject);
        validarPermisoAsignarRol(solicitud.rol(), subject);
        String correo = normalizarCorreo(solicitud.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }
        Usuario usuario = Usuario.nuevo(
                taller,
                solicitud.nombreCompleto().trim(),
                correo,
                passwordEncoder.encode(solicitud.contrasena()));
        usuario.setRol(solicitud.rol());
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioActualizarRequest solicitud, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Usuario usuario = buscarUsuarioPropio(id, taller.getId());
        validarPermisoAsignarRol(solicitud.rol(), subject);
        String correo = normalizarCorreo(solicitud.correo());
        if (!correo.equalsIgnoreCase(usuario.getCorreo())
                && usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }
        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setRol(solicitud.rol());
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse desactivar(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Usuario usuario = buscarUsuarioPropio(id, taller.getId());
        if (String.valueOf(usuario.getId()).equals(subject)) {
            throw new DomainException(
                    "USER_SELF_DEACTIVATION",
                    "No puedes desactivar tu propia cuenta",
                    "El usuario " + id + " intentó desactivarse a sí mismo",
                    HttpStatus.CONFLICT);
        }
        usuario.setActivo(false);
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse activar(Long id, String subject) {
        Taller taller = autorizarAdministrador(subject);
        Usuario usuario = buscarUsuarioPropio(id, taller.getId());
        usuario.setActivo(true);
        return aRespuesta(usuarioRepository.save(usuario));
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

    /**
     * Solo un SUPER_ADMIN puede crear o asignar el rol SUPER_ADMIN.
     */
    private void validarPermisoAsignarRol(RolUsuario rolSolicitado, String subject) {
        if (rolSolicitado != RolUsuario.SUPER_ADMIN) {
            return;
        }
        Usuario actor = usuarioRepository.findById(UsuarioSesionUtils.obtenerUsuarioId(subject))
                .orElseThrow(UsuarioSesionUtils::sesionSinUsuario);
        if (actor.getRol() != RolUsuario.SUPER_ADMIN) {
            throw new UsuarioNoAutorizadoException();
        }
    }

    private Usuario buscarUsuarioPropio(Long id, Long tallerId) {
        return usuarioRepository.findByIdAndTaller_Id(id, tallerId)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    private UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getTaller() != null ? usuario.getTaller().getNombreComercial() : null,
                usuario.getRol().getCodigo(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getActivo(),
                usuario.getCreadoEn(),
                usuario.getActualizadoEn());
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
