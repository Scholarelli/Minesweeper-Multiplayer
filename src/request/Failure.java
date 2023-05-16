package request;

public class Failure extends Result {
    Failure() {
        super();
        resultType = ResultType.FAILURE;
    }
    Failure(String message) {
        super(message);
        resultType = ResultType.FAILURE;
    }
}