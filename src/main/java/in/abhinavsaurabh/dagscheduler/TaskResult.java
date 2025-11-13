package in.abhinavsaurabh.dagscheduler;

public class TaskResult
{
    private final String id;
    private final boolean success;
    private final Object payload;
    private final String message;

    public TaskResult(String id, boolean success, Object payload, String message)
    {
        this.id = id;
        this.success = success;
        this.payload = payload;
        this.message = message;
    }

    public String getId()
    {
        return id;
    }

    public boolean isSuccess()
    {
        return success;
    }

    public Object getPayload()
    {
        return payload;
    }

    public String getMessage()
    {
        return message;
    }
}
