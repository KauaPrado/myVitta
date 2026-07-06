package estudo.api.myvitta.service;

import estudo.api.myvitta.domain.document.Exame;
import estudo.api.myvitta.domain.dto.ExameRequestDTO;
import estudo.api.myvitta.domain.dto.ExameResponseDTO;
import estudo.api.myvitta.domain.mapper.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import estudo.api.myvitta.config.RabbitMQConfig;
import estudo.api.myvitta.repository.ExameRepository;
import estudo.api.myvitta.repository.PacienteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExameService {

    private final ExameRepository exameRepository; // MongoDB
    private final PacienteRepository pacienteRepository; // MySQL
    private final DtoMapper dtoMapper;
    private final RabbitTemplate rabbitTemplate;

    public ExameResponseDTO registrarExame(ExameRequestDTO dto) {
        if (!pacienteRepository.existsById(dto.pacienteId())) {
            throw new RuntimeException("Paciente não encontrado no sistema central. Operação abortada.");
        }
        Exame exame = dtoMapper.toEntity(dto);
        exame = exameRepository.save(exame);

        ExameResponseDTO response = dtoMapper.toDto(exame);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_EXAME_REGISTRADO, response);

        return response;
    }

    public List<ExameResponseDTO> listarExamesDoPaciente(Long pacienteId) {
        return exameRepository.findByPacienteId(pacienteId)
                .stream()
                .map(dtoMapper::toDto)
                .toList();
    }

    public ExameResponseDTO buscarPorId(String id) {
        Exame exame = exameRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exame/Laudo não encontrado."));
        return dtoMapper.toDto(exame);
    }

    public void deletar(String id) {
        if (!exameRepository.existsById(id)) {
            throw new RuntimeException("Exame/Laudo não encontrado para exclusão.");
        }
        exameRepository.deleteById(id);
    }
}