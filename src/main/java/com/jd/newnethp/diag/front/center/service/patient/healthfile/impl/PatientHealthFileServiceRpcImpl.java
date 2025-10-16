package com.jd.newnethp.diag.front.center.service.patient.healthfile.impl;

import com.alibaba.fastjson.JSON;
import com.jd.health.patient.conf.api.domain.PatientAuthorizationDTO;
import com.jd.health.patient.conf.api.response.ServiceResponse;
import com.jd.health.patient.conf.api.service.PatientAuthorizationService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.rpc.PatientHealthFileServiceRpc;
import com.jd.pop.patient.client.domain.*;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryDTO;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryParameteDTO;
import com.jd.pop.patient.client.domain.auth.PatientTagInfoQueryParamAuth;
import com.jd.pop.patient.client.service.IntHosPatientInfoManageService;
import com.jd.pop.patient.client.service.PatientAuthorityManageService;
import com.jd.pop.patient.client.service.PatientDictionaryService;
import com.jd.pop.patient.client.service.PatientTagInfoService;
import com.jd.ump.annotation.JProEnum;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class PatientHealthFileServiceRpcImpl implements PatientHealthFileServiceRpc {

    /**
     * logger
     */
    Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private PatientTagInfoService patientTagInfoService;
    @Resource
    private PatientDictionaryService patientDictionaryService;

    @Resource
    private PatientAuthorizationService patientAuthorizationService;

    @Resource
    private PatientAuthorityManageService patientAuthorityManageService;

    @Resource
    private IntHosPatientInfoManageService intHosPatientInfoManageService;
    /**
     * 成功code
     */
    private final static String SUCCESS_CODE = "0";

    /**
     * 查询已选中的标签接口
     *
     * @param patientTagInfoQueryParam
     * @return
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.getPatientTagInfoWithAuth", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientTagInfoDTO> getPatientTagInfoWithAuth(PatientTagInfoQueryParamAuth patientTagInfoQueryParam) {
        JSFClientInfo client = getClient("getPatientTagInfoWithAuth");
        List<PatientTagInfoDTO> result = new ArrayList<>();
        try {
            logger.info("patientTagInfoQueryParam val={}", JSON.toJSONString(patientTagInfoQueryParam));
            JsfResult<List<PatientTagInfoDTO>> response = patientTagInfoService.getPatientTagInfoWithAuth(patientTagInfoQueryParam, client);
            logger.info("getPatientTagInfoWithAuth return val={}", JSON.toJSONString(response));
            if (response == null || !response.getCode().equals(SUCCESS_CODE) || CollectionUtils.isEmpty(response.getData())) {
                logger.warn("response is empty or fail");
                return result;
            }
            result = response.getData();
        } catch (Exception e) {
            logger.error("call getPatientTagInfoWithAuth interface fail", e);
        }
        return result;
    }

    /**
     * 查询全部科室授权/部份科室授权的状态
     *
     * @param authorityGrantInfoQueryRequest
     * @return
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.getGrantPatientAuthorityInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AuthorityGrantInfoQueryDTO> getGrantPatientAuthorityInfo(AuthorityGrantInfoQueryParameteDTO authorityGrantInfoQueryRequest) {
        logger.info("authorityGrantInfoQueryRequest val={}", JSON.toJSONString(authorityGrantInfoQueryRequest));
        JSFClientInfo client = getClient("getGrantPatientAuthorityInfo");
        List<AuthorityGrantInfoQueryDTO> result = new ArrayList<>();
        try {
            JsfResult<List<AuthorityGrantInfoQueryDTO>> response = patientAuthorityManageService.getGrantPatientAuthorityInfo(authorityGrantInfoQueryRequest, client);
            logger.info("getGrantPatientAuthorityInfo return val={}", JSON.toJSONString(response));
            if (response == null || !response.getCode().equals(SUCCESS_CODE) || CollectionUtils.isEmpty(response.getData())) {
                logger.warn("response is empty or fail");
                return result;
            }
            result = response.getData();
        } catch (Exception e) {
            logger.error("call getGrantPatientAuthorityInfo interface fail", e);
        }
        return result;
    }

    /**
     * 获取client
     *
     * @param methodName
     * @return
     */
    private JSFClientInfo getClient(String methodName) {
        com.jd.pop.nethp.base.export.common.JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("PatientHealthFileServiceRpcImpl." + methodName);
        JSFClientInfo targetClient = new JSFClientInfo();
        BeanUtils.copyProperties(jsfClientInfo, targetClient);
        return targetClient;
    }

    /**
     * 查询隐私标签,hideProperty为1代码隐私标签
     *
     * @param request
     * @return
     */
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.getPatientDictionaryByDicIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientDictionaryDTO> getPatientDictionaryByDicIds(PatientDictionaryQueryParam request) {
        JSFClientInfo client = getClient("getPatientDictionaryByTagIds");
        List<PatientDictionaryDTO> result = new ArrayList<>();
        try {
            logger.info("getPatientDictionaryByDicIds request={}", JSON.toJSONString(request));
            JsfResult<List<PatientDictionaryDTO>> response = patientDictionaryService.getPatientDictionary(request, client);
            logger.info("getPatientDictionaryByTagIds return val={}", JSON.toJSONString(response));
            if (response == null || !response.getCode().equals(SUCCESS_CODE) || CollectionUtils.isEmpty(response.getData())) {
                logger.warn("response is empty or fail");
                return result;
            }
            result = response.getData();
        } catch (Exception e) {
            logger.error("call getPatientDictionaryByTagIds interface fail", e);
        }
        return result;
    }

    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.saveDiseaseTag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean saveDiseaseTag(List<PatientTagInfoParam> patientTagInfoParam) {
        logger.info("saveDiseaseTag input patientTagInfoParam={}", JSON.toJSONString(patientTagInfoParam));
        JSFClientInfo client = getClient("saveDiseaseTag");
        try {
            JsfResult<Boolean> response = patientTagInfoService.savePatientTagInfo(patientTagInfoParam, client);
            logger.info("saveDiseaseTag return val={}", JSON.toJSONString(response));
            if (response == null || !response.getCode().equals(SUCCESS_CODE)) {
                logger.warn("response is empty or fail");
                return false;
            }
            return response.getData();
        } catch (Exception e) {
            logger.error("call saveDiseaseTag interface fail", e);
        }
        return false;
    }

    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.savePatientHideProperty", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean savePatientHideProperty(PatientAuthorizationDTO request) {
        logger.info("savePatientHideProperty input request={}", JSON.toJSONString(request));
        try {
            ServiceResponse<Boolean> response = patientAuthorizationService.grantPatientAuthorization(request);
            logger.info("savePatientHideProperty return val={}", JSON.toJSONString(response));
            return response.getData();
        } catch (Exception e) {
            logger.error("call savePatientHideProperty interface fail", e);
        }
        return false;
    }

    /**
     * 查询患者信息
     *
     * @param intHosPatientInfoDTO
     * @return
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceRpcImpl.getPatientDetailInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public IntHosPatientInfoDTO getPatientDetailInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        logger.info("PatientHealthFileServiceRpcImpl-->getPatientDetailInfo|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        try {
            JsfResult<IntHosPatientInfoDTO> jsfResult = intHosPatientInfoManageService.getPatientInfo(intHosPatientInfoDTO);
            logger.info("PatientHealthFileServiceRpcImpl-->getPatientDetailInfo|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatientInfo,result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && SUCCESS_CODE.equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                logger.info("PatientHealthFileServiceRpcImpl-->getPatientDetailInfo|return:{}", JsonUtil.toJSONString(jsfResult.getData()));
                return jsfResult.getData();
            }
        } catch (Exception ex) {
            logger.error("call getPatientDetailInfo interface fail", ex);
        }
        return null;
    }
}

