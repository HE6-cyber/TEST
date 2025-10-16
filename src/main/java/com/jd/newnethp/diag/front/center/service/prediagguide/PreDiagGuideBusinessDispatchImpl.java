package com.jd.newnethp.diag.front.center.service.prediagguide;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionService;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionServiceImpl;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dispatch.AbstractCommonComponentBusinessDispatch;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.init.CommonComponentBeanInitialize;
import com.jd.newnethp.diag.front.center.service.prediagguide.config.PreDiagGuideConfigPretreatment;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;


/**
 * 预问诊调度执行实现
 */
@Component
public class PreDiagGuideBusinessDispatchImpl extends AbstractCommonComponentBusinessDispatch<PreDiagGuideContext> {

    private static final Logger logger = LoggerFactory.getLogger(PreDiagGuideBusinessDispatchImpl.class);

    @Autowired
    private PreDiagGuideConfigPretreatment preDiagGuideConfigPretreatment;

    @Resource
    private ExecutorService proDiagThreadPoolTaskExecutor;

    @Resource(name = DependencyResolutionServiceImpl.RESOLUTION_ID)
    private DependencyResolutionService dependencyResolutionService;

    @Autowired
    private CommonComponentBeanInitialize componentBeanInitialize;


    @Override
    protected List<BeanDependencyNode> getExecuteComponents(BusinessParam businessParam) {
        return preDiagGuideConfigPretreatment.getNodeByScene(businessParam.getScene());
    }

    @Override
    protected List<Set<BeanDependencyNode>> getExecuteBeanGroups(BusinessParam businessParam, List<BeanDependencyNode> executeComponents) {
        return dependencyResolutionService.generateDependencyGraphAllExcludeParam(executeComponents,businessModule());
    }

    @Override
    protected PreDiagGuideContext getContext(BusinessParam businessParam) {
        BusinessConfig executeConfig = this.getBusinessConfig(businessParam.getScene());
        ConcurrentMap<String, Object> contextParam = businessParam.getContextParam();
        if(Objects.isNull(contextParam)){
            contextParam = Maps.newConcurrentMap();
        }
        return PreDiagGuideContext.builder()
                .userPin(businessParam.getUserPin())
                .paramMap(businessParam.getParamMap())
                .contextParam(contextParam)
                .businessModuleEnum(businessModule())
                .resultMap(Maps.newConcurrentMap())
                .businessConfig(executeConfig)
                .scene(businessParam.getScene())
                .build();
    }

    @Override
    protected void businessSupplement(BusinessParam businessParam, PreDiagGuideContext context) {
        logger.info("调度执行补充-->开始执行预问诊校验&流程&能力&反参处理组件,pin:{},module:{},场景:{},页面入参:{},初始化上下文结果:{}",context.getUserPin(),businessModule(),context.getScene(), JsonUtil.toJSONString(businessParam),JsonUtil.toJSONString(context));
        Map<String, CommonComponentExecute> componentImplMap = componentBeanInitialize.getComponentImplMap(businessModule());
        List<JSONObject> configList = preDiagGuideConfigPretreatment.getJsonConfigByScene(context.getScene());
        logger.info("调度执行补充-->获取运行时配置,pin:{},module:{},场景:{},config:{}",context.getUserPin(),businessModule(),context.getScene(),JsonUtil.toJSONString(configList));
        for(JSONObject config : configList){
            if(MapUtils.isNotEmpty(config)){
                String name = config.getString("name");
                String functionId = config.getString("functionId");
                CommonComponentExecute commonComponentExecute = componentImplMap.get(name);
                if(Objects.nonNull(commonComponentExecute)){
                    ComponentExecuteParam build = ComponentExecuteParam.builder()
                            .executeBeanName(name)
                            .functionId(functionId)
                            .build();
                    build.put(PreDiagGuideConstant.COMPONENT_CONFIG,config);
                    commonComponentExecute.execute(context,build);
                }
            }
        }
    }

    @Override
    protected ComponentExecuteParam getExecuteParam(BeanDependencyNode node, PreDiagGuideContext context) {
        return super.getExecuteParam(node,context);
    }

    @Override
    protected ExecutorService getExecutorService() {
        return proDiagThreadPoolTaskExecutor;
    }

    /**
     * 获取配置
     * @param scene
     * @return
     */
    private BusinessConfig getBusinessConfig(String scene){
        return preDiagGuideConfigPretreatment.getConfigByScene(scene);
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.PRE_DIAG;
    }
}
