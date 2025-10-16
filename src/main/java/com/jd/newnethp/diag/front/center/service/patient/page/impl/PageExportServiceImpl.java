package com.jd.newnethp.diag.front.center.service.patient.page.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.health.medical.examination.export.dto.CheckReportUrlDTO;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.dto.HomePagePitInfoFrontDTO;
import com.jd.newnethp.diag.front.center.export.dto.PageDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.ReportDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ShowContentKeyEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.page.PageExportService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medical.CheckReportForManExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.HomePageInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.PatientIndexGwExportService;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagExtendsInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/30 18:02
 */
@Service
public class PageExportServiceImpl implements PageExportService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;
    @Autowired
    private CheckReportForManExportServiceRpc checkReportForManExportServiceRpc;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    @Autowired
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Autowired
    private PatientIndexGwExportService patientIndexGwExportService;
    /**
     * 医生服务
     */
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private UserInfoSDKService userInfoService;
    @Autowired
    private AdvertInfoServiceRpc advertInfoServiceRpc;

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Autowired
    private VegaService vegaService;

    /**
     * https://joyspace.jd.com/sheets/A9ZCc1UqKC5DMsFAk9WM
     * @param userPin
     * @param orderId
     * @return
     */
    @Override
    public PageDetailDTO getWaiteReplyPageData(String userPin, Long orderId,String loginType) {
        PageDetailDTO pageDetailDTO = new PageDetailDTO();

        DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        //增加用户pin-orderId 的强校验
        if (diagDetailDTO==null || diagDetailDTO.getDiagInfoDTO() == null || StringUtil.isEmpty(diagDetailDTO.getDiagInfoDTO().getUserPin()) || !diagDetailDTO.getDiagInfoDTO().getUserPin().equals(userPin)){
            return pageDetailDTO;
        }
        DiagInfoDTO diagInfo = diagDetailDTO.getDiagInfoDTO();
        if (diagInfo==null){
            return pageDetailDTO;
        }
        JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getInnerBusinessData());
        //设置患者信息隐藏处理
        this.setUserPrivacy(diagInfo,userPin);
        Map waiteReplyPageMap=new HashMap();
        waiteReplyPageMap.put("patientName",diagInfo.getPatientName());
        waiteReplyPageMap.put("patientSex",diagInfo.getPatientSex());
        waiteReplyPageMap.put("patientAge",diagInfo.getPatientAgeString());
        waiteReplyPageMap.put("diseaseDesc",diagInfo.getDiseaseDesc());
        waiteReplyPageMap.put("diagnoseStatus",diagInfo.getDiagnoseStatus());
        waiteReplyPageMap.put("diagId",diagInfo.getPlatformDiagId());
        waiteReplyPageMap.put("businessType",diagInfo.getBusinessType());
        waiteReplyPageMap.put("serviceType",diagInfo.getServiceType());
        waiteReplyPageMap.put("doctorName",diagInfo.getDoctorName());
        waiteReplyPageMap.put("receptionDoctorId",diagInfo.getReceptionDoctorId());
        waiteReplyPageMap.put("orderId",diagInfo.getOrderId());
        waiteReplyPageMap.put("payTime",diagInfo.getPayTime());
        waiteReplyPageMap.put("countdownTime",diagInfo.getPayTime());
        try {
            waiteReplyPageMap.put("triageDepCode",diagInfo.getInnerBusinessDataInfo().getPreTriageBusinessData().getTriageDepCode());
        } catch (Exception e) {
            // do nothing
        }
        waiteReplyPageMap.put("patientId",diagInfo.getPatientId());



        //病情描述卡片
        DiagExtendsInfoDTO diagExtendsInfoDTO = diagDetailDTO.getDiagExtendsInfoDTO();
        if(diagExtendsInfoDTO != null && StringUtil.isNotBlank(diagExtendsInfoDTO.getDiseasePic())){
            waiteReplyPageMap.put("diseasePic",diagExtendsInfoDTO.getDiseasePic());
        }
        //视频信息
        if(jsonObject != null){
            waiteReplyPageMap.put("videoFileKey",jsonObject.get("videoFileKey"));
        }

        //是否屏蔽  1：否  2：是
        waiteReplyPageMap.put("shieldType",1);
        InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
        if(innerBusinessDataInfo != null){
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_SHIELD_SCENE, innerBusinessDataInfo.getBusinessScene()+"")){
                waiteReplyPageMap.put("shieldType",2);
            }
        }

        //isQuickVideo（极速视频呼叫入口是否展示）serviceType 为 2 并且 businessType 为 3 时 展示 true 否则展示 false
        if(ServiceTypeEnum.VIDEO.getId().equals(diagInfo.getServiceType()) &&
            BusinessTypeEnum.FAST_DIAG.getType().equals(diagInfo.getBusinessType())
        ){
            waiteReplyPageMap.put("isQuickVideo",true);
        }else {
            waiteReplyPageMap.put("isQuickVideo",false);
        }

        Integer businessScene = 0;
        if(StringUtil.isNotBlank(diagInfo.getInnerBusinessData())){
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);

            if(innerBusinessData !=null && innerBusinessData.getBusinessScene() !=null){
                businessScene = innerBusinessData.getBusinessScene();
                waiteReplyPageMap.put("businessScene",businessScene);
            }

            //设置倒计时时间，如果有转诊就用修改时间，如果没有就用支付时间
            if(innerBusinessData.getInterrogationReferralCount()!=null){
                waiteReplyPageMap.put("countdownTime",diagInfo.getModified());
                waiteReplyPageMap.put("pollingModel",2);

            }else{
                waiteReplyPageMap.put("countdownTime",diagInfo.getPayTime());
                waiteReplyPageMap.put("pollingModel",1);
            }


            //“小鸟快验”，获取报告列表
            List<Long> reportIdList = innerBusinessData.getReportIdList();
            if(CollectionUtil.isNotEmpty(reportIdList)){
                List<ReportDTO> reportList = getCheckReportByOrderIdReportIds(userPin, reportIdList);
                if(CollectionUtil.isNotEmpty(reportList)){
                    waiteReplyPageMap.put("reportList",reportList);
                }
            }
        }

        //判断如果订单已取消，则返回取消状态
        if(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus()) || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())){
            waiteReplyPageMap.put("diagnoseStatus",CancelStatusEnum.CANCELED.getCancelStatus());
        }

