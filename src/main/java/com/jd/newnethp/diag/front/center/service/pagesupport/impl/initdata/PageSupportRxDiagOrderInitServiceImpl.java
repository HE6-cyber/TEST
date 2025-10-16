package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * 处方卡片 - 问诊订单数据初始化接口
 *
 * @author shizhanwei3
 * @data 2021年11月02日
 */
@Slf4j
@Service("pageSupportRxDiagOrderInit")
public class PageSupportRxDiagOrderInitServiceImpl implements PageSupportInitData {

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        RxInfoDTO rxInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, RxInfoDTO.class);
        Long diagId = rxInfoDTO.getDiagId();
        if (diagId == null) {
            return;
        }
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, pageSupportContext.getUserPin());
        if (diagInfoDTO == null) {
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, diagInfoDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_INNER_BUSINESS_DATA, diagInfoDTO.getInnerBusinessDataInfo());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUSINESS_DATA, JsonUtil.parseObject(diagInfoDTO.getBusinessData()));
    }
}
