package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.DelInquiryHisParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.service.PatientExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author liliting1
 * @Date 2022/10/21 11:35 上午
 */
@Service
public class PatientExportRpcImpl implements PatientExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PatientExportRpcImpl.class);

    @Resource
    private PatientExport patientExport;


    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.PatientExportRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<Map<String, Object>> queryDiagInfoList(QueryPatientDiagParam queryPatientDiagParam) {
        try {
            logger.info("PatientExportRpcImpl->queryDiagInfoList|jsf-call-before,param={}",JsonUtil.toJSONString(queryPatientDiagParam));
            final JsfResult<List<Map<String, Object>>> listJsfResult = patientExport.queryDiagInfoList(queryPatientDiagParam, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("PatientExportRpcImpl->queryDiagInfoList|jsf-call-after,result={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && listJsfResult.isSuccess()){
                List<Map<String, Object>> data = listJsfResult.getData();
                if (CollectionUtil.isNotEmpty(data)) {
                    data.forEach(DiagInfoUtil::setDoctorMsg);
                }
                return data;
            }
        }catch (Exception e){
           logger.error("PatientExportRpcImpl->queryDiagInfoList|error|rpc调用异常",e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     *
     * @param delInquiryHisParam
     * @return
     */
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.PatientExportRpcImpl.deleteInquiryHistory", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Boolean deleteInquiryHistory(DelInquiryHisParam delInquiryHisParam) {
        try {
            logger.info("PatientExportRpcImpl->deleteInquiryHistory|jsf-call-before,param={}",JsonUtil.toJSONString(delInquiryHisParam));
            final JsfResult<Boolean> listJsfResult = patientExport.delInquiryHistory(delInquiryHisParam,ClientUtil.buildNhpClientInfo(null));
            logger.info("PatientExportRpcImpl->deleteInquiryHistory|jsf-call-after,result={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && listJsfResult.isSuccess()){
                return listJsfResult.getData();
            }
        }catch (Exception e){
            logger.error("PatientExportRpcImpl->deleteInquiryHistory|error|rpc调用异常",e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

}