//        allShow（是否展示表扬医生和联系客服）businessScene 为 99 时返回 false 否则 返回 true
        if(BusinessSceneEnum.TRADITIONAL_CHINESE_MEDICINE_PRESCRIPTION.getType().equals(businessScene)
            ||BusinessSceneEnum.MEI_XIN.getType().equals(businessScene) || BusinessSceneEnum.ZHANWAI_JURUI.getType().equals(businessScene) || BusinessSceneEnum.ZHANWAI_BORUI.getType().equals(businessScene)){
            waiteReplyPageMap.put("allShow",false);
        }else{
            waiteReplyPageMap.put("allShow",true);
        }


        //待接诊页配置
        String waiteReplyPage= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.WAITEREPLYPAGE, "");
        if(logger.isInfoEnabled()) {
            logger.info("PageExportServiceImpl-->getWaiteReplyPageData--> waiteReplyPage:{}", waiteReplyPage);
        }
        JSONObject waiteReplyPageJsonObject = JsonUtil.parseObject(waiteReplyPage);

        waiteReplyPageMap.put("sysMessage",waiteReplyPageJsonObject.getString("sysMessage"));

        // 夜间速诊待接诊页面判断待接诊超长时间
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdA"))) {
            waiteReplyPageMap.put("nfdA", waiteReplyPageJsonObject.getString("nfdA"));
        }
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdB"))) {
            waiteReplyPageMap.put("nfdB", waiteReplyPageJsonObject.getString("nfdB"));
        }
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdC"))) {
            waiteReplyPageMap.put("nfdC", waiteReplyPageJsonObject.getString("nfdC"));
        }
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdD"))) {
            waiteReplyPageMap.put("nfdD", waiteReplyPageJsonObject.getString("nfdD"));
        }
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdE"))) {
            waiteReplyPageMap.put("nfdE", waiteReplyPageJsonObject.getString("nfdE"));
        }
        if (StringUtil.isNotBlank(waiteReplyPageJsonObject.getString("nfdTimeOut"))) {
            waiteReplyPageMap.put("nfdTimeOut", waiteReplyPageJsonObject.getString("nfdTimeOut"));
        }


        //cardName(卡片标题) businessScene 为 49,50,52,53,54,137,138 时展示 咨询卡
        //                  businessScene 不为 49,50,52,53,54,137,138 并且 allShow 为 true 时展示 问诊卡 allShow 为 false 时展示 抓药单
        //userLabel(卡片患者信息标题)  businessScene 为 49,50,52,53,54,137,138 时展示 用户 否则展示 患者
        //patientPage（是否是无患者信息单子）businessScene 为 49,50,52,53,54,137,138 时展示 true或者1 否则展示 false或者0
        JSONArray nonDoctorBusinessScene = waiteReplyPageJsonObject.getJSONArray("nonDoctorBusinessScene");
        if(nonDoctorBusinessScene.contains(businessScene)){
            waiteReplyPageMap.put("userLabel",waiteReplyPageJsonObject.getString("userLabelA"));
            waiteReplyPageMap.put("pageTitle",waiteReplyPageJsonObject.getString("pageTitleA"));
            waiteReplyPageMap.put("cardName",waiteReplyPageJsonObject.getString("cardNameA"));
            waiteReplyPageMap.put("patientPage",true);
        }else if(BusinessSceneEnum.SINGLE_DISEASE_CLOSED_LOOP.getType().equals(businessScene)){
            waiteReplyPageMap.put("userLabel",waiteReplyPageJsonObject.getString("userLabelB"));
            waiteReplyPageMap.put("pageTitle",waiteReplyPageJsonObject.getString("pageTitleB"));
            waiteReplyPageMap.put("patientPage",false);
            waiteReplyPageMap.put("cardName",waiteReplyPageJsonObject.getString("cardNameA"));
        }else{
            waiteReplyPageMap.put("userLabel",waiteReplyPageJsonObject.getString("userLabelB"));
            waiteReplyPageMap.put("pageTitle",waiteReplyPageJsonObject.getString("pageTitleB"));
            waiteReplyPageMap.put("patientPage",false);
            if(BusinessSceneEnum.TRADITIONAL_CHINESE_MEDICINE_PRESCRIPTION.getType().equals(businessScene)){
                waiteReplyPageMap.put("cardName",waiteReplyPageJsonObject.getString("cardNameC"));
            }else {
                waiteReplyPageMap.put("cardName",waiteReplyPageJsonObject.getString("cardNameB"));
            }
        }
        //descLabel(卡片病情描述) businessScene 为 22,49,50,52,53,54,137,138 时展示 问题描述 否则展示 病情描述
        //cardFootOfficialDocuments（卡片底部文案）
