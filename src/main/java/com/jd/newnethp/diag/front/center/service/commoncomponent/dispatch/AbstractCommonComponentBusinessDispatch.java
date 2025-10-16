package com.jd.newnethp.diag.front.center.service.commoncomponent.dispatch;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionService;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionServiceImpl;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessResult;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentTemplateExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.template.AbstractCommonComponentAsyncExecuteTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

/**
 * 调度抽象类
 * @author zhangkai317
 * @data 2023年03月01日
 * @param <T>
 */
public abstract class AbstractCommonComponentBusinessDispatch<T extends ComponentBaseContext> extends AbstractCommonComponentAsyncExecuteTemplate<T> implements CommonComponentBusinessDispatch {

    private static final Logger logger = LoggerFactory.getLogger(AbstractCommonComponentBusinessDispatch.class);

    @Resource(name = DependencyResolutionServiceImpl.RESOLUTION_ID)
    private DependencyResolutionService dependencyResolutionService;

    @Override
    public BusinessResult businessDispatchExecute(BusinessParam businessParam) {
        logger.info("调度执行-->运行模块:{},入参:{}",businessModule(),JsonUtil.toJSONString(businessParam));
        List<BeanDependencyNode> executeComponents = getExecuteComponents(businessParam);
        logger.info("调度执行-->获取执行组件集合:{}",JsonUtil.toJSONString(executeComponents));
        // 获取依赖执行
        List<Set<BeanDependencyNode>> executeBeanGroups = getExecuteBeanGroups(businessParam,executeComponents);
        logger.info("调度执行-->组件依赖执行-->结果:{}",JsonUtil.toJSONString(executeBeanGroups));
        // 获取上下文
        T context = getContext(businessParam);
        context.setLogId(MDC.get(SystemConstant.RX_LOGID));
        context.setNhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        logger.info("调度执行-->上下文数据:{}",JsonUtil.toJSONString(context));
        ComponentTemplateExecuteParam componentTemplateExecuteParam =ComponentTemplateExecuteParam.builder().componentBaseContext(context).executeBeanGroups(executeBeanGroups).build();
        // 分片执行
        logger.info("调度执行-->分片执行开始");
        executeByConfig(componentTemplateExecuteParam);
        // 业务补充（钩子方法）
        logger.info("调度执行-->业务补充开始");
        businessSupplement(businessParam,context);
        ConcurrentMap<String, Object> copyResultMap = context.getCopyResultMap();
        logger.info("调度执行-->运行结果:{}",JsonUtil.toJSONString(copyResultMap));
        return BusinessResult.builder()
                .businessLine(businessParam.getBusinessLine())
                .scene(businessParam.getScene())
                .userPin(businessParam.getUserPin())
                .result(copyResultMap).build();
    }

    /**
     * 获取要执行的bean
     * @param businessParam
     * @return
     */
    protected abstract List<BeanDependencyNode> getExecuteComponents(BusinessParam businessParam);

    /**
     * 获取执行组件
     * @param businessParam
     * @return
     */
    protected List<Set<BeanDependencyNode>> getExecuteBeanGroups(BusinessParam businessParam,List<BeanDependencyNode> executeComponents){
        return dependencyResolutionService.businessTopologicalSort(executeComponents);
    }

    /**
     * 获取上下文对象
     * @param businessParam
     * @return T
     */
    protected abstract T getContext(BusinessParam businessParam);


    protected void businessSupplement(BusinessParam businessParam,T context){
    }
}
