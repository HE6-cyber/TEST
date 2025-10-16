package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.baseinitdata;

import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.template.AbstractCommonComponentAsyncExecuteTemplate;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;

@Component("submitOrderCardInitDataAsyncExecuteTemplate")
public class SubmitOrderCardInitDataAsyncExecuteTemplateImpl extends AbstractCommonComponentAsyncExecuteTemplate<SubmitOrderCardInitDataContext> {
    @Resource
    private ExecutorService proDiagThreadPoolTaskExecutor;
    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.SUBMIT_ORDER_CARD_INIT_DATA;
    }

    @Override
    protected ExecutorService getExecutorService() {
        return proDiagThreadPoolTaskExecutor;
    }

    @Override
    protected ComponentExecuteParam getExecuteParam(BeanDependencyNode beanDependencyNode, SubmitOrderCardInitDataContext context) {
        ComponentExecuteParam executeParam = super.getExecuteParam(beanDependencyNode, context);
        executeParam.putAll(beanDependencyNode.getNodeContext());
        return executeParam;
    }
}
