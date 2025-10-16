package com.jd.newnethp.diag.front.center.service.doctor.factory;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.PatientInfoChangeService;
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
 * 患者信息变更服务工厂类
 *
 * @author zhangzengke
 * @version 1.0
 * @date 2022/4/22 10:56
 */
@Component
public class PatientInfoChangeServiceFactory implements ApplicationContextAware {

    /**
     *
     */
    private static final Logger log = LoggerFactory.getLogger(PatientInfoChangeServiceFactory.class);

    /**
     *  applicationContext
     */
    private ApplicationContext applicationContext;

    /**
     *  serviceMap
     */
    @Autowired
    private Map<String, PatientInfoChangeService> patientServiceMap;

    /**
     *
     * @param eventType
     * @return
     */
    public PatientInfoChangeService router(String eventType){

        return patientServiceMap.get(eventType);
    }


    @PostConstruct
    public void postConstruct(){
        //后置处理
        log.info("PatientInfoChangeServiceFactory -> postConstruct patientServiceMap={}", JsonUtil.toJSONString(patientServiceMap));
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
