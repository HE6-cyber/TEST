package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportDiagInfoInit")
public class PageSupportDiagInfoInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDiagInfoInitServiceImpl.class);

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long diagId = paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
        Long orderId = paramMap.get("orderId") != null ? Long.valueOf(paramMap.get("orderId").toString()) : null;
        Long currentDiagId = paramMap.get("currentDiagId") != null ? Long.valueOf(paramMap.get("currentDiagId").toString()) : null;
        DiagInfoDTO diagInfoDTO;
        if(diagId == null && orderId == null){
            return;
        }
        if(orderId != null){
            diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(orderId, pageSupportContext.getUserPin());
        }else {
            diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, pageSupportContext.getUserPin());
        }
        if(diagInfoDTO == null){
            return;
        }
        if(currentDiagId != null){
            DiagInfoDTO currentDiagInfoDTO = new DiagInfoDTO();
            if(currentDiagId != diagInfoDTO.getPlatformDiagId()){
                currentDiagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(currentDiagId, pageSupportContext.getUserPin());
            } else {
                BeanUtil.copyProperties(diagInfoDTO, currentDiagInfoDTO);
            }
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_CURRENT_DIAG_INFO, currentDiagInfoDTO);
        }

        String diagInfoIsNull = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SUPPORT_INIT_DATA_DIAG_INFO_IS_NULL, "");
        Map context = new HashMap();
        context.put("diagInfo", diagInfoDTO);
        context.put("innerBusinessData", JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData()));
        context.put("businessData", JsonUtil.parseObject(diagInfoDTO.getBusinessData()));
        Boolean elResult = (Boolean) AviatorEvaluator.execute(diagInfoIsNull, context, true);
        //因为疫情437场景值压力比较大，需要降低其他系统压力，所以在这里直接返回空，上下文就没数据了，快速间接的降级所有功能
        if(elResult){
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, diagInfoDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_INNER_BUSINESS_DATA, diagInfoDTO.getInnerBusinessDataInfo());
        //jslt解析InnerBusinessDataInfo对象异常
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_INNER_BUSINESS_DATA2, JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData()));
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUSINESS_DATA, JsonUtil.parseObject(diagInfoDTO.getBusinessData()));
        pageSupportContext.put(PageSupportConstant.IN_DIAG, DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus()) && !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus()));
        pageSupportContext.put(PageSupportConstant.WAIT_REPLY, DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus()) && !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus()));
    }
}
