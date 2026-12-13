package cl.duoc.mi_foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
import cl.duoc.mi_foro.dto.ForoRequestDTO;
import cl.duoc.mi_foro.dto.ForoRequestOptionalDTO;
import cl.duoc.mi_foro.dto.ForoResponseDTO;
import cl.duoc.mi_foro.entity.CategoriaEntity;
import cl.duoc.mi_foro.entity.EstadoForoEntity;
import cl.duoc.mi_foro.entity.ForoEntity;
import cl.duoc.mi_foro.entity.UsuarioEntity;
import cl.duoc.mi_foro.jwt.JwtUtil;
import cl.duoc.mi_foro.repository.CategoriaRepository;
import cl.duoc.mi_foro.repository.ComentarioRepository;
import cl.duoc.mi_foro.repository.EstadoForoRepository;
import cl.duoc.mi_foro.repository.ForoRepository;
import cl.duoc.mi_foro.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class ForoServiceTest {

    @Mock
    private ForoRepository foroRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private EstadoForoRepository estadoForoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest httpRequest;

    @InjectMocks
    private ForoService foroService;

    private UsuarioEntity usuario;
    private CategoriaEntity categoria;
    private EstadoForoEntity estado;
    private ForoEntity foro;

    private static final Long USUARIO_ID = 1L;
    private static final Long FORO_ID = 1L;
    private static final Long CATEGORIA_ID = 1L;
    private static final Long ESTADO_ID = 1L;
    private static final String TOKEN = "token-prueba";

    @BeforeEach
    void setUp() {
        usuario = new UsuarioEntity();
        usuario.setId(USUARIO_ID);
        usuario.setUsuario("usuario1");

        categoria = new CategoriaEntity();
        categoria.setId(CATEGORIA_ID);
        categoria.setNombre("Cat. prueba");

        estado = new EstadoForoEntity();
        estado.setId(ESTADO_ID);
        estado.setNombre("PUBLICADO");

        foro = new ForoEntity();
        foro.setId(FORO_ID);
        foro.setTitulo("Título de prueba");
        foro.setContenido("Contenido de prueba");
        foro.setFecha(LocalDateTime.now());
        foro.setFechaActualizacion(LocalDateTime.now());
        foro.setUsuario(usuario);
        foro.setCategoria(categoria);
        foro.setEstado(estado);
        foro.setActivo(1);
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
    void getForos_DebeRetornarForosActivos() {
        when(foroRepository.findByActivo(1)).thenReturn(List.of(foro));
        ApiResponse<List<ForoResponseDTO>> response = foroService.getForos();

        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(1, response.getRespuesta().size());
        assertEquals("Título de prueba", response.getRespuesta().get(0).getTitulo());
        verify(foroRepository).findByActivo(1);
    }

    @Test
    void getForos_SinForos_DebeRetornarListaVacia() {
        when(foroRepository.findByActivo(1)).thenReturn(List.of());
        ApiResponse<List<ForoResponseDTO>> response = foroService.getForos();

        assertEquals(HttpStatus.OK, response.getEstado());
        assertTrue(response.getRespuesta().isEmpty());
    }

    @Test
    void getForoById_DebeRetornarForo() {
        when(foroRepository.findByIdAndActivo(FORO_ID, 1)).thenReturn(Optional.of(foro));
        ApiResponse<?> response = foroService.getForoById(FORO_ID);

        assertEquals(HttpStatus.OK, response.getEstado());
        verify(foroRepository).findByIdAndActivo(FORO_ID, 1);
    }

    @Test
    void getForoById_NoExiste_DebeRetornarNotFound() {
        when(foroRepository.findByIdAndActivo(FORO_ID, 1)).thenReturn(Optional.empty());
        ApiResponse<?> response = foroService.getForoById(FORO_ID);

        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        assertEquals(List.of("Foro no encontrado"), response.getRespuesta());
    }

    

    @Test
    void doForo_DatosValidos_DebeCrearForo() {
        // configurarToken(USUARIO_ID, "ROLE_USER");
        configurarTokenUsuario(USUARIO_ID);

        ForoRequestDTO request = new ForoRequestDTO();
        request.setTitulo("Nuevo foro");
        request.setContenido("Contenido nuevo");
        request.setCategoriaId(CATEGORIA_ID);
        request.setEstadoId(ESTADO_ID);

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(categoriaRepository.findById(CATEGORIA_ID)).thenReturn(Optional.of(categoria));
        when(estadoForoRepository.findById(ESTADO_ID)).thenReturn(Optional.of(estado));
        when(foroRepository.save(any(ForoEntity.class))).thenAnswer(invocation -> {
            ForoEntity guardado = invocation.getArgument(0);
            guardado.setId(FORO_ID);
            return guardado;
        });

        ApiResponse<?> response = foroService.doForo(request, httpRequest);
        assertEquals(HttpStatus.CREATED, response.getEstado());
        verify(foroRepository).save(any(ForoEntity.class));
    }

    @Test
    void doForo_UsuarioNoExiste_DebeRetornarBadRequest() {
        // configurarToken(USUARIO_ID, "ROLE_USER");
        configurarTokenUsuario(USUARIO_ID);

        ForoRequestDTO request = new ForoRequestDTO();
        request.setTitulo("Nuevo foro");
        request.setContenido("Contenido");
        request.setCategoriaId(CATEGORIA_ID);
        request.setEstadoId(ESTADO_ID);

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.empty());
        when(categoriaRepository.findById(CATEGORIA_ID)).thenReturn(Optional.of(categoria));
        when(estadoForoRepository.findById(ESTADO_ID)).thenReturn(Optional.of(estado));

        ApiResponse<?> response = foroService.doForo(request, httpRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("usuario no encontrado"));
        verify(foroRepository, never()).save(any());
    }

    @Test
    void doForo_TituloVacio_DebeRetornarBadRequest() {
        // configurarToken(USUARIO_ID, "ROLE_USER");
        configurarTokenUsuario(USUARIO_ID);

        ForoRequestDTO request = new ForoRequestDTO();
        request.setTitulo("   ");
        request.setContenido("Contenido");
        request.setCategoriaId(CATEGORIA_ID);
        request.setEstadoId(ESTADO_ID);

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(categoriaRepository.findById(CATEGORIA_ID)).thenReturn(Optional.of(categoria));
        when(estadoForoRepository.findById(ESTADO_ID)).thenReturn(Optional.of(estado));

        ApiResponse<?> response = foroService.doForo(request, httpRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        assertTrue(((List<?>) response.getRespuesta()).contains("Título no puede estar vacío"));
        verify(foroRepository, never()).save(any());
    }

    @Test
    void doForo_CategoriaYEstadoNoExisten_DebeRetornarErrores() {
        // configurarToken(USUARIO_ID, "ROLE_USER");
        configurarTokenUsuario(USUARIO_ID);

        ForoRequestDTO request = new ForoRequestDTO();
        request.setTitulo("Nuevo foro");
        request.setContenido("Contenido");
        request.setCategoriaId(CATEGORIA_ID);
        request.setEstadoId(ESTADO_ID);

        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(usuario));
        when(categoriaRepository.findById(CATEGORIA_ID)).thenReturn(Optional.empty());
        when(estadoForoRepository.findById(ESTADO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = foroService.doForo(request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        List<?> errores = (List<?>) response.getRespuesta();

        assertTrue(errores.contains("Categoría no encontrada"));
        assertTrue(errores.contains("Estado no encontrado"));
        verify(foroRepository, never()).save(any());
    }


    @Test
    void setForo_DatosValidos_DebeActualizarForo() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        ForoRequestOptionalDTO request = new ForoRequestOptionalDTO();
        request.setTitulo("Título actualizado");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(foroRepository.save(any(ForoEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = foroService.setForo(FORO_ID, request, httpRequest);

        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals("Título actualizado", foro.getTitulo());
        verify(foroRepository).save(foro);
    }

    @Test
    void setForo_ForoNoExiste_DebeRetornarNotFound() {
        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.empty());

        ApiResponse<?> response = foroService.setForo(FORO_ID, new ForoRequestOptionalDTO(), httpRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        verify(foroRepository, never()).save(any());
    }

    @Test
    void setForo_SinDatos_DebeRetornarConflict() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = foroService.setForo(
            FORO_ID,
            new ForoRequestOptionalDTO(),
            httpRequest
        );

        assertEquals(HttpStatus.CONFLICT, response.getEstado());
        verify(foroRepository, never()).save(any());
    }

    @Test
    void setForo_TituloVacio_DebeRetornarBadRequest() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        ForoRequestOptionalDTO request = new ForoRequestOptionalDTO();
        request.setTitulo(" ");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = foroService.setForo(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getEstado());
        verify(foroRepository, never()).save(any());
    }

    @Test
    void setForo_ActualizaEstadoCategoriaYActivo() {
        configurarToken(USUARIO_ID, "ROLE_USER");

        EstadoForoEntity nuevoEstado = new EstadoForoEntity();
        nuevoEstado.setId(2L);
        nuevoEstado.setNombre("BORRADOR");

        CategoriaEntity nuevaCategoria = new CategoriaEntity();
        nuevaCategoria.setId(3L);
        nuevaCategoria.setNombre("Tecnología");

        ForoRequestOptionalDTO request = new ForoRequestOptionalDTO();
        request.setEstadoId(2L);
        request.setCategoriaId(3L);
        request.setActivo(false);

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(estadoForoRepository.findById(2L)).thenReturn(Optional.of(nuevoEstado));
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(nuevaCategoria));
        when(foroRepository.save(any(ForoEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = foroService.setForo(FORO_ID, request, httpRequest);

        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(2L, foro.getEstado().getId());
        assertEquals(3L, foro.getCategoria().getId());
        assertEquals(0, foro.getActivo());
    }

    @Test
    void setForo_OtroUsuarioSinPermiso_DebeRetornarForbidden() {
        configurarToken(99L, "ROLE_USER");

        ForoRequestOptionalDTO request = new ForoRequestOptionalDTO();
        request.setTitulo("Título actualizado");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));

        ApiResponse<?> response = foroService.setForo(FORO_ID, request, httpRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getEstado());
        verify(foroRepository, never()).save(any());
    }

    @Test
    void setForo_AdminPuedeActualizarForoAjeno() {
        configurarToken(99L, "ROLE_ADMIN");

        ForoRequestOptionalDTO request = new ForoRequestOptionalDTO();
        request.setTitulo("Actualizado por admin");

        when(foroRepository.findById(FORO_ID)).thenReturn(Optional.of(foro));
        when(foroRepository.save(any(ForoEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApiResponse<?> response = foroService.setForo(FORO_ID, request, httpRequest);

        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals("Actualizado por admin", foro.getTitulo());
    }



    @Test
    void deleteForo_DebeEliminarForo() {

        when(foroRepository.findById(FORO_ID))
                .thenReturn(Optional.of(foro));

        ApiResponse<?> response = foroService.deleteForo(FORO_ID, false);

        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(List.of("Foro eliminado"), response.getRespuesta());

        verify(comentarioRepository).desvincularComentarios(FORO_ID);
        verify(comentarioRepository).eliminarPorForo(FORO_ID);
        verify(foroRepository).deleteById(FORO_ID);
    }

    @Test
    void deleteForo_DebeRetornarNotFound() {

        when(foroRepository.findById(FORO_ID))
                .thenReturn(Optional.empty());

        ApiResponse<?> response = foroService.deleteForo(FORO_ID, false);

        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        assertEquals(List.of("Foro no encontrado"), response.getRespuesta());

        verify(comentarioRepository, never()).desvincularComentarios(anyLong());
        verify(comentarioRepository, never()).eliminarPorForo(anyLong());
        verify(foroRepository, never()).deleteById(anyLong());
    }
}
