package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 定向场景筛选
 * @author zhangkai317
 * 2022年07月26日10:35:08
 */
@Component("pageDisplayDirectionalSceneDistributionInit")
public class PageDisplayDirectionalSceneDistributionInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO, DoctorServiceInfoClientDTO.class);
        try {
            JSONObject supplementJsonConfig = pageDisplayHandle.getSupplementJsonConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_DIRECTIONAL_SCENE_DISTRIBUTION);
            JSONObject sceneChoice = supplementJsonConfig.getJSONObject("sceneChoice");
            JSONArray tenantSceneConfigList = sceneChoice.getJSONArray(StringUtil.isNotBlank(doctorServiceInfoClientDTO.getTenantId()) ? doctorServiceInfoClientDTO.getTenantId() : TenantTypeEnum.JD_JD.getCode());
            if(CollectionUtil.isEmpty(tenantSceneConfigList)){
                return;
            }
            for(int i=0;i<tenantSceneConfigList.size();i++){
                JSONObject sceneChoiceConfig = tenantSceneConfigList.getJSONObject(i);
                String matching = sceneChoiceConfig.getString("matching");
                boolean matchingResult = (Boolean) AviatorEvaluator.execute(matching,pageDisplayContext.getContextParam(),true);
                logger.info("PageDisplayDirectionalSceneDistributionInit-->init check,matching={},matchingResult={}",matching,matchingResult);
                if(matchingResult){
                    JSONObject sceneResult = sceneChoiceConfig.getJSONObject("result");
                    pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_DIAG_SCENE_RESULT,sceneResult);
                    break;
                }
            }
            Profiler.businessAlarm(UmpKeyConstant.NO_DOCTOR_CONFIG_DIRECTIONAL_SCENE_DISTRIBUTION,
                    String.format("pageDisplay定向单场景值筛选结果为空!!，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }catch (Exception e){
            Profiler.businessAlarm(UmpKeyConstant.NO_DOCTOR_CONFIG_DIRECTIONAL_SCENE_DISTRIBUTION,
                    String.format("pageDisplay定向单场景值筛选程序异常!!，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            logger.info("PageDisplayDirectionalSceneDistributionInit-->init error",e);
        }

    }
}
