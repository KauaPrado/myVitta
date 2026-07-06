package estudo.api.myvitta.domain.relational;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "consultas")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O paciente é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @NotBlank(message = "O nome do médico é obrigatório")
    @Column(nullable = false, length = 100)
    private String nomeMedico;

    @NotBlank(message = "A especialidade é obrigatória")
    @Column(nullable = false, length = 100)
    private String especialidade;

    @NotNull(message = "A data e horário são obrigatórios")
    @Column(nullable = false)
    private LocalDateTime dataHorario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConsulta status;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}