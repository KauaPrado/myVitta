package estudo.api.myvitta.service;

import estudo.api.myvitta.domain.dto.PacienteRequestDTO;
import estudo.api.myvitta.domain.dto.PacienteResponseDTO;
import estudo.api.myvitta.domain.mapper.DtoMapper;
import estudo.api.myvitta.domain.relational.Paciente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import estudo.api.myvitta.repository.PacienteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final DtoMapper dtoMapper;

    @Transactional
    public PacienteResponseDTO salvar(PacienteRequestDTO dto) {
        if (pacienteRepository.existsByCpf(dto.cpf())) {
            throw new RuntimeException("Já existe um paciente cadastrado com este CPF.");
        }

        Paciente paciente = dtoMapper.toEntity(dto);
        paciente = pacienteRepository.save(paciente);
        return dtoMapper.toDto(paciente);
    }

    @Transactional(readOnly = true)
    public List<PacienteResponseDTO> listarTodos() {
        return pacienteRepository.findAll()
                .stream()
                .map(dtoMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PacienteResponseDTO buscarPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado com o ID: " + id));
        return dtoMapper.toDto(paciente);
    }

    @Transactional
    public PacienteResponseDTO atualizar(Long id, PacienteRequestDTO dto) {
        Paciente pacienteExistente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado para atualização."));

        if (!pacienteExistente.getCpf().equals(dto.cpf()) && pacienteRepository.existsByCpf(dto.cpf())) {
            throw new RuntimeException("O novo CPF informado já está em uso por outro paciente.");
        }

        pacienteExistente.setNome(dto.nome());
        pacienteExistente.setCpf(dto.cpf());
        pacienteExistente.setDataNascimento(dto.dataNascimento());
        pacienteExistente.setEmail(dto.email());
        pacienteExistente.setTelefone(dto.telefone());

        pacienteExistente = pacienteRepository.save(pacienteExistente);
        return dtoMapper.toDto(pacienteExistente);
    }

    @Transactional
    public void deletar(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new RuntimeException("Não é possível deletar. Paciente não encontrado.");
        }
        pacienteRepository.deleteById(id);
    }
}