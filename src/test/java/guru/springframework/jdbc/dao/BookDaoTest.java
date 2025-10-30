package guru.springframework.jdbc.dao;

import guru.springframework.jdbc.domain.Author;
import guru.springframework.jdbc.domain.Book;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("local")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ComponentScan(basePackages = {"guru.springframework.jdbc.dao"})
class BookDaoTest {
    @Autowired
    BookDao bookDao;

    @Autowired
    AuthorDao authorDao;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setIsbn("1234567890");
        book.setPublisher("Publisher");
        book.setTitle("Spring in Action");
        book.setAuthorId(authorDao.findByName("Craig", "Walls").getId());
    }

    @AfterEach
    void cleanUp() {
        book = null;
    }

    @Test
    void testGetBookById() {
        Book bookById = bookDao.getById(1L);

        assertThat(bookById).isNotNull();
    }

    @Test
    void testSaveBook() {
        Book savedBook = bookDao.saveNewBook(book);

        assertThat(savedBook.getId()).isNotNull();
    }

    @Test
    void testUpdateBook() {
        Book savedBook = bookDao.saveNewBook(book);
        savedBook.setTitle("Spring in Action - Updated");

        Book updatedBook = bookDao.updateBook(savedBook);

        assertThat(updatedBook.getTitle()).isEqualTo("Spring in Action - Updated");
    }

    @Test
    void testDeleteBook() {
        Book savedBook = bookDao.saveNewBook(book);
        Long bookId = savedBook.getId();

        bookDao.deleteBookById(bookId);

        assertThrows(EmptyResultDataAccessException.class, () ->{
            bookDao.getById(bookId);
        });
    }

    @Test
    void testFindByTitle() {
        Book savedBook = bookDao.saveNewBook(book);
        Book foundBook = bookDao.findByTitle(savedBook.getTitle());
        assertThat(foundBook).isNotNull();
        assertThat(foundBook.getTitle()).isEqualTo(savedBook.getTitle());
    }
}