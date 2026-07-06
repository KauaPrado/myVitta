package estudo.api.myvitta.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record PacienteRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @CPF(message = "CPF inválido")
        @NotBlank(message = "O CPF é obrigatório")
        String cpf,

        @NotNull(message = "A data de nascimento é obrigatória")
        LocalDate dataNascimento,

        @Email(message = "E-mail com formato inválido")
        String email,

        String telefone
) {}