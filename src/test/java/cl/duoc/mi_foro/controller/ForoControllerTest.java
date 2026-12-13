package cl.duoc.mi_foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import cl.duoc.mi_foro.dto.ForoRequestDTO;
import cl.duoc.mi_foro.dto.ForoRequestOptionalDTO;
import cl.duoc.mi_foro.dto.ForoResponseDTO;
import cl.duoc.mi_foro.service.ApiResponse;
import cl.duoc.mi_foro.service.ForoService;
import jakarta.servlet.http.HttpServletRequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(MockitoExtension.class)
class ForoControllerTest {

    @Mock
    private ForoService service;

    @InjectMocks
    private ForoController controller;

    private MockMvc mockMvc;

    private static final Long FORO_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getForos_DebeRetornarOk() throws Exception {
        when(service.getForos()).thenReturn(new ApiResponse<>(
            HttpStatus.OK,
            List.<ForoResponseDTO>of()
        ));

        mockMvc.perform(get("/api/mi-foro/foros")).andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(service).getForos();
    }

    @Test
    void getForos_SinResultados_DebeRetornarListaVacia() throws Exception {
        when(service.getForos()).thenReturn(new ApiResponse<>(
                HttpStatus.OK,
            List.<ForoResponseDTO>of()
        ));

        mockMvc.perform(get("/api/mi-foro/foros")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }



    @Test
    void getForo_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            null
        )).when(service).getForoById(FORO_ID);

        mockMvc.perform(get("/api/mi-foro/foros/{id}", FORO_ID)).andExpect(status().isOk());
        verify(service).getForoById(FORO_ID);
    }

    @Test
    void getForo_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Foro no encontrado"
        )).when(service).getForoById(FORO_ID);

        mockMvc.perform(get("/api/mi-foro/foros/{id}", FORO_ID)).andExpect(status().isNotFound()).andExpect(content().string("Foro no encontrado"));
    }



    @Test
    void doForo_DatosValidos_DebeRetornarCreated() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.CREATED,
            new ForoResponseDTO()
        )).when(service).doForo(
            any(ForoRequestDTO.class),
            any(HttpServletRequest.class)
        );

        String json = """
            {
                "titulo": "Nuevo foro",
                "contenido": "Contenido del foro",
                "categoriaId": 1,
                "estadoId": 1
            }
            """;

        mockMvc.perform(post("/api/mi-foro/foros").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
        verify(service).doForo(
            any(ForoRequestDTO.class),
            any(jakarta.servlet.http.HttpServletRequest.class)
        );
    }

    @Test
    void doForo_ErrorDeValidacion_DebeRetornarBadRequest() throws Exception {
        String json = """
            {
                "titulo": "",
                "contenido": "",
                "categoriaId": 1,
                "estadoId": 1
            }
            """;

        mockMvc.perform(post("/api/mi-foro/foros").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isBadRequest());

        verify(service, never()).doForo(
            any(ForoRequestDTO.class),
            any(jakarta.servlet.http.HttpServletRequest.class)
        );
    }



    @Test
    void setForo_DatosValidos_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            new ForoResponseDTO()
        )).when(service).setForo(
            eq(FORO_ID),
            any(ForoRequestOptionalDTO.class),
            any(HttpServletRequest.class)
        );

        String json = """
            {"titulo": "Título actualizado"}
            """;

        mockMvc.perform(put("/api/mi-foro/foros/{id}", FORO_ID).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());
        verify(service).setForo(
            eq(FORO_ID),
            any(ForoRequestOptionalDTO.class),
            any(jakarta.servlet.http.HttpServletRequest.class)
        );
    }

    @Test
    void setForo_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            List.of("Foro no encontrado")
        )).when(service).setForo(
            eq(FORO_ID),
            any(ForoRequestOptionalDTO.class),
            any(HttpServletRequest.class)
        );

        String json = """
            {"titulo": "Título actualizado"}
            """;

        mockMvc.perform(put("/api/mi-foro/foros/{id}", FORO_ID).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$[0]").value("Foro no encontrado"));
    }



    @Test
    void deleteForo_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            "Foro eliminado correctamente"
        )).when(service).deleteForo(FORO_ID, false);

        mockMvc.perform(delete("/api/mi-foro/foros/{id}", FORO_ID)).andExpect(status().isOk()).andExpect(content().string("Foro eliminado correctamente"));
        verify(service).deleteForo(FORO_ID, false);
    }

    @Test
    void deleteForo_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Foro no encontrado"
        )).when(service).deleteForo(FORO_ID, false);

        mockMvc.perform(delete("/api/mi-foro/foros/{id}", FORO_ID)).andExpect(status().isNotFound()).andExpect(content().string("Foro no encontrado"));
    }
    
}
