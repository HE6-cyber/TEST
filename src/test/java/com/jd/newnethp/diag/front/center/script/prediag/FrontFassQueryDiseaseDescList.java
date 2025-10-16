package com.jd.newnethp.diag.front.center.script.prediag;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.health.scale.export.response.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PictureInfo;
import com.jd.newnethp.diag.front.center.service.diag.dto.NhpDiagSign;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagInfoDTO;
import com.jd.newnethp.order.center.query.export.model.DiagSignDTO;
import com.jd.newnethp.order.center.query.export.model.DiagSupplyInfoDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import com.jd.newnethp.order.center.query.export.param.QueryDiagSupplyInfoListParam;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemRelationQueryParam;
import com.jd.newnethp.trade.center.export.core.dto.DiseaseDescDTO;
import com.jd.newnethp.trade.center.export.core.dto.PicInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.SignInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.enums.TagNameEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;



/**
 * 查询主诉和补充资料列表页面信息
 * https://cf.jd.com/pages/viewpage.action?pageId=1265848336
 */
public class FrontFassQueryDiseaseDescList extends SingletonScript {


    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 可新增疾病描述资料次数
     */
    private static final Integer ADD_DISEASE_DESC_TIMES = 5;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @Autowired
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    @Autowired
    private VegaService vegaService;

    //yanfa03_online   跟对接人申请
    //@JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "yanfa03_online", token = "authorization9527")
    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy queryItemInfoByRelationJsfActuator;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryDiseaseDescList script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();

