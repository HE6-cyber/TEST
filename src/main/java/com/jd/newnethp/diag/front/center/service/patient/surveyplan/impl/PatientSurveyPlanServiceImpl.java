package com.jd.newnethp.diag.front.center.service.patient.surveyplan.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.DiseaseBaseDTO;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;
import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;
import com.jd.nethp.survey.plan.center.export.dto.VerifyPinDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionAnswerDraftSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionInfoPatientAppSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.ContentReplacementEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.*;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder.SurveySkuDetailModeDataBuilder;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.PatientSurveyPlanService;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.*;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
import com.jd.newnethp.survey.plan.client.gw.template.dto.DiseaseWordDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.*;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskDateGroupPageQueryParam;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupQueryParam;
import com.jd.newnethp.survey.plan.client.service.template.dto.*;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateItemQueryParam;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryParam;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SkuExtraImageDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuParam;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyTemplateSkuDiseaseDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;

import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
public class PatientSurveyPlanServiceImpl implements PatientSurveyPlanService {

    private final static Logger logger = LogUtil.getLogger(PatientSurveyPlanServiceImpl.class);

    /**
     * 计划
     */
    private static final String PLAN = "main_1";

    /**
     * 奖励
     */
    private static final String AWARD = "main_2";

    /**
     * 任务配置前缀
     */
    private static final String TASK_PREFIX = "task_";

    /**
     * 奖励配置前缀
     */
    private static final String AWARD_PREFIX = "award_";

    /**
     * 医患端-查询量表/问诊表/患教文章内容信息
     */
    @Autowired
    private ArticleDetailForAppRpc articleDetailForAppRpc;

    /**
     * 随访计划-患者端-答题结果查询接口
     */
    @Autowired
    private PatientScaleAnswerResultReadRpc patientScaleAnswerResultReadRpc;

    /**
     * 患者端-答题过程接口
     */
    @Autowired
    private ScalePatientAnsweringRpc scalePatientAnsweringRpc;

    /**
     * 随访计划-医患端-查询量表/问诊表/患教文章内容信息
     */
    @Autowired
    private PatientScaleInfoReadRpc patientScaleInfoReadRpc;

    /**
     * 随访计划-患者端-根据任务组id和患者id查询任务列表
     */
    @Autowired
    private PatientSurveyTaskInProgressRpc patientSurveyTaskInProgressRpc;

    /**
     * 随访SKU化一期rpc接口集合
     */
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    /**
     * SubmitOrderPageServiceExport 结算页患者中心服务
     */
    @Autowired
    private CouponInfoService couponInfoService;

