package br.com.radiorecreio;

import br.com.radiorecreio.model.MusicaRecreio;
import br.com.radiorecreio.repository.MusicaRecreioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MusicaRecreioIntegrationTest {
    private static final String BASE = "/api/musicas-recreio";
    @Autowired MockMvc mvc;
    @Autowired MusicaRecreioRepository repository;

    @BeforeEach
    void limpar() { repository.deleteAll(); }

    private String cadastro(int duracao) {
        return """
                {"titulo":"Canção escolar","artista":"Banda da escola",
                 "linkPlataforma":"https://example.org/musica","duracaoSegundos":%d,
                 "id":99999,"totalVotos":500,"status":"APROVADA_TOCAR"}
                """.formatted(duracao);
    }

    private MusicaRecreio criar() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(cadastro(200)))
                .andExpect(status().isCreated());
        return repository.findAll().getFirst();
    }

    @Test
    void cadastroNoLimiteIgnoraCamposInternos() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(cadastro(300)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.duracaoSegundos").value(300))
                .andExpect(jsonPath("$.totalVotos").value(0))
                .andExpect(jsonPath("$.status").value("EM_VOTACAO"));
        assertThat(repository.findAll().getFirst().getId()).isNotEqualTo(99999L);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 301})
    void rejeitaDuracaoInvalida(int duracao) throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(cadastro(duracao)))
                .andExpect(status().isBadRequest());
        assertThat(repository.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"titulo\":\" \"}", "{", "{\"duracaoSegundos\":null}"})
    void rejeitaCamposAusentesOuJsonInvalido(String body) throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listaBuscaEditaEExclui() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isOk()).andExpect(content().json("[]"));
        MusicaRecreio original = criar();
        String url = BASE + "/" + original.getId();
        mvc.perform(get(BASE)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Canção escolar"));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo título\",\"artista\":\"Invasor\",\"totalVotos\":100}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Novo título"))
                .andExpect(jsonPath("$.artista").value(original.getArtista()))
                .andExpect(jsonPath("$.duracaoSegundos").value(200))
                .andExpect(jsonPath("$.totalVotos").value(0));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"linkPlataforma\":\"https://example.org/novo\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Novo título"))
                .andExpect(jsonPath("$.linkPlataforma").value("https://example.org/novo"));
        mvc.perform(delete(url)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"titulo\":\" \"}", "{\"linkPlataforma\":\"\"}"})
    void rejeitaEdicaoVazia(String body) throws Exception {
        var musica = criar();
        mvc.perform(put(BASE + "/" + musica.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aprovaExatamenteNoDecimoQuintoVotoEBloqueiaAlteracao() throws Exception {
        var musica = criar();
        String url = BASE + "/" + musica.getId();
        for (int voto = 1; voto <= 15; voto++) {
            mvc.perform(post(url + "/votar")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalVotos").value(voto))
                    .andExpect(jsonPath("$.status").value(voto < 15 ? "EM_VOTACAO" : "APROVADA_TOCAR"));
        }
        mvc.perform(post(url + "/votar")).andExpect(status().isConflict());
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Alterada\"}"))
                .andExpect(status().isConflict());
        assertThat(repository.findById(musica.getId()).orElseThrow().getTotalVotos()).isEqualTo(15);
    }

    @Test
    void rejeitadaNaoRecebeVotosMasPodeSerEditada() throws Exception {
        var musica = criar();
        musica.setStatus(MusicaRecreio.REJEITADA);
        repository.save(musica);
        String url = BASE + "/" + musica.getId();
        mvc.perform(post(url + "/votar")).andExpect(status().isConflict());
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Corrigida\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJEITADA"));
    }

    @Test
    void inexistentesRetornam404() throws Exception {
        mvc.perform(get(BASE + "/999999")).andExpect(status().isNotFound());
        mvc.perform(delete(BASE + "/999999")).andExpect(status().isNotFound());
        mvc.perform(post(BASE + "/999999/votar")).andExpect(status().isNotFound());
        mvc.perform(put(BASE + "/999999").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Teste\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(get(BASE + "/abc")).andExpect(status().isBadRequest());
    }
}
