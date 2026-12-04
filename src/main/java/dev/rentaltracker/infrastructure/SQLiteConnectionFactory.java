// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure;

import dev.rentaltracker.repository.exception.DatabaseOpenException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public final class SQLiteConnectionFactory {
    public Connection open(String jdbcUrl) throws SQLException {
        // TODO: Open using DriverManager; enable PRAGMA foreign_keys = ON
        Connection connection;

        try{
            connection = DriverManager.getConnection(jdbcUrl);
        }catch(SQLException e){
            throw new DatabaseOpenException("Failed to open database", e);
        }
        
        try (Statement statement = connection.createStatement()){
            statement.execute("PRAGMA foreign_keys = ON");
        }catch(SQLException e){
            
            try {
                connection.close();
            }catch (SQLException closeError){
                e.addSuppressed(closeError);
            }
                throw new DatabaseOpenException("Failed to configure database connection", e);
        }
        // on EVE   RY connection; report connection failures as typed exceptions.
        return connection;
    }
}
