package com.jd.newnethp.diag.front.center.service.doctor.factory;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PreSubmitOrderProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * 问诊订单服务工厂类
 *
 * @author
 * @version 1.0
 * @date 2022/4/22 10:56
 */
@Component
public class DiagOrderServiceFactory implements ApplicationContextAware {

    /**
     *
     */
    private static final Logger log = LoggerFactory.getLogger(DiagOrderServiceFactory.class);

    /**
     *  applicationContext
     */
    private ApplicationContext applicationContext;

    /**
     *
     */
    @Autowired
    private Map<String, PreSubmitOrderProcessService> preSubmitOrderProcessServiceMap;

    /**
     *
     * @param type
     * @return
     */
    public PreSubmitOrderProcessService router(String type){

        return preSubmitOrderProcessServiceMap.get(type);
    }


    @PostConstruct
    public void postConstruct(){
        //后置处理
        log.info("DiagOrderServiceFactory -> postConstruct serviceMap={}", JsonUtil.toJSONString(preSubmitOrderProcessServiceMap));

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

}
