package br.com.alura.ForumHub.dto.topico;

import br.com.alura.ForumHub.domain.topico.Topico;
import br.com.alura.ForumHub.domain.topico.TopicoStatus;

import java.time.LocalDateTime;

public record DadosDetalheTopico(
        Long id,
        String titulo,
        String mensagem,
        LocalDateTime dataCriacao,
        TopicoStatus status
) {
    public DadosDetalheTopico(Topico t) {
        this(t.getId(), t.getTitulo(), t.getMensagem(), t.getDataCriacao(), t.getStatus());
    }
}
