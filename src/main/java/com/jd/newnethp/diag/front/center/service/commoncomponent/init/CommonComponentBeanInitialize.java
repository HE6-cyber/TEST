package com.jd.newnethp.diag.front.center.service.commoncomponent.init;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractCodeCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Set;


/**
 * 基础组件初始化
 * @author zhangkai317
 * @data 2023年03月01日
 */
@Component
public class CommonComponentBeanInitialize implements ApplicationContextAware {


    private static final Logger logger = LogUtil.getLogger(CommonComponentBeanInitialize.class);

    private static final Map<String,Map<String,CommonComponentExecute>> executeMap = Maps.newHashMapWithExpectedSize(16);


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {

        Set<String> executeNames = Sets.newHashSet();
        Map<String, AbstractCodeCommonComponentExecute> codeExecuteMap = applicationContext.getBeansOfType(AbstractCodeCommonComponentExecute.class);
        if(MapUtils.isNotEmpty(codeExecuteMap)){
            codeExecuteMap.values().forEach(component->{
                if(StringUtil.isBlank(component.id()) ||
                        StringUtil.isBlank(component.name()) ||
                        Objects.isNull(component.componentType()) ||
                        Objects.isNull(component.businessModule())){
                    logger.error("CommonComponentExecute cede实现类,方法 id:{},name:{},componentType:{},businessModule:{} 不能为空!!",
                            component.id(),component.name(), JsonUtil.toJSONString(component.componentType()),JsonUtil.toJSONString(component.businessModule()));
                    throw new IllegalArgumentException("CommonComponentExecute code实现类,方法 id,name,componentType,businessModule 不能为空!!");
                }
                if(executeNames.contains(component.name())){
                    logger.error("CommonComponentExecute code实现类,方法 name:{} 有重复!!",
                            component.name());
                    throw new IllegalArgumentException("CommonComponentExecute code实现类,方法 name 有重复!!");
                }
                executeNames.add(component.name());

                // 模块信息
                BusinessModuleEnum businessModuleEnum = component.businessModule();
                // 根据模块id取实现类map
                Map<String, CommonComponentExecute> commonComponentExecuteMap = executeMap.get(businessModuleEnum.getBusinessModule());
                if(MapUtils.isEmpty(commonComponentExecuteMap)){
                    commonComponentExecuteMap = Maps.newHashMap();
                }
                commonComponentExecuteMap.put(component.name(),component);
                executeMap.put(businessModuleEnum.getBusinessModule(),commonComponentExecuteMap);
            });
        }

        Map<String, AbstractFAASCommonComponentExecute> virtualExecuteMap = applicationContext.getBeansOfType(AbstractFAASCommonComponentExecute.class);

        if(MapUtils.isEmpty(virtualExecuteMap)){
            return;
        }
        virtualExecuteMap.values().forEach(component->{
            if(StringUtil.isBlank(component.id()) ||
                    StringUtil.isBlank(component.name()) ||
                    Objects.isNull(component.componentType()) ||
                    Objects.isNull(component.businessModule())){
                logger.error("CommonComponentExecute faas实现类,方法 id:{},name:{},componentType:{},businessModule:{} 不能为空!!",
                        component.id(),component.name(), JsonUtil.toJSONString(component.componentType()),JsonUtil.toJSONString(component.businessModule()));
                throw new IllegalArgumentException("CommonComponentExecute faas实现类,方法 id,name,componentType,businessModule 不能为空!!");
            }
            if(executeNames.contains(component.name())){
                logger.error("CommonComponentExecute faas实现类,方法 name:{} 有重复!!",
                        component.name());
                throw new IllegalArgumentException("CommonComponentExecute faas实现类,方法 name 有重复!!");
            }
            executeNames.add(component.name());
            // 模块信息
            BusinessModuleEnum businessModuleEnum = component.businessModule();
            // 根据模块id取实现类map
            Map<String, CommonComponentExecute> commonComponentExecuteMap = executeMap.get(businessModuleEnum.getBusinessModule());
            if(MapUtils.isEmpty(commonComponentExecuteMap)){
                commonComponentExecuteMap = Maps.newHashMap();
            }
            commonComponentExecuteMap.put(component.name(),component);
            executeMap.put(businessModuleEnum.getBusinessModule(),commonComponentExecuteMap);
        });
    }

    /**
     * 根据模块获取该模块下所有的实现
     * @param businessModuleEnum
     * @return
     */
    public Map<String,CommonComponentExecute> getComponentImplMap(BusinessModuleEnum businessModuleEnum){
        if(Objects.isNull(businessModuleEnum)){
            executeMap.get(BusinessModuleEnum.CURRENCY.getBusinessModule());
        }
        return executeMap.get(businessModuleEnum.getBusinessModule());
    }

    /**
     * 根据模块和beanName获取实现--支持虚拟bean名称直接查询
     * @param businessModuleEnum
     * @param node
     * @return
     */
    public CommonComponentExecute getComponentImpl(BusinessModuleEnum businessModuleEnum,BeanDependencyNode node){
        if(Objects.isNull(businessModuleEnum)){
            Map<String, CommonComponentExecute> currencyExecuteMap = executeMap.get(BusinessModuleEnum.CURRENCY.getBusinessModule());
            if(MapUtils.isEmpty(currencyExecuteMap) || Objects.isNull(node)){
                return null;
            }
            return currencyExecuteMap.get(node.getNode());
        }
        Map<String, CommonComponentExecute> commonComponentExecuteMap = executeMap.get(businessModuleEnum.getBusinessModule());
        if(MapUtils.isEmpty(commonComponentExecuteMap)){
            return null;
        }
        return commonComponentExecuteMap.get(node.getNode());
    }
}
