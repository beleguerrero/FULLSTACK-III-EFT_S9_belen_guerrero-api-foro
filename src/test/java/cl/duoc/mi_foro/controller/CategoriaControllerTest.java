package cl.duoc.mi_foro.controller;

import static org.mockito.Mockito.doReturn;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import cl.duoc.mi_foro.dto.CategoriaResponseDTO;
import cl.duoc.mi_foro.service.ApiResponse;
import cl.duoc.mi_foro.service.CategoriaService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {
    
    private MockMvc mockMvc;

    @Mock
    private CategoriaService service;

    @InjectMocks
    private CategoriaController controller;

    private static final Long CATEGORIA_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }


     @Test
    void getCategorias_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<List<CategoriaResponseDTO>>(
            HttpStatus.OK,
            List.of()
        )).when(service).getCategorias();

        mockMvc.perform(get("/api/mi-foro/categorias")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void getCategorias_ListaVacia_DebeRetornarOk() throws Exception {
        doReturn(new ApiResponse<List<CategoriaResponseDTO>>(
            HttpStatus.OK,
            List.of()
        )).when(service).getCategorias();

        mockMvc.perform(get("/api/mi-foro/categorias")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }



    @Test
    void getCategoria_DebeRetornarOk() throws Exception {
        CategoriaResponseDTO categoria = new CategoriaResponseDTO();
        categoria.setId(CATEGORIA_ID);
        categoria.setNombre("Tecnología");

        doReturn(new ApiResponse<>(
            HttpStatus.OK,
            categoria
        )).when(service).getCategoriaById(CATEGORIA_ID);

        mockMvc.perform(get("/api/mi-foro/categorias/{id}", CATEGORIA_ID)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.nombre").value("Tecnología"));
    }

    @Test
    void getCategoria_NoExiste_DebeRetornarNotFound() throws Exception {
        doReturn(new ApiResponse<>(
            HttpStatus.NOT_FOUND,
            "Categoría no encontrada"
        )).when(service).getCategoriaById(CATEGORIA_ID);

        mockMvc.perform(get("/api/mi-foro/categorias/{id}", CATEGORIA_ID)).andExpect(status().isNotFound()).andExpect(content().string("Categoría no encontrada"));
    }
}
