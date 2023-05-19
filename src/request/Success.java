package request;

public class Success extends Result {
    public Success() {
        super();
        resultType = ResultType.SUCCESS;
    }
    public Success(String message) {
        super(message);
        resultType = ResultType.SUCCESS;
    }
}