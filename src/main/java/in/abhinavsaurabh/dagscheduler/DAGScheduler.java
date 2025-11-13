package in.abhinavsaurabh.dagscheduler;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Simple computation DAG scheduler that executes TaskNodes honouring dependencies.
 * Designed to be concurrent: tasks without interdependencies are executed in parallel.
 */
public class DAGScheduler
{
    private final Map<String, TaskNode> nodes;
    private final ExecutorService executor;
    private final int maxRetries;

    public DAGScheduler(Collection<TaskNode> nodes, int parallelism, int maxRetries)
    {
        this.nodes = nodes.stream().collect(Collectors.toMap(TaskNode::getId, n -> n));
        this.executor = Executors.newFixedThreadPool(Math.max(1, parallelism));
        this.maxRetries = Math.max(0, maxRetries);
    }

    public Map<String, TaskResult> run() throws InterruptedException
    {
        Map<String, TaskResult> results = new ConcurrentHashMap<>();
        Set<String> finished = ConcurrentHashMap.newKeySet();
        Set<String> scheduled = ConcurrentHashMap.newKeySet();  // new guard set

        // Compute reverse dependencies
        Map<String, Set<String>> dependents = new HashMap<>();
        for (TaskNode n : nodes.values())
        {
            for (String dep : n.getDependsOn())
            {
                dependents.computeIfAbsent(dep, k -> new HashSet<>()).add(n.getId());
            }
        }
        BlockingQueue<TaskNode> ready = new LinkedBlockingQueue<>();

        // Add all root(no dependency) tasks
        for (TaskNode n : nodes.values())
        {
            if (n.getDependsOn().isEmpty())
            {
                ready.add(n);
                scheduled.add(n.getId());  // Mark as scheduled
            }
        }
        CountDownLatch latch = new CountDownLatch(nodes.size());
        while (!ready.isEmpty() || latch.getCount() > 0)
        {
            TaskNode task = ready.poll(100, TimeUnit.MILLISECONDS);
            if (task == null)
            {
                continue;
            }
            executor.submit(() ->
            {
                int attempt = 0;
                boolean ok = false;
                TaskResult res = null;
                while (attempt <= maxRetries && !ok)
                {
                    attempt++;
                    try
                    {
                        res = task.call();
                        ok = res != null && res.isSuccess();
                    }
                    catch (Exception e)
                    {
                        res = new TaskResult(task.getId(), false, null,
                                "Exception: " + e.getMessage());
                    }
                }
                results.put(task.getId(), res);
                finished.add(task.getId());

                // Enqueue dependents if ready & not already scheduled
                Set<String> dependentIdList = dependents.getOrDefault(task.getId(), Collections.emptySet());
                for (String dependentId : dependentIdList)
                {
                    TaskNode dependent = nodes.get(dependentId);
                    if (finished.containsAll(dependent.getDependsOn()))
                    {
                        if (scheduled.add(dependentId))
                        {
                            // Prevents duplicates
                            ready.add(dependent);
                        }
                    }
                }
                latch.countDown();
            });
        }
        latch.await();
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        return results;
    }
}
