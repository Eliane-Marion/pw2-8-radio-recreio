package br.com.radiorecreio.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "musicas_recreio")
@Getter
@Setter
@NoArgsConstructor
public class MusicaRecreio {
    public static final String EM_VOTACAO = "EM_VOTACAO";
    public static final String APROVADA_TOCAR = "APROVADA_TOCAR";
    public static final String REJEITADA = "REJEITADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 200)
    private String artista;

    @Column(name = "link_plataforma", nullable = false, length = 1000)
    private String linkPlataforma;

    @Column(name = "duracao_segundos", nullable = false)
    private Integer duracaoSegundos;

    @Column(name = "total_votos", nullable = false)
    private Integer totalVotos;

    @Column(nullable = false, length = 20)
    private String status;
}
