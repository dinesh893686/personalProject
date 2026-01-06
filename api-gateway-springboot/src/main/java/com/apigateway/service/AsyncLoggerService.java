package com.apigateway.service;

@Service
public class AsyncLoggerService {
   
    private final ExecutorService executorService= Executors.newSingleThreadExecutor(r->{
        Thread t=new Thread(r);
        t.setName("async-logger-thread");
        t.setDaemon(true);
        return t;
    });

    public CompletableFuture<Void> log(String message)
    {
        return CompletableFuture.runAsync(()-> System.out.println(message),executorService);
    }

   public CompletableFuture<Void> log(String message, Throwable throwable)
   {
    return CompletableFuture.runAsync(()-> System.out.println(message),executorService);
   }

   public CompletableFuture<Void> log(String message, Throwable throwable, Level level)
   {
    return CompletableFuture.runAsync(()-> System.out.println(message),executorService);
   }

   @PreDestroy

   public void shutdown()
   {
    executorService.shutdown();
   }

}
