package br.com.radiorecreio.controller;

import br.com.radiorecreio.dto.CadastroMusica;
import br.com.radiorecreio.dto.EdicaoMusica;
import br.com.radiorecreio.model.MusicaRecreio;
import br.com.radiorecreio.repository.MusicaRecreioRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/musicas-recreio")
@RequiredArgsConstructor
public class MusicaRecreioController {
    private final MusicaRecreioRepository repository;

    @GetMapping
    public ResponseEntity<List<MusicaRecreio>> listar() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MusicaRecreio> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(repository.findById(id).orElseThrow(this::naoEncontrada));
    }

    @PostMapping
    public ResponseEntity<MusicaRecreio> cadastrar(@Valid @RequestBody CadastroMusica dados) {
        MusicaRecreio musica = new MusicaRecreio();
        musica.setTitulo(dados.titulo());
        musica.setArtista(dados.artista());
        musica.setLinkPlataforma(dados.linkPlataforma());
        musica.setDuracaoSegundos(dados.duracaoSegundos());
        musica.setTotalVotos(0);
        musica.setStatus(MusicaRecreio.EM_VOTACAO);
        musica = repository.save(musica);
        return ResponseEntity.created(URI.create("/api/musicas-recreio/" + musica.getId())).body(musica);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<MusicaRecreio> editar(@PathVariable Long id,
                                               @Valid @RequestBody EdicaoMusica dados) {
        MusicaRecreio musica = repository.buscarParaAlterar(id).orElseThrow(this::naoEncontrada);
        if (MusicaRecreio.APROVADA_TOCAR.equals(musica.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Música aprovada não pode ser editada.");
        }
        if (dados.titulo() != null) musica.setTitulo(dados.titulo());
        if (dados.linkPlataforma() != null) musica.setLinkPlataforma(dados.linkPlataforma());
        return ResponseEntity.ok(repository.save(musica));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        MusicaRecreio musica = repository.buscarParaAlterar(id).orElseThrow(this::naoEncontrada);
        repository.delete(musica);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/votar")
    @Transactional
    public ResponseEntity<MusicaRecreio> votar(@PathVariable Long id) {
        MusicaRecreio musica = repository.buscarParaAlterar(id).orElseThrow(this::naoEncontrada);
        if (!MusicaRecreio.EM_VOTACAO.equals(musica.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Apenas faixas em votação ativa podem receber votos.");
        }
        musica.setTotalVotos(musica.getTotalVotos() + 1);
        if (musica.getTotalVotos() >= 15) musica.setStatus(MusicaRecreio.APROVADA_TOCAR);
        return ResponseEntity.ok(repository.save(musica));
    }

    private ResponseStatusException naoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Música não encontrada.");
    }
}
