// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure;

import java.sql.SQLException;

import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;
import dev.rentaltracker.repository.exception.ConstraintViolationException;
import dev.rentaltracker.repository.exception.ConstraintViolationException.ConstraintType;
import dev.rentaltracker.repository.exception.RepositoryException;

public final class SqliteExceptionTranslator {
    public RepositoryException translate(SQLException cause, String operation) {
        // TODO: Map SQLite failure to DatabaseOpenException,
        if(cause instanceof SQLiteException){
            SQLiteException sqliteException = (SQLiteException) cause;
            SQLiteErrorCode code = sqliteException.getResultCode();

            if(code == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE){
                ConstraintViolationException unique = new ConstraintViolationException(ConstraintType.UNIQUE, "This value already exists" , sqliteException);
                return unique;
            }

            if(code == SQLiteErrorCode.SQLITE_CONSTRAINT_NOTNULL){
                ConstraintViolationException notnull = new ConstraintViolationException(ConstraintType.NOT_NULL, "Required value is missing", sqliteException);
                return notnull;
            }

            if(code == SQLiteErrorCode.SQLITE_CONSTRAINT_CHECK){
                ConstraintViolationException check = new ConstraintViolationException(ConstraintType.CHECK, "Invalid value", sqliteException);
                return check;
            }

            if(code == SQLiteErrorCode.SQLITE_CONSTRAINT_FOREIGNKEY){
                ConstraintViolationException foreignkey = new ConstraintViolationException(ConstraintType.FOREIGN_KEY, "Referenced record does not exist", sqliteException);
                return foreignkey;
            }

        }
        // ConstraintViolationException with correct subtype, or MappingException.
        // Not-found cases require an explicit check when no row is returned.
        RepositoryException repositoryException = new RepositoryException("Database error during: " + operation, cause);
        return repositoryException;
    }
}
