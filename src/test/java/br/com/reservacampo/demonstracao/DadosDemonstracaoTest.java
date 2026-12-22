package br.com.reservacampo.demonstracao;

import br.com.reservacampo.entity.Usuario;
import br.com.reservacampo.repository.QuadraRepository;
import br.com.reservacampo.repository.ReservaRepository;
import br.com.reservacampo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Usa um banco próprio, porque o modo demonstração apaga os dados
@SpringBootTest(properties = {"app.demonstracao=true", "spring.datasource.url=jdbc:h2:mem:demonstracao"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DadosDemonstracaoTest {

    @Autowired
    private DadosDemonstracao dadosDemonstracao;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private QuadraRepository quadraRepository;
    @Autowired
    private ReservaRepository reservaRepository;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveApagarDadosDosVisitantesERestaurarOsDeExemplo() {
        usuarioRepository.save(Usuario.builder()
                .nome("Visitante").email("visitante@exemplo.com").telefone("48900000000").build());

        dadosDemonstracao.restaurar();

        assertThat(usuarioRepository.existsByEmail("visitante@exemplo.com")).isFalse();
        assertThat(usuarioRepository.count()).isEqualTo(2);
        assertThat(quadraRepository.count()).isEqualTo(3);
        assertThat(reservaRepository.count()).isEqualTo(3);
    }

    @Test
    void deveInformarQueEstaEmDemonstracao() throws Exception {
        mockMvc.perform(get("/api/configuracao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.demonstracao").value(true));
    }

    @Test
    void deveRecusarExclusaoDeUsuarioComReserva() throws Exception {
        Long id = usuarioRepository.findByEmail("ana@exemplo.com").orElseThrow().getId();

        mockMvc.perform(delete("/api/usuarios/{id}", id)).andExpect(status().isConflict());
    }
}
