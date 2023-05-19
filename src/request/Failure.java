package request;

public class Failure extends Result {
    public Failure() {
        super();
        resultType = ResultType.FAILURE;
    }
    public Failure(String message) {
        super(message);
        resultType = ResultType.FAILURE;
    }
}