//        businessScene 为 22,49,50,52,53,54,137,138 等非医场景展示 京东健康保证您隐私，请放心咨询 否则展示 互联网医院保证您隐私，请放心问诊
        if(nonDoctorBusinessScene.contains(businessScene)){
            waiteReplyPageMap.put("descLabel",waiteReplyPageJsonObject.getString("descLabelA"));
            waiteReplyPageMap.put("cardFootOfficialDocuments",waiteReplyPageJsonObject.getString("cardFootOfficialDocumentsC"));
        }else{
            waiteReplyPageMap.put("descLabel",waiteReplyPageJsonObject.getString("descLabelB"));
            waiteReplyPageMap.put("cardFootOfficialDocuments",waiteReplyPageJsonObject.getString("cardFootOfficialDocumentsA"));
        }
        if(logger.isInfoEnabled()) {
            logger.info("PageExportServiceImpl-->getWaiteReplyPageData--> diagInfo:{}", JSONObject.toJSONString(diagInfo));
        }
        Object diagnoseStatus = waiteReplyPageMap.get("diagnoseStatus");
        Integer diagnoseStatu=0;
        if(diagnoseStatus != null){
            diagnoseStatu = Integer.parseInt(diagnoseStatus + "");
        }
        logger.info("PageExportServiceImpl-->getWaiteReplyPageData diagnoseStatu:{}",diagnoseStatu);


//        dicInquiryState (问诊单状态)
//        businessScene 为 22 时返回
//        {"100": "下单中", "17": "分诊中", "81": "待支付", "1": "待回复", "2": "咨询中", "11": "已完成", "42": "已取消", "61": "退款中", "83": "已退款"}
//        businessScene 为 49,50,52,53,54,137,138 时返回
//        {"100": "下单中", "17": "分诊中", "81": "待支付", "1": "待接单", "2": "咨询中", "11": "已完成", "42": "已取消", "61": "退款中", "83": "已退款"}
//        businessScene 不是 22,49,50,52,53,54,137,138 时返回
//        {"100": "下单中", "17": "分诊中", "81": "待支付", "1": "待接诊", "2": "问诊中", "11": "已完成", "42": "已取消", "61": "退款中", "83": "已退款"}


        JSONObject diagnoseStatuscof = waiteReplyPageJsonObject.getJSONObject("diagnoseStatus");
        String dicInquiryState = diagnoseStatuscof.getString(diagnoseStatu + "");
        waiteReplyPageMap.put("dicInquiryState",dicInquiryState);

//        if(BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(businessScene) && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatu)){
//            waiteReplyPageMap.put("dicInquiryState","待回复");
//        }else if(BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(businessScene) && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatu)){
//            waiteReplyPageMap.put("dicInquiryState","咨询中");
//        }else
       if(nonDoctorBusinessScene.contains(businessScene)){
            if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatu)){
                waiteReplyPageMap.put("dicInquiryState",waiteReplyPageJsonObject.getString("waitReplyDicInquiryStateA"));
            }
            if(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatu)){
                waiteReplyPageMap.put("dicInquiryState",waiteReplyPageJsonObject.getString("replyDicInquiryStateA"));
            }
        }

