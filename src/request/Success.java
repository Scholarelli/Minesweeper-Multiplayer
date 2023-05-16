package request;

public class Success extends Result {
    Success() {
        super();
        resultType = ResultType.SUCCESS;
    }
    Success(String message) {
        super(message);
        resultType = ResultType.SUCCESS;
    }
}