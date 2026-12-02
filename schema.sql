-- Execute manualmente no SQL Server, com o banco EscolaDB selecionado.
-- O script não apaga tabelas ou dados existentes.
CREATE TABLE dbo.musicas_recreio (
    id BIGINT IDENTITY(1,1) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    artista VARCHAR(200) NOT NULL,
    link_plataforma VARCHAR(1000) NOT NULL,
    duracao_segundos INT NOT NULL,
    total_votos INT NOT NULL CONSTRAINT df_musicas_votos DEFAULT 0,
    status VARCHAR(20) NOT NULL CONSTRAINT df_musicas_status DEFAULT 'EM_VOTACAO',
    CONSTRAINT pk_musicas_recreio PRIMARY KEY (id),
    CONSTRAINT ck_musicas_duracao CHECK (duracao_segundos BETWEEN 1 AND 300),
    CONSTRAINT ck_musicas_votos CHECK (total_votos >= 0),
    CONSTRAINT ck_musicas_status CHECK (status IN ('EM_VOTACAO', 'APROVADA_TOCAR', 'REJEITADA'))
);
