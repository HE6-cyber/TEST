package com.jd.newnethp.diag.front.center.service.diaglist;

import com.jd.newnethp.diag.front.center.service.commonlist.AbstractListQueryTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;

/**
 * 问诊单列表
 * @author chenweixu3
 * @date 2023/3/23 11:27 AM
 **/
@Component
public class DiagListQueryTemplate extends AbstractListQueryTemplate {

    @Resource
    private ExecutorService diagListThreadPoolTaskExecutor;

    @Override
    protected ExecutorService getExecutorService() {
        return diagListThreadPoolTaskExecutor;
    }

}