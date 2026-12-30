package exception;

public class StockOutException extends Exception {

    public StockOutException() {
        super("Stock insuffisant pour cette opération !");
    }

    public StockOutException(String message) {
        super(message);
    }
}