//        wechatNoTitle(公众号标题)：
//        diagnoseStatus 为 1并且 businessScene 为 137,138，556,557 等非医场景 展示 关注微信公众号，不错过育儿顾问回复  2023-10-11 改为：关注微信公众号，不错回复
//        diagnoseStatus 为 1并且 businessScene 为 22 时展示 关注微信公众号，不错过专家回复
//        diagnoseStatus 为 1并且 businessScene 不是 22,137,138 时展示 关注微信公众号，不错过医生回复
//        diagnoseStatus 为 11并且 businessScene 为 28,35,106 时展示 当前无医生应答，已为您取消订单并退回权益
        if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatu)){
            if(nonDoctorBusinessScene.contains(businessScene)){
                waiteReplyPageMap.put("wechatNoTitle",waiteReplyPageJsonObject.getString("wechatNoTitleA"));
            }else if(BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(businessScene)){
                waiteReplyPageMap.put("wechatNoTitle",waiteReplyPageJsonObject.getString("wechatNoTitleB"));
            }
            else {
                waiteReplyPageMap.put("wechatNoTitle",waiteReplyPageJsonObject.getString("wechatNoTitleC"));
            }
        }else if(DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatu)){
            if(BusinessSceneEnum.FINANCIAL_QUICK_VIDEO.getType().equals(businessScene) ||
                 BusinessSceneEnum.FDOCTOR_VIDEO_RIGHT.getType().equals(businessScene) ||
                 BusinessSceneEnum.FAST_VIDEO_CONSULTATION_C_TERMINAL_OF_DRUG_CLINIC.getType().equals(businessScene)
            ){
                waiteReplyPageMap.put("wechatNoTitle",waiteReplyPageJsonObject.getString("wechatNoTitleD"));
            }
        }

