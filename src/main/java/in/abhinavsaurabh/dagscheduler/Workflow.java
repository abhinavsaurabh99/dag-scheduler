package in.abhinavsaurabh.dagscheduler;

import java.util.*;

/**
 * Minimal workflow model for orchestration: steps with id, dependencies and metadata.
 */
public class Workflow
{
    public static class Step
    {
        public String id;
        public List<String> dependsOn = new ArrayList<>();
        public Map<String, Object> params = new HashMap<>();
    }

    public String workflowId;
    public List<Step> steps = new ArrayList<>();
}
