package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 是否有诊后订单
 * author zhangkai317
 *
 * @date 2022/4/6 15:31
 */
@Service("pageSupportAfterDiagOrderInit")
public class PageSupportAfterDiagOrderInitServiceImpl implements PageSupportInitData {
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    @Override
    public void initData(PageSupportContext pageSupportContext) {

        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long doctorId = paramMap.get("doctorId") != null ? Long.valueOf(paramMap.get("doctorId").toString()) : null;
        if(Objects.nonNull(doctorId)){
            afterDiagProcess(pageSupportContext,doctorId);
            return;
        }

        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(Objects.isNull(diagInfoDTO)){
            return;
        }
        if(!Objects.equals(TenantTypeEnum.JD_JD.getCode(),diagInfoDTO.getTenantType())){
            return;
        }
        Long relDoctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId() ;
        if(Objects.isNull(relDoctorId)){
           return;
        }
        afterDiagProcess(pageSupportContext,relDoctorId);
    }

    private void afterDiagProcess(PageSupportContext pageSupportContext,Long doctorId){
        //查询医患是否存在诊后报道问诊单
        List<Map<String, Object>> diagAfterInfos = afterPreDiagorderService.queryDiagAfterOrder(pageSupportContext.getUserPin(), doctorId);
        if (CollectionUtil.isEmpty(diagAfterInfos) || MapUtils.isEmpty(diagAfterInfos.get(0))) {
            return;
        }
        Map<String,Object> diagAfterInfo = diagAfterInfos.get(0);
        if(!Objects.equals("JD8888",diagAfterInfo.get("tenantType"))){
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, diagAfterInfo);
    }
}
