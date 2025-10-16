package com.jd.newnethp.diag.front.center.service.sessionlist;

import com.jd.newnethp.diag.front.center.service.commonlist.AbstractListQueryTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;

/**
 * 会话列表
 * @author chenweixu3
 * @date 2023/4/24 10:12 AM
 **/
@Component
public class SessionListQueryTemplate extends AbstractListQueryTemplate {

    @Resource
    private ExecutorService diagListThreadPoolTaskExecutor;

    @Override
    protected ExecutorService getExecutorService() {
        return diagListThreadPoolTaskExecutor;
    }

}