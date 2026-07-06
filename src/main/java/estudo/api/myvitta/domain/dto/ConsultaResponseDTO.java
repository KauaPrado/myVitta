package estudo.api.myvitta.domain.dto;

import estudo.api.myvitta.domain.relational.StatusConsulta;
import java.time.LocalDateTime;

public record ConsultaResponseDTO(
        Long id,
        Long pacienteId,
        String nomeMedico,
        String especialidade,
        LocalDateTime dataHorario,
        StatusConsulta status,
        String observacoes
) {}