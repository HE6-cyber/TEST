package com.jd.newnethp.diag.front.center.service.patient.healthfile.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.health.patient.conf.api.domain.PatientAuthorizationDTO;
import com.jd.health.patient.dto.PatientCertDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.response.Page;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.*;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.BusinessModeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.LoadType;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientCertsDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientGuardianDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.UserBasicInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.healthfile.DiseaseTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.healthfile.PatientDiseaseTagRequest;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.enums.AuthorityRangeEnum;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.enums.OperateTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.enums.PrivacySettingEnum;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.enums.TagStatusEnum;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.DiseaseTag;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.DiseaseTagRequest;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.PatientVerifyUtil;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.PrivacyTag;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.rpc.PatientHealthFileServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientGuardianInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientInfoManageServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientTagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.OfflineMedicalQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.PatientHealthRecordGwExportService;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryDiseaseListParam;
import com.jd.newnethp.in.diag.export.im.dto.DoctorPinPatientIdParam;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.UpdatePatientParam;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jd.pop.patient.client.domain.*;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryDTO;
import com.jd.pop.patient.client.domain.auth.AuthorityGrantInfoQueryParameteDTO;
import com.jd.pop.patient.client.domain.auth.PatientTagInfoQueryParamAuth;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoParam;
import com.jd.security.tdeclient.TDEClient;
import com.jd.user.sdk.export.domain.UserBasicInfoVo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.jd.health.patient.dto.PatientInfoDTO;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.jd.newnethp.diag.front.center.common.utils.GwSecureTransportUtil.CARD_NO_SEED_LEN;

/**
 * 健康档案服务
 */
@Service
public class PatientHealthFileServiceImpl implements PatientHealthFileService {
    /**
     * logger
     */
    Logger logger = LoggerFactory.getLogger(PatientHealthFileServiceImpl.class);

    @Resource
    private PatientHealthFileServiceRpc patientHealthFileServiceRpc;
    /**
     * 业务方类型明细
     */
    private final static String AUTHORITY_RANGE_DETAIL = "-1000";
    /**
     * 互医模板id
     */
    private final static Long TEMPLATE_ID = 1001L;
    /**
     * 互联网医院患者端
     */
    private final static Long BUSINESS_ID = 10001L;
    /**
     * 租户id
     */
    private final static Long VENDER_ID = 8888L;
    /**
     * 互医租户id
     */
    private final static Long TENANT_ID = 1L;
    /**
     * 全部科室
     */
    private final static String ALL_DEPARTMENT = "-1000";

    /**
     * gw参数中 患者id 标识
     */
    private final String PATIENT_ID_TAG = "patientId";
    /**
     * 其它标签id
     */
    private final Long OTHER_TAG_DICTIONARY_ID = 200L;

    private final String SUCCESS_CODE = "0000";
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = ",";

    private final static String STRING_NULL = "null";
    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private PatientHealthRecordGwExportService patientHealthRecordGwExportService;

    @Autowired
    private TradeDiagInfoChangeExportRpc tradeDiagInfoChangeExportRpc;

    @Autowired
    private PatientInfoManageServiceRpc patientInfoManageServiceRpc;

    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Resource
    UserPrivacyExportRpc userPrivacyExportRpc;
    @Autowired
    private OfflineMedicalQueryExportRpc offlineMedicalQueryExportRpc;

    /**
     * 该患者pin与医生有过问诊单
     */
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;

    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;

    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Autowired
    private PatientInfoCommandExportServiceRpc patientInfoCommandExportServiceRpc;

    @Autowired
    private PatientGuardianInfoRpc patientGuardianInfoRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private ImDiagQueryExportRpc imDiagQueryExportRpc;

    @Autowired
    private PatientTagInfoExportServiceRpc patientTagInfoExportServiceRpc;

    @Autowired
    private TDEClient tdeClient;
    /**
     * 查询疾病标签
     * 1、查询出所有疾病标签
     * 2、根据疾病标签查询出哪些是隐私标签
     *
     * @param request
     * @return
     */
    @Override
    public List<DiseaseTagDTO> getDiseaseTagList(DiseaseTagRequest request) {
        List<DiseaseTagDTO> result = new ArrayList<>();
        //需要展示的接口
        List<DiseaseTag> displayTagList = getDisplayTagList();
        if (CollectionUtils.isEmpty(displayTagList)) {
            logger.warn("隐私标签为空");
            return result;
        }
        /*PatientTagInfoQueryParamAuth param=new PatientTagInfoQueryParamAuth();
        param.setPatientId(request.getPatientId());
        param.setUserPin(request.getUserPin());
        param.setAuthorityRange(AuthorityRangeEnum.MYSELF.getCode());
        param.setAuthorityRangeDetail(AUTHORITY_RANGE_DETAIL);
        param.setOperateType(OperateTypeEnum.VIEW.getCode());*/
        //已选中的接口
        List<PatientTagInfoDTO> selectTagList = getSelectTagList(request.getPatientId(), request.getUserPin());
        //patientHealthFileServiceRpc.getPatientTagInfoWithAuth(param);
        Map<Long, String> grantPatientAuthorityMap = getGrantPatientAuthority(request);
        return builderHideProperty(selectTagList, displayTagList, grantPatientAuthorityMap);
    }


