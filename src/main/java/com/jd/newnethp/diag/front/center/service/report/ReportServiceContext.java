package com.jd.newnethp.diag.front.center.service.report;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReportUrlParamDTO;
import com.jd.newnethp.diag.front.center.service.report.dto.ReportUrlResultDTO;
import com.jd.pop.patient.client.domain.ReportUrlDTO;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 获取报告影像
 *
 * @author liujiangshan1
 * @date 2021-11-22 11:33
 */
@Service
public class ReportServiceContext {
    /**
     *配置ducc-key名
     */
    public static final String REPORT_SERVICE_CONFIG_KEY="report_url_scene_config";

    /**
     *日志
     */
    private  Logger logger = LogUtil.getLogger(ReportServiceContext.class);

    @Autowired
    private DuccUtil duccUtil;

    public ReportUrlService getHandlerService(ReportUrlParamDTO reportUrlParamDTO){
        if(reportUrlParamDTO == null|| reportUrlParamDTO.getBusinessScene() == null ){
            return null;
        }
        Map<String,String> sceneConfig=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM,REPORT_SERVICE_CONFIG_KEY, Map.class,null);
        if(sceneConfig == null){
            logger.info("ReportServiceContext 读取配置为空");
            return null;
        }
        String beanName=sceneConfig.get(String.valueOf(reportUrlParamDTO.getBusinessScene()));
        if(StringUtil.isBlank(beanName)){
            logger.info("ReportServiceContext 获取的bean名字为空");
            return null;
        }
        ReportUrlService reportUrlService=SpringContextHolder.getBean(beanName);
        return reportUrlService;
    }

    /**
     * 做转换
     * @param reportUrlParamDTO
     * @return
     */
    public ReportUrlDTO WrapperReportUrl(ReportUrlParamDTO reportUrlParamDTO){
        ReportUrlService queryService=getHandlerService(reportUrlParamDTO);
        //以前的逻辑没传 场景值可能为空
        if(queryService == null){
            return null;
        }
        ReportUrlResultDTO resutDto=queryService.getReportUrl(reportUrlParamDTO);
        if(resutDto == null){
            logger.info("ReportServiceContext 获取url数据为空,Bean:{}",queryService.getClass());
            return null;
        }
        ReportUrlDTO returnDto=new ReportUrlDTO();
        BeanUtils.copyProperties(resutDto,returnDto);
        return returnDto;
    }
}
