package in.abhinavsaurabh.dagscheduler;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.Callable;

/**
 * A simple workflow orchestrator that reads JSON and executes steps using DAGScheduler.
 * Each step can be implemented as a pluggable TaskNode action.
 */
public class WorkflowEngine
{
    private final ObjectMapper mapper = new ObjectMapper();

    public Workflow loadFromResource(String resourcePath) throws Exception
    {
        try (InputStream is = getClass().getResourceAsStream(resourcePath))
        {
            return mapper.readValue(is, Workflow.class);
        }
    }

    public Map<String, TaskResult> runWorkflow(Workflow wf) throws InterruptedException
    {
        // Convert steps to TaskNodes
        List<TaskNode> nodes = new ArrayList<>();
        for (Workflow.Step s : wf.steps)
        {
            Callable<TaskResult> action = () ->
            {
                // Pretend work and return success
                Thread.sleep(200);
                return new TaskResult(s.id, true, null, "ok");
            };
            nodes.add(new TaskNode(s.id, action, s.dependsOn));
        }
        DAGScheduler scheduler = new DAGScheduler(nodes, Runtime.getRuntime().availableProcessors(), 1);
        return scheduler.run();
    }
}
