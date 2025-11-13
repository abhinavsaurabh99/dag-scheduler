package in.abhinavsaurabh.dagscheduler;

import java.util.*;

public class Main
{
    public static void main(String[] args) throws Exception
    {
        System.out.println("DAG Scheduler demo starting...");

        // --- Computational DAG ---
        List<TaskNode> nodes = new ArrayList<>();

        nodes.add(new TaskNode("A", () ->
        {
            System.out.println("Running A");
            Thread.sleep(200);
            return new TaskResult("A", true, null, "ok");
        }
        , Collections.emptyList()));

        nodes.add(new TaskNode("B", () ->
        {
            System.out.println("Running B");
            Thread.sleep(200);
            return new TaskResult("B", true, null, "ok");
        }
        , List.of("A")));

        nodes.add(new TaskNode("C", () ->
        {
            System.out.println("Running C");
            Thread.sleep(200);
            return new TaskResult("C", true, null, "ok");
        }
        , List.of("A")));

        nodes.add(new TaskNode("D", () ->
        {
            System.out.println("Running D");
            Thread.sleep(200);
            return new TaskResult("D", true, null, "ok");
        }
        , List.of("B", "C")));

        DAGScheduler scheduler = new DAGScheduler(nodes, 4, 1);
        Map<String, TaskResult> res = scheduler.run();
        System.out.println("Computational DAG results: " + res.keySet());

        // --- Workflow DAG ---
        WorkflowEngine wfEngine = new WorkflowEngine();
        Workflow wf = new Workflow();
        wf.workflowId = "wf1";
        Workflow.Step s1 = new Workflow.Step(); s1.id = "s1"; wf.steps.add(s1);
        Workflow.Step s2 = new Workflow.Step(); s2.id = "s2"; s2.dependsOn = List.of("s1"); wf.steps.add(s2);
        Map<String, TaskResult> wfRes = wfEngine.runWorkflow(wf);
        System.out.println("Workflow DAG results: " + wfRes.keySet());
    }
}
