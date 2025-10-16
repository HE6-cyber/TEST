//package com.jd.newnethp.diag.front.center.service.doctor.factory;
//
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInfoChangeService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.ApplicationContextAware;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import java.util.Map;
//
///**
// * 医生信息变更服务工厂类
// *
// * @author zhangzengke
// * @version 1.0
// * @date 2022/4/22 10:56
// */
//@Component
//public class DoctorInfoChangeServiceFactory implements ApplicationContextAware {
//
//    /**
//     *
//     */
//    private static final Logger log = LoggerFactory.getLogger(DoctorInfoChangeServiceFactory.class);
//
//    /**
//     *  applicationContext
//     */
//    private ApplicationContext applicationContext;
//
//    /**
//     *  serviceMap
//     */
//    @Autowired
//    private Map<String, DoctorInfoChangeService> serviceMap;
//
//    /**
//     *
//     * @param type
//     * @return
//     */
//    public DoctorInfoChangeService router(String type){
//
//        return serviceMap.get(type);
//    }
//
//
//    @PostConstruct
//    public void postConstruct(){
//        //后置处理
//        log.info("DoctorInfoChangeServiceFactory -> postConstruct serviceMap={}", JsonUtil.toJSONString(serviceMap));
//    }
//
//    @Override
//    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
//        this.applicationContext = applicationContext;
//    }
//}
