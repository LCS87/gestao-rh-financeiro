package br.com.callcenter.core.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock private UsuarioRepository repository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UsuarioController controller;

    @Test
    void listarECriar() {
        when(repository.findAll()).thenReturn(List.of(new Usuario()));
        assertEquals(1, controller.listar().getBody().size());

        Usuario usuario = new Usuario();
        usuario.setPassword("senha");
        when(passwordEncoder.encode("senha")).thenReturn("hash");
        when(repository.save(usuario)).thenReturn(usuario);
        assertEquals("hash", controller.criar(usuario).getBody().getPassword());

        Usuario semSenha = new Usuario();
        semSenha.setPassword("   ");
        when(repository.save(semSenha)).thenReturn(semSenha);
        assertEquals("   ", controller.criar(semSenha).getBody().getPassword());
    }

    @Test
    void atualizarExistenteENaoExistente() {
        UUID id = UUID.randomUUID();
        Usuario existente = new Usuario();
        existente.setId(id);
        Usuario dados = new Usuario();
        dados.setUsername("novo");
        dados.setRole(Role.ROLE_ADMIN);
        dados.setPassword("nova");
        dados.setEnabled(true);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("nova")).thenReturn("hash");
        when(repository.save(existente)).thenReturn(existente);

        var resposta = controller.atualizar(id, dados);
        assertEquals(200, resposta.getStatusCode().value());
        assertEquals("novo", resposta.getBody().getUsername());
        assertEquals(Role.ROLE_ADMIN, resposta.getBody().getRole());
        assertEquals("hash", resposta.getBody().getPassword());
        assertTrue(resposta.getBody().isEnabled());

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertEquals(404, controller.atualizar(ausente, dados).getStatusCode().value());

        var deletar = controller.deletar(id);
        assertEquals(204, deletar.getStatusCode().value());
        verify(repository).deleteById(id);
    }
}
