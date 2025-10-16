package com.jd.newnethp.diag.front.center.service.doublecall.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.doublecall.DoubleMobileCallService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doublecall.DoubleMobileCallRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.media.diag.export.media.param.CallerInfo;
import com.jd.newnethp.media.diag.export.media.param.DoubleCallParam;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

@Service
public class DoubleMobileCallServiceImpl implements DoubleMobileCallService {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DoubleMobileCallRpc doubleMobileCallRpc;
    @Resource
    private OrderServiceRpc orderServiceRpc;
    @Resource
    private DoctorBaseRpc doctorBaseRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean doubleMobileCall(Map param, String userPin) {
        try {
            JsfGwRequest jsfGwRequest = new JsfGwRequest(param);
            String body = jsfGwRequest.getBody();
            // 校验请求体
            if (StringUtil.isBlank(body)) {
                logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall-->参数异常body:{}",JsonUtil.toJSONString(body));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            JSONObject jsonObject = JSONObject.parseObject(body);
            Object diagIdObject = jsonObject.get("diagId");
            if (Objects.isNull(diagIdObject)) {
                logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall-->参数异常diagIdObject:{}",JsonUtil.toJSONString(diagIdObject));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Long diagId = Long.valueOf((String) diagIdObject);
            // 获取问诊单信息
            DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, userPin);
            logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall-->diagDetailDTO:{}",JsonUtil.toJSONString(diagDetailDTO));
            // 校验
            DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
            if (diagInfoDTO == null) {
                logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 上下文中不存在问诊单信息");
                return false;
            }
            // 如果问诊单不在进行中，或者已取消，则不允许再进行呼叫
            if (!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())
                    || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus())
                    || CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())
            ) {
                logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 问诊单不在进行中或已取消");
                throw new BusinessException(AppBusinessErrorCode.DIAG_NOT_DOING);
            }
            // 285 门诊大厅—电话问诊    286 门诊大厅—视频问诊     278 夜间速诊
            if (StringUtil.isNotBlank(diagInfoDTO.getInnerBusinessData())) {
                InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
                if (innerBusinessData != null && innerBusinessData.getBusinessScene() != null) {
                    if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ALLOW_DOUBLE_CALL_SCENE, innerBusinessData.getBusinessScene() + "")) {
                        logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 业务数据（内部使用）InnerBusinessData业务场景参数BusinessScene不在规定范围内");
                        return false;
                    }
                } else {
                    logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 业务数据（内部使用）InnerBusinessData参数BusinessScene为空");
                    return false;
                }
            } else {
                logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 业务数据（内部使用）InnerBusinessData为空");
                return false;
            }
            DoctorInfoDTO doctorInfoDTO = doctorBaseRpc.getDoctorInfoByPin(StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
            if (doctorInfoDTO == null) {
                logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> 医生未查到");
                return false;
            }
            logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall-->doctorInfoDTO:{}",JsonUtil.toJSONString(doctorInfoDTO));
            // 构建参数doubleCallParam
            DoubleCallParam doubleCallParam = getDoubleCallParam(diagInfoDTO, doctorInfoDTO);
            logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall doubleCallParam={}", JsonUtil.toJSONString(doubleCallParam));
            Boolean result = doubleMobileCallRpc.doubleMobileCall(doubleCallParam);
            logger.info("DoubleMobileCallServiceImpl-->doubleMobileCall result={}", JsonUtil.toJSONString(result));
            return result;
        } catch (Exception e) {
            logger.error("DoubleMobileCallServiceImpl#doubleMobileCall -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }

    /**
     * 构建参数doubleCallParam
     * @param diagInfoDTO
     * @return  DoubleCallParam
     */
    private DoubleCallParam getDoubleCallParam(DiagInfoDTO diagInfoDTO, DoctorInfoDTO doctorInfoDTO) {
        DoubleCallParam doubleCallParam = new DoubleCallParam();
        // 电话发起人角色,1运营2系统3医生4患者
        doubleCallParam.setOrganizerRole((byte) 4);
        // 电话发起人信息,系统呼叫传system,其他传实际人pin
        doubleCallParam.setOrganizerPin(diagInfoDTO.getUserPin());
        // 电话跟问诊单关联的话businessId传问诊单号diagid,businessType传10
        doubleCallParam.setBusinessId(String.valueOf(diagInfoDTO.getPlatformDiagId()));
        doubleCallParam.setBusinessType("10");
        // 设置双呼场景值
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        if (innerBusinessData != null) {
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_SCENE_DOUBLE_CALL_SCENE, "");
            if (StringUtil.isNotBlank(stringConfig)) {
                JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
                if (jsonObject != null && jsonObject.containsKey(innerBusinessData.getBusinessScene() + "")) {
                    doubleCallParam.setScene(jsonObject.getString(innerBusinessData.getBusinessScene() + ""));
                }
            }
        }
        // 电话中台没有兜底，无法获取scene则抛出异常
        if (StringUtil.isBlank(doubleCallParam.getScene())) {
            logger.info("DoubleMobileCallServiceImpl#getDoubleCallParam -> 获取双呼场景值失败");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 判断是否使用950号码呼叫：当订单上的灰度标表明使用950时，需同时判断ducc开关是否打开，打开为950；当订单上的灰度标表明不使用950时，使用010；
        boolean flag = false;
        JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
        if (jsonObject != null) {
            String businessGraySign = jsonObject.get("businessGraySign") + "";
            boolean businessGraySignJudge = judge950(businessGraySign);
            if (businessGraySignJudge) {
                flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.TELEPHONE_NUMBER_SWITCH, true);
            }
        }
        doubleCallParam.setNumberSwitch(flag ? 2 : 1);
        // 号码呼叫顺序：1 -同时呼叫 ；2-顺序呼（010同时呼叫；950顺序呼叫；）
        doubleCallParam.setCallOrder(flag ? 2 : 1);
        // 与会人员
        CallerInfo callerInfo= new CallerInfo();
        callerInfo.setPhoneNum(diagInfoDTO.getAppointmentPhone());
        callerInfo.setPin(diagInfoDTO.getUserPin());
        // 此人角色,1运营2系统3医生4患者
        callerInfo.setRole(4);
        doubleCallParam.setCallerInfoa(callerInfo);
        CallerInfo callerInfo1= new CallerInfo();
        callerInfo1.setPhoneNum(doctorInfoDTO.getPhone());
        callerInfo1.setPin(StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
        // 此人角色,1运营2系统3医生4患者
        callerInfo1.setRole(3);
        doubleCallParam.setCallerInfob(callerInfo1);
        return doubleCallParam;
    }

    private boolean judge950(String businessGraySign) {
        if (StringUtil.isBlank(businessGraySign)) {
            logger.info("DoubleMobileCallServiceImpl#judge950 -> businessGraySign is null");
            return false;
        }
        char[] target = businessGraySign.toCharArray();
        int index = target.length - 1;
        return "1".equals(String.valueOf(target[index]));
    }

}