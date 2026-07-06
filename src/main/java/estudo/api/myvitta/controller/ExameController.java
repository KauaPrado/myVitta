package estudo.api.myvitta.controller;

import estudo.api.myvitta.domain.dto.ExameRequestDTO;
import estudo.api.myvitta.domain.dto.ExameResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import estudo.api.myvitta.service.ExameService;

import java.util.List;

@RestController
@RequestMapping("/exames")
@RequiredArgsConstructor
public class ExameController {

    private final ExameService exameService;

    @PostMapping
    public ResponseEntity<ExameResponseDTO> registrarExame(@RequestBody @Valid ExameRequestDTO dto) {
        ExameResponseDTO response = exameService.registrarExame(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<ExameResponseDTO>> listarExamesDoPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(exameService.listarExamesDoPaciente(pacienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExameResponseDTO> buscarPorId(@PathVariable String id) { // ID String por causa do Mongo
        return ResponseEntity.ok(exameService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable String id) {
        exameService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}