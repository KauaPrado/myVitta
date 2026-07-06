package estudo.api.myvitta.domain.dto;

import java.time.LocalDate;
import java.util.Map;

public record ExameResponseDTO(
        String id, // Lembrando que o ID do Mongo é String
        Long pacienteId,
        Long consultaId,
        String tipoExame,
        LocalDate dataRealizacao,
        String clinicaLaboratorio,
        Map<String, Object> resultadosDetalhes
) {}