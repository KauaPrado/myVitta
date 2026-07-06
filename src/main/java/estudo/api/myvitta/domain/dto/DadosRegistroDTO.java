package estudo.api.myvitta.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record DadosRegistroDTO(
        @NotBlank(message = "Login é obrigatório")
        String login,

        @NotBlank(message = "Senha é obrigatória")
        String senha
) {}
