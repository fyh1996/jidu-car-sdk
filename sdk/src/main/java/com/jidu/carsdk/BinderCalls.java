package com.jidu.carsdk;

import android.os.RemoteException;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/** 给阻塞式 Binder 调用加一层客户端硬超时。 */
public final class BinderCalls {
    /** 服务端拿到 CAP_TIMEOUT 后还会做一些处理，客户端多等一秒再判定超时。 */
    public static final long GRACE_MS = 1000L;

    private static final ExecutorService POOL = Executors.newCachedThreadPool(new ThreadFactory() {
        private final AtomicInteger index = new AtomicInteger();

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "jidu-cap-call-" + index.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        }
    });

    private BinderCalls() {
    }

    /**
     * 在线程池里执行阻塞调用，最多等待 timeoutMs + GRACE_MS。
     * 超时后任务线程会继续等服务端返回，但调用方不会被永久卡住。
     */
    public static <T> T await(final Callable<T> call, String operation, long timeoutMs) throws RemoteException {
        Future<T> future = POOL.submit(call);
        long hardLimit = timeoutMs + GRACE_MS;
        try {
            return future.get(hardLimit, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new JiduTimeoutException(operation, hardLimit);
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, operation + " 被中断", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RemoteException) {
                throw (RemoteException) cause;
            }
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, operation, cause);
        }
    }
}
