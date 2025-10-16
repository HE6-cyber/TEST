package com.jd.newnethp.diag.front.center.service.patient.quickvideo.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.service.TriageAssignExport;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.quickvideo.FindDoctorResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.quickvideo.PatientCallVideoResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.quickvideo.QuickVideoFlagEnum;
import com.jd.newnethp.diag.front.center.service.patient.quickvideo.QuickVideoService;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.QuickVideoDiagExport;
import com.jd.newnethp.in.diag.export.media.VideoExport;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 急速视频相关功能接口实现
 * @author: zhangkai317
 * @create: 2020-07-16 19:36
 **/
@Service
public class QuickVideoServiceImpl implements QuickVideoService {

    private Logger logger = LogUtil.getLogger(QuickVideoServiceImpl.class);

    @Autowired
    private TriageAssignExport triageAssignExport;

    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private VideoExport videoExport;
    @Autowired
    private QuickVideoDiagExport quickVideoDiagExport;

    @Override
    public FindDoctorResultDTO findQuickVideoDoctor(String userPin, Long diagId) {
        logger.info("QuickVideoServiceImpl-->findQuickVideoDoctor-->,userPin={},diagId={}",userPin,diagId);
        DiagInfoDTO diagInfoDTO = this.getDiagInfoMsg(userPin,diagId);
        boolean needFindDoctor = this.findDoctorChecker(diagInfoDTO);
        String doctor = diagInfoDTO.getReceptionDoctorPin();
        // 如果需要找医生才去找
        if(needFindDoctor){
            doctor = this.findDoctor(RxClientUtil.getRxClientDTO(""),diagInfoDTO.getOrderId());
        }

        Integer flag = QuickVideoFlagEnum.NO.getCode();
        // 获取不到配置默认3000毫秒
        Long pollingIntervalTime = 3000L;
        String innerBusinessDataString = diagInfoDTO.getInnerBusinessData();
        if(StringUtil.isNotBlank(innerBusinessDataString)){
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(innerBusinessDataString,InnerBusinessData.class);
            Integer businessScene = innerBusinessData.getBusinessScene();
            if(businessScene != null){
                // 取DUCC配置
                String timeStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIND_DOCTOR_POLLING_INTERVAL_TIME_SCENE,"3000");
                JSONObject jsonObject = JsonUtil.parseObject(timeStr);
                if(jsonObject.getLong(businessScene+"") != null){
                    pollingIntervalTime = jsonObject.getLong(businessScene+"");
                }
            }
        }
        // 找到了医生
        if(StringUtils.isNotBlank(doctor)){
            flag = QuickVideoFlagEnum.YES.getCode();
        }
        return new FindDoctorResultDTO(pollingIntervalTime,flag);
    }

    /**
     * @Description: 患者呼叫医生
     * @Param:
     * @return:
     * @Author: zhangkai317
     * @Date: 2020/7/17
     */
    @Override
    public PatientCallVideoResultDTO patientCallVideo(String userPin, Long diagId) {
        logger.info("QuickVideoServiceImpl-->patientCallVideo-->,userPin={},diagId={}",userPin,diagId);
        DiagInfoDTO diagInfoDTO = this.getDiagInfoMsg(userPin,diagId);
        // 校验本业务
        this.patientCallVideoChecker(diagInfoDTO);
        return new PatientCallVideoResultDTO(Boolean.TRUE.equals(callVideo(diagInfoDTO)) ?
                QuickVideoFlagEnum.YES.getCode() : QuickVideoFlagEnum.NO.getCode());
    }


    /**
     * 获取问诊单信息
     * @param userPin
     * @param diagId
     * @return
     */
    private DiagInfoDTO getDiagInfoMsg(String userPin, Long diagId){
        logger.info("QuickVideoServiceImpl-->getDiagInfoMsg--> request param,userPin={},diagId={}",userPin,diagId);
        if(diagId == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Result<DiagInfoDTO> diagInfoDTOResult = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId,userPin);
        logger.info("QuickVideoServiceImpl-->getDiagInfoMsg-->,result = {},userPin={},diagId={}",JsonUtil.toJSONStringWithDateFormat(diagInfoDTOResult),userPin,diagId);
        return this.baseDiagInfoChecker(diagInfoDTOResult);
    }


    /**
    * @Description: 急速视频找医生校验
    * @Param: diagInfoDTOResult
    * @return:
    * @Author: zhangkai317
    * @Date: 2020/7/16
    */
    private DiagInfoDTO baseDiagInfoChecker(Result<DiagInfoDTO> diagInfoDTOResult){
        if(diagInfoDTOResult == null || !DefaultErrorCode.SUCCESS.getCode().equals(diagInfoDTOResult.getCode())){
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        DiagInfoDTO diagInfoDTO = diagInfoDTOResult.getData();
        logger.info("QuickVideoServiceImpl-->baseDiagInfoChecker-->,diagResult={}",JsonUtil.toJSONStringWithDateFormat(diagInfoDTO));
        if(diagInfoDTO == null){
            throw new BusinessException(AppBusinessErrorCode.FIND_NOT_DIAG_ORDER);

        }
        return diagInfoDTO;

    }

    /**
     * 找医生业务校验
     * @param diagInfoDTO
     */
    private boolean findDoctorChecker(DiagInfoDTO diagInfoDTO){
        // 待接诊需要找医生
        if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
            return true;
        }
        // 非医生确认，表示订单状态不对，需要抛出异常
        if(!(DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus()))){
            logger.info("QuickVideoServiceImpl-->findDoctorChecker,userPin:{},diagId:{},问诊单状态与业务不匹配！", diagInfoDTO.getUserPin(),diagInfoDTO.getPlatformDiagId());
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_ERROR);
        }
        return false;
    }

    /**
     * 患者呼叫校验
     * @param diagInfoDTO
     */
    private void patientCallVideoChecker(DiagInfoDTO diagInfoDTO){
        if(!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
            logger.info("QuickVideoServiceImpl-->patientCallVideoChecker,userPin:{},diagId:{},问诊单状态与业务不匹配！", diagInfoDTO.getUserPin(),diagInfoDTO.getPlatformDiagId());
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_ERROR);
        }
    }

    /**
     * 呼叫视频
     * @param diagInfoDTO
     * @return
     */
    private Boolean callVideo(DiagInfoDTO diagInfoDTO){
        logger.info("QuickVideoServiceImpl->patientCallVideo,patientStartVideo,request userPin={},receptionDoctorPin={},diagId={}",diagInfoDTO.getUserPin(),diagInfoDTO.getReceptionDoctorPin(),diagInfoDTO.getPlatformDiagId());
        Result<Boolean> video = videoExport.patientStartVideo(RxClientUtil.getRxClientDTO(""),
                diagInfoDTO.getUserPin(),diagInfoDTO.getReceptionDoctorPin(), diagInfoDTO.getPlatformDiagId());
        logger.info("QuickVideoServiceImpl->patientCallVideo,patientStartVideo,result userPin={},receptionDoctorPin={},diagId={},result={}",diagInfoDTO.getUserPin(),diagInfoDTO.getReceptionDoctorPin(),diagInfoDTO.getPlatformDiagId(),video);
        if(video == null || !DefaultErrorCode.SUCCESS.getCode().equals(video.getCode())){
                logger.info("QuickVideoServiceImpl->patientCallVideo,patientStartVideo,呼叫异常 userPin={},diagId={},result={}",diagInfoDTO.getUserPin(),diagInfoDTO.getPlatformDiagId(),video);
            throw new BusinessException(AppBusinessErrorCode.DIAG_CALL_DOCTOR_ERROR);
        }
        logger.info("QuickVideoServiceImpl->patientCallVideo,patientStartVideo,video={}", JsonUtil.toJSONStringWithDateFormat(video));
        return video.getData();
    }


    /**
    * @Description: 找空闲医生
    * @Param: 
    * @return: 
    * @Author: zhangkai317
    * @Date: 2020/7/16
    */
    private String findDoctor(RxClientDTO rxClientDTO, long orderId){
        logger.info("QuickVideoServiceImpl->findQuickVideoDoctor,findDoctor orderId={}", orderId);
        Result<String> pinByOrderId = triageAssignExport.getFastVideoAssignPinByOrderId(rxClientDTO, orderId);
        logger.info("QuickVideoServiceImpl->findQuickVideoDoctor,findDoctor orderId={}, result={}",orderId, JsonUtil.toJSONStringWithDateFormat(pinByOrderId));
        if (pinByOrderId != null && DefaultErrorCode.SUCCESS.getCode().equals(pinByOrderId.getCode())) {
            return pinByOrderId.getData();
        }
        return null;
    }
}
