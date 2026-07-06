package estudo.api.myvitta.service;

import estudo.api.myvitta.domain.dto.ConsultaRequestDTO;
import estudo.api.myvitta.domain.dto.ConsultaResponseDTO;
import estudo.api.myvitta.domain.mapper.DtoMapper;
import estudo.api.myvitta.domain.relational.Consulta;
import estudo.api.myvitta.domain.relational.Paciente;
import estudo.api.myvitta.domain.relational.StatusConsulta;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import estudo.api.myvitta.config.RabbitMQConfig;
import estudo.api.myvitta.repository.ConsultaRepository;
import estudo.api.myvitta.repository.PacienteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final DtoMapper dtoMapper;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public ConsultaResponseDTO agendar(ConsultaRequestDTO dto) {
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado para o ID informado."));

        Consulta consulta = dtoMapper.toEntity(dto, paciente);
        consulta = consultaRepository.save(consulta);

        ConsultaResponseDTO response = dtoMapper.toDto(consulta);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_CONSULTA_AGENDADA, response);

        return response;
    }

    @Transactional(readOnly = true)
    public List<ConsultaResponseDTO> listarPorPaciente(Long pacienteId) {
        return consultaRepository.findByPacienteId(pacienteId)
                .stream()
                .map(dtoMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConsultaResponseDTO buscarPorId(Long id) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada."));
        return dtoMapper.toDto(consulta);
    }

    @Transactional
    public ConsultaResponseDTO ativarConsulta(Long id) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada com o ID: " + id));


        consulta.setStatus(StatusConsulta.AGENDADA);
        consulta = consultaRepository.save(consulta);

        ConsultaResponseDTO response = dtoMapper.toDto(consulta);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_CONSULTA_CONFIRMADA, response);

        return response;
    }

    @Transactional
    public ConsultaResponseDTO inativarConsulta(Long id) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada com o ID: " + id));


        consulta.setStatus(StatusConsulta.CANCELADA);
        consulta = consultaRepository.save(consulta);

        ConsultaResponseDTO response = dtoMapper.toDto(consulta);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_CONSULTA_CANCELADA, response);

        return response;
    }
}