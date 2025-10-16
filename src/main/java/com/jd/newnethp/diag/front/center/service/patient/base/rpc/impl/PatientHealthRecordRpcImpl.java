package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.param.NethpPatientRelation;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.PatientVerifyUtil;
import com.jd.newnethp.diag.patient.center.export.core.service.relation.DoctorPatientRelationExport;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.patient.client.domain.*;
import com.jd.pop.patient.client.domain.contact.PatientContactInfoDTO;
import com.jd.pop.patient.client.domain.contact.PatientContactQueryParam;
import com.jd.pop.patient.client.service.*;
import com.jd.pop.patient.client.service.contact.PatientContactQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

import static com.jd.newnethp.diag.front.center.common.constants.FrontConstant.PATIENTINFO_BIRTHDAY_STYLE;

/**
 * 健康档案rpc操作
 *
 * @author jinxin25
 * @date 2018 -11-28 17:03:13
 */
@Service
public class PatientHealthRecordRpcImpl implements PatientHealthRecordRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 健康档案rpc服务
     */
    @Resource
    private IntHosPatientInfoManageService intHosPatientInfoManageService;
    
    @Resource
    private DoctorPatientRelationExport doctorPatientRelationExport;


    /**
     * 实名认证
     * https://cf.jd.com/pages/viewpage.action?pageId=257524927
     */
    @Resource
    private PatientVerifyManageService patientVerifyManageService;

    /**
     * 健康档案rpc成功code值
     */
    private static final String PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE = "0";
    /**
     * 成功状态码
     */
    private static final String SUCCESS_CODE="0000";

    /**
     * 成功状态码
     */
    private static final String PLATFORM_SUCCESS_CODE="0000";
    /**
     * 患者疾病标签
     */
    @Autowired
    private PatientTagInfoService patientTagInfoService;
    @Resource
    private PatientContactQueryExportService patientContactQueryExportService;

    private static final String privateKey = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAI//Nnzwvb4M/14/HvuDW1efQdZyGtKcJzujyK6mUhm7qqdmJKgbOm/rxT5FfjdLVI6lbbmmR6zgKptcGGP+QTWpuvk5PVcqNahURoeR07yBmYAsAta1M9BN6sigwR9TWXPV+joN7Ve4rlYtfApU94t9mlEbLFA6ZA12+/vx7MDRAgMBAAECgYAopC57yvKyrjZxIj2bXTKto1xQqznY0YvdMFfWu0iWzLnYr2KPM8gliJTOA40hDBjcfeJfMIgwScCcwrx7lGpQzqT2YlRnOuhrND4pT2JDeo2YImMa4R3RcbDKlpfDN8wGFh5nDgLNyLfWGShFIrVrfiApLyOQ5wZF5BmvCQ4epQJBANw9+dFVZAulE/eMAFTdJfXF+11NdmM8/+PVEh6rR6Hww0L8BU0h9HR/nl6fpMI+3Mo8OD9cg25ZJSQGOb/Foe8CQQCnYDlH88Z0ASOuUx8R9EPMg4cFqgYQ4N6tLaN5A+UDZO1GWotxEFBvxSmIN07nQ0YzUuyCyCxsgIkZYJaab4k/AkEA2feMMhxscwnhBPFNsq9bTi2uY9yx+ez44yaQVEH3FtIMrVJ2fKvKHzHeLo+Yo5VLNer7T9njSWZ4V3rB1IVniQJAIXIxABfOiE/R+XvSsZvGEJAX4yHepHDLDoAYMo58rPj2ESD2zFkeObeEXRvwQHZJCOiBKoEln2jv/Io4jhPLsQJBAK9Q/vpymhO3zZJ009qh1owMeAXosJj7KR1YFwzE3LRVbVLav0+hUWya9gQxOA29rSBoxJDdx9NXcIsMEtlocUo=";

    /**
     * 获取健康档案列表
     *
     * @param userPin
     * @return List<IntHosPatientInfoDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.getPatientInfoList", mState = {JProEnum.TP})
    public List<IntHosPatientInfoDTO> getPatientInfoList(String userPin) {

        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|userPin:{}", userPin);
        JsfResult<List<IntHosPatientInfoDTO>> jsfResult = intHosPatientInfoManageService.getPatientInfoList(userPin);
        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatientInfoList,result:{}", JsonUtil.toJSONString(jsfResult));

        List<IntHosPatientInfoDTO> jsfData;
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode()) && !CollectionUtil.isEmpty(jsfData = jsfResult.getData())) {
            logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|return:{}", JsonUtil.toJSONString(jsfData));
            return jsfData;
        }
        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|return:null");
        return null;
    }

    /**
     * 新增健康档案
     *
     * @param intHosPatientInfoDTO
     * @return IntHosPatientInfoDTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.savePatientInfo", mState = {JProEnum.TP})
    public IntHosPatientInfoDTO savePatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        logger.info("PatientHealthRecordRpcImpl-->savePatientInfo|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        JsfResult<IntHosPatientInfoDTO> jsfResult = intHosPatientInfoManageService.savePatientInfo(intHosPatientInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->savePatientInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.savePatientInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        IntHosPatientInfoDTO jsfData;
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode()) && (jsfData = jsfResult.getData()) != null) {
            logger.info("PatientHealthRecordRpcImpl-->savePatientInfo|return:{}", JsonUtil.toJSONString(jsfData));
            return jsfData;
        }
        // 根据rpc返回code构造返回code
        buildBusinessExceptionViaRemoteErrorCode(jsfResult == null ? null : jsfResult.getCode());

        logger.info("PatientHealthRecordRpcImpl-->savePatientInfo|return:null");
        return null;
    }


    /**
     * @param remoteErrorCode
     */
    private void buildBusinessExceptionViaRemoteErrorCode(String remoteErrorCode) {
        if (StringUtil.isBlank(remoteErrorCode)) {
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
        ErrorCode errorCode = PatientHealthRecordRemoteErrorCode.getErrorCodeByRemoteCode(remoteErrorCode);
        throw new BusinessException(errorCode);
    }

    /**
     * 修改健康档案
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.updatePatientInfo", mState = {JProEnum.TP})
    public Boolean updatePatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfo|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.updatePatientInfo");
        JsfResult<Boolean> jsfResult = intHosPatientInfoManageService.updatePatientInfo(intHosPatientInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.updatePatientInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        // 根据实际测试，此业务操作成功时 rpc返回的 Result 中的 data 为 null，故此处只判断code是否等于0
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode())) {
            logger.info("PatientHealthRecordRpcImpl-->updatePatientInfo|return:true");
            return true;
        }
        // 根据rpc返回code构造返回code
//        buildBusinessExceptionViaRemoteErrorCode(jsfResult == null ? null : jsfResult.getCode());
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfo|return:false");
        return false;
    }

    /**
     * 修改健康档案
     * 统一健康档案后使用此接口
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean boolean
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.updatePatientInfoUnit", mState = {JProEnum.TP})
    public Boolean updatePatientInfoUnit(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfoUnit|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfoUnit|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.updatePatientInfoUnit");
        JsfResult<Boolean> jsfResult = intHosPatientInfoManageService.updatePatientInfoUnit(intHosPatientInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfoUnit|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.updatePatientInfoUnit,result:{}", JsonUtil.toJSONString(jsfResult));
        // 根据实际测试，此业务操作成功时 rpc返回的 Result 中的 data 为 null，故此处只判断code是否等于0
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode())) {
            logger.info("PatientHealthRecordRpcImpl-->updatePatientInfoUnit|return:true");
            return true;
        }
        // 根据rpc返回code构造返回code
        buildBusinessExceptionViaRemoteErrorCode(jsfResult == null ? null : jsfResult.getCode());
        logger.info("PatientHealthRecordRpcImpl-->updatePatientInfoUnit|return:false");
        return false;
    }

    /**
     * 删除健康档案
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.delPatientInfo", mState = {JProEnum.TP})
    public Boolean delPatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        logger.info("PatientHealthRecordRpcImpl-->delPatientInfo|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        JsfResult<Boolean> jsfResult = intHosPatientInfoManageService.delPatientInfo(intHosPatientInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->delPatientInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.delPatientInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        // 根据实际测试，此业务操作成功时 rpc返回的 Result 中的 data 为 null，故此处只判断code是否等于0
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode())) {
            logger.info("PatientHealthRecordRpcImpl-->delPatientInfo|return:true");
            return true;
        }
        // 根据rpc返回code构造返回code
//        buildBusinessExceptionViaRemoteErrorCode(jsfResult == null ? null : jsfResult.getCode());
        logger.info("PatientHealthRecordRpcImpl-->delPatientInfo|return:false");
        return false;
    }


    /**
     * 查询患者信息某项属性具体信息列表
     *
     * @param userPin
     * @param type
     * @return List<IntHosPatienSpecificInfoDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.getAssignedAttributeInfo", mState = {JProEnum.TP})
    public List<IntHosPatienSpecificInfoDTO> getAssignedAttributeInfo(String userPin, Integer type) {

        logger.info("PatientHealthRecordRpcImpl-->getAssignedAttributeInfo|userPin:{},type:{}", userPin, type);
        logger.info("PatientHealthRecordRpcImpl-->getAssignedAttributeInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatienSpecificInfo");
        JsfResult<List<IntHosPatienSpecificInfoDTO>> jsfResult = intHosPatientInfoManageService.getPatienSpecificInfo(userPin, type);
        logger.info("PatientHealthRecordRpcImpl-->getAssignedAttributeInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatienSpecificInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        List<IntHosPatienSpecificInfoDTO> jsfData;
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode()) && !CollectionUtil.isEmpty(jsfData = jsfResult.getData())) {
            logger.info("PatientHealthRecordRpcImpl-->getAssignedAttributeInfo|return:{}", JsonUtil.toJSONString(jsfData));
            return jsfData;
        }
        logger.warn("PatientHealthRecordRpcImpl-->getAssignedAttributeInfo|return:null");
        return null;
    }

    /**
     * 查询患者详情
     *
     * @param intHosPatientInfoDTO need id & userPin
     * @return IntHosPatientInfoDTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.getPatientDetailInfo", mState = {JProEnum.TP})
    public IntHosPatientInfoDTO getPatientDetailInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        logger.info("PatientHealthRecordRpcImpl-->getPatientDetailInfo|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        JsfResult<IntHosPatientInfoDTO> jsfResult = intHosPatientInfoManageService.getPatientInfo(intHosPatientInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->getPatientDetailInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatientInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        IntHosPatientInfoDTO jsfData;
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode()) && (jsfData = jsfResult.getData()) != null) {
            logger.info("PatientHealthRecordRpcImpl-->getPatientDetailInfo|return:{}", JsonUtil.toJSONString(jsfData));
            // cao! rpc 没有数据 返回了个空(not null)对象
            if (jsfData.getId() == null) {
                return null;
            }
            return jsfData;
        }
        // 根据rpc返回code构造返回code
//        buildBusinessExceptionViaRemoteErrorCode(jsfResult == null ? null : jsfResult.getCode());
        logger.info("PatientHealthRecordRpcImpl-->getPatientDetailInfo|return:null");
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.getPatientDetailInfo", mState = {JProEnum.TP})
    public Boolean updatePatientInfoByUserPinAndPatientId(String pin, Long patientId) {
        if (StringUtil.hasBlank(pin) || patientId == null || patientId <= 0) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 构造rpc请求参数
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(pin);
        intHosPatientInfoDTO.setPatientId(patientId);
        IntHosPatientInfoDTO patientInfo = getPatientDetailInfo(intHosPatientInfoDTO);
        if (patientInfo == null) {
            logger.info("PatientRelationServiceImpl-->updatePatientInfoByUserPinAndPatientId-->patientInfo is null,pin:{},patientId:{}", pin, patientId);
            return Boolean.FALSE;
        }
        NethpPatientRelation nethpPatientRelation = new NethpPatientRelation();
        nethpPatientRelation.setUserPin(patientInfo.getUserPin());
        nethpPatientRelation.setPatientId(patientInfo.getPatientId());
        nethpPatientRelation.setPatientName(patientInfo.getPatientName());
        nethpPatientRelation.setPatientSex(patientInfo.getSex());
        nethpPatientRelation.setPatientBirthday(DateUtil.parseDateWithPatterns(patientInfo.getBirthday(), PATIENTINFO_BIRTHDAY_STYLE));

        Result<Boolean> response= doctorPatientRelationExport.updatePatientInfo(patientInfo.getUserPin(),patientInfo.getPatientId());
        logger.info("PatientRelationServiceImpl-->updatePatientInfoByUserPinAndPatientId-->更新医患关系条数:{}", response);
        if(response==null || !response.getCode().equals(SUCCESS_CODE)){
            logger.warn("调用接口存在异常,msg={}",JsonUtil.toJSONString(response));
        }
        assert response != null;
        return response.getData();
    }

    
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.updatePatientDiseaseTag", mState = {JProEnum.TP})
    public Boolean updatePatientDiseaseTag(List<PatientTagInfoParam> patientTagInfoParam) {
        logger.info("updatePatientDiseaseTag input param patientTagInfoParam val={}",JsonUtil.toJSONString(patientTagInfoParam));
        JSFClientInfo  clientInfo= ClientUtil.buildJSFClientInfo("updatePatientDiseaseTag");
        com.jd.pop.patient.client.domain.JSFClientInfo client=new com.jd.pop.patient.client.domain.JSFClientInfo();
        BeanUtils.copyProperties(clientInfo,client);
        JsfResult<Boolean> response = patientTagInfoService.savePatientTagInfo(patientTagInfoParam, client);
        logger.info("PatientRelationServiceImpl-->updatePatientDiseaseTag-->response val:{}", JsonUtil.toJSONString(response));
        if(response==null || !response.getCode().equals(PLATFORM_SUCCESS_CODE)){
            logger.warn("updatePatientDiseaseTag 调用接口存在异常,msg={}",JsonUtil.toJSONString(response));
        }
        assert response != null;
        return response.getData();
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.method.PatientInfoServiceImpl.getPatientDetailByPatientId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public IntHosPatientInfoDTO getPatientDetailByPatientId(Long patientId, String userPin) {
        logger.info("PatientHealthRecordRpcImpl-->getPatientDetailByPatientId->patientId={},userPin={}", patientId, userPin);
        IntHosPatientInfoDTO queryDto = new IntHosPatientInfoDTO();
        queryDto.setPatientId(patientId);
        queryDto.setUserPin(userPin);
        logger.info("PatientHealthRecordRpcImpl->getPatientDetailByPatientId->查询患者详细信息->before,patientId:{},userPin:{},queryDto:{}",
                patientId, userPin, JsonUtil.toJSONString(queryDto));
        JsfResult<IntHosPatientInfoDTO> result = intHosPatientInfoManageService.getPatientInfo(queryDto);
        logger.info("PatientHealthRecordRpcImpl->getPatientDetailByPatientId->查询患者详细信息->after,result:{}",
                JsonUtil.toJSONString(result));
        //注意:健康档案成功的返回值是0不是0000
        if (result == null || !"0".equals(result.getCode()) || result.getData() == null) {
            logger.error("PatientHealthRecordRpcImpl->getPatientDetailByPatientId->查询健康档案失败!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_SERVICE_ERROR);
        }
        //检查参数
        try {
            PatientVerifyUtil.checkPatientInfo(result.getData());
        } catch (BusinessException e) {
            logger.error("PatientHealthRecordRpcImpl->getPatientDetailByPatientId->患者信息校验 error!",e);
            throw e;
        }
        logger.info("PatientHealthRecordRpcImpl->getPatientDetailByPatientId->查询健康档案成功!");
        return result.getData();
    }


    /**
     * 实名认证
     * https://cf.jd.com/pages/viewpage.action?pageId=257524927
     * @return Boolean
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.verifyIdCardInfo", mState = {JProEnum.TP})
    public boolean verifyIdCardInfo(String idCardNum, String userName) {
        logger.info("PatientHealthRecordRpcImpl-->verifyIdCardInfo,idCardNum={},userName={}",idCardNum, userName);
        VerifyIdCardInfoDTO verifyIdCardInfoDTO = new VerifyIdCardInfoDTO();
        verifyIdCardInfoDTO.setIdCardNum(idCardNum);
        verifyIdCardInfoDTO.setUserName(userName);

        JsfResult<Boolean> jsfResult = patientVerifyManageService.verifyIdCardInfo(verifyIdCardInfoDTO);
        logger.info("PatientHealthRecordRpcImpl-->verifyIdCardInfo,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && PATIENT_HEALTH_RECORD_RPC_SUCCESS_CODE.equals(jsfResult.getCode()) && jsfResult.getData() != null) { return jsfResult.getData();
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthRecordRpcImpl.queryPatientContactList", mState = {JProEnum.TP})
    public List<PatientContactInfoDTO> queryPatientContactList(Long patientId, Set<Integer> contactTypes) {
        logger.info("PatientHealthRecordRpcImpl-->queryPatientContactList,patientId={},contactTypes={}",patientId, contactTypes);
        PatientContactQueryParam patientContactQueryParam = new PatientContactQueryParam();
        com.jd.pop.patient.client.domain.JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientContactList","");
        patientContactQueryParam.setPatientId(patientId);
        patientContactQueryParam.setContactTypes(contactTypes);
        com.jd.medicine.b2c.base.export.domain.JsfResult<List<PatientContactInfoDTO>> result = patientContactQueryExportService.queryPatientContactList(patientContactQueryParam,jsfClientInfo);
        logger.info("PatientHealthRecordRpcImpl-->queryPatientContactList,result:{}", JsonUtil.toJSONString(result));
        if (result != null && SUCCESS_CODE.equals(result.getCode()) && result.getData() != null) { return result.getData();
        }
        return null;
    }
}
enum PatientHealthRecordRemoteErrorCode implements ErrorCode {

    /**
     * Success patient health record remote error code.
     */
    SUCCESS(BusinessErrorCode.SUCCESS.getCode(), "0", BusinessErrorCode.SUCCESS.getDescription(), "成功"),
    /**
     * Unknown error patient health record remote error code.
     */
    UNKNOWN_ERROR(AppBusinessErrorCode.SERVER_ERROR.getCode(), "100", AppBusinessErrorCode.SERVER_ERROR.getDescription(), "未知异常!"),
    /**
     * Parameter error patient health record remote error code.
     */
    PARAMETER_ERROR(AppBusinessErrorCode.PARAM_INVALID.getCode(), "101", AppBusinessErrorCode.PARAM_INVALID.getDescription(), "参数格式有误"),
    /**
     * Duplicate patient error patient health record remote error code.
     */
    DUPLICATE_PATIENT_ERROR(AppBusinessErrorCode.HR_PATIENT_INFO_DUPLICATED.getCode(), "102", AppBusinessErrorCode.HR_PATIENT_INFO_DUPLICATED.getDescription(), "患者信息重复"),
    /**
     * Update patient error patient health record remote error code.
     */
    UPDATE_PATIENT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "103", "编辑患者信息失败"),
    /**
     * Del patient error patient health record remote error code.
     */
    DEL_PATIENT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "104", "删除患者信息失败"),
    /**
     * Parameter type error patient health record remote error code.
     */
    PARAMETER_TYPE_ERROR(AppBusinessErrorCode.PARAM_INVALID.getCode(), "105", "请求参数类型有误"),
    /**
     * Date error patient health record remote error code.
     */
    DATE_ERROR(AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getCode(), "106", AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getDescription(), "日期转换错误"),
    /**
     * Haodf create patient error patient health record remote error code.
     */
    HAODF_CREATE_PATIENT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "107", "好大夫创建患者失败"),
    /**
     * Patient source error patient health record remote error code.
     */
    PATIENT_SOURCE_ERROR(AppBusinessErrorCode.PARAM_INVALID.getCode(), "108", "患者来源不能为空"),
    /**
     * No patientinfo error patient health record remote error code.
     */
    NO_PATIENTINFO_ERROR(AppBusinessErrorCode.HR_CANNOT_FIND_SPECIFIED_PATIENT.getCode(), "109", AppBusinessErrorCode.HR_CANNOT_FIND_SPECIFIED_PATIENT.getDescription(), "无法找到患者信息"),
    /**
     * Patient limit sum patient health record remote error code.
     */
    PATIENT_LIMIT_SUM(AppBusinessErrorCode.HR_PATIENT_OUT_LIMIT.getCode(), "110", AppBusinessErrorCode.HR_PATIENT_OUT_LIMIT.getDescription(), "每个用户只能添加20个患者"),
    /**
     * Valid verify fail patient health record remote error code.
     */
    VALID_VERIFY_FAIL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "111", "单双轨验证不通过"),
    /**
     * Parameter largenum error patient health record remote error code.
     */
    PARAMETER_LARGENUM_ERROR(AppBusinessErrorCode.PARAM_INVALID.getCode(), "112", "参数数量过大，不得超过500"),
    /**
     * Valid verify error patient health record remote error code.
     */
    VALID_VERIFY_ERROR(AppBusinessErrorCode.PARAM_INVALID.getCode(), "113", "验证失败"),
    /**
     * Patient arg error patient name patient health record remote error code.
     */
    PATIENT_ARG_ERROR_PATIENT_NAME(AppBusinessErrorCode.HR_NAME_CANNOT_EMPTY.getCode(), "0009", AppBusinessErrorCode.HR_NAME_CANNOT_EMPTY.getDescription(), "请求参数中姓名为空"),
    /**
     * Patient arg error phone patient health record remote error code.
     */
    PATIENT_ARG_ERROR_PHONE(AppBusinessErrorCode.HR_CELLPHONE_NOT_INVALID.getCode(), "0010", AppBusinessErrorCode.HR_CELLPHONE_NOT_INVALID.getDescription(), "请求参数中电话格式有误"),
    /**
     * Patient arg error sex patient health record remote error code.
     */
    PATIENT_ARG_ERROR_SEX(AppBusinessErrorCode.HR_SEX_NOT_INVALID.getCode(), "0011", AppBusinessErrorCode.HR_SEX_NOT_INVALID.getDescription(), "请求参数中性别格式有误"),
    /**
     * Patient arg error birthday patient health record remote error code.
     */
    PATIENT_ARG_ERROR_BIRTHDAY(AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getCode(), "0012", AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getDescription(), "请求参数中生日格式有误"),
    /**
     * Patient arg error idcard num patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_NUM(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0013", "请求参数中身份证格式有误"),
    /**
     * Patient arg error relation patient health record remote error code.
     */
    PATIENT_ARG_ERROR_RELATION(AppBusinessErrorCode.HR_RELATION_NOT_INVALID.getCode(), "0014", AppBusinessErrorCode.HR_RELATION_NOT_INVALID.getDescription(), "请求参数中关系格式有误"),
    /**
     * Patient arg error idcard picture url patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_PICTURE_URL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0015", "请求参数中证件图片保存地址格式有误"),
    /**
     * Patient arg error own ill history patient health record remote error code.
     */
    PATIENT_ARG_ERROR_OWN_ILL_HISTORY(AppBusinessErrorCode.HR_OWN_ILL_HISTORY_INVALID.getCode(), "0016", AppBusinessErrorCode.HR_OWN_ILL_HISTORY_INVALID.getDescription(), "请求参数中个人病史长度大于200"),
    /**
     * Patient arg error habit patient health record remote error code.
     */
    PATIENT_ARG_ERROR_HABIT(AppBusinessErrorCode.HR_HABIT_INVALID.getCode(), "0017", AppBusinessErrorCode.HR_HABIT_INVALID.getDescription(), "请求参数中个人习惯长度大于200"),
    /**
     * Patient arg error idcard type patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_TYPE(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0018", "请求参数中身证件类型有误"),
    /**
     * Patient arg error idcard picture url too long patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_PICTURE_URL_TOO_LONG(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0019", "请求参数中证件图片保存地址长度大于500"),
    /**
     * Patient arg error relation null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_RELATION_NULL(AppBusinessErrorCode.HR_RELATION_CANNOT_EMPTY.getCode(), "0020", AppBusinessErrorCode.HR_RELATION_CANNOT_EMPTY.getDescription(), "请求参数中关系字段为空"),
    /**
     * Patient arg error birthday null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_BIRTHDAY_NULL(AppBusinessErrorCode.HR_BIRTHDAY_CANNOT_EMPTY.getCode(), "0021", AppBusinessErrorCode.HR_BIRTHDAY_CANNOT_EMPTY.getDescription(), "请求参数中生日为空"),
    /**
     * Patient arg error user pin null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_USER_PIN_NULL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0022", "请求参数中userPin为空"),
    /**
     * Patient arg error user own ill history other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_USER_OWN_ILL_HISTORY_OTHER(AppBusinessErrorCode.HR_USER_OWN_ILL_HISTORY_OTHER_INVALID.getCode(), AppBusinessErrorCode.HR_USER_OWN_ILL_HISTORY_OTHER_INVALID.getDescription(), "0023", "请求参数中其他用户填写的过往病史长度大于200"),
    /**
     * Patient arg error user habit other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_USER_HABIT_OTHER(AppBusinessErrorCode.HR_USER_HABIT_OTHER_INVALID.getCode(), "0024", AppBusinessErrorCode.HR_USER_HABIT_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的个人习惯长度大于200"),
    /**
     * Patient arg error idcard num null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_NUM_NULL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0025", "请求参数中证件号码为空"),
    /**
     * Patient arg error patient id null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_PATIENT_ID_NULL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0026", "请求参数中patientID为空"),
    /**
     * Patient arg error idcard picture url null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_IDCARD_PICTURE_URL_NULL(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0027", "请求参数中证件图片保存地址为空"),
    /**
     * Patient arg error phone null patient health record remote error code.
     */
    PATIENT_ARG_ERROR_PHONE_NULL(AppBusinessErrorCode.HR_CELLPHONE_CANNOT_EMPTY.getCode(), "0028", AppBusinessErrorCode.HR_CELLPHONE_CANNOT_EMPTY.getDescription(), "请求参数中电话为空"),
    /**
     * Patient arg error hk macau pass num patient health record remote error code.
     */
    PATIENT_ARG_ERROR_HK_MACAU_PASS_NUM(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0029", "请求参数中港澳身份证号码格式有误"),
    /**
     * Patient arg error mtp num patient health record remote error code.
     */
    PATIENT_ARG_ERROR_MTP_NUM(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0030", "请求参数中台胞证号码格式有误"),
    /**
     * Patient arg error passport num patient health record remote error code.
     */
    PATIENT_ARG_ERROR_PASSPORT_NUM(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0031", "请求参数中护照号码格式有误"),
    /**
     * Patient arg error other card num patient health record remote error code.
     */
    PATIENT_ARG_ERROR_OTHER_CARD_NUM(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0032", "请求参数中证件号码格式有误"),
    /**
     * Patient arg error birthday not same patient health record remote error code.
     */
    PATIENT_ARG_ERROR_BIRTHDAY_NOT_SAME(AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getCode(), "0033", AppBusinessErrorCode.HR_BIRTHDAY_NOT_INVALID.getDescription(), "请求参数中生日与身份证不符"),
    /**
     * Patient arg error sex not same patient health record remote error code.
     */
    PATIENT_ARG_ERROR_SEX_NOT_SAME(AppBusinessErrorCode.HR_SEX_NOT_INVALID.getCode(), "0034", AppBusinessErrorCode.HR_SEX_NOT_INVALID.getDescription(), "请求参数中性别与身份证不符"),
    /**
     * Patient arg error name patient health record remote error code.
     */
    PATIENT_ARG_ERROR_NAME(AppBusinessErrorCode.HR_NAME_NOT_INVALID.getCode(), "0035", AppBusinessErrorCode.HR_NAME_NOT_INVALID.getDescription(), "请求参数中姓名格式有误"),
    /**
     * Patient arg error married patient health record remote error code.
     */
    PATIENT_ARG_ERROR_MARRIED(AppBusinessErrorCode.HR_MARITAL_NOT_INVALID.getCode(), "0036", AppBusinessErrorCode.HR_MARITAL_NOT_INVALID.getDescription(), "请求参数中婚否字段有误"),
    /**
     * Patient arg error weight patient health record remote error code.
     */
    PATIENT_ARG_ERROR_WEIGHT(AppBusinessErrorCode.HR_WEIGHT_NOT_INVALID.getCode(), "0037", AppBusinessErrorCode.HR_WEIGHT_NOT_INVALID.getDescription(), "请求参数中体重字段有误"),
    /**
     * Patient arg error height patient health record remote error code.
     */
    PATIENT_ARG_ERROR_HEIGHT(AppBusinessErrorCode.HR_HEIGHT_NOT_INVALID.getCode(), "0038", AppBusinessErrorCode.HR_HEIGHT_NOT_INVALID.getDescription(), "请求参数中身高字段有误"),
    /**
     * Patient arg error blood group patient health record remote error code.
     */
    PATIENT_ARG_ERROR_BLOOD_GROUP(AppBusinessErrorCode.HR_BLOOD_TYPE_NOT_INVALID.getCode(), "0039", AppBusinessErrorCode.HR_BLOOD_TYPE_NOT_INVALID.getDescription(), "请求参数中血型字段有误"),
    /**
     * Patient arg error surgery history patient health record remote error code.
     */
    PATIENT_ARG_ERROR_SURGERY_HISTORY(AppBusinessErrorCode.HR_SURGERY_HISTORY_INVALID.getCode(), "0040", AppBusinessErrorCode.HR_SURGERY_HISTORY_INVALID.getDescription(), "请求参数中手术史长度大于200"),
    /**
     * Patient arg error surgery history other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_SURGERY_HISTORY_OTHER(AppBusinessErrorCode.HR_SURGERY_HISTORY_OTHER_INVALID.getCode(), "0041", AppBusinessErrorCode.HR_SURGERY_HISTORY_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的手术史长度大于200"),
    /**
     * Patient arg error blood transfusion therapy patient health record remote error code.
     */
    PATIENT_ARG_ERROR_BLOOD_TRANSFUSION_THERAPY(AppBusinessErrorCode.HR_BLOOD_TRANSFUSION_THERAPY_INVALID.getCode(), "0042", AppBusinessErrorCode.HR_BLOOD_TRANSFUSION_THERAPY_INVALID.getDescription(), "请求参数中输血治疗数据有误"),
    /**
     * Patient arg error allergy sku patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_SKU(AppBusinessErrorCode.HR_ALLERGY_SKU_INVALID.getCode(), "0043", AppBusinessErrorCode.HR_ALLERGY_SKU_INVALID.getDescription(), "请求参数中药物过敏长度大于200"),
    /**
     * Patient arg error allergy sku other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_SKU_OTHER(AppBusinessErrorCode.HR_ALLERGY_SKU_OTHER_INVALID.getCode(), "0044", AppBusinessErrorCode.HR_ALLERGY_SKU_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的药物过敏长度大于200"),
    /**
     * Patient arg error allergy food patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_FOOD(AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_INVALID.getCode(), "0045", AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_INVALID.getDescription(), "请求参数中食物过敏长度大于200"),
    /**
     * Patient arg error allergy food other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_FOOD_OTHER(AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_OTHER_INVALID.getCode(), "0046", AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的食物过敏长度大于200"),
    /**
     * Patient arg error allergy contact patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_CONTACT(AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_INVALID.getCode(), "0047", AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_INVALID.getDescription(), "请求参数中接触过敏长度大于200"),
    /**
     * Patient arg error allergy contact other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_ALLERGY_CONTACT_OTHER(AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_OTHER_INVALID.getCode(), "0048", AppBusinessErrorCode.HR_ALLERGY_FOOD_OR_CONTACT_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的接触过敏长度大于200"),
    /**
     * Patient arg error drinking habit patient health record remote error code.
     */
    PATIENT_ARG_ERROR_DRINKING_HABIT(AppBusinessErrorCode.HR_DRINKING_HABIT_INVALID.getCode(), "0049", AppBusinessErrorCode.HR_DRINKING_HABIT_INVALID.getDescription(), "请求参数中饮酒习惯数据有误"),
    /**
     * Patient arg error smoke habit patient health record remote error code.
     */
    PATIENT_ARG_ERROR_SMOKE_HABIT(AppBusinessErrorCode.HR_SMOKE_HABIT_INVALID.getCode(), "0050", AppBusinessErrorCode.HR_SMOKE_HABIT_INVALID.getDescription(), "请求参数中抽烟习惯数据有误"),
    /**
     * Patient arg error family ill history patient health record remote error code.
     */
    PATIENT_ARG_ERROR_FAMILY_ILL_HISTORY(AppBusinessErrorCode.HR_FAMILY_ILL_HISTORY_INVALID.getCode(), "0051", AppBusinessErrorCode.HR_FAMILY_ILL_HISTORY_INVALID.getDescription(), "请求参数中家庭病史长度大于200"),
    /**
     * Patient arg error family ill history other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_FAMILY_ILL_HISTORY_OTHER(AppBusinessErrorCode.HR_FAMILY_ILL_HISTORY_OTHER_INVALID.getCode(), "0052", AppBusinessErrorCode.HR_FAMILY_ILL_HISTORY_OTHER_INVALID.getDescription(), "请求参数中其他用户填写的家庭病史长度大于200"),
    /**
     * Patient arg error disability patient health record remote error code.
     */
    PATIENT_ARG_ERROR_DISABILITY(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0053", "请求参数中残疾情况长度大于200"),
    /**
     * Patient arg error disability other patient health record remote error code.
     */
    PATIENT_ARG_ERROR_DISABILITY_OTHER(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0054", "请求参数中其他用户填写的残疾情况长度大于200"),
    /**
     * Patient arg error not exist patient health record remote error code.
     */
    PATIENT_ARG_ERROR_NOT_EXIST(AppBusinessErrorCode.HR_CANNOT_FIND_SPECIFIED_PATIENT.getCode(), "0055", AppBusinessErrorCode.HR_CANNOT_FIND_SPECIFIED_PATIENT.getDescription(), "患者信息已删除"),
    /**
     * Patient arg error not suport update patient health record remote error code.
     */
    PATIENT_ARG_ERROR_NOT_SUPORT_UPDATE(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0056", "已实名数据不支持修改姓名和证件号"),
    /**
     * Save patient habit error patient health record remote error code.
     */
    SAVE_PATIENT_HABIT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "113", "保存个人习惯标签失败"),
    /**
     * Del patient habit error patient health record remote error code.
     */
    DEL_PATIENT_HABIT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "114", "删除个人习惯标签失败"),
    /**
     * Update patient habit error patient health record remote error code.
     */
    UPDATE_PATIENT_HABIT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "115", "编辑个人习惯标签失败"),
    /**
     * Get patient habit error patient health record remote error code.
     */
    GET_PATIENT_HABIT_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "116", "查询个人习惯标签列表失败"),
    /**
     * Save patient own ill history error patient health record remote error code.
     */
    SAVE_PATIENT_OWN_ILL_HISTORY_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "117", "保存过往病史标签失败"),
    /**
     * Del patient own ill history error patient health record remote error code.
     */
    DEL_PATIENT_OWN_ILL_HISTORY_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "118", "删除过往病史标签失败"),
    /**
     * Update patient own ill history error patient health record remote error code.
     */
    UPDATE_PATIENT_OWN_ILL_HISTORY_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "119", "编辑过往病史标签失败"),
    /**
     * Get patient own ill history error patient health record remote error code.
     */
    GET_PATIENT_OWN_ILL_HISTORY_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "120", "查询过往病史标签列表失败"),
    /**
     * Save patient info error patient health record remote error code.
     */
    SAVE_PATIENT_INFO_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "121", "保存患者信息失败"),
    /**
     * Valid verify patient info error patient health record remote error code.
     */
    VALID_VERIFY_PATIENT_INFO_ERROR(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "122", "验证用户证件失败"),
    /**
     * Verify rs id not exist patient health record remote error code.
     */
    VERIFY_RS_ID_NOT_EXIST(AppBusinessErrorCode.PARAM_INVALID.getCode(), "ID_NOT_EXIST", "身份证号不存在"),
    /**
     * Verify code er 500 patient health record remote error code.
     */
    VERIFY_CODE_ER500(BusinessErrorCode.UNKNOWN_ERROR.getCode(), "ER500", "操作失败"),
    /**
     * Param list size exceed the limit patient health record remote error code.
     */
    PARAM_LIST_SIZE_EXCEED_THE_LIMIT(AppBusinessErrorCode.PARAM_INVALID.getCode(), "0029", "查询参数数组超过长度限制"),

    PATIENT_ARG_ERROR_IDCARD_NOT_VALIDATE(AppBusinessErrorCode.PATIENT_ARG_ERROR_IDCARD_NOT_VALIDATE.getCode(), "125", "患者身份信息验证错误"),

    PATIENT_ARG_ERROR_PATIENT_BINDCARD_ERROR(AppBusinessErrorCode.PATIENT_ARG_ERROR_PATIENT_BINDCARD_ERROR.getCode(), "128", "患者信息保存成功,社保卡绑定失败"),

    PATIENT_RELATION_ERROR_PATIENT_BINDCARD_ERROR(AppBusinessErrorCode.PATIENT_RELATION_ERROR_PATIENT_BINDCARD_ERROR.getCode(), "127", "就诊人中只允许一个“本人”关系"),

    PATIENT_ARG_ERROR_PATIENT_NUM_OVER(AppBusinessErrorCode.PATIENT_ARG_ERROR_PATIENT_NUM_OVER.getCode(), "133", "就诊人个数已达上限"),
    PATIENT_ARG_ERROR_HOSPITAL_REQUEST_ERROR(AppBusinessErrorCode.PATIENT_ARG_ERROR_HOSPITAL_REQUEST_ERROR.getCode(), "134", "医院信息请求失败，请稍后重试"),
    PATIENT_ARG_ERROR_CARDNOSAME_PHONE_ERROR(AppBusinessErrorCode.PATIENT_ARG_ERROR_CARDNOSAME_PHONE_ERROR.getCode(), "135", "实名认证信息与医保卡信息不一致，请到医院窗口办理。"),
    PATIENT_ARG_ERROR_NOCARD_PHONE_ERROR(AppBusinessErrorCode.PATIENT_ARG_ERROR_NOCARD_PHONE_ERROR.getCode(), "136", "您使用的医保卡尚未在院内建档，故无法在线绑定医保卡。"),
    PATIENT_ARG_ERROR_HAVE_SAMECARD_ERROR(AppBusinessErrorCode.PATIENT_ARG_ERROR_HAVE_SAMECARD_ERROR.getCode(), "137", "该证件号已在本账户下存在"),

    PATIENT_ARG_ERROR_CARDNOSAME_PHONE_FAIL(AppBusinessErrorCode.PATIENT_ARG_ERROR_CARDNOSAME_PHONE_FAIL.getCode(), "138", "实名认证信息与医保卡信息不一致，请到医院窗口绑定医保卡。"),

    PATIENT_ARG_ERROR_NOCARD_PHONE_FAIL(AppBusinessErrorCode.PATIENT_ARG_ERROR_NOCARD_PHONE_FAIL.getCode(), "139", "您使用的医保卡尚未在院内建档，请到医院窗口绑定医保卡。"),
    DEL_PATIENT_FAIL(AppBusinessErrorCode.DEL_PATIENT_FAIL.getCode(), "2001", "档案使用中，不能删除！"),
    ;

    /**
     * code
     */
    private final String code;

    /**
     * remote code
     */
    private final String remoteCode;
    /**
     * 对外错误描述
     */
    private final String description;

    /**
     * 内部错误描述
     */
    private final String innerMsg;

    /**
     * @param code
     * @param remoteCode
     * @param description
     * @param innerMsg
     */
    PatientHealthRecordRemoteErrorCode(String code, String remoteCode, String description, String innerMsg) {
        this.code = code;
        this.remoteCode = remoteCode;
        this.description = description;
        this.innerMsg = innerMsg;
    }

    /**
     * @param code
     * @param remoteCode
     * @param innerMsg
     */
    PatientHealthRecordRemoteErrorCode(String code, String remoteCode, String innerMsg) {
        this.code = code;
        this.remoteCode = remoteCode;
        this.description = innerMsg;
        this.innerMsg = innerMsg;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getDescription() {
        return description;
    }

    /**
     * @return String
     */
    public String getRemoteCode() {
        return remoteCode;
    }

    /**
     * @param remoteCode
     * @return ErrorCode
     */
    public static ErrorCode getErrorCodeByRemoteCode(String remoteCode) {
        for (ErrorCode errorCode : PatientHealthRecordRemoteErrorCode.values()) {
            if (((PatientHealthRecordRemoteErrorCode) errorCode).getRemoteCode().equals(remoteCode)) {
                return errorCode;
            }
        }
        return BusinessErrorCode.UNKNOWN_ERROR;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("PatientHealthRecordRemoteErrorCode{");
        sb.append("code='").append(code).append('\'');
        sb.append(", remoteCode='").append(remoteCode).append('\'');
        sb.append(", description='").append(description).append('\'');
        sb.append(", innerMsg='").append(innerMsg).append('\'');
        sb.append('}');
        return sb.toString();
    }

}
