package br.com.reservacampo.demonstracao;

import br.com.reservacampo.entity.Quadra;
import br.com.reservacampo.entity.Reserva;
import br.com.reservacampo.entity.Usuario;
import br.com.reservacampo.enums.StatusReserva;
import br.com.reservacampo.enums.TipoQuadra;
import br.com.reservacampo.repository.QuadraRepository;
import br.com.reservacampo.repository.ReservaRepository;
import br.com.reservacampo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Mantém o site de demonstração com dados fictícios.
 * ATENÇÃO: apaga todos os dados do banco ao iniciar e a cada hora. Use só em banco de demonstração.
 */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "app.demonstracao", havingValue = "true")
@RequiredArgsConstructor
public class DadosDemonstracao {

    private final UsuarioRepository usuarioRepository;
    private final QuadraRepository quadraRepository;
    private final ReservaRepository reservaRepository;

    @Transactional
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(initialDelay = 1, fixedRate = 1, timeUnit = TimeUnit.HOURS)
    public void restaurar() {
        reservaRepository.deleteAllInBatch();
        usuarioRepository.deleteAllInBatch();
        quadraRepository.deleteAllInBatch();

        Usuario ana = usuario("Ana Souza", "ana@exemplo.com", "(48) 90000-0001");
        Usuario bruno = usuario("Bruno Lima", "bruno@exemplo.com", "(48) 90000-0002");
        usuarioRepository.saveAll(List.of(ana, bruno));

        Quadra society = quadra("Campo Society", TipoQuadra.FUTEBOL, "Centro", "180.00");
        Quadra ginasio = quadra("Ginásio Municipal", TipoQuadra.FUTSAL, "Zona Sul", "120.00");
        Quadra praia = quadra("Arena Praia", TipoQuadra.VOLEI, "Beira-Mar", "90.00");
        quadraRepository.saveAll(List.of(society, ginasio, praia));

        LocalDate amanha = LocalDate.now().plusDays(1);
        reservaRepository.saveAll(List.of(
                reserva(society, ana, amanha, 19, StatusReserva.CONFIRMADA),
                reserva(ginasio, bruno, amanha, 20, StatusReserva.CONFIRMADA),
                reserva(praia, ana, amanha.plusDays(1), 10, StatusReserva.CANCELADA)));
    }

    private Usuario usuario(String nome, String email, String telefone) {
        return Usuario.builder().nome(nome).email(email).telefone(telefone).build();
    }

    private Quadra quadra(String nome, TipoQuadra tipo, String localizacao, String precoHora) {
        return Quadra.builder().nome(nome).tipo(tipo).localizacao(localizacao)
                .precoHora(new BigDecimal(precoHora)).build();
    }

    // Reservas de uma hora, então o valor total é o próprio preço por hora
    private Reserva reserva(Quadra quadra, Usuario usuario, LocalDate dia, int hora, StatusReserva status) {
        return Reserva.builder().quadra(quadra).usuario(usuario)
                .dataHoraInicio(dia.atTime(hora, 0)).dataHoraFim(dia.atTime(hora + 1, 0))
                .valorTotal(quadra.getPrecoHora()).status(status).build();
    }
}
