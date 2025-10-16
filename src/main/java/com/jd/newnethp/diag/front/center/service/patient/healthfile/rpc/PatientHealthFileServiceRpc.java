package com.jd.newnethp.diag.front.center.service.patient.healthfile.rpc;

import com.jd.health.patient.conf.api.domain.PatientAuthorizationDTO;
import com.jd.pop.patient.client.domain.*;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryDTO;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryParameteDTO;
import com.jd.pop.patient.client.domain.auth.PatientTagInfoQueryParamAuth;

import java.util.List;

/**
 * 隐私档案rpc接口
 */
public interface PatientHealthFileServiceRpc {
    /**
     * 查询疾病标签
     * @param patientTagInfoQueryParam
     * @return
     */
    List<PatientTagInfoDTO> getPatientTagInfoWithAuth(PatientTagInfoQueryParamAuth patientTagInfoQueryParam);

    /**
     * 根据标签查询字典属性
     * @param request
     * @return
     */
    List<PatientDictionaryDTO> getPatientDictionaryByDicIds(PatientDictionaryQueryParam request);

    /**
     * 保存标签
     * @param patientTagInfoParam
     * @return
     */
    Boolean saveDiseaseTag(List<PatientTagInfoParam> patientTagInfoParam);

    /**
     * 保存隐私标签
     * @param request
     * @return
     */
    Boolean savePatientHideProperty(PatientAuthorizationDTO request);

    /**
     * 查询全部科室/部份科室授权信息
     * @param authorityGrantInfoQueryRequest
     * @return
     */
    List<AuthorityGrantInfoQueryDTO> getGrantPatientAuthorityInfo(AuthorityGrantInfoQueryParameteDTO authorityGrantInfoQueryRequest);

    /**
     * 查询患者信息
     * @param intHosPatientInfoDTO
     * @return
     */
    IntHosPatientInfoDTO getPatientDetailInfo(IntHosPatientInfoDTO intHosPatientInfoDTO);
}
