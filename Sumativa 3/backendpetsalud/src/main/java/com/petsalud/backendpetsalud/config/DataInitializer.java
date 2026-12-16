package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Semillero inicial para pruebas locales, Swagger UI y validacion docente:
 * - cliente@petsalud.cl     / Cliente123! (CLIENTE)
 * - veterinario@petsalud.cl / Vet123!     (VETERINARIO)
 * - admin@petsalud.cl       / Admin123!   (ADMIN)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Autowired
    private RecompensaRepository recompensaRepository;

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Usuario cliente = usuarioRepository.save(Usuario.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .email("cliente@petsalud.cl")
                .password(passwordEncoder.encode("Cliente123!"))
                .telefono("+56911223344")
                .direccion("Av. Providencia 1234, Santiago")
                .rol(Rol.CLIENTE)
                .build());

        Usuario veterinario = usuarioRepository.save(Usuario.builder()
                .nombre("Camila")
                .apellido("Morales")
                .email("veterinario@petsalud.cl")
                .password(passwordEncoder.encode("Vet123!"))
                .telefono("+56955667788")
                .direccion("Calle Los Aromos 45, Viña del Mar")
                .rol(Rol.VETERINARIO)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Roberto")
                .apellido("Silva")
                .email("admin@petsalud.cl")
                .password(passwordEncoder.encode("Admin123!"))
                .telefono("+56999887766")
                .direccion("Av. Las Condes 7890, Santiago")
                .rol(Rol.ADMIN)
                .build());

        Mascota max = mascotaRepository.save(Mascota.builder()
                .nombre("Max")
                .especie("Canino")
                .raza("Golden Retriever")
                .fechaNacimiento(LocalDate.of(2021, 5, 10))
                .sexo("Macho")
                .propietario(cliente)
                .build());

        mascotaRepository.save(Mascota.builder()
                .nombre("Luna")
                .especie("Felino")
                .raza("Siamés")
                .fechaNacimiento(LocalDate.of(2022, 9, 15))
                .sexo("Hembra")
                .propietario(cliente)
                .build());

        productoRepository.save(Producto.builder()
                .nombre("Alimento Royal Canin Perro Adulto 15kg")
                .descripcion("Nutrición balanceada para razas medianas y grandes")
                .precio(new BigDecimal("65990"))
                .stock(25)
                .categoria("Alimentos")
                .build());

        productoRepository.save(Producto.builder()
                .nombre("Antiparasitario Nexgard Spectra 10-20kg")
                .descripcion("Tableta masticable contra pulgas y garrapatas")
                .precio(new BigDecimal("22500"))
                .stock(40)
                .categoria("Medicamentos")
                .build());

        productoRepository.save(Producto.builder()
                .nombre("Shampoo Hipoalergénico Avena 500ml")
                .descripcion("Fórmula suave para piel sensible")
                .precio(new BigDecimal("12990"))
                .stock(3)
                .categoria("Accesorios")
                .build());

        citaRepository.save(Cita.builder()
                .fechaHora(LocalDateTime.now().plusDays(2).withHour(10).withMinute(30).withSecond(0).withNano(0))
                .estado("Agendada")
                .motivo("Control general anual y vacunación antirrábica")
                .mascota(max)
                .veterinario(veterinario)
                .build());

        expedienteMedicoRepository.save(ExpedienteMedico.builder()
                .fecha(LocalDateTime.now().minusMonths(2))
                .descripcion("Control preventivo y pesaje de rutina")
                .diagnostico("Paciente saludable, peso óptimo 28.5 kg")
                .tratamiento("Vacuna séxtuple anual. Próximo control en 12 meses.")
                .mascota(max)
                .veterinario(veterinario)
                .build());

        recompensaRepository.save(Recompensa.builder()
                .puntos(150)
                .descripcion("Bono de bienvenida Club PetSalud")
                .fecha(LocalDateTime.now())
                .usuario(cliente)
                .build());

        notificacionRepository.save(Notificacion.builder()
                .mensaje("Estimado Juan, recuerde la próxima cita de Max.")
                .tipo("Recordatorio")
                .leida(false)
                .fecha(LocalDateTime.now())
                .usuario(cliente)
                .build());

        logger.info("Semillero de datos iniciales PetSalud cargado correctamente.");
    }
}
