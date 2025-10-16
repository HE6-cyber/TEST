package com.jd.newnethp.diag.front.center.service.generic.init;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.generic.GenericInvoke;
import com.jd.newnethp.diag.front.center.service.generic.GenericParse;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class GenericBeanInitialize implements ApplicationContextAware {
    /**
     * 日志工具
     */
    private static final Logger logger = LogUtil.getLogger(GenericBeanInitialize.class);

//    /**
//     * 泛化服务
//     */
//    private Map<String, GenericService> genericServiceMap = new HashMap<>(8);
//
//    /**
//     * 泛化解析
//     */
//    private Map<String, GenericParse> genericParseMap = new HashMap<>(8);

    /**
     * 泛化调用
     */
    private Map<String, GenericInvoke> genericInvokeMap = new HashMap<>(8);

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {

//        Map<String, AbstractSubmitOrderStrategy> submitOrderStrategyMap = applicationContext.getBeansOfType(AbstractSubmitOrderStrategy.class);
//        if(MapUtils.isNotEmpty(submitOrderStrategyMap)){
//            submitOrderStrategyMap.values().forEach(strategy -> {
//                String tem = strategy.businessUnitId()+strategy.name();
//                this.submitOrderStrategyMap.put(tem,strategy);
//            });
//        }


    }

//    public Map<String, GenericService> getGenericServiceMap() {
//        return genericServiceMap;
//    }
//
//    public Map<String, GenericParse> getGenericParseMap() {
//        return genericParseMap;
//    }

    public Map<String,GenericInvoke> getGenericInvokeMap(){
        return genericInvokeMap;
    }

}
