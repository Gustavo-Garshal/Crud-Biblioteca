package com.gustavo.biblioteca.Service;

import com.gustavo.biblioteca.Entity.Livro;
import com.gustavo.biblioteca.Repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @InjectMocks
    private LivroService livroService;

    @Mock
    private LivroRepository livroRepository;

    private Livro livro;

    @BeforeEach
    void setUp() {
        livro = new Livro(
                1L,
                "Livro bao",
                "Autor bao",
                "1234567890123",
                BigDecimal.valueOf(19.99),
                LocalDate.of(2010, 10, 1)
        );
    }

    @Test
    void salvaComSucesso(){

        when(livroRepository.findByCodigoIsbn(livro.getCodigoIsbn())).thenReturn(null);
        when (livroRepository.save(livro)).thenReturn(livro);

        Livro livroSalvo = livroService.salvar(livro);

        assertAll("Verificação dos dados",
                () -> assertNotNull(livroSalvo),
                () -> assertEquals(1L, livroSalvo.getId()),
                () -> assertEquals(livro.getTitulo(), livroSalvo.getTitulo()),
                () -> assertEquals(livro.getAutor(), livroSalvo.getAutor()),
                () -> assertEquals(livro.getCodigoIsbn(), livroSalvo.getCodigoIsbn()),
                () -> assertEquals(livro.getPreco(), livroSalvo.getPreco()),
                () -> assertEquals(livro.getAnoPublicacao(), livroSalvo.getAnoPublicacao())
        );

        verify(livroRepository, times(1)).findByCodigoIsbn(livro.getCodigoIsbn());
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void salvarComErro() {

        when(livroRepository.findByCodigoIsbn(livro.getCodigoIsbn())).thenReturn(livro);

        assertThrows(RuntimeException.class, () -> livroService.salvar(livro));

        verify(livroRepository, only()).findByCodigoIsbn(livro.getCodigoIsbn());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void salvarComErroCampos() {

        livro.setTitulo(" ");
        livro.setAutor(" ");
        livro.setCodigoIsbn("             "); //13 espaços
        livro.setAnoPublicacao(null);
        livro.setPreco(null);

        when(livroRepository.findByCodigoIsbn(livro.getCodigoIsbn())).thenReturn(null);

        assertThrows(RuntimeException.class, () -> livroService.salvar(livro));

        verify(livroRepository, only()).findByCodigoIsbn(livro.getCodigoIsbn());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void buscarPorIdSucesso() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));

        Livro livroBuscado = livroService.buscarPorId(livro.getId());

        assertAll("Verificar retorno",
                () -> assertNotNull(livroBuscado),
                () -> assertEquals(livroBuscado.getId(), livro.getId()),
                () -> assertEquals(livroBuscado.getTitulo(), livro.getTitulo()),
                () -> assertEquals(livroBuscado.getAutor(), livro.getAutor()),
                () -> assertEquals(livroBuscado.getCodigoIsbn(), livro.getCodigoIsbn()),
                () -> assertEquals(livroBuscado.getPreco(), livro.getPreco()),
                () -> assertEquals(livroBuscado.getAnoPublicacao(), livro.getAnoPublicacao()));

        verify(livroRepository, only()).findById(livro.getId());
    }

    @Test
    void buscarPorIdErro() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> livroService.buscarPorId(livro.getId()));

        verify(livroRepository, only()).findById(livro.getId());
    }

    @Test
    void buscarTodosSucesso() {
        when(livroRepository.findAll()).thenReturn(List.of(livro));

        List<Livro> livros = livroService.buscarTodos();

        assertAll("Valida lista",
                () -> assertNotNull(livros),
                () -> assertEquals(1, livros.size()),
                () -> assertEquals(livro.getId(), livros.getFirst().getId()),
                () -> assertEquals(livro.getTitulo(), livros.getFirst().getTitulo()));

        verify(livroRepository, only()).findAll();
    }

    @Test
    void buscarTodosErro() {
        when(livroRepository.findAll()).thenReturn(Collections.emptyList());

        List<Livro> livros = livroService.buscarTodos();

        assertNotNull(livros);
        assertTrue(livros.isEmpty());

        verify(livroRepository, only()).findAll();
    }

    @Test
    void atualizarSucesso(){

        Livro livroOld = new Livro(
                1L,
                "titulo old",
                "autor old",
                "1234567892222",
                BigDecimal.valueOf(1),
                LocalDate.of(2010,1,1));

        when(livroRepository.findById(livroOld.getId())).thenReturn(Optional.of(livroOld));
        when(livroRepository.save(livroOld)).thenReturn(livroOld);

        Livro livroAtt = livroService.atualizar(livroOld.getId(), livro);

        assertAll("Valida atualização",
                () -> assertNotNull(livroAtt),
                () -> assertEquals(livro.getId(), livroAtt.getId()),
                () -> assertEquals(livro.getTitulo(), livroAtt.getTitulo()),
                () -> assertEquals(livro.getAutor(), livroAtt.getAutor()),
                () -> assertEquals(livro.getCodigoIsbn(), livroAtt.getCodigoIsbn()),
                () -> assertEquals(livro.getPreco(), livroAtt.getPreco()),
                () -> assertEquals(livro.getAnoPublicacao(), livroAtt.getAnoPublicacao()));

        verify(livroRepository, times(1)).findById(livroOld.getId());
        verify(livroRepository, times(1)).save(livroOld);
    }

    @Test
    void atualizarErro(){
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> livroService.atualizar(livro.getId(), livro));

        verify(livroRepository, only()).findById(livro.getId());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deletarSucesso(){
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));

        assertDoesNotThrow(() -> livroService.deletar(livro.getId()));

        verify(livroRepository, times(1)).findById(livro.getId());
        verify(livroRepository, times(1)).delete(livro);
    }

    @Test
    void deletarErro(){
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> livroService.deletar(livro.getId()));

        verify(livroRepository, only()).findById(livro.getId());
        verify(livroRepository, never()).delete(any(Livro.class));
    }
}