//        inquiryType  控制 卡片上的标
//        businessScene 为 22 时展示 yingYangKe
//        businessScene 为 28,35,106,146,147 时展示 financeVideo
//        businessScene 为 49, 50, 52, 53, 54, 137, 138 时展示 patient  即：推荐商品标
//        businessScene 不为 22,28,35,106,49, 50, 52, 53, 54, 137, 138 时展示 default
        JSONArray recommendationBusiness = waiteReplyPageJsonObject.getJSONArray("recommendationBusiness");
        if (BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(businessScene)) {
            waiteReplyPageMap.put("inquiryType", "yingYangKe");
        } else if (BusinessSceneEnum.FINANCIAL_QUICK_VIDEO.getType().equals(businessScene) ||
                BusinessSceneEnum.FDOCTOR_VIDEO_RIGHT.getType().equals(businessScene) ||
                BusinessSceneEnum.FAST_VIDEO_CONSULTATION_C_TERMINAL_OF_DRUG_CLINIC.getType().equals(businessScene)||
                Integer.valueOf(146).equals(businessScene)||
                Integer.valueOf(147).equals(businessScene)
        ) {
            waiteReplyPageMap.put("inquiryType", "financeVideo");
        } else if (recommendationBusiness.contains(businessScene)
        ) {
            waiteReplyPageMap.put("inquiryType", "patient");
        } else {
            waiteReplyPageMap.put("inquiryType", "default");
        }

          //wechatNoCotent(公众号内容)Array类型：
          //diagnoseStatus 为 1并且 businessScene 不是 28,35,106时展示["点击复制","微信搜索","关注公众号","接收医生消息"]
          //diagnoseStatus 为 11并且 businessScene 为 28,35,106 时返回空数组[]

          //wechatNoFoot(公众号底部文案)：
          //diagnoseStatus 为 1并且 businessScene 不是 28,35,106 时返回 京东互联网医院【点击复制】
          //diagnoseStatus 为 11并且 businessScene 为 28,35,106 请重新问诊

          //isWeChat(是否是公众号卡片）【新增字段】
          //diagnoseStatus 为 1并且 businessScene 不是 28,35,106 时返回 true 或者1
          //diagnoseStatus 为 11并且 businessScene 为 28,35,106 时返回 false 或者0


        if(!BusinessSceneEnum.FINANCIAL_QUICK_VIDEO.getType().equals(businessScene) &&
                !BusinessSceneEnum.FDOCTOR_VIDEO_RIGHT.getType().equals(businessScene) &&
                !BusinessSceneEnum.FAST_VIDEO_CONSULTATION_C_TERMINAL_OF_DRUG_CLINIC.getType().equals(businessScene)
        ){
            JSONArray wechatNoCotent = waiteReplyPageJsonObject.getJSONArray("wechatNoCotent");
            logger.info("PageExportServiceImpl-->getWaiteReplyPageData wechatNoCotent:{}",JsonUtil.toJSONString(wechatNoCotent));
            waiteReplyPageMap.put("wechatNoCotent",wechatNoCotent);
            //卫材 场景283 284
            if(BusinessSceneEnum.WEI_CAI_OLD_RX_DIAG.getType().equals(businessScene) || BusinessSceneEnum.WEI_CAI_NEW_RX_DIAG.getType().equals(businessScene)){
                waiteReplyPageMap.put("wechatNoFoot",waiteReplyPageJsonObject.getString("weChatNoFootWeiCaiA"));
                waiteReplyPageMap.put("wechatNotFootCopyWriter",waiteReplyPageJsonObject.getString("weChatNoFootWeiCaiACopyWriter"));
            }else{
                waiteReplyPageMap.put("wechatNoFoot",waiteReplyPageJsonObject.getString("wechatNoFootA"));
                waiteReplyPageMap.put("wechatNotFootCopyWriter",waiteReplyPageJsonObject.getString("weChatNoFootACopyWriter"));
            }
            waiteReplyPageMap.put("isWeChat",waiteReplyPageJsonObject.getBooleanValue("isWeChatA"));
        }
        if (BusinessSceneEnum.NON_DOCTOR_PAY.getType().equals(businessScene) ||
                BusinessSceneEnum.NON_DOCTOR_PLUS.getType().equals(businessScene) || BusinessSceneEnum.ASK_PHARMACIST.getType().equals(businessScene)){
            waiteReplyPageMap.put("isWeChat",waiteReplyPageJsonObject.getBooleanValue("isWeChatB"));
        }
        //卫材租户 置为卫材的icon+文字
        if(VenderIdEnum.WEICAI.getTenantType().equals(diagInfo.getTenantType())){
            waiteReplyPageMap.put("cardFootOfficialIcon",waiteReplyPageJsonObject.getString("cardFootOfficialIconWeiCai"));
            waiteReplyPageMap.put("cardFootOfficialDocuments",waiteReplyPageJsonObject.getString("cardFootOfficialDocumentsA"));
        }
        //京东租户 置为京东的icon+文字
        else if(VenderIdEnum.JINGDONG.getTenantType().equals(diagInfo.getTenantType())){
            waiteReplyPageMap.put("cardFootOfficialIcon",waiteReplyPageJsonObject.getString("cardFootOfficialIconA"));
            //waiteReplyPageMap.put("cardFootOfficialDocuments",waiteReplyPageJsonObject.getString("cardFootOfficialDocumentsA"));
        }
        // 如果是镁信的 替换新的log地址
        if(BusinessSceneEnum.MEI_XIN.getType().equals(businessScene)){
            waiteReplyPageMap.put("isWeChat",waiteReplyPageJsonObject.getBooleanValue("isWeChatB"));
            waiteReplyPageMap.put("cardFootOfficialIcon",waiteReplyPageJsonObject.getString("cardFootOfficialIconWeiCai"));
        }

        //联系客服链接
        String customerServiceAndroidUrl = waiteReplyPageJsonObject.getString("customerServiceAndroidUrl");
        customerServiceAndroidUrl=customerServiceAndroidUrl.replace("userPin",userPin);

        waiteReplyPageMap.put("customerServiceAndroidUrl",customerServiceAndroidUrl);
        waiteReplyPageMap.put("customerServiceH5Url",waiteReplyPageJsonObject.getString("customerServiceH5Url"));
        waiteReplyPageMap.put("customerServiceIosUrl",waiteReplyPageJsonObject.getString("customerServiceIosUrl"));
        Boolean isPlus = false;
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.GET_WAITE_REPLY_PAGE_DATA_IS_PLUS_SWITCH, userPin, false);
        if(!flag) {
            //是否时plus会员
            isPlus = userInfoService.isPlus(userPin);
        }
        waiteReplyPageMap.put("isPlus",isPlus);
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "getWaiteReplyPageData_diagCardInfo_switch", true)) {
            // 主诉拆分
            try {
                List<JSONObject> showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_CARD_INFO.getPageSource(), Objects.nonNull(businessScene) ? businessScene + "" : null);
                if (CollectionUtil.isNotEmpty(showContentConfByBusinessScene)) {
                    JSONObject paramJsonObj = new JSONObject();
                    paramJsonObj.put("diagInfo", diagInfo);
                    paramJsonObj.put("businessData", JsonUtil.parseObject(diagInfo.getBusinessData()));
                    paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(diagInfo.getInnerBusinessData()));
                    List<Map<String, Object>> diagCardInfoList = new ArrayList<>();
                    for (JSONObject config : showContentConfByBusinessScene) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("title", config.getString("key"));
                        item.put("text", ContentReplaceUtil.getReplaceCompletedContent(config.getString("value"), paramJsonObj.toJSONString()));
                        diagCardInfoList.add(item);
                    }
                    waiteReplyPageMap.put("diagCardInfo", diagCardInfoList);
                }
            } catch (Exception e) {
                logger.error("PageExportServiceImpl#getWaiteReplyPageData -> has error", e);
                Profiler.businessAlarm("getWaiteReplyPageData_diagCardInfo_error", "待接诊设置diagCardInfo异常，logId=" + MDC.get(SystemConstant.RX_LOGID));
            }
        }

        // 使用FAAS进行补充
        Map<String, Object> faasParam = new HashMap<>();
        faasParam.put("diagDetailDTO", diagDetailDTO);
        faasParam.put("waiteReplyPageMap", waiteReplyPageMap);
        faasParam.put("pageDetailDTO", pageDetailDTO);
        faasParam.put("loginType",loginType);
        vegaService.getData("waiteReplyPageMapFaas", faasParam);

        pageDetailDTO.setWaiteReplyPageDTO(waiteReplyPageMap);
        if(logger.isInfoEnabled()) {
            logger.info("PageExportServiceImpl-->getWaiteReplyPageData--> waitePageDTO:{}", JsonUtil.toJSONString(pageDetailDTO));
        }
        return pageDetailDTO;
    }
    @Override
    public Boolean markRead(String userPin, Long diagId, Long operateType) {

        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        //不需要拼接问诊单的标记操作
        if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.OPERATE_TYPE_MARK_NEW, operateType+"")){
            if(operateType == null){
                logger.error("PageExportServiceImpl-->markRead 请求参数错误");
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            userOperateMarkDTO.setPin(userPin);
        }else{
            if(diagId == null || operateType == null){
                logger.error("PageExportServiceImpl-->markRead with diagId 请求参数错误");
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            userOperateMarkDTO.setPin(String.format("%s_%s", userPin, diagId));
            userOperateMarkDTO.setDiagId(diagId);
        }
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setUserPin(userPin);


        Boolean aBoolean = userOperateMarkExportRpc.markRead(userOperateMarkDTO);
        return aBoolean;
    }

    @Override
    public List<HomePageInfoDTO> getHomePageInfoSecondPhase(Map map) {
        List<HomePageInfoDTO> data = getPatientHomePageInfoSecondPhase(map);
        if(CollectionUtil.isEmpty(data)){
            return data;
        }
        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        //获取body
        JSONObject body = JsonUtil.parseObject(jsfGwRequest.getBody());
        //获取广告组ID
        String userPin = jsfGwRequest.getPin();
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setPageName("indexFindDoctor");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
        String pageId = "_h5_index";
        if (body != null && StringUtils.isNotBlank(body.getString("channel")) && StringUtils.isNotBlank(body.getString("page"))) {
            pageId = "_" + body.getString("channel") + "_" + body.getString("page");
        }
        String groupIdListByPitIdString= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_GROUPID_CONFIG + pageId, "");
        if(!result.getGrayscaleResultBool()){
            groupIdListByPitIdString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_GROUPID_CONFIG_TOUCH_STONE + pageId, "");
        }
        if(StringUtil.isBlank(groupIdListByPitIdString)){
            return data;
        }
        JSONObject groupIdListByPitIdJson = JsonUtil.parseObject(groupIdListByPitIdString);
        //key:旧的坑位ID，value:替换的广告组ID
        Map<String, String> changePit = JsonUtil.parseObject(groupIdListByPitIdJson.getString("changePit"),new TypeReference<Map<String,String>>(){});
        //key:放在该坑位ID前面，value:广告组ID   value放在key的位置前面
        Map<String, String> newGroupId = JsonUtil.parseObject(groupIdListByPitIdJson.getString("newGroupId"),new TypeReference<Map<String,String>>(){});
        //key:放在该坑位ID前面，value:广告组ID   value放在key的位置前面
        Map<String, String> newGroupIdAfter = JsonUtil.parseObject(groupIdListByPitIdJson.getString("newGroupIdAfter"),new TypeReference<Map<String,String>>(){});
        List<String> groupIdListAll = new ArrayList<>();
        if(MapUtils.isNotEmpty(changePit)) {
            groupIdListAll.addAll(changePit.values());
        }
        if(MapUtils.isNotEmpty(newGroupId)) {
            groupIdListAll.addAll(newGroupId.values());
        }
        if(MapUtils.isNotEmpty(newGroupIdAfter)) {
            groupIdListAll.addAll(newGroupIdAfter.values());
        }
        List<AdvertGroupResult> advertGroupResults = advertInfoServiceRpc.queryMaterialAdverts(groupIdListAll);
        if(CollectionUtil.isEmpty(advertGroupResults)){
            return data;
        }
        Map<String, AdvertGroupResult> groupResultMap = advertGroupResults.stream().collect(Collectors.toMap(AdvertGroupResult::getGroupId, Function.identity(), (key1, key2) -> key2));
        List<HomePageInfoDTO> dataResult = new ArrayList<>();
        for(HomePageInfoDTO homePageInfoDTO1 : data){
            //通过坑位ID获取广告组ID，再根据广告组ID获取到广告信息，进行覆盖式返回
            String groupId = changePit.get(homePageInfoDTO1.getId().toString());
            if(StringUtil.isNotBlank(groupId) && groupResultMap.get(groupId) != null){
                dataResult.add(bulidHomePageInfoDTOByAdvert(homePageInfoDTO1.getId(),groupResultMap.get(groupId)));
            } else {
                dataResult.add(homePageInfoDTO1);
            }
        }
        if(MapUtils.isEmpty(newGroupId) && MapUtils.isEmpty(newGroupIdAfter)) {
            return dataResult;
        }
        List<HomePageInfoDTO> addResult = new ArrayList<>();
        //对替换后的坑位中追加
        for(HomePageInfoDTO homePageInfoDTO1 : dataResult){
            boolean containsValue = newGroupId.containsKey(homePageInfoDTO1.getId().toString());
            if(containsValue && groupResultMap.get(newGroupId.get(homePageInfoDTO1.getId().toString())) != null){
                addResult.add(bulidHomePageInfoDTOByAdvert(null,groupResultMap.get(newGroupId.get(homePageInfoDTO1.getId().toString()))));
            }
            addResult.add(homePageInfoDTO1);
        }
        List<HomePageInfoDTO> addResultAfter = new ArrayList<>();
        //对替换后的坑位中追加
        for(HomePageInfoDTO homePageInfoDTO1 : addResult){
            addResultAfter.add(homePageInfoDTO1);
            boolean containsValue = newGroupIdAfter.containsKey(homePageInfoDTO1.getId().toString());
            if(containsValue && groupResultMap.get(newGroupIdAfter.get(homePageInfoDTO1.getId().toString())) != null){
                addResultAfter.add(bulidHomePageInfoDTOByAdvert(null,groupResultMap.get(newGroupIdAfter.get(homePageInfoDTO1.getId().toString()))));
            }
        }
        return addResultAfter;
    }



    private HomePageInfoDTO bulidHomePageInfoDTOByAdvert(Integer pitId,AdvertGroupResult advertGroupResult){
        //找出坑位对应的广告组ID
        if(advertGroupResult == null){
            return null;
        }
        List<HomePagePitInfoFrontDTO> homePagePitInfoDTOList = new ArrayList<>();
        List<AdvertResult> advertResults= advertGroupResult.getList();
        if(CollectionUtil.isNotEmpty(advertResults)){
            for (AdvertResult advertResult :advertResults){
                String  advertId = advertResult.getAdvertId();
                String pictureUrl = advertResult.getPictureUrl();
                String link = advertResult.getLink();
                HomePagePitInfoFrontDTO homePagePitInfoFrontDTO = new HomePagePitInfoFrontDTO();
                homePagePitInfoFrontDTO.setId(Long.valueOf(advertId));
                homePagePitInfoFrontDTO.setPictureUrl(pictureUrl);
                homePagePitInfoFrontDTO.setPictureJumpUrl(link);
                homePagePitInfoFrontDTO.setPictureName(advertGroupResult.getGroupName());
                homePagePitInfoFrontDTO.setFirstInterestPoint(advertResult.getName());
                homePagePitInfoFrontDTO.setSecondInterestPoint(advertResult.getDesc());
                //设置广告素材扩展信息
                setExtension(homePagePitInfoFrontDTO,advertResult);
                homePagePitInfoDTOList.add(homePagePitInfoFrontDTO);
            }
        }
        if(CollectionUtil.isEmpty(homePagePitInfoDTOList)){
            return null;
        }
        HomePageInfoDTO homePageInfoDTO = new HomePageInfoDTO(pitId != null ? pitId : Integer.valueOf(advertGroupResult.getGroupId()),null);
        homePageInfoDTO.setPitInfo(homePagePitInfoDTOList);
        return homePageInfoDTO;
    }


    private HomePageInfoDTO bulidHomePageInfoDTO(Integer id, List<AdvertGroupResult> advertGroupResults, Map<String,List<String>> groupMap){
        List<String> listByPitId = groupMap.get(id.toString());
        //找出坑位对应的广告组ID
        advertGroupResults = advertGroupResults.stream().filter(item -> listByPitId.contains(item.getGroupId())).collect(Collectors.toList());
        if(CollectionUtil.isEmpty(advertGroupResults)){
            return null;
        }
        List<HomePagePitInfoFrontDTO> homePagePitInfoDTOList = new ArrayList<>();
        for(AdvertGroupResult advertGroupResult : advertGroupResults){
            List<AdvertResult> advertResults= advertGroupResult.getList();
            if(CollectionUtil.isNotEmpty(advertResults)){
                for (AdvertResult advertResult :advertResults){
                    String  advertId = advertResult.getAdvertId();
                    String pictureUrl = advertResult.getPictureUrl();
                    String link = advertResult.getLink();
                    HomePagePitInfoFrontDTO homePagePitInfoFrontDTO = new HomePagePitInfoFrontDTO();
                    homePagePitInfoFrontDTO.setId(Long.valueOf(advertId));
                    homePagePitInfoFrontDTO.setPictureUrl(pictureUrl);
                    homePagePitInfoFrontDTO.setPictureJumpUrl(link);
                    homePagePitInfoFrontDTO.setPictureName(advertGroupResult.getGroupName());
                    //设置广告素材扩展信息
                    setExtension(homePagePitInfoFrontDTO,advertResult);
                    homePagePitInfoDTOList.add(homePagePitInfoFrontDTO);
                }
            }
        }
        if(CollectionUtil.isEmpty(homePagePitInfoDTOList)){
            return null;
        }
        HomePageInfoDTO homePageInfoDTO = new HomePageInfoDTO(id,null);
        homePageInfoDTO.setPitInfo(homePagePitInfoDTOList);
        return homePageInfoDTO;
    }

    /**
     * 设置广告素材扩展信息
     * @param homePagePitInfoFrontDTO
     * @param advertResult
     */
    private void setExtension(HomePagePitInfoFrontDTO homePagePitInfoFrontDTO,AdvertResult advertResult){

        List<String> commentList = advertResult.getComment();
        if(CollectionUtil.isNotEmpty(commentList)){
            Map<String,Object> extension = new HashMap<>();
            for (String comment : commentList){
                if(StringUtil.isBlank(comment)){
                    continue;
                }
                String[] split = comment.split("#");
                if(split.length < 2){
                    continue;
                }
                extension.put(split[0],split[1]);
            }
            homePagePitInfoFrontDTO.setExtension(extension);
        }
    }

    private List<HomePageInfoDTO> getPatientHomePageInfoSecondPhase(Map map){
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.GET_PATIENT_HOME_PAGE_INFO_SECOND_PHASE);
        try {
            Result<List<HomePageInfoDTO>> result = patientIndexGwExportService.getHomePageInfoSecondPhase(map);
            logger.info("PageExportServiceImpl->getHomePageInfoSecondPhase result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("PageExportServiceImpl->getHomePageInfoSecondPhase error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }


    private void setUserPrivacy(DiagInfoDTO diagInfo, String userPin) {
        if (diagInfo != null ) {
            Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
            if (!res) {
                diagInfo.setPatientName(MaskUtil.maskPrivacyName(diagInfo.getPatientName()));
            }
        }
    }
    /**
     *“小鸟快验”，获取报告列表
     * @param userPin
     * @param reportIds
     * @return
     */
    List<ReportDTO> getCheckReportByOrderIdReportIds(String userPin, List<Long> reportIds){
        logger.info("PageExportServiceImpl-->getCheckReportByOrderIdReportIds, userPin:{}, reportIds:{}", userPin, reportIds);

        if (CollectionUtil.isEmpty(reportIds)) {
            logger.info("PageExportServiceImpl-->getCheckReportByOrderIdReportIds|reportIds is null");
            return null;
        }
        List<String> reportIdStrs = new ArrayList<>();
        //转换参数类型
        for (Long repordId : reportIds) {
            reportIdStrs.add(repordId.toString());
        }

        List<CheckReportUrlDTO> checkReportUrls = checkReportForManExportServiceRpc.getCheckReportByOrderIdReportIds(userPin, reportIdStrs);
        logger.info("PageExportServiceImpl-->getCheckReportByOrderIdReportIds, checkReportUrls:{}", JsonUtil.toJSONString(checkReportUrls));

        List<ReportDTO> reports = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(checkReportUrls)) {
            //对象转换构建
            for (CheckReportUrlDTO checkReportUrl : checkReportUrls) {
                reports.add(new ReportDTO(checkReportUrl.getReportId(), checkReportUrl.getCheckItemName(), checkReportUrl.getReportUrl()));
            }
        }
        logger.info("PageExportServiceImpl-->getCheckReportByOrderIdReportIds, reports:{}", JsonUtil.toJSONString(reports));
        return reports;
    }
}
