package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.inspection.*;
import com.jd.newnethp.cps.center.export.service.inspection.InspectionQueryExport;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.InspectionQueryService;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 检验单查询
 *
 * @author yangqijie
 */
@Service
public class InspectionQueryServiceImpl implements InspectionQueryService {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private InspectionQueryExport inspectionQueryExport;


    @Override
    public InspectSheetInfoDTO queryInspectSheetBySheetId(String userPin, Long sheetId) {

        NhpClientInfo nhpClientInfo = RxClientUtil.getNhpClientInfo();
        logger.info("InspectionQueryServiceImpl->queryInspectSheetBySheetId,param,userPin:{},sheetId:{}", userPin, sheetId);
        JsfResult<InspectSheetInfoDTO> result = inspectionQueryExport.queryInspectSheetBySheetId(userPin, sheetId, nhpClientInfo);
        logger.info("InspectionQueryServiceImpl->queryInspectSheetBySheetId,result:{}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }

    /**
     * 根据检验单Id查sku信息
     * @param userPin
     * @param sheetId
     * @return
     */
    @Override
    public InspectSheetCouponDTO querySkuBySheetIdForCoupon( String userPin, Long sheetId) {

        NhpClientInfo nhpClientInfo = RxClientUtil.getNhpClientInfo();
        logger.info("InspectionQueryServiceImpl->querySkuBySheetIdForCoupon,param,userPin:{},sheetId:{}", userPin, sheetId);
        JsfResult<InspectSheetCouponDTO> result = inspectionQueryExport.querySkuBySheetIdForCoupon(sheetId, nhpClientInfo);
        logger.info("InspectionQueryServiceImpl->querySkuBySheetIdForCoupon,result:{}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }

    @Override
    public ExamineSheetDTO queryExamineBySheetId(String userPin, Long sheetId) {
        NhpClientInfo nhpClientInfo = RxClientUtil.getNhpClientInfo();
        logger.info("InspectionQueryServiceImpl->queryExamineBySheetId,userPin:{},sheetId:{}", userPin, sheetId);
        JsfResult<ExamineSheetDTO> result = inspectionQueryExport.queryExamineBySheetId(userPin, sheetId, nhpClientInfo);
        logger.info("InspectionQueryServiceImpl->queryExamineBySheetId,result:{}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }
    @Override
    public InspectSkuPerformableDTO checkInspectSkuPerformable(InspectSkuPerformableParam skuPerformableParam){
        if(Objects.isNull(skuPerformableParam) || StringUtil.isEmpty(skuPerformableParam.getUserPin()) || CollectionUtil.isEmpty(skuPerformableParam.getSkuInfoList())){
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.InspectionQueryServiceImpl.checkInspectSkuPerformable");
        try {
            NhpClientInfo nhpClientInfo = RxClientUtil.getNhpClientInfo();
            logger.info("InspectionQueryServiceImpl->checkInspectSkuPerformable,skuPerformableParam:{}", JsonUtil.toJSONString(skuPerformableParam));
            JsfResult<InspectSkuPerformableDTO> jsfResult = inspectionQueryExport.checkInspectSkuPerformable(skuPerformableParam,nhpClientInfo);
            logger.info("InspectionQueryServiceImpl->checkInspectSkuPerformable,result:{}", JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();
        } catch (Exception e) {
            logger.error("InspectionQueryServiceImpl->checkInspectSkuPerformable exception", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
