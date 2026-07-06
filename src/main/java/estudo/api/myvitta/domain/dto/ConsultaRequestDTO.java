package estudo.api.myvitta.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ConsultaRequestDTO(
        @NotNull(message = "O ID do paciente é obrigatório")
        Long pacienteId,

        @NotBlank(message = "O nome do médico é obrigatório")
        String nomeMedico,

        @NotBlank(message = "A especialidade é obrigatória")
        String especialidade,

        @NotNull(message = "A data e horário são obrigatórios")
        LocalDateTime dataHorario,

        String observacoes
) {}