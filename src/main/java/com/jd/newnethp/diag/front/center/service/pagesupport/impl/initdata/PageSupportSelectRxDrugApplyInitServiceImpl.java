package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.nethp.rx.doctor.export.dto.RxSkuAdjustApplyResultsDTO;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.param.SelectRxSkuAdjustApplyParam;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 查询调药申请
 * @author zhangkai317
 * @data 2021年11月11日
 */
@Slf4j
@Service("pageSupportSelectRxDrugApplyInit")
public class PageSupportSelectRxDrugApplyInitServiceImpl implements PageSupportInitData {
    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_IS_MODIFIED_RX, false);
        RxInfoDTO rxInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, RxInfoDTO.class);
        Long diagId = rxInfoDTO.getDiagId();
        SelectRxSkuAdjustApplyParam selectRxSkuAdjustApplyParam = new SelectRxSkuAdjustApplyParam();
        selectRxSkuAdjustApplyParam.setUserPin(pageSupportContext.getUserPin());
        selectRxSkuAdjustApplyParam.setDiagId(diagId);
        try{
            RxSkuAdjustApplyResultsDTO rxSkuAdjustApplyResultsDTO = rxCenterPatientExportServiceRpc.selectRxSkuAdjustApply(selectRxSkuAdjustApplyParam);
            if(rxSkuAdjustApplyResultsDTO != null) {
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_SELECT_RX_DRUG_APPLY, rxSkuAdjustApplyResultsDTO);
            }
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_IS_MODIFIED_RX, rxSkuAdjustApplyResultsDTO != null && CollectionUtil.isNotEmpty(rxSkuAdjustApplyResultsDTO.getRxMidSkuResult()));
        }catch (Exception e){
            log.error("PageSupportSelectRxDrugApplyInitServiceImpl-->initData error",e);
        }
    }
}
