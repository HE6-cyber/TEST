package com.jd.newnethp.diag.front.center.service.commoncomponent;


import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 代码组件抽象实现
 * @param <T>
 */
public abstract class AbstractCodeCommonComponentExecute<T extends ComponentBaseContext> implements CommonComponentAttribute,CommonComponentBusinessModule,CommonComponentExecute<T>{

    private static final Logger logger = LoggerFactory.getLogger(AbstractCodeCommonComponentExecute.class);

    @Autowired
    private Map<String,CommonComponentConfigHandel> commonComponentConfigHandelMap;


    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public void execute(T componentBaseContext, ComponentExecuteParam componentExecuteParam) {
        try{
            if (Objects.equals(componentBaseContext.getBusinessModuleEnum(),businessModule())) {
                codeExecute(componentBaseContext,componentExecuteParam);
            }
        } catch (Throwable e){
            Map data = Maps.newHashMap();
            data.put("module",businessModule().getBusinessModuleDesc());
            data.put("componentType","code");
            data.put("scene",componentBaseContext.getScene());
            data.put("componentName",name());
            data.put("errorMsg",e.getMessage());
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .businessData(data)
                    .level("2")
                    .userPin(componentBaseContext.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_COMPONENT_EXCUTE_ERROR)
                    .build());
            logger.error("组件执行错误-->pin:{},module:{},scene:{},id:{},name:{},desc:{}",componentBaseContext.getUserPin(),businessModule(),componentBaseContext.getScene(),id(),name(),desc(),e);
            CommonComponentConfigHandel commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+businessModule().getBusinessModule());
            if(Objects.isNull(commonComponentConfigHandel)){
                commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+CommonComponentConfigHandleImpl.DEFAULT);
            }
            boolean ignoreCodeComponentAlarm = commonComponentConfigHandel.isIgnoreComponentAlarm(businessModule().getBusinessModule(),componentBaseContext.getScene(), name());
            if(!ignoreCodeComponentAlarm){
                String errorMsg = "通用组件异常-code, pin=" + componentBaseContext.getUserPin() +
                        ", logId=[" + MDC.get(SystemConstant.RX_LOGID) + "], " +
                        "业务模块=" + businessModule().getBusinessModule() + "-" + businessModule().getBusinessModuleDesc() + ", " +
                        "场景=" + componentBaseContext.getScene() + ", " +
                        "组件id:" + id() + ", " +
                        "组件名称:" + name() + ", " +
                        "组件描述:" + desc();
                Profiler.businessAlarm(UmpCustomKeyConstant.COMMON_ABSTRACT_CODE_COMPONENT_ERROR, errorMsg);
            }
            throw e;
        }
    }

    protected abstract void codeExecute(T componentBaseContext,ComponentExecuteParam componentExecuteParam);

    @Override
    public ComponentType componentType() {
        return ComponentType.CODE_COMPONENT;
    }

}
