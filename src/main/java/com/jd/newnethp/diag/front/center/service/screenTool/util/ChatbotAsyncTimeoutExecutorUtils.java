package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.StringUtil;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 * @ClassName ChatbotAsyncTimeoutExecutorUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 20:54 2025/6/18
 **/
@Component
public class ChatbotAsyncTimeoutExecutorUtils {

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;


    /**
     * 带MDC上下文的supplyAsync
     */
    private <T> CompletableFuture<T> supplyAsyncWithMDC(Supplier<T> supplier) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);

        return CompletableFuture.supplyAsync(() -> {
            if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
            }
            try {
                return supplier.get();
            } finally {
                MDC.clear();
            }
        }, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
    }

    /**
     * 异步执行带超时，返回结果（阻塞）
     */
    public <T> T supplyAsyncWithTimeout(Supplier<T> supplier, long timeout, TimeUnit unit)
            throws ExecutionException, InterruptedException, TimeoutException {
        return supplyAsyncWithMDC(supplier).get(timeout, unit);
    }


    /**
     * 异步执行带超时，返回Future（不阻塞）
     */
    public <T> CompletableFuture<T> supplyAsyncWithTimeoutFuture(Supplier<T> supplier) {
        CompletableFuture<T> future = supplyAsyncWithMDC(supplier);

        return future;
    }
}
