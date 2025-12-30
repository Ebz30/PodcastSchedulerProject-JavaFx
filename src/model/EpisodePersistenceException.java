package model;

public class EpisodePersistenceException extends Exception {
    public EpisodePersistenceException(String message) {
        super(message);
    }

    public EpisodePersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}