    /**
     * 医生信息
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * ducc
     */
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    @Autowired
    private ElectricMedicalRecordServiceRpc electricMedicalRecordServiceRpc;

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;


    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 通过工具id获取文章方法
     * @param toolId
     * @param userPin
     * @return
     */
    @Override
    public CmpArticleDTO getCmpArticleById(Long toolId, String userPin) {
        if (toolId == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return articleDetailForAppRpc.getCmpArticleById(toolId, userPin);
    }

    /**
     * 患者查询最终答卷
     * @param toolId
     * @param ticketId
     * @param userPin
     * @return
     */
    @Override
    public UserAnswerSurveyDTO queryScaleAnswerForUser(Long toolId, Long ticketId, String userPin) {
        if (toolId == null || ticketId == null || StringUtil.isEmpty(userPin)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return patientScaleAnswerResultReadRpc.queryScaleAnswerForUser(toolId, ticketId, userPin);
    }

    /**
     * 保存答题草稿
     * 一题一题得答，每次返回下一题id
     * 做题
     * @param questionAnswerDraftSurveyDTO
     * @param verifyPinDTO
     * @return
     */
    @Override
    public Long saveUserAnswerDraft(QuestionAnswerDraftSurveyDTO questionAnswerDraftSurveyDTO, VerifyPinDTO verifyPinDTO) {
        if (questionAnswerDraftSurveyDTO == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.saveUserAnswerDraft(questionAnswerDraftSurveyDTO, verifyPinDTO);
    }

    /**
     * 根据 questionId 获取题目信息
     * 包括：
     * 1.当前题目信息
     * 2.上一题questionId
     * 3.每个选项对应的下一题的questionId
     * @param toolId
     * @param questionId
     * @param verifyPinDTO
     * @return
     */
    @Override
    public QuestionInfoPatientAppSurveyDTO getQuestionInfoForApp(Long toolId, Long questionId, VerifyPinDTO verifyPinDTO) {
        if (toolId == null || questionId == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.getQuestionInfoForApp(toolId, questionId, verifyPinDTO);
    }

    /**
     * 查询草稿
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    public List<QuestionAnswerDraftSurveyDTO> queryUserAnswerDraft(Long toolId, VerifyPinDTO verifyPinDTO) {
        if (toolId == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.queryUserAnswerDraft(toolId, verifyPinDTO);
    }

    /**
     * 提交最终的答卷
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    public Boolean submitUserAnswer(Long toolId, VerifyPinDTO verifyPinDTO) {
        if (toolId == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.submitUserAnswer(toolId, verifyPinDTO);
    }

    /**
     * 通过toolId获取量表简介信息，不含题
     * @param toolId
     * @return
     */
    @Override
    public SurveyScaleIntroduceDTO getPatientScaleIntroduceByToolId(Long toolId) {
        if (toolId == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return patientScaleInfoReadRpc.getPatientScaleIntroduceByToolId(toolId);
    }

    /**
     * 查询用户起始的题目
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    public Long queryStartQuestionId(Long toolId, VerifyPinDTO verifyPinDTO) {
        if (toolId == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.queryStartQuestionId(toolId, verifyPinDTO);
    }

    /**
     * 通过toolId获取量表简介信息，不含题
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    public SurveyScaleIntroduceDTO getPatientScaleIntroduce(Long toolId, VerifyPinDTO verifyPinDTO) {
        if (toolId == null || verifyPinDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return scalePatientAnsweringRpc.getPatientScaleIntroduce(toolId, verifyPinDTO);
    }

    /**
     * 根据任务组id和患者id查询任务列表
     * @param taskGroupId
     * @param patientPin
     * @return
     */
    @Override
    public SurveyDetailDTO queryInProgressDetailByTaskGroupIdAndPatientPin(Long taskGroupId, String patientPin) {
        if (taskGroupId == null || StringUtil.isEmpty(patientPin)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return patientSurveyTaskInProgressRpc.queryInProgressDetailByTaskGroupIdAndPatientPin(taskGroupId, patientPin);
    }

    /**
     * 付费随访计划购买页-主接口
     * @param purchaseMainReqParam
     * @return
     */
    @Override
    public PurchaseMainResDTO surveyPlanPurchaseMain(PurchaseMainReqParam purchaseMainReqParam) {
        // 1. 参数校验
        checkParamForSurveyPlanPurchaseMain(purchaseMainReqParam);
        // 2. 获取并组装返回数据
        return buildResultForSurveyPlanPurchaseMain(purchaseMainReqParam);
    }

    private void checkParamForSurveyPlanPurchaseMain(PurchaseMainReqParam purchaseMainReqParam) {
        logger.info("PatientSurveyPlanServiceImpl#checkParamForSurveyPlanPurchaseMain -> purchaseMainReqParam={}", JsonUtil.toJSONString(purchaseMainReqParam));
        if (purchaseMainReqParam == null ||
                StringUtil.isBlank(purchaseMainReqParam.getUserPin()) ||
                (StringUtil.isBlank(purchaseMainReqParam.getDoctorPin()) && purchaseMainReqParam.getDoctorId() == null) ||
                purchaseMainReqParam.getChannel() == null
        ) {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForSurveyPlanPurchaseMain -> 参数错误base");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isNotBlank(purchaseMainReqParam.getSource()) && "ddCard".equals(purchaseMainReqParam.getSource())) {
            if (purchaseMainReqParam.getTaskGroupId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForSurveyPlanPurchaseMain -> 参数错误taskGroupId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } else {
            if (purchaseMainReqParam.getSkuId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForSurveyPlanPurchaseMain -> 参数错误skuId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        }
        if (StringUtil.isBlank(purchaseMainReqParam.getTenantType())) {
            purchaseMainReqParam.setTenantType("JD8888");
        }
        if (purchaseMainReqParam.getBusinessLine() == null) {
            purchaseMainReqParam.setBusinessLine(1);
        }
    }

    private PurchaseMainResDTO buildResultForSurveyPlanPurchaseMain(PurchaseMainReqParam purchaseMainReqParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> purchaseMainReqParam={}", JsonUtil.toJSONString(purchaseMainReqParam));
        // 1. 返回数据
        PurchaseMainResDTO purchaseMainResDTO = new PurchaseMainResDTO();
        PurchaseMainResSurveyInfo purchaseMainResSurveyInfo = new PurchaseMainResSurveyInfo();
        // 问诊单提单场景值
        purchaseMainResSurveyInfo.setBusinessScene(308);
        PurchaseMainResDoctorInfo purchaseMainResDoctorInfo = new PurchaseMainResDoctorInfo();
        List<PurchaseMainResNavigationInfo> navigationInfos = new ArrayList<>();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PURCHASE_SKU_DUCC_CONF, ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 3. 获取组装医生基本信息
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = null;
        if (purchaseMainReqParam.getDoctorId() != null) {
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorId(purchaseMainReqParam.getDoctorId());
            queryParam.setTenantId(purchaseMainReqParam.getTenantType());
            doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(queryParam, ClientUtil.buildNhpClientInfo(null));
        } else if (StringUtil.isNotBlank(purchaseMainReqParam.getDoctorPin())) {
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorPin(purchaseMainReqParam.getDoctorPin());
            queryParam.setTenantId(purchaseMainReqParam.getTenantType());
            doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
        }
        if (doctorBaseInfoClientDTO == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 医生信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DOCTOR_NULL);
        }
        purchaseMainResDoctorInfo.setDoctorId(doctorBaseInfoClientDTO.getDoctorId());
        purchaseMainResDoctorInfo.setDoctorPin(doctorBaseInfoClientDTO.getPin());
        purchaseMainResDoctorInfo.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
        purchaseMainResDoctorInfo.setDoctorWelcomeWord(doctorBaseInfoClientDTO.getDocName() + duccConf.getString("welcomeWord"));
        // 4. 通过不同的进入模式（以任务组进入 / 以模板进入）查询组装随访计划基础信息
        Long templateId = null;
        if (purchaseMainReqParam.getTaskGroupId() != null) {
            SurveyTaskGroupQueryParam surveyTaskGroupQueryParam = new SurveyTaskGroupQueryParam();
            surveyTaskGroupQueryParam.setTaskGroupId(purchaseMainReqParam.getTaskGroupId());
            surveyTaskGroupQueryParam.setTenantType(purchaseMainReqParam.getTenantType());
            surveyTaskGroupQueryParam.setUserPin(purchaseMainReqParam.getUserPin());
            surveyTaskGroupQueryParam.setBusinessLine(purchaseMainReqParam.getBusinessLine());
            SurveyTaskGroupDTO surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroup(surveyTaskGroupQueryParam);
            if (surveyTaskGroupDTO == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 任务随访信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_NULL);
            }
            templateId = surveyTaskGroupDTO.getTemplatePlanId();
            purchaseMainResSurveyInfo.setTaskGroupId(surveyTaskGroupDTO.getTaskGroupId());
            purchaseMainResSurveyInfo.setTaskGroupName(surveyTaskGroupDTO.getTaskGroupName());
            purchaseMainResSurveyInfo.setTemplateId(surveyTaskGroupDTO.getTemplatePlanId());
            purchaseMainResSurveyInfo.setTemplateName(surveyTaskGroupDTO.getTaskGroupName());
            purchaseMainResSurveyInfo.setSkuId(surveyTaskGroupDTO.getSkuId());
            purchaseMainResSurveyInfo.setSkuPrice(surveyTaskGroupDTO.getSkuPrice());
            purchaseMainResSurveyInfo.setCouponPrice(surveyTaskGroupDTO.getSkuPrice());
            purchaseMainResSurveyInfo.setSkuImgUrl(duccConf.getString("defaultMainImage"));
            purchaseMainResSurveyInfo.setCheckExpire(true);
            if (surveyTaskGroupDTO.getCreated() != null && surveyTaskGroupDTO.getBuyExpireDate() != null) {
                purchaseMainResSurveyInfo.setExpireDate(DateUtil.formatDate(surveyTaskGroupDTO.getCreated(), "yyyy.MM.dd") + " - " + DateUtil.formatDate(surveyTaskGroupDTO.getBuyExpireDate(), "yyyy.MM.dd"));
            }
            purchaseMainResDoctorInfo.setDoctorLeaveMsg(StringUtil.isNotBlank(surveyTaskGroupDTO.getDoctorLeaveMsg()) ? surveyTaskGroupDTO.getDoctorLeaveMsg() : duccConf.getString("defaultDoctorLeaveMsg"));
            if (StringUtil.isNotBlank(surveyTaskGroupDTO.getDoctorVoiceMsgUrl())) {
                purchaseMainResDoctorInfo.setDoctorVoiceMsgUrl(surveyTaskGroupDTO.getDoctorVoiceMsgUrl());
                // 产品规则：分分 : 秒秒 ；小时不进位
                if (surveyTaskGroupDTO.getDoctorVoiceMsgSeconds() != null) {
                    int doctorVoiceMsgSeconds = surveyTaskGroupDTO.getDoctorVoiceMsgSeconds() >= 3600 ? 3599 : surveyTaskGroupDTO.getDoctorVoiceMsgSeconds();
                    int minute = doctorVoiceMsgSeconds / 60;
                    int seconds = doctorVoiceMsgSeconds % 60;
                    String minuteStr = "00";
                    String secondsStr = "00";
                    if (minute != 0) {
                        if (minute < 10) {
                            minuteStr = "0" + minute;
                        } else {
                            minuteStr = "" + minute;
                        }
                    }
                    if (seconds != 0) {
                        if (seconds < 10) {
                            secondsStr = "0" + seconds;
                        } else {
                            secondsStr = "" + seconds;
                        }
                    }
                    purchaseMainResDoctorInfo.setDoctorVoiceMsgSeconds(minuteStr + " : " + secondsStr);
                } else {
                    purchaseMainResDoctorInfo.setDoctorVoiceMsgSeconds("05 : 00");
                }
            }
        } else if (purchaseMainReqParam.getSkuId() != null) {
            TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
            templateQueryBySkuIdParam.setSkuId(purchaseMainReqParam.getSkuId());
            SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
            if (surveyTemplateDTO == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 模板随访信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_NULL);
            }
            templateId = surveyTemplateDTO.getTemplateId();
            purchaseMainResSurveyInfo.setTemplateId(surveyTemplateDTO.getTemplateId());
            purchaseMainResSurveyInfo.setTemplateName(surveyTemplateDTO.getTemplateName());
            purchaseMainResSurveyInfo.setSkuId(purchaseMainReqParam.getSkuId());
            purchaseMainResSurveyInfo.setSkuPrice(surveyTemplateDTO.getSkuPrice());
            purchaseMainResSurveyInfo.setCouponPrice(surveyTemplateDTO.getSkuPrice());
            purchaseMainResSurveyInfo.setSkuImgUrl(duccConf.getString("defaultMainImage"));
            purchaseMainResDoctorInfo.setDoctorLeaveMsg(StringUtil.isNotBlank(surveyTemplateDTO.getDoctorLeaveMsg()) ? surveyTemplateDTO.getDoctorLeaveMsg() : duccConf.getString("defaultDoctorLeaveMsg"));
        } else {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 参数不符");
        }
        // 5. 查询组装随访计划sku信息
        if (purchaseMainResSurveyInfo.getTemplateId() != null && StringUtil.isNotBlank(doctorBaseInfoClientDTO.getPin())) {
            SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam = new SurveyPlanTemplateSkuParam();
            surveyPlanTemplateSkuParam.setDocPin(doctorBaseInfoClientDTO.getPin());
            surveyPlanTemplateSkuParam.setTenantId(purchaseMainReqParam.getTenantType());
            surveyPlanTemplateSkuParam.setTemplateId(purchaseMainResSurveyInfo.getTemplateId());
            SurveyPlanTemplateSkuDTO templateSku = surveyPlanRpcService.getTemplateSku(surveyPlanTemplateSkuParam);
            if (templateSku != null) {
                if (StringUtil.isNotBlank(templateSku.getSkuImgUrl())) {
                    purchaseMainResSurveyInfo.setSkuImgUrl(templateSku.getSkuImgUrl());
                }
                if (!CollectionUtils.isEmpty(templateSku.getSkuExtraImages())) {
                    List<SkuExtraImage> skuExtraImages = new ArrayList<>();
                    for (SkuExtraImageDTO item : templateSku.getSkuExtraImages()) {
                        SkuExtraImage skuExtraImage = new SkuExtraImage();
                        BeanUtil.copyProperties(item, skuExtraImage);
                        skuExtraImages.add(skuExtraImage);
                    }
                    purchaseMainResSurveyInfo.setSkuExtraImages(skuExtraImages);
                }
            } else {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 随访sku信息获取失败");
            }
        }
        // 6. 查询组装随访计划优惠券信息
        if (purchaseMainResSurveyInfo.getSkuId() != null) {
            CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
            couponRequestDTO.setSkuId(purchaseMainResSurveyInfo.getSkuId());
            couponRequestDTO.setUserPin(purchaseMainReqParam.getUserPin());
            couponRequestDTO.setChannel(purchaseMainReqParam.getChannel());
            CouponResultVO couponResultDTO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
            if (couponResultDTO != null) {
                if (couponResultDTO.getOrderDueSum() != null && couponResultDTO.getOrderSum() != null) {
                    purchaseMainResSurveyInfo.setSkuPrice(couponResultDTO.getOrderDueSum());
                    purchaseMainResSurveyInfo.setCouponPrice(couponResultDTO.getOrderSum());
                }
            } else {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 优惠券信息获取失败");
            }
        }
        // 7. 查询组装导航栏数据
        navigationInfos = duccConf.getObject("navigation", new TypeReference<List<PurchaseMainResNavigationInfo>>() {
        });
        SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam = new SurveyPlanTemplateSkuParam();
        surveyPlanTemplateSkuParam.setTemplateId(templateId);
        surveyPlanTemplateSkuParam.setTenantId(purchaseMainReqParam.getTenantType());
        surveyPlanTemplateSkuParam.setDocPin(purchaseMainResDoctorInfo.getDoctorPin());
        List<SurveyPlanTemplateSkuDTO> otherTemplateSkus = surveyPlanRpcService.getOtherTemplateSkus(surveyPlanTemplateSkuParam);
        if (CollectionUtils.isEmpty(otherTemplateSkus)) {
            ListIterator<PurchaseMainResNavigationInfo> navigationIterator = navigationInfos.listIterator();
            while (navigationIterator.hasNext()) {
                PurchaseMainResNavigationInfo current = navigationIterator.next();
                if (current.getNavigationId() == 4) {
                    navigationIterator.remove();
                    break;
                }
            }
        }
        // 8. 返回数据
        purchaseMainResDTO.setPurchaseMainResSurveyInfo(purchaseMainResSurveyInfo);
        purchaseMainResDTO.setPurchaseMainResDoctorInfo(purchaseMainResDoctorInfo);
        purchaseMainResDTO.setNavigation(navigationInfos);
        logger.info("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> purchaseMainResDTO={}", JsonUtil.toJSONString(purchaseMainResDTO));
        return purchaseMainResDTO;
    }

    /**
     * 付费随访计划购买页-导航栏-服务内容
     * @param purchaseMainNavigationParam
     * @return
     */
    @Override
    public ServiceContentResDTO surveyPlanPurchaseServiceContent(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        // 1. 参数校验
        checkParamForServiceContent(purchaseMainNavigationParam);
        // 2. 获取并组装返回数据
        return buildResultForServiceContent(purchaseMainNavigationParam);
    }

    private void checkParamForServiceContent(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceContent -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        if (purchaseMainNavigationParam == null ||
                StringUtil.isBlank(purchaseMainNavigationParam.getUserPin())
        ) {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceContent -> 参数错误base");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isNotBlank(purchaseMainNavigationParam.getSource()) && "ddCard".equals(purchaseMainNavigationParam.getSource())) {
            if (purchaseMainNavigationParam.getTaskGroupId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceContent -> 参数错误taskGroupId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } else {
            if (purchaseMainNavigationParam.getTemplateId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceContent -> 参数错误templateId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        }
        if (StringUtil.isBlank(purchaseMainNavigationParam.getTenantType())) {
            purchaseMainNavigationParam.setTenantType("JD8888");
        }
        if (purchaseMainNavigationParam.getBusinessLine() == null) {
            purchaseMainNavigationParam.setBusinessLine(1);
        }
    }

    private ServiceContentResDTO buildResultForServiceContent(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceContent -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        // 1. 返回数据
        ServiceContentResDTO serviceContentResDTO = new ServiceContentResDTO();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PURCHASE_SKU_DUCC_CONF, ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceContent -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        List<ServiceContentElement> serviceContentElements = duccConf.getObject("serviceContentItems", new TypeReference<List<ServiceContentElement>>() {
        });
        if (CollectionUtils.isEmpty(serviceContentElements)) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceContent -> ducc静态数据serviceContentItems获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 3. 通过不同的进入模式（以任务组进入 / 以模板进入）查询组装随访计划基础信息
        // 任务统计数据
        Map<String, Integer> itemMap = new HashMap<>();
        // 奖励统计数据
        Map<String, Integer> awardMap = new HashMap<>();
        // 最高可享
        String maxRewardDesc = null;
        if (purchaseMainNavigationParam.getTaskGroupId() != null) {
            SurveyTaskGroupQueryParam surveyTaskGroupQueryParam = new SurveyTaskGroupQueryParam();
            surveyTaskGroupQueryParam.setTaskGroupId(purchaseMainNavigationParam.getTaskGroupId());
            surveyTaskGroupQueryParam.setTenantType(purchaseMainNavigationParam.getTenantType());
            surveyTaskGroupQueryParam.setUserPin(purchaseMainNavigationParam.getUserPin());
            surveyTaskGroupQueryParam.setBusinessLine(purchaseMainNavigationParam.getBusinessLine());
            SurveyTaskGroupDTO surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroup(surveyTaskGroupQueryParam);
            if (surveyTaskGroupDTO == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceContent -> 任务随访信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_NULL);
            }
            // 任务项统计
            List<SurveyTaskItemTypeCountDTO> itemCounts = surveyTaskGroupDTO.getItemCounts();
            if (!CollectionUtils.isEmpty(itemCounts)) {
                for (SurveyTaskItemTypeCountDTO item : itemCounts) {
                    if (itemMap.containsKey(TASK_PREFIX + item.getItemType())) {
                        itemMap.put(TASK_PREFIX + item.getItemType(), itemMap.get(TASK_PREFIX + item.getItemType()) + item.getItemType() == 5 ? item.getDoctorTypeCount() : item.getUserTypeCount());
                    } else {
                        itemMap.put(TASK_PREFIX + item.getItemType(), item.getItemType() == 5 ? item.getDoctorTypeCount() : item.getUserTypeCount());
                    }
                }
                if (!CollectionUtils.isEmpty(itemMap)) {
                    // 评估=量表+问诊表+CRF表，兼容产品方案
                    int pingguNum = (itemMap.get(TASK_PREFIX + "1") == null ? 0 : itemMap.get(TASK_PREFIX + "1")) + (itemMap.get(TASK_PREFIX + "2") == null ? 0 : itemMap.get(TASK_PREFIX + "2")) + (itemMap.get(TASK_PREFIX + "6") == null ? 0 : itemMap.get(TASK_PREFIX + "6"));
                    if (pingguNum > 0) {
                        itemMap.put(TASK_PREFIX + "1_2_6", pingguNum);
                        if (itemMap.get(TASK_PREFIX + "1") != null) {
                            itemMap.remove(TASK_PREFIX + "1");
                        }
                        if (itemMap.get(TASK_PREFIX + "2") != null) {
                            itemMap.remove(TASK_PREFIX + "2");
                        }
                        if (itemMap.get(TASK_PREFIX + "6") != null) {
                            itemMap.remove(TASK_PREFIX + "6");
                        }
                    }
                    // 随访小结不是任务，兼容产品方案
                    if (Objects.equals(1, surveyTaskGroupDTO.getSurveySummaryStatus())) {
                        itemMap.put(TASK_PREFIX + "0", 1);
                    }
                }
            }
            // 奖励项统计
            List<SurveyTaskRewardTypeCountDTO> rewardCounts = surveyTaskGroupDTO.getRewardCounts();
            if (!CollectionUtils.isEmpty(rewardCounts)) {
                for (SurveyTaskRewardTypeCountDTO award : rewardCounts) {
                    if (award.getRewardType() == 2) {
                        maxRewardDesc = award.getMaxRewardDesc();
                    }
                    if (awardMap.containsKey(AWARD_PREFIX + award.getRewardType())) {
                        awardMap.put(AWARD_PREFIX + award.getRewardType(), awardMap.get(AWARD_PREFIX + award.getRewardCount()) + award.getRewardCount());
                    } else {
                        awardMap.put(AWARD_PREFIX + award.getRewardType(), award.getRewardCount());
                    }
                }
            }
        } else if (purchaseMainNavigationParam.getTemplateId() != null) {
            TemplateQueryParam templateQueryParam = new TemplateQueryParam();
            templateQueryParam.setTemplateId(purchaseMainNavigationParam.getTemplateId());
            SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplate(templateQueryParam);
            if (surveyTemplateDTO == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceContent -> 模板随访信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_NULL);
            }
            // 任务项统计
            List<SurveyTemplateItemTypeCountDTO> itemCounts = surveyTemplateDTO.getItemCounts();
            if (!CollectionUtils.isEmpty(itemCounts)) {
                for (SurveyTemplateItemTypeCountDTO item : itemCounts) {
                    if (itemMap.containsKey(TASK_PREFIX + item.getItemType())) {
                        itemMap.put(TASK_PREFIX + item.getItemType(), itemMap.get(TASK_PREFIX + item.getItemType()) + item.getItemType() == 5 ? item.getDoctorTypeCount() : item.getUserTypeCount());
                    } else {
                        itemMap.put(TASK_PREFIX + item.getItemType(), item.getItemType() == 5 ? item.getDoctorTypeCount() : item.getUserTypeCount());
                    }
                }
                if (!CollectionUtils.isEmpty(itemMap)) {
                    // 评估=量表+问诊表+CRF表，兼容产品方案
                    int pingguNum = (itemMap.get(TASK_PREFIX + "1") == null ? 0 : itemMap.get(TASK_PREFIX + "1")) + (itemMap.get(TASK_PREFIX + "2") == null ? 0 : itemMap.get(TASK_PREFIX + "2")) + (itemMap.get(TASK_PREFIX + "6") == null ? 0 : itemMap.get(TASK_PREFIX + "6"));
                    if (pingguNum > 0) {
                        itemMap.put(TASK_PREFIX + "1_2_6", pingguNum);
                        if (itemMap.get(TASK_PREFIX + "1") != null) {
                            itemMap.remove(TASK_PREFIX + "1");
                        }
                        if (itemMap.get(TASK_PREFIX + "2") != null) {
                            itemMap.remove(TASK_PREFIX + "2");
                        }
                        if (itemMap.get(TASK_PREFIX + "6") != null) {
                            itemMap.remove(TASK_PREFIX + "6");
                        }
                    }
                    // 随访小结不是任务，兼容产品方案
                    if (Objects.equals(1, surveyTemplateDTO.getSurveySummaryStatus())) {
                        itemMap.put(TASK_PREFIX + "0", 1);
                    }
                }
            }
            // 奖励项统计
            List<SurveyTemplateRewardTypeCountDTO> rewardCounts = surveyTemplateDTO.getRewardCounts();
            if (!CollectionUtils.isEmpty(rewardCounts)) {
                for (SurveyTemplateRewardTypeCountDTO award : rewardCounts) {
                    if (award.getRewardType() == 2) {
                        maxRewardDesc = award.getMaxRewardDesc();
                    }
                    if (awardMap.containsKey(AWARD_PREFIX + award.getRewardType())) {
                        awardMap.put(AWARD_PREFIX + award.getRewardType(), awardMap.get(AWARD_PREFIX + award.getRewardType()) + award.getRewardCount());
                    } else {
                        awardMap.put(AWARD_PREFIX + award.getRewardType(), award.getRewardCount());
                    }
                }
            }
        } else {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 参数不符");
        }
        // 4. 根据配置组装数据
        ListIterator<ServiceContentElement> confIterator = serviceContentElements.listIterator();
        while (confIterator.hasNext()) {
            ServiceContentElement currentMain = confIterator.next();
            if (PLAN.equals(currentMain.getType()) && !CollectionUtils.isEmpty(itemMap)) {
                ListIterator<ServiceContentElement> planIterator = currentMain.getChildren().listIterator();
                while (planIterator.hasNext()) {
                    ServiceContentElement currentItem = planIterator.next();
                    // 如果任务统计超过4项，且同时包含医生回访和随访小结，则删除随访小结
                    if (itemMap.containsKey("task_5") && itemMap.containsKey("task_0") && itemMap.size() > 4) {
                        if ("task_0".equals(currentItem.getType())) {
                            planIterator.remove();
                            continue;
                        }
                    }
                    if (itemMap.containsKey(currentItem.getType())) {
                        currentItem.setItem(String.format(currentItem.getItem(), itemMap.get(currentItem.getType())));
                    } else {
                        planIterator.remove();
                    }
                }
            } else if (AWARD.equals(currentMain.getType()) && !CollectionUtils.isEmpty(awardMap)) {
                ListIterator<ServiceContentElement> awardIterator = currentMain.getChildren().listIterator();
                while (awardIterator.hasNext()) {
                    ServiceContentElement currentAward = awardIterator.next();
                    if ("award_2".equals(currentAward.getType())) {
                        currentAward.setDesc(String.format(currentAward.getDesc(), maxRewardDesc));
                    }
                    if (awardMap.containsKey(currentAward.getType())) {
                        currentAward.setItem(String.format(currentAward.getItem(), awardMap.get(currentAward.getType())));
                    } else {
                        awardIterator.remove();
                    }
                }
            } else {
                confIterator.remove();
            }
        }
        // 5. 返回数据
        serviceContentResDTO.setServiceContentItems(serviceContentElements);
        logger.info("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> serviceContentResDTO={}", JsonUtil.toJSONString(serviceContentResDTO));
        return serviceContentResDTO;
    }

    /**
     * 付费随访计划购买页-导航栏-服务明细
     * @param purchaseMainNavigationParam
     * @return
     */
    @Override
    public ServiceDetailResDTO surveyPlanPurchaseServiceDetail(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        // 1. 参数校验
        checkParamForServiceDetail(purchaseMainNavigationParam);
        // 2. 获取并组装返回数据
        return buildResultForServiceDetail(purchaseMainNavigationParam);
    }

    private void checkParamForServiceDetail(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceDetail -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        if (purchaseMainNavigationParam == null ||
                StringUtil.isBlank(purchaseMainNavigationParam.getUserPin()) ||
                purchaseMainNavigationParam.getPageNo() == null ||
                purchaseMainNavigationParam.getPageSize() == null
        ) {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceDetail -> 参数错误base");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isNotBlank(purchaseMainNavigationParam.getSource()) && "ddCard".equals(purchaseMainNavigationParam.getSource())) {
            if (purchaseMainNavigationParam.getTaskGroupId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceDetail -> 参数错误taskGroupId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } else {
            if (purchaseMainNavigationParam.getTemplateId() == null) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceDetail -> 参数错误templateId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        }
        if (StringUtil.isBlank(purchaseMainNavigationParam.getTenantType())) {
            purchaseMainNavigationParam.setTenantType("JD8888");
        }
        if (purchaseMainNavigationParam.getBusinessLine() == null) {
            purchaseMainNavigationParam.setBusinessLine(1);
        }
    }

    private ServiceDetailResDTO buildResultForServiceDetail(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        // 1. 返回数据
        ServiceDetailResDTO serviceDetailResDTO = new ServiceDetailResDTO();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PURCHASE_SKU_DUCC_CONF, ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        JSONObject taskConf = duccConf.getJSONObject("taskConf");
        List<JSONObject> awardConf = duccConf.getObject("awardConf", new TypeReference<List<JSONObject>>() {
        });
        if (taskConf == null || CollectionUtils.isEmpty(awardConf)) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> ducc静态数据taskConf或awardConf获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        serviceDetailResDTO.setTitle(taskConf.getString("title"));
        // 3. 通过不同的进入模式（以任务组进入 / 以模板进入）查询组装随访计划明细信息
        if (purchaseMainNavigationParam.getTaskGroupId() != null) {
            serviceDetailResDTO.setPattern(2);
            SurveyTaskDateGroupPageQueryParam param = new SurveyTaskDateGroupPageQueryParam();
            param.setTaskGroupId(purchaseMainNavigationParam.getTaskGroupId());
            param.setTenantType(purchaseMainNavigationParam.getTenantType());
            param.setUserPin(purchaseMainNavigationParam.getUserPin());
            param.setBusinessLine(purchaseMainNavigationParam.getBusinessLine());
            param.setPageNo(purchaseMainNavigationParam.getPageNo());
            param.setPageSize(purchaseMainNavigationParam.getPageSize());
            Pagination<SurveyTaskDateGroupDTO> surveyTaskDateGroupDTOPagination = surveyPlanRpcService.queryTaskDateGroupByPage(param);
            if (surveyTaskDateGroupDTOPagination == null || CollectionUtils.isEmpty(surveyTaskDateGroupDTOPagination.getData())) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> 任务随访明细信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_DETAIL_NULL);
            }
            Pagination<ServiceDetail> serviceDetailsPageNation = new Pagination<>();
            serviceDetailsPageNation.setPageNo(surveyTaskDateGroupDTOPagination.getPageNo());
            serviceDetailsPageNation.setPageSize(surveyTaskDateGroupDTOPagination.getPageSize());
            serviceDetailsPageNation.setTotalCount(surveyTaskDateGroupDTOPagination.getTotalCount());
            List<SurveyTaskDateGroupDTO> surveyTaskDateGroupDTOList = surveyTaskDateGroupDTOPagination.getData();
            List<ServiceDetail> serviceDetails = new ArrayList<>();
            if (!CollectionUtils.isEmpty(surveyTaskDateGroupDTOList)) {
                for (SurveyTaskDateGroupDTO group : surveyTaskDateGroupDTOList) {
                    ServiceDetail serviceDetail = new ServiceDetail();
                    serviceDetail.setSubTitle(group.getDateGroupName());
                    serviceDetail.setSendToKindPeople(group.getSendToKindPeople());
                    List<ServiceDetailElement> serviceDetailElements = new ArrayList<>();
                    List<SurveyTaskItemDTO> taskItems = group.getTaskItems();
                    for (SurveyTaskItemDTO task : taskItems) {
                        // 将给医生的任务翻译成电话回访666
                        if (task.getSendToKindPeople() == 2) {
                            task.setItemType(666);
                        }
                        if (taskConf.containsKey(TASK_PREFIX + task.getItemType())) {
                            ServiceDetailElement serviceDetailElement = new ServiceDetailElement();
                            serviceDetailElement.setItemImg(taskConf.getJSONObject(TASK_PREFIX + task.getItemType()).getString("itemImg"));
                            serviceDetailElement.setItemTitle(taskConf.getJSONObject(TASK_PREFIX + task.getItemType()).getString("itemTitle"));
                            if (task.getItemType() != 4) {
                                serviceDetailElement.setItemDesc(StringUtil.isNotBlank(task.getItemName()) ? task.getItemName() : taskConf.getJSONObject(TASK_PREFIX + task.getItemType()).getString("itemDesc"));
                            }
                            serviceDetailElement.setItemAwardDesc(taskConf.getJSONObject(TASK_PREFIX + task.getItemType()).getString("itemAwardDesc"));
                            List<SurveyTaskRewardDTO> taskRewards = task.getTaskRewards();
                            if (!CollectionUtils.isEmpty(taskRewards)) {
                                Map<String, Integer> map = new HashMap<>();
                                for (SurveyTaskRewardDTO award : taskRewards) {
                                    if (map.containsKey(AWARD_PREFIX + award.getRewardType())) {
                                        map.put(AWARD_PREFIX + award.getRewardType(), map.get(AWARD_PREFIX + award.getRewardType()) + (award.getRewardCount() == null ? 1 : award.getRewardCount()));
                                    } else {
                                        map.put(AWARD_PREFIX + award.getRewardType(), award.getRewardCount() == null ? 1 : award.getRewardCount());
                                    }
                                }
                                StringBuilder sb = new StringBuilder();
                                ListIterator<JSONObject> awardConfIterator = awardConf.listIterator();
                                while (awardConfIterator.hasNext()) {
                                    JSONObject current = awardConfIterator.next();
                                    if (map.containsKey(current.getString("type"))) {
                                        sb.append(String.format(current.getString("word"), map.get(current.getString("type")))).append("、");
                                    }
                                }
                                String finalAwardWords = sb.toString();
                                if (finalAwardWords.endsWith("、")) {
                                    finalAwardWords = finalAwardWords.substring(0, finalAwardWords.length() - 1);
                                }
                                serviceDetailElement.setItemAward(finalAwardWords);
                            }
                            serviceDetailElements.add(serviceDetailElement);
                        }
                        serviceDetail.setServiceDetailElements(serviceDetailElements);
                    }
                    serviceDetails.add(serviceDetail);
                }
            }
            serviceDetailsPageNation.setData(serviceDetails);
            serviceDetailResDTO.setServiceDetailsPageNation(serviceDetailsPageNation);
        } else if (purchaseMainNavigationParam.getTemplateId() != null) {
            serviceDetailResDTO.setPattern(1);
            TemplateItemQueryParam param = new TemplateItemQueryParam();
            param.setTenantType(purchaseMainNavigationParam.getTenantType());
            param.setBusinessLine(purchaseMainNavigationParam.getBusinessLine());
            param.setTemplateId(purchaseMainNavigationParam.getTemplateId());
            param.setPageNo(purchaseMainNavigationParam.getPageNo());
            param.setPageSize(purchaseMainNavigationParam.getPageSize());
            Pagination<SurveyTemplateDateGroupDTO> surveyTemplateDateGroupDTOPagination = surveyPlanRpcService.queryTemplateItem(param);
            if (surveyTemplateDateGroupDTOPagination == null || CollectionUtils.isEmpty(surveyTemplateDateGroupDTOPagination.getData())) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> 模板随访明细信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_DETAIL_NULL);
            }
            Pagination<ServiceDetail> serviceDetailsPageNation = new Pagination<>();
            serviceDetailsPageNation.setPageNo(surveyTemplateDateGroupDTOPagination.getPageNo());
            serviceDetailsPageNation.setPageSize(surveyTemplateDateGroupDTOPagination.getPageSize());
            serviceDetailsPageNation.setTotalCount(surveyTemplateDateGroupDTOPagination.getTotalCount());
            List<SurveyTemplateDateGroupDTO> surveyTemplateDateGroupDTOList = surveyTemplateDateGroupDTOPagination.getData();
            List<ServiceDetail> serviceDetails = new ArrayList<>();
            for (SurveyTemplateDateGroupDTO group : surveyTemplateDateGroupDTOList) {
                ServiceDetail serviceDetail = new ServiceDetail();
                serviceDetail.setSubTitle("第" + group.getGroupName());
                serviceDetail.setSendToKindPeople(group.getSendToKindPeople());
                List<ServiceDetailElement> serviceDetailElements = new ArrayList<>();
                List<SurveyTemplateItemDTO> templateItemDTOS = group.getTemplateItems();
                for (SurveyTemplateItemDTO item : templateItemDTOS) {
                    // 将给医生的任务翻译成电话回访666
                    if (item.getSendToKindPeople() == 2) {
                        item.setItemType(666);
                    }
                    if (taskConf.containsKey(TASK_PREFIX + item.getItemType())) {
                        ServiceDetailElement serviceDetailElement = new ServiceDetailElement();
                        serviceDetailElement.setItemImg(taskConf.getJSONObject(TASK_PREFIX + item.getItemType()).getString("itemImg"));
                        serviceDetailElement.setItemTitle(taskConf.getJSONObject(TASK_PREFIX + item.getItemType()).getString("itemTitle"));
                        if (item.getItemType() != 4) {
                            serviceDetailElement.setItemDesc(StringUtil.isNotBlank(item.getItemName()) ? item.getItemName() : taskConf.getJSONObject(TASK_PREFIX + item.getItemType()).getString("itemDesc"));
                        }
                        serviceDetailElement.setItemAwardDesc(taskConf.getJSONObject(TASK_PREFIX + item.getItemType()).getString("itemAwardDesc"));
                        List<TemplateItemRewardDTO> templateItemRewardDTOS = item.getRewards();
                        if (!CollectionUtils.isEmpty(templateItemRewardDTOS)) {
                            Map<String, Integer> map = new HashMap<>();
                            for (TemplateItemRewardDTO award : templateItemRewardDTOS) {
                                if (map.containsKey(AWARD_PREFIX + award.getRewardType())) {
                                    map.put(AWARD_PREFIX + award.getRewardType(), map.get(AWARD_PREFIX + award.getRewardType()) + (award.getRewardCount() == null ? 1 : award.getRewardCount()));
                                } else {
                                    map.put(AWARD_PREFIX + award.getRewardType(), award.getRewardCount() == null ? 1 : award.getRewardCount());
                                }
                            }
                            StringBuilder sb = new StringBuilder();
                            ListIterator<JSONObject> awardConfIterator = awardConf.listIterator();
                            while (awardConfIterator.hasNext()) {
                                JSONObject current = awardConfIterator.next();
                                if (map.containsKey(current.getString("type"))) {
                                    sb.append(String.format(current.getString("word"), map.get(current.getString("type")))).append("、");
                                }
                            }
                            String finalAwardWords = sb.toString();
                            if (finalAwardWords.endsWith("、")) {
                                finalAwardWords = finalAwardWords.substring(0, finalAwardWords.length() - 1);
                            }
                            serviceDetailElement.setItemAward(finalAwardWords);
                        }
                        serviceDetailElements.add(serviceDetailElement);
                    }
                    serviceDetail.setServiceDetailElements(serviceDetailElements);
                }
                serviceDetails.add(serviceDetail);
            }
            serviceDetailsPageNation.setData(serviceDetails);
            serviceDetailResDTO.setServiceDetailsPageNation(serviceDetailsPageNation);
        } else {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> 参数不符");
        }
        // 5. 返回数据
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> serviceDetailResDTO={}", JsonUtil.toJSONString(serviceDetailResDTO));
        return serviceDetailResDTO;
    }

    /**
     * 付费随访计划购买页-导航栏-服务说明
     * @param purchaseMainNavigationParam
     * @return
     */
    @Override
    public ServiceInfoResDTO surveyPlanPurchaseServiceInfo(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        // 1. 参数校验
        checkParamForServiceInfo(purchaseMainNavigationParam);
        // 2. 获取并组装返回数据
        return buildResultForServiceInfo(purchaseMainNavigationParam);
    }

    private void checkParamForServiceInfo(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#checkParamForServiceInfo -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
    }

    private ServiceInfoResDTO buildResultForServiceInfo(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceInfo -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        // 1. 返回数据
        ServiceInfoResDTO serviceInfoResDTO = new ServiceInfoResDTO();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PURCHASE_SKU_DUCC_CONF, ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceInfo -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        JSONObject serviceInfo = duccConf.getJSONObject("serviceInfo");
        if (serviceInfo == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceInfo -> ducc静态数据serviceInfo获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        List<ServiceContentElement> elements = serviceInfo.getObject("elements", new TypeReference<List<ServiceContentElement>>() {
        });
        List<ServiceContentElement> describes = serviceInfo.getObject("describes", new TypeReference<List<ServiceContentElement>>() {
        });
        if (CollectionUtils.isEmpty(elements) || CollectionUtils.isEmpty(describes)) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceInfo -> ducc静态数据elements或describes获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 3. 返回数据
        serviceInfoResDTO.setTitle(serviceInfo.getString("title"));
        serviceInfoResDTO.setElements(elements);
        serviceInfoResDTO.setDescribes(describes);
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceInfo -> serviceInfoResDTO={}", JsonUtil.toJSONString(serviceInfoResDTO));
        return serviceInfoResDTO;
    }

    /**
     * 付费随访计划购买页-导航栏-更多推荐
     * @param purchaseMainNavigationParam
     * @return
     */
    @Override
    public MoreServiceResDTO surveyPlanPurchaseMoreService(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        // 1. 参数校验
        checkParamForMoreService(purchaseMainNavigationParam);
        // 2. 获取并组装返回数据
        return buildResultForMoreService(purchaseMainNavigationParam);
    }

    @Override
    public ServiceDetailResDTO surveyPaySkuServiceDetail(PurchaseMainNavigationParam param) {
        //参数校验
        checkParamForPaySkuServiceDetail(param);
        //查询
        return buildResultForPaySkuServiceDetail(param);
    }

    @Override
    public SurveyBeneficialMiddlePageResult surveyBeneficialMiddlePage(SurveyBeneficialMiddlePageParam param) {
        if(Objects.isNull(param) || StringUtil.isBlank(param.getBeneficialId())){
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        SurveyBeneficialMiddlePageResult result = new SurveyBeneficialMiddlePageResult();
        Map<String,Object> contextMap = Maps.newHashMap();
        contextMap.put("beneficialId",param.getBeneficialId());
        String contentId = this.getContentId(param,contextMap);
        logger.info("PatientSurveyPlanServiceImpl-->surveyBeneficialMiddlePage,contentId:{}",contentId);
        String jumpUrl = contentReplacementUtil.getContent(contextMap, contentId);
        logger.info("PatientSurveyPlanServiceImpl-->surveyBeneficialMiddlePage,jumpUrl:{}",jumpUrl);
        result.setJumpUrl(jumpUrl);
        result.setSkuId((String) contextMap.get("skuId"));
        result.setDoctorId((String) contextMap.get("doctorId"));
        return result;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.PATIENT_SURVEY_PLAN_SERVICE_JUDGE_SURVEY_PLAN_SERVICE_SORT, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean judgeSurveyPlanServiceSort(String usageScenario, JudgeSurveyPlanServiceSortParam param) {
        if (logger.isInfoEnabled()) {
            logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->param={}", JsonUtil.toJSONString(param));
        }
        try {
            PageTouchstoneResult result = grayscaleService.pageTouchstone(param.getUserPin(), "followUpService", null, null);
            if(!result.getGrayscaleResultBool()){
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->未命中试金石！！！");
                return Boolean.FALSE;
            }
            if (Objects.isNull(param.getUserPin()) || Objects.isNull(param.getDoctorPin()) || Objects.isNull(param.getDoctorId())) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->入参缺失请检查！！！");
                return Boolean.FALSE;
            }
            // 查询医患最新单，获取问诊单id
            PatientDoctorRelationPinDTO patientDoctorRelation = imQueryExportRpc.queryRelationCache(param.getUserPin(), param.getDoctorPin());
            if (Objects.isNull(patientDoctorRelation) || Objects.isNull(patientDoctorRelation.getDiagId())) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->没有查到医患最新问诊单信息！！！");
                return Boolean.FALSE;
            }

            List<Long> judgeDiseaseIdList = new ArrayList<>();
            List<Long> rxDiseaseId = new ArrayList<>();

            try {
                Boolean findRxInfoSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "judgeSurveyPlanServiceSort_findRxInfo_switch", false);
                if (findRxInfoSwitch) {
                    com.jd.pop.nethp.auditrx.export.dto.RxInfoDTO rxInfoDTO = rxCenterPatientExportServiceRpc.getLastRxInfoByDiagId(patientDoctorRelation.getDiagId(), param.getUserPin());
                    if (Objects.nonNull(rxInfoDTO) && StringUtil.isNotBlank(rxInfoDTO.getDisease())) {
                        List<JSONObject> diseaseJsonList = JsonUtil.parseArray(rxInfoDTO.getDisease(), JSONObject.class);
                        for (JSONObject diseaseJson : diseaseJsonList) {
                            Long diseaseId = diseaseJson.getLong("diseaseId");
                            if (Objects.isNull(diseaseId)) {
                                    continue;
                            }
                            rxDiseaseId.add(diseaseId);
                        }
                    }
                } else {
                    RxQueryParam qeQueryParam = new RxQueryParam();
                    qeQueryParam.setDiagId(patientDoctorRelation.getDiagId());
                    qeQueryParam.setDoctorPin(param.getDoctorPin());
                    List<RxDetailDTO> rxInfoByDiagId = rxCenterDoctorExportServiceRpc.findRxInfoByDiagId(qeQueryParam);
                    if (CollectionUtil.isNotEmpty(rxInfoByDiagId)) {
                        for (RxDetailDTO rxDetailDTO : rxInfoByDiagId) {
                            if (rxDetailDTO.getRxInfoDTO() == null || StringUtil.isBlank(rxDetailDTO.getRxInfoDTO().getDisease())) {
                                continue;
                            }
                            String disease = rxDetailDTO.getRxInfoDTO().getDisease();
                            List<JSONObject> diseaseJsonList = JsonUtil.parseArray(disease, JSONObject.class);
                            if (CollectionUtil.isEmpty(diseaseJsonList)) {
                                continue;
                            }
                            for (JSONObject diseaseJson : diseaseJsonList) {
                                Long diseaseId = diseaseJson.getLong("diseaseId");
                                if (diseaseId == null) {
                                    continue;
                                }
                                rxDiseaseId.add(diseaseId);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->error=", e);
            }
            judgeDiseaseIdList.addAll(rxDiseaseId);

            // 查询电子病历信息
            ElectricMedicalRecordDTO electricMedicalRecordBaseInfo = electricMedicalRecordServiceRpc.queryElectricMedicalRecordBaseInfo(usageScenario, patientDoctorRelation.getDiagId());
            if (Objects.nonNull(electricMedicalRecordBaseInfo) && CollectionUtil.isNotEmpty(electricMedicalRecordBaseInfo.getDiseaseNameList())) {
                List<DiseaseBaseDTO> diseaseNameList = electricMedicalRecordBaseInfo.getDiseaseNameList();
                for (DiseaseBaseDTO diseaseBaseDTO : diseaseNameList) {
                    if (Objects.nonNull(diseaseBaseDTO.getDiseaseId())) {
                        judgeDiseaseIdList.add(Long.valueOf(diseaseBaseDTO.getDiseaseId()));
                    }
                }
            }
            if (CollectionUtil.isEmpty(judgeDiseaseIdList)) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->处方和电子病历不存在疾病id信息！！！");
                return Boolean.FALSE;
            }

            // 医生上架的随访服务疾病信息
            SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam = new SurveyPlanTemplateSkuParam();
            surveyPlanTemplateSkuParam.setDocId(param.getDoctorId());
            surveyPlanTemplateSkuParam.setTenantId(Objects.isNull(param.getTenantId()) ? "JD8888" : param.getTenantId());
            List<SurveyTemplateSkuDiseaseDTO> surveyTemplateSkuDisease = surveyPlanRpcService.querySurveySkuDiseaseInfo(usageScenario, surveyPlanTemplateSkuParam);
            if (CollectionUtil.isEmpty(surveyTemplateSkuDisease)) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->不存在上架的随访服务疾病信息！！！");
                return Boolean.FALSE;
            }
            List<DiseaseWordDTO> diseaseWords = new ArrayList<>();
            // 疾病id和sku匹配信息
            Map<Long, SurveyTemplateSkuDiseaseDTO> diseaseIdSkuMapping = new HashMap<>();
            surveyTemplateSkuDisease.stream().filter(sd -> CollectionUtil.isNotEmpty(sd.getDiseaseWords())).forEach(s -> {
                diseaseWords.addAll(s.getDiseaseWords());
                s.getDiseaseWords().forEach(dw -> diseaseIdSkuMapping.put(dw.getDiseaseId(), s));
            });
            if (CollectionUtil.isEmpty(diseaseWords)) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->随访服务疾病信息中不存疾病词信息！！！");
                return Boolean.FALSE;
            }
            List<Long> diseaseIdList = diseaseWords.stream().map(DiseaseWordDTO::getDiseaseId).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(diseaseIdList)) {
                logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->随访服务疾病信息中不存疾病ID信息！！！");
                return Boolean.FALSE;
            }

            for (Long diseaseId : diseaseIdList) {
                if (judgeDiseaseIdList.contains(diseaseId)) {
                    SurveyTemplateSkuDiseaseDTO surveyTemplateSkuDiseaseDTO = diseaseIdSkuMapping.get(diseaseId);
                    param.setSkuId(surveyTemplateSkuDiseaseDTO.getSkuId());
                    param.setTemplateName(surveyTemplateSkuDiseaseDTO.getTemplateName());
                    param.setTaskDays(surveyTemplateSkuDiseaseDTO.getTaskDays());
                    logger.info("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->处方或电子病历中存在上架康复指导疾病id，疾病id为={},surveyTemplateSkuDiseaseDTO={}", diseaseId, JsonUtil.toJSONString(surveyTemplateSkuDiseaseDTO));
                    return Boolean.TRUE;
                }
            }

        } catch (Exception e) {
            logger.error("PatientSurveyPlanServiceImpl->judgeSurveyPlanServiceSort->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_JUDGE_SURVEY_PLAN_SERVICE_SORT_ERROR, String.format("判断随访服务排序规则逻辑异常！！logid=%s, error=%s",MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return Boolean.FALSE;
    }

    /**
     * 获取内容id
     * @param param
     * @param contextMap
     * @return
     */
    private String getContentId(SurveyBeneficialMiddlePageParam param,Map<String,Object> contextMap){
        String contentId = ContentReplacementEnum.CONTENT_REPLACEMENT_1.getId();
        try{
            UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(param.getUserPin(), Long.valueOf(param.getBeneficialId()));
            if(Objects.isNull(userBeneficialDTO)){
                logger.info("PatientSurveyPlanServiceImpl-->getContentId 未查询到权益信息,beneficialId:{}",param.getBeneficialId());
                // 返回spu页面
                return contentId;
            }
            // 权益给的映射医生服务的属性key
            String propIdsMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_MAPPING_DOCTOR_SKUID_KEY,"");
            Map<String,String> doctorAndSku = Maps.newHashMap();
            if(StringUtil.isNotBlank(propIdsMapping)){
                // key-->rightPropsRelationDTO.getPropId(), value:上下文key
                Map<String,String> map = JsonUtil.parseObject(propIdsMapping,new TypeReference<Map<String,String>>(){});
                List<RightPropsRelationDTO> list= userBeneficialDTO.getRightProps();
                if(CollectionUtil.isNotEmpty(list)){
                    for(RightPropsRelationDTO rightPropsRelationDTO : list){
                        String key = map.get(String.valueOf(rightPropsRelationDTO.getPropId()));
                        if(StringUtil.isNotBlank(key) && StringUtil.isNotBlank(rightPropsRelationDTO.getPropvalueName())){
                            doctorAndSku.put(key,String.valueOf(rightPropsRelationDTO.getPropvalueName()));
                            contextMap.put(key,String.valueOf(rightPropsRelationDTO.getPropvalueName()));

                        }
                    }
                }
            }
            if(MapUtils.isEmpty(doctorAndSku)){
                Profiler.businessAlarm(UmpCustomKeyConstant.SURVEY_BENEFICIAL_NO_DOCTOR_SKU, String.format("随访权益无绑定医生skuId或医生,logId:%s,traceId:%s,beneficialId:%s,userPin:%s,调用依赖接口%s",
                        MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),param.getBeneficialId(),param.getUserPin(),"com.jd.medicine.settlement.purse.export.account.UserAccountExportService.queryBeneficial"));
            }
            // 权益未生效
            if(Objects.equals(userBeneficialDTO.getCurrentStatus(),1)){
                // 返回spu页面
                logger.info("PatientSurveyPlanServiceImpl-->getContentId 权益未开始生效,beneficialId:{},userBeneficialDTO:{}",param.getBeneficialId(),JsonUtil.toJSONString(userBeneficialDTO));
                return contentId;
            }
            // 非无限次且剩余次数有扣减
            if(!Objects.equals(userBeneficialDTO.getTotalCount(),-1) && !Objects.equals(userBeneficialDTO.getTotalCount(),userBeneficialDTO.getResidueCount())){
                // 查询权益对应问诊单,
                DiagInfoParam diagInfoParam = new DiagInfoParam();
                diagInfoParam.setUserPin(param.getUserPin());
                diagInfoParam.setBusinessUserRightItemId(Long.valueOf(param.getBeneficialId()));
                DiagInfoDTO diagInfoDTO = userAccountForAppExportServiceRpc.queryLastDiagInfoByBeneficialId(diagInfoParam);
                if(Objects.isNull(diagInfoDTO)){
                    // 跳转到spu页面
                    Profiler.businessAlarm(UmpCustomKeyConstant.SURVEY_BENEFICIAL_USE_NO_DIAG, String.format("随访权益已经被使用,但无问诊单信息,logId:%s,traceId:%s,beneficialId:%s,userPin:%s,调用依赖接口%s",
                            MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),param.getBeneficialId(),param.getUserPin(),"com.jd.health.management.platform.employee.export.service.DiagInfoExportService#queryLastDiagInfoByBeneficialId"));
                    logger.info("PatientSurveyPlanServiceImpl-->getContentId 扣次权益未查询到问诊单信息,beneficialId:{},diagInfoParam:{}",param.getBeneficialId(),JsonUtil.toJSONString(diagInfoParam));
                    return contentId;
                }
                // 根据问诊单查询对应随访履约信息,查询不到自定义报警(逻辑上不应该返回空)
                SurveyTaskGroupQueryParam surveyTaskGroupQueryParam = new SurveyTaskGroupQueryParam();
                surveyTaskGroupQueryParam.setSourceOrderId(String.valueOf(diagInfoDTO.getDiagOrderId()));
                surveyTaskGroupQueryParam.setBusinessLine(1);
                surveyTaskGroupQueryParam.setUserPin(param.getUserPin());
                surveyTaskGroupQueryParam.setTenantType("JD8888");
                SurveyTaskGroupDTO surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroupBySourceOrderId(surveyTaskGroupQueryParam);
                if(Objects.isNull(surveyTaskGroupDTO)){
                    // 跳转到spu页面
                    Profiler.businessAlarm(UmpCustomKeyConstant.SURVEY_BENEFICIAL_USE_NO_PLAN, String.format("随访权益已经被使用,但无履约单信息,logId:%s,traceId:%s,beneficialId:%s,diagId:%s,userPin:%s,调用依赖接口%s",
                            MDC.get(SystemConstant.RX_LOGID),PfinderContext.getInstance().traceId(),param.getBeneficialId(),String.valueOf(diagInfoDTO.getDiagOrderId()),param.getUserPin(),"com.jd.newnethp.survey.plan.client.service.task.query.SurveyTaskQueryClient.queryTaskGroupBySourceOrderId"));
                    logger.info("PatientSurveyPlanServiceImpl-->getContentId 扣次权益未查询到随访信息,beneficialId:{},diagId:{},surveyTaskGroupQueryParam:{}",param.getBeneficialId(),diagInfoDTO.getDiagOrderId(),JsonUtil.toJSONString(surveyTaskGroupQueryParam));
                    return contentId;
                }
                contextMap.put("diagId",diagInfoDTO.getDiagOrderId());
                contextMap.put("taskGroupId",surveyTaskGroupDTO.getTaskGroupId());
                // 跳转履约页面
                contentId = ContentReplacementEnum.CONTENT_REPLACEMENT_2.getId();
            }
        }catch (Exception e){
            logger.info("PatientSurveyPlanServiceImpl-->getContentId,param:{}",JsonUtil.toJSONString(param),e);
        }
        return contentId;
    }


    private ServiceDetailResDTO buildResultForPaySkuServiceDetail(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        // 1. 返回数据
        ServiceDetailResDTO serviceDetailResDTO = new ServiceDetailResDTO();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "survey_plan_pay_sku_detail_config", ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        JSONObject servicePreview = duccConf.getJSONObject(SurveyPlanSkuConstants.SERVICE_PREVIEW);
        Map<String, Object> params = new HashMap<>();
        params.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, purchaseMainNavigationParam.getEntryMode());
        // 3. 通过不同的进入模式（以任务组进入 / 以模板进入）查询组装随访计划明细信息
        if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(purchaseMainNavigationParam.getEntryMode())) {
            SurveyTaskDateGroupPageQueryParam param = new SurveyTaskDateGroupPageQueryParam();
            param.setTaskGroupId(purchaseMainNavigationParam.getTaskGroupId());
            param.setTenantType(purchaseMainNavigationParam.getTenantType());
            param.setUserPin(purchaseMainNavigationParam.getUserPin());
            param.setBusinessLine(purchaseMainNavigationParam.getBusinessLine());
            param.setPageNo(purchaseMainNavigationParam.getPageNo());
            param.setPageSize(purchaseMainNavigationParam.getPageSize());
            param.setSendToKindPeople(1L);
            Pagination<SurveyTaskDateGroupDTO> surveyTaskDateGroupDTOPagination = surveyPlanRpcService.queryTaskDateGroupByPage(param);
            if (surveyTaskDateGroupDTOPagination == null || CollectionUtils.isEmpty(surveyTaskDateGroupDTOPagination.getData())) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> 任务随访明细信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_DETAIL_NULL);
            }
            params.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_DATA_GROUP, surveyTaskDateGroupDTOPagination);
        } else if (SurveyDataTypeEnum.SKU.getCode().equals(purchaseMainNavigationParam.getEntryMode())) {
            TemplateItemQueryParam param = new TemplateItemQueryParam();
            param.setTenantType(purchaseMainNavigationParam.getTenantType());
            param.setBusinessLine(purchaseMainNavigationParam.getBusinessLine());
            param.setTemplateId(purchaseMainNavigationParam.getTemplateId());
            param.setPageNo(purchaseMainNavigationParam.getPageNo());
            param.setPageSize(purchaseMainNavigationParam.getPageSize());
            //只查询患者任务
            param.setSendToKindPeople(1);
            Pagination<SurveyTemplateDateGroupDTO> surveyTemplateDateGroupDTOPagination = surveyPlanRpcService.queryTemplateItem(param);
            if (surveyTemplateDateGroupDTOPagination == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> 模板随访明细信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_DETAIL_NULL);
            }
            params.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE_DATA_GROUP, surveyTemplateDateGroupDTOPagination);
        }
        serviceDetailResDTO = (ServiceDetailResDTO) SurveySkuDetailModeDataBuilder
                .select(SurveyPlanSkuConstants.SERVICE_PREVIEW).buildModeData(params, servicePreview);
        // 5. 返回数据
        logger.info("PatientSurveyPlanServiceImpl#buildResultForServiceDetail -> serviceDetailResDTO={}", JsonUtil.toJSONString(serviceDetailResDTO));
        return serviceDetailResDTO;
    }

    private void checkParamForPaySkuServiceDetail(PurchaseMainNavigationParam param) {
        if (Objects.isNull(param) || Objects.isNull(param.getEntryMode())
                || Objects.isNull(param.getPageNo()) || Objects.isNull(param.getPageSize())) {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForPaySkuServiceDetail -> 参数错误base");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (SurveyDataTypeEnum.SKU.getCode().equals(param.getEntryMode())) {
            if (Objects.isNull(param.getTemplateId())) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForPaySkuServiceDetail -> 参数错误 templateId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(param.getEntryMode())) {
            if(StringUtil.isBlank(param.getUserPin())){
                throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
            }
            if (Objects.isNull(param.getTaskGroupId())) {
                logger.info("PatientSurveyPlanServiceImpl#checkParamForPaySkuServiceDetail -> 参数错误 taskGroupId");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } else {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForPaySkuServiceDetail -> 参数错误 entryMode");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(param.getTenantType())) {
            param.setTenantType("JD8888");
        }
        if (param.getBusinessLine() == null) {
            param.setBusinessLine(1);
        }
    }

    private void checkParamForMoreService(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#checkParamForMoreService -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        if (purchaseMainNavigationParam == null ||
                purchaseMainNavigationParam.getChannel() == null ||
                StringUtil.isBlank(purchaseMainNavigationParam.getUserPin()) ||
                purchaseMainNavigationParam.getTemplateId() == null ||
                (StringUtil.isBlank(purchaseMainNavigationParam.getDoctorPin()) && purchaseMainNavigationParam.getDoctorId() == null)
        ) {
            logger.info("PatientSurveyPlanServiceImpl#checkParamForMoreService -> 参数错误base");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(purchaseMainNavigationParam.getTenantType())) {
            purchaseMainNavigationParam.setTenantType("JD8888");
        }
        if (purchaseMainNavigationParam.getBusinessLine() == null) {
            purchaseMainNavigationParam.setBusinessLine(1);
        }
    }

    private MoreServiceResDTO buildResultForMoreService(PurchaseMainNavigationParam purchaseMainNavigationParam) {
        logger.info("PatientSurveyPlanServiceImpl#buildResultForMoreService -> purchaseMainNavigationParam={}", JsonUtil.toJSONString(purchaseMainNavigationParam));
        // 1. 返回数据
        MoreServiceResDTO moreServiceResDTO = new MoreServiceResDTO();
        // 2. 获取静态配置数据 TODO 做好数据降级
        JSONObject duccConf = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PURCHASE_SKU_DUCC_CONF, ""));
        if (duccConf == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForMoreService -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        JSONObject moreService = duccConf.getJSONObject("moreService");
        if (moreService == null) {
            logger.error("PatientSurveyPlanServiceImpl#buildResultForMoreService -> ducc静态数据moreService获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 3. 查询医生更多随访sku信息
        SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam = new SurveyPlanTemplateSkuParam();
        surveyPlanTemplateSkuParam.setTemplateId(purchaseMainNavigationParam.getTemplateId());
        surveyPlanTemplateSkuParam.setTenantId(purchaseMainNavigationParam.getTenantType());
        surveyPlanTemplateSkuParam.setUserPin(purchaseMainNavigationParam.getUserPin());
        if (StringUtil.isNotBlank(purchaseMainNavigationParam.getDoctorPin())) {
            surveyPlanTemplateSkuParam.setDocPin(purchaseMainNavigationParam.getDoctorPin());
        } else {
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorId(purchaseMainNavigationParam.getDoctorId());
            queryParam.setTenantId(purchaseMainNavigationParam.getTenantType());
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(queryParam, ClientUtil.buildNhpClientInfo(null));
            if (doctorBaseInfoClientDTO == null) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForMoreService -> 医生信息获取失败");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DOCTOR_NULL);
            }
            surveyPlanTemplateSkuParam.setDocPin(doctorBaseInfoClientDTO.getPin());
        }
        logger.info("PatientSurveyPlanServiceImpl#buildResultForMoreService surveyPlanTemplateSkuParam:{}", JsonUtil.toJSONString(surveyPlanTemplateSkuParam));
        List<SurveyPlanTemplateSkuDTO> otherTemplateSkus = surveyPlanRpcService.getOtherTemplateSkus(surveyPlanTemplateSkuParam);
        logger.info("PatientSurveyPlanServiceImpl#buildResultForMoreService otherTemplateSkus:{}", JsonUtil.toJSONString(otherTemplateSkus));
        // 4. 为每一个sku智能选券
        List<TemplateSku> templateSkuList = new ArrayList<>();
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        if (!CollectionUtils.isEmpty(otherTemplateSkus)) {
            for (SurveyPlanTemplateSkuDTO item : otherTemplateSkus) {
                futuresAmount.add(couponAmountAsyncService.asyncRecommendUsableCoupons(item, purchaseMainNavigationParam.getUserPin(), purchaseMainNavigationParam.getChannel(), MDC.get(SystemConstant.RX_LOGID), templateSkuList));
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("PatientSurveyPlanServiceImpl#buildResultForMoreService -> asyncRecommendUsableCoupons --> future.get", e);
            }
        }
        // 5. 返回数据
        moreServiceResDTO.setTitle(moreService.getString("title"));
        moreServiceResDTO.setDesc(moreService.getString("desc"));
        logger.info("PatientSurveyPlanServiceImpl#buildResultForMoreService templateSkuList:{}", JsonUtil.toJSONString(templateSkuList));
        List<TemplateSku> templateSkus = new ArrayList<>();
        if (!CollectionUtils.isEmpty(otherTemplateSkus)) {
            for (SurveyPlanTemplateSkuDTO templateSkuDTO : otherTemplateSkus) {
                for (TemplateSku templateSku : templateSkuList) {
                    if (Objects.isNull(templateSku)) continue;
                    if (templateSkuDTO.getTemplateId().equals(templateSku.getTemplateId())) {
                        templateSkus.add(templateSku);
                    }
                }
            }
        }

        moreServiceResDTO.setTemplateSkuList(templateSkus);

        logger.info("PatientSurveyPlanServiceImpl#buildResultForMoreService -> moreServiceResDTO={}", JsonUtil.toJSONString(moreServiceResDTO));
        return moreServiceResDTO;
    }

}
