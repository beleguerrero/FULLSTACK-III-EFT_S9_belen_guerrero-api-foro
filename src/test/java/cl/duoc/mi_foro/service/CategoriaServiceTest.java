package cl.duoc.mi_foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import cl.duoc.mi_foro.dto.CategoriaResponseDTO;
import cl.duoc.mi_foro.entity.CategoriaEntity;
import cl.duoc.mi_foro.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private CategoriaEntity categoria;

    private static final Long CATEGORIA_ID = 1L;

    @BeforeEach
    void setUp() {
        categoria = new CategoriaEntity();
        categoria.setId(CATEGORIA_ID);
        categoria.setNombre("Cat. prueba");
        categoria.setActivo(1);
    }


    @Test
    void getCategorias_DebeRetornarCategoriasActivas() {
        when(categoriaRepository.findByActivo(1)).thenReturn(List.of(categoria));

        ApiResponse<List<CategoriaResponseDTO>> response = categoriaService.getCategorias();
        assertEquals(HttpStatus.OK, response.getEstado());
        assertEquals(1, response.getRespuesta().size());
        assertEquals("Cat. prueba", response.getRespuesta().get(0).getNombre());
        verify(categoriaRepository).findByActivo(1);
    }

    @Test
    void getCategorias_SinCategorias_DebeRetornarListaVacia() {
        when(categoriaRepository.findByActivo(1)).thenReturn(List.of());

        ApiResponse<List<CategoriaResponseDTO>> response = categoriaService.getCategorias();
        assertEquals(HttpStatus.OK, response.getEstado());
        assertTrue(response.getRespuesta().isEmpty());
    }



    @Test
    void getCategoriaById_DebeRetornarCategoria() {
        when(categoriaRepository.findByIdAndActivo(CATEGORIA_ID, 1)).thenReturn(Optional.of(categoria));

        ApiResponse<?> response = categoriaService.getCategoriaById(CATEGORIA_ID);
        assertEquals(HttpStatus.OK, response.getEstado());
        verify(categoriaRepository).findByIdAndActivo(CATEGORIA_ID, 1);
    }

    @Test
    void getCategoriaById_NoExiste_DebeRetornarNotFound() {
        when(categoriaRepository.findByIdAndActivo(CATEGORIA_ID, 1)).thenReturn(Optional.empty());

        ApiResponse<?> response = categoriaService.getCategoriaById(CATEGORIA_ID);
        assertEquals(HttpStatus.NOT_FOUND, response.getEstado());
        assertEquals(
            List.of("Categoría no encontrada"),
            response.getRespuesta()
        );
    }
    
}
