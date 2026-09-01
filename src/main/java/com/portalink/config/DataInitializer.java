package com.portalink.config;

import com.portalink.horario.Horario;
import com.portalink.horario.HorarioRepository;
import com.portalink.psicologo.Psicologo;
import com.portalink.psicologo.PsicologoRepository;
import com.portalink.usuario.Rol;
import com.portalink.usuario.Usuario;
import com.portalink.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Crea, si no existen, el usuario del psicologo y sus horarios de atencion
 * (lunes a viernes, 7:00 a 15:00). Asi la plataforma queda lista para usarse
 * sin tener que insertar datos a mano.
 *
 * <p>El codigo y la contrasena del psicologo se pueden cambiar con las variables
 * PSICOLOGO_CODIGO y PSICOLOGO_PASSWORD (util al desplegar).</p>
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner cargarDatosIniciales(UsuarioRepository usuarios,
                                           PsicologoRepository psicologos,
                                           HorarioRepository horarios,
                                           PasswordEncoder passwordEncoder,
                                           @Value("${portalink.seed.psicologo-codigo:PSICO-001}") String codigoPsicologo,
                                           @Value("${portalink.seed.psicologo-password:Psico2026}") String clavePsicologo,
                                           @Value("${portalink.seed.admin-codigo:ADMIN-001}") String codigoAdmin,
                                           @Value("${portalink.seed.admin-password:Admin2026}") String claveAdmin) {
        return args -> {
            if (usuarios.findByCodigo(codigoAdmin).isEmpty()) {
                usuarios.save(new Usuario(codigoAdmin, passwordEncoder.encode(claveAdmin), Rol.ADMIN));
                log.info("Creando cuenta de administrador con codigo {}", codigoAdmin);
            }

            Usuario cuenta = usuarios.findByCodigo(codigoPsicologo).orElseGet(() -> {
                Usuario nueva = new Usuario(
                        codigoPsicologo,
                        passwordEncoder.encode(clavePsicologo),
                        Rol.PSICOLOGO);
                log.info("Creando cuenta del psicologo con codigo {}", codigoPsicologo);
                return usuarios.save(nueva);
            });

            Psicologo psico = psicologos.findByUsuarioCodigo(codigoPsicologo).orElseGet(() -> {
                Psicologo nuevo = new Psicologo(cuenta, "Orientador(a) Escolar INEM Jose Felix de Restrepo");
                return psicologos.save(nuevo);
            });

            if (horarios.findByPsicologoIdOrderByDiaSemanaAsc(psico.getId()).isEmpty()) {
                LocalTime inicio = LocalTime.of(7, 0);
                LocalTime fin = LocalTime.of(15, 0);
                for (DayOfWeek dia : new DayOfWeek[]{
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
                    horarios.save(new Horario(psico, dia, inicio, fin));
                }
                log.info("Horarios del psicologo creados: lunes a viernes 07:00-15:00");
            }
        };
    }
}
