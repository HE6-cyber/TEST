package com.jd.newnethp.diag.front.center.service.doctor.ant.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.common.Result;
import com.jd.nethp.export.dto.DoctorPracticeDTO;
import com.jd.nethp.export.dto.QualificationDTO;
import com.jd.nethp.export.param.DoctorAdeptIntroductionParam;
import com.jd.nethp.export.param.DoctorBaseInfoParam;
import com.jd.nethp.export.param.DoctorImgParam;
import com.jd.nethp.export.service.DoctorExportToDoctorAppService;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.AntHttpClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.DoctorStatusSyncParam;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.FrontDoctorImgParam;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.QualificationParam;
import com.jd.newnethp.diag.front.center.service.doctor.ant.AntDoctorService;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorAuthStatus;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntResponseVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.request.AntAccessTokenParam;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.patient.center.export.core.service.color.UserBaseInfoColorExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 蚂蚁大夫医生端服务
 *
 * @author madekai
 * @date 2019-12-14 15:48
 */
@Service
public class AntDoctorServiceImpl implements AntDoctorService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Value("${ant.doctorSync.topic}")
    private String antDoctorSyncTopic;

    @Value("${ant.doctorStatusSync.topic}")
    private String antDoctorStatusSyncTopic;

    @Resource
    private DoctorExportToDoctorAppService doctorExportToDoctorAppService;

    @Resource
    private WxServiceRpc wxServiceRpc;

    @Resource
    private UserBaseInfoColorExport userBaseInfoColorExport;

    @Resource
    private MessageProducer messageProducer;

    @Autowired
    private LrjAuthRpc lrjAuthRpc;
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<AntAccessTokenParam>> AntResultModel_TYPE = new TypeReference<AntResponseVo<AntAccessTokenParam>>() {};
    private static final TypeReference<AntResponseVo<String>> AntResultModel_String_TYPE = new TypeReference<AntResponseVo<String>>() {};

    @Resource
    DuccUtil duccUtil;

    @Override
    public QualificationDTO getQualificationByPin(String doctorPin, Short source) {
        logger.info("AntDoctorServiceImpl-->getQualificationByPin doctorPin={} source={}", doctorPin, source);
        Result<QualificationDTO> rpcResult = doctorExportToDoctorAppService.getQualificationByPin(doctorPin);
        logger.info("AntDoctorServiceImpl-->getQualificationByPin rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (null != rpcResult && rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) && null != rpcResult.getData()) {
            QualificationDTO qualificationDTO = rpcResult.getData();
            //蚂蚁大夫查询资质信息时，若查询的医生为京东医生，且资质认证状态为审核中或审核通过，同步医生信息到蚂蚁大夫
            if (DoctorSourceEnum.ANT.getSource().equals(source) && !DoctorSourceEnum.ANT.getSource().equals(qualificationDTO.getSource())
                    && !QualificationStatusEnum.UN_FINISHED.getStatus().equals(qualificationDTO.getQualificationStatus())
                    && !QualificationStatusEnum.REJECTED.getStatus().equals(qualificationDTO.getQualificationStatus())) {
                try {
                    syncDoctorDataToAntPlatform(buildQualificationParam(qualificationDTO));
                }catch (Exception e){
                    logger.error("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform error", e);
                }
            }
            return qualificationDTO;
        }
        return null;
    }

    @Override
    public JsfResult<Boolean> saveQualification(QualificationParam qualificationParam) {
        logger.info("AntDoctorServiceImpl-->saveQualification qualificationParam={}", qualificationParam);
        //判断来源是否是药企邀请
        if (qualificationParam.getSourceMark() != null && qualificationParam.getSourceMark() == 1) {
            logger.info("AntDoctorServiceImpl-->saveQualification 药企邀请source:{}", qualificationParam.getSourceMark());
            String pinByMobile = lrjAuthRpc.getPinByMobile(qualificationParam.getPhone());
            logger.info("AntDoctorServiceImpl-->saveQualification pinByMobile={}", pinByMobile);
            if (StringUtil.isBlank(pinByMobile)) {
                throw new BusinessException(AppBusinessErrorCode.NO_DOCTOR_DATA);
            }
            if (StringUtil.isBlank(qualificationParam.getInviteCode())) {
                throw new BusinessException(AppBusinessErrorCode.NO_INVITE_CODE);
            }
            qualificationParam.setInviter(null);
            qualificationParam.setPin(pinByMobile);
        }
        //判断来源是否是医生互相邀请
        if (qualificationParam.getSourceMark() != null && qualificationParam.getSourceMark() == 2) {
            qualificationParam.setInviteCode(null);
            if (StringUtil.isBlank(qualificationParam.getInviter())) {
                throw new BusinessException(AppBusinessErrorCode.NO_INVITE_CODE);
            }
        }
        //资质信息保存1
        DoctorBaseInfoParam doctorBaseInfoParam = buildDoctorBaseInfoParam(qualificationParam);
        logger.info("AntDoctorServiceImpl-->saveBaseInfo doctorBaseInfoParam={}", JsonUtil.toJSONStringWithDateFormat(doctorBaseInfoParam));
        Result<Boolean> baseInfoResut = doctorExportToDoctorAppService.saveBaseInfo(doctorBaseInfoParam);
        logger.info("AntDoctorServiceImpl-->saveBaseInfo rpcResult={}", JsonUtil.toJSONString(baseInfoResut));
        if (baseInfoResut == null) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        if (!baseInfoResut.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || !baseInfoResut.getData().equals(Boolean.TRUE)) {
            return transferResult(baseInfoResut);
        }
        //资质信息保存2
        DoctorAdeptIntroductionParam doctorAdeptIntroductionParam = buildDoctorAdeptIntroductionParam(qualificationParam);
        logger.info("AntDoctorServiceImpl-->saveAdeptByPin doctorAdeptIntroductionParam={}", JsonUtil.toJSONString(doctorAdeptIntroductionParam));
        Result<Boolean> adeptResult = doctorExportToDoctorAppService.saveAdeptByPin(doctorAdeptIntroductionParam);
        logger.info("AntDoctorServiceImpl-->saveAdeptByPin rpcResult={}", JsonUtil.toJSONString(adeptResult));
        if (adeptResult == null) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        if (!adeptResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || !adeptResult.getData().equals(Boolean.TRUE)) {
            return transferResult(adeptResult);
        }
        //资质信息保存3
        DoctorImgParam doctorImgParam = buildDoctorImgParam(qualificationParam);
        logger.info("AntDoctorServiceImpl-->saveImgs doctorImgParam={}", JsonUtil.toJSONString(doctorImgParam));
        Result<Boolean> imgResult = doctorExportToDoctorAppService.saveImgs(doctorImgParam);
        logger.info("AntDoctorServiceImpl-->saveImgs rpcResult={}", JsonUtil.toJSONString(imgResult));
        if (imgResult == null) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        if (!imgResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || !imgResult.getData().equals(Boolean.TRUE)) {
            return transferResult(imgResult);
        }
        //蚂蚁大夫信息同步
        if (DoctorSourceEnum.ANT.getSource().equals(qualificationParam.getSource())) {
            qualificationParam.setQualificationStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
            sendDoctorInfoMessage(qualificationParam);
        }
        return JsfResultUtil.buildSuccessJsfResult(Boolean.TRUE);
    }

    @Override
    public DoctorPracticeDTO getPracticeByPin(String doctorPin) {
        logger.info("AntDoctorServiceImpl-->getPracticeByPin doctorPin={}", doctorPin);
        Result<DoctorPracticeDTO> rpcResult = doctorExportToDoctorAppService.getPracticeByPin(doctorPin);
        logger.info("AntDoctorServiceImpl-->getPracticeByPin rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (null != rpcResult && rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode())) {
            return rpcResult.getData();
        }
        return null;
    }

    @Override
    public JsfResult<Boolean> savePracticeImgs(FrontDoctorImgParam frontDoctorImgParam) {
        DoctorImgParam doctorImgParam = buildDoctorImgParam(frontDoctorImgParam);
        logger.info("AntDoctorServiceImpl-->savePracticeImgs doctorImgParam={}", doctorImgParam);
        Result<Boolean> rpcResult = doctorExportToDoctorAppService.savePracticeImgs(doctorImgParam);
        logger.info("AntDoctorServiceImpl-->savePracticeImgs rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (rpcResult == null) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        if (!rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || !rpcResult.getData().equals(Boolean.TRUE)) {
            return transferResult(rpcResult);
        }
        if (DoctorSourceEnum.ANT.getSource().equals(frontDoctorImgParam.getSource())) {
            DoctorStatusSyncParam doctorStatusSyncParam = new DoctorStatusSyncParam();
            doctorStatusSyncParam.setDoctorPin(frontDoctorImgParam.getPin());
            doctorStatusSyncParam.setAuthType(DoctorAuthTypeEnum.PRACTICE.getType());
            doctorStatusSyncParam.setAuthStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            sendDoctorStatusMessage(doctorStatusSyncParam);
        }
        return JsfResultUtil.buildSuccessJsfResult(Boolean.TRUE);
    }

    @Override
    public Boolean syncDoctorAuthStatusToAntPlatform(DoctorStatusSyncParam doctorStatusSyncParam) {
        logger.info("AntDoctorServiceImpl-->syncDoctorAuthStatusToAntPlatform doctorStatusSyncParam={}", doctorStatusSyncParam);
        //根据pin获取openid
        String openId = wxServiceRpc.getOpenIdByPin(getDoctorAppId(), doctorStatusSyncParam.getDoctorPin());
        if (StringUtil.isBlank(openId)) {
            return Boolean.TRUE;
        }
        //通知蚂蚁大夫
        Map<String, Object> antParam = new HashMap<>(8);
        antParam.put("openId", openId);
        antParam.put("type", doctorStatusSyncParam.getAuthType());
        antParam.put("status", doctorStatusSyncParam.getAuthStatus());
        logger.info("AntDoctorServiceImpl-->syncDoctorAuthStatusToAntPlatform antParam={}", JsonUtil.toJSONString(antParam));
        String result = AntHttpClientUtil.post("syncDoctorStatus", JsonUtil.toJSONString(antParam), "/api/doctor/syncDoctorStatus");
        logger.info("AntDoctorServiceImpl-->syncDoctorAuthStatusToAntPlatform result={}", result);
        AntResponseVo antResponseVo = JsonUtil.parseObject(result, AntResponseVo.class);
        if (antResponseVo == null || !antResponseVo.isSuccess()) {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_SYNC_DATA_ERROR);
        }
        return Boolean.TRUE;
    }

    @Override
    public Boolean syncDoctorDataToAntPlatform(QualificationParam qualificationParam) {
        logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform qualificationParam={}", qualificationParam);
        //根据pin获取openid
        String openId = wxServiceRpc.getOpenIdByPin(getDoctorAppId(), qualificationParam.getPin());
        if (StringUtil.isBlank(openId)) {
            throw new BusinessException(AppBusinessErrorCode.GET_WX_OPENID_BY_PIN_ERROR);
        }
        //根据pin获取手机号
        com.jd.medicine.b2c.base.export.domain.Result<String> mobileResult = userBaseInfoColorExport.getMobileByPin(RxClientUtil.getRxClientDTO(null), qualificationParam.getPin());
        if (mobileResult == null) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        String mobile = mobileResult.getData();
        //通知蚂蚁大夫
        Map antParam = buildDoctorInfoMap(openId, mobile, qualificationParam);
        logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform antParam={}", JsonUtil.toJSONString(antParam));
        String result = AntHttpClientUtil.post("puthDoctorInfo", JsonUtil.toJSONString(antParam), "/api/doctor/puthDoctorInfo");
        logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform result={}", result);
        AntResponseVo antResponseVo = JsonUtil.parseObject(result, AntResponseVo.class);
        if (antResponseVo == null || !antResponseVo.isSuccess()) {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_SYNC_DATA_ERROR);
        }
        return Boolean.TRUE;
    }

    @Override
    public String getQrCodeToPatient(String openId, Boolean widthLogo) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("OpenId", openId);
        paramMap.put("widthLogo", widthLogo);
        String result = AntHttpClientUtil.post("QrCodeToPatient", JsonUtil.toJSONString(paramMap), "/api/doctor/QrCodeToPatient");
        logger.info("AntDoctorServiceImpl-->getQrCodeToPatient result={}", result);
        AntResponseVo<JSONObject> antResponseVo = JsonUtil.parseObject(result, AntResponseVo.class);
        if (antResponseVo == null) {
            throw new BusinessException(AppBusinessErrorCode.GETQRCODETOPATIENT_ERROR);
        }
        if(!antResponseVo.isSuccess()){
            throw new BusinessException(new RpcResultErrorCode(String.valueOf(antResponseVo.getResult_code()),antResponseVo.getResult_msg()));
        }
        JSONObject data = antResponseVo.getResult_model();
        return String.valueOf(data.get("data"));
    }

    @Override
    public DoctorAuthStatus getDoctorAuthStatus(String openId) {
        if (StringUtil.isBlank(openId)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //根据openid获取pin
        String pin = wxServiceRpc.getPinByOpenId(getDoctorAppId(), openId);
        if (StringUtil.isBlank(pin)) {
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_BY_WX_OPENID_ERROR);
        }
        DoctorAuthStatus doctorAuthStatus;
        logger.info("AntDoctorServiceImpl-->getQualificationByPin doctorPin={}", pin);
        Result<QualificationDTO> rpcResult = doctorExportToDoctorAppService.getQualificationByPin(pin);
        logger.info("AntDoctorServiceImpl-->getQualificationByPin rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (null != rpcResult && rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) && null != rpcResult.getData()) {
            QualificationDTO qualificationDTO = rpcResult.getData();
            doctorAuthStatus = buildDoctorAuthStatus(qualificationDTO);
        }else {
            doctorAuthStatus = new DoctorAuthStatus();
            doctorAuthStatus.setQualificationStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
            doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
        }
        return doctorAuthStatus;
    }

    /**
     * 医生招募 统计医生信息
     *
     * @param antRequestVo
     * @return
     */
    @Override
    public Boolean doctorExpInfo(AntRequestVo antRequestVo) {
        Map<String,Object> map = new HashMap<>();
        map.put("name",antRequestVo.getName());
        map.put("phone",antRequestVo.getPhone());
        map.put("hospital",antRequestVo.getHospital());
        map.put("department",antRequestVo.getDepartment());
        map.put("job",antRequestVo.getJob());
        map.put("jobtype",antRequestVo.getJobtype());
        logger.info("AntServiceImpl-->doctorExpInfo-->入参:{}",JsonUtil.toJSONString(map));
        String result = AntHttpClientUtil.post("puthdoctorexpinfo",JsonUtil.toJSONString(map),"/api/doctor/puthdoctorexpinfo");
        logger.info("AntServiceImpl-->doctorExpInfo-->result:{}",result);
        AntResponseVo<String> antResponseVo = JsonUtil.parseObject(result,AntResultModel_String_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            return true;
        }
        return false;
    }

    private DoctorBaseInfoParam buildDoctorBaseInfoParam(QualificationParam qualificationParam) {
        DoctorBaseInfoParam doctorBaseInfoParam = new DoctorBaseInfoParam();
        doctorBaseInfoParam.setPin(qualificationParam.getPin());
        doctorBaseInfoParam.setImg(qualificationParam.getImg());
        doctorBaseInfoParam.setName(qualificationParam.getName());
        doctorBaseInfoParam.setSex(qualificationParam.getSex());
        doctorBaseInfoParam.setIdCard(qualificationParam.getIdCard());
        doctorBaseInfoParam.setHospitalId(qualificationParam.getHospitalId());
        doctorBaseInfoParam.setHospitalName(qualificationParam.getHospitalName());
        doctorBaseInfoParam.setFirstDepartmentId(qualificationParam.getFirstDepartmentId());
        doctorBaseInfoParam.setFirstDepartmentName(qualificationParam.getFirstDepartmentName());
        doctorBaseInfoParam.setSecondDepartmentId(qualificationParam.getSecondDepartmentId());
        doctorBaseInfoParam.setSecondDepartmentName(qualificationParam.getSecondDepartmentName());
        doctorBaseInfoParam.setTitleId(qualificationParam.getTitleId());
        doctorBaseInfoParam.setTitleName(qualificationParam.getTitleName());
        doctorBaseInfoParam.setPracticeCode(qualificationParam.getPracticeCode());
        doctorBaseInfoParam.setJobType(qualificationParam.getJobType());
        doctorBaseInfoParam.setSource(qualificationParam.getSource());
        doctorBaseInfoParam.setPhone(qualificationParam.getPhone());
        doctorBaseInfoParam.setPracticeTime(qualificationParam.getPracticeTime());
        doctorBaseInfoParam.setProfessionType(qualificationParam.getProfessionType());
        doctorBaseInfoParam.setInviteCode(qualificationParam.getInviteCode());
        doctorBaseInfoParam.setInviter(qualificationParam.getInviter());

        return doctorBaseInfoParam;
    }

    private DoctorAdeptIntroductionParam buildDoctorAdeptIntroductionParam(QualificationParam qualificationParam) {
        DoctorAdeptIntroductionParam doctorAdeptIntroductionParam = new DoctorAdeptIntroductionParam();
        doctorAdeptIntroductionParam.setPin(qualificationParam.getPin());
        doctorAdeptIntroductionParam.setAdept(qualificationParam.getAdept());
        doctorAdeptIntroductionParam.setIntroduction(qualificationParam.getIntroduction());
        return doctorAdeptIntroductionParam;
    }

    private DoctorImgParam buildDoctorImgParam(QualificationParam qualificationParam) {
        DoctorImgParam doctorImgParam = new DoctorImgParam();
        doctorImgParam.setPin(qualificationParam.getPin());
        doctorImgParam.setIdCardImgs(qualificationParam.getIdCardImgs());
        doctorImgParam.setQualificationsImgs(qualificationParam.getQualificationsImgs());
        doctorImgParam.setPracticeImgs(qualificationParam.getPracticeImgs());
        doctorImgParam.setTitleImgs(qualificationParam.getTitleImgs());
        doctorImgParam.setVersionNo(qualificationParam.getVersionNo());
        doctorImgParam.setPracticeTime(qualificationParam.getPracticeTime());
        doctorImgParam.setHandWrittenSignature(qualificationParam.getHandWrittenSignature());
        return doctorImgParam;
    }

    private DoctorImgParam buildDoctorImgParam(FrontDoctorImgParam frontDoctorImgParam) {
        DoctorImgParam doctorImgParam = new DoctorImgParam();
        BeanUtil.copyProperties(frontDoctorImgParam, doctorImgParam);
        return doctorImgParam;
    }

    private <T> JsfResult<T> transferResult(Result<T> result) {
        JsfResult<T> jsfResult = new JsfResult<>();
        jsfResult.setCode(result.getCode());
        jsfResult.setMsg(result.getMsg());
        jsfResult.setData(result.getData());
        return jsfResult;
    }

    private void sendDoctorInfoMessage(QualificationParam qualificationParam) {
        Message message = new Message();
        message.setTopic(antDoctorSyncTopic);
        message.setBusinessId(generateBusinessId(qualificationParam.getPin()));
        message.setText(JsonUtil.toJSONString(qualificationParam));
        try {
            logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage={}", JsonUtil.toJSONString(message));
            messageProducer.send(message);
            logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage success");
        } catch (Throwable t) {
            logger.error("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage error", t);
        }
    }

    private void sendDoctorStatusMessage(DoctorStatusSyncParam doctorStatusSyncParam) {
        Message message = new Message();
        message.setTopic(antDoctorStatusSyncTopic);
        message.setBusinessId(generateBusinessId(doctorStatusSyncParam.getDoctorPin()));
        message.setText(JsonUtil.toJSONString(doctorStatusSyncParam));
        try {
            logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage={}", JsonUtil.toJSONString(message));
            messageProducer.send(message);
            logger.info("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage success");
        } catch (Throwable t) {
            logger.error("AntDoctorServiceImpl-->syncDoctorDataToAntPlatform sendMessage error", t);
        }
    }

    private String generateBusinessId(String pin) {
        String businessId = pin + DateUtil.getDate("HHmmss");
        return businessId.length() > 15 ? businessId.substring(0, 15) : businessId;
    }

    private Map buildDoctorInfoMap(String openId, String mobile, QualificationParam qualificationParam) {
        Map<String, Object> antParam = new HashMap<>(16);
        antParam.put("OpenId", openId);
        antParam.put("Telphone", mobile);
        antParam.put("UserName", qualificationParam.getName());
        antParam.put("Sex", qualificationParam.getSex());
        antParam.put("InstitutionsID", qualificationParam.getHospitalName());
        antParam.put("DepartmentID", StringUtil.isBlank(qualificationParam.getSecondDepartmentName()) ? qualificationParam.getFirstDepartmentName() : qualificationParam.getSecondDepartmentName());
        antParam.put("JobTitle", qualificationParam.getTitleName());
        antParam.put("BeiAnStatus", qualificationParam.getQualificationStatus());
        antParam.put("ZhiYiStatus", qualificationParam.getPracticeStatus());
        return antParam;
    }

    private QualificationParam buildQualificationParam(QualificationDTO qualificationDTO){
        QualificationParam qualificationParam = new QualificationParam();
        qualificationParam.setPin(qualificationDTO.getPin());
        qualificationParam.setName(qualificationDTO.getName());
        qualificationParam.setSex(qualificationDTO.getSex());
        qualificationParam.setHospitalName(qualificationDTO.getHospitalName());
        qualificationParam.setFirstDepartmentName(qualificationDTO.getFirstDepartmentName());
        qualificationParam.setSecondDepartmentName(qualificationDTO.getSecondDepartmentName());
        qualificationParam.setTitleName(qualificationDTO.getTitleName());
        //京东-蚂蚁认证状态转换
        if (QualificationStatusEnum.UN_AUDIT.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            qualificationParam.setQualificationStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
        } else if (QualificationStatusEnum.AUDITED_UNPRICE.getStatus().equals(qualificationDTO.getQualificationStatus())
                || QualificationStatusEnum.AUDITED_PRICEED_UNBANK.getStatus().equals(qualificationDTO.getQualificationStatus())
                || QualificationStatusEnum.AUDITED_PRICEED_BANKED.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            qualificationParam.setQualificationStatus(DoctorAuthStatusEnum.PASS.getStatus());
            DoctorPracticeDTO doctorPracticeDTO = getPracticeByPin(qualificationDTO.getPin());
            if (doctorPracticeDTO == null || doctorPracticeDTO.getPracticeStatus() == null) {
                qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
            } else if (PracticeStatusEnum.UN_AUDIT.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            } else if (PracticeStatusEnum.REJECTED.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.REJECT.getStatus());
            } else if (PracticeStatusEnum.AUDITED.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                qualificationParam.setPracticeStatus(DoctorAuthStatusEnum.PASS.getStatus());
            } else {
                throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_STATUS_UNKNOWN_ERROR);
            }
        } else {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_STATUS_UNKNOWN_ERROR);
        }
        return qualificationParam;
    }

    private DoctorAuthStatus buildDoctorAuthStatus(QualificationDTO qualificationDTO){
        DoctorAuthStatus doctorAuthStatus = new DoctorAuthStatus();
        //京东-蚂蚁认证状态转换
        if (QualificationStatusEnum.UN_FINISHED.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            doctorAuthStatus.setQualificationStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
            doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
        } else if (QualificationStatusEnum.UN_AUDIT.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            doctorAuthStatus.setQualificationStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
        } else if (QualificationStatusEnum.REJECTED.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            doctorAuthStatus.setQualificationStatus(DoctorAuthStatusEnum.REJECT.getStatus());
            doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
        } else if (QualificationStatusEnum.AUDITED_UNPRICE.getStatus().equals(qualificationDTO.getQualificationStatus())
                || QualificationStatusEnum.AUDITED_PRICEED_UNBANK.getStatus().equals(qualificationDTO.getQualificationStatus())
                || QualificationStatusEnum.AUDITED_PRICEED_BANKED.getStatus().equals(qualificationDTO.getQualificationStatus())) {
            doctorAuthStatus.setQualificationStatus(DoctorAuthStatusEnum.PASS.getStatus());
            DoctorPracticeDTO doctorPracticeDTO = getPracticeByPin(qualificationDTO.getPin());
            if (doctorPracticeDTO == null || doctorPracticeDTO.getPracticeStatus() == null) {
                doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.UNCOMMITTED.getStatus());
            } else if (PracticeStatusEnum.UN_AUDIT.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.AUDITING.getStatus());
            } else if (PracticeStatusEnum.REJECTED.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.REJECT.getStatus());
            } else if (PracticeStatusEnum.AUDITED.getStatus().equals(doctorPracticeDTO.getPracticeStatus())) {
                doctorAuthStatus.setPracticeStatus(DoctorAuthStatusEnum.PASS.getStatus());
            } else {
                throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_STATUS_UNKNOWN_ERROR);
            }
        } else {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_STATUS_UNKNOWN_ERROR);
        }
        return doctorAuthStatus;
    }

    private String getDoctorAppId(){
        String appId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"doctorAppId","wx1f421573f174c379");
        return appId;
    }
}

