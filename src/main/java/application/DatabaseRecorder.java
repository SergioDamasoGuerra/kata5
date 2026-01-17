package application;

import io.Recorder;
import model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

public class DatabaseRecorder  implements Recorder {

    private final Connection connection;
    private final PreparedStatement statement;

    public DatabaseRecorder(Connection connection) throws SQLException {
        this.connection = connection;
        this.createTableIfNotExists();
        this.statement = connection.prepareStatement("INSERT INTO movies (title, year, duration) VALUES (?, ?, ?)");
    }

    @Override
    public void put(Stream<Movie> movies) {
        try{
            movies.forEach(this::record);
            connection.commit();
        }
        catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    private void record(Movie movie) {
        try{
            write(movie);
            executeBatchIfRequired();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    private int cont = 0;
    private void executeBatchIfRequired() throws SQLException {
        if(++cont % 10000 == 0) statement.executeBatch();
    }

    private void write(Movie movie) throws SQLException {
        statement.setString(1, movie.title());
        statement.setInt(2, movie.year());
        statement.setInt(3, movie.duration());
        statement.addBatch();
    }

    private void createTableIfNotExists() throws SQLException {
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS movies (title TEXT, year INTEGER, duration INTEGER)");
    }

}
