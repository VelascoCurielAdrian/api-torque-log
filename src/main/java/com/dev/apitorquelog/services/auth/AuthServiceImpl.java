package com.dev.apitorquelog.services.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.exceptions.CorreoYaRegistradoException;
import com.dev.apitorquelog.exceptions.CredencialesInvalidasException;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final Duration duracionToken;

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${jwt.access-token-ttl}") Duration duracionToken) {
        if (duracionToken.isZero() || duracionToken.isNegative()) {
            throw new IllegalArgumentException("La duración del token debe ser positiva");
        }
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.duracionToken = duracionToken;
    }

    @Override
    @Transactional
    public AuthResponse registrar(UsuarioCrearRequest solicitud) {
        String correo = normalizarCorreo(solicitud.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoYaRegistradoException();
        }

        Usuario usuario = Usuario.nuevo(
                solicitud.nombreCompleto().trim(),
                correo,
                passwordEncoder.encode(solicitud.contrasena()));
        return crearRespuesta(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse iniciarSesion(InicioSesionRequest solicitud) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(normalizarCorreo(solicitud.correo()))
                .filter(cuenta -> passwordEncoder.matches(solicitud.contrasena(), cuenta.getHashContrasena()))
                .orElseThrow(CredencialesInvalidasException::new);
        return crearRespuesta(usuario);
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("api-torque-log")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracionToken))
                .subject(usuario.getId().toString())
                .id(UUID.randomUUID().toString())
                .claim("correo", usuario.getCorreo())
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims)).getTokenValue();

        UsuarioResponse usuarioResponse = new UsuarioResponse(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getCreadoEn(),
                usuario.getActualizadoEn());
        return new AuthResponse("Bearer", token, duracionToken.toSeconds(), usuarioResponse);
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
