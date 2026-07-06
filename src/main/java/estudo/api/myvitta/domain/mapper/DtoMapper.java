package estudo.api.myvitta.domain.mapper;

import estudo.api.myvitta.domain.document.Exame;
import estudo.api.myvitta.domain.dto.*;
import estudo.api.myvitta.domain.relational.Consulta;
import estudo.api.myvitta.domain.relational.Paciente;
import estudo.api.myvitta.domain.relational.StatusConsulta;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {


    // MAPPERS DE PACIENTE
    public Paciente toEntity(PacienteRequestDTO dto) {
        Paciente paciente = new Paciente();
        paciente.setNome(dto.nome());
        paciente.setCpf(dto.cpf());
        paciente.setDataNascimento(dto.dataNascimento());
        paciente.setEmail(dto.email());
        paciente.setTelefone(dto.telefone());
        return paciente;
    }

    public PacienteResponseDTO toDto(Paciente entity) {
        return new PacienteResponseDTO(
                entity.getId(),
                entity.getNome(),
                entity.getCpf(),
                entity.getDataNascimento(),
                entity.getEmail(),
                entity.getTelefone()
        );
    }

    // MAPPERS DE CONSULTA
    public Consulta toEntity(ConsultaRequestDTO dto, Paciente paciente) {
        Consulta consulta = new Consulta();
        consulta.setPaciente(paciente); // O paciente buscado no banco
        consulta.setNomeMedico(dto.nomeMedico());
        consulta.setEspecialidade(dto.especialidade());
        consulta.setDataHorario(dto.dataHorario());
        consulta.setObservacoes(dto.observacoes());
        consulta.setStatus(StatusConsulta.AGENDADA); // Toda consulta nasce agendada
        return consulta;
    }

    public ConsultaResponseDTO toDto(Consulta entity) {
        return new ConsultaResponseDTO(
                entity.getId(),
                entity.getPaciente().getId(),
                entity.getNomeMedico(),
                entity.getEspecialidade(),
                entity.getDataHorario(),
                entity.getStatus(),
                entity.getObservacoes()
        );
    }


    // MAPPERS DE EXAME
    public Exame toEntity(ExameRequestDTO dto) {
        Exame exame = new Exame();
        exame.setPacienteId(dto.pacienteId());
        exame.setConsultaId(dto.consultaId());
        exame.setTipoExame(dto.tipoExame());
        exame.setDataRealizacao(dto.dataRealizacao());
        exame.setClinicaLaboratorio(dto.clinicaLaboratorio());
        exame.setResultadosDetalhes(dto.resultadosDetalhes());
        return exame;
    }

    public ExameResponseDTO toDto(Exame entity) {
        return new ExameResponseDTO(
                entity.getId(),
                entity.getPacienteId(),
                entity.getConsultaId(),
                entity.getTipoExame(),
                entity.getDataRealizacao(),
                entity.getClinicaLaboratorio(),
                entity.getResultadosDetalhes()
        );
    }
}