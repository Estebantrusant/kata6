package software.ulpgc.kata6.application;

import software.ulpgc.kata6.architecture.model.Movie;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:movies.db");
        checkDatabase(connection);
        System.out.println("Starting Web Service on http://localhost:8080/histogram");
        new MovieWebService(new DatabaseStore(connection)).execute();
    }

    private static void checkDatabase(Connection connection) throws SQLException {
        boolean exists = connection.getMetaData()
                .getTables(null, null, "movies", null)
                .next();
        if (!exists) {
            System.out.println("Database empty. Importing from remote source...");
            importIfNeededInto(connection);
        }
    }

    private static void importIfNeededInto(Connection connection) throws SQLException {
        Stream<Movie> movies = new RemoteStore(MovieDeserializer::fromTsv).movies();
        connection.setAutoCommit(false);
        new DatabaseRecorder(connection).record(movies);
        connection.commit();
        System.out.println("Import finished successfully");
    }
}