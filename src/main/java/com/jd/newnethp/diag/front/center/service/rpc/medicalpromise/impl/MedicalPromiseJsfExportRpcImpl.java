package com.jd.newnethp.diag.front.center.service.rpc.medicalpromise.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.medicalpromise.MedicalPromiseJsfExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.o2oservice.common.result.response.Response;
import com.jdh.o2oservice.export.medicalpromise.MedicalPromiseJsfExport;
import com.jdh.o2oservice.export.medicalpromise.dto.MedicalPromiseDTO;
import com.jdh.o2oservice.export.medicalpromise.query.MedicalPromiseRequest;
import com.jdh.o2oservice.export.report.MedicalReportExport;
import com.jdh.o2oservice.export.report.dto.MedicalReportSummaryDTO;
import com.jdh.o2oservice.export.report.query.OuterOrderRequest;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author xuheng
 * @Classname MedicalPromiseJsfExportRpcImpl
 * @Description 查询检测单信息
 * @Date 2024/12/2 下午9:15
 */
@Service
public class MedicalPromiseJsfExportRpcImpl implements MedicalPromiseJsfExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private MedicalPromiseJsfExport medicalPromiseJsfExport;

    @Autowired
    private MedicalReportExport medicalReportExport;

    @Override
    @JProfiler(jKey = "rpc.medical.MedicalPromiseJsfExportRpcImpl.queryMedicalPromise", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MedicalPromiseDTO queryMedicalPromise(MedicalPromiseRequest medicalPromiseRequest) {
        try {
            logger.info("MedicalPromiseJsfExportRpcImpl#queryMedicalPromise -> medicalPromiseRequest={}", JsonUtil.toJSONString(medicalPromiseRequest));
            if(medicalPromiseRequest == null || medicalPromiseRequest.getMedicalPromiseId() == null){
                return null;
            }
            Response<MedicalPromiseDTO> result = medicalPromiseJsfExport.queryMedicalPromise(medicalPromiseRequest);
            logger.info("MedicalPromiseJsfExportRpcImpl#queryMedicalPromise -> result={}", JsonUtil.toJSONString(result));
            if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("MedicalPromiseJsfExportRpcImpl#queryMedicalPromise -> has error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.medical.MedicalPromiseJsfExportRpcImpl.queryListByMedPromiseId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MedicalReportSummaryDTO queryListByMedPromiseId(OuterOrderRequest outerOrderRequest) {
        try {
            logger.info("MedicalPromiseJsfExportRpcImpl#queryListByMedPromiseId -> outerOrderRequest={}", JsonUtil.toJSONString(outerOrderRequest));
            if(outerOrderRequest == null || outerOrderRequest.getMedicalPromiseId() == null){
                return null;
            }
            Response<MedicalReportSummaryDTO> medicalReportSummaryDTOResponse = medicalReportExport.queryListByMedPromiseId(outerOrderRequest);
            logger.info("MedicalPromiseJsfExportRpcImpl#queryListByMedPromiseId -> result={}", JsonUtil.toJSONString(medicalReportSummaryDTOResponse));
            if(medicalReportSummaryDTOResponse !=null && BusinessErrorCode.SUCCESS.getCode().equals(medicalReportSummaryDTOResponse.getCode()) && medicalReportSummaryDTOResponse.getData()!=null){
                return medicalReportSummaryDTOResponse.getData();
            }
        } catch (Exception e) {
            logger.error("MedicalPromiseJsfExportRpcImpl#queryListByMedPromiseId -> has error", e);
        }
        return null;
    }
}
