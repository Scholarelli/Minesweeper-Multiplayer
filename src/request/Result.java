package request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class Result extends Message {
    @JsonProperty("result_type")
    public ResultType resultType;
    public String message;

    Result() {

    }
    Result(String message) {
        this.message = message;
    }

    public ResultType getResultType() {
        return resultType;
    }

    public void setResultType(ResultType resultType) {
        this.resultType = resultType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @JsonIgnore
    public boolean isSuccess() {
        return resultType == ResultType.SUCCESS;
    }
}