package cl.duoc.mi_foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import cl.duoc.mi_foro.dto.ComentarioRequestDTO;
import cl.duoc.mi_foro.dto.ComentarioRequestOptionalDTO;
import cl.duoc.mi_foro.service.ApiResponse;
import cl.duoc.mi_foro.service.ComentarioService;
import jakarta.servlet.http.HttpServletRequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@ExtendWith(MockitoExtension.class)
class ComentarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ComentarioService service;

    @InjectMocks
    private ComentarioController controller;

    private static final Long FORO_ID = 1L;
    private static final Long COMENTARIO_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }


    @Test
    void getComentariosForo_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            java.util.List.of()
        )).when(service).getComentariosByForo(FORO_ID);

        mockMvc.perform(get("/api/mi-foro/foros/{foroId}/comentarios", FORO_ID)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void getComentariosForo_ForoNoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Foro no encontrado"
        )).when(service).getComentariosByForo(FORO_ID);

        mockMvc.perform(get("/api/mi-foro/foros/{foroId}/comentarios", FORO_ID)).andExpect(status().isNotFound()).andExpect(content().string("Foro no encontrado"));
    }



    @Test
    void doComentario_DebeRetornarCreated() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.CREATED,
            "Comentario creado correctamente"
        )).when(service).doComentario(
            eq(FORO_ID),
            any(ComentarioRequestDTO.class),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(post("/api/mi-foro/foros/{foroId}/comentarios", FORO_ID)
            .contentType("application/json")
            .content("""
                {
                    "contenido": "Este es un comentario"
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(content().string("Comentario creado correctamente"));
    }

    @Test
    void doComentario_ForoNoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Foro no encontrado"
        )).when(service).doComentario(
            eq(FORO_ID),
            any(ComentarioRequestDTO.class),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(post("/api/mi-foro/foros/{foroId}/comentarios", FORO_ID)
            .contentType("application/json")
            .content("""
                {
                    "contenido": "Este es un comentario"
                }
                """))
        .andExpect(status().isNotFound())
        .andExpect(content().string("Foro no encontrado"));
    }



    @Test
    void setComentario_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            "Comentario actualizado correctamente"
        )).when(service).setCometario(
            eq(COMENTARIO_ID),
            any(ComentarioRequestOptionalDTO.class),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(put("/api/mi-foro/comentarios/{id}", COMENTARIO_ID)
            .contentType("application/json")
            .content("""
                {
                    "contenido": "Comentario actualizado"
                }
                """))
        .andExpect(status().isOk())
        .andExpect(content().string("Comentario actualizado correctamente"));
    }

    @Test
    void setComentario_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Comentario no encontrado"
        )).when(service).setCometario(
            eq(COMENTARIO_ID),
            any(ComentarioRequestOptionalDTO.class),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(put("/api/mi-foro/comentarios/{id}", COMENTARIO_ID)
            .contentType("application/json")
            .content("""
                {
                    "contenido": "Comentario actualizado"
                }
                """))
        .andExpect(status().isNotFound())
        .andExpect(content().string("Comentario no encontrado"));
    }



    @Test
    void deleteComentario_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            "Comentario eliminado correctamente"
        )).when(service).deleteComentario(
            eq(COMENTARIO_ID),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(delete("/api/mi-foro/comentarios/{id}", COMENTARIO_ID)).andExpect(status().isOk()).andExpect(content().string("Comentario eliminado correctamente"));
    }

    @Test
    void deleteComentario_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Comentario no encontrado"
        )).when(service).deleteComentario(
            eq(COMENTARIO_ID),
            any(HttpServletRequest.class)
        );

        mockMvc.perform(delete("/api/mi-foro/comentarios/{id}", COMENTARIO_ID)).andExpect(status().isNotFound()).andExpect(content().string("Comentario no encontrado"));
    }
    
}
