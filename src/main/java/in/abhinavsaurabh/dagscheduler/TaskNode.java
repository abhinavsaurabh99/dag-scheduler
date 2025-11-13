package in.abhinavsaurabh.dagscheduler;

import java.util.*;
import java.util.concurrent.Callable;

/**
 * Represents a node (task) in a DAG.
 */
public class TaskNode implements Callable<TaskResult>
{
    private final String id;
    private final Callable<TaskResult> action;
    private final List<String> dependsOn;
    private final Map<String, Object> params;

    public TaskNode(String id, Callable<TaskResult> action, List<String> dependsOn)
    {
        this(id, action, dependsOn, Collections.emptyMap());
    }

    public TaskNode(String id, Callable<TaskResult> action, List<String> dependsOn, Map<String,Object> params)
    {
        this.id = id;
        this.action = action;
        this.dependsOn = dependsOn == null ? Collections.emptyList() : new ArrayList<>(dependsOn);
        this.params = params == null ? Collections.emptyMap() : params;
    }

    public String getId()
    {
        return id;
    }

    public List<String> getDependsOn()
    {
        return Collections.unmodifiableList(dependsOn);
    }

    public Map<String,Object> getParams()
    {
        return params;
    }

    @Override
    public TaskResult call() throws Exception
    {
        return action.call();
    }
}
