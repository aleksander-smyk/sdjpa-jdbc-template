package guru.springframework.jdbc.dao;

import guru.springframework.jdbc.domain.Author;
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
@ComponentScan(basePackages = {"guru.springframework.jdbc.dao"})
@ActiveProfiles("local")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AuthorDaoTest {
    @Autowired
    AuthorDao authorDao;

    @Test
    void testGetById() {
        Author author = authorDao.getById(1L);
        assertThat(author).isNotNull();
    }

    @Test
    void testFindByName() {
        Author author = authorDao.findByName("Craig", "Walls");
        assertThat(author).isNotNull();
    }

    @Test
    void testSveNewAuthor() {
        Author author = new Author();
        author.setFirstName("Aleksander");
        author.setLastName("Kowalski");
        Author savedAuthor = authorDao.saveNewAuthor(author);
        assertThat(savedAuthor).isNotNull();
    }

    @Test
    void updateAuthor() {
        Author author = new Author();
        author.setFirstName("Dominika");
        author.setLastName("K");

        Author newAuthor=authorDao.saveNewAuthor(author);

        newAuthor.setLastName("Kowalska");

        Author newUpdatedAuthor = authorDao.updateAuthor(newAuthor);

        assertThat(newUpdatedAuthor.getLastName()).isEqualTo("Kowalska");
    }

    @Test
    void deleteAuthorById() {
        Author author = new Author();
        author.setFirstName("Aleksander");
        author.setLastName("Kowalski");
        Author saved = authorDao.saveNewAuthor(author);
        Long authorId = saved.getId();

        authorDao.deleteAuthorById(authorId);

        assertThrows(EmptyResultDataAccessException.class, () ->{
            authorDao.getById(saved.getId());
        });
    }
}