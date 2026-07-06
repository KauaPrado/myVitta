package estudo.api.myvitta.domain.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "exames_laudos")
public class Exame {

    @Id
    private String id;

    @NotNull(message = "O ID do paciente é obrigatório")
    private Long pacienteId;

    private Long consultaId;

    @NotBlank(message = "O tipo de exame é obrigatório")
    private String tipoExame;

    @NotNull(message = "A data de realização é obrigatória")
    private LocalDate dataRealizacao;

    private String clinicaLaboratorio;

    private Map<String, Object> resultadosDetalhes;
}