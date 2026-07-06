package estudo.api.myvitta.controller;

import estudo.api.myvitta.domain.dto.ConsultaRequestDTO;
import estudo.api.myvitta.domain.dto.ConsultaResponseDTO;
import estudo.api.myvitta.domain.relational.StatusConsulta;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import estudo.api.myvitta.service.ConsultaService;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor
public class ConsultaController {

    private final ConsultaService consultaService;

    @PostMapping
    public ResponseEntity<ConsultaResponseDTO> agendar(@RequestBody @Valid ConsultaRequestDTO dto) {
        ConsultaResponseDTO response = consultaService.agendar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<ConsultaResponseDTO>> listarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(consultaService.listarPorPaciente(pacienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(consultaService.buscarPorId(id));
    }



    @PutMapping("/{id}/ativar")
    public ResponseEntity<ConsultaResponseDTO> ativar(@PathVariable Long id) {
        ConsultaResponseDTO response = consultaService.ativarConsulta(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/inativar")
    public ResponseEntity<ConsultaResponseDTO> inativar(@PathVariable Long id) {
        ConsultaResponseDTO response = consultaService.inativarConsulta(id);
        return ResponseEntity.ok(response);
    }
}