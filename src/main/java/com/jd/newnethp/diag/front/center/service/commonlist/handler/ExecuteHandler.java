package com.jd.newnethp.diag.front.center.service.commonlist.handler;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.modulecheck.ParamChecker;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.commonlist.modulequery.ListDataQuerier;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 组件执行
 * @author chenweixu3
 * @date 2023/3/22 9:37 PM
 **/
@Slf4j
@Component
public class ExecuteHandler implements ApplicationContextAware, InitializingBean {

    protected ApplicationContext applicationContext;

    protected Map<String, ParamChecker> paramCheckerMap;
    protected Map<String, ListDataQuerier> listDataQuerierMap;
    protected Map<String, ListDataProcess> listDataProcessMap;

    @Autowired
    private VegaEngine vegaEngine;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, ParamChecker> paramCheckerMap =  this.applicationContext.getBeansOfType(ParamChecker.class);
        for (String beanName : paramCheckerMap.keySet()) {
            log.info("DiagListParamCheckHandler#afterPropertiesSet -> loadBean={}", beanName);
        }
        this.paramCheckerMap = paramCheckerMap;
        Map<String, ListDataQuerier> listDataQuerierMap =  this.applicationContext.getBeansOfType(ListDataQuerier.class);
        for (String beanName : listDataQuerierMap.keySet()) {
            log.info("DiagListDataQueryHandler#afterPropertiesSet -> loadBean={}", beanName);
        }
        this.listDataQuerierMap = listDataQuerierMap;
        Map<String, ListDataProcess> listDataProcessMap =  this.applicationContext.getBeansOfType(ListDataProcess.class);
        for (String beanName : listDataProcessMap.keySet()) {
            log.info("DiagListDataProcessHandler#afterPropertiesSet -> loadBean={}", beanName);
        }
        this.listDataProcessMap = listDataProcessMap;
    }

    public Object getVegaData(VegaEngineRequest vegaEngineRequest) {
        Object result = null;
        if (Objects.isNull(vegaEngineRequest)) {
            return result;
        }
        try {
            result = vegaEngine.evaluate(vegaEngineRequest);
            log.info("AbstractExecuteHandler#getVegaData -> faasBeanName={}, result={}", vegaEngineRequest.getScriptId(), JsonUtil.toJSONString(result));
        } catch (Throwable t) {
            Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件fass执行异常,fassBean=" + vegaEngineRequest.getScriptId() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
            BusinessException businessException = getBusinessException(t);
            if (Objects.nonNull(businessException)) {
                log.error("AbstractExecuteHandler#getVegaData -> has business error", t);
                throw businessException;
            }
            log.error("AbstractExecuteHandler#getVegaData -> has unknown error", t);
            throw t;
        }
        return result;
    }

    private BusinessException getBusinessException(Throwable throwable) {
        if (Objects.isNull(throwable)) {
            return null;
        }
        if (throwable instanceof BusinessException) {
            return (BusinessException) throwable;
        } else {
            return getBusinessException(throwable.getCause());
        }
    }

}