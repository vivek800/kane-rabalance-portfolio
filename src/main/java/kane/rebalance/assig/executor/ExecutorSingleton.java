package kane.rebalance.assig.executor;

 
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecutorSingleton {
	
  
    private static ExecutorService executorService;

    
    private ExecutorSingleton() {}

     
    public static synchronized ExecutorService getExecutor() {
        if (executorService == null) {
            executorService = Executors.newFixedThreadPool(10);  
        }
        return executorService;
    }

     public static synchronized void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
