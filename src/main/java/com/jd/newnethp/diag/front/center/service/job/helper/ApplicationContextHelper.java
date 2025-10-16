package com.jd.newnethp.diag.front.center.service.job.helper;

import com.google.common.collect.Lists;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailBeforeBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 通过名字获取bean的组件
 *
 * @author pengdeman
 * @date 2021-04-07 16:51
 */
@Slf4j
@Component
public class ApplicationContextHelper implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    private List<String> doctorModules = Lists.newArrayListWithCapacity(16);
    /**
     * 医生主页相关组件模块
     */
    private static List<String> doctorDetailModules = Lists.newArrayListWithCapacity(16);

    /**
     * 医生列表相关组件模块
     */
    private static List<String> doctorListModules = Lists.newArrayListWithCapacity(16);

    /**
     * 医生主页后置相关组件模块
     */
    private static List<String> doctorDetailAfterModules = Lists.newArrayListWithCapacity(16);

    /**
     * 医生主页前置相关组件模块
     */
    private static List<String> doctorDetailBeforeModules = Lists.newArrayListWithCapacity(16);

    @Override
    @SuppressWarnings("static-access")
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;

        Map<String, DoctorListSearchServiceUnit> beanMap = applicationContext.getBeansOfType(DoctorListSearchServiceUnit.class);
        if(MapUtils.isNotEmpty(beanMap)) {
            doctorModules.addAll(beanMap.keySet());
        }
        Map<String, DoctorDetailServiceUnit> doctorDetailBeanMap = applicationContext.getBeansOfType(DoctorDetailServiceUnit.class);
        if(MapUtils.isNotEmpty(doctorDetailBeanMap)){
            doctorDetailModules.addAll(doctorDetailBeanMap.keySet());
        }

        Map<String, DoctorListSearchServiceUnit> doctorListBeanMap = applicationContext.getBeansOfType(DoctorListSearchServiceUnit.class);
        if(MapUtils.isNotEmpty(doctorListBeanMap)){
            doctorListModules.addAll(doctorListBeanMap.keySet());
        }

        Map<String, DoctorDetailAfterBuildServiceUnit> doctorDetailAfterBeanMap = applicationContext.getBeansOfType(DoctorDetailAfterBuildServiceUnit.class);
        if(MapUtils.isNotEmpty(doctorDetailAfterBeanMap)){
            doctorDetailAfterModules.addAll(doctorDetailAfterBeanMap.keySet());
        }

        Map<String, DoctorDetailBeforeBuildServiceUnit> doctorDetailBeforeBeanMap = applicationContext.getBeansOfType(DoctorDetailBeforeBuildServiceUnit.class);
        if(MapUtils.isNotEmpty(doctorDetailBeforeBeanMap)){
            doctorDetailBeforeModules.addAll(doctorDetailBeforeBeanMap.keySet());
        }
    }

    public static Object getBean(String className) throws BeansException,IllegalArgumentException {
        if(className==null || className.length()<=0) {
            throw new IllegalArgumentException("className为空");
        }

        String beanName = null;
        if(className.length() > 1) {
            beanName = className.substring(0, 1).toLowerCase() + className.substring(1);
        } else {
            beanName = className.toLowerCase();
        }
        return applicationContext != null ? applicationContext.getBean(beanName) : null;
    }

    public List<String> getDoctorModules(){
        return doctorModules;
    }

    public static List<String> getDoctorDetailModules() {
        return doctorDetailModules;
    }

    public static List<String> getDoctorDetailAfterModules() {
        return doctorDetailAfterModules;
    }
    public static List<String> getDoctorListModules(){
        return doctorListModules;
    }
    public static List<String> getDoctorDetailBeforeModules() {
        return doctorDetailBeforeModules;
    }
}
