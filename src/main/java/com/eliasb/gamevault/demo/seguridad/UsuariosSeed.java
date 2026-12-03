package com.eliasb.gamevault.demo.seguridad;

import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class UsuariosSeed implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${gamevault.admin.password}")    // lee la contraseña de la configuración
    private String adminPassword;
    @Value("${gamevault.moderador.password}")
    private String moderadorPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.findByUsername("admin").isEmpty()) {            // solo si no existe ya
            Usuario a = new Usuario();
            a.setUsername("admin");
            a.setPassword(passwordEncoder.encode(adminPassword));
            a.setRol(RolUsuario.ADMIN);
            usuarioRepository.save(a);
        }
        if (usuarioRepository.findByUsername("moderador").isEmpty()) {            // solo si no existe ya
            Usuario a = new Usuario();
            a.setUsername("moderador");
            a.setPassword(passwordEncoder.encode(moderadorPassword));
            a.setRol(RolUsuario.MODERADOR);
            usuarioRepository.save(a);
        }
        // se Agregaria otro aca en caso de ser necesario cambiando solo admin por el nuevo. atento al pass.
    }
}
