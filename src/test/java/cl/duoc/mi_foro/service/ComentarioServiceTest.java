package cl.duoc.mi_foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import cl.duoc.mi_foro.Constants;
import cl.duoc.mi_foro.dto.ComentarioRequestDTO;
import cl.duoc.mi_foro.dto.ComentarioRequestOptionalDTO;
import cl.duoc.mi_foro.entity.ComentarioEntity;
import cl.duoc.mi_foro.entity.ForoEntity;
import cl.duoc.mi_foro.entity.UsuarioEntity;
import cl.duoc.mi_foro.jwt.JwtUtil;
import cl.duoc.mi_foro.repository.ComentarioRepository;
import cl.duoc.mi_foro.repository.ForoRepository;
import cl.duoc.mi_foro.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceTest {
    
    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private ForoRepository foroRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest httpRequest;

    @InjectMocks
    private ComentarioService comentarioService;

    private UsuarioEntity usuario;
    private ForoEntity foro;
    private ComentarioEntity comentario;

    private static final Long USUARIO_ID = 1L;
    private static final Long FORO_ID = 1L;
    private static final Long COMENTARIO_ID = 1L;
    private static final String TOKEN = "token-prueba";

    @BeforeEach
    void setUp() {
        usuario = new UsuarioEntity();
        usuario.setId(USUARIO_ID);
        usuario.setUsuario("usuario1");

        foro = new ForoEntity();
        foro.setId(FORO_ID);
        foro.setTitulo("Foro de prueba");
        foro.setContenido("Contenido de prueba");
        foro.setUsuario(usuario);
        foro.setActivo(1);

        comentario = new ComentarioEntity();
        comentario.setId(COMENTARIO_ID);
        comentario.setContenido("Comentario de prueba");
        comentario.setFecha(LocalDateTime.now());
        comentario.setFechaActualizacion(LocalDateTime.now());
        comentario.setUsuario(usuario);
        comentario.setForo(foro);
        comentario.setActivo(1);
    }

    private void configurarToken(Long usuarioId, String rol) {
        when(httpRequest.getHeader(Constants.HEADER_AUTHORIZATION_KEY)).thenReturn(Constants.TOKEN_BEARER_PREFIX + TOKEN);
        when(jwtUtil.extractUserId(TOKEN)).thenReturn(usuarioId);
        when(jwtUtil.extractRole(TOKEN)).thenReturn(rol);
    }

    private void configurarTokenUsuario(Long usuarioId) {
        when(httpRequest.getHeader(Constants.HEADER_AUTHORIZATION_KEY)).thenReturn(Constants.TOKEN_BEARER_PREFIX + TOKEN);
        when(jwtUtil.extractUserId(TOKEN)).thenReturn(usuarioId);
    }


    @Test
    void getComentariosByForo_DebeRetornarComentarios() {
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(comentarioRepository.getByForoIdAndActivo(FORO_ID, 1)).thenReturn(List.of(comentario));

        ApiResponse<?> response = comentarioService.getComentariosByForo(FORO_ID);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(1, ((List<?>) response.getRespuesta()).size());
        verify(comentarioRepository).getByForoIdAndActivo(FORO_ID, 1);
    }

    @Test
    void getComentariosByForo_SinComentarios_DebeRetornarListaVacia() {
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(comentarioRepository.getByForoIdAndActivo(FORO_ID, 1)).thenReturn(List.of());

        ApiResponse<?> response = comentarioService.getComentariosByForo(FORO_ID);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).isEmpty());
    }

    @Test
    void getComentariosByForo_ForoNoExiste_DebeRetornarNotFound() {
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = comentarioService.getComentariosByForo(FORO_ID);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(comentarioRepository, never()).getByForoIdAndActivo(any(), anyInt());
    }



    @Test
    void doComentario_DatosValidos_DebeCrearComentario() {
        configurarTokenUsuario(USUARIO_ID);
        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Nuevo comentario");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> {
            ComentarioEntity guardado = invocation.getArgument(0);
            guardado.setId(COMENTARIO_ID);
            return guardado;
        });

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.CREATED, response.getEstado());
        verify(comentarioRepository).save(any(ComentarioEntity.class));
    }

    @Test
    void doComentario_ForoNoExiste_DebeRetornarNotFound() {
        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Nuevo comentario");
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(usuarioRepository, never()).findById(any());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_UsuarioNoExiste_DebeRetornarBadRequest() {
        configurarTokenUsuario(USUARIO_ID);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Nuevo comentario");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.empty());
        
        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("Usuario no encontrado"));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_ContenidoVacio_DebeRetornarBadRequest() {
        configurarTokenUsuario(USUARIO_ID);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("   ");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("Contenido no puede estar vacío"));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_ForoInactivo_DebeRetornarBadRequest() {
        configurarTokenUsuario(USUARIO_ID);
        foro.setActivo(0);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Nuevo comentario");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("No se puede agregar comentarios a este foro"));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_ComentarioPadreNoExiste_DebeRetornarBadRequest() {
        configurarTokenUsuario(USUARIO_ID);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Respuesta");
        request.setComentarioPadreId(99L);

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
        
        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("Comentario padre no encontrado"));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_ComentarioPadreInactivo_DebeRetornarBadRequest() {
        configurarTokenUsuario(USUARIO_ID);

        ComentarioEntity padre = new ComentarioEntity();
        padre.setId(30L);
        padre.setActivo(0);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Respuesta");
        request.setComentarioPadreId(30L);

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(comentarioRepository.findById(30L)).thenReturn(Optional.of(padre));

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("No se puede agregar respuesta"));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void doComentario_RespuestaValida_DebeCrearComentarioHijo() {
        configurarTokenUsuario(USUARIO_ID);

        ComentarioEntity padre = new ComentarioEntity();
        padre.setId(30L);
        padre.setActivo(1);

        ComentarioRequestDTO request = new ComentarioRequestDTO();
        request.setContenido("Respuesta al comentario");
        request.setComentarioPadreId(30L);

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(comentarioRepository.findById(30L)).thenReturn(Optional.of(padre));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> {
            ComentarioEntity guardado = invocation.getArgument(0);
            guardado.setId(COMENTARIO_ID);
            return guardado;
        });

        ApiResponse<?> response = comentarioService.doComentario(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.CREATED, response.getEstado());
        verify(comentarioRepository).save(any(ComentarioEntity.class));
    }



    @Test
    void setComentario_DatosValidos_DebeActualizarComentario() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        ComentarioRequestOptionalDTO request = new ComentarioRequestOptionalDTO();
        request.setContenido("Comentario actualizado");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = comentarioService.setCometario(COMENTARIO_ID, request, httpRequest);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals("Comentario actualizado", comentario.getContenido());
        verify(comentarioRepository).save(comentario);
    }

    @Test
    void setComentario_ComentarioNoExiste_DebeRetornarNotFound() {
        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = comentarioService.setCometario(
            COMENTARIO_ID,
            new ComentarioRequestOptionalDTO(),
            httpRequest
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(foroRepository, never()).findById(any());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void setComentario_ForoNoExiste_DebeRetornarNotFound() {
        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = comentarioService.setCometario(
            COMENTARIO_ID,
            new ComentarioRequestOptionalDTO(),
            httpRequest
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void setComentario_OtroUsuario_DebeRetornarForbidden() {
        configurarToken(99L, "ROLE_USER");

        ComentarioRequestOptionalDTO request = new ComentarioRequestOptionalDTO();
        request.setContenido("Intento de modificación");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = comentarioService.setCometario(COMENTARIO_ID, request, httpRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void setComentario_AdminPuedeActualizarComentarioAjeno() {
        configurarToken(99L, "ROLE_ADMIN");

        ComentarioRequestOptionalDTO request = new ComentarioRequestOptionalDTO();
        request.setContenido("Actualizado por administrador");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = comentarioService.setCometario(COMENTARIO_ID, request, httpRequest);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals("Actualizado por administrador", comentario.getContenido());
    }

    @Test
    void setComentario_SinDatos_DebeRetornarConflict() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = comentarioService.setCometario(
            COMENTARIO_ID,
            new ComentarioRequestOptionalDTO(),
            httpRequest
        );
        assertEquals(HttpStatus.CONFLICT, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void setComentario_ContenidoVacio_DebeRetornarConflict() {
        configurarToken(USUARIO_ID, "ROLE_USER");
        ComentarioRequestOptionalDTO request = new ComentarioRequestOptionalDTO();
        request.setContenido("   ");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = comentarioService.setCometario(COMENTARIO_ID, request, httpRequest);
        assertEquals(HttpStatus.CONFLICT, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void setComentario_ActivoFalse_DebeDesactivarComentario() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        ComentarioRequestOptionalDTO request = new ComentarioRequestOptionalDTO();
        request.setActivo(false);

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = comentarioService.setCometario(COMENTARIO_ID, request, httpRequest);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(0, comentario.getActivo());
    }



    @Test
    void deleteComentario_DebeDesactivarComentario() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = comentarioService.deleteComentario(COMENTARIO_ID, httpRequest);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(0, comentario.getActivo());
        verify(comentarioRepository).save(comentario);
        verify(comentarioRepository, never()).deleteById(any());
    }

    @Test
    void deleteComentario_NoExiste_DebeRetornarNotFound() {
        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = comentarioService.deleteComentario(COMENTARIO_ID, httpRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void deleteComentario_OtroUsuario_DebeRetornarForbidden() {
        configurarToken(99L, "ROLE_USER");
        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));

        ApiResponse<?> response = comentarioService.deleteComentario(COMENTARIO_ID, httpRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void deleteComentario_ComentarioYaInactivo_DebeRetornarNotFound() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        comentario.setActivo(0);

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));

        ApiResponse<?> response = comentarioService.deleteComentario(COMENTARIO_ID, httpRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void deleteComentario_AdminPuedeDesactivarComentarioAjeno() {
        configurarToken(99L, "ROLE_ADMIN");

        when(comentarioRepository.findById(COMENTARIO_ID)).thenReturn(Optional.of(comentario));
        when(comentarioRepository.save(any(ComentarioEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = comentarioService.deleteComentario(COMENTARIO_ID, httpRequest);
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(0, comentario.getActivo());
    }
}
