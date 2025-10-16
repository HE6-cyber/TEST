package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTODoctor;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTOPatient;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.param.DiagOrderListExportParam;
import com.jd.newnethp.diag.front.center.service.patient.lrj.domain.QuickVideoDiag;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjDiagRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.QuickVideoDiagDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.GetDiagDetailByIdData;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.GetDiagDetailByIdDataDoctor;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.GetDiagDetailByIdDataPatient;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderListOneResult;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.DiagOrderListExport;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.EnterDiagExport;
import com.jd.newnethp.in.diag.export.media.VideoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 老人机 问诊rpc
 *
 * @author xuheng21
 * @date 2019-11-20 16:13
 */
@Service
public class LrjDiagRpcImpl implements LrjDiagRpc {
    /***/
    private Logger logger = LogUtil.getLogger(LrjDiagRpcImpl.class);

    /**
     * diagOrderListExport
     */
    @Autowired
    private DiagOrderListExport diagOrderListExport;

    /**
     * enterDiagExport
     */
    @Autowired
    private EnterDiagExport enterDiagExport;
    /**
     * 空闲医生pin
     */
    @Autowired
    private VideoExport videoExport;
    /**
     * nethpDiagInfoExportService
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjDiagRpcImpl.showDiagListByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOrderListDTO> showDiagListByParam(DiagOrderListExportParam diagOrderListExportParam) {
        List<DiagOrderListDTO> diagOrderListDTOList = null;
        if (diagOrderListExportParam == null) {
            return diagOrderListDTOList;
        }
        com.jd.newnethp.diag.patient.center.export.core.param.DiagOrderListExportParam param = new com.jd.newnethp.diag.patient.center.export.core.param.DiagOrderListExportParam();
        BeanUtil.copyProperties(diagOrderListExportParam, param);
        logger.info("LrjDiagRpcImpl-->showDiagListByParam before param={}", JsonUtil.toJSONString(param));
        Result<List<DiagOrderListOneResult>> result = diagOrderListExport.showDiagListByParam(param);
        logger.info("LrjDiagRpcImpl-->showDiagListByParam after={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            String jsonString = JsonUtil.toJSONString(result.getData());
            diagOrderListDTOList = JsonUtil.parseArray(jsonString, DiagOrderListDTO.class);
        }
        return diagOrderListDTOList;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjDiagRpcImpl.enterDiagHaveDiagIdPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public GetDiagDetailByIdDTO enterDiagHaveDiagIdPin(String userPin, Long diagId) {
        GetDiagDetailByIdDTO getDiagDetailByIdDTO = null;
        if (StringUtil.isEmpty(userPin) || diagId == null) {
            return getDiagDetailByIdDTO;
        }
        logger.info("LrjDiagRpcImpl-->enterDiagHaveDiagIdPin before userPin={} diagId={}", userPin, diagId);
        Result<GetDiagDetailByIdData> result = enterDiagExport.enterDiagHaveDiagIdPin(userPin, diagId);
        logger.info("LrjDiagRpcImpl-->enterDiagHaveDiagIdPin after={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            GetDiagDetailByIdData data = result.getData();
            GetDiagDetailByIdDataPatient patient = data.getPatient();
            GetDiagDetailByIdDataDoctor doctor = data.getDoctor();
            String dataStr = JsonUtil.toJSONString(data);
            String patientStr = JsonUtil.toJSONString(patient);
            String doctorStr = JsonUtil.toJSONString(doctor);
            getDiagDetailByIdDTO = JsonUtil.parseObject(dataStr, GetDiagDetailByIdDTO.class);
            GetDiagDetailByIdDTOPatient getDiagDetailByIdDTOPatient = JsonUtil.parseObject(patientStr, GetDiagDetailByIdDTOPatient.class);
            GetDiagDetailByIdDTODoctor getDiagDetailByIdDTODoctor = JsonUtil.parseObject(doctorStr, GetDiagDetailByIdDTODoctor.class);
            getDiagDetailByIdDTO.setPatient(getDiagDetailByIdDTOPatient);
            getDiagDetailByIdDTO.setDoctor(getDiagDetailByIdDTODoctor);
        }
        return getDiagDetailByIdDTO;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjDiagRpcImpl.getDiagInfoUnFinishedByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagInfoDTO> getDiagInfoUnFinishedByUserPin(String userPin, List<Integer> diagTypes) {
        logger.info("LrjDiagRpcImpl-->getDiagInfoUnFinished,before,userPin={}，diagTypes={}", userPin, JsonUtil.toJSONString(diagTypes));
        Result<List<DiagInfoDTO>> result = nethpDiagInfoExportService.getDiagInfoUnFinishedByUserPin(userPin, diagTypes);
        logger.info("LrjDiagRpcImpl-->getDiagInfoUnFinished,before,result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        } else {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjDiagRpcImpl.getQuickVideoDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public QuickVideoDiag getQuickVideoDiagId(String userPin) {
        QuickVideoDiag quickVideoDiag = new QuickVideoDiag();

        logger.info("LrjDiagRpcImpl-->getQuickVideoDiagId,before,userPin={}", userPin);
        //获取问诊中的 急速视频的订单
        Result<Long> result = nethpDiagInfoExportService.getQuickVideoIngDiagId(userPin);
        logger.info("LrjDiagRpcImpl-->getQuickVideoDiagId,getQuickVideoIngDiagId {} {}", userPin, JsonUtil.toJSONStringWithDateFormat(result));
        Long diagId = null;
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            diagId = result.getData();
            if (diagId != null) {
                quickVideoDiag.setIngDiagId(diagId);
                return quickVideoDiag;
            }
        }

        //查询待接诊的问诊单
        Result<QuickVideoDiagDTO> quickVideoDiagDTOResult = nethpDiagInfoExportService.getQuickVideoWaritDiagId(userPin);
        QuickVideoDiagDTO data = quickVideoDiagDTOResult.getData();
        if (data != null) {
            Long waitOrderId = data.getWaitOrderId();
            Long waritDiagId = data.getWaritDiagId();
            quickVideoDiag.setWaritDiagId(waritDiagId);
            quickVideoDiag.setWaitOrderId(waitOrderId);
        }
        return quickVideoDiag;
    }

    /**
     * 获取问诊中的急速视频的问诊单
     *
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjDiagRpcImpl.getQuickPhoneDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public QuickVideoDiag getQuickPhoneDiagId(String userPin) {
        QuickVideoDiag quickVideoDiag = new QuickVideoDiag();

        logger.info("LrjDiagRpcImpl-->getQuickPhoneDiagId,before,userPin={}", userPin);
        //获取问诊中的 急速语音的订单
        Result<Long> result = nethpDiagInfoExportService.getQuickPhoneIngDiagId(userPin);
        logger.info("LrjDiagRpcImpl-->getQuickPhoneDiagId,getQuickVideoIngDiagId {} {}", userPin, JsonUtil.toJSONStringWithDateFormat(result));

        Long diagId = getDiagId(result);

        if (diagId != null) {
            quickVideoDiag.setIngDiagId(diagId);
            return quickVideoDiag;
        }

        //查询待接诊的极速语音问诊单
        Result<QuickVideoDiagDTO> quickVideoDiagDTOResult = nethpDiagInfoExportService.getQuickPhoneWaritDiagId(userPin);
        QuickVideoDiagDTO data = quickVideoDiagDTOResult.getData();
        if (data != null) {
            Long waitOrderId = data.getWaitOrderId();
            Long waritDiagId = data.getWaritDiagId();
            quickVideoDiag.setWaritDiagId(waritDiagId);
            quickVideoDiag.setWaitOrderId(waitOrderId);
        }
        return quickVideoDiag;
    }

    /**
     * 获取结果
     */
    private Long getDiagId(Result<Long> result) {
        Long diagId = null;
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            diagId = result.getData();
        }
        return diagId;
    }

}
