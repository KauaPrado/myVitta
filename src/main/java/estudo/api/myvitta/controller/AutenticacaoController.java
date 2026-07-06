package estudo.api.myvitta.controller;

import estudo.api.myvitta.domain.dto.DadosAutenticacaoDTO;
import estudo.api.myvitta.domain.dto.DadosRegistroDTO;
import estudo.api.myvitta.domain.dto.DadosTokenJWTDTO;
import estudo.api.myvitta.domain.relational.Usuario;
import estudo.api.myvitta.repository.UsuarioRepository;
import estudo.api.myvitta.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class  AutenticacaoController {

    private final AuthenticationManager manager;
    private final TokenService tokenService;
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<DadosTokenJWTDTO> login(@RequestBody @Valid DadosAutenticacaoDTO dados) {
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
        var authentication = manager.authenticate(authenticationToken);

        var tokenJWT = tokenService.gerarToken((Usuario) authentication.getPrincipal());

        return ResponseEntity.ok(new DadosTokenJWTDTO(tokenJWT));
    }

    @PostMapping("/registrar")
    @Transactional
    public ResponseEntity<String> registrar(@RequestBody @Valid DadosRegistroDTO dados) {
        if (repository.findByLogin(dados.login()) != null) {
            return ResponseEntity.badRequest().body("Usuário já cadastrado!");
        }

        var senhaCriptografada = passwordEncoder.encode(dados.senha());
        var novoUsuario = new Usuario(null, dados.login(), senhaCriptografada);
        repository.save(novoUsuario);

        return ResponseEntity.ok("Usuário cadastrado com sucesso!");
    }
}
