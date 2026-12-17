package dev.rentaltracker.infrastructure;

import java.sql.SQLException;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import dev.rentaltracker.repository.exception.RepositoryException;
import dev.rentaltracker.repository.exception.ConstraintViolationException;
import dev.rentaltracker.repository.exception.ConstraintViolationException.ConstraintType;
public class SqliteExceptionTranslatorTest {
    @Test
    void shouldTranslateUniqueViolation() {

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLiteException cause = new SQLiteException ("Test error", SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE);
        RepositoryException result = translator.translate(cause, "Creating user");

        assertInstanceOf(ConstraintViolationException.class, result );
        ConstraintViolationException violation = (ConstraintViolationException) result;
        assertEquals(ConstraintType.UNIQUE, violation.getType());
        assertSame(cause, violation.getCause());
        
    }

    @Test
    void shouldTranslateNotNullViolation(){

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLiteException cause = new SQLiteException("Test error", SQLiteErrorCode.SQLITE_CONSTRAINT_NOTNULL);
        RepositoryException result = translator.translate(cause, "Creating user");

        assertInstanceOf(ConstraintViolationException.class, result);
        ConstraintViolationException violation = (ConstraintViolationException) result;
        assertEquals(ConstraintType.NOT_NULL, violation.getType());
        assertSame(cause, violation.getCause());
}

    @Test
    void shouldTranslateCheckViolation(){

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLiteException cause = new SQLiteException("Test error", SQLiteErrorCode.SQLITE_CONSTRAINT_CHECK);
        RepositoryException result = translator.translate(cause, "Creating item");

        assertInstanceOf(ConstraintViolationException.class, result);
        ConstraintViolationException violation = (ConstraintViolationException) result;
        assertEquals(ConstraintType.CHECK, violation.getType());
        assertSame(cause, violation.getCause());
    }

    @Test
    void shouldTranslateForeignKeyViolation(){

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLiteException cause = new SQLiteException("Test error", SQLiteErrorCode.SQLITE_CONSTRAINT_FOREIGNKEY);
        RepositoryException result = translator.translate(cause, "Creating item");

        assertInstanceOf(ConstraintViolationException.class, result);
        ConstraintViolationException violation = (ConstraintViolationException) result;
        assertEquals(ConstraintType.FOREIGN_KEY, violation.getType());
        assertSame(cause, violation.getCause());
    }

    @Test
    void shouldTranslateUnknownSqliteError(){

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLiteException cause = new SQLiteException("Test error", SQLiteErrorCode.SQLITE_ERROR);
        RepositoryException result = translator.translate(cause, "Creating user");

        assertEquals(RepositoryException.class, result.getClass());
        assertEquals("Database error during: Creating user", result.getMessage());
        assertSame(cause, result.getCause());

    }

    @Test
    void shouldTranslateGeneralSqlException(){

        SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
        SQLException cause = new SQLException("Test error");
        RepositoryException result = translator.translate(cause, "Creating user");

        assertEquals(RepositoryException.class, result.getClass());
        assertEquals("Database error during: Creating user", result.getMessage());
        assertSame(cause, result.getCause());
    }
}
