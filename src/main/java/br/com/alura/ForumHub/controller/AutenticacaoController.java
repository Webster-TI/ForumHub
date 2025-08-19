package br.com.alura.ForumHub.controller;

import br.com.alura.ForumHub.domain.usuario.Usuario;
import br.com.alura.ForumHub.dto.usuario.AutenticacaoDTO;
import br.com.alura.ForumHub.dto.usuario.TokenJWTDTO;
import br.com.alura.ForumHub.dto.usuario.DadosCadastroUsuario;
import br.com.alura.ForumHub.security.TokenService;
import br.com.alura.ForumHub.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api") // padronizado
public class AutenticacaoController {

    private final AuthenticationManager authManager;
    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;
    private final PasswordEncoder encoder;

    // Injeção de dependências via construtor
    public AutenticacaoController(AuthenticationManager authManager,
                                  UsuarioRepository usuarioRepository,
                                  TokenService tokenService,
                                  PasswordEncoder encoder) {
        this.authManager = authManager;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid DadosCadastroUsuario dados) {
        if (usuarioRepository.findByEmail(dados.email()).isPresent()) {
            return ResponseEntity.badRequest().body("Email já cadastrado");
        }
        Usuario user = new Usuario(dados.nome(), dados.email(), encoder.encode(dados.senha()));
        usuarioRepository.save(user);
        return ResponseEntity.ok("Usuário registrado com sucesso");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenJWTDTO> login(@RequestBody @Valid AutenticacaoDTO dados) {
        var authToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        var auth = authManager.authenticate(authToken);
        Usuario usuario = (Usuario) auth.getPrincipal();
        String token = tokenService.gerarToken(usuario.getUsername());
        return ResponseEntity.ok(new TokenJWTDTO(token));
    }
}