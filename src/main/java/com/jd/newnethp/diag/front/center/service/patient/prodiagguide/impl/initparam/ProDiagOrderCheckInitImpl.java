package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ComponentExtendOrderService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 问诊单列表
 */
@Component("proDiagOrderCheckInit")
public class ProDiagOrderCheckInitImpl implements ProDiagInitParam {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Map<String, Object> paramMap = proDiagGuideContext.getParamMap();
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,ProDiagGuideConstant.COMPONENT_PREFIX+"order_list","");
        if(StringUtil.isNotBlank(config)){
            JSONObject orderListConfig = JsonUtil.parseObject(config);
            JSONObject specialConfig = orderListConfig.getJSONObject(specialParam);
            QueryEsListParam queryEsListParam = specialConfig.getObject("queryEsListParam",QueryEsListParam.class);
            queryEsListParam.setUserPin(proDiagGuideContext.getUserPin());
            queryEsListParam.setPatientId(paramMap.containsKey("patientId")?Long.valueOf(paramMap.get("patientId").toString()):null);
            queryEsListParam.setPageIndex(1);
            queryEsListParam.setPageSize(100);
            try {
                String executeBean = specialConfig.getString("executeBean");
                ComponentExtendOrderService componentExtendOrderService = SpringContextHolder.getBean(executeBean);
                componentExtendOrderService.execute(proDiagGuideContext,queryEsListParam,specialConfig);
            }catch (Exception e){
                logger.info("ProDiagOrderCheckInitImpl-->initParam error",e);
            }
        }

    }
}
