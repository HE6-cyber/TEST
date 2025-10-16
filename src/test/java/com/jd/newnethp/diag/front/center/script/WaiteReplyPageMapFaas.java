package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;
import com.jd.nethp.export.enums.PayStatusEnum;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.export.triage.dto.LatestReferralApplyDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.dto.PageDetailDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorDiagAvgDurationExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageInfoServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.DiagReportData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 待接诊接口补充配置
 * @author chenweixu3
 * @date 2023/3/24 6:32 PM
 **/
public class WaiteReplyPageMapFaas extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    static InvokeMeta surveyItemQueryClientJsf = new InvokeMeta();
    static String surveyMethodName;
    static {
        surveyItemQueryClientJsf.setAlias("yanfa03_online");
        surveyItemQueryClientJsf.setTimeout(5000);
        surveyItemQueryClientJsf.setToken("authorization9527");
        surveyItemQueryClientJsf.setInterfaceId("com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient");
        surveyMethodName = "queryItemByItemId";
    }

    static InvokeMeta patientExtendsInfoQueryExportServiceJsf = new InvokeMeta();

    static String queryPatientMethodName;
    static {
        patientExtendsInfoQueryExportServiceJsf.setAlias("yanfa03_online");
        patientExtendsInfoQueryExportServiceJsf.setTimeout(5000);
        patientExtendsInfoQueryExportServiceJsf.setToken("1qaz2wsx");
        patientExtendsInfoQueryExportServiceJsf.setInterfaceId("com.jd.pop.patient.client.service.extend.PatientExtendsInfoQueryExportService");
        queryPatientMethodName = "queryPatientExtendsInfo";
    }

    static InvokeMeta getPatientExtendsInfoQueryExportServiceJsf = new InvokeMeta();
    static String queryPatientContactListMethodName;
    static {
        getPatientExtendsInfoQueryExportServiceJsf.setAlias("yanfa03_online");
        getPatientExtendsInfoQueryExportServiceJsf.setTimeout(5000);
        getPatientExtendsInfoQueryExportServiceJsf.setToken("1qaz2wsx");
        getPatientExtendsInfoQueryExportServiceJsf.setInterfaceId("com.jd.pop.patient.client.service.contact.PatientContactQueryExportService");
        queryPatientContactListMethodName = "queryPatientContactList";
    }

    static Map<Long, String> toolIdIconUrlMap = new HashMap<>();
    static {
        //tool_id：1225314832950281 抑郁自评量表
        //tool_id：1225315810681857 焦虑自评量表
        //tool_id：1225303517352585 症状自评量表

        toolIdIconUrlMap.put(1225314832950281L,"https://img11.360buyimg.com/imagetools/jfs/t1/150969/24/33037/2399/64585d7bF3e12a76a/109e78c3ee6aa3e3.png");
        toolIdIconUrlMap.put(1225315810681857L,"https://img14.360buyimg.com/imagetools/jfs/t1/223290/11/22782/2413/64585d7eF6737a93d/fbe3377b84bf486c.png");
        toolIdIconUrlMap.put(1225303517352585L,"https://img10.360buyimg.com/imagetools/jfs/t1/185568/1/35163/1123/64ba7ae6Fff426544/69918e14f4f565e6.png");
        //症状自评量表 测试用id
        toolIdIconUrlMap.put(1227374129144834L,"https://img10.360buyimg.com/imagetools/jfs/t1/185568/1/35163/1123/64ba7ae6Fff426544/69918e14f4f565e6.png");
    }

    private static final List<Integer> HIDE_WXXCX_SCENE = Lists.newArrayList(684,754,815,816,864,865,873,876,871,872,880,881);

    private static final List<Integer> NOT_SHOW_KEFU_SCENE = Lists.newArrayList(754,755,815,816,864,865,873,876,871,872,880,881);

    private static final List<Integer> OUT_IM_SCENE_LIST = Lists.newArrayList(600,598,689,754,755,815,816,864,865,873,876);

    private static final  List<Integer> FINANCE_FIRST_SCENE_LIST = Lists.newArrayList(28,35,106,146,147);

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private EnvUtil envUtil;

    @Autowired
    private DoctorDiagAvgDurationExportServiceRpc doctorDiagAvgDurationExportServiceRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;


    @Resource
    private TriageInfoServiceRpc triageInfoServiceRpc;

    @Override
    public Object run(Binding binding) {
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        logger.info("WaiteReplyPageMapFaas param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if (Objects.isNull(paramObj)) {
            logger.error("WaiteReplyPageMapFaas paaiteReplyPageMapFaas param:ramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> param = (Map<String, Object>) paramObj;
        if (MapUtils.isEmpty(param)) {
            logger.error("WaiteReplyPageMapFaas param is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        DiagDetailDTO diagDetailDTO = (DiagDetailDTO) param.get("diagDetailDTO");
        Map waiteReplyPageMap = (Map) param.get("waiteReplyPageMap");
        if (Objects.isNull(diagDetailDTO) || MapUtils.isEmpty(waiteReplyPageMap)) {
            logger.error("WaiteReplyPageMapFaas diagDetailDTO or waiteReplyPageMap is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        PageDetailDTO pageDetailDTO = null;
        if (param.containsKey("pageDetailDTO")) {
            pageDetailDTO = (PageDetailDTO) param.get("pageDetailDTO");
        }

        DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
        logger.info("WaiteReplyPageMapFaas diagInfoDTO:{}", JsonUtil.toJSONString(diagInfoDTO));
        String loginType = (String) param.get("loginType");
//        String businessData = diagInfoDTO.getBusinessData();
//        if(StringUtil.isNotBlank(businessData)){
//            JSONObject businessDataJson = JsonUtil.parseObject(businessData);
//            if(businessDataJson.containsKey("loginType")){
//                loginType = businessDataJson.getString("loginType");
//            }
//        }
        //待接诊页标题
        this.buildTitle(waiteReplyPageMap, diagInfoDTO);
        //待接诊页副标题
        this.buildSubTitle(waiteReplyPageMap, diagInfoDTO);
        //待接诊页预期管理消息
        this.anticipatedManagementMessages(waiteReplyPageMap, diagInfoDTO);
        if (Objects.nonNull(diagInfoDTO)) {
            InnerBusinessData innerBusinessDataInfo = diagInfoDTO.getInnerBusinessDataInfo();
            // 483场景下的卡片信息
            Integer business = Objects.nonNull(innerBusinessDataInfo) ? innerBusinessDataInfo.getBusinessScene() : null;
            if (483 == business || business == 504) {
                //试金石灰度
                PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(diagInfoDTO.getUserPin(), "Get483DiagScript", null, true);
                if (pageTouchstoneResult.getGrayscaleResultBool()) {
                    // 483场景下的卡片信息
                    logger.info("483场景下的卡片信息开始,483场景下的卡片信息开始={}",diagInfoDTO.getPlatformDiagId());
                    put483bisinessInfo(waiteReplyPageMap, diagInfoDTO, actuator);
                }
            }
            // 极速电话是否转诊标记 场景值 37 159 449
            if (37 == business || 159 == business || 449 == business) {
                //是否转诊过
                if(Objects.nonNull(diagInfoDTO.getInnerBusinessDataInfo()) && StringUtil.isNotBlank(diagInfoDTO.getInnerBusinessDataInfo().getReferralSid())){
                    waiteReplyPageMap.put("referral",true);
                }else {
                    waiteReplyPageMap.put("referral",false);
                }
            }
            // 微信小程序引导信息，引导用户去微信小程序
            Map wxAppletGuidanceInfo = getWxGuidanceInfo(diagInfoDTO,waiteReplyPageMap,loginType);
            if (Objects.nonNull(wxAppletGuidanceInfo)) {
                waiteReplyPageMap.put("wxGuidanceInfo",wxAppletGuidanceInfo);
            }

            // 757场景，多出一个等待医生接诊卡
            if (757 == business) {
                Map drugWaitReplyCard = new HashMap();
                drugWaitReplyCard.put("icon", "https://s2-relay.360buyimg.com/relay/c/cut/7/380c249314706725e0a7fb57a32d26b4");
                drugWaitReplyCard.put("title", "正在为您匹配医生，请不要离开");
                drugWaitReplyCard.put("descs", Lists.newArrayList("医生需要充分了解患者病情，依据实际情况开具处方，请您注意如实回复医生，提供必要的资料。"));
                waiteReplyPageMap.put("drugWaitReplyCard", drugWaitReplyCard);
            }
        }
        // 获取关键值 分诊二级科室id、订单场景值
        String triageDepCode = null;
        Integer businessScene = null;
        String tenantType = null;
        try {
            triageDepCode = diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getPreTriageBusinessData().getTriageDepCode();
            businessScene = diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene();
            tenantType = diagDetailDTO.getDiagInfoDTO().getTenantType();
        } catch (Exception e) {
            // 取不到当做没有
        }
        if (StringUtil.isNotEmpty(tenantType))
            waiteReplyPageMap.put("tenantType",tenantType);

        List<Integer> pifukeSceneList = new ArrayList<>();
        pifukeSceneList.add(114);
        pifukeSceneList.add(115);
        pifukeSceneList.add(6);
        List<String> pifukeDepCodeList = new ArrayList<>();
        pifukeDepCodeList.add("7300035");
        pifukeDepCodeList.add("7300239");
        pifukeDepCodeList.add("7300036");
        pifukeDepCodeList.add("7300099");
        if (Objects.nonNull(businessScene) && pifukeSceneList.contains(businessScene) && Objects.nonNull(triageDepCode) && pifukeDepCodeList.contains(triageDepCode)) {
            waiteReplyPageMap.put("prfukeCard", "https://img11.360buyimg.com/imagetools/jfs/t1/235095/14/33470/116859/67612bf6Fb51b3782/67b428bc50a45aec.png");
        }
        if(NOT_SHOW_KEFU_SCENE.contains(businessScene) || Objects.equals(loginType,"16")){
            waiteReplyPageMap.put("allShow",false);
        }
        //获取接诊后跳转地址
        buildReplyJumpUrl(waiteReplyPageMap, diagInfoDTO,loginType);
        // 处理检查单主诉卡上的查看报告按钮
        buildGotoReportDetail4JianCha(waiteReplyPageMap, diagInfoDTO.getInnerBusinessDataInfo());

        //转诊文案下发
        buildTransferDTO(diagInfoDTO,pageDetailDTO,waiteReplyPageMap);
        // 处理待接诊卡片底部的安全协议
        buildCardSecureAgreement(waiteReplyPageMap,diagInfoDTO);
        //卡片信息补充
        buildCardInfo(waiteReplyPageMap,diagInfoDTO);

        // 主诉卡文案调整，根据https://joyspace.jd.com/pages/lFdc1p9DNhfNRPlUgil6需求，所有待接诊页面的提单卡卡片标题、患者的文案都调整
        waiteReplyPageMap.put("cardName", "用户信息");
        waiteReplyPageMap.put("userLabel", "姓名");
        waiteReplyPageMap.put("descLabel", "主诉");



        return param;
    }


    /**
     * 是否是待接诊 并且不是取消状态
     * @param diagInfo
     * @return boolean
     */
    private boolean isWaitPay(DiagInfoDTO diagInfo){
        boolean status = DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())
                && (CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfo.getCancelStatus())
                || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(diagInfo.getCancelStatus()))
                && PayStatusEnum.PAID.getPayStatus().equals(diagInfo.getPayStatus());
        return  status;
    }

    /**
     * 构建转诊卡片
     * @param diagInfoDTO
     * @param pageDetailDTO
     * @param waiteReplyPageMap
     */
    private void buildTransferDTO(DiagInfoDTO diagInfoDTO, PageDetailDTO pageDetailDTO,Map waiteReplyPageMap){
        try {
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(),InnerBusinessData.class);
            Integer interrogationReferralCount = innerBusinessData.getInterrogationReferralCount();
            boolean waitPay = isWaitPay(diagInfoDTO);
            if (interrogationReferralCount != null && interrogationReferralCount > 0
                    && waitPay){
                //只要是转诊，下发文案
                waiteReplyPageMap.put("subTitle","24小时未接单自动退");
                LatestReferralApplyDTO latestReferralApplyDTO = triageInfoServiceRpc.queryDiagLatestTransferApplyInfo(diagInfoDTO.getUserPin(),diagInfoDTO.getOrderId());
                if (latestReferralApplyDTO != null) {
                    Integer applyType = latestReferralApplyDTO.getApplyType();
                    //5（退改转申请）  1（转诊申请未处理）
                    if (Objects.equals(applyType,5) && Objects.equals(latestReferralApplyDTO.getReferralStatus(),1)){
                        Map<String,Object> transferApplyDTO = new HashMap<String,Object>();
                        transferApplyDTO.put("cardTitle","转诊申请");
                        transferApplyDTO.put("cardHeadPic","https://img12.360buyimg.com/imagetools/jfs/t1/620/25/19761/26408/63286ba7E069da9c3/09662e151a62e865.png");
                        transferApplyDTO.put("cardMessagePrefix","您好，检测到当前问诊医生无法解决您的问题，为帮您匹配更合适的医生，平台为您转诊至");
                        transferApplyDTO.put("leftButton","取消问诊");
                        transferApplyDTO.put("rightButton","确认转诊");
                        transferApplyDTO.put("cardMessageSuffix","");
                        transferApplyDTO.put("secondDepartmentCode",latestReferralApplyDTO.getTargetSecondDepartmentCode());
                        transferApplyDTO.put("secondDepartmentName",latestReferralApplyDTO.getTargetSecondDepartmentName());
                        if (pageDetailDTO != null ){
                            pageDetailDTO.setTransferApplyInfoDTO(transferApplyDTO);
                        }
                    }
                }
            }
            logger.info("WaiteReplyPageMapFaas->buildTransferDTO,waiteReplyPageMap={}",JsonUtil.toJSONString(waiteReplyPageMap));
        }catch (Exception e){
            logger.error("WaiteReplyPageMapFaas->buildTransferDTO-error",e);
        }
    }


    private void buildCardInfo(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO) {
        String businessData = diagInfoDTO.getBusinessData();
        JSONObject businessDataJson = new JSONObject();
        if(StringUtil.isNotBlank(businessData)){
            businessDataJson = JsonUtil.parseObject(businessData);
        }
        if (!waiteReplyPageMap.containsKey("healthInfo") && businessDataJson.containsKey("healthInfoSummary")){
            waiteReplyPageMap.put("healthLabel","健康信息");
            waiteReplyPageMap.put("healthInfo",businessDataJson.get( "healthInfoSummary"));
        }
        if (diagInfoDTO.getInnerBusinessDataInfo() != null && Integer.valueOf(757).equals(diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene())){
            waiteReplyPageMap.put("diseaseDesc",businessDataJson.get( "diseaseInfo"));
            if (!waiteReplyPageMap.containsKey("medicineInfo") && businessDataJson.containsKey("medicineInfo")){
                waiteReplyPageMap.put("medicineLabel","药品需求");
                waiteReplyPageMap.put("medicineInfo",businessDataJson.get( "medicineInfo"));
            }
        }
    }

    /**
     * 处理待接诊卡片底部的安全协议
     * @param waiteReplyPageMap
     * @param diagInfoDTO
     */
    private void buildCardSecureAgreement(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO) {
        if (TenantTypeEnum.JD_JD.getCode().equals(diagInfoDTO.getTenantType())) {
            waiteReplyPageMap.put("secureIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/180558/37/50396/6135/67207896F6e7b8395/29281961c97ef3b1.png");
            waiteReplyPageMap.put("secureTips", "3项权威安全认证·保障您的隐私安全");
        }
    }

    private void buildTitle(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO){
        String title = null;
        JSONObject businessDataJson = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
        //专家团队灵活分工进入待接诊页展示文案 https://joyspace.jd.com/pages/xdMFa8rAb4qL5C3I0DL6
        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfoDTO.getDiagType())
                && businessDataJson != null && businessDataJson.getJSONObject("orderTags") != null
                && Objects.equals(businessDataJson.getJSONObject("orderTags").getInteger("multipleTeams"), 1)){
            title = "团队服务详情";
        }
        if(StringUtil.isNotBlank(title)){
            waiteReplyPageMap.put("pageTitle", title);
        }
    }

    private void buildSubTitle(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO){
        String subTitle = null;
        JSONObject businessDataJson = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
        //专家团队灵活分工进入待接诊页展示文案 https://joyspace.jd.com/pages/xdMFa8rAb4qL5C3I0DL6
        if(DiagCheckUtil.checkDiagStatusIsWaitReply(diagInfoDTO.getDiagnoseStatus(), diagInfoDTO.getCancelStatus()) && DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfoDTO.getDiagType())
                && businessDataJson != null && businessDataJson.getJSONObject("orderTags") != null
                && Objects.equals(businessDataJson.getJSONObject("orderTags").getInteger("multipleTeams"), 1)){
            subTitle = "已提醒医生，请耐心等待";
        }
        if(StringUtil.isNotBlank(subTitle)){
            waiteReplyPageMap.put("subTitle", subTitle);
        }
    }

    /**
     * 预期管理消息
     * @param waiteReplyPageMap
     * @param diagInfoDTO
     */
    private void anticipatedManagementMessages(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO){
        try {
            String expectedMessagesRemind = null;
            JSONObject businessDataJson = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
            //专家团队灵活分工进入待接诊页展示文案 https://joyspace.jd.com/pages/xdMFa8rAb4qL5C3I0DL6
            if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfoDTO.getDiagType())
                    && businessDataJson != null && businessDataJson.getJSONObject("orderTags") != null
                    && Objects.equals(businessDataJson.getJSONObject("orderTags").getInteger("multipleTeams"), 1)){
                Long doctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId();
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(doctorId);
                doctorDetailClientParam.setTenantId(StringUtil.isBlank(diagInfoDTO.getTenantType()) ? "JD8888" : diagInfoDTO.getTenantType());
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDurationDTO = doctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration(doctorId);
                String action = Objects.equals(doctorBaseInfoClientDTO.getProfessionType(), 1) ? "接诊" : "接单";
                String doctorName = Objects.equals(doctorBaseInfoClientDTO.getProfessionType(), 1) ? doctorBaseInfoClientDTO.getDocName() + "医生" : doctorBaseInfoClientDTO.getDocName();
                Long waitTime = getWaitTime(doctorTwReceptDiagDurationDTO);
                String waitDurationInfo = getWaitDurationInfo(waitTime);
                if(StringUtil.isBlank(waitDurationInfo)){
                    expectedMessagesRemind = MessageFormat.format("我们已将您的问题发送给{0}，请您耐心等待，{0}{1}会短信通知您。", doctorName, action);
                } else {
                    expectedMessagesRemind = MessageFormat.format("根据{0}平时工作习惯推断，一般会在下单后{1}左右{2}，{0}{2}会短信通知您，请留意短信。", doctorName, waitDurationInfo, action);
                }
            }
            if(StringUtil.isNotBlank(expectedMessagesRemind)){
                waiteReplyPageMap.put("expectedMessagesRemind", expectedMessagesRemind);
            }
        } catch (Throwable e) {
            logger.error("WaiteReplyPageMapFaas->anticipatedManagementMessages,error", e);
        }
    }

    private void buildReplyJumpUrl(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO,String loginType){
        try {
            if(diagInfoDTO == null){
                return;
            }
            //假IM页医生接诊后跳转地址
            String replyJumpUrl = "https://im.healthjd.com/im/?diagId=" + diagInfoDTO.getPlatformDiagId();
            if(OUT_IM_SCENE_LIST.contains(diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene()) || Objects.equals(loginType,"16")){
                replyJumpUrl = "https://outim.healthjd.com/chat/inquiry?diagId=" + diagInfoDTO.getPlatformDiagId();
            }
            if(diagInfoDTO.getInnerBusinessDataInfo() == null || StringUtil.isBlank(diagInfoDTO.getBusinessData())){
                waiteReplyPageMap.put("replyJumpUrl", replyJumpUrl);
            }
            if(FINANCE_FIRST_SCENE_LIST.contains(diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene())){
                replyJumpUrl = replyJumpUrl + "&from=financeFirst";
            }
            String sid = StringUtil.isNotBlank(diagInfoDTO.getInnerBusinessDataInfo().getSid()) ? diagInfoDTO.getInnerBusinessDataInfo().getSid() : diagInfoDTO.getInnerBusinessDataInfo().getGid();
            if(StringUtil.isNotBlank(sid)){
                String businessData = diagInfoDTO.getBusinessData();
                JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                String graySign = businessDataJson.getString("graySign");
                if(Objects.equals(graySign, "3")){
                    replyJumpUrl = envUtil.isYfb() ? "https://u8s0.m.jd.com/JDF_DoctorIm/im?jdfSid=" + sid : "https://hlc.m.jd.com/JDF_DoctorIm/im?jdfSid=" + sid ;
                }
            }
            waiteReplyPageMap.put("replyJumpUrl", replyJumpUrl);
        } catch (Throwable e) {
            logger.error("WaiteReplyPageMapFaas->buildReplyJumpUrl,error", e);
        }
    }

    private void put483bisinessInfo(Map waiteReplyPageMap, DiagInfoDTO diagInfoDTO,JsfActuator actuator) {
        logger.info("WaiteReplyPageMapFaas->put483bisinessInfo,diagInfoDTO={}", JsonUtil.toJSONString(diagInfoDTO));
        Map<String, Object> mentalityConsult = new HashMap<>();
        // 483场景下的卡片信息
        mentalityConsult.put("title", "评估任务");
        mentalityConsult.put("titleIco", "https://img12.360buyimg.com/imagetools/jfs/t1/307408/38/16868/1642/687495b7F5c17018b/aeee60cab98ca591.png");
        mentalityConsult.put("content", "为更准确评估您的状态，您可以在等待期间完成以下评估任务");
        List<Map<String, Object>> dtos = new ArrayList<>();

        // 个人信息 查询患者档案信息
        putPatientInfo(diagInfoDTO, actuator, dtos);
        // 量表信息
        putSurveyInfo(diagInfoDTO, actuator, dtos);
        mentalityConsult.put("sheetList",dtos);
        waiteReplyPageMap.put("mentalityConsult",mentalityConsult);
        //是否转诊过
        if(Objects.nonNull(diagInfoDTO.getInnerBusinessDataInfo()) && StringUtil.isNotBlank(diagInfoDTO.getInnerBusinessDataInfo().getReferralSid())){
            waiteReplyPageMap.put("referral",true);
        }else {
            waiteReplyPageMap.put("referral",false);
        }

        logger.info("WaiteReplyPageMapFaas->put483bisinessInfo,waiteReplyPageMap={}", JsonUtil.toJSONString(waiteReplyPageMap));
    }
    //
    private void putSurveyInfo(DiagInfoDTO diagInfoDTO, JsfActuator actuator, List<Map<String, Object>> dtos) {
        logger.info("量表开始");
        JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
        if (Objects.nonNull(businessData)) {
            JSONArray itemIds = businessData.getJSONArray("surveyItemIdList");
            if (CollectionUtils.isEmpty(itemIds)) {
                return;
            }
            //psychologicalSscale 心理量表测评  不展示量表 PRD：https://joyspace.jd.com/pages/qpX5EtQXyjMGfAgaAnBu
            if(Objects.equals(diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene(), 483) && Objects.equals(businessData.getString("channelSource"), "psychologicalSscale")){
                return;
            }
            Map<Long,Map<String, Object>> map = new HashMap<>();
            for(int i = 0; i < itemIds.size(); i++) {
                Long itemId = itemIds.getLong(i);
                logger.info("WaiteReplyPageMapFaas->putSurveyInfo,itemId={}", itemId);
                String[] itemParameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemQueryParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
                Map paramMap = new HashMap();
                paramMap.put("itemId",itemId);
                paramMap.put("patientId",diagInfoDTO.getPatientId());
                paramMap.put("tenantType",diagInfoDTO.getTenantType());
                Map buildClientInfo = buildClientInfo();
                Object[] itemArgs = new Object[]{paramMap, buildClientInfo};
                Object itemJsfResultObj = actuator.invoke(surveyItemQueryClientJsf, surveyMethodName, itemParameterTypes, itemArgs);
                logger.info("WaiteReplyPageMapFaas->put483bisinessInfo,itemJsfResultObj={}", JsonUtil.toJSONString(itemJsfResultObj));


                if (Objects.nonNull(itemJsfResultObj)) {
                    JSONObject surveyItem = JsonUtil.parseObject(JsonUtil.toJSONString(itemJsfResultObj));
                    JSONObject item = surveyItem.getJSONObject("data");
                    String itemName = item.getString("itemName");
                    Integer taskItemStatus = item.getInteger("taskItemStatus");
                    String answerUrl = item.getString("jumpUrl");
                    Long toolId = item.getLong("toolId");
                    Map<String, Object> jlDto = new HashMap<>();
                    String icon = toolIdIconUrlMap.get(toolId);
                    jlDto.put("ico",StringUtil.isNotBlank(icon) ? icon : "https://img11.360buyimg.com/imagetools/jfs/t1/150969/24/33037/2399/64585d7bF3e12a76a/109e78c3ee6aa3e3.png");
                    jlDto.put("title",itemName);
                    if (3 == taskItemStatus || 4 == taskItemStatus) {
                        jlDto.put("buttonName","已完成");
                    } else {
                        jlDto.put("buttonName","待测评");
                    }
                    String returnUrl= "https://m.healthjd.com/s/quickinquirybeforeaccept?diagId=" + diagInfoDTO.getPlatformDiagId() +"&orderId=" + diagInfoDTO.getOrderId();
                    try {
                        returnUrl = URLEncoder.encode(returnUrl, "UTF-8");
                    } catch (Throwable e) {
                        logger.error("量表链接转换异常");
                    }
                    //String buttonUrl = answerUrl + "&ReturnUrl=" + returnUrl;
                    String buttonUrl = answerUrl + "&ReturnUrl=-1";
                    jlDto.put("buttonUrl",buttonUrl);
                    map.put(itemId,jlDto);
                    dtos.add(jlDto);
                }
            }
        }
    }

    private void putPatientInfo(DiagInfoDTO diagInfoDTO, JsfActuator actuator, List<Map<String, Object>> dtos) {
        String[] parameterTypes = new String[]{"com.jd.pop.patient.client.domain.extend.PatientExtendsInfoClientParam", "com.jd.pop.patient.client.domain.JSFClientInfo"};
        Map param = new HashMap();
        param.put("patientId",diagInfoDTO.getPatientId());
        param.put("patientPin",diagInfoDTO.getUserPin());
        Map jsfClientInfo = buildJsfClientInfo();
        Object[] args = new Object[]{param, jsfClientInfo};
        Object jsfResultObj = actuator.invoke(patientExtendsInfoQueryExportServiceJsf, queryPatientMethodName, parameterTypes, args);
//        logger.info("WaiteReplyPageMapFaas->putPatientInfo,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if (Objects.nonNull(jsfResultObj)) {
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONObject patientExtendsInfo = jsonObject.getJSONObject("data");
            logger.info("WaiteReplyPageMapFaas->putContactPatientInfo,patientExtendsInfo={}", JsonUtil.toJSONString(patientExtendsInfo));
            Map<String, Object> grDto = new HashMap<>();
            grDto.put("buttonName","已完成");
            if (Objects.nonNull(patientExtendsInfo)) {
                Integer education = patientExtendsInfo.getInteger("education");
                Integer psychCounseling = patientExtendsInfo.getInteger("psychCounseling");
                if (null == education || null == psychCounseling) {
                    grDto.put("buttonName","待完善");
                } else {
                    String[] parameterContactTypes = new String[]{"com.jd.pop.patient.client.domain.contact.PatientContactQueryParam", "com.jd.pop.patient.client.domain.JSFClientInfo"};
                    Map paramMao = new HashMap();
                    param.put("patientId",diagInfoDTO.getPatientId());
                    Set<Integer> contactTypes = new HashSet<>();
                    contactTypes.add(1);
                    param.put("contactTypes",contactTypes);
                    Map contactClientInfo = buildJsfClientInfo();
                    Object[] contactArgs = new Object[]{paramMao, contactClientInfo};
                    Object jsfcontactResultObj = actuator.invoke(getPatientExtendsInfoQueryExportServiceJsf, queryPatientContactListMethodName, parameterContactTypes, contactArgs);
                    logger.info("WaiteReplyPageMapFaas->putContactPatientInfo,jsfcontactResultObj={}", JsonUtil.toJSONString(jsfcontactResultObj));
                    if (Objects.nonNull(jsfcontactResultObj)) {
                        JSONObject contactJsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfcontactResultObj));
                        JSONObject contactPatientExtendsInfo = contactJsonObject.getJSONObject("data");
                        logger.info("WaiteReplyPageMapFaas->putContactPatientInfo,contactPatientExtendsInfo={}", JsonUtil.toJSONString(contactPatientExtendsInfo));
                        if (Objects.nonNull(contactPatientExtendsInfo) && CollectionUtils.isNotEmpty(contactPatientExtendsInfo.getJSONArray("data"))) {
                            JSONObject contactPatient = (JSONObject)contactPatientExtendsInfo.getJSONArray("data").get(0);
                            String name = contactPatient.getString("name");
                            String contactEncrypted = contactPatientExtendsInfo.getString("contactEncrypted");
                            if (StringUtil.isBlank(name) || StringUtil.isBlank(contactEncrypted)) {
                                grDto.put("buttonName","待完善");
                            }
                        }
                    }
                }
            }
            grDto.put("ico","https://img14.360buyimg.com/imagetools/jfs/t1/146654/11/32957/1733/64585d7bFab0175ec/4079ea66eb92bb79.png");
            grDto.put("title","个人信息");
            grDto.put("buttonUrl",String.format("https://laputa.jd.com/healthRecords/recordsInfo/basicInformation?tenantUnid=8888_3_hy-patient_22_qymIAe&patientId=%s", diagInfoDTO.getPatientId()));
            dtos.add(grDto);
        } else {
            Map<String, Object> grDto = new HashMap<>();
            grDto.put("ico","https://img14.360buyimg.com/imagetools/jfs/t1/146654/11/32957/1733/64585d7bFab0175ec/4079ea66eb92bb79.png");
            grDto.put("title","个人信息");
            grDto.put("buttonName","待完善");
            grDto.put("buttonUrl",String.format("https://laputa.jd.com/healthRecords/recordsInfo/basicInformation?tenantUnid=8888_3_hy-patient_22_qymIAe&patientId=%s", diagInfoDTO.getPatientId()));
            dtos.add(grDto);
        }
    }


    /**
     * 获取等待时长
     *
     * @param waitTime
     * @return
     */
    private static String getWaitDurationInfo(Long waitTime) {
        if (waitTime == null || waitTime == 0) {
            return null;
        }

        Duration waitDuration = Duration.ofMinutes(waitTime);
        double hours = waitDuration.getSeconds() / (1.0 * 60 * 60);

        if (hours > 1) {
            return String.format("%d小时", (int) Math.ceil(hours));
        }

        double minutes = waitDuration.getSeconds() / (1.0 * 60);

        if (minutes > 30) {
            return "1小时";
        } else if (waitDuration.toMinutes() > 15) {
            return "30分钟";
        } else {
            return "15分钟";
        }
    }


    /**
     * 获取个人白天平均接诊时长，单位：分钟
     *
     * @param receptionDuration
     * @return
     */
    private static Long getWaitTime(DoctorTwReceptDiagDurationDTO receptionDuration) {
        if (ObjectUtils.isEmpty(receptionDuration)) {
            return null;
        }

        BigDecimal averageDuration;
        LocalDateTime currentTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String formattedTime = currentTime.format(formatter);
        int hour = Integer.parseInt(formattedTime.split(":")[0]);
        if (hour >= 5 && hour < 18) {
            //白天
            averageDuration = receptionDuration.getPersonDayAverageDuration();
        } else if (hour >= 18 && hour < 24) {
            //晚上
            averageDuration = receptionDuration.getPersonNightAverageDuration();
        } else {
            //凌晨
            averageDuration = receptionDuration.getPersonMidnightAverageDuration();
        }

        if (ObjectUtils.isEmpty(averageDuration)) {
            return null;
        }

        averageDuration = averageDuration.setScale(0, RoundingMode.CEILING);
        return averageDuration.longValue();
    }


    private Map buildJsfClientInfo() {
        Map map = new HashMap();
        map.put("appId", FrontConstant.APP_ID);
        map.put("appName", "queryPatientExtendsInfo");
        map.put("clientIp", "127.0.0.1");
        map.put("sourceMethod", "select");
        return map;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "QueryAfterDiagOrderListByUserScript");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }

    private Map getWxGuidanceInfo(DiagInfoDTO diagInfoDTO,Map waiteReplyPageMap,String loginType) {
        Integer businessScene = diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene();
        if(HIDE_WXXCX_SCENE.contains(businessScene) || Objects.equals(loginType,"16")){
            waiteReplyPageMap.remove("wechatNotFootCopyWriter");
            waiteReplyPageMap.remove("wechatNoCotent");
            waiteReplyPageMap.remove("wechatNoFoot");
            waiteReplyPageMap.put("isWeChat",false);
            return null;
        }
        if (Objects.equals(businessScene, BusinessSceneEnum.ZHANWAI_JURUI.getType()) || Objects.equals(businessScene, BusinessSceneEnum.ZHANWAI_BORUI.getType())){
            return null;
        }
        boolean targeted = Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(10000))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(10037))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(20000))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(30000))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(10001))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(10003))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(20003))
                || Objects.equals(diagInfoDTO.getDiagType(), Integer.valueOf(30003));
        if (targeted) {
            Map wxGuidanceInfo = new HashMap<>();
            // 获取微信小程序引导信息，引导用户到小程序
            Map wxAppletGuidanceInfo = new HashMap<>();
            wxAppletGuidanceInfo.put("title", "京东互联网医院小程序");
            wxAppletGuidanceInfo.put("subtitle", "使用微信小程序，医生消息不漏接");
            wxAppletGuidanceInfo.put("contentImg", "https://img13.360buyimg.com/imagetools/jfs/t1/107957/7/49797/61782/66d5aeb7F355a1684/2bb364428b20a23a.png");
            wxAppletGuidanceInfo.put("buttonText", "打开京东互联网医院微信小程序");
            wxAppletGuidanceInfo.put("buttonBubbleImg", "https://img14.360buyimg.com/imagetools/jfs/t1/249363/28/18056/3533/66d5aedfFe10feeff/f50f84b41a34e53a.png");
            wxGuidanceInfo.put("wxAppletGuidanceInfo", wxAppletGuidanceInfo);

            // 获取微信公众号引导信息，引导用户关注公众号
            Map wxOfficialAccountGuidanceInfo = new HashMap<>();
            wxOfficialAccountGuidanceInfo.put("title", "关注京东互联网医院公众号");
            wxOfficialAccountGuidanceInfo.put("subtitle", "点击关注“京东互联网医院公众号” ，不漏接，随时聊");
            wxOfficialAccountGuidanceInfo.put("contentImg", "https://img11.360buyimg.com/imagetools/jfs/t1/226520/1/32492/125842/67611a8eF8088b2f0/e19dbd52f97c733e.png");
            wxOfficialAccountGuidanceInfo.put("buttonText", "点击后长按二维码关注");
            wxOfficialAccountGuidanceInfo.put("buttonBubbleImg", "https://img14.360buyimg.com/imagetools/jfs/t1/249363/28/18056/3533/66d5aedfFe10feeff/f50f84b41a34e53a.png");
            wxOfficialAccountGuidanceInfo.put("wxOfficialAccountQrCodeImg", "https://img13.360buyimg.com/imagetools/jfs/t1/235447/40/25964/312620/66d6a14bF2b34a19f/5e17b8e2426bcba2.png");
            wxGuidanceInfo.put("wxOfficialAccountGuidanceInfo", wxOfficialAccountGuidanceInfo);
            return wxGuidanceInfo;
        } else {
            return null;
        }
    }

    /**
     * 检查单主诉卡上的查看报告按钮
     * @param waitReplyPageMap
     * @param innerBusinessData
     */
    private void buildGotoReportDetail4JianCha(Map waitReplyPageMap, InnerBusinessData innerBusinessData) {
        logger.info("WaiteReplyPageMapFaas->buildGotoReportDetail4JianCha->waitReplyPageMap:{}, innerBusinessData:{}", JsonUtil.toJSONString(waitReplyPageMap),JsonUtil.toJSONString(innerBusinessData));
        if (Objects.nonNull(innerBusinessData) && CollectionUtil.isNotEmpty(innerBusinessData.getDiagReportDataList())) {
            for (DiagReportData diagReportData : innerBusinessData.getDiagReportDataList()) {
                // 10005 代表检查单  20241114 其桔说循环判断innerBusinessData中的DiagReportDataList，只要有一条DiagReportType==10005就是检查单
                if (Objects.equals("10005", diagReportData.getDiagReportType()) && Objects.nonNull(diagReportData.getDiagReportId())) {
                    Map button = new HashMap(2);
                    button.put("text", "查看报告");
                    String jumpUrl = envUtil.isYfb() ? "https://laputa-yf.healthjd.com/checklist/pages/index/index?fid=report&pageFrom=im&sheetId=" + diagReportData.getDiagReportId()
                            : "https://laputa.healthjd.com/checklist/pages/index/index?fid=report&pageFrom=im&sheetId=" + diagReportData.getDiagReportId() ;
                    button.put("jumpUrl", jumpUrl);
                    waitReplyPageMap.put("diseaseDescButton", button);
                    break;
                }
            }
        }
    }
}