        Map param = binding.getVariables();
        if (Objects.isNull(param) || Objects.isNull(param.get("diagId")) || Objects.isNull(param.get("pin"))) {
            logger.error("FrontFassQueryDiseaseDescList script param is null");
            return result;
        }
        QueryDiagDetailByDiagIdParam diagQueryParam = JsonUtil.parseObject(JsonUtil.toJSONString(param), QueryDiagDetailByDiagIdParam.class);
        diagQueryParam.setUserPin(param.get("pin").toString());
        DiagDetailDTO diagDetail = diagDetailInfoRpc.queryDiagDetailByDiagId(diagQueryParam);
        if (Objects.isNull(diagDetail)|| Objects.isNull(diagDetail.getDiagInfo()) || Objects.isNull(diagDetail.getDiagSignList()) ) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryDiseaseDescList_ERROR, String.format("查询补充疾病描述列表异常, pin=%s, diagId=%s, logId=%s", param.get("pin"), param.get("diagId"), MDC.get(SystemConstant.RX_LOGID)));
            return result;
        }
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = null;
        try {
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorPin(diagDetail.getDiagInfo().getDoctorPin());
            queryParam.setTenantId(diagDetail.getDiagInfo().getTenantType());
            logger.info("FrontFassQueryDiseaseDescList script,queryParam={}", JsonUtil.toJSONString(queryParam));
            doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(queryParam);
            logger.info("FrontFassQueryDiseaseDescList script,doctorBaseInfoClientDTO={}", JsonUtil.toJSONString(doctorBaseInfoClientDTO));
        } catch (Throwable e) {
            logger.error("FrontFassQueryDiseaseDescList script,doctorBaseInfoClientDTO error", e);
        }

        //更改时间展示格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        // 患者信息
        if (Objects.nonNull(diagDetail.getDiagInfo()) && Objects.nonNull(diagDetail.getDiagInfo().getPatientId())) {
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setPatientId(diagDetail.getDiagInfo().getPatientId());
            patientInfoParam.setUserPin(param.get("pin").toString());
            patientInfoParam.setTenantId("8888");
            PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (Objects.nonNull(patientInfo)) {
                Map<String, Object> patientInfoResult = new HashMap<>();
                patientInfoResult.put("sex", patientInfo.getSex());
                patientInfoResult.put("age", patientInfo.getAge());
                // 患者姓名隐私处理
                Boolean res = userPrivacyExportRpc.getUserPrivacy(patientInfo.getUserPin());
                if (Objects.nonNull(patientInfo.getPatientName()) && !res) {
                    patientInfoResult.put("patientName", MaskUtil.maskPrivacyName(patientInfo.getPatientName()));
                } else {
                    patientInfoResult.put("patientName", patientInfo.getPatientName());
                }
                //判断医生/非医返回不同字段展示名称
                if (Objects.isNull(doctorBaseInfoClientDTO) || Objects.isNull(doctorBaseInfoClientDTO.getProfessionType()) || doctorBaseInfoClientDTO.getProfessionType() == 1) {
                    patientInfoResult.put("title", "患者信息");
                } else {
                    patientInfoResult.put("title", "用户信息");
                }
                result.put("patientInfo", patientInfoResult);
            }
        }

        try {
            //健康史信息
            //查询肝肾等补充疾病描述
            List<DiagSignDTO> signInfoDTOList = diagDetail.getDiagSignList();
            DiagInfoDTO diagInfo = diagDetail.getDiagInfo();
            Map<String, Object> patientHistoryResult = new HashMap<>();

            //问诊状态只有待接诊和已接诊才显示编辑健康史按钮
            patientHistoryResult.put("title", "健康史信息");
            boolean status = (diagDetail.getDiagInfo().getDiagnoseStatus() == null || diagDetail.getDiagInfo().getDiagnoseStatus() == 1 || diagDetail.getDiagInfo().getDiagnoseStatus() == 2)&&(diagDetail.getDiagInfo().getCancelStatus()!= 41 && diagDetail.getDiagInfo().getCancelStatus()!= 42);
            DiagChangeNumParam diagChangeNumParam = new DiagChangeNumParam();
            diagChangeNumParam.setDiagId(diagInfo.getPlatformDiagId());
            diagChangeNumParam.setUserPin(diagInfo.getUserPin());
            diagChangeNumParam.setType(DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT_HEALTH_HISTORY.getType());
            Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
            logger.info("FrontFassQueryDiseaseDescList script,status={},patientTimesResult={}", status, residueTimesResult);
            logger.info("FrontFassQueryDiseaseDescList script,diagDetail DiagnoseStatus={},CancelStatus={}", diagDetail.getDiagInfo().getDiagnoseStatus(),diagDetail.getDiagInfo().getCancelStatus());
            if (status && residueTimesResult <5) {
                patientHistoryResult.put("button", true);
            } else {
                patientHistoryResult.put("button", false);
            }

            if (CollectionUtil.isNotEmpty(signInfoDTOList)) {
                logger.info("FrontFassQueryDiseaseDescList script, signInfoDTOList={}", JsonUtil.toJSONString(signInfoDTOList));
                //获取最近的一个记录，因为页面只展示最后一次更新的数据
                DiagSignDTO diseaseSupplement = signInfoDTOList.stream().filter(item -> Objects.equals(item.getTagName(), "diseaseSupplement")).sorted(Comparator.comparing(DiagSignDTO::getCreated).reversed()).findFirst().orElse(null);
                logger.info("FrontFassQueryDiseaseDescList script, signInfoDTOList.patientHistory={}", JsonUtil.toJSONString(diseaseSupplement));
                List<Map<String, Object>> diseaseSupplementResult = new ArrayList<>();
                if (diseaseSupplement != null) {
                    Map<String, Object> diagSignMap = new HashMap<>();
                    List<Map<String, Object>> diseaseSupplementList = JsonUtil.parseObject(diseaseSupplement.getTagValue(), new TypeReference<List<Map<String, Object>>>() {
                    });
                    logger.info("FrontFassQueryDiseaseDescList script, signInfoDTOList.patientHistory.diseaseSupplementList={}", JsonUtil.toJSONString(diseaseSupplementList));
                    if (CollectionUtils.isNotEmpty(diseaseSupplementList)) {
                        diseaseSupplementList.stream().sorted(Comparator.comparing((Map<String, Object> paramMap) -> (int) paramMap.get("sort")));
                        diagSignMap.put("patientHistoryDesc", diseaseSupplementList);
                        diagSignMap.put("patientHistoryTime", Objects.nonNull(diseaseSupplement.getCreated()) ? sdf.format(diseaseSupplement.getCreated()) + "填写" : null);
                        diseaseSupplementResult.add(diagSignMap);
                    }
                }
                patientHistoryResult.put("patientHistoryDescList", diseaseSupplementResult);
                logger.info("FrontFassQueryDiseaseDescList script, patientHistoryResult={}", JsonUtil.toJSONString(patientHistoryResult));
            } else {
                patientHistoryResult.put("patientHistoryDescList", new ArrayList<>());
                logger.info("FrontFassQueryDiseaseDescList script, patientHistoryResult={}", JsonUtil.toJSONString(patientHistoryResult));
            }
            //现有逻辑此补充信息返回为健康史字段和编辑健康史字段的按钮
            result.put("patientHistory", patientHistoryResult);
            logger.info("FrontFassQueryDiseaseDescList script patientHistoryResult, result={}", JsonUtil.toJSONString(result));
        } catch (Exception e) {
            logger.error("FrontFassQueryDiseaseDescList script patientHistory, error=", e);
        }


        //主诉信息包含主诉，现病史，用药情况
        Map<String, Object> diagComplaintInfoResult = new HashMap<>();
        List<Map<String, Object>> diagComplaintResult = new ArrayList<>();
        //主诉
        //病情描述图片集合
        DiagInfoDTO diagInfo = null;
        TreeSet<Long> treeRecentTime=new TreeSet<>();
        try {
            List<PicInfoDTO> picInfoDTOS = diagDetail.getDiagSignList().stream()
                    .filter(i -> i.getTagName().equals(TagNameEnum.PIC_INFO.getTagName()))
                    .map(i -> JsonUtil.parseObject(i.getTagValue(), PicInfoDTO.class))
                    .collect(Collectors.toList());
            diagInfo = diagDetail.getDiagInfo();
            Map<String, Object> diseaseDescResult = new HashMap<>();

            diseaseDescResult.put("diseaseDescTime", Objects.nonNull(diagInfo.getOrderTime()) ? sdf.format(diagInfo.getOrderTime()) + "填写" : null);
            //主诉时间放入时间树中
            if (diagInfo.getOrderTime()!=null){
                treeRecentTime.add(diagInfo.getOrderTime().getTime());
            }
            diseaseDescResult.put("diseaseDesc", diagInfo.getDiseaseDesc());
            diseaseDescResult.put("diseaseDescPicInfo", picInfoDTOS);
            String innerBusinessDataStr = diagInfo.getInnerBusinessData();
            JSONObject innerJson = JsonUtil.parseObject(diagInfo.getInnerBusinessData());
            if(innerJson != null && CollectionUtil.isNotEmpty(innerJson.getJSONArray("videoFileKey"))){
                diseaseDescResult.put("videoFileKey", innerJson.getJSONArray("videoFileKey"));
            }

            //原有逻辑返回主诉
            result.put("diseaseDescDetail", diseaseDescResult);
            //现有逻辑返回主诉信息包含主诉
            Map<String, Object> diseaseDescResult1 = new HashMap<>();
            diseaseDescResult1.put("diseaseDesc", diagInfo.getDiseaseDesc());
            diseaseDescResult1.put("diseaseDescPicInfo", picInfoDTOS);
            if (innerJson != null && CollectionUtil.isNotEmpty(innerJson.getJSONArray("videoFileKey"))) {
                diseaseDescResult1.put("videoFileKey", innerJson.getJSONArray("videoFileKey"));
            }

            //判断医生/非医返回不同字段展示名称
            if ((Objects.isNull(doctorBaseInfoClientDTO) || Objects.isNull(doctorBaseInfoClientDTO.getProfessionType())) || doctorBaseInfoClientDTO.getProfessionType() == 1) {
                diseaseDescResult1.put("title", "主诉问题");
            } else {
                diseaseDescResult1.put("title", "咨询问题");
            }
            diagComplaintResult.add(diseaseDescResult1);
        } catch (Exception e) {
            logger.error("FrontFassQueryDiseaseDescList script diseaseDesc, error=", e);
        }
        //现病史、线下就诊和用药情况保存到结果中,并且返回这几者中最新的时间，如果都没有返回主诉填写时间
        String createTime = queryHealthAndDrugInfoListByDiagId(diagComplaintResult, diagDetail,treeRecentTime);
        if (createTime != null) {
            diagComplaintInfoResult.put("diseaseDescTime", createTime);
        }else {
            if (!treeRecentTime.isEmpty()){
                Long lastTime = treeRecentTime.last();
                Date datetime=new Date(lastTime);
                logger.info("FrontFassQueryDiseaseDescList script lastTime={},datetime={},treeRecentTime={}",lastTime,datetime,treeRecentTime);
                diagComplaintInfoResult.put("diseaseDescTime", sdf.format(datetime)+"填写");
            }
        }
        //判断医生/非医返回不同字段展示名称
        if (Objects.isNull(doctorBaseInfoClientDTO) || Objects.isNull(doctorBaseInfoClientDTO.getProfessionType()) || doctorBaseInfoClientDTO.getProfessionType() == 1) {
            diagComplaintInfoResult.put("title", "主诉信息");
        } else {
            diagComplaintInfoResult.put("title", "咨询信息");
        }
        //主诉信息保存在结果中
        diagComplaintInfoResult.put("diagComplaint", diagComplaintResult);
        result.put("diagComplaintInfo", diagComplaintInfoResult);
        //患者信息
        Map<String, Object> diagInfoResult = new HashMap<>();
        diagInfoResult.put("doctorId", diagInfo.getDoctorId());
        diagInfoResult.put("diagType", diagInfo.getDiagType());
        diagInfoResult.put("secondDepartmentName", diagInfo.getSecondDepartmentName());
        result.put("diagInfo", diagInfoResult);

        try {
            // 查询补充疾病描述
            List<SignInfoDTO> signInfoDTOS = querySupplement(diagDetail);
            Map<String, Object> addDiseaseDescriptionResult = new HashMap<>();
            //补充病情描述小于等于5次展示补充病情/图片按钮，大于5次则不展示此按钮,并且只有订单状态为待接诊时展示按钮
            DiagChangeNumParam diagChangeNumParam = new DiagChangeNumParam();
            diagChangeNumParam.setDiagId(diagInfo.getPlatformDiagId());
            diagChangeNumParam.setUserPin(diagInfo.getUserPin());
            diagChangeNumParam.setType(DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT.getType());
            Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
            logger.info("FrontFassQueryDiseaseDescList script,supplyDiseaseTimesResult={},diagInfo DiagnoseStatus={}", residueTimesResult, diagInfo.getDiagnoseStatus());
            if (Objects.isNull(residueTimesResult)){
                addDiseaseDescriptionResult.put("button", false);
            }
            //待接诊展示按钮
            boolean status = (diagDetail.getDiagInfo().getDiagnoseStatus() == null || diagDetail.getDiagInfo().getDiagnoseStatus() == 1)&&(diagDetail.getDiagInfo().getCancelStatus()!= 41 && diagDetail.getDiagInfo().getCancelStatus()!= 42);
            //校验次数和问诊单状态
            if (residueTimesResult<5 && status) {
                addDiseaseDescriptionResult.put("button", true);
            } else {
                addDiseaseDescriptionResult.put("button", false);
            }
            //判断医生/非医返回不同字段展示名称
            boolean doctorStatus=Objects.isNull(doctorBaseInfoClientDTO) || Objects.isNull(doctorBaseInfoClientDTO.getProfessionType()) || doctorBaseInfoClientDTO.getProfessionType() == 1;
            if (doctorStatus) {
                addDiseaseDescriptionResult.put("title", "补充病情");
                addDiseaseDescriptionResult.put("buttonTitle", "补充病情/图片");
            } else {
                addDiseaseDescriptionResult.put("title", "补充问题");
                addDiseaseDescriptionResult.put("buttonTitle", "补充问题/图片");
            }

            if (CollectionUtil.isNotEmpty(signInfoDTOS)) {
                List<Map<String, Object>> diagSignResult = new ArrayList<>();
                signInfoDTOS.forEach(signInfoDTO -> {
                    Map<String, Object> diagSignMap = new HashMap<>();
                    DiseaseDescDTO diseaseDesc = JsonUtil.parseObject(signInfoDTO.getTagValue(), DiseaseDescDTO.class);
                    logger.info("FrontFassQueryDiseaseDescList script,signInfoDTO.getTagValue={}", signInfoDTO.getTagValue());
                    logger.info("FrontFassQueryDiseaseDescList script,diseaseDesc={}", diseaseDesc);
                    if (Objects.nonNull(diseaseDesc)) {
                        diagSignMap.put("additionalDiseaseDesc", diseaseDesc.getDiseaseDesc());
                        diagSignMap.put("additionalDiseaseTime", Objects.nonNull(diseaseDesc.getCreateTime()) ? sdf.format(diseaseDesc.getCreateTime()) + "填写" : null);
                        diagSignMap.put("additionalDiseasePicInfo", diseaseDesc.getPicInfoDTOList());
                        diagSignMap.put("additionalDiseaseVideoKey", diseaseDesc.getVideoFileKey());
                        logger.info("FrontFassQueryDiseaseDescList script,diagSignMap={}", diagSignMap);
                        diagSignResult.add(diagSignMap);
                    }
                });
                addDiseaseDescriptionResult.put("additionalDiseaseDescription", diagSignResult);
            } else
            //病情未补充判断是否在问诊中,漏出按钮
            {
                addDiseaseDescriptionResult.put("additionalDiseaseDescription", new ArrayList<>());
            }
            //现有逻辑返回补充信息和按钮
            result.put("addDiseaseDescription", addDiseaseDescriptionResult);
        } catch (Exception e) {
            logger.error("FrontFassQueryDiseaseDescList script,addDiseaseDescription, error=", e);
        }

        //老逻辑补充病情返回字段，现已废弃不使用
        try {
            // 查询补充疾病描述
            List<SignInfoDTO> signInfoDTOS = querySupplementDisease(diagDetail);

            if (CollectionUtil.isNotEmpty(signInfoDTOS)) {
                List<Map<String, Object>> diagSignResult = new ArrayList<>();
                signInfoDTOS.forEach(signInfoDTO -> {
                    Map<String, Object> diagSignMap = new HashMap<>();
                    DiseaseDescDTO diseaseDesc = JsonUtil.parseObject(signInfoDTO.getTagValue(), DiseaseDescDTO.class);
                    if (Objects.nonNull(diseaseDesc)) {
                        diagSignMap.put("replenishDiseaseDesc", diseaseDesc.getDiseaseDesc());
                        diagSignMap.put("replenishDiseaseTime", Objects.nonNull(diseaseDesc.getCreateTime()) ? sdf.format(diseaseDesc.getCreateTime()) + "填写" : null);
                        diagSignMap.put("replenishDiseasePicInfo", diseaseDesc.getPicInfoDTOList());
                        diagSignResult.add(diagSignMap);
                    }
                });
                //原有逻辑返回补充信息
                result.put("replenishDiseaseDescList", diagSignResult);
            }

            //老逻辑健康史信息返回字段，现已废弃不使用
            //查询肝肾等补充疾病描述
            List<DiagSignDTO> signInfoDTOList = diagDetail.getDiagSignList();
            if (CollectionUtil.isNotEmpty(signInfoDTOList)) {
                logger.info("FrontFassQueryDiseaseDescList script, signInfoDTOList=", JsonUtil.toJSONString(signInfoDTOList));
                //获取最近的一个记录，因为页面只展示最后一次更新的数据
                DiagSignDTO diseaseSupplement = signInfoDTOList.stream().filter(item -> Objects.equals(item.getTagName(), "diseaseSupplement")).sorted(Comparator.comparing(DiagSignDTO::getCreated).reversed()).findFirst().orElse(null);
                List<Map<String, Object>> diseaseSupplementResult = new ArrayList<>();
                if (diseaseSupplement != null) {
                    Map<String, Object> diagSignMap = new HashMap<>();
                    List<Map<String, Object>> diseaseSupplementList = JsonUtil.parseObject(diseaseSupplement.getTagValue(), new TypeReference<List<Map<String, Object>>>() {
                    });
                    if (CollectionUtils.isNotEmpty(diseaseSupplementList)) {
                        diseaseSupplementList.stream().sorted(Comparator.comparing((Map<String, Object> paramMap) -> (int) paramMap.get("sort")));
                        diagSignMap.put("diseaseSupplementDesc", diseaseSupplementList);
                        diagSignMap.put("diseaseSupplementTime", Objects.nonNull(diseaseSupplement.getCreated()) ? sdf.format(diseaseSupplement.getCreated()) + "填写" : null);
                        diseaseSupplementResult.add(diagSignMap);
                    }
                }
                //逻辑返回补充信息
                result.put("diseaseSupplementDescList", diseaseSupplementResult);
            }
        } catch (Exception e) {
            logger.error("FrontFassQueryDiseaseDescList script, error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryDiseaseDescList_ERROR, String.format("查询交易接口补充疾病描述列表异常, pin=%s, diagId=%s, logId=%s", param.get("pin"), param.get("diagId"), MDC.get(SystemConstant.RX_LOGID)));
        }

        //获取量表答题结果
        buildQueryAnswerSheetList(result, diagDetail);
        //获取用户补充信息
        queryDiagSupplyInfoListByDiagId(result, diagDetail);
        logger.info("FrontFassQueryDiseaseDescList script result={}", JsonUtil.toJSONString(result));
        //返回PageTitle
        if (Objects.isNull(doctorBaseInfoClientDTO) || Objects.isNull(doctorBaseInfoClientDTO.getProfessionType()) || doctorBaseInfoClientDTO.getProfessionType() == 1) {
            result.put("pageTitle", "问诊卡");
        } else {
            result.put("pageTitle", "咨询卡");
        }
        return result;
    }

    /**
     * @param result
     */
    private void buildQueryAnswerSheetList(Map<String, Object> result, DiagDetailDTO diagDetail) {
        try {
            //增加ducc开关，方便在泰山上做预案
            Boolean answerSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "disease_desc_detail_answer_sheet_switch", true);
            if (!answerSwitch) {
                return;
            }
            //目前list中只有一个，为了兼容之后多个情况
            List<Map<String, Object>> queryAnswerSheetList = new ArrayList();
            Long scaleId = null;
            InnerBusinessData innerBusinessData = null;
            try {
                innerBusinessData = JsonUtil.parseObject(diagDetail.getDiagInfo().getInnerBusinessData(), InnerBusinessData.class);
                if (null != innerBusinessData && null != innerBusinessData.getScaleId()) {
                    scaleId = innerBusinessData.getScaleId();
                }
            } catch (Exception e) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryDiseaseDescList_ERROR, String.format("查询补充疾病描述列表异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
            }
            if (null == scaleId) {
                result.put("queryAnswerSheetList", queryAnswerSheetList);
                return;
            }
            String[] parameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemRelationQueryParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
            SurveyTaskItemRelationQueryParam surveyTaskItemRelationQueryParam = new SurveyTaskItemRelationQueryParam();
            surveyTaskItemRelationQueryParam.setDoctorId(diagDetail.getDiagInfo().getDoctorId());
            surveyTaskItemRelationQueryParam.setTenantType("JD8888");
            surveyTaskItemRelationQueryParam.setToolId(scaleId);
            surveyTaskItemRelationQueryParam.setPatientId(diagDetail.getDiagInfo().getPatientId());
            surveyTaskItemRelationQueryParam.setGenType(5);
            surveyTaskItemRelationQueryParam.setDiagId(diagDetail.getDiagInfo().getPlatformDiagId());
            Object[] args = new Object[]{surveyTaskItemRelationQueryParam, ClientUtil.buildNhpClientInfo(null)};
            //接口文档：https://cf.jd.com/pages/viewpage.action?pageId=233480147
            Object jsfResultObj = queryItemInfoByRelationJsfActuator.generalizationInvoke("queryItemInfoByRelation", parameterTypes, args);
            logger.info("FrontFassQueryDiseaseDescList buildQueryAnswerSheetList,surveyTaskItemRelationQueryParam:{},jsfResultObj:{}", JsonUtil.toJSONString(surveyTaskItemRelationQueryParam), jsfResultObj);
            JsfResult<List<SurveyTaskItemDTO>> jsfResult = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<List<SurveyTaskItemDTO>>>() {
            });
            if (null == jsfResult || CollectionUtils.isEmpty(jsfResult.getData())) {
                result.put("queryAnswerSheetList", queryAnswerSheetList);
                return;
            }
            queryAnswerSheetList.add(buildAnswerMap(jsfResult.getData().get(0)));
            result.put("queryAnswerSheetList", queryAnswerSheetList);
        } catch (Exception e) {
            logger.info("FrontFassQueryDiseaseDescList->获取答题结果失败,", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryDiseaseDescList_ERROR, String.format("查询补充疾病描述列表异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
    }


    /**
     * 用户补充资料信息
     *
     * @param result
     * @param diagDetail
     */
    private void queryDiagSupplyInfoListByDiagId(Map<String, Object> result, DiagDetailDTO diagDetail) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            List<String> codeList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_CARD_DETAIL_RECORD_CODE_LIST, String.class);
            QueryDiagSupplyInfoListParam queryDiagSupplyInfoListParam = new QueryDiagSupplyInfoListParam();
            queryDiagSupplyInfoListParam.setUserPin(diagDetail.getDiagInfo().getUserPin());
            queryDiagSupplyInfoListParam.setDiagId(diagDetail.getDiagInfo().getPlatformDiagId());
            queryDiagSupplyInfoListParam.setSupplyEnumList(codeList);
            List<DiagSupplyInfoDTO> diagSupplyInfoDTOS = diagDetailInfoRpc.queryDiagSupplyInfoListByDiagId(queryDiagSupplyInfoListParam);
            Map<String, DiagSupplyInfoDTO> diagSupplyInfoDTOMap = diagSupplyInfoDTOS.stream().collect(Collectors.toMap(DiagSupplyInfoDTO::getTagName, a -> a, (k1, k2) -> k1));
            for (String code : codeList) {
                DiagSupplyInfoDTO diagSupplyInfoDTO = diagSupplyInfoDTOMap.get(code);
                if (diagSupplyInfoDTO == null) {
                    continue;
                }
                String tagValue = diagSupplyInfoDTO.getTagValue();
                JSONObject tagValueJson = JsonUtil.parseObject(tagValue);

                Map<String, Object> recordMap = new HashMap<>();
                recordMap.put("diseaseDesc", tagValueJson.getString("diseaseDesc"));
                recordMap.put("diseaseDescTime", Objects.nonNull(diagSupplyInfoDTO.getCreated()) ? sdf.format(diagSupplyInfoDTO.getCreated()) + "填写" : null);
                List<PicInfoDTO> picInfoDTOS = JsonUtil.parseArray(tagValueJson.getString("picInfo"), PicInfoDTO.class);
                if (CollectionUtil.isNotEmpty(picInfoDTOS)) {
                    List<PictureInfo> pictureInfoDtoList = new ArrayList<>();
                    for (PicInfoDTO picInfoDTO : picInfoDTOS) {
                        PictureInfo pictureInfo = new PictureInfo();
                        pictureInfo.setCompressImgUrl(picInfoDTO.getSmallPicInfoDTO().getOriginalUrl());
                        pictureInfo.setCompressImgShortUrl(picInfoDTO.getSmallPicInfoDTO().getCompressUrl());
                        pictureInfo.setCompressImgWidth(picInfoDTO.getSmallPicInfoDTO().getPicWide());
                        pictureInfo.setCompressImgHeight(picInfoDTO.getSmallPicInfoDTO().getPicHigh());
                        pictureInfo.setOriginalImgKey(picInfoDTO.getPicKey());
                        pictureInfo.setOriginalImgUrl(picInfoDTO.getOriginalPicInfoDTO().getOriginalUrl());
                        pictureInfo.setOriginalImgWidth(picInfoDTO.getOriginalPicInfoDTO().getPicWide());
                        pictureInfo.setOriginalImgHeight(picInfoDTO.getOriginalPicInfoDTO().getPicHigh());
                        pictureInfoDtoList.add(pictureInfo);
                    }
                    recordMap.put("picDtoList", pictureInfoDtoList);
                }
                recordMap.put("videoFileKey", tagValueJson.getJSONArray("videoFileKey"));
                result.put(diagSupplyInfoDTO.getTagName(), recordMap);
            }
        } catch (Throwable e) {
            logger.error("FrontFassQueryDiseaseDescList->queryDiagSupplyInfoListByDiagId,error", e);
        }
    }

    /**
     * 量表信息处理
     */
    private Map<String, Object> buildAnswerMap(SurveyTaskItemDTO surveyTaskItemDTO) {
        Map<String, Object> answerMap = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        /*//现有逻辑返回名称为中医生命评价量表
        answerMap.put("title","中医生命评价量表");*/
        //原有逻辑返回名称为中医问诊单（男/女）
        answerMap.put("scaleName", surveyTaskItemDTO.getItemName());
        answerMap.put("answerResultUrl", surveyTaskItemDTO.getViewAnswerUrl());
        answerMap.put("answerText", surveyTaskItemDTO.getAnswerQuestionString());
        answerMap.put("answerTime", Objects.nonNull(surveyTaskItemDTO.getFeedbackTime()) ? sdf.format(surveyTaskItemDTO.getFeedbackTime()) + "填写" : null);
        return answerMap;
    }

    private List<SignInfoDTO> querySupplementDisease(DiagDetailDTO diagDetail) {
        List<DiagSignDTO> diagSignList = diagDetail.getDiagSignList();
        List<NhpDiagSign> diagSigns = getDiagSigns(diagSignList);
        logger.info("FrontFassQueryDiseaseDescList querySupplementDisease.result{}", JsonUtil.toJSONString(diagSigns));
        if (CollectionUtil.isEmpty(diagSigns)) {
            return null;
        }
        List<SignInfoDTO> resultList = new ArrayList<>();
        Map<Date, List<NhpDiagSign>> signMap = new HashMap<>();
        for (NhpDiagSign sign : diagSigns) {
            // 这里取 Created 字段作为分组标准
            Date createTime = sign.getCreated();
            if (signMap.containsKey(createTime)) {
                signMap.get(createTime).add(sign);
            } else {
                List<NhpDiagSign> list = new ArrayList<>();
                list.add(sign);
                signMap.put(createTime, list);
            }
        }
        for (Date date : signMap.keySet()) {
            List<NhpDiagSign> list = signMap.get(date);
            SignInfoDTO sign = new SignInfoDTO();
            DiseaseDescDTO diseaseDescDTO = new DiseaseDescDTO();
            List<PicInfoDTO> picInfoDTOS = new ArrayList<>();
            list.forEach(digSign -> {
                String tagValue = digSign.getTagValue();
                //tagvalue为补充的主诉实体类
                DiseaseDescDTO diseaseDesc = JsonUtil.parseObject(tagValue, DiseaseDescDTO.class);
                if (Objects.nonNull(diseaseDesc) && StringUtil.isNotBlank(diseaseDesc.getDiseaseDesc())) {
                    diseaseDescDTO.setDiseaseDesc(diseaseDesc.getDiseaseDesc());
                }
                if (Objects.nonNull(diseaseDesc) && !CollectionUtil.isEmpty(diseaseDesc.getPicInfoDTOList())) {
                    picInfoDTOS.addAll(diseaseDesc.getPicInfoDTOList());
                }

                diseaseDescDTO.setCreateTime(diseaseDesc.getCreateTime());
            });
            diseaseDescDTO.setPicInfoDTOList(picInfoDTOS);
            sign.setTagValue(JsonUtil.toJSONString(diseaseDescDTO));
            sign.setTagName(TagNameEnum.DISEASE_DESC.getTagName());
            resultList.add(sign);
        }
        logger.info("FrontFassQueryDiseaseDescList querySupplementDisease result={}", JsonUtil.toJSONString(diagSigns));
        resultList.sort(Comparator.comparing(SignInfoDTO::getTagValue)
                .thenComparing(tagValue -> {
                    JSONObject jsonObject = JSONObject.parseObject(String.valueOf(tagValue));
                    return jsonObject.getLong("createTime");
                }));
        return resultList;
    }

    private List<SignInfoDTO> querySupplement(DiagDetailDTO diagDetail) {
        List<DiagSignDTO> diagSignList = diagDetail.getDiagSignList();
        List<NhpDiagSign> diagSigns = getDiagSigns(diagSignList);
        logger.info("FrontFassQueryDiseaseDescList querySupplementDisease.result={}", JsonUtil.toJSONString(diagSigns));
        if (CollectionUtil.isEmpty(diagSigns)) {
            return null;
        }
        List<SignInfoDTO> resultList = new ArrayList<>();
        Map<Date, List<NhpDiagSign>> signMap = new HashMap<>();
        for (NhpDiagSign sign : diagSigns) {
            // 这里取 Created 字段作为分组标准
            Date createTime = sign.getCreated();
            if (signMap.containsKey(createTime)) {
                signMap.get(createTime).add(sign);
            } else {
                List<NhpDiagSign> list = new ArrayList<>();
                list.add(sign);
                signMap.put(createTime, list);
            }
        }
        for (Date date : signMap.keySet()) {
            List<NhpDiagSign> list = signMap.get(date);
            SignInfoDTO sign = new SignInfoDTO();
            DiseaseDescDTO diseaseDescDTO = new DiseaseDescDTO();
            List<PicInfoDTO> picInfoDTOS = new ArrayList<>();
            List<String> videoFileKey = new ArrayList<>();
            list.forEach(digSign -> {
                String tagValue = digSign.getTagValue();
                //tagvalue为补充的主诉实体类
                DiseaseDescDTO diseaseDesc = JsonUtil.parseObject(tagValue, DiseaseDescDTO.class);
                if (Objects.nonNull(diseaseDesc) && StringUtil.isNotBlank(diseaseDesc.getDiseaseDesc())) {
                    diseaseDescDTO.setDiseaseDesc(diseaseDesc.getDiseaseDesc());
                }
                if (Objects.nonNull(diseaseDesc) && !CollectionUtil.isEmpty(diseaseDesc.getPicInfoDTOList())) {
                    picInfoDTOS.addAll(diseaseDesc.getPicInfoDTOList());
                }
                if (Objects.nonNull(diseaseDesc) && !CollectionUtil.isEmpty(diseaseDesc.getVideoFileKey())) {
                    videoFileKey.addAll(diseaseDesc.getVideoFileKey());
                }
                diseaseDescDTO.setCreateTime(diseaseDesc.getCreateTime());
            });
            diseaseDescDTO.setPicInfoDTOList(picInfoDTOS);
            diseaseDescDTO.setVideoFileKey(videoFileKey);
            sign.setTagValue(JsonUtil.toJSONString(diseaseDescDTO));
            sign.setTagName(TagNameEnum.DISEASE_DESC.getTagName());
            resultList.add(sign);
        }
        logger.info("FrontFassQueryDiseaseDescList querySupplementDisease result={}", JsonUtil.toJSONString(diagSigns));
        resultList.sort(Comparator.comparing(SignInfoDTO::getTagValue)
                .thenComparing(tagValue -> {
                    JSONObject jsonObject = JSONObject.parseObject(String.valueOf(tagValue));
                    return jsonObject.getLong("createTime");
                }));
        return resultList;
    }

    private List<NhpDiagSign> getDiagSigns(List<DiagSignDTO> signList) {
        if (CollectionUtil.isEmpty(signList)) {
            return null;
        }
        return signList.stream()
                .filter(nhpDiagSign -> TagNameEnum.DISEASE_DESC.getTagName().equals(nhpDiagSign.getTagName()))
                .map(this::toNhpDiagSign)
                .collect(Collectors.toList());
    }

    private NhpDiagSign toNhpDiagSign(DiagSignDTO diagSign) {
        NhpDiagSign nhpDiagSign = new NhpDiagSign();
        nhpDiagSign.setTagName(diagSign.getTagName());
        nhpDiagSign.setTagValue(diagSign.getTagValue());
        nhpDiagSign.setCreated(diagSign.getCreated());
        return nhpDiagSign;
    }

    /**
     * 用户现病史、线下就诊、用药情况信息
     *
     * @param result
     * @param diagDetail
     */
    private String queryHealthAndDrugInfoListByDiagId(List<Map<String, Object>> result, DiagDetailDTO diagDetail,TreeSet<Long> treeRecentTime) {
        try {
            String createTime=null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            List<String> codeList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_CARD_DETAIL_RECORD_CODE_LIST, String.class);
            logger.info("FrontFassQueryDiseaseDescList->queryHealthAndDrugInfoListByDiagId,codeList={}",codeList);
            if (!codeList.contains("historyOfPresentIllness")){
                codeList.add("historyOfPresentIllness");
            }
            logger.info("FrontFassQueryDiseaseDescList->queryHealthAndDrugInfoListByDiagId,codeList={}",codeList);
            QueryDiagSupplyInfoListParam queryDiagSupplyInfoListParam = new QueryDiagSupplyInfoListParam();
            queryDiagSupplyInfoListParam.setUserPin(diagDetail.getDiagInfo().getUserPin());
            queryDiagSupplyInfoListParam.setDiagId(diagDetail.getDiagInfo().getPlatformDiagId());
            queryDiagSupplyInfoListParam.setSupplyEnumList(codeList);
            List<DiagSupplyInfoDTO> diagSupplyInfoDTOS = diagDetailInfoRpc.queryDiagSupplyInfoListByDiagId(queryDiagSupplyInfoListParam);
            logger.info("FrontFassQueryDiseaseDescList->queryHealthAndDrugInfoListByDiagId,diagSupplyInfoDTOS={}",diagSupplyInfoDTOS);
            Map<String, DiagSupplyInfoDTO> diagSupplyInfoDTOMap = diagSupplyInfoDTOS.stream().collect(Collectors.toMap(DiagSupplyInfoDTO::getTagName, a -> a, (k1, k2) -> k1));
            logger.info("FrontFassQueryDiseaseDescList->queryHealthAndDrugInfoListByDiagId,diagSupplyInfoDTOMap={}",diagSupplyInfoDTOMap);
            for (String code : codeList) {
                DiagSupplyInfoDTO diagSupplyInfoDTO = diagSupplyInfoDTOMap.get(code);
                if (diagSupplyInfoDTO == null) {
                    continue;
                }
                String tagValue = diagSupplyInfoDTO.getTagValue();
                JSONObject tagValueJson = JsonUtil.parseObject(tagValue);
                Map<String, Object> recordMap = new HashMap<>();
                recordMap.put("diseaseDesc", tagValueJson.getString("diseaseDesc"));
                //recordMap.put("diseaseDescTime", Objects.nonNull(diagSupplyInfoDTO.getCreated()) ? sdf.format(diagSupplyInfoDTO.getCreated()) + "填写" : null);
                List<PicInfoDTO> picInfoDTOS = JsonUtil.parseArray(tagValueJson.getString("picInfo"), PicInfoDTO.class);
                /*if(CollectionUtil.isNotEmpty(picInfoDTOS)){
                    List<PictureInfo> pictureInfoDtoList = new ArrayList<>();
                    for(PicInfoDTO picInfoDTO : picInfoDTOS) {
                        PictureInfo pictureInfo = new PictureInfo();
                        pictureInfo.setCompressImgUrl(picInfoDTO.getSmallPicInfoDTO().getOriginalUrl());
                        pictureInfo.setCompressImgShortUrl(picInfoDTO.getSmallPicInfoDTO().getCompressUrl());
                        pictureInfo.setCompressImgWidth(picInfoDTO.getSmallPicInfoDTO().getPicWide());
                        pictureInfo.setCompressImgHeight(picInfoDTO.getSmallPicInfoDTO().getPicHigh());
                        pictureInfo.setOriginalImgKey(picInfoDTO.getPicKey());
                        pictureInfo.setOriginalImgUrl(picInfoDTO.getOriginalPicInfoDTO().getOriginalUrl());
                        pictureInfo.setOriginalImgWidth(picInfoDTO.getOriginalPicInfoDTO().getPicWide());
                        pictureInfo.setOriginalImgHeight(picInfoDTO.getOriginalPicInfoDTO().getPicHigh());
                        pictureInfoDtoList.add(pictureInfo);
                    }*/
                recordMap.put("diseaseDescPicInfo", picInfoDTOS);
                if (CollectionUtil.isNotEmpty(tagValueJson.getJSONArray("videoFileKey"))) {
                    recordMap.put("videoFileKey", tagValueJson.getJSONArray("videoFileKey"));
                }
                if (diagSupplyInfoDTO.getTagName().equals("drugRecord") || diagSupplyInfoDTO.getTagName().equals("historyOfPresentIllness") || diagSupplyInfoDTO.getTagName().equals("visitRecord")) {
                    if (diagSupplyInfoDTO.getTagName().equals("historyOfPresentIllness")) {
                        recordMap.put("title", "现病史");
                        createTime=Objects.nonNull(diagSupplyInfoDTO.getCreated()) ? sdf.format(diagSupplyInfoDTO.getCreated()) + " 智能医助采集" : null;
                    } else if (diagSupplyInfoDTO.getTagName().equals("drugRecord")) {
                        recordMap.put("title", "用药情况");
                        if (diagSupplyInfoDTO.getCreated() != null) {
                            logger.info("FrontFassQueryDiseaseDescList->drugRecord={}",diagSupplyInfoDTO.getCreated());
                            treeRecentTime.add(diagSupplyInfoDTO.getCreated().getTime());
                        }
                    } else {
                        if (diagSupplyInfoDTO.getCreated() != null) {
                            logger.info("FrontFassQueryDiseaseDescList->drugRecord={}",diagSupplyInfoDTO.getCreated());
                            treeRecentTime.add(diagSupplyInfoDTO.getCreated().getTime());
                        }
                        recordMap.put("title", "线下就诊");
                    }
                    result.add(recordMap);
                }
            }
            return createTime;
        } catch (Throwable e) {
            logger.error("FrontFassQueryDiseaseDescList->queryHealthAndDrugInfoListByDiagId,error", e);
        }
        return null;
    }
}



