package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectionPackageRPC;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.skurecommend.ServiceTypeMessageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.submit.StableDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.StableDiagOrderExport;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.BaseDataInfoExport;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.InspectionPackageExport;
import com.jd.newnethp.diag.patient.center.export.core.service.healthrecord.PatientHealthRecordExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 检验套餐详情相关接口
 *
 * @author dupenglun
 * @date 2020-09-28 09:17
 */
@Service
public class InspectionPackageRPCImpl implements InspectionPackageRPC {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 检验套餐商品详情服务
     */
    @Resource
    private InspectionPackageExport inspectionPackageExport;

    /**
     * 定向单提交问诊
     */
    @Resource
    private StableDiagOrderExport stableDiagOrderExport;

    /**
     * 患者健康档案接口
     */
    @Resource
    private PatientHealthRecordExport patientHealthRecordExport;

    /**
     * 问诊单信息export
     */
    @Resource
    private NethpDiagInfoExportService nethpDiagInfoExportService;
    @Resource
    private BaseDataInfoExport baseDataInfoExport;

    @Override
    public List<ServiceTypeMessageDTO> getInspectionPackageDetails(List<String> skuIds) {
        logger.info("InspectionPackageRPCImpl-->getInspectionPackageDetails rpc skuIds={}", JsonUtil.toJSONString(skuIds));
        List<ServiceTypeMessageDTO> serviceTypeMessageDTOS = new ArrayList<>();
        try {
            Result<List<ServiceTypeMessageDTO>> result = inspectionPackageExport.getInspectionPackageDetails(skuIds);
            logger.info("InspectionPackageRPCImpl-->getInspectionPackageDetails rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                serviceTypeMessageDTOS = result.getData();
            }
        } catch (Throwable e) {
            logger.error("InspectionPackageRPCImpl-->getInspectionPackageDetails,error", e);
        }
        logger.info("InspectionPackageRPCImpl-->getInspectionPackageDetails is end serviceTypeMessageDTOS={}", JsonUtil.toJSONString(serviceTypeMessageDTOS));
        return serviceTypeMessageDTOS;
    }

    /**
     * 根据业务单号查询问诊信息
     *
     * @param businessId
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.InspectionPackageRPCImpl.getNethpDiagInfoByBusinessId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO getNethpDiagInfoByBusinessId(String businessId, String userPin) {
        logger.info("InspectionPackageRPCImpl-->getNethpDiagInfoByBusinessId rpc, businessId={}, userPin:{}", businessId, userPin);
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByBusinessId(businessId, userPin);
        logger.info("InspectionPackageRPCImpl-->getNethpDiagInfoByBusinessId rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    /**
     * 小鸟快验体检检验单报告解读定向下单
     *
     * @param stableDiagOrderExportParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.InspectionPackageRPCImpl.submitOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagOrderSubmitResult submitOrder(StableDiagOrderExportParam stableDiagOrderExportParam) {
        logger.info("InspectionPackageRPCImpl-->submitOrder rpc, stableDiagOrderExportParam={}", JsonUtil.toJSONString(stableDiagOrderExportParam));
        Result<DiagOrderSubmitResult> result = stableDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(null), stableDiagOrderExportParam, null);
        logger.info("InspectionPackageRPCImpl-->submitOrder rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    /**
     * 查询历史患者详情
     * 患者信息来源：
     * 1、健康档案
     * 2、医患关系
     *
     * @param userPin
     * @param patientId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.InspectionPackageRPCImpl.getPatientDetailInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientInfoDetailDTO getPatientDetailInfo(String userPin, Long patientId) {
        logger.info("InspectionPackageRPCImpl-->getPatientDetailInfo rpc, userPin={}, patientId={}", userPin, patientId);
        Result<PatientInfoDetailDTO> result = patientHealthRecordExport.getPatientDetailInfo(userPin, patientId);
        logger.info("InspectionPackageRPCImpl-->getPatientDetailInfo rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }
}