    /**
     * get need display tag list
     *
     * @return
     */
    private List<DiseaseTag> getDisplayTagList() {
        String allow_display_tag = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ALLOW_DISPLAY_TAG_KEY, "");
        logger.info("display tag list val={}", JSON.toJSONString(allow_display_tag));
        if (StringUtil.isEmpty(allow_display_tag)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.LOAD_TAG_LIST_ERROR);
        }
        List<DiseaseTag> diseaseTags = JsonUtil.parseArray(allow_display_tag, DiseaseTag.class);
        logger.info("diseaseTags val={}", JSON.toJSONString(diseaseTags));
        return diseaseTags;
    }

    /**
     * @param selectedTagList          选中的标签
     * @param displayTagList           展示的标签
     * @param grantPatientAuthorityMap 保存的状态标签（全部科室/部分科室）
     * @return
     */
    private List<DiseaseTagDTO> builderHideProperty(List<PatientTagInfoDTO> selectedTagList, List<DiseaseTag> displayTagList, Map<Long, String> grantPatientAuthorityMap) {
        Set<Long> dicIds = new HashSet<>();
        List<DiseaseTagDTO> diseaseTagDTOList = new ArrayList<>();
        List<PatientDictionaryDTO> privacyTagList = new ArrayList<>();
        for (DiseaseTag item : displayTagList) {
            if (item.getId() != null) {
                dicIds.add(item.getId());
            }
        }
        //如果选中标签不为空，并且标签状态不为空，才会查询出哪些是隐私标签
        if (CollectionUtils.isEmpty(selectedTagList) && org.springframework.util.CollectionUtils.isEmpty(grantPatientAuthorityMap)) {
            return builderDefaultTag(displayTagList);
        } else {
            PatientDictionaryQueryParam request = new PatientDictionaryQueryParam();
            request.setDictionaryIdSet(dicIds);
            request.setTemplateId(TEMPLATE_ID);
            //查询隐私标签
            privacyTagList = patientHealthFileServiceRpc.getPatientDictionaryByDicIds(request);
        }
        diseaseTagDTOList = builderDiseaseTagList(selectedTagList, privacyTagList, displayTagList, grantPatientAuthorityMap);
        return diseaseTagDTOList;
    }

    /**
     * 获取授权的标签
     *
     * @param request
     * @return
     */
    private Map<Long, String> getGrantPatientAuthority(DiseaseTagRequest request) {
        List<PrivacyTag> privacyTagList = getPrivacyTagList();
        Map<Long, String> resultMap = new HashMap<>();
        if (CollectionUtils.isEmpty(privacyTagList)) {
            return resultMap;
        }
        Map<Long, PrivacyTag> privacyTagMap = privacyTagList.stream().collect(Collectors.toMap(PrivacyTag::getDataId, p -> p, (p1, p2) -> p1));
        for (PrivacyTag privacyTag : privacyTagList) {
            AuthorityGrantInfoQueryParameteDTO authorityGrantInfoQueryRequest = new AuthorityGrantInfoQueryParameteDTO();
            authorityGrantInfoQueryRequest.setUserPin(request.getUserPin());
            authorityGrantInfoQueryRequest.setAuthorityDataId(privacyTag.getDataId());
            Set<Integer> authorityRangesSet = new HashSet<>();
            authorityRangesSet.add(5);
            authorityGrantInfoQueryRequest.setAuthorityRanges(authorityRangesSet);
            authorityGrantInfoQueryRequest.setOperateType(1);
            authorityGrantInfoQueryRequest.setVenderId(VENDER_ID);
            authorityGrantInfoQueryRequest.setPatientId(request.getPatientId());
            List<AuthorityGrantInfoQueryDTO> grantTagList = patientHealthFileServiceRpc.getGrantPatientAuthorityInfo(authorityGrantInfoQueryRequest);
            if (!org.springframework.util.CollectionUtils.isEmpty(grantTagList)) {
                for (AuthorityGrantInfoQueryDTO item : grantTagList) {
                    Long key = item.getAuthorityDataId();
                    if (privacyTagMap.containsKey(key)) {
                        PrivacyTag tempPrivacyTag = privacyTagMap.get(key);
                        resultMap.put(tempPrivacyTag.getTagId(), item.getAuthorityRangeDetail());
                    }
                }
            }
        }
        return resultMap;
    }

    /**
     * 是否启用老标签
     * true走老逻辑，false启用新接口
     * @return
     */
    private Boolean enableOldTag() {
        return duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENABLE_OLD_DISEASE_TAG, false);
    }

    /**
     * 返回默认标签列表
     *
     * @param displayTagList
     * @return
     */
    private List<DiseaseTagDTO> builderDefaultTag(List<DiseaseTag> displayTagList) {
        List<DiseaseTagDTO> result = new ArrayList<>();
        List<PrivacyTag> privacyTagList = getPrivacyTagList();
        Map<Long, PrivacyTag> privacyTagMap = privacyTagList.stream().collect(Collectors.toMap(PrivacyTag::getTagId, p -> p, (p1, p2) -> p1));
        for (DiseaseTag diseaseTag : displayTagList) {
            DiseaseTagDTO diseaseTagDTO = new DiseaseTagDTO();
            diseaseTagDTO.setDictionaryId(diseaseTag.getId());
            diseaseTagDTO.setSelectedStatus(TagStatusEnum.N_SELECTED.getStatus());
            if (privacyTagMap.containsKey(diseaseTag.getId())) {
                diseaseTagDTO.setPrivacySetStatus(PrivacySettingEnum.ALL_DEPARTMENT_DISABLE.getStatus());
                diseaseTagDTO.setHideProperty(1);
            } else {
                diseaseTagDTO.setHideProperty(0);
            }
            diseaseTagDTO.setDictionaryDesc(diseaseTag.getName());
            diseaseTagDTO.setChannel(diseaseTag.getChannel());
            result.add(diseaseTagDTO);
        }
        return result;
    }

    /**
     * 生成标签列表
     *
     * @param selectedTagList
     * @param privacyTagList
     * @param displayTagList
     * @return
     */
    private List<DiseaseTagDTO> builderDiseaseTagList(List<PatientTagInfoDTO> selectedTagList, List<PatientDictionaryDTO> privacyTagList, List<DiseaseTag> displayTagList, Map<Long, String> grantPatientAuthorityMap) {
        List<DiseaseTagDTO> result = new ArrayList<>();
        Map<Long, PatientDictionaryDTO> privacyTagMap = privacyTagList.stream().collect(Collectors.toMap(PatientDictionaryDTO::getDictionaryId, p -> p, (p1, p2) -> p1));
        Map<Long, PatientTagInfoDTO> selectedTagMap = selectedTagList.stream().collect(Collectors.toMap(PatientTagInfoDTO::getDictionaryId, p -> p, (p1, p2) -> p1)); //CommonUtils.convert2Map(selectedTagList, "dictionaryId");
        List<PrivacyTag> configPrivacyTagList = getPrivacyTagList();
        Map<Long, PrivacyTag> configPrivacyTagMap = configPrivacyTagList.stream().collect(Collectors.toMap(PrivacyTag::getTagId, p -> p, (p1, p2) -> p1));
        for (DiseaseTag diseaseTag : displayTagList) {
            DiseaseTagDTO diseaseTagDTO = new DiseaseTagDTO();
            diseaseTagDTO.setDictionaryId(diseaseTag.getId());
            setTagStatus(diseaseTagDTO, privacyTagMap, selectedTagMap, grantPatientAuthorityMap, configPrivacyTagMap);
            diseaseTagDTO.setDictionaryDesc(diseaseTag.getName());
            diseaseTagDTO.setChannel(diseaseTag.getChannel());
            result.add(diseaseTagDTO);
        }
        return result;
    }

    /**
     * 设置标签状态
     *
     * @param diseaseTagDTO
     * @param privacyTagMap
     * @param selectedTagMap
     * @param grantPatientAuthorityMap
     */
    private void setTagStatus(DiseaseTagDTO diseaseTagDTO, Map<Long, PatientDictionaryDTO> privacyTagMap, Map<Long, PatientTagInfoDTO> selectedTagMap,
                              Map<Long, String> grantPatientAuthorityMap, Map<Long, PrivacyTag> configPrivacyTagMap) {
        logger.info("diseaseTagDTO val={},privacyTagMap val={}", JSON.toJSONString(diseaseTagDTO), JSON.toJSONString(privacyTagMap));
        logger.info("selectedTagMap val={},grantPatientAuthorityMap={}", JSON.toJSONString(selectedTagMap), JSON.toJSONString(grantPatientAuthorityMap));
        Long key = diseaseTagDTO.getDictionaryId();
        //隐私标签操作
        if (privacyTagMap.containsKey(key)) {
            PatientDictionaryDTO patientDictionaryDTO = privacyTagMap.get(key);
            diseaseTagDTO.setHideProperty(patientDictionaryDTO.getHideProperty());
        } else {
            //non privacy tag
            diseaseTagDTO.setHideProperty(0);
        }
        //选中标签操作
        if (selectedTagMap.containsKey(key)) {
            //包含表示标签已经保存
            diseaseTagDTO.setSelectedStatus(TagStatusEnum.SELECTED.getStatus());
        } else {
            //default status
            diseaseTagDTO.setSelectedStatus(TagStatusEnum.N_SELECTED.getStatus());
        }
        //设置医生科室隐私状态
        if (grantPatientAuthorityMap.containsKey(key)) {
            String authorityRangeDetail = grantPatientAuthorityMap.get(key);
            if (StringUtils.isNotBlank(authorityRangeDetail)) {
                if (authorityRangeDetail.equals(ALL_DEPARTMENT)) {
                    diseaseTagDTO.setPrivacySetStatus(PrivacySettingEnum.ALL_DEPARTMENT_DISABLE.getStatus());
                } else {
                    diseaseTagDTO.setPrivacySetStatus(PrivacySettingEnum.PART_DEPARTMENT_DISABLE.getStatus());
                }
            }
        } else {
            if (configPrivacyTagMap.containsKey(key)) {
                diseaseTagDTO.setPrivacySetStatus(PrivacySettingEnum.ALL_DEPARTMENT_DISABLE.getStatus());
            }
        }
    }


    /**
     * 隐私标签列表
     *
     * @return
     */
    private List<PrivacyTag> getPrivacyTagList() {
        String privacyTagStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRIVACY_TAG_KEY, "");
        logger.info("privacyTagStr val={}", privacyTagStr);
        if (StringUtil.isEmpty(privacyTagStr)) {
            return new ArrayList<>();
        }
        List<PrivacyTag> privacyTagList = JsonUtil.parseArray(privacyTagStr, PrivacyTag.class);
        logger.info("privacyTagList val={}", JSON.toJSONString(privacyTagList));
        if (CollectionUtils.isEmpty(privacyTagList)) {
            return new ArrayList<>();
        }
        return privacyTagList;
    }

    /**
     * 保存标签
     *
     * @param diseaseTagRequest
     * @return
     */
    @Override
    public boolean savePatientHide(PatientDiseaseTagRequest diseaseTagRequest) {
        logger.info("savePatientHide diseaseTagRequest val={}", JSON.toJSONString(diseaseTagRequest));
        List<PatientTagInfoParam> tagInfoParamList = new ArrayList<>();
        PatientTagInfoParam target = new PatientTagInfoParam();
        BeanUtils.copyProperties(diseaseTagRequest, target);
        tagInfoParamList.add(target);
        Boolean tagSuccess = patientHealthFileServiceRpc.saveDiseaseTag(tagInfoParamList);
        if (tagSuccess) {
            PatientAuthorizationDTO hidePropertyTarget = new PatientAuthorizationDTO();
            BeanUtils.copyProperties(diseaseTagRequest, hidePropertyTarget);
            hidePropertyTarget.setBusinessId(BUSINESS_ID);
            hidePropertyTarget.setTenantId(TENANT_ID);
            hidePropertyTarget.setConfId(1001l);
            Set<Long> hidePropertyId = getHidePropertyId(diseaseTagRequest.getDictionaryId());
            hidePropertyTarget.setAuthorityDataIds(hidePropertyId);
            if (diseaseTagRequest.getPrivacySetStatus().equals(PrivacySettingEnum.ALL_DEPARTMENT_DISABLE.getStatus())) {
                hidePropertyTarget.setHasAll(true);
            } else {
                hidePropertyTarget.setHasAll(false);
            }
            Boolean hidePropertySuccess = patientHealthFileServiceRpc.savePatientHideProperty(hidePropertyTarget);
            if (hidePropertySuccess) {
                return true;
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SAVE_TAG_FAIL);
            }
        }
        return false;
    }

    /**
     * 获取隐藏属性对应值
     *
     * @param dictionaryId
     * @return
     */
    private Set<Long> getHidePropertyId(Long dictionaryId) {
        String hidePropertyStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HIDE_PROPERTY_KEY, "");
        logger.info("hidePropertyStr val={},dictionaryId val={}", hidePropertyStr, dictionaryId);
        if (StringUtils.isEmpty(hidePropertyStr)) {
            logger.warn("隐藏属性配置有问题");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_HIDE_PROPERTY_FAIL);
        }
        Map<Long, Long> hidePropertyMap = JsonUtil.parseObject(hidePropertyStr, new TypeReference<Map<Long, Long>>() {
        });
        logger.info("hidePropertyMap val={}", JSON.toJSONString(hidePropertyMap));
        if (org.springframework.util.CollectionUtils.isEmpty(hidePropertyMap)) {
            logger.warn("隐藏属性配置map为空");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_HIDE_PROPERTY_FAIL);
        }
        if (!hidePropertyMap.containsKey(dictionaryId)) {
            logger.warn("不包括指定的隐藏属性");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_HIDE_PROPERTY_FAIL);
        }
        Set<Long> result = new HashSet<>();
        result.add(hidePropertyMap.get(dictionaryId));
        return result;
    }

    @Override
    public PatientInfoDetailDTO getPatientDetailInfo(Map gwParam) {
        if (gwParam == null) {
            logger.warn("PatientHealthFileServiceImpl-->getPatientDetailInfo|gwParam is null, throw {}", AppBusinessErrorCode.PARAM_INVALID);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        JsfGwRequest jsfGwRequest = new JsfGwRequest(gwParam);
        String userPin = jsfGwRequest.getPin();
        if (StringUtil.isBlank(userPin)) {
            logger.warn("PatientHealthFileServiceImpl-->getPatientDetailInfo|userPin is null, throw {}", AppBusinessErrorCode.PARAM_INVALID);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        logger.info("PatientHealthFileServiceImpl-->getPatientDetailInfo[{}]", userPin);
        if (enableOldTag()) {
            return getOldPatientDetailInfo(gwParam);
        }
        // 解析出 id
        Long id = analyticPatientId(jsfGwRequest);
        PatientInfoDetailDTO patientDetailInfo = getPatientDetailInfo(userPin, id);
        return patientDetailInfo;
    }

    /**
     * 查询旧逻辑
     * @param gwPara
     * @return
     */
    private PatientInfoDetailDTO getOldPatientDetailInfo(Map gwPara) {
        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        Result<com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO> response
                = patientHealthRecordGwExportService.getPatientDetailInfo(gwPara);
        if (response != null && response.getCode().equals(SUCCESS_CODE) && response.getData() != null) {
            com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO result = response.getData();
            BeanUtils.copyProperties(result, patientInfoDetailDTO);
            return patientInfoDetailDTO;
        }
        return patientInfoDetailDTO;
    }

    /**
     * 解析出id
     *
     * @param jsfGwRequest
     * @return Long
     */
    private Long analyticPatientId(JsfGwRequest jsfGwRequest) {

        try {
            JSONObject jsonObject = jsfGwRequest.toDoamin(JSONObject.class);
            if (jsonObject != null && jsonObject.getLong(PATIENT_ID_TAG) != null) {
                Long patientId = jsonObject.getLong(PATIENT_ID_TAG);
                return patientId;
            }
        } catch (Exception e) {
            logger.error("PatientHealthFileServiceImpl-->analyticPatientId|error", e);
        }
        logger.warn("PatientHealthFileServiceImpl-->analyticPatientId|patientId is null, throw {}", AppBusinessErrorCode.PARAM_INVALID);
        throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
    }

    /**
     * 获取患者详情
     *
     * @param userPin
     * @param patientId
     * @return
     */
    public PatientInfoDetailDTO getPatientDetailInfo(String userPin, Long patientId) {
        logger.info("PatientHealthFileServiceImpl-->getPatientDetailInfo,userPin={},patientId={}", userPin, patientId);
        if (StringUtil.isBlank(userPin) || patientId == null) {
            logger.info("PatientHealthFileServiceImpl-->getPatientDetailInfo|userPin or patientId is null");
            return null;
        }
        // 构造rpc请求参数
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(userPin);
        intHosPatientInfoDTO.setPatientId(patientId);
        PatientInfoDetailDTO patientInfoDetailDTO = null;
        IntHosPatientInfoDTO rpcResult = patientHealthFileServiceRpc.getPatientDetailInfo(intHosPatientInfoDTO);
        if (rpcResult != null) {
            List<PatientTagInfoDTO> selectTagList = getSelectTagList(patientId, userPin);
            patientInfoDetailDTO = buildPatientInfoDetailDTO(rpcResult);
            setSelectedTag(patientInfoDetailDTO, selectTagList);
        }
        logger.info("PatientHealthFileServiceImpl-->getPatientDetailInfo,return={}", JsonUtil.toJSONString(patientInfoDetailDTO));
        return patientInfoDetailDTO;
    }

    private List<PatientTagInfoDTO> getSelectTagList(Long patientId, String userPin) {
        PatientTagInfoQueryParamAuth param = new PatientTagInfoQueryParamAuth();
        param.setPatientId(patientId);
        param.setUserPin(userPin);
        param.setAuthorityRange(AuthorityRangeEnum.MYSELF.getCode());
        param.setAuthorityRangeDetail(AUTHORITY_RANGE_DETAIL);
        param.setOperateType(OperateTypeEnum.VIEW.getCode());
        //已选中的接口
        List<PatientTagInfoDTO> selectTagList = patientHealthFileServiceRpc.getPatientTagInfoWithAuth(param);
        return selectTagList;
    }

    /**
     * 组装返回参数 收敛返回字段
     *
     * @param intHosPatientInfoDTO
     * @return PatientInfoDetailDTO
     */
    private PatientInfoDetailDTO buildPatientInfoDetailDTOByIntHos(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        logger.debug("PatientHealthFileServiceImpl-->buildPatientInfoDetailDTOByIntHos|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        patientInfoDetailDTO.setUserPin(intHosPatientInfoDTO.getUserPin());
        patientInfoDetailDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoDetailDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoDetailDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoDetailDTO.setBirthday(intHosPatientInfoDTO.getBirthday());
        patientInfoDetailDTO.setPhone(intHosPatientInfoDTO.getPhone());
        patientInfoDetailDTO.setMaskPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoDetailDTO.setRelation(intHosPatientInfoDTO.getRelation());
        patientInfoDetailDTO.setHeight(intHosPatientInfoDTO.getHeight());
        patientInfoDetailDTO.setWeight(intHosPatientInfoDTO.getWeight());
        patientInfoDetailDTO.setAllergySku(intHosPatientInfoDTO.getAllergySku());
        patientInfoDetailDTO.setAllergySkuOther(intHosPatientInfoDTO.getAllergySkuOther());
        patientInfoDetailDTO.setAllergySkuContent(intHosPatientInfoDTO.getAllergySkuContent());
        patientInfoDetailDTO.setAllergyFood(intHosPatientInfoDTO.getAllergyFood());
        patientInfoDetailDTO.setAllergyFoodOther(intHosPatientInfoDTO.getAllergyFoodOther());
        patientInfoDetailDTO.setAllergyFoodContent(intHosPatientInfoDTO.getAllergyFoodContent());
        patientInfoDetailDTO.setFamilyIllHistory(intHosPatientInfoDTO.getFamilyIllHistory());
        patientInfoDetailDTO.setFamilyIllHistoryOther(intHosPatientInfoDTO.getFamilyIllHistoryOther());
        patientInfoDetailDTO.setFamilyIllHistoryContent(intHosPatientInfoDTO.getFamilyIllHistoryContent());
        patientInfoDetailDTO.setOwnIllHistory(intHosPatientInfoDTO.getOwnIllHistory());
        patientInfoDetailDTO.setOwnIllHistoryOther(intHosPatientInfoDTO.getOwnIllHistoryOther());
        patientInfoDetailDTO.setOwnIllHistoryContent(intHosPatientInfoDTO.getOwnIllHistoryContent());
        patientInfoDetailDTO.setHabit(intHosPatientInfoDTO.getHabit());
        patientInfoDetailDTO.setHabitOther(intHosPatientInfoDTO.getHabitOther());
        patientInfoDetailDTO.setHabitContent(intHosPatientInfoDTO.getHabitContent());
        patientInfoDetailDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        if (StringUtil.isNotBlank(intHosPatientInfoDTO.getIdCardNum())) {
            patientInfoDetailDTO.setIdCardNum(MaskUtil.maskIdCardNum(intHosPatientInfoDTO.getIdCardNum()));
        }
        patientInfoDetailDTO.setIdCardType(intHosPatientInfoDTO.getIdCardType());
        patientInfoDetailDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoDetailDTO.setSurgeryHistory(intHosPatientInfoDTO.getSurgeryHistory());
        patientInfoDetailDTO.setSurgeryHistoryContent(intHosPatientInfoDTO.getSurgeryHistoryContent());
        patientInfoDetailDTO.setSurgeryHistoryOther(intHosPatientInfoDTO.getSurgeryHistoryOther());
        patientInfoDetailDTO.setSmokeHabit(intHosPatientInfoDTO.getSmokeHabit());
        patientInfoDetailDTO.setSmokeHabitContent(intHosPatientInfoDTO.getSmokeHabitContent());
        patientInfoDetailDTO.setDrinkingHabit(intHosPatientInfoDTO.getDrinkingHabit());
        patientInfoDetailDTO.setDrinkingHabitContent(intHosPatientInfoDTO.getDrinkingHabitContent());
        patientInfoDetailDTO.setBloodTransfusionTherapy(intHosPatientInfoDTO.getBloodTransfusionTherapy());
        patientInfoDetailDTO.setBloodGroup(intHosPatientInfoDTO.getBloodGroup());
        patientInfoDetailDTO.setMarried(intHosPatientInfoDTO.getMarried());
        patientInfoDetailDTO.setNationCode(intHosPatientInfoDTO.getNationCode());
        patientInfoDetailDTO.setSource(intHosPatientInfoDTO.getSource());
        logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDetailDTOByIntHos|return:{}", patientInfoDetailDTO);
        return patientInfoDetailDTO;
    }

    /**
     * 组装返回参数 收敛返回字段
     *
     * @param intHosPatientInfoDTO
     * @return PatientInfoDetailDTO
     */
    private PatientInfoDetailDTO buildPatientInfoDetailDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        logger.debug("PatientHealthFileServiceImpl-->buildPatientInfoDetailDTO|intHosPatientInfoDTO:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
        if (intHosPatientInfoDTO != null && !StringUtil.isBlank(intHosPatientInfoDTO.getIdCardNum())) {
            intHosPatientInfoDTO.setIdCardNum(MaskUtil.maskIdCardNum(intHosPatientInfoDTO.getIdCardNum()));
        }

        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        BeanUtil.copyProperties(intHosPatientInfoDTO, patientInfoDetailDTO);
        logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDetailDTO|return:{}", patientInfoDetailDTO);
        return patientInfoDetailDTO;
    }

    /**
     * 设置选中的标签
     *
     * @param patientInfoDetailDTO
     * @param selectTagList
     */
    private void setSelectedTag(PatientInfoDetailDTO patientInfoDetailDTO, List<PatientTagInfoDTO> selectTagList) {
        if (CollectionUtils.isEmpty(selectTagList) || patientInfoDetailDTO == null) {
            return;
        }
        //List<PrivacyTag> configPrivacyTagList = getPrivacyTagList();
        List<DiseaseTag> displayTagList = getDisplayTagList();
        Map<Long, DiseaseTag> configPrivacyTagMap = displayTagList.stream().collect(Collectors.toMap(DiseaseTag::getId, p -> p, (p1, p2) -> p1));
        StringBuilder ownIllHistoryContentStr = new StringBuilder();
        StringBuilder ownIllHistoryStr = new StringBuilder();
        for (PatientTagInfoDTO item : selectTagList) {
            if (item.getDictionaryId() != null) {
                Long dicId = item.getDictionaryId();
                if (configPrivacyTagMap.containsKey(dicId)) {
                    ownIllHistoryStr.append(dicId.toString());
                    ownIllHistoryStr.append(SPLIT_STR);
                    ownIllHistoryContentStr.append(item.getDictionaryDesc());
                    ownIllHistoryContentStr.append(SPLIT_STR);
                }
            }
        }
        logger.info("ownIllHistoryStr val={},ownIllHistoryContentStr val={}", ownIllHistoryStr.toString(), ownIllHistoryContentStr.toString());
        if (ownIllHistoryStr.length() > 0) {
            ownIllHistoryStr.delete(ownIllHistoryStr.length() - 1, ownIllHistoryStr.length());
        }
        if (ownIllHistoryContentStr.length() > 0) {
            ownIllHistoryContentStr.delete(ownIllHistoryContentStr.length() - 1, ownIllHistoryContentStr.length());
        }
        patientInfoDetailDTO.setOwnIllHistory(ownIllHistoryStr.toString());
        patientInfoDetailDTO.setOwnIllHistoryContent(ownIllHistoryContentStr.toString());
    }

    /**
     * 修改健康档案
     * 统一健康档案后，使用此接口
     *
     * @param gwParam need id
     * @return Boolean boolean
     */
    @Override
    public Boolean updatePatientInfoUnit(Map gwParam) {
        if (gwParam == null) {
            logger.warn("PatientHealthFileServiceImpl-->updatePatientInfoUnit|gwParam is null, throw {}", AppBusinessErrorCode.PARAM_INVALID);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if (enableOldTag()) {
            return updateOldPatientInfoUnit(gwParam);
        }
        JsfGwRequest jsfGwRequest = new JsfGwRequest(gwParam);
        String userPin = jsfGwRequest.getPin();
        logger.info("PatientHealthFileServiceImpl-->updatePatientInfoUnit[{}]", userPin);
        // 将gw请求参数转换为待持久化对象
        IntHosPatientInfoDTO intHosPatientInfoDTO = analyticIntHosPatientInfoDTO(jsfGwRequest.getBody());
        // 填充userPin(登录参数，不需要前端单独传此参数)
        intHosPatientInfoDTO.setUserPin(userPin);

        if (intHosPatientInfoDTO.getSex() != null || !StringUtil.isBlank(intHosPatientInfoDTO.getBirthday())) {
            // 用户如果在购药时添加了非实名的身份证，用户的性别出生日在互医侧不能改，提示“该信息不支持修改”
            IntHosPatientInfoDTO detailResult = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
            if (detailResult == null) {
                throw new BusinessException(AppBusinessErrorCode.HR_CANNOT_FIND_SPECIFIED_PATIENT);
            }
            // 绑定了身份证
            Integer idCardType = 1;
            if (idCardType.equals(detailResult.getIdCardType()) && !StringUtil.isBlank(detailResult.getIdCardNum())) {
                if (intHosPatientInfoDTO.getSex() != null && !intHosPatientInfoDTO.getSex().equals(detailResult.getSex())) {
                    throw new BusinessException(AppBusinessErrorCode.HR_CANNOT_NODIFY_SEX);
                }
                if (!StringUtil.isBlank(intHosPatientInfoDTO.getBirthday()) && !intHosPatientInfoDTO.getBirthday().equals(detailResult.getBirthday())) {
                    throw new BusinessException(AppBusinessErrorCode.HR_CANNOT_NODIFY_BIRTHDAY);
                }
            }
        }
        // 解密手机号
        if (!StringUtil.isBlank(intHosPatientInfoDTO.getPhone())) {
            String clearPhoneNo = GwSecureTransportUtil.decryptMobilePhoneNo(intHosPatientInfoDTO.getPhone());
            if (StringUtil.isBlank(clearPhoneNo)) {
                logger.warn("PatientHealthFileServiceImpl-->updatePatientInfoUnit|手机号解密失败或未填写手机号");
            }
            intHosPatientInfoDTO.setPhone(clearPhoneNo);
        }
        // 参数校验
        checkIntHosPatientInfoDTOForUpdatePatientInfo(intHosPatientInfoDTO);
        // 调用rpc修改患者信息
        Boolean updateResult = patientHealthRecordRpc.updatePatientInfoUnit(intHosPatientInfoDTO);
        //更新医患关系中的患者信息
        patientHealthRecordRpc.updatePatientInfoByUserPinAndPatientId(userPin, intHosPatientInfoDTO.getPatientId());
        //保存疾病标签（新接口）,其它标签id为200
        saveDiseaseTag(intHosPatientInfoDTO);
        return updateResult;
    }

    @Override
    public Boolean updatePatientInfoForRx(Long diagId, BasePatientInfoDTO basePatientInfoDTO) throws ParseException {
        BasePatientInfoDTO IHPINFOMSResult = patientInfoManageServiceRpc.updatePatientInfoByPatientId(basePatientInfoDTO);
        if (IHPINFOMSResult == null) {
            logger.error("PatientHealthFileServiceImpl#updatePatientInfoForRx -> 健康档案更新患者信息失败");
            throw new BusinessException(AppBusinessErrorCode.PATIENTINFOMANAGESERVICE_UPDATE_FAILED);
        }
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        UpdatePatientParam updatePatientParam = new UpdatePatientParam(
                diagId,
                basePatientInfoDTO.getPatientName(),
                basePatientInfoDTO.getSex(),
                fmt.parse(basePatientInfoDTO.getBirthday()),
                null,
                null,
                null
        );
        Boolean TRADEUPResult = tradeDiagInfoChangeExportRpc.updatePatient(updatePatientParam);
        if (!TRADEUPResult) {
            logger.error("PatientHealthFileServiceImpl#updatePatientInfoForRx -> 交易系统更新患者信息失败");
            throw new BusinessException(AppBusinessErrorCode.TRADEDIAGINFO_UPDATE_FAILED);
        }
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("diagEventParam", null);
            param.put("diagId", diagId);
            param.put("userPin", basePatientInfoDTO.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setParam(param);
            sendMessageData.setBusinessId("front_msg_diag_patient_info_changed");
            sendMessageData.setEvent("diag");
            sendMessageData.setEventType("UPDATE_DIAG_FINISH_UPDATE_PATIENT_INFO_RPC");
            logger.info("PatientHealthFileServiceImpl#updatePatientInfoForRx -> sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.senMsg(sendMessageData);
            logger.info("PatientHealthFileServiceImpl#updatePatientInfoForRx -> sendResult={}", JsonUtil.toJSONString(sendResult));
        } catch (Exception e) {
            logger.error("PatientHealthFileServiceImpl#updatePatientInfoForRx -> has error", e);
        }
        return true;
    }

    @Override
    public Map<String,Object> addPatientInfo(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException {
        logger.info("PatientHealthFileServiceImpl#addPatientInfo patientInfoDetailDTO={}",JsonUtil.toJSONString(patientInfoDetailDTO));
        boolean patientInfoSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, ConfigConstants.PATIENT_INFO_SWITCH, false);
        if(patientInfoSwitch){
            PatientBaseInfoParam patientBaseInfoParam = buildPatientInfoDTOV2(patientInfoDetailDTO);
            logger.info("PatientHealthFileServiceImpl#addPatientInfo patientBaseInfoParam={}",JsonUtil.toJSONString(patientBaseInfoParam));
            com.jd.medicine.b2c.base.export.domain.JsfResult<PatientBaseInfoDTO> result = null;
            if (StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum()) || Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())) {
                result = patientInfoCommandExportServiceRpc.savePatientInfo(patientBaseInfoParam);
            } else {
                result = patientInfoCommandExportServiceRpc.savePatientBasicInfo(patientBaseInfoParam);
            }
            return buildAddPatientInfoV2Result(result);
        }

        PatientInfoDTO patientInfoDTO = buildPatientInfoDTO(patientInfoDetailDTO);
        patientInfoDTO.setChannel(Objects.isNull(patientInfoDetailDTO.getChannel()) ? 3 : patientInfoDetailDTO.getChannel());
        logger.info("PatientHealthFileServiceImpl#addPatientInfo patientInfoDTO={}",JsonUtil.toJSONString(patientInfoDTO));
        JsfResult<PatientInfoDTO> result= null;
        if (Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())) {
            result = patientInfoExportServiceRpc.addPatientInfoIdentify(patientInfoDTO);
        } else {
            result = patientInfoExportServiceRpc.addPatientInfo(patientInfoDTO);
        }
        return buildResult(result);
    }

    @Override
    public Boolean deletePatientInfo(Long patientId,String userPin,String tenantType) {

        boolean patientInfoSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, ConfigConstants.PATIENT_INFO_SWITCH, false);
        if(patientInfoSwitch){
            logger.info("PatientHealthFileServiceImpl#deletePatientInfo new");
            // 构造rpc请求参数
            IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
            intHosPatientInfoDTO.setUserPin(userPin);
            intHosPatientInfoDTO.setPatientId(patientId);
            Boolean result = patientHealthRecordRpc.delPatientInfo(intHosPatientInfoDTO);
            return result;
        }

        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(patientId);
        patientInfoParam.setUserPin(userPin);
        //根据租户获取venderId
        String tenantId = getVenderIdByTenantType(tenantType);
        patientInfoParam.setTenantId(tenantId);
        Boolean result = patientInfoExportServiceRpc.deletePatientInfo(patientInfoParam);
        return result;
    }

    @Override
    public Map<String,Object> updatePatientInfo(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException {
        boolean patientInfoSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, ConfigConstants.PATIENT_INFO_SWITCH, false);
        if(patientInfoSwitch){
            logger.info("PatientHealthFileServiceImpl#updatePatientInfo new");
            PatientBaseInfoParam patientBaseInfoParam = buildPatientInfoDTOV2(patientInfoDetailDTO);
            logger.info("PatientHealthFileServiceImpl#updatePatientInfo patientBaseInfoParam={}",JsonUtil.toJSONString(patientBaseInfoParam));
            com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> result = null;
            if(StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum()) || Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())){
                result = patientInfoCommandExportServiceRpc.updatePatientInfo(patientBaseInfoParam);
            }else {
                result = patientInfoCommandExportServiceRpc.updatePatientBasicInfo(patientBaseInfoParam);
            }
            return buildResultV2(result);
        }

        PatientInfoDTO patientInfoDTO = buildPatientInfoDTO(patientInfoDetailDTO);
        JsfResult<PatientInfoDTO> result= null;
        if(Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())){
            result = patientInfoExportServiceRpc.updatePatientInfoIdentify(patientInfoDTO);
        }else{
            result = patientInfoExportServiceRpc.updatePatientInfo(patientInfoDTO);
        }
        return buildResult(result);
    }

    @Override
    public PatientInfoDetailDTO queryPatientInfo(Long patientId, String userPin, String tenantType) {
        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(patientId);
        patientInfoParam.setUserPin(userPin);
        Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
        //根据租户获取venderId
        String tenantId = getVenderIdByTenantType(tenantType);
        patientInfoParam.setTenantId(tenantId);

        boolean patientInfoSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, ConfigConstants.PATIENT_INFO_SWITCH, false);
        PatientInfoDetailDTO patientInfoDetailDTO = null;
        if(patientInfoSwitch){
            logger.info("PatientHealthFileServiceImpl#queryPatientInfo new");
            PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin, patientId);
            if(patientBaseInfoDTO != null){
                patientInfoDetailDTO = buildPatientInfoDetailDTOV2(patientBaseInfoDTO);
                //用户隐私设置
                if (!res) {
                    patientInfoDetailDTO.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
                }
                return patientInfoDetailDTO;
            }
            return null;
        }

        PatientInfoDTO patientInfoDTO = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
        if(patientInfoDTO != null){
            patientInfoDetailDTO = buildPatientInfoDetailDTO(patientInfoDTO);
            //用户隐私设置
            if (!res) {
                patientInfoDetailDTO.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
            }
            return patientInfoDetailDTO;
        }
        return null;
    }

    @Override
    public List<PatientInfoDetailDTO> queryPatientInfoList(String userPin,String tenantType) {
        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
        logger.info("PatientHealthFileServiceImpl#queryPatientInfoList patientBaseInfoDTOS={}",JsonUtil.toJSONString(patientBaseInfoDTOS));
        List<PatientInfoDetailDTO> list= new ArrayList<>();
        if(CollectionUtil.isNotEmpty(patientBaseInfoDTOS)){
            //用户隐私设置
            Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
            logger.info("PatientHealthFileServiceImpl#queryPatientInfoList userPin={},res={}",userPin,res);
            for (PatientBaseInfoDTO patientBaseInfoDTO : patientBaseInfoDTOS){
                PatientInfoDetailDTO patientInfoDetailDTO = buildPatientInfoDetailDTOV2(patientBaseInfoDTO);
                if (!res) {
                    patientInfoDetailDTO.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
                }
                if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SET_OFF_LINE_MEDICAL_RECORDS_SWITCH, false)){
                    //设置线下就诊记录
                    setFrontOfflineMedicalDiseaseDTO(patientInfoDetailDTO, userPin);
                }
                list.add(patientInfoDetailDTO);
            }
        }
        return list;
    }

    @Override
    public List<PatientInfoDetailDTO> pagePatientInfo(String userPin,Long patientId, List<Long> patientIds, String tenantType, Integer pageSize, Integer pageNo) {
        PatientInfoParam patientInfoParam = new PatientInfoParam();

        patientInfoParam.setUserPin(userPin);
        if(patientId != null){
            patientInfoParam.setPatientId(patientId);
        }
        if(CollectionUtils.isNotEmpty(patientIds)){
            patientInfoParam.setPatientIds(patientIds);
        }
        //根据租户获取venderId
        String tenantId = getVenderIdByTenantType(tenantType);
        patientInfoParam.setTenantId(tenantId);

        if (pageSize != null) {
            patientInfoParam.setPageSize(pageSize);
        } else {
            patientInfoParam.setPageSize(10);
        }
        if (pageNo != null) {
            patientInfoParam.setPageNo(pageNo);
        } else {
            patientInfoParam.setPageNo(1);
        }

        Page<PatientInfoDTO> patientInfoDTOPage = patientInfoExportServiceRpc.pagePatientInfo(patientInfoParam);
        List<PatientInfoDetailDTO> list = new ArrayList<>();
        if (patientInfoDTOPage != null) {
            List<PatientInfoDTO> patientInfoDTOs = patientInfoDTOPage.getData();
            for (PatientInfoDTO patientInfoDTO : patientInfoDTOs) {
                PatientInfoDetailDTO patientInfoDetailDTO = buildPatientInfoDetailDTO(patientInfoDTO);

                //用户隐私设置
                Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
                if (!res) {
                    patientInfoDetailDTO.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
                }

                if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SET_OFF_LINE_MEDICAL_RECORDS_SWITCH, false)) {
                    //设置线下就诊记录
                    setFrontOfflineMedicalDiseaseDTO(patientInfoDetailDTO, userPin);
                }
                list.add(patientInfoDetailDTO);
            }
        }
        return list;
    }

    /**
     * 分页查询查询患者档案 便捷复诊
     *
     * @param doctorId
     * @param userPin
     * @return
     */
    @Override
    public List<PatientInfoDetailDTO> fastServicePagePatientInfo(Long doctorId, String userPin) {
        List<PatientInfoDetailDTO> list = new ArrayList<>();
        List<IntHosPatientInfoDTO> fastServicePatientInfoList = upgradeGetDoctorAndUserIntHosPatientInfo(doctorId, userPin);
        if (CollectionUtil.isNotEmpty(fastServicePatientInfoList)) {
            for (IntHosPatientInfoDTO patientInfoDTO : fastServicePatientInfoList) {
                PatientInfoDetailDTO patientInfoDetailDTO = buildPatientInfoDetailDTOByIntHos(patientInfoDTO);
                //用户隐私设置
                Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
                if (!res) {
                    patientInfoDetailDTO.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
                }
                list.add(patientInfoDetailDTO);
            }
        }
        return list;
    }

    /**
     * 便捷复诊服务 拉取该pin下与该医生有过问诊单的pid 患者信息集合
     *
     * @param doctorId
     * @param userPin
     * @return
     */
    @Override
    public List<IntHosPatientInfoDTO> getFastServicePatientInfoList(Long doctorId, String userPin) {
        List<IntHosPatientInfoDTO> fastServicePatientInfoList = upgradeGetDoctorAndUserIntHosPatientInfo(doctorId, userPin);
        if (CollectionUtil.isNotEmpty(fastServicePatientInfoList)) {
            logger.info("PatientHealthFileServiceImpl-->getFastServicePatientInfoList-健康档案中存在信息集合,doctorAndUserIntHosPatientInfos={}", JsonUtil.toJSONString(fastServicePatientInfoList));
            return fastServicePatientInfoList;
        }
        return fastServicePatientInfoList;
    }

    @Override
    public PatientInfoListItemDTO upOrInsertPatientInfo(String userPin, PatientInfoListItemDTO patientInfoListItemDTO) {
        logger.info("PreDiagServiceImpl-->upOrInsertPatientInfo,userPin={},patientInfoListItemDTO={}", userPin, JsonUtil.toJSONString(patientInfoListItemDTO));
        PatientInfoListItemDTO patientInfoResult = new PatientInfoListItemDTO();
        //这个地方做个判断 ，把用户姓名*.. 改成明文
        handlePatientName(patientInfoListItemDTO, userPin);
        IntHosPatientInfoDTO patientInfoDTO = convertToIntHosPatientInfoDTO(patientInfoListItemDTO, userPin);
        logger.info("PreDiagServiceImpl-->upOrInsertPatientInfo,userPin={},patientInfoDTO={}", userPin, JsonUtil.toJSONString(patientInfoDTO));

        if (patientInfoDTO.getPatientId() != null && patientInfoDTO.getPatientId() > 0) {

            boolean res = patientHealthRecordRpc.updatePatientInfoUnit(patientInfoDTO);
            logger.info("PreDiagServiceImpl-->upOrInsertPatientInfo,userPin={},res={}", userPin, res);
            if (res) {
                patientInfoResult.setPatientId(patientInfoDTO.getPatientId());
            } else {
                patientInfoResult.setPatientId(-1L);
            }
        } else {
            List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
            logger.info("PreDiagServiceImpl-->upOrInsertPatientInfo,userPin={},intHosPatientInfoDTOS={}", userPin, JsonUtil.toJSONString(intHosPatientInfoDTOS));
            boolean flag = false;
            if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS)) {

                for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                    if (intHosPatientInfoDTO.getPatientName().equals(patientInfoDTO.getPatientName()) &&
                            intHosPatientInfoDTO.getPhone().equals(patientInfoDTO.getPhone())) {
                        if (intHosPatientInfoDTO.getVerifyStatus() == 3) {
                            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_EXISTS);
                        }
                        flag = true;
                        patientInfoDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
                        boolean res = patientHealthRecordRpc.updatePatientInfoUnit(patientInfoDTO);
                        logger.info("PatientHealthFileServiceImpl-->upOrInsertPatientInfo,userPin={},res={}", userPin, res);
                        if (res) {
                            patientInfoResult.setPatientId(patientInfoDTO.getPatientId());
                            //极速电话提单时新建患者需要显示电话
                            patientInfoResult.setPhone(patientInfoDTO.getPhone());
                        } else {
                            patientInfoResult.setPatientId(-1L);
                        }
                    }
                }
            }

            //如果没匹配到，则新增患者
            if (!flag) {
                IntHosPatientInfoDTO intHosPatientInfoDTOResult = patientHealthRecordRpc.savePatientInfo(patientInfoDTO);
                logger.info("PatientHealthFileServiceImpl-->upOrInsertPatientInfo,userPin={},intHosPatientInfoDTOResult={}", userPin, JsonUtil.toJSONString(intHosPatientInfoDTOResult));
                patientInfoResult.setPatientId(intHosPatientInfoDTOResult.getPatientId());
                //极速电话提单时新建患者需要显示电话
                patientInfoResult.setPhone(intHosPatientInfoDTOResult.getPhone());
            }
        }
        return patientInfoResult;
    }

    @Override
    public PatientInfoDetailDTO upOrInsertPatientInfoV2(String userPin, PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException {
        logger.info("PatientHealthFileServiceImpl-->upOrInsertPatientInfoV2,userPin={},patientInfoListItemDTO={}", userPin, JsonUtil.toJSONString(patientInfoDetailDTO));
        PatientInfoDetailDTO patientInfoDetailDTOReturn = new PatientInfoDetailDTO();
        PatientBaseInfoParam patientBaseInfoParam = buildPatientInfoDTOV2(patientInfoDetailDTO);
        logger.info("PatientHealthFileServiceImpl#upOrInsertPatientInfoV2 patientBaseInfoParam={}",JsonUtil.toJSONString(patientBaseInfoParam));
        if (patientInfoDetailDTO.getPatientId() != null && patientInfoDetailDTO.getPatientId() > 0) {
            //更新健康档案
            modifyPatientInfo(patientInfoDetailDTO,patientBaseInfoParam,patientInfoDetailDTOReturn);
        } else {
            List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
            //是否是修改患者档案 true是修改  false不是修改
            boolean isModifyPatientInfo = false;
            if (CollectionUtil.isNotEmpty(patientBaseInfoDTOS)) {
                for (PatientBaseInfoDTO patientBaseInfoDTO : patientBaseInfoDTOS) {
                    if (patientBaseInfoDTO.getPatientName().equals(patientBaseInfoParam.getPatientName()) &&
                            patientBaseInfoDTO.getUserPin().equals(patientBaseInfoParam.getUserPin()) &&
                            checkPhone(patientBaseInfoDTO,patientBaseInfoParam)) {
                        isModifyPatientInfo = true;
                        patientBaseInfoParam.setPatientId(patientBaseInfoDTO.getPatientId());
                        //更新健康档案
                        modifyPatientInfo(patientInfoDetailDTO,patientBaseInfoParam,patientInfoDetailDTOReturn);
                        break;
                    }
                }
            }

            //如果没匹配到，则新增患者
            if (!isModifyPatientInfo) {
                addPatientInfo(patientInfoDetailDTO,patientBaseInfoParam,patientInfoDetailDTOReturn);
            }
        }

        //孕产妈妈 心理咨询场景，保存孕产阶段
        if (Objects.nonNull(patientInfoDetailDTO.getPregnantStage())){
            savePatientPregnantStage(patientInfoDetailDTO,patientInfoDetailDTOReturn);
        }

        logger.info("PatientHealthFileServiceImpl#upOrInsertPatientInfoV2 patientInfoDetailDTOReturn={}",JsonUtil.toJSONString(patientInfoDetailDTOReturn));
        return patientInfoDetailDTOReturn;
    }

    /**
     * 保存孕产阶段
     * @param patientInfoDetailDTO
     */
    private void savePatientPregnantStage(PatientInfoDetailDTO patientInfoDetailDTO,PatientInfoDetailDTO patientInfoDetailDTOReturn) {
        com.jd.health.patient.param.PatientTagInfoParam patientTagInfoParam = new com.jd.health.patient.param.PatientTagInfoParam();
        patientTagInfoParam.setPatientId(patientInfoDetailDTOReturn.getPatientId());
        patientTagInfoParam.setUserPin(patientInfoDetailDTO.getUserPin());
        patientTagInfoParam.setDictionaryId(patientInfoDetailDTO.getPregnantStage());
        patientTagInfoExportServiceRpc.savePatientTagInfo(Arrays.asList(patientTagInfoParam));
    }

    /**
     * 更新健康档案抽离的方法
     * @param patientInfoDetailDTO
     * @param patientBaseInfoParam
     * @param patientInfoDetailDTOReturn
     */
    private void  modifyPatientInfo (PatientInfoDetailDTO patientInfoDetailDTO,PatientBaseInfoParam patientBaseInfoParam,PatientInfoDetailDTO patientInfoDetailDTOReturn){
        com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> result = null;
        //有证件号就是是实名  或者realNameCheck为1时强校验 微信小程序诊后服务中心在用
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum()) || Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())){
            result = patientInfoCommandExportServiceRpc.updatePatientInfo(patientBaseInfoParam);
        }else {
            result = patientInfoCommandExportServiceRpc.updatePatientBasicInfo(patientBaseInfoParam);
        }

        logger.info("PatientHealthFileServiceImpl#upOrInsertPatientInfoV2,userPin={},result={}", patientBaseInfoParam.getUserPin(), JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            patientInfoDetailDTOReturn.setPatientId(patientBaseInfoParam.getPatientId());
            //极速电话提单时新建患者需要显示电话
            patientInfoDetailDTOReturn.setPhone(patientBaseInfoParam.getPhone());
        } else {
            String code = result.getCode();
            String msg = result.getMsg();
            throw BusinessException.asBusinessException(new ErrorCode() {
                @Override
                public String getCode() {
                    return code;
                }

                @Override
                public String getDescription() {
                    return msg;
                }
            });
        }
    }

    /**
     * 新增患者档案抽离的方法
     * @param patientInfoDetailDTO
     * @param patientBaseInfoParam
     * @param patientInfoDetailDTOReturn
     */
    private void  addPatientInfo (PatientInfoDetailDTO patientInfoDetailDTO,PatientBaseInfoParam patientBaseInfoParam,PatientInfoDetailDTO patientInfoDetailDTOReturn){
        com.jd.medicine.b2c.base.export.domain.JsfResult<PatientBaseInfoDTO> result = null;
        //有证件号就是是实名  或者realNameCheck为1时强校验 微信小程序诊后服务中心在用
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum()) || Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck())) {
            result = patientInfoCommandExportServiceRpc.savePatientInfo(patientBaseInfoParam);
        } else {
            result = patientInfoCommandExportServiceRpc.savePatientBasicInfo(patientBaseInfoParam);
        }

        if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null) {
            patientInfoDetailDTOReturn.setPatientId(result.getData().getPatientId());
            //极速电话提单时新建患者需要显示电话
            patientInfoDetailDTOReturn.setPhone(patientBaseInfoParam.getPhone());
        }else {
            String code = result.getCode();
            String msg = result.getMsg();
            throw BusinessException.asBusinessException(new ErrorCode() {
                @Override
                public String getCode() {
                    return code;
                }

                @Override
                public String getDescription() {
                    return msg;
                }
            });
        }
    }



    private Boolean checkPhone(PatientBaseInfoDTO patientBaseInfoDTO,PatientBaseInfoParam patientBaseInfoParam){

        String phoneEncrypted = patientBaseInfoDTO.getPhoneEncrypted();
        if(StringUtil.isNotBlank(phoneEncrypted)){
            String clearPhone = acesDecryptString(phoneEncrypted);
            logger.info("PatientHealthFileServiceImpl#checkPhone clearPhone={},phone={}",clearPhone,patientBaseInfoParam.getPhone());
            if (clearPhone.equals(patientBaseInfoParam.getPhone())) {
                logger.info("PatientHealthFileServiceImpl#checkPhone clearPhone={}",clearPhone);
                return true;
            }
        }
        return false;
    }


    @Override
    public PatientInfoListItemDTO getDuplicatePatientInfo(String userPin, PatientInfoListItemDTO patientInfoListItemDTO) {
        IntHosPatientInfoDTO patientInfoDTO = convertToIntHosPatientInfoDTO(patientInfoListItemDTO, userPin);
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        PatientInfoListItemDTO patientInfoResult = new PatientInfoListItemDTO();
        if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS)) {

            for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                if (intHosPatientInfoDTO.getPatientName().equals(patientInfoDTO.getPatientName()) &&
                        intHosPatientInfoDTO.getPhone().equals(patientInfoDTO.getPhone())) {
                    if (intHosPatientInfoDTO.getVerifyStatus() == 3) {
                        patientInfoResult.setPatientId(intHosPatientInfoDTO.getPatientId());
                    }
                }
            }
        }
        return patientInfoResult;
    }

    @Override
    public UserBasicInfoDTO getUserBasicInfoByPin(String userPin) {
        UserBasicInfoVo userBasicInfoByPin = userInfoSDKService.getUserBasicInfoByPin(userPin, LoadType.COMMON);
        logger.info("PatientHealthFileServiceImpl-->getUserBasicInfoByPin userBasicInfoByPin={}",JsonUtil.toJSONString(userBasicInfoByPin));
        if(userBasicInfoByPin != null){
            UserBasicInfoDTO userBasicInfoDTO = new UserBasicInfoDTO();
            BeanUtil.copyProperties(userBasicInfoByPin,userBasicInfoDTO);
            String countryCodeDeal = countryCodeDeal(userBasicInfoDTO.getCountryCode());
            userBasicInfoDTO.setCountryCodeDeal(countryCodeDeal);
            return userBasicInfoDTO;
        }
        return null;
    }

    /**
     * 手机号国家代码 处理后的，去除了前面的0  如 086 --> 86
     * @param countryCode
     * @return
     */
    public String countryCodeDeal (String countryCode){
        String countryCodeDeal = "";
        char[] chars = countryCode.toCharArray();
        for (int i= 0 ;i< chars.length;i++){
            char aChar = chars[i];
            String string = Character.toString(aChar);
            if(!"0".equals(string)){
                countryCodeDeal = countryCode.substring(i);
                break;
            }

        }
        return countryCodeDeal;
    }



    @Override
    public List<PatientInfoListItemDTO> getPatientInfoListV2(String userPin) {
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = new ArrayList<>();

        if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS)) {
            for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                patientInfoListItemDTOList.add(buildPatientInfoListItemDTO(intHosPatientInfoDTO));
            }
        }

        if(CollectionUtil.isNotEmpty(patientInfoListItemDTOList)){
            //用户隐私设置
            this.setUserPrivacy(patientInfoListItemDTOList, userPin);
        }

        return patientInfoListItemDTOList;
    }

    @Override
    public Boolean deletePatientInfoV2(Long patientId, String userPin, String tenantType) {
        // 构造rpc请求参数
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(userPin);
        intHosPatientInfoDTO.setPatientId(patientId);
        Boolean result = patientHealthRecordRpc.delPatientInfo(intHosPatientInfoDTO);
        return result;
    }

    @Override
    public PidDpinNewDTO queryLatestSession(Long doctorId, String userPin) {


        Boolean sfFirstOrderLimitSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SF_FIRST_ORDER_LIMIT_SWITCH,false);
        if (!sfFirstOrderLimitSwitch) {
            return null;
        }

        //查健康档案列表
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOs = patientHealthRecordRpc.getPatientInfoList(userPin);
        if(CollectionUtil.isEmpty(intHosPatientInfoDTOs)){
            logger.info("PatientHealthFileServiceImpl queryLatestSession intHosPatientInfoDTOs is null userPin={}",userPin);
            return null;
        }
        List<Long> pidList= new ArrayList<>();
        for (IntHosPatientInfoDTO patientBaseInfoDTO : intHosPatientInfoDTOs) {
            pidList.add(patientBaseInfoDTO.getPatientId());
        }

        DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
        clientParam.setDoctorId(doctorId);
        clientParam.setBusinessMode(BusinessModeEnum.PUBLIC_DOMAIN.getCode());
        clientParam.setStatus(-1);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(clientParam, new NhpClientInfo());
        if(doctorBaseInfoClientDTO == null){
            return null;
        }

        //查会话信息
        PidDpinNewDTO batchRelationNew = imDiagQueryExportRpc.getBatchRelation(userPin, doctorBaseInfoClientDTO.getPin(), pidList);
        return batchRelationNew;
    }

    private void setUserPrivacy(List<PatientInfoListItemDTO> list, String userPin) {
        if (list != null && list.size() > 0) {
            Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);

            for (PatientInfoListItemDTO item : list) {
                //敏感数据打码
                item.setIdCardNum(MaskUtil.maskIdCardNum(item.getPatientName()));

                //用户隐私设置
                if (!res) {
                    item.setPatientName(MaskUtil.maskPrivacyName(item.getPatientName()));
                }
            }
        }
    }

    /**
     * 通过 IntHosPatientInfoDTO 对象构造 PatientInfoListItemDTO 对象 收敛返回字段
     *
     * @param intHosPatientInfoDTO
     * @return PatientInfoListItemDTO
     */
    private PatientInfoListItemDTO buildPatientInfoListItemDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        PatientInfoListItemDTO patientInfoListItemDTO = new PatientInfoListItemDTO();
        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoListItemDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoListItemDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoListItemDTO.setPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setMaskPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setIdCardNum(intHosPatientInfoDTO.getIdCardNum());
        patientInfoListItemDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus()); //实名认证是否通过
        //和患者关系  1.本人2.家庭成员3.亲戚4.朋友5.其他
        patientInfoListItemDTO.setRelation(intHosPatientInfoDTO.getRelation());
        if (intHosPatientInfoDTO.getBirthday() != null){
            Date date = DateUtil.parseDateWithPatterns(intHosPatientInfoDTO.getBirthday(), DiagOrderConstants.PATIENTINFO_BIRTHDAY_STYLE);
            patientInfoListItemDTO.setBirthday(DateUtil.formatDate(date,"yyyy-MM-dd HH:mm:ss"));
        }
        logger.info("->buildPatientInfoListItemDTO-构建患者信息对象 patientInfo={}", JsonUtil.toJSONString(patientInfoListItemDTO));
        return patientInfoListItemDTO;
    }

    private IntHosPatientInfoDTO convertToIntHosPatientInfoDTO(PatientInfoListItemDTO patientInfoListItemDTO, String userPin) {

        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setPatientId(patientInfoListItemDTO.getPatientId());
        intHosPatientInfoDTO.setPatientName(patientInfoListItemDTO.getPatientName());
        intHosPatientInfoDTO.setBirthday(patientInfoListItemDTO.getBirthday());
        intHosPatientInfoDTO.setSex(patientInfoListItemDTO.getSex());
        intHosPatientInfoDTO.setPhone(patientInfoListItemDTO.getPhone());
        intHosPatientInfoDTO.setUserPin(userPin);
        // 填充患者来源，1:自建 4:好大夫，默认 1
        intHosPatientInfoDTO.setSource(1);
        intHosPatientInfoDTO.setRelation(patientInfoListItemDTO.getRelation());
        //如果前端不传手机号时，通过用户组查询该用户下的手机号
        if (StringUtil.isBlank(intHosPatientInfoDTO.getPhone())) {
            UserBasicInfoVo userBasicInfoByPin = userInfoSDKService.getUserBasicInfoByPin(intHosPatientInfoDTO.getUserPin(), LoadType.COMMON);
            //当查询用户组未查询到数据时，提示让用户输入手机号
            if (userBasicInfoByPin == null || StringUtil.isBlank(userBasicInfoByPin.getMobile())) {
                throw new BusinessException(AppBusinessErrorCode.HR_CELLPHONE_CANNOT_EMPTY);
            }
            intHosPatientInfoDTO.setPhone(userBasicInfoByPin.getMobile());
        } else {
            // 解密手机号
            if (!StringUtil.isBlank(intHosPatientInfoDTO.getPhone())) {
                String clearPhoneNo = GwSecureTransportUtil.decryptMobilePhoneNo(intHosPatientInfoDTO.getPhone());
                if (StringUtil.isBlank(clearPhoneNo)) {
                    logger.warn("PatientHealthRecordGwServiceImpl-->convertToIntHosPatientInfoDTO|手机号解密失败或未填写手机号");
                }
                intHosPatientInfoDTO.setPhone(clearPhoneNo);
            }
        }

        String idCardNum = intHosPatientInfoDTO.getIdCardNum();
        if (StringUtil.isNotEmpty(idCardNum)){
            idCardNum = GwSecureTransportUtil.decryptCardNo(idCardNum);
            if (StringUtil.isBlank(idCardNum)) {
                logger.warn("PatientHealthRecordGwServiceImpl-->convertToIntHosPatientInfoDTO|身份证号解密失败或未填写未填写");
            }
            intHosPatientInfoDTO.setIdCardNum(idCardNum);
        }
        //校验打开，必传身份证号
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_VERIFYIDCARDINFO_SWITCH, false)
                && StringUtil.isEmpty(idCardNum)) {
            //认证失败,返回"请填写正确的身份证号（儿童请填写监护人姓名和身份证号）"
            throw new BusinessException(AppBusinessErrorCode.PATIENT_VERIFYIDCARDINFO_FAIL);
        }
        //实名认证+生日、性别转换
        if (StringUtil.isNotEmpty(idCardNum) && !idCardNum.contains("*")) {
            //TODO 实名认证
            if (!patientHealthRecordRpc.verifyIdCardInfo(idCardNum, intHosPatientInfoDTO.getPatientName())) {
                //认证失败,返回"请填写正确的身份证号（儿童请填写监护人姓名和身份证号）"
                throw new BusinessException(AppBusinessErrorCode.PATIENT_VERIFYIDCARDINFO_FAIL);
            }
            //TODO 身份证号换性别、生日
            intHosPatientInfoDTO.setSex(PatientAgeUtil.getSexByIdCardNum(idCardNum));
            Date birthday = PatientAgeUtil.getBirthdayByIdCardNum(idCardNum);
            if (birthday != null) {
                intHosPatientInfoDTO.setBirthday(DateUtil.formatDate(birthday, "yyyy-MM-dd"));
            }
        }

        PatientVerifyUtil.checkPatientInfo(intHosPatientInfoDTO);

        return intHosPatientInfoDTO;
    }

    private void handlePatientName(PatientInfoListItemDTO patientInfoListItemDTO, String userPin) {
        logger.info("PatientHealthFileServiceImpl-->handlePatientName-->infoDTO|before:{}", JsonUtil.toJSONString(patientInfoListItemDTO));
        try {
            String patientName = patientInfoListItemDTO.getPatientName();
            if (StringUtil.isNoneEmpty(patientName) && patientName.contains("*") && StringUtil.isNoneEmpty(userPin) && patientInfoListItemDTO.getPatientId() != null) {
                IntHosPatientInfoDTO intHosPatientInfoDTO = patientHealthRecordRpc.getPatientDetailByPatientId(patientInfoListItemDTO.getPatientId(), userPin);
                if (intHosPatientInfoDTO != null && StringUtil.isNoneEmpty(intHosPatientInfoDTO.getPatientName())) {
                    patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
                }
            }
        } catch (Exception e) {
            logger.error("PatientHealthFileServiceImpl-->handlePatientName|error:", e);
        }
        logger.info("PatientHealthFileServiceImpl-->handlePatientName-->infoDTO|end:{}", JsonUtil.toJSONString(patientInfoListItemDTO));
    }

    /**
     * 之前有问题的接口，降级走这个处理。
     * 医生是否展示 便捷复诊服务
     * 患者档案信息集合
     * 查该患者pin与医生有过已完成的问诊单
     * case1 若没有，则不展示入口
     * case2 若有，查有过问诊单的pid是否都在健康档案中存在
     * case2-1 若没有一个存在，则不展示
     * case2-2 若有部分存在或都存在，则展示
     */
    private List<IntHosPatientInfoDTO> getDoctorAndUserIntHosPatientInfo(Long doctorId, String userPin) {
        QueryEsListParam queryEsListParam = buildQueryEsListParam(doctorId, userPin);
        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        List<QueryDiagListDTO> queryDiagListDTOPaginationData = queryDiagListDTOPagination.getData();
        logger.info("PatientHealthFileServiceImpl-->getDoctorAndUserIntHosPatientInfo,queryDiagListDTOPaginationData={}", JsonUtil.toJSONString(queryDiagListDTOPaginationData));
        //最近有过问诊的pid
        Long firstPid;
        List<IntHosPatientInfoDTO> patientInfoListByPatientIds = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(queryDiagListDTOPaginationData)) {
            //最近一年存在问诊的pid。
            Set<Long> pidSet = new HashSet<>();
            //返回问诊单列表已按时间倒序
            //设置最近的问诊单id
            firstPid = queryDiagListDTOPaginationData.get(0).getPatientId();
            for (QueryDiagListDTO queryDiagListDTOPaginationDatum : queryDiagListDTOPaginationData) {
                Long patientId = queryDiagListDTOPaginationDatum.getPatientId();
                pidSet.add(patientId);
            }
            if (CollectionUtil.isNotEmpty(pidSet)) {
                //查患者健康档案
                patientInfoListByPatientIds = patientHealthRecordRpc.getPatientInfoList(userPin);
                if (patientInfoListByPatientIds == null) {
                    return new ArrayList<>();
                }
                //过滤问诊pid，返回最近一年存在问诊的pid 存在患者档案的
                patientInfoListByPatientIds = patientInfoListByPatientIds.stream().filter(patientInfo -> pidSet.contains(patientInfo.getPatientId())).collect(Collectors.toList());
                //调整顺序 最近有过问诊的pid 提前
                patientInfoListByPatientIds = moveTopItem(patientInfoListByPatientIds, firstPid);
                logger.info("DoctorBaseInfoServiceImpl-->getDoctorAndUserIntHosPatientInfo,firstPid={} ,pidSet={},patientInfoListByPatientIds={}", firstPid, JsonUtil.toJSONString(pidSet), JsonUtil.toJSONString(patientInfoListByPatientIds));
                return patientInfoListByPatientIds;
            }
        }
        return patientInfoListByPatientIds;
    }

    /**
     * 更换问诊接口
     * 医生是否展示 便捷复诊服务
     * 患者档案信息集合
     * 查该患者pin与医生有过已完成的问诊单
     * case1 若没有，则不展示入口
     * case2 若有，查有过问诊单的pid是否都在健康档案中存在
     * case2-1 若没有一个存在，则不展示
     * case2-2 若有部分存在或都存在，则展示
     */
    private List<IntHosPatientInfoDTO> upgradeGetDoctorAndUserIntHosPatientInfo(Long doctorId, String userPin) {
        QueryDoctorUserRelationParam queryDoctorUserRelationParam = new QueryDoctorUserRelationParam();
        queryDoctorUserRelationParam.setDoctorId(doctorId);
        queryDoctorUserRelationParam.setUserPin(userPin);
        Integer examineMinutelyCheckTime = duccUtil.getIntegerConfig(DuccResource.DOCTOR_CONFIG, "examineMinutely_check_time", -3);
        queryDoctorUserRelationParam.setMinCreated(FrontDateUtil.monthOffsets(new Date(), examineMinutelyCheckTime));
        queryDoctorUserRelationParam.setMaxCreated(new Date());
        List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = diagInfoQueryExportRpc.queryDoctorUserRelations(queryDoctorUserRelationParam);
        logger.info("PatientHealthFileServiceImpl->upgradeGetDoctorAndUserIntHosPatientInfo->diagDoctorUserRelationInfos={}", JsonUtil.toJSONString(diagDoctorUserRelationInfos));
        //最近有过问诊的pid
        Long firstPid;
        List<IntHosPatientInfoDTO> patientInfoListByPatientIds = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(diagDoctorUserRelationInfos)) {
            Set<Long> pidSet = new HashSet<>();
            //返回问诊单列表已按时间倒序
            //设置最近的问诊单id
            firstPid = diagDoctorUserRelationInfos.get(0).getPatientId();
            for (DiagDoctorUserRelationInfo queryDiagListDTOPaginationDatum : diagDoctorUserRelationInfos) {
                Long patientId = queryDiagListDTOPaginationDatum.getPatientId();
                pidSet.add(patientId);
            }
            if (CollectionUtil.isNotEmpty(pidSet)) {
                //查患者健康档案
                patientInfoListByPatientIds = patientHealthRecordRpc.getPatientInfoList(userPin);
                if (patientInfoListByPatientIds == null) {
                    return new ArrayList<>();
                }
                //过滤问诊pid，返回最近一年存在问诊的pid 存在患者档案的
                patientInfoListByPatientIds = patientInfoListByPatientIds.stream().filter(patientInfo -> pidSet.contains(patientInfo.getPatientId())).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(patientInfoListByPatientIds)) {
                    logger.info("PatientHealthFileServiceImpl->upgradeGetDoctorAndUserIntHosPatientInfo->查询到的问诊单里患者id可能被删除了");
                }
                //调整顺序 最近有过问诊的pid 提前
                patientInfoListByPatientIds = moveTopItem(patientInfoListByPatientIds, firstPid);
                logger.info("PatientHealthFileServiceImpl->upgradeGetDoctorAndUserIntHosPatientInfo->firstPid={} ,pidSet={},patientInfoListByPatientIds={}", firstPid, JsonUtil.toJSONString(pidSet), JsonUtil.toJSONString(patientInfoListByPatientIds));
                return patientInfoListByPatientIds;
            }
        }
        return patientInfoListByPatientIds;
    }

    /**
     * 最近问诊单 移动到顶部
     * @param patientInfoDTOs
     * @return
     */
    public List<IntHosPatientInfoDTO> moveTopItem(List<IntHosPatientInfoDTO> patientInfoDTOs, Long firstPid) {
        int replaceIndex = 0;
        if (CollectionUtil.isEmpty(patientInfoDTOs)) {
            return patientInfoDTOs;
        }
        for (int index = 0; index < patientInfoDTOs.size(); index++) {
            if (firstPid != null && firstPid.equals(patientInfoDTOs.get(index).getPatientId())) {
                replaceIndex = index;
                break;
            }
        }
        //替换位置到顶部
        Collections.swap(patientInfoDTOs, 0, replaceIndex);
        return patientInfoDTOs;
    }

    private QueryEsListParam buildQueryEsListParam(Long doctorId, String userPin) {
        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setDoctorId(doctorId);
        queryEsListParam.setUserPin(userPin);
        //默认查询近一年数据
        queryEsListParam.setMinCreated(FrontDateUtil.dayOffsets(new Date(), -1));
        queryEsListParam.setMaxCreated(new Date());
        //查询 订单状态已完成订单 做配置 目前只有已完成的 11
        List<Integer> diagStatusList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_DIAG_STATUS, Integer.class);
        queryEsListParam.setDiagnoseStatus(diagStatusList);
        queryEsListParam.setPageSize(DoctorDetailConstant.NETHP_DIAG_INFO_MAX_PAGE_MAX);
        queryEsListParam.setPageIndex(DoctorDetailConstant.NETHP_DIAG_INFO_MAX_PAGE_INDEX);
        return queryEsListParam;
    }


    /**
     * 设置线下就诊记录
     * @param patientInfoDetailDTO
     */
    public void setFrontOfflineMedicalDiseaseDTO(PatientInfoDetailDTO patientInfoDetailDTO, String userPin) {
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.OLD_RECORD_SEND_MSG_SWITCH_2, false)) {
            PatientDiagRecordInfoParam patientDiagRecordInfoParam = new PatientDiagRecordInfoParam();
            patientDiagRecordInfoParam.setPatientPin(userPin);
            patientDiagRecordInfoParam.setPatientId(patientInfoDetailDTO.getPatientId());
            List<Integer> dataSourceList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_RECORD_INFO_DATA_SOURCE_LIST, Integer.class);
            if(CollectionUtil.isNotEmpty(dataSourceList)) {
                patientDiagRecordInfoParam.setDataSourceSet(new HashSet<>(dataSourceList));
            }
            List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(patientDiagRecordInfoParam);
            if (CollectionUtil.isNotEmpty(patientDiagRecordInfoDTOList)) {
                patientInfoDetailDTO.setHaveOfflineMedicalRecords(true);
            } else {
                patientInfoDetailDTO.setHaveOfflineMedicalRecords(false);
            }
            return;
        }


        OfflineMedicalQueryDiseaseListParam param = new OfflineMedicalQueryDiseaseListParam();
        List<Long> patientIds = new ArrayList<>();
        patientIds.add(patientInfoDetailDTO.getPatientId());
        param.setPatientIds(patientIds);

        Map<Long, List<OfflineMedicalRecordsDTO>> longListMap = offlineMedicalQueryExportRpc.queryDiseaseListByPatientIdList(param);

        if (longListMap == null) {
            logger.info("PatientHealthFileServiceImpl-->setFrontOfflineMedicalDiseaseDTO longListMap == null");
            patientInfoDetailDTO.setHaveOfflineMedicalRecords(false);
            return;
        }

        List<OfflineMedicalRecordsDTO> offlineMedicalRecordsDTOS = longListMap.get(patientInfoDetailDTO.getPatientId());
        if (CollectionUtils.isEmpty(offlineMedicalRecordsDTOS)) {
            logger.info("PatientHealthFileServiceImpl-->setFrontOfflineMedicalDiseaseDTO offlineMedicalRecordsDTOS == null");
            patientInfoDetailDTO.setHaveOfflineMedicalRecords(false);
            return;
        }
        patientInfoDetailDTO.setHaveOfflineMedicalRecords(true);
    }


    /**
     * 修改患者档案
     * @param map
     * @return
     */
    private Boolean updateOldPatientInfoUnit(Map map) {
        Result response = patientHealthRecordGwExportService.modifyPatientInfoUnit(map);
        if (response != null && response.getCode().equals(SUCCESS_CODE) && response.getData() != null) {
            return true;
        }
        return false;
    }

    /**
     * 组装疾病标签
     *
     * @param intHosPatientInfoDTO
     * @return
     */
    private List<PatientTagInfoParam> builderDiseaseTag(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        String ownIllHistory = intHosPatientInfoDTO.getOwnIllHistory();
        List<PatientTagInfoParam> diseaseTagList = new ArrayList<>();
        if (org.springframework.util.StringUtils.isEmpty(ownIllHistory)) {
            return diseaseTagList;
        }
        String[] diseaseSplit = ownIllHistory.split(",");
        for (String dictionaryId : diseaseSplit) {
            PatientTagInfoParam label = new PatientTagInfoParam();
            label.setUserPin(intHosPatientInfoDTO.getUserPin());
            label.setPatientId(intHosPatientInfoDTO.getPatientId());
            label.setDictionaryId(Long.valueOf(dictionaryId));
            label.setChannel(3);
            diseaseTagList.add(label);
        }
        if (!org.springframework.util.StringUtils.isEmpty(intHosPatientInfoDTO.getOwnIllHistoryOther())) {
            PatientTagInfoParam label = new PatientTagInfoParam();
            label.setUserPin(intHosPatientInfoDTO.getUserPin());
            label.setPatientId(intHosPatientInfoDTO.getPatientId());
            label.setDictionaryId(Long.valueOf(OTHER_TAG_DICTIONARY_ID));
            label.setChannel(3);
            label.setValue(intHosPatientInfoDTO.getOwnIllHistoryOther());
            diseaseTagList.add(label);
        }
        return diseaseTagList;
    }

    /**
     * 保存患者标签
     *
     * @param intHosPatientInfoDTO
     */
    private void saveDiseaseTag(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        List<PatientTagInfoParam> tagInfoParamList = builderDiseaseTag(intHosPatientInfoDTO);
        if (CollectionUtils.isEmpty(tagInfoParamList)) {
            return;
        }
        patientHealthRecordRpc.updatePatientDiseaseTag(tagInfoParamList);
    }

    /**
     * 将网关请求参数转换为对象 IntHosPatientInfoDTO
     *
     * @param gwRequestBody
     * @return IntHosPatientInfoDTO
     */
    private IntHosPatientInfoDTO analyticIntHosPatientInfoDTO(String gwRequestBody) {
        try {
            IntHosPatientInfoDTO intHosPatientInfoDTO = JsonUtil.parseObject(gwRequestBody, IntHosPatientInfoDTO.class);
            logger.info("PatientHealthFileServiceImpl-->analyticIntHosPatientInfoDTO|result:{}", JsonUtil.toJSONString(intHosPatientInfoDTO));
            return intHosPatientInfoDTO;
        } catch (Exception e) {
            logger.error("PatientHealthFileServiceImpl-->analyticIntHosPatientInfoDTO|error", e);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
    }

    /**
     * 与rpc提供者沟通，修改患者信息时，这里只对参数进行判空校验
     *
     * @param intHosPatientInfoDTO
     */
    private void checkIntHosPatientInfoDTOForUpdatePatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        if (intHosPatientInfoDTO == null ||
                intHosPatientInfoDTO.getRelation() == null) {
            throw new BusinessException(AppBusinessErrorCode.HR_RELATION_CANNOT_EMPTY);
        }
        if (StringUtil.isBlank(intHosPatientInfoDTO.getPatientName())) {
            throw new BusinessException(AppBusinessErrorCode.HR_NAME_CANNOT_EMPTY);
        }
        if (intHosPatientInfoDTO.getSex() == null) {
            throw new BusinessException(AppBusinessErrorCode.HR_SEX_CANNOT_EMPTY);
        }
        if (StringUtil.isBlank(intHosPatientInfoDTO.getBirthday())) {
            throw new BusinessException(AppBusinessErrorCode.HR_BIRTHDAY_CANNOT_EMPTY);
        }
        if (StringUtil.isBlank(intHosPatientInfoDTO.getPhone())) {
            throw new BusinessException(AppBusinessErrorCode.HR_CELLPHONE_CANNOT_EMPTY);
        }
    }


    PatientInfoDTO buildPatientInfoDTO(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException {
        PatientInfoDTO patientInfoDTO = new PatientInfoDTO();
        patientInfoDTO.setPatientId(patientInfoDetailDTO.getPatientId());

        if (StringUtil.isNotBlank(patientInfoDetailDTO.getUserPin())) {
            patientInfoDTO.setUserPin(patientInfoDetailDTO.getUserPin());
        }
        //根据租户获取venderId
        String tenantId = getVenderIdByTenantType(patientInfoDetailDTO.getTenantType());
        patientInfoDTO.setTenantId(tenantId);
        if (isNotContainStar(patientInfoDetailDTO.getPatientName())) {
            patientInfoDTO.setPatientName(patientInfoDetailDTO.getPatientName());
        }
        if (patientInfoDetailDTO.getSex() != null) {
            patientInfoDTO.setSex(patientInfoDetailDTO.getSex());
        }

        if (StringUtil.isNotBlank(patientInfoDetailDTO.getBirthday())) {
            patientInfoDTO.setBirthday(FrontDateUtil.getDateFromString(patientInfoDetailDTO.getBirthday()));
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getHeight()) && !STRING_NULL.equals(patientInfoDetailDTO.getHeight())) {
            patientInfoDTO.setHeight(Double.valueOf(patientInfoDetailDTO.getHeight()));
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getWeight()) && !STRING_NULL.equals(patientInfoDetailDTO.getWeight())) {
            patientInfoDTO.setWeight(Double.valueOf(patientInfoDetailDTO.getWeight()));
        }
        if (patientInfoDetailDTO.getMarried() != null) {
            patientInfoDTO.setMaritalStatus(patientInfoDetailDTO.getMarried());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getPhone())) {
            // 手机号 加密
            String clearPhoneNo = GwSecureTransportUtil.decryptMobilePhoneNo(patientInfoDetailDTO.getPhone());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearPhoneNo:{}", clearPhoneNo);
            if (isNotContainStar(clearPhoneNo)) {
                String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(clearPhoneNo, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientInfoDTO.setPhoneEncrypt(phoneEncrypt);
            } else {
                String encryptPhone = patientInfoDetailDTO.getEncryptPhone();
                String aces = acesDecryptString(encryptPhone);
                logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearPhoneNo aces:{}", aces);
                String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(aces, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientInfoDTO.setPhoneEncrypt(phoneEncrypt);

            }
        } else if (Integer.valueOf("1").equals(patientInfoDetailDTO.getCheckPhone())) {
            // 如果不传则查询用户pin绑定的手机号
            String userPhone = nethpDiagInfoRpc.getMobileByPin(patientInfoDetailDTO.getUserPin());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO->userPhone={}", userPhone);
            if (StringUtil.isEmpty(userPhone)) {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_PHONE_ERROR);
            }
            String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(userPhone, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO->phoneEncrypt={}", phoneEncrypt);
            patientInfoDTO.setPhoneEncrypt(phoneEncrypt);
        }
        if (patientInfoDetailDTO.getRelation() != null) {
            patientInfoDTO.setRelation(patientInfoDetailDTO.getRelation());
        }
        if (patientInfoDetailDTO.getBloodGroup() != null) {
            patientInfoDTO.setBloodGroup(patientInfoDetailDTO.getBloodGroup());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getNationCode())) {
            patientInfoDTO.setNationCode(patientInfoDetailDTO.getNationCode());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getRegionAddress())) {
            patientInfoDTO.setRegionAddress(patientInfoDetailDTO.getRegionAddress());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getCurrentAddress())) {
            patientInfoDTO.setCurrentAddress(patientInfoDetailDTO.getCurrentAddress());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getOccupation())) {
            patientInfoDTO.setOccupation(patientInfoDetailDTO.getOccupation());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getJobCompany())) {
            patientInfoDTO.setJobCompany(patientInfoDetailDTO.getJobCompany());
        }
        if (patientInfoDetailDTO.getSource() != null) {
            patientInfoDTO.setChannel(patientInfoDetailDTO.getSource());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getUserPin())) {
            patientInfoDTO.setCreateUser(patientInfoDetailDTO.getUserPin());
            patientInfoDTO.setUpdateUser(patientInfoDetailDTO.getUserPin());
        }

        PatientCertDTO patientCertDTO = new PatientCertDTO();
        patientCertDTO.setTenantId(tenantId);
        if (patientInfoDetailDTO.getPatientCertId() != null) {
            patientCertDTO.setPatientCertId(patientInfoDetailDTO.getPatientCertId());
        }

        if (patientInfoDetailDTO.getIdCardType() != null) {
            patientCertDTO.setCertType(patientInfoDetailDTO.getIdCardType());
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum())) {
            // 证件号 加密
            String clearIdCardNum = GwSecureTransportUtil.decryptCardNo(patientInfoDetailDTO.getIdCardNum());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearIdCardNum:{}", clearIdCardNum);
            if (isNotContainStar(clearIdCardNum)) {
                String clearIdCardNumEncrypt = GwSecureTransportUtil.encryptWithRandom(clearIdCardNum, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientCertDTO.setCertNumEncrypt(clearIdCardNumEncrypt);
            } else {
                String idCardEncrypt = patientInfoDetailDTO.getIdCardEncrypt();
                String aces = acesDecryptString(idCardEncrypt);
                logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearIdCardNum aces:{}", aces);
                String clearIdCardNumEncrypt = GwSecureTransportUtil.encryptWithRandom(aces, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientCertDTO.setCertNumEncrypt(clearIdCardNumEncrypt);
            }
        }
        if (StringUtil.isNotBlank(patientInfoDetailDTO.getUserPin())) {
            patientCertDTO.setCreateUser(patientInfoDetailDTO.getUserPin());
            patientCertDTO.setUpdateUser(patientInfoDetailDTO.getUserPin());
        }

        List<PatientCertDTO> list = new ArrayList();
        list.add(patientCertDTO);
        patientInfoDTO.setPatientCerts(list);
        return patientInfoDTO;
    }


    PatientBaseInfoParam buildPatientInfoDTOV2(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException {
        PatientBaseInfoParam patientBaseInfoParam = new PatientBaseInfoParam();
        patientBaseInfoParam.setPatientId(patientInfoDetailDTO.getPatientId());

        /**
         * 默认不强制实名认证，但主数据侧也会进行实名认证，失败与否不会影响业务
         * 主数据侧只会对证件类型是身份证的证件进行实名认证，经和主数据侧确认 若无特殊要求 forceIdentify 让默认传false
         * realNameCheck为1时强校验 微信小程序诊后服务中心在用
         */
        patientBaseInfoParam.setForceIdentify(Integer.valueOf(1).equals(patientInfoDetailDTO.getRealNameCheck()));

        if(StringUtil.isNotBlank(patientInfoDetailDTO.getUserPin())){
            patientBaseInfoParam.setUserPin(patientInfoDetailDTO.getUserPin());
        }

        if(isNotContainStar(patientInfoDetailDTO.getPatientName())){
            patientBaseInfoParam.setPatientName(patientInfoDetailDTO.getPatientName());
        }
        /**
         * 这个地方做个判断 ，把用户姓名*.. 改成明文
         * 这个地方是现有逻辑，绝大部分场景传的都是明文，为了以防有遗漏这个地方暂时保留
         * 后续如果确认不需要时可以去掉
         */
        else {
            if(StringUtil.isNoneEmpty(patientInfoDetailDTO.getPatientName()) && StringUtil.isNoneEmpty(patientInfoDetailDTO.getUserPin()) && patientInfoDetailDTO.getPatientId() != null){
                IntHosPatientInfoDTO intHosPatientInfoDTO = patientHealthRecordRpc.getPatientDetailByPatientId(patientInfoDetailDTO.getPatientId(), patientInfoDetailDTO.getUserPin());
                if (StringUtil.isNoneEmpty(intHosPatientInfoDTO.getPatientName())) {
                    patientBaseInfoParam.setPatientName(intHosPatientInfoDTO.getPatientName());
                }
            }
        }

        if(patientInfoDetailDTO.getSex() != null){
            patientBaseInfoParam.setSex(patientInfoDetailDTO.getSex());
        }

        if(StringUtil.isNotBlank(patientInfoDetailDTO.getBirthday())){
            patientBaseInfoParam.setBirthday(patientInfoDetailDTO.getBirthday());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getHeight()) && !STRING_NULL.equals(patientInfoDetailDTO.getHeight())){
            patientBaseInfoParam.setHeight(patientInfoDetailDTO.getHeight());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getWeight()) && !STRING_NULL.equals(patientInfoDetailDTO.getWeight())){
            patientBaseInfoParam.setWeight(patientInfoDetailDTO.getWeight());
        }
        if(patientInfoDetailDTO.getMarried() != null){
            patientBaseInfoParam.setMarried(patientInfoDetailDTO.getMarried());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getPhone())){
            // 手机号 解密
            String clearPhoneNo = GwSecureTransportUtil.decryptMobilePhoneNo(patientInfoDetailDTO.getPhone());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearPhoneNo:{}", clearPhoneNo);
            if(isNotContainStar(clearPhoneNo)){
                checkPhone(patientInfoDetailDTO,clearPhoneNo);
                String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(clearPhoneNo, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientBaseInfoParam.setPhone(clearPhoneNo);
                patientBaseInfoParam.setPhoneEncrypted(phoneEncrypt);
            }else {
                String encryptPhone = patientInfoDetailDTO.getEncryptPhone();
                String acesClearPhoneNo = acesDecryptString(encryptPhone);
                logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearPhoneNo acesClearPhoneNo:{}", acesClearPhoneNo);
                patientBaseInfoParam.setPhone(acesClearPhoneNo);
                String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(acesClearPhoneNo, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientBaseInfoParam.setPhoneEncrypted(phoneEncrypt);

            }
        }else if (Integer.valueOf("1").equals(patientInfoDetailDTO.getCheckPhone())) {
            // 如果不传则查询用户pin绑定的手机号
            String userPhone = nethpDiagInfoRpc.getMobileByPin(patientInfoDetailDTO.getUserPin());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO->userPhone={}", userPhone);
            if (StringUtil.isEmpty(userPhone)) {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_PHONE_ERROR);
            }
            String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(userPhone, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO->phoneEncrypt={}", phoneEncrypt);
            patientBaseInfoParam.setPhoneEncrypted(phoneEncrypt);
        }
        if(patientInfoDetailDTO.getRelation() != null){
            patientBaseInfoParam.setRelation(patientInfoDetailDTO.getRelation());
        }
        if(patientInfoDetailDTO.getBloodGroup() != null){
            patientBaseInfoParam.setBloodGroup(patientInfoDetailDTO.getBloodGroup());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getNationCode())){
            patientBaseInfoParam.setNationCode(patientInfoDetailDTO.getNationCode());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getRegionAddress())){
            patientBaseInfoParam.setRegionAddress(patientInfoDetailDTO.getRegionAddress());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getCurrentAddress())){
            patientBaseInfoParam.setPostalAddress(patientInfoDetailDTO.getCurrentAddress());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getOccupation())){
            patientBaseInfoParam.setProfession(patientInfoDetailDTO.getOccupation());
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getJobCompany())){
            patientBaseInfoParam.setWorkUnit(patientInfoDetailDTO.getJobCompany());
        }

        patientBaseInfoParam.setChannel(Objects.isNull(patientInfoDetailDTO.getChannel()) ? 3 : patientInfoDetailDTO.getChannel());

        if(StringUtil.isBlank(patientInfoDetailDTO.getPhoneCountryCode())){
            patientBaseInfoParam.setPhoneCountryCode("86");
        }else {
            patientBaseInfoParam.setPhoneCountryCode(patientInfoDetailDTO.getPhoneCountryCode());
        }

        com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO patientCertDTO = new com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO();
        if(patientInfoDetailDTO.getPatientCertId() != null){
            patientCertDTO.setPatientCertId(patientInfoDetailDTO.getPatientCertId());
        }

        /**
         * 患者档案长期发展是要传certType的
         * 目前部分页面没有让用户选证件的功能 此时传的都是身份证 故可以默认设为1
         * 设置1的原因：主数据侧在进行患者档案处理时 若进行实名认证 会校验该字段，没有的话会报错
         *
         */
        patientCertDTO.setCertType(1);
        if(patientInfoDetailDTO.getIdCardType() != null){
            patientCertDTO.setCertType(patientInfoDetailDTO.getIdCardType());
        }

        if(StringUtil.isNotBlank(patientInfoDetailDTO.getIdCardNum())){
            // 证件号 加密
            String clearIdCardNum = GwSecureTransportUtil.decryptCardNo(patientInfoDetailDTO.getIdCardNum());
            logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearIdCardNum:{}", clearIdCardNum);
            if(isNotContainStar(clearIdCardNum)){
                //经和主数据确认  不用传明文证件号
//                patientCertDTO.setCertNum(clearIdCardNum);
                String clearIdCardNumEncrypt = GwSecureTransportUtil.encryptWithRandom(clearIdCardNum, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientCertDTO.setCertNumEncrypted(clearIdCardNumEncrypt);
                restockData(clearIdCardNum,patientBaseInfoParam);
            }else{
                String idCardEncrypt = patientInfoDetailDTO.getIdCardEncrypt();
                String aces = acesDecryptString(idCardEncrypt);
                //经和主数据确认  不用传明文证件号
//                patientCertDTO.setCertNum(aces);
                logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO|clearIdCardNum aces:{}", aces);
                String clearIdCardNumEncrypt = GwSecureTransportUtil.encryptWithRandom(aces, 6, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
                patientCertDTO.setCertNumEncrypted(clearIdCardNumEncrypt);
                /**
                 * 和主数据侧协商 补充下 生日、性别
                 */
                restockData(clearIdCardNum,patientBaseInfoParam);
            }
        }
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getUserPin())){
            patientCertDTO.setCreateUser(patientInfoDetailDTO.getUserPin());
            patientCertDTO.setUpdateUser(patientInfoDetailDTO.getUserPin());
        }
        List<com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO> list = new ArrayList();
        list.add(patientCertDTO);
        patientBaseInfoParam.setPatientCertList(list);

        return patientBaseInfoParam;
    }

    /**
     * 手机号位数校验
     * @param patientInfoDetailDTO
     * @param clearPhoneNo
     */
    public void checkPhone(PatientInfoDetailDTO patientInfoDetailDTO,String clearPhoneNo){
        String phoneCountryCode = patientInfoDetailDTO.getPhoneCountryCode();

        if(StringUtil.isNotBlank(phoneCountryCode) && StringUtil.isNotBlank(clearPhoneNo)){
            if("86".equals(phoneCountryCode)){
                if(clearPhoneNo.length() != 11){
                    logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO checkPhone 手机号码输入错误请重新输入");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.PHONE_ERROR);
                }
            }else {
                if(clearPhoneNo.length() < 6){
                    logger.info("PatientHealthFileServiceImpl-->buildPatientInfoDTO checkPhone 手机号码输入错误请重新输入");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.PHONE_ERROR);
                }
            }
        }
    }

    /**
     * 补充参数
     * @param idCardNum
     * @param patientBaseInfoParam
     */
    public void restockData(String idCardNum,PatientBaseInfoParam patientBaseInfoParam){
        //补充生日、性别
        if (StringUtil.isNotEmpty(idCardNum) && !idCardNum.contains("*")){
            if(patientBaseInfoParam.getSex() == null){
                patientBaseInfoParam.setSex(PatientAgeUtil.getSexByIdCardNum(idCardNum));
            }
            if(StringUtil.isBlank(patientBaseInfoParam.getBirthday())){
                Date birthday = PatientAgeUtil.getBirthdayByIdCardNum(idCardNum);
                if (birthday != null){
                    patientBaseInfoParam.setBirthday(DateUtil.formatDate(birthday,"yyyy-MM-dd"));
                }
            }
        }
    }



    /**
     * aces解密
     * @param plstr
     * @return
     */
    public String acesDecryptString(String plstr) {
        String deStr = plstr;
        String aces_token = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ACES_TOKEN, "");
        if (StringUtil.isBlank(aces_token)) {
            throw new BusinessException(AppBusinessErrorCode.ACES_TOKEN_EXCEPTION);
        }
        JSONObject tokenConfig = JsonUtil.parseObject(aces_token);
        String token = tokenConfig.getString("token");
        if (StringUtil.isBlank(token)) {
            throw new BusinessException(AppBusinessErrorCode.ACES_TOKEN_EXCEPTION);
        }
        TDEClient client;
        try {
            client = TDEClient.getInstance(token, true);
            // 解密得到明文
            deStr = client.decryptString(plstr);
            logger.info("PatientHealthFileServiceImpl-->aces|解密得到的明文deStr:{}", deStr);
        } catch (Exception e) {
            logger.info("PatientHealthFileServiceImpl-->aces|无法解密", e);
            throw new BusinessException(AppBusinessErrorCode.ACES_DECODE_EXCEPTION);
        }
        return deStr;
    }

    public PatientInfoDetailDTO buildPatientInfoDetailDTO(PatientInfoDTO patientInfoDTO) {
        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        patientInfoDetailDTO.setSelfVerifyStatus(patientInfoDTO.getSelfVerifyStatus());
        patientInfoDetailDTO.setSource(patientInfoDTO.getChannel());
        patientInfoDetailDTO.setPatientId(patientInfoDTO.getPatientId());
        patientInfoDetailDTO.setRelation(patientInfoDTO.getRelation());
        patientInfoDetailDTO.setPatientName(patientInfoDTO.getPatientName());
        patientInfoDetailDTO.setAge(patientInfoDTO.getAge());
        patientInfoDetailDTO.setSex(patientInfoDTO.getSex());
        if (patientInfoDTO.getBirthday() != null) {
            patientInfoDetailDTO.setBirthday(FrontDateUtil.getStringFromDate(patientInfoDTO.getBirthday()));
        }

        patientInfoDetailDTO.setPhone(patientInfoDTO.getPhone());
        patientInfoDetailDTO.setMaskPhone(patientInfoDTO.getPhoneMask());
        patientInfoDetailDTO.setEncryptPhone(patientInfoDTO.getPhoneEncrypt());
        if (patientInfoDTO.getHeight() != null) {
            double height = patientInfoDTO.getHeight();
            patientInfoDetailDTO.setHeight((int) height + "");
        }
        if (patientInfoDTO.getWeight() != null) {
            double weight = patientInfoDTO.getWeight();
            patientInfoDetailDTO.setWeight((int) weight + "");
        }
        if (patientInfoDTO.getVerifyStatus() != null) {
            patientInfoDetailDTO.setVerifyStatus(patientInfoDTO.getVerifyStatus());
        }

        patientInfoDetailDTO.setBloodGroup(patientInfoDTO.getBloodGroup());
        patientInfoDetailDTO.setMarried(patientInfoDTO.getMaritalStatus());
        patientInfoDetailDTO.setNationCode(patientInfoDTO.getNationCode());
        patientInfoDetailDTO.setOccupation(patientInfoDTO.getOccupation());
        patientInfoDetailDTO.setJobCompany(patientInfoDTO.getJobCompany());
        patientInfoDetailDTO.setRegionAddress(patientInfoDTO.getRegionAddress());
        patientInfoDetailDTO.setCurrentAddress(patientInfoDTO.getCurrentAddress());

        List<PatientCertDTO> patientCerts = patientInfoDTO.getPatientCerts();
        List<PatientCertsDetailDTO> patientCertsDetailDTOS = buildPatientCertsDetailDTOs(patientCerts);
        patientInfoDetailDTO.setPatientCerts(patientCertsDetailDTOS);
        return patientInfoDetailDTO;
    }

    public PatientInfoDetailDTO buildPatientInfoDetailDTOV2(PatientBaseInfoDTO patientBaseInfoDTO){
        PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();
        patientInfoDetailDTO.setSource(patientBaseInfoDTO.getChannel());
        patientInfoDetailDTO.setPatientId(patientBaseInfoDTO.getPatientId());
        patientInfoDetailDTO.setRelation(patientBaseInfoDTO.getRelation());
        patientInfoDetailDTO.setPatientName(patientBaseInfoDTO.getPatientName());
        patientInfoDetailDTO.setAge(patientBaseInfoDTO.getAge());
        patientInfoDetailDTO.setSex(patientBaseInfoDTO.getSex());
        if (patientBaseInfoDTO.getBirthday() != null) {
            patientInfoDetailDTO.setBirthday(patientBaseInfoDTO.getBirthday());
        }
        patientInfoDetailDTO.setPhone(patientBaseInfoDTO.getPhone());

        patientInfoDetailDTO.setMaskPhone(patientBaseInfoDTO.getPhoneMask());
        patientInfoDetailDTO.setEncryptPhone(patientBaseInfoDTO.getPhoneEncrypted());
        if(StringUtil.isNotBlank(patientInfoDetailDTO.getEncryptPhone())){
            // 先使用aces解密
            try{
                String dePhone = tdeClient.decryptString(patientInfoDetailDTO.getEncryptPhone());
                String phoneEncrypt = GwSecureTransportUtil.encryptWithRandom(dePhone, 6, FrontConstant.GW_RSA_PUBLIC_PATIENT_INFO);
                patientInfoDetailDTO.setGwEncryptPhone(phoneEncrypt);
            }catch (Exception e){
                logger.info("buildPatientInfoDetailDTOV2-->dePhone error",e);
            }
        }
        patientInfoDetailDTO.setHeight(patientBaseInfoDTO.getHeight());
        patientInfoDetailDTO.setWeight(patientBaseInfoDTO.getWeight());
        if(patientBaseInfoDTO.getVerifyStatus() != null){
            patientInfoDetailDTO.setVerifyStatus(patientBaseInfoDTO.getVerifyStatus());
        }

        patientInfoDetailDTO.setBloodGroup(patientBaseInfoDTO.getBloodGroup());
        patientInfoDetailDTO.setMarried(patientBaseInfoDTO.getMarried());
        patientInfoDetailDTO.setNationCode(patientBaseInfoDTO.getNationCode());
        patientInfoDetailDTO.setOccupation(patientBaseInfoDTO.getProfession());
        patientInfoDetailDTO.setJobCompany(patientBaseInfoDTO.getWorkUnit());
        patientInfoDetailDTO.setPermanentAddress(patientBaseInfoDTO.getPermanentAddress());
        patientInfoDetailDTO.setRegionAddress(patientBaseInfoDTO.getRegionAddress());
        patientInfoDetailDTO.setCurrentAddress(patientBaseInfoDTO.getPostalAddress());
        patientInfoDetailDTO.setPhoneCountryCode(patientBaseInfoDTO.getPhoneCountryCode());
        patientInfoDetailDTO.setPhoneCountryName(patientBaseInfoDTO.getPhoneCountryName());
        patientInfoDetailDTO.setPhoneCountryMappingCode(patientBaseInfoDTO.getPhoneCountryMappingCode());
        patientInfoDetailDTO.setRealPatientName(patientBaseInfoDTO.getPatientName());
        List<com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO> patientCerts = patientBaseInfoDTO.getPatientCertList();
        List<PatientCertsDetailDTO> patientCertsDetailDTOS = buildPatientCertsDetailDTOsV2(patientCerts);
        patientInfoDetailDTO.setPatientCerts(patientCertsDetailDTOS);
        return patientInfoDetailDTO;
    }


    public List<PatientCertsDetailDTO> buildPatientCertsDetailDTOs(List<PatientCertDTO> patientCerts){

        List<PatientCertsDetailDTO> patientCertsDetailDTOs = new ArrayList<>();

        if(CollectionUtils.isNotEmpty(patientCerts)){
            for (PatientCertDTO patientCertDTO : patientCerts){
                PatientCertsDetailDTO patientCertsDetailDTO = new PatientCertsDetailDTO();
                patientCertsDetailDTO.setPatientCertId(patientCertDTO.getPatientCertId());
                patientCertsDetailDTO.setPatientId(patientCertDTO.getPatientId());
                patientCertsDetailDTO.setIdCardType(patientCertDTO.getCertType());
                patientCertsDetailDTO.setIdCardNum(patientCertDTO.getCertNum());
                patientCertsDetailDTO.setIdCardNumEncrypt(patientCertDTO.getCertNumEncrypt());
                patientCertsDetailDTO.setIdCardNumMask(patientCertDTO.getCertNumMask());
                patientCertsDetailDTO.setVerifyStatus(patientCertDTO.getVerifyStatus());
                patientCertsDetailDTO.setEffectiveStartDate(patientCertDTO.getEffectiveStartDate());
                patientCertsDetailDTO.setEffectiveEndDate(patientCertDTO.getEffectiveEndDate());
                patientCertsDetailDTO.setCreateUser(patientCertDTO.getCreateUser());
                patientCertsDetailDTO.setUpdateUser(patientCertDTO.getUpdateUser());
                patientCertsDetailDTOs.add(patientCertsDetailDTO);
            }
        }

        return  patientCertsDetailDTOs;
    }

    public List<PatientCertsDetailDTO> buildPatientCertsDetailDTOsV2(List<com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO> patientCerts){

        List<PatientCertsDetailDTO> patientCertsDetailDTOs = new ArrayList<>();

        if(CollectionUtils.isNotEmpty(patientCerts)){
            for (com.jd.pop.patient.client.domain.cert.dto.PatientCertDTO patientCertDTO : patientCerts){
                PatientCertsDetailDTO patientCertsDetailDTO = new PatientCertsDetailDTO();
                patientCertsDetailDTO.setPatientCertId(patientCertDTO.getPatientCertId());
                patientCertsDetailDTO.setPatientId(patientCertDTO.getPatientId());
                patientCertsDetailDTO.setIdCardType(patientCertDTO.getCertType());
                patientCertsDetailDTO.setIdCardNum(patientCertDTO.getCertNum());
                patientCertsDetailDTO.setIdCardNumEncrypt(patientCertDTO.getCertNumEncrypted());
                patientCertsDetailDTO.setIdCardNumMask(patientCertDTO.getCertNumMask());
                patientCertsDetailDTO.setVerifyStatus(patientCertDTO.getVerifyStatus());
                patientCertsDetailDTO.setCreateUser(patientCertDTO.getCreateUser());
                patientCertsDetailDTO.setUpdateUser(patientCertDTO.getUpdateUser());
                patientCertsDetailDTOs.add(patientCertsDetailDTO);
            }
        }

        return patientCertsDetailDTOs;
    }

    /**
     * 根据租户获取venderId
     * @param tenantType
     * @return
     */
    public String getVenderIdByTenantType(String tenantType) {
        //目前患者档案那tenantId 默认让传8888
        String tenantId = "8888";
        if (StringUtil.isNotBlank(tenantType)) {
            String electronicMedicalRecordTenantType = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ELECTRONIC_MEDICAL_RECORD_TENANTTYPE, "");
            if (StringUtil.isNotBlank(electronicMedicalRecordTenantType)) {
                JSONObject jsonObject = JsonUtil.parseObject(electronicMedicalRecordTenantType);
                tenantId = jsonObject.getString(tenantType);
            }
        }
        return tenantId;
    }

    /**
     * 是否包含*
     * @param sourceDate
     * @return
     */
    public Boolean isNotContainStar(String sourceDate) {
        if (StringUtil.isNotBlank(sourceDate) && !sourceDate.contains("*")) {
            return true;
        }
        return false;
    }

    /**
     * 返回结果处理
     * @param result
     * @return
     */
    public Map<String,Object> buildResult(JsfResult<PatientInfoDTO> result){
        Map<String,Object> map = new HashMap<>();
        if(result !=null){
            if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null) {
                map.put("code", BusinessErrorCode.SUCCESS.getCode());
                map.put("msg", BusinessErrorCode.SUCCESS.getDescription());
                map.put("data",result.getData());

            } else {
                map.put("code",result.getCode());
                map.put("msg",result.getMsg());
            }
        }else{
            map.put("code",BusinessErrorCode.RPC_CALL_ERROR.getCode());
            map.put("msg",BusinessErrorCode.RPC_CALL_ERROR.getDescription());
        }
        return map;
    }

    public Map<String,Object> buildAddPatientInfoV2Result(com.jd.medicine.b2c.base.export.domain.JsfResult<PatientBaseInfoDTO> result){
        Map<String,Object> map = new HashMap<>();
        if(result !=null){
            if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null) {
                map.put("code", BusinessErrorCode.SUCCESS.getCode());
                map.put("msg", BusinessErrorCode.SUCCESS.getDescription());
                map.put("data",result.getData());
            } else {
                map.put("code",result.getCode());
                map.put("msg",result.getMsg());
            }
        }else{
            map.put("code",BusinessErrorCode.RPC_CALL_ERROR.getCode());
            map.put("msg",BusinessErrorCode.RPC_CALL_ERROR.getDescription());
        }
        return map;
    }

    /**
     * 更新患者档案（新）
     * @param result
     * @return
     */
    public Map<String,Object> buildResultV2(com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> result){

        Map<String,Object> map = new HashMap<>();
        if(result !=null){
            if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null) {
                map.put("code", BusinessErrorCode.SUCCESS.getCode());
                map.put("msg", BusinessErrorCode.SUCCESS.getDescription());
                map.put("data",result.getData());
            } else {
                map.put("code",result.getCode());
                map.put("msg",result.getMsg());
            }
        }else{
            map.put("code",BusinessErrorCode.RPC_CALL_ERROR.getCode());
            map.put("msg",BusinessErrorCode.RPC_CALL_ERROR.getDescription());
        }
        return map;
    }

    /**
     * 查询患者监护人信息
     *
     * @param userPin
     * @param patientId
     * @return
     */
    @Override
    public PatientGuardianDTO queryPatientGuardianInfo(String userPin, Long patientId) {
        PatientGuardianDTO patientGuardianDTO = patientGuardianInfoRpc.queryPatientGuardianInfo(userPin, patientId);

        if (ObjectUtils.isEmpty(patientGuardianDTO)) {
            return patientGuardianDTO;
        }

        String certNumEncrypted = patientGuardianDTO.getCertNumEncrypted();

        if (StringUtil.isNotBlank(certNumEncrypted)) {
            // 证件号解密
            String idCardNum = acesDecryptString(certNumEncrypted);
            logger.info("PatientHealthFileServiceImpl-->queryPatientGuardianInfo|idCardNum:{}", idCardNum);

            patientGuardianDTO.setIdCardNum(MaskUtil.maskIdCardNum(idCardNum));
            // 和前端约定不返回密文信息
            patientGuardianDTO.setCertNumEncrypted(null);
        }

        return patientGuardianDTO;
    }

    /**
     * 新增/修改患者信息
     *
     * @param patientGuardianDTO
     * @return
     */
    @Override
    public Boolean addOrUpdatePatientGuardianInfo(PatientGuardianDTO patientGuardianDTO) {
        String certNumEncrypted = patientGuardianDTO.getCertNumEncrypted();
        // 前台私钥解密
        String idCardNum = GwSecureTransportUtil.decryptCardNo(certNumEncrypted);
        logger.info("PatientHealthFileServiceImpl-->addOrUpdatePatientGuardianInfo|idCardNum:{}", idCardNum);

        // 患者档案公钥加密
        certNumEncrypted = GwSecureTransportUtil.encryptWithRandom(idCardNum, CARD_NO_SEED_LEN, FrontConstant.RSA_PUBLIC_PATIENT_INFO);
        patientGuardianDTO.setCertNumEncrypted(certNumEncrypted);

        //是否强制认证：true：实名认证通过后才能保存成功，false-不关注实名认证
        patientGuardianDTO.setMustVerify(true);
        Boolean result = patientGuardianInfoRpc.addOrUpdatePatientGuardianInfo(patientGuardianDTO);
        return result;
    }
}
