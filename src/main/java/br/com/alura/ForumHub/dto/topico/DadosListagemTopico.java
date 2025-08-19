package br.com.alura.ForumHub.dto.topico;

import br.com.alura.ForumHub.domain.topico.Topico;
import br.com.alura.ForumHub.domain.topico.TopicoStatus;

import java.time.LocalDateTime;

public record DadosListagemTopico(
        Long id,
        String titulo,
        LocalDateTime dataCriacao,
        TopicoStatus status
) {
    public DadosListagemTopico(Topico t) {
        this(t.getId(), t.getTitulo(), t.getDataCriacao(), t.getStatus());
    }
}
