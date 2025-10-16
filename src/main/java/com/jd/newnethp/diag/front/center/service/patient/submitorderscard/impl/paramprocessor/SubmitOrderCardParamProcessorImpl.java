package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.paramprocessor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.init.CommonComponentBeanInitialize;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.SubmitOrderCardParamProcessor;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorResult;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Tuple3;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Service
public class SubmitOrderCardParamProcessorImpl implements SubmitOrderCardParamProcessor , InitializingBean {

    @Setter
    @Autowired
    private CommonComponentBeanInitialize componentBeanInitialize;

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    private static final ConcurrentMap<String, Tuple3<BusinessConfig,List<BeanDependencyNode>,List<JSONObject>>> SCENE_CONFIG_MAP = Maps.newConcurrentMap();

    @Override
    public CardProcessorResult parameterProcessing(CardProcessorParam param) {
        CardProcessorResult cardProcessorResult = new CardProcessorResult();
        cardProcessorResult.setCardScene(param.getCardScene());
        cardProcessorResult.setSubmitOrderCardParam(param.getSubmitOrderCardParam());
        try{
            // 根据scene找处理配置
            Tuple3<BusinessConfig, List<BeanDependencyNode>, List<JSONObject>> configTuple =
                    SCENE_CONFIG_MAP.get(SubmitOrderCardParamProcessorConstant.SUBMIT_ORDER_CARD_PARAM_PROCESSOR__PREFIX + param.getCardScene());
            if(Objects.isNull(configTuple) || Objects.isNull(configTuple.getV2()) || Objects.isNull(configTuple.getV3())){
                return cardProcessorResult;
            }
            // 构建上下文数据
            SubmitOrderCardParamProcessorContext context = SubmitOrderCardParamProcessorContext.builder()
                    .businessModuleEnum(BusinessModuleEnum.SUBMIT_ORDER_CARD_PARAM_PROCESSOR)
                    .scene(param.getCardScene())
                    .userPin(param.getSubmitOrderCardParam().getUserPin())
                    .businessConfig(configTuple.getV1())
                    .contextParam(Maps.newConcurrentMap())
                    .cardProcessorParam(param)
                    .cardProcessorResult(cardProcessorResult)
                    .build();

            // 运行组件
            log.info("提单卡入参处理器执行组件-->入参,pin:{},module:{},场景:{},入参:{},初始化上下文结果:{}",context.getUserPin(),BusinessModuleEnum.SUBMIT_ORDER_CARD_PARAM_PROCESSOR,context.getScene(), JsonUtil.toJSONString(param),JsonUtil.toJSONString(context));
            Map<String, CommonComponentExecute> componentImplMap = componentBeanInitialize.getComponentImplMap(BusinessModuleEnum.SUBMIT_ORDER_CARD_PARAM_PROCESSOR);
            List<JSONObject> configList = configTuple.getV3();
            log.info("提单卡入参处理器执行组件-->获取运行时配置,pin:{},module:{},场景:{},config:{}",context.getUserPin(),BusinessModuleEnum.SUBMIT_ORDER_CARD_PARAM_PROCESSOR,context.getScene(),JsonUtil.toJSONString(configList));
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
                        build.put(SubmitOrderCardParamProcessorConstant.VEGA_CONFIG_PARAM_KEY,config);
                        commonComponentExecute.execute(context,build);
                    }
                }
            }
            // 获取反参结果
            return context.getCardProcessorResult();
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.SUBMIT_CARD_PROCESS_ERROR,
                    String.format("提单卡参数筛选异常 userPin=%s, scene=%s, logId=[%s], error=%s", param.getSubmitOrderCardParam().getUserPin(), param.getCardScene(), MDC.get(SystemConstant.RX_LOGID),e.getMessage()));
            log.info("SubmitOrderCardParamProcessorImpl-->parameterProcessing error-->param:{}",JsonUtil.toJSONString(param),e);
        }
        return cardProcessorResult;

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        // 加载配置
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.SUBMIT_ORDER_CARD_GROUP.resource, SubmitOrderCardParamProcessorConstant.SUBMIT_ORDER_CARD_PARAM_PROCESSOR__PREFIX){
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    BusinessConfig businessConfig = new JsonObjectConfig(String.valueOf(value));
                    // 根据场景获取配置
                    JSONObject config = JSON.parseObject(String.valueOf(value), Feature.OrderedField);
                    // 根据executeConfig 获取到执行bean key模块名称 value-模块下运行bean
                    // 获取模块keys
                    Set<String> moduleKeys = config.keySet();
                    List<BeanDependencyNode> dependencyNodes = Lists.newArrayList();
                    List<JSONObject> jsonObjectConfig = Lists.newArrayList();
                    for(String moduleKey : moduleKeys){
                        JSONArray moduleConfigList = config.getJSONArray(moduleKey);
                        if(CollectionUtil.isEmpty(moduleConfigList)){
                            continue;
                        }
                        for(int i = 0;i < moduleConfigList.size();i++){
                            JSONObject moduleConfig = moduleConfigList.getJSONObject(i);
                            if(MapUtils.isNotEmpty(moduleConfig)){
                                String name = moduleConfig.getString("name");
                                String functionId = moduleConfig.getString("functionId");
                                log.info("SubmitOrderCardParamProcessorImpl-->submit_order_card_param_processor_,key:{},module:{},name:{},functionId:{},moduleConfig:{}",property.getKey(),moduleKey,name,functionId,moduleConfig.toJSONString());
                                BeanDependencyNode beanDependencyNode = BeanDependencyNode.builder()
                                        .node(name).functionId(functionId).build();
                                dependencyNodes.add(beanDependencyNode);
                                jsonObjectConfig.add(moduleConfig);
                            }
                        }
                    }

                    Tuple3<BusinessConfig,List<BeanDependencyNode>,List<JSONObject>> configs = Tuple3.tuple(businessConfig,dependencyNodes,jsonObjectConfig);
                    SCENE_CONFIG_MAP.put(property.getKey(),configs);
                    log.info("SubmitOrderCardParamProcessorImpl-->submit_order_card_param_processor_,key:{},value:{}",property.getKey(),property.getValue());
                    log.info("SubmitOrderCardParamProcessorImpl-->submit_order_card_param_processor_,key:{},configs:{}",property.getKey(), JsonUtil.toJSONString(configs));
                    log.info("SubmitOrderCardParamProcessorImpl-->SCENE_CONFIG_MAP,configs:{}",JsonUtil.toJSONString(SCENE_CONFIG_MAP));
                } catch (Exception e) {
                    log.warn("SubmitOrderCardParamProcessorImpl-->submit_order_card_param_processor_-->error.key:{},value:{},version:{}", property.getKey(),property.getValue(), property.getVersion(),e);
                }
            }
        });
    }
}
