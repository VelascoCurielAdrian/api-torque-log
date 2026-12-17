package com.dev.apitorquelog.services.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import javax.crypto.SecretKey;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.exceptions.CorreoYaRegistradoException;
import com.dev.apitorquelog.exceptions.CredencialesInvalidasException;
import com.dev.apitorquelog.exceptions.SesionExpiradaException;
import com.dev.apitorquelog.repositories.TallerRepository;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    static final String CLAIM_TIPO = "tipo";
    static final String TIPO_ACCESO = "access";
    static final String TIPO_REFRESCO = "refresh";
    private static final String EMISOR = "api-torque-log";
    private static final String CLAIM_TALLER_ID = "taller_id";

    private final UsuarioRepository usuarioRepository;
    private final TallerRepository tallerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder decodificadorRefresco;
    private final Duration duracionToken;
    private final Duration duracionRefresco;

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            TallerRepository tallerRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            SecretKey jwtSecretKey,
            @Value("${jwt.access-token-ttl}") Duration duracionToken,
            @Value("${jwt.refresh-token-ttl}") Duration duracionRefresco) {
        if (duracionToken.isZero() || duracionToken.isNegative()) {
            throw new IllegalArgumentException("La duración del token debe ser positiva");
        }
        if (duracionRefresco.isZero() || duracionRefresco.isNegative()) {
            throw new IllegalArgumentException("La duración del refresh token debe ser positiva");
        }
        this.usuarioRepository = usuarioRepository;
        this.tallerRepository = tallerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.decodificadorRefresco = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        this.duracionToken = duracionToken;
        this.duracionRefresco = duracionRefresco;
    }

    @Override
    @Transactional
    public ResultadoAutenticacion registrar(UsuarioCrearRequest solicitud) {
        String correo = normalizarCorreo(solicitud.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }

        Taller taller = tallerRepository.save(Taller.nuevo(solicitud.nombreTaller().trim()));
        Usuario usuario = Usuario.nuevo(
                taller,
                solicitud.nombreCompleto().trim(),
                correo,
                passwordEncoder.encode(solicitud.contrasena()));
        return emitirSesion(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoAutenticacion iniciarSesion(InicioSesionRequest solicitud) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(normalizarCorreo(solicitud.correo()))
                .filter(cuenta -> Boolean.TRUE.equals(cuenta.getActivo()))
                .filter(cuenta -> passwordEncoder.matches(solicitud.contrasena(), cuenta.getHashContrasena()))
                .orElseThrow(CredencialesInvalidasException::new);
        return emitirSesion(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoAutenticacion refrescar(String tokenRefresco) {
        Jwt jwt = decodificarRefresco(tokenRefresco);
        return emitirSesion(buscarUsuarioActivo(jwt.getSubject()));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuarioSesion(String usuarioId) {
        return aRespuestaUsuario(buscarUsuarioActivo(usuarioId));
    }

    private Jwt decodificarRefresco(String tokenRefresco) {
        if (tokenRefresco == null || tokenRefresco.isBlank()) {
            throw new SesionExpiradaException();
        }
        try {
            Jwt jwt = decodificadorRefresco.decode(tokenRefresco);
            if (!TIPO_REFRESCO.equals(jwt.getClaimAsString(CLAIM_TIPO))) {
                throw new SesionExpiradaException();
            }
            return jwt;
        } catch (JwtException exception) {
            throw new SesionExpiradaException();
        }
    }

    private Usuario buscarUsuarioActivo(String usuarioId) {
        Long id;
        try {
            id = Long.valueOf(usuarioId);
        } catch (NumberFormatException exception) {
            throw new SesionExpiradaException();
        }
        return usuarioRepository.findById(id)
                .filter(usuario -> Boolean.TRUE.equals(usuario.getActivo()))
                .orElseThrow(SesionExpiradaException::new);
    }

    private ResultadoAutenticacion emitirSesion(Usuario usuario) {
        Instant ahora = Instant.now();
        String tokenAcceso = firmar(usuario, ahora, duracionToken, TIPO_ACCESO);
        String tokenRefresco = firmar(usuario, ahora, duracionRefresco, TIPO_REFRESCO);
        AuthResponse respuesta = new AuthResponse(
                "Bearer",
                tokenAcceso,
                duracionToken.toSeconds(),
                aRespuestaUsuario(usuario));
        return new ResultadoAutenticacion(respuesta, tokenRefresco);
    }

    private String firmar(Usuario usuario, Instant ahora, Duration vigencia, String tipo) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .subject(usuario.getId().toString())
                .id(UUID.randomUUID().toString())
                .claim("correo", usuario.getCorreo())
                .claim(CLAIM_TIPO, tipo);
        if (usuario.getTaller() != null) {
            claims.claim(CLAIM_TALLER_ID, usuario.getTaller().getId());
        }
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims.build())).getTokenValue();
    }

    private UsuarioResponse aRespuestaUsuario(Usuario usuario) {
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
