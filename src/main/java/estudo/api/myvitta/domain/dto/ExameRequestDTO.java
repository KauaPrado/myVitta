package estudo.api.myvitta.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Map;

public record ExameRequestDTO(
        @NotNull(message = "O ID do paciente é obrigatório")
        Long pacienteId,

        Long consultaId,

        @NotBlank(message = "O tipo de exame é obrigatório")
        String tipoExame,

        @NotNull(message = "A data de realização é obrigatória")
        LocalDate dataRealizacao,

        String clinicaLaboratorio,

        Map<String, Object> resultadosDetalhes
) {}