package com.jd.newnethp.diag.front.center.service.patient.order.impl;


import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.ttl.LogIdTtlCallable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.nethp.doctor.side.front.export.gdiag.service.jsf.NethpGdiagInfoExportService;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.*;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.DiagOrderListOneResult;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.CommonOrderListService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.JumpUrlSelectUtil;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.diag.man.center.export.SensitiveDiagInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import lombok.Data;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 已废弃   使用diagListBuildButtonAndJumpUrl
 */
@Service
@Deprecated
public class CommonOrderListServiceImpl implements CommonOrderListService {

    /**
     * 日志工具
     */
    private static final Logger logger = LoggerFactory.getLogger(CommonOrderListServiceImpl.class);

    private static final String VIDEO_FAST_KEY = "diagTypeList";

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private static final String ORDERSTATUS_WAITPAY = "waitPay";
    private static final String ORDERSTATUS_WAITDIAG = "waitDiag";
    /**
     * 分诊进度,1-未分出医生,2-分出医生
     */
    private static final Integer TRIAGESCHEDULE_1 = 1;
    private static final Integer TRIAGESCHEDULE_2 = 2;

    private static final String ORDERSTATUS_INTRIAGEDOCTOR="inTriageDoctor";
    /**
     * 控制台
     */
    @Resource
    private DuccUtil duccUtil;
    /**
     * 医生服务
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    /**
     * 缓存服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * nethpGdiagInfoExportService
     */
    @Autowired
    private NethpGdiagInfoExportService nethpGdiagInfoExportService;

    @Autowired
    private SensitiveDiagInfoExport sensitiveDiagInfoExport;

    @Resource
    private ThreadPoolTaskExecutor showDiagListThreadPoolTaskExecutor;

    @Resource
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;

    @Autowired
    private DiagInfoQueryExport diagInfoQueryExport;
    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    JumpUrlSelectUtil jumpUrlSelectUtil;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    /**
     * 展示问诊单列表
     *
     * @param diagOrderListInnerParam 问诊单列表内部参数
     * @return 列表结果
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.method.CommonOrderListServiceImpl.showDiagList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOrderListOneResult> showDiagList(DiagOrderListInnerParam diagOrderListInnerParam) {
        logger.info("CommonOrderListServiceImpl->showDiagList,userPin->{},diagOrderListInnerParam->{}", diagOrderListInnerParam.getUserPin(), JsonUtil.toJSONString(diagOrderListInnerParam));

        List<NethpDiagInfo> nethpDiagInfos = null;
        //医生主页改版 交易问诊单列表接口不支持查待评价问诊单，此次临时用此接口，后续待交易支持后切到原接口
        if (StringUtils.isNotBlank(diagOrderListInnerParam.getPageSource()) && diagOrderListInnerParam.getPageSource().equals("doctorMainPage")){
            logger.info("frontShowDiagListByParam doctorMainPage");
            List<QueryDiagListDTO> list = diagInfoQueryExportRpc.queryDiagInfoList(diagOrderListInnerParam);
            if(CollectionUtil.isEmpty(list)){
                return null;
            }
            List<QueryDiagListDTO> result = new ArrayList<>();
            for (QueryDiagListDTO queryDiagListDTO : list) {
                String ruleEl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SHOW_DIAG_LIST_DOCTORMAINPAGE_RULE_EL, "");
                Boolean elResult = true;
                if(StringUtil.isNotBlank(ruleEl)) {
                    Map context = new HashMap();
                    context.put("diagInfo", queryDiagListDTO);
                    context.put("innerBusinessData", JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData()));
                    context.put("businessData", JsonUtil.parseObject(queryDiagListDTO.getBusinessData()));
                    try {
                        elResult = (Boolean) AviatorEvaluator.execute(ruleEl, context, true);
                        logger.info("CommonOrderListServiceImpl->showDiagList,elResult={},diagId={}", elResult, queryDiagListDTO.getPlatformDiagId());
                    } catch (Throwable e) {
                        logger.error("CommonOrderListServiceImpl->showDiagList,error", e);
                    }
                }
                if(elResult){
                    result.add(queryDiagListDTO);
                }
            }
            nethpDiagInfos = convert2NethpDiagInfoV2(result);
        }else {
            //1.构造查询条件
            DiagOrderListQuery diagOrderListQuery = this.buildDiagListQuery(diagOrderListInnerParam);
            if (diagOrderListQuery == null) {
                logger.info("CommonOrderListServiceImpl->showDiagList,无法构造查询条件,返回空!");
                return null;
            }
            //2.执行分页查询动作
            logger.info("CommonOrderListServiceImpl->showDiagList,分页查询条件:{}", JsonUtil.toJSONString(diagOrderListQuery));
            //es的查询从1开始
            diagOrderListQuery.setOffset(diagOrderListInnerParam.getPageIndex());
            //query es
            nethpDiagInfos = queryDiagListToES(diagOrderListQuery);
        }

        if (CollectionUtil.isEmpty(nethpDiagInfos)) {
            logger.info("CommonOrderListServiceImpl->showDiagList,查询问诊单结果为空!");
            return null;
        }
        logger.info("CommonOrderListServiceImpl->showDiagList,分页查询问诊单结果共有{}条,详情:{}", nethpDiagInfos.size(), JsonUtil.toJSONString(nethpDiagInfos));
        //3.装载展示结果
        return this.loadResult(nethpDiagInfos, diagOrderListInnerParam.getQueryChannel());
    }

    /**
     * 装载应答结果
     *
     * @param nethpDiagInfos 问诊单集合
     * @return 应答结果
     */
    private List<DiagOrderListOneResult> loadResult(List<NethpDiagInfo> nethpDiagInfos, Integer channel) {
        logger.info("CommonOrderListServiceImpl-->loadResult 参数nethpDiagInfos={}，channel={}",JsonUtil.toJSONString(nethpDiagInfos),channel);
        List<DiagOrderListOneResult> diagOrderListResults = new ArrayList<>(nethpDiagInfos.size());
//        Boolean showdiaglist_loadResulr_switch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "showdiaglist_loadResulr_switch", Boolean.TRUE);
//        if (showdiaglist_loadResulr_switch){
//            logger.info("CommonOrderListServiceImpl-->loadResult 1");
//            DiagOrderListOneResult diagOrderListOneResult;
//            //虚拟医生头像链接
//            String virtualDoctorHeadPortrait = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.VIRTUAL_DOCTOR_HEAD_PORTRAIT, DiagOrderConstants.DEFAULT_VIRTUAL_DOCTOR_HEAD_PORTRAIT);
//            //虚拟医生姓名文案
//            String virtualDoctorNameContent = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.VIRTUAL_DOCTOR_ALLOCATION_CONTENT, DiagOrderConstants.DEAULT_VIRTUAL_DOCTOR_ALLOCATION_CONTENT);
//            // 查询订单发票信息
//            Map<Long, String> invoiceUrls = Maps.newHashMap();
//
//            for (NethpDiagInfo nethpDiagInfo : nethpDiagInfos) {
//                try {
//                    diagOrderListOneResult = new DiagOrderListOneResult();
//                    //1.构造基本信息
//                    this.buildOrderBaseInfo(nethpDiagInfo, diagOrderListOneResult);
//                    //2.计算订单状态
//                    DiagOrderStatusEnum diagOrderStatusEnum = this.calculateDiagOrderStatus(nethpDiagInfo);
//                    if (diagOrderStatusEnum == null) {
//                        //订单状态是必填项,所以如果识别出来需要报警,但是不能影响下一单
//                        String alarmContent = String.format("患者端问诊单列表-订单状态不可识别,diagId:%s,logId:%s", nethpDiagInfo.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID));
//                        Profiler.businessAlarm(UmpKeyConstant.SHOW_DIAG_LIST_STATUS_ERROR, System.currentTimeMillis(), alarmContent);
//                        logger.error("CommonOrderListServiceImpl->loadResult,订单状态无法识别,diagId:{},diagInfo:{}", nethpDiagInfo.getPlatformDiagId(), JsonUtil.toJSONString(nethpDiagInfo));
//                        continue;
//                    }
//                    diagOrderListOneResult.setOrderStatus(diagOrderStatusEnum.getCode());
//                    //3.构造医生信息
//                    this.buildDoctorInfo(nethpDiagInfo, diagOrderListOneResult, virtualDoctorHeadPortrait, virtualDoctorNameContent);
//                    //4.构造患者信息
//                    this.buildPatientInfo(nethpDiagInfo, diagOrderListOneResult);
//                    //5.构造按钮列表
//                    this.buildButtonListInfo(nethpDiagInfo, diagOrderListOneResult, invoiceUrls);
//                    //6.构造样式列表
//                    this.buildStyleInfo(nethpDiagInfo, diagOrderListOneResult);
//                    //7.发票信息
//                    diagOrderListOneResult.setInvoiceUrl(invoiceUrls.get(nethpDiagInfo.getOrderId()));
//                    //8.填充问诊单列表跳转地址
//                    this.buildPackDiagListJumpUrl(diagOrderListOneResult,nethpDiagInfo);
//                    //9.添加本条结果
//                    diagOrderListResults.add(diagOrderListOneResult);
//                } catch (Throwable t) {
//                    logger.error("CommonOrderListServiceImpl->loadResult,单条装载失败,userPin:{},diagId:{},diagInfo:{}", nethpDiagInfo.getUserPin(), nethpDiagInfo.getPlatformDiagId(), JsonUtil.toJSONString(nethpDiagInfo), t);
//                }
//            }
//
//
//            Map<Long, Future> map1 = new HashMap();
//            for (final NethpDiagInfo nethpDiagInfo : nethpDiagInfos) {
//
//                Future<String> submit = showDiagListThreadPoolTaskExecutor.submit(FrontCallable.get(new Callable<String>() {
//                    @Override
//                    public String call() throws Exception {
//                        return sensitiveFiltrationUtil.maskKeeperDetection(nethpDiagInfo.getDiseaseDesc(),"loadResult_desc");
//                    }
//                }));
//                map1.put(nethpDiagInfo.getPlatformDiagId(),submit);
//            }
//            for (DiagOrderListOneResult orderListOneResult : diagOrderListResults) {
//                try {
//                    orderListOneResult.setDiseaseDesc(map1.get(orderListOneResult.getDiagId()).get(50L, TimeUnit.MILLISECONDS).toString());
//                } catch (Exception e) {
//                    logger.error("CommonOrderListServiceImpl-->loadResult.setdesc,is error",e);
//                }
//            }
//        }else {
//        }
        //3.构造医生信息
        //虚拟医生头像链接
        String virtualDoctorHeadPortrait = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.VIRTUAL_DOCTOR_HEAD_PORTRAIT, DiagOrderConstants.DEFAULT_VIRTUAL_DOCTOR_HEAD_PORTRAIT);
        //虚拟医生姓名文案
        String virtualDoctorNameContent = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.VIRTUAL_DOCTOR_ALLOCATION_CONTENT, DiagOrderConstants.DEAULT_VIRTUAL_DOCTOR_ALLOCATION_CONTENT);
        Map<Long,Future<DiagOrderListOneResult>> resultMap = new HashMap();
        for (final NethpDiagInfo nethpDiagInfo : nethpDiagInfos) {
            Future<DiagOrderListOneResult> submit = showDiagListThreadPoolTaskExecutor.submit(LogIdTtlCallable.get(new Callable<DiagOrderListOneResult>() {
                @Override
                public DiagOrderListOneResult call() throws Exception {
                    DiagOrderListOneResult diagOrderListOneResult = null;
                    try {
                        diagOrderListOneResult = new DiagOrderListOneResult();
                        //1.构造基本信息
                        buildOrderBaseInfo(nethpDiagInfo, diagOrderListOneResult);
                        //2.计算订单状态
                        DiagOrderStatusEnum diagOrderStatusEnum = calculateDiagOrderStatus(nethpDiagInfo);
                        if (diagOrderStatusEnum == null) {
                            //订单状态是必填项,所以如果识别出来需要报警,但是不能影响下一单
                            String alarmContent = String.format("患者端问诊单列表-订单状态不可识别,diagId:%s,logId:%s", nethpDiagInfo.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID));
                            Profiler.businessAlarm(UmpKeyConstant.SHOW_DIAG_LIST_STATUS_ERROR, System.currentTimeMillis(), alarmContent);
                            logger.error("CommonOrderListServiceImpl->loadResult,订单状态无法识别,diagId:{},diagInfo:{}", nethpDiagInfo.getPlatformDiagId(), JsonUtil.toJSONString(nethpDiagInfo));
                            return null;
                        }
                        diagOrderListOneResult.setOrderStatus(diagOrderStatusEnum.getCode());
                        buildDoctorInfo(nethpDiagInfo, diagOrderListOneResult, virtualDoctorHeadPortrait, virtualDoctorNameContent);
                        //4.构造患者信息
                        buildPatientInfo(nethpDiagInfo, diagOrderListOneResult);
                        //5.构造按钮列表
                        buildButtonListInfo(nethpDiagInfo, diagOrderListOneResult, null);
                        //6.构造样式列表
                        buildStyleInfo(nethpDiagInfo, diagOrderListOneResult);
                        //7.填充问诊单列表跳转地址
                        buildPackDiagListJumpUrl(diagOrderListOneResult,nethpDiagInfo);
                        //8.敏感信息打码
                        diagOrderListOneResult.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(nethpDiagInfo.getDiseaseDesc(), "loadResult_desc"));
                    } catch (Exception e) {
                        logger.info("CommonOrderListServiceImpl diagOrderListOneResult is error",e);
                    }
                    logger.info("CommonOrderListServiceImpl diagOrderListOneResult={}",JsonUtil.toJSONString(diagOrderListOneResult));
                    return diagOrderListOneResult;

                }
            }));
            resultMap.put(nethpDiagInfo.getPlatformDiagId(),submit);
        }
        for (NethpDiagInfo nethpDiagInfo : nethpDiagInfos) {
            try {
                DiagOrderListOneResult orderListOneResult = resultMap.get(nethpDiagInfo.getPlatformDiagId()).get(500L, TimeUnit.MILLISECONDS);
                if (orderListOneResult != null){
                    // 20221107 https://cf.jd.com/pages/viewpage.action?pageId=1118985209
//                        setDiseaseDesc(orderListOneResult,nethpDiagInfo);
                    diagOrderListResults.add(orderListOneResult);
                }
            } catch (Exception e) {
                logger.error("CommonOrderListServiceImpl-->loadResult.setdesc,is error",e);
            }
        }
        logger.info("CommonOrderListServiceImpl->loadResult | 返回结果diagOrderListResults={}",JsonUtil.toJSONString(diagOrderListResults));
        return diagOrderListResults;
    }
    /**
     *  设置病情描述信息
     * @param orderListOneResult
     * @param nethpDiagInfo
     */
    private void setDiseaseDesc(DiagOrderListOneResult orderListOneResult, NethpDiagInfo nethpDiagInfo) {
        if (StringUtils.isBlank(nethpDiagInfo.getBusinessData())){
            return;
        }
        JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
        String title = jsonObject.getString("title");
        if (StringUtils.isNotBlank(title)){
            orderListOneResult.setDiseaseDesc(jsonObject.getString("title")+nethpDiagInfo.getDiseaseDesc());
        }

    }

    private void buildPackDiagListJumpUrl(DiagOrderListOneResult order, NethpDiagInfo nethpDiagInfo) {
        Map<String,String> map=new HashMap<>();
        String skipUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.DIAG_SKIP_URL, "");
        JSONObject skipUrlJsonObject = JSONObject.parseObject(skipUrl);
        if (Objects.nonNull(skipUrlJsonObject)) {
            // 去评价 卫材租户特别处理
            if (VenderIdEnum.WEICAI.getTenantType().equals(order.getTenantType())) {
                String wcDoctorInfo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.WC_EXTEND_DOCTOR_INFO, "");
                if (!StringUtil.isBlank(wcDoctorInfo)) {
                    JSONObject wcDoctorConfig = JSONObject.parseObject(wcDoctorInfo);
                    String urlPrefix = wcDoctorConfig.getString("doctorEvaluateUrl");
                    String evaluateUrl = String.format(urlPrefix, order.getOrderId(), order.getDoctorId());
                    map.put("evaluateUrl", evaluateUrl);

                    String evaluateDetailUrlPrefix = wcDoctorConfig.getString("doctorEvaluateDetailUrl");
                    String evaluateDetailUrl = String.format(evaluateDetailUrlPrefix, order.getOrderId());
                    map.put("evaluateDetailUrl", evaluateDetailUrl);
                }
            } else {
                // 评价及评价详情
                    String urlPrefix = skipUrlJsonObject.getString("evaluateUrl");
                    String evaluateUrl = String.format(urlPrefix, order.getOrderId());
                    map.put("evaluateUrl", evaluateUrl);

                    String evaluateDetailUrlPrefix = skipUrlJsonObject.getString("evaluateDetailUrl");
                    String evaluateDetailUrl = String.format(evaluateDetailUrlPrefix, order.getOrderId());
                    map.put("evaluateDetailUrl", evaluateDetailUrl);
                }
            // 查看用药
              String viewMedicationUrl =  String.format(skipUrlJsonObject.getString("viewMedicationUrl"),order.getOrderId());
              map.put("viewMedicationUrl", viewMedicationUrl);
            // 查看报告
               String viewReportUrl =  String.format(skipUrlJsonObject.getString("viewReportUrl"),order.getDiagId());
              map.put("viewReportUrl", viewReportUrl);
            // 重新提问
            if (OrderSourceEnum.FINANCIAL_MEMBER.getId().equals(order.getSource())) {
                String financialMemberAskAgainUrl =  skipUrlJsonObject.getString("financialMemberAskAgainUrl");
                map.put("askAgainUrl", financialMemberAskAgainUrl);
            } else if (Objects.nonNull(nethpDiagInfo.getDiagType()) && Objects.equals(nethpDiagInfo.getDiagType(),40025)){
                String askAgainUrl =  skipUrlJsonObject.getString("askAgainUrl_ybdw");
                map.put("askAgainUrl", askAgainUrl);
            } else {
                String askAgainUrl =  skipUrlJsonObject.getString("askAgainUrl");
                map.put("askAgainUrl", askAgainUrl);
            }
            // 去支付
            String toPayBackUrl = "undefined";
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(order.getDiagType())) {
                 toPayBackUrl =  String.format(skipUrlJsonObject.getString("imageTextExpertConsultationToPayBackUrl"),order.getDiagId());
            }else if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.GATE.getId().equals(order.getDiagType())) {
                String careToPayBackUrl = skipUrlJsonObject.getString("careToPayBackUrl");
                Long sonDiagId = getSonDiagId(nethpDiagInfo);
                if (StringUtil.isNotEmpty(careToPayBackUrl) && sonDiagId != null){
                    toPayBackUrl =  String.format(careToPayBackUrl,sonDiagId);
                }
            }else if (Integer.valueOf(675).equals(order.getBusinessScene())) {
                toPayBackUrl = String.format(skipUrlJsonObject.getString("quickVideo675ToPayBackUrl"), order.getDiagId(), order.getOrderId());
            }
            map.put("toPayBackUrl", toPayBackUrl);
            if (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(order.getBusinessScene())
                    && ORDERSTATUS_WAITPAY.equals(order.getOrderStatus())
            ) {
                String privateDoctorToPayBackUrl = String.format(skipUrlJsonObject.getString("privateDoctorToPayBackUrl"), order.getDiagId(), order.getOrderId());
                map.put("toPayMiniBackUrl", privateDoctorToPayBackUrl);
            } else {
                map.put("toPayMiniBackUrl", toPayBackUrl);
            }
            // 复诊
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(order.getDiagType())) {
                String reviewDiagTypeUrl = String.format(skipUrlJsonObject.getString("reviewDiagTypeUrl"), order.getOrderId(),order.getDiagId());
                map.put("reviewDiagTypeUrl",reviewDiagTypeUrl);
            }
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(order.getServiceType())) {
                String reviewServiceTypeUrl = String.format(skipUrlJsonObject.getString("reviewServiceTypeUrl"), order.getOrderId());
                map.put("reviewServiceTypeUrl", reviewServiceTypeUrl);
            }
            // 随访SKU化一期 TODO 点击卡片跳转方式需要和前端确定
            if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(nethpDiagInfo.getDiagType())) {
                // 获取订单数据
                Integer cancelStatus = order.getCancelStatus();
                String orderStatus = order.getOrderStatus();
                Long doctorId = order.getDoctorId();
                Long skuId = nethpDiagInfo.getSkuId();
                Long taskGroupId = null;
                Long templateId = null;
                if (StringUtil.isNotEmpty(nethpDiagInfo.getBusinessData())) {
                    JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
                    taskGroupId = jsonObject.getLong("taskGroupId");
                    templateId = jsonObject.getLong("templateId");
                }
                String addAgainUrl = jumpUrlSelectUtil.selectJumpUrl("survey_spu_detail", "addServiceAgainUrl",nethpDiagInfo.getUserPin());

                // 已取消
                if (
                        CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus) ||
                        CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                ) {
                    if (StringUtils.isEmpty(addAgainUrl)) {
                        map.put("addAgainUrl", String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", doctorId, templateId, skuId));
                    } else {
                        map.put("addAgainUrl", String.format(addAgainUrl, doctorId, templateId, skuId));
                    }
                }
                // 未取消
                else {
                    // 待支付
                    if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
                        if (StringUtils.isEmpty(addAgainUrl)) {
                            map.put("addAgainUrl", String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", doctorId, templateId, skuId));
                        } else {
                            map.put("addAgainUrl", String.format(addAgainUrl, doctorId, templateId, skuId));
                        }
                    }
                    // 进行中
                    if (
                            DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus) ||
                            DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus) ||
                            DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                    ) {
                        map.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?diagId=%d&taskGroupId=%d&channel=", nethpDiagInfo.getPlatformDiagId(), taskGroupId));
                    }
                    // 已完成
                    else if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
                        // 手动终止
                        if (DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(nethpDiagInfo.getDiagnoseEndCode())) {
                            if (StringUtils.isEmpty(addAgainUrl)) {
                                map.put("addAgainUrl", String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", doctorId, templateId, skuId));
                            } else {
                                map.put("addAgainUrl", String.format(addAgainUrl, doctorId, templateId, skuId));
                            }
                            map.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?diagId=%d&taskGroupId=%d&channel=", nethpDiagInfo.getPlatformDiagId(), taskGroupId));
                        }
                        // 到期结束
                        else {
                            map.put("feedbackUrl", "https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no");
                            if (StringUtils.isEmpty(addAgainUrl)) {
                                map.put("addAgainUrl", String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", doctorId, templateId, skuId));
                            } else {
                                map.put("addAgainUrl", String.format(addAgainUrl, doctorId, templateId, skuId));
                            }
                            map.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?diagId=%d&taskGroupId=%d&channel=", nethpDiagInfo.getPlatformDiagId(), taskGroupId));
                        }
                    }
                }
            }
            // 获取支付完成后跳转页面
            if (
                    (TRIAGESCHEDULE_2.equals(order.getTriageSchedule()) && !ORDERSTATUS_WAITPAY.equals(order.getOrderStatus()))
                            ||
                            (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(order.getBusinessScene()) && ORDERSTATUS_WAITDIAG.equals(order.getOrderStatus()))
            ) {
                Integer businessStatus = order.getBusinessStatus();
                if (businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)) {
                    //患者信息需要补全
                    String afterPayUrl = String.format(skipUrlJsonObject.getString("afterPayUrl"),order.getDiagId());
                    if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(order.getDiagType()) && skipUrlJsonObject.containsKey("image_text_buchongxinxi_afterPayUrl")){
                        afterPayUrl = String.format(skipUrlJsonObject.getString("image_text_buchongxinxi_afterPayUrl"),order.getDiagId());
                    }
                    map.put("afterPayUrl", afterPayUrl);
                } else {
                    //卫材
                    if (VenderIdEnum.WEICAI.getTenantType().equals(order.getTenantType())) {
                        //卫材非复诊续方 https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=xxxxxx
                        if (!BusinessSceneEnum.WEICAI_FZXF_OLD.getType().equals(order.getBusinessScene())
                                && !BusinessSceneEnum.WEICAI_FZXF_NEW.getType().equals(order.getBusinessScene())
                                && !BusinessSceneEnum.WEICAI_SKUDETAIL_DIAG.getType().equals(order.getBusinessScene())
                                && !BusinessSceneEnum.WEICAI_SKUDETAIL_PLUS_DIAG.getType().equals(order.getBusinessScene())
                        ) {
                            String afterPayUrl = String.format(skipUrlJsonObject.getString("wcAfterPayUrl"),order.getDiagId());

                            map.put("afterPayUrl", afterPayUrl);
                        } else {
                            map.put("afterPayUrl", String.format(skipUrlJsonObject.getString("fzAfterPayUrl"),order.getDiagId()));
                        }
                    } else {
                        map.put("afterPayUrl", String.format(skipUrlJsonObject.getString("noWcFzAfterPayUrl"),order.getDiagId()));
                    }
                }
            }
            String businessSceneStr = order.getBusinessScene() != null ? String.valueOf(order.getBusinessScene()) : "";
            if (TRIAGESCHEDULE_1.equals(order.getTriageSchedule())
                    && ORDERSTATUS_INTRIAGEDOCTOR.equals(order.getOrderStatus())
            ) {
                boolean flag = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_JUMP_URL_CONFIG, businessSceneStr);
                if (flag) {
                    map.put("triageScheduleUrl",String.format(skipUrlJsonObject.getString("drugTriageScheduleUrl"),order.getDiagId()));
                } else {
                    if (order.getBusinessScene().equals(BusinessSceneEnum.NIGHT_FAST_DIAG.getType())) {
                        map.put("triageScheduleUrl", String.format(skipUrlJsonObject.getString("nightFastDiagTriageScheduleUrl"),order.getOrderId()));
                    } else {
                        map.put("triageScheduleUrl", String.format(skipUrlJsonObject.getString("quickTriageScheduleUrl"),order.getOrderId()));
                    }
                }
            }
            if (Objects.nonNull(nethpDiagInfo.getDiagType()) && Objects.equals(nethpDiagInfo.getDiagType(),40025)){
                //配置url地址
                Long parentDiagid = nethpDiagInfo.getParentDiagid()==null?nethpDiagInfo.getPlatformDiagId():nethpDiagInfo.getParentDiagid();
                Long orderId = nethpDiagInfo.getOrderId();
                if (nethpDiagInfo.getInnerBusinessDataInfo() != null && nethpDiagInfo.getInnerBusinessDataInfo().getParentOrderId() != null){
                    orderId = nethpDiagInfo.getInnerBusinessDataInfo().getParentOrderId();
                }
                map.put("answerDetailUrl", String.format(skipUrlJsonObject.getString("answerDetailUrl"),parentDiagid,orderId));
            }
        }
        logger.info("CommonOrderListServiceImpl->buildPackDiagListJumpUrl|map={}", JsonUtil.toJSONString(map));
        order.setExtendInfo(map);
    }

    private Long getSonDiagId(NethpDiagInfo nethpDiagInfo) {
        Long sonDiagId = null;
        try {
            if (StringUtil.isNotEmpty(nethpDiagInfo.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
                String skuInfos = jsonObject.getString("skuInfos");
                if (StringUtil.isNotEmpty(skuInfos)){
                    List<JSONObject> jsonObjects = JsonUtil.parseArray(skuInfos, JSONObject.class);
                    for (JSONObject object : jsonObjects) {
                        sonDiagId = object.getLong("diagId");
                        if (sonDiagId != null){
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("CommonOrderListServiceImpl.getSonDiagId is error",e);
        }
        return sonDiagId;
    }


    /**
     * 构造患者信息
     *
     * @param diagOrderListOneResult 单条结果
     */
    private void buildStyleInfo(NethpDiagInfo nethpDiagInfo, DiagOrderListOneResult diagOrderListOneResult) {
        List<String> styleList = new ArrayList<>(10);
        diagOrderListOneResult.setStyleList(styleList);
        //1.问诊完成的时候需要盖戳
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListOneResult.getOrderStatus())) {
            styleList.add(DiagOrderListStyleEnum.FINISH_STAMP.getCode());
        }

        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        Integer businessScene = innerBusinessData.getBusinessScene();
        //默认展示文案
        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(nethpDiagInfo.getServiceType()) || DiagTypeEnum.CARE.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by text" : "图文问诊");
        }
        if(ServiceTypeEnum.VIDEO.getId().equals(nethpDiagInfo.getServiceType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by video" : "视频问诊");
        }
        if(ServiceTypeEnum.PHONE.getId().equals(nethpDiagInfo.getServiceType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by phone" : "电话问诊");
        }
        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by text" : "团队问诊");
        }
        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by text" : "专家会诊");
        }
        if(DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName(overSeas ? "Consult by text" : "预约加号");
        }
        if(VenderIdEnum.ANDING.getId().equals(nethpDiagInfo.getVenderId())){
            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(nethpDiagInfo.getServiceType())){
                diagOrderListOneResult.setDiagLabelName("在线复诊");
            }
            if(ServiceTypeEnum.VIDEO.getId().equals(nethpDiagInfo.getServiceType())){
                diagOrderListOneResult.setDiagLabelName("视频问诊");
            }
            if(ServiceTypeEnum.PHONE.getId().equals(nethpDiagInfo.getServiceType())){
                diagOrderListOneResult.setDiagLabelName("电话问诊");
            }
        }
        if(VenderIdEnum.HNZYY.getId().equals(nethpDiagInfo.getVenderId())){
            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(nethpDiagInfo.getDiagType())){
                diagOrderListOneResult.setDiagLabelName("在线复诊");
            }
            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(nethpDiagInfo.getDiagType())){
                diagOrderListOneResult.setDiagLabelName("健康咨询");
            }
            if(DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(nethpDiagInfo.getDiagType())){
                diagOrderListOneResult.setDiagLabelName("特需服务");
            }
        }

        if(VenderIdEnum.NANKAI.getId().equals(nethpDiagInfo.getVenderId())){
            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(nethpDiagInfo.getDiagType())){
                diagOrderListOneResult.setDiagLabelName("在线复诊");
            }
            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(nethpDiagInfo.getDiagType())){
                diagOrderListOneResult.setDiagLabelName("健康咨询");
            }
        }
        if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName("极速电话");
        }
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName("随访服务");
        }
        if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName("医患问答");
        }
        if (DiagTypeEnum.INDIAG_PHONE.getId().equals(nethpDiagInfo.getDiagType())){
            diagOrderListOneResult.setDiagLabelName("诊中电话");
        }
        // 权益私人医生标签处理
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
            diagOrderListOneResult.setDiagLabelName(Objects.equals(1, diagOrderListOneResult.getProfessionType()) || Objects.isNull(diagOrderListOneResult.getProfessionType()) ? "私人医生" : "会员服务");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
            diagOrderListOneResult.setDiagLabelName(Objects.equals(1, diagOrderListOneResult.getProfessionType()) || Objects.isNull(diagOrderListOneResult.getProfessionType()) ? "私人医生-图文问诊" : "会员服务-图文咨询");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
            diagOrderListOneResult.setDiagLabelName(Objects.equals(1, diagOrderListOneResult.getProfessionType()) || Objects.isNull(diagOrderListOneResult.getProfessionType()) ? "私人医生-电话问诊" : "会员服务-电话咨询");
        }
        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
            diagOrderListOneResult.setDiagLabelName(Objects.equals(1, diagOrderListOneResult.getProfessionType()) || Objects.isNull(diagOrderListOneResult.getProfessionType()) ? "私人医生-视频问诊" : "会员服务-视频咨询");
        }
    }

    /**
     * 装载按钮列表
     *
     * @param nethpDiagInfo          问诊单详情
     * @param diagOrderListOneResult 问诊单结果
     * @param invoiceUrls
     */
    private void buildButtonListInfo(NethpDiagInfo nethpDiagInfo, DiagOrderListOneResult diagOrderListOneResult, Map<Long, String> invoiceUrls) {
        List<String> buttonList = new ArrayList<>(10);
        diagOrderListOneResult.setButtonList(buttonList);
        // 问诊单类型
        Integer diagType = nethpDiagInfo.getDiagType();
        logger.info("buildButtonListInfo diagType is {}", diagType);
        // 服务类型
        Integer serviceType = nethpDiagInfo.getServiceType();
        logger.info("buildButtonListInfo serviceType is {}", serviceType);
        // 订单状态
        String orderStatus = diagOrderListOneResult.getOrderStatus();
        logger.info("buildButtonListInfo orderStatus is {}", orderStatus);
        // 订单取消状态
        Integer orderCancelStatus = nethpDiagInfo.getCancelStatus();
        logger.info("buildButtonListInfo orderCancelStatus is {}", orderCancelStatus);
        // 如果是预约加号
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            Integer status = convertAddNumDiagnoseStatus(nethpDiagInfo);
            if (status != null) {
                diagOrderListOneResult.setOrderStatus(status.toString());
                if (status.equals(AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode())) {
                    // 待接诊
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                } else if (status.equals(AddNumDiagStatusEnum.DOCTOR_REJECT.getCode())
                        || status.equals(AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode())
                        || status.equals(AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode())
                        || status.equals(AddNumDiagStatusEnum.PATIENT_CANCEL.getCode())
                        || status.equals(AddNumDiagStatusEnum.SUCCESS_END.getCode())
                ) {
                    // 医生拒绝，医生取消，医生未接单，患者取消
                    buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                } else if (status.equals(AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode())) {
                    // 预约成功
                    buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                }
                return;
            }
        }
        // 如果是随访SKU化一期
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 已取消
            if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(orderCancelStatus)
                    || CancelStatusEnum.CANCELED.getCancelStatus().equals(orderCancelStatus)
            ) {
                buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
            }
            // 未取消
            else {
                // 待支付（不变）
                if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    buttonList.add(DiagOrderListButtonEnum.GO_PAY.getCode());
                }
                // 进行中（待接诊、分配医生中、进行中）
                else if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                ) {
                    buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
                }
                // 已完成
                else if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
                    // 手动终止
                    if (DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(nethpDiagInfo.getDiagnoseEndCode())) {
                        buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                    }
                    // 到期结束
                    else {
                        buttonList.add(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                        buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                    }
                }
            }
            return;
        }

        // 1.取消按钮-----------------------------------------------------------------------------------------------------
        // 1.1所有问诊未支付均可取消
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
            buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
        }
        // 1.2支付后
        //   1)电话问诊在预约前1个小时[可以取消](*)

        if (ServiceTypeEnum.PHONE.getId().equals(serviceType)
                && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                && nethpDiagInfo.getAppointmentTime() != null
        ) {
            if ((nethpDiagInfo.getAppointmentTime().getTime() - System.currentTimeMillis()) > DiagOrderConstants.PHONE_USER_CANCEL_TIMEOUT) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            }
        }
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(),InnerBusinessData.class);
        if (nethpDiagInfo.getPayTime() != null
                && BusinessSceneEnum.FAST_MOBIL_PHONE.getType().equals(innerBusinessData.getBusinessScene())
                && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
        ) {
            logger.info("innerBusinessData{}, payTime is {}",innerBusinessData,nethpDiagInfo.getPayTime().getTime());
            if ((System.currentTimeMillis() - nethpDiagInfo.getPayTime().getTime()) > DiagOrderConstants.QUICK_PHONE_USER_CANCEL) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            }
        }
        //  2)视频问诊在预约接诊前都可以取消
        if (ServiceTypeEnum.VIDEO.getId().equals(serviceType)
                && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
        ) {
            if (nethpDiagInfo.getAppointmentTime().getTime() > System.currentTimeMillis()) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            }
        }
        //  3)图文定向类支付后均[不可取消]
        //  4)图文非定向支付后超过15分钟如果还未分出医生则[可以取消](*)
        if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)
                && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
        ) {
            if ((System.currentTimeMillis() - nethpDiagInfo.getPayTime().getTime()) > DiagOrderConstants.NOT_DIRECTIONAL_DIAG_TIMEOUT) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            }
        }
        if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)
                && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
        ) {
            if ((System.currentTimeMillis() - nethpDiagInfo.getPayTime().getTime()) > DiagOrderConstants.NOT_DIRECTIONAL_DIAG_TIMEOUT) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            }
        }

        // 2.删除按钮(完成、取消、退款)------------------------------------------------------------------------------------
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)
        ) {
            buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
        }

        // 3.查看处方按钮/用药建议-------------------------------------------------------------------------------------------------
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(nethpDiagInfo.getBusinessIdentification()))) {
            Integer hasRx = AnalysisBusinessIdentification.getHasRxIndexNum(nethpDiagInfo.getBusinessIdentification());
            if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(hasRx)) {
                buttonList.add(DiagOrderListButtonEnum.SHOW_SUGGESTED.getCode());
            } else if (HasRxEnum.YES.getStatus().equals(hasRx)) {
                buttonList.add(DiagOrderListButtonEnum.SHOW_RX.getCode());
            }
        }

        // 4.进入问诊(仅限图文类的待接诊、接诊、医生分配中)-----------------------------------------------------------------------------------------
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)
                && (
                DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
        )
        ) {
            // 会诊单不可进入IM页
            if (!DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)) {
                buttonList.add(DiagOrderListButtonEnum.ENTER_DIAG.getCode());
            }
        }else if (DiagTypeEnum.INDIAG_PHONE.getId().equals(diagType)
                && (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus) || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus))){
            buttonList.add(DiagOrderListButtonEnum.ENTER_DIAG.getCode());
        }

        // 5.评价详情-----------------------------------------------------------------------------------------------------
        if (AnalysisBusinessIdentification.getIsEvaluatedIndex(nethpDiagInfo.getBusinessIdentification())) {
            buttonList.add(DiagOrderListButtonEnum.EVALUATE_DETAIL.getCode());
        }

        // 6.评价(诊中或完成-未评价)---------------------------------------------------------------------------------------
        if (!AnalysisBusinessIdentification.getIsEvaluatedIndex(nethpDiagInfo.getBusinessIdentification())) {
            // 只有在还没有评价的前提下再考虑状态
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
            ) {
                buttonList.add(DiagOrderListButtonEnum.EVALUATE.getCode());
            }
        }

        // 7.复诊按钮-----------------------------------------------------------------------------------------------------
        //   进入终态(完成、取消、已退款)的问诊单
        //   1.非定向单,如果接诊过显示复诊,如果没有接诊,显示重新提问
        //   2.定向单存在sid或gid显示复诊
        //   3.一病多问,完成显示重新提问
        if ((DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus))
                && !VenderIdEnum.ANDING.getId().equals(nethpDiagInfo.getVenderId())
                && !VenderIdEnum.HNZYY.getId().equals(nethpDiagInfo.getVenderId())
                && !VenderIdEnum.NANKAI.getId().equals(nethpDiagInfo.getVenderId())
                && !VenderIdEnum.WEICAI.getTenantType().equals(nethpDiagInfo.getTenantType())
                && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                && !DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)
        ) {
            if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)){
                    buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                }else if (nethpDiagInfo.getReceptionDoctorId() != null) {
                    if (nethpDiagInfo.getInnerBusinessDataInfo() != null
                            && (
                            StringUtil.isNotEmpty(nethpDiagInfo.getInnerBusinessDataInfo().getSid())
                                    || StringUtil.isNotEmpty(nethpDiagInfo.getInnerBusinessDataInfo().getGid())
                    )
                    ) {
                        if (DiagOrderConstants.DOCTOR_CANCEL_STATUS.equals(diagOrderListOneResult.getStatus())) {
                            // 医生注销时不展示复诊按钮
                        } else {
                            buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                        }
                    }
                } else {
                    // 判断业务场景值非家医，可展示重新提问按钮
                    InnerBusinessData innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo();
                    if (innerBusinessDataInfo != null && innerBusinessDataInfo.getBusinessScene() != null) {
                        if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DiagOrderConstants.FAMILY_DOCTOR_BUSINESS_SCENE, innerBusinessDataInfo.getBusinessScene() + "")) {
                            buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                        }
                    } else {
                        buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                    }
                }
            } else {
                if (nethpDiagInfo.getInnerBusinessDataInfo() != null
                        && (
                        StringUtil.isNotEmpty(nethpDiagInfo.getInnerBusinessDataInfo().getSid())
                                || StringUtil.isNotEmpty(nethpDiagInfo.getInnerBusinessDataInfo().getGid())
                        )
                ) {
                    if (DiagOrderConstants.DOCTOR_CANCEL_STATUS.equals(diagOrderListOneResult.getStatus())) {
                        // 医生注销时不展示复诊按钮
                    } else {
                        buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                    }
                }
            }
        }

        // 8.待支付------------------------------------------------------------------------------------------------------
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
            buttonList.add(DiagOrderListButtonEnum.GO_PAY.getCode());
        }

        // 查看发票按钮
        if (invoiceUrls != null && invoiceUrls.containsKey(nethpDiagInfo.getOrderId())) {
            buttonList.add(DiagOrderListButtonEnum.VIEW_INVOICE.getCode());
        }
        // 查看会诊报告按钮
        if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                && DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(nethpDiagInfo.getDiagnoseStatus())
        ) {
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            Long gdiagId = jsonObject.getLong("gdiagId");
            JsfResult<ConsultationInfoDTO> consultationDetail = null;
            try {
                consultationDetail = nethpGdiagInfoExportService.getConsultationDetail(nethpDiagInfo.getDoctorPin(), gdiagId);
            } catch (Throwable e) {
                // 异常时不影响主流业务
                logger.error("CommonOrderListServiceImpl.buildButtonListInfo,error", e);
            }
            if (consultationDetail != null
                    && BusinessErrorCode.SUCCESS.getCode().equals(consultationDetail.getCode())
            ) {
                // 未填写会诊意见时自动退诊
                if (consultationDetail.getData() != null
                        && consultationDetail.getData().getConclusionDiagnosis() != null
                ) {
                    buttonList.add(DiagOrderListButtonEnum.SHOW_CONSULTATION.getCode());
                }
            }
        }

        // 2.是否脱敏展示按钮 已完成 普通图文、极速问诊、京医速诊 主动评价5星
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
            try {
                // 查询该问诊单是否公开展示 获取评价分不为空 并且评价分是5星的
                JsfResult<SensitiveEvaLuaDTO> jsfResult = sensitiveDiagInfoExport.queryDiagDetailByDiagId(nethpDiagInfo.getPlatformDiagId());
                logger.info("CommonOrderListServiceImpl.buildButtonListInfo addSensitive 查询jsfResult{}", JsonUtil.toJSONString(jsfResult));
                if (jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null) {
                    if (jsfResult.getData().getVisiable()) {
                        buttonList.add(DiagOrderListButtonEnum.DISVISIABLE.getCode());
                    } else {
                        buttonList.add(DiagOrderListButtonEnum.VISIABLE.getCode());
                    }
                }
            } catch (Throwable e) {
                // 异常时不影响主流业务
                logger.error("CommonOrderListServiceImpl.buildButtonListInfo addSensitive,error", e);
            }
        }
        buttonShieldHandle(nethpDiagInfo,buttonList);

        logger.info("CommonOrderListServiceImpl.buildButtonListInfo diagId:{},buttonList:{},diagInfo:{}",diagOrderListOneResult.getDiagId(),JSONObject.toJSONString(buttonList),JsonUtil.toJSONString(nethpDiagInfo));
    }

    /**
     * 按钮屏蔽服务
     */
    private void buttonShieldHandle(NethpDiagInfo nethpDiagInfo, List<String> buttonList){
        if (Objects.isNull(nethpDiagInfo) || CollectionUtil.isEmpty(buttonList)) return;
        //获取DUCC配置，需要屏蔽的场景及屏蔽类型
        String shieldConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_BUTTON_LIST_SHIELD_CONFIG, "");
        if (StringUtil.isBlank(shieldConfig)) return;
        List<ButtonShieldConfig> buttonShieldConfigs = JsonUtil.parseArray(shieldConfig, ButtonShieldConfig.class);
        if (CollectionUtil.isEmpty(buttonShieldConfigs)) return;
        //businessData和innerBusinessData转为object，使得jsonpath可以取businessData里面的字段
        String businessData = nethpDiagInfo.getBusinessData();
        String innerBusinessData = nethpDiagInfo.getInnerBusinessData();
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(nethpDiagInfo));
        if (StringUtil.isNotBlank(businessData)) {
            jsonObject.put("businessData",JsonUtil.parseObject(businessData));
        }
        if (StringUtil.isNotBlank(innerBusinessData)) {
            jsonObject.put("innerBusinessData",JsonUtil.parseObject(innerBusinessData));
        }

        BusinessConfig diagInfoJson = new JsonObjectConfig(JsonUtil.toJSONString(jsonObject));
        for (ButtonShieldConfig config : buttonShieldConfigs) {
            if (StringUtil.isBlank(config.getShieldKeyPath()) || CollectionUtil.isEmpty(config.getShieldIndicators()) || CollectionUtil.isEmpty(config.getShieldButtons())) continue;
            //获取问诊单屏蔽指标，如果获取不到该指标则不进行屏蔽
            String shieldIndicator = diagInfoJson.getString(config.getShieldKeyPath());
            if (config.getShieldIndicators().contains(shieldIndicator)) {
                logger.info("CommonOrderListServiceImpl.buttonShieldHandle|移除屏蔽的button，ShieldButtons:{}",JsonUtil.toJSONString(config.getShieldButtons()));
                buttonList.removeAll(config.getShieldButtons());
            }
        }
    }
    @Data
    static class ButtonShieldConfig {
        //需要根据问诊单来进行屏蔽按照的字段路径
        private String shieldKeyPath;
        //满足屏蔽的值集合
        private Set<String> shieldIndicators;
        //需要屏蔽的button
        private Set<String> shieldButtons;

    }

    /**
     *          1    已经预约  等待医生接单        cancelStatus为0并且dbdiagnoseStatus为1
     * 			2	预约成功  请及时就诊         cancelStatus为0并且dbdiagnoseStatus为2
     * 			3	预约关闭  医生拒绝           cancelStatus为42并且cancelCode为12
     * 			4	预约关闭  医生取消（停诊）    cancelStatus为42并且cancelCode为13
     * 			5	预约关闭  医生超时未结单      cancelStatus为42并且cancelCode为12并且cancelReasonCode为25
     * 			6	预约已经取消			      cancelStatus为42并且cancelCode为11
     * 			7	就诊已经完成                 cancelStatus为0并且dbdiagnoseStatus为11
     * @param diagInfo
     * @return
     *
     *
     */
    private Integer convertAddNumDiagnoseStatus(NethpDiagInfo diagInfo) {
        Integer diagType = diagInfo.getDiagType();
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)){
            Integer cancelStatus = diagInfo.getCancelStatus();
            Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
            Integer cancelCode = diagInfo.getCancelCode();
            Integer cancelReasonCode = diagInfo.getCancelReasonCode();
            //非取消
            if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)){
                if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
                }else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
                }else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.SUCCESS_END.getCode();
                }
                //取消
            }else {
                if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
                }else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                    if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                        return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                    }
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
                }
            }
        }

        return  0;
    }
    /**
     * 构造基本信息
     *
     * @param nethpDiagInfo          问诊单详情
     * @param diagOrderListOneResult 问诊单条结果
     */
    private void buildOrderBaseInfo(NethpDiagInfo nethpDiagInfo, DiagOrderListOneResult diagOrderListOneResult) {
        logger.info("CommonOrderListServiceImpl->buildOrderBaseInfo begin");
        diagOrderListOneResult.setDiagId(nethpDiagInfo.getPlatformDiagId());
        diagOrderListOneResult.setOrderId(nethpDiagInfo.getOrderId());
        diagOrderListOneResult.setDiagStatus(nethpDiagInfo.getDiagnoseStatus());
        diagOrderListOneResult.setPayStatus(nethpDiagInfo.getPayStatus());
        diagOrderListOneResult.setCancelStatus(nethpDiagInfo.getCancelStatus());
        diagOrderListOneResult.setCancelReason(nethpDiagInfo.getCancelReason());
        diagOrderListOneResult.setCancelCode(nethpDiagInfo.getCancelCode());
        diagOrderListOneResult.setDiagnoseStatus(nethpDiagInfo.getDiagnoseStatus());
        diagOrderListOneResult.setDoctorId(nethpDiagInfo.getReceptionDoctorId() != null ? nethpDiagInfo.getReceptionDoctorId() : nethpDiagInfo.getDoctorId());
        diagOrderListOneResult.setServiceType(nethpDiagInfo.getServiceType());
        diagOrderListOneResult.setBusinessType(nethpDiagInfo.getBusinessType());
        diagOrderListOneResult.setDiagType(nethpDiagInfo.getDiagType());
        diagOrderListOneResult.setSource(nethpDiagInfo.getSubsystemDiagSource());
        diagOrderListOneResult.setOrderDueSum(nethpDiagInfo.getOrderDueSum());
        diagOrderListOneResult.setOrderSum(nethpDiagInfo.getOrderSum());
        diagOrderListOneResult.setDiseaseDesc(nethpDiagInfo.getDiseaseDesc());
        diagOrderListOneResult.setOriginalOrderTime(DateFormatUtils.format(nethpDiagInfo.getOrderTime(), "yyyy-MM-dd HH:mm:ss"));
        diagOrderListOneResult.setShowOrderTime(DateFormatUtils.format(nethpDiagInfo.getOrderTime(), "yyyy.MM.dd HH:mm"));
        diagOrderListOneResult.setVenderId(nethpDiagInfo.getVenderId());
        diagOrderListOneResult.setOrderTime(nethpDiagInfo.getOrderTime());
        diagOrderListOneResult.setTenantType(nethpDiagInfo.getTenantType());
        diagOrderListOneResult.setBusinessStatus(nethpDiagInfo.getBusinessStatus());
        diagOrderListOneResult.setBusinessData(nethpDiagInfo.getBusinessData());
        InnerBusinessData innerBusinessData = nethpDiagInfo.getInnerBusinessDataInfo();
        if(innerBusinessData != null){
            diagOrderListOneResult.setBusinessScene(innerBusinessData.getBusinessScene());
        }
        try {
            String invoiceStartTime = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "invoice_start_time");
            if(!StringUtil.isEmpty(invoiceStartTime)) {
                Date invoiceStartDate = DateUtil.parseDate(invoiceStartTime, "yyyy-MM-dd HH:mm");
                logger.info("CommonOrderListServiceImpl->buildOrderBaseInfo,invoiceStartDate:{}", invoiceStartDate);
                logger.info("CommonOrderListServiceImpl->buildOrderBaseInfo,invoiceStartDate:{}", nethpDiagInfo.getOrderTime().after(invoiceStartDate));
                if(invoiceStartDate != null && nethpDiagInfo.getOrderTime().after(invoiceStartDate)) {
                    diagOrderListOneResult.setCheckInvoice(Boolean.TRUE);
                }
            }
        } catch (Exception e) {
            logger.error("CommonOrderListServiceImpl->buildOrderBaseInfo,cause error,ignore", e);
        }
        if (nethpDiagInfo.getAppointmentTime() != null) {
            diagOrderListOneResult.setOriginalAppointmentTime(DateFormatUtils.format(nethpDiagInfo.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss"));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (EEEE) HH:mm");
            String strAppointmentTime = sdf.format(nethpDiagInfo.getAppointmentTime());
            diagOrderListOneResult.setShowAppointmentTime(strAppointmentTime.replace("星期", "周"));
        }
    }

    /**
     * 构造医生信息
     * <p>
     * 修改TriageSchedule逻辑时请同步调整 NethpOrderDetailExportImpl#resolveTriageSchedule(com.jd.newnethp.diag.patient.center.domain.core.NethpDiagInfo)
     *
     * @param nethpDiagInfo             问诊单详情
     * @param diagOrderListOneResult    单条结果
     * @param virtualDoctorNameContent  虚拟医生名称文案
     * @param virtualDoctorHeadPortrait 虚拟医生头像链接
     */
    private void buildDoctorInfo(NethpDiagInfo nethpDiagInfo, DiagOrderListOneResult diagOrderListOneResult, String virtualDoctorHeadPortrait, String virtualDoctorNameContent) {
        //判断是否为非定向单
        Boolean isNotDirectionalDiag = DiagCheckUtil.checkExtremeSpeedDiag(nethpDiagInfo.getDiagType());
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        logger.info("CommonOrderListServiceImpl-->buildDoctorInfo userPin={},diagId={},diagType={},isNotDirectionalDiag={},overSeas={}",nethpDiagInfo.getUserPin(),nethpDiagInfo.getPlatformDiagId(),nethpDiagInfo.getDiagType(),isNotDirectionalDiag,overSeas);
        //1.如果是非定向单
        if (isNotDirectionalDiag) {
            DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(nethpDiagInfo.getReceptionSkuId());
            //头像链接和科室信息是接诊医生是否确认的维度
            //1.1接诊医生未确定时不展示科室信息
            if (nethpDiagInfo.getReceptionDoctorId() == null) {
                diagOrderListOneResult.setDoctorHeadPortrait(virtualDoctorHeadPortrait);
                diagOrderListOneResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_UN_CONFIRM.getCode());
            } else {
                //1.2接诊医生已确定
                DoctorBaseInfoClientDTO doctorHeadPortrait = this.getDoctorHeadPortrait(nethpDiagInfo.getReceptionDoctorId(),nethpDiagInfo.getVenderId(), nethpDiagInfo.getTenantType());
                diagOrderListOneResult.setDoctorHeadPortrait(doctorHeadPortrait.getDoctorHeadPic());
                diagOrderListOneResult.setProfessionType(doctorHeadPortrait.getProfessionType());
                diagOrderListOneResult.setProfessionTypeName(doctorHeadPortrait.getProfessionTypeName());
                diagOrderListOneResult.setStatus(doctorHeadPortrait.getStatus());
                diagOrderListOneResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
                diagOrderListOneResult.setFirstDepartment(nethpDiagInfo.getReceptionFirstDepartmentName());
                diagOrderListOneResult.setSecondDepartment(nethpDiagInfo.getReceptionSecondDepartmentName());
                if(overSeas && doctorEnglishInfoEnum !=null){
                    //diagOrderListOneResult.setFirstDepartment(nethpDiagInfo.getReceptionFirstDepartmentName());
                    diagOrderListOneResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
                }
            }
            if(overSeas && doctorEnglishInfoEnum !=null){
                nethpDiagInfo.setReceptionDoctorName(doctorEnglishInfoEnum.getDoctorName());
                virtualDoctorNameContent = "Your doctor is coming soon.";
            }
            //计算医生名称是通过订单状态的维度
            this.calculateDoctorName(diagOrderListOneResult, nethpDiagInfo, virtualDoctorNameContent);
        } else {
            //2.定向单
            DoctorBaseInfoClientDTO doctorHeadPortrait = this.getDoctorHeadPortrait(nethpDiagInfo.getDoctorId(), nethpDiagInfo.getVenderId(),nethpDiagInfo.getTenantType());
            diagOrderListOneResult.setDoctorHeadPortrait(doctorHeadPortrait.getDoctorHeadPic());
            diagOrderListOneResult.setProfessionType(doctorHeadPortrait.getProfessionType());
            diagOrderListOneResult.setProfessionTypeName(doctorHeadPortrait.getProfessionTypeName());
            diagOrderListOneResult.setStatus(doctorHeadPortrait.getStatus());
            diagOrderListOneResult.setTriageSchedule(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode());
            diagOrderListOneResult.setFirstDepartment(nethpDiagInfo.getFirstDepartmentName());
            diagOrderListOneResult.setSecondDepartment(nethpDiagInfo.getSecondDepartmentName());
            diagOrderListOneResult.setDoctorName(nethpDiagInfo.getDoctorName());
            if(overSeas){
                DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(nethpDiagInfo.getSkuId());
                if(doctorEnglishInfoEnum != null) {
                    //diagOrderListOneResult.setFirstDepartment(nethpDiagInfo.getReceptionFirstDepartmentName());
                    diagOrderListOneResult.setSecondDepartment(doctorEnglishInfoEnum.getDoctorDept());
                    diagOrderListOneResult.setDoctorName(doctorEnglishInfoEnum.getDoctorName());
                }
            }
            //专家团队要展示团队名称
            if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(nethpDiagInfo.getDiagType())){
                String businessData = nethpDiagInfo.getBusinessData();
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if(jsonObject != null) {
                    diagOrderListOneResult.setDoctorName(jsonObject.get("teamName") != null? jsonObject.get("teamName").toString() : null);
                }
            }
        }
    }


    /**
     * 构造患者信息
     *
     * @param nethpDiagInfo          问诊单详情
     * @param diagOrderListOneResult 单条结果
     */
    private static void buildPatientInfo(NethpDiagInfo nethpDiagInfo, DiagOrderListOneResult diagOrderListOneResult) {
        diagOrderListOneResult.setPatientName(nethpDiagInfo.getPatientName());
        diagOrderListOneResult.setPatientAge(DateUtils.birthdayToAge(nethpDiagInfo.getPatientBirthday(), nethpDiagInfo.getOrderTime()));
        diagOrderListOneResult.setPatientSex(nethpDiagInfo.getPatientSex());
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        if(overSeas){
            diagOrderListOneResult.setPatientAge(PatientAgeUtil.englishAgeString(nethpDiagInfo.getPatientBirthday(), nethpDiagInfo.getOrderTime()));
        }
    }

    /**
     * 计算医生名称
     *
     * @param diagOrderListOneResult   单条订单结果
     * @param nethpDiagInfo            问诊单详情
     * @param virtualDoctorNameContent 虚拟医生名称文案
     */
    private void calculateDoctorName(DiagOrderListOneResult diagOrderListOneResult, NethpDiagInfo nethpDiagInfo, String virtualDoctorNameContent) {
        DiagOrderStatusEnum diagOrderStatusEnum = DiagOrderStatusEnum.fromId(diagOrderListOneResult.getOrderStatus());
        switch (diagOrderStatusEnum) {
            case WAIT_PAY:
                diagOrderListOneResult.setDoctorName(virtualDoctorNameContent);
                break;
            case WAIT_DIAG:
                diagOrderListOneResult.setDoctorName(virtualDoctorNameContent);
                break;
            case IN_DIAG:
                diagOrderListOneResult.setDoctorName(nethpDiagInfo.getReceptionDoctorName());
                break;
            case FINISH_DIAG:
                diagOrderListOneResult.setDoctorName(nethpDiagInfo.getReceptionDoctorName());
                break;
            case CANCELED:
                diagOrderListOneResult.setDoctorName(DiagOrderConstants.JD_DOCTOR_HELPER);
                break;
            case IN_REFUND:
            case FINISH_REFUND:
                if (nethpDiagInfo.getReceptionDoctorId() != null) {
                    diagOrderListOneResult.setDoctorName(nethpDiagInfo.getReceptionDoctorName());
                } else {
                    diagOrderListOneResult.setDoctorName(DiagOrderConstants.JD_DOCTOR_HELPER);
                }
                break;
            case IN_TRIAGE_DOCTOR:
                diagOrderListOneResult.setDoctorName(virtualDoctorNameContent);
                break;
            default:
                break;
        }
    }

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    /**
     * 构造问诊单列表查询条件
     *
     * @param diagOrderListInnerParam 内部参数
     * @return 问诊查询条件
     */
    private DiagOrderListQuery buildDiagListQuery(DiagOrderListInnerParam diagOrderListInnerParam) {
        //查询条件
        DiagOrderListQuery diagOrderListQuery = new DiagOrderListQuery();
        //1.设置用户PIN
        diagOrderListQuery.setUserPin(diagOrderListInnerParam.getUserPin());
        //2.设置状态筛选项
        if (StringUtil.isBlank(diagOrderListInnerParam.getStatusFiltering())) {
            diagOrderListQuery.setStatusFiltering(null);
        } else {
            diagOrderListQuery.setStatusFiltering(diagOrderListInnerParam.getStatusFiltering());
        }
        //3.设置患者姓名
        if (StringUtil.isBlank(diagOrderListInnerParam.getPatientName())) {
            diagOrderListQuery.setPatientName(null);
        } else {
            diagOrderListQuery.setPatientName(diagOrderListInnerParam.getPatientName());
        }
        //4.设置容量
        //容量小于最小值,则直接返回空
        if (diagOrderListInnerParam.getPageSize() < DiagOrderConstants.DIAG_ORDER_LIST_PAGE_SIZE_MIN) {
            logger.error("CommonOrderListServiceImpl->showDiagList,请求容量小于最小值!");
            return null;
        }
        //容量大于最大值,则按照最大值处理
        if (diagOrderListInnerParam.getPageSize() > DiagOrderConstants.DIAG_ORDER_LIST_PAGE_SIZE_MAX) {
            logger.error("CommonOrderListServiceImpl->showDiagList,请求容量超过最大值!");
            diagOrderListQuery.setPageSize(DiagOrderConstants.DIAG_ORDER_LIST_PAGE_SIZE_MAX);
        } else {
            diagOrderListQuery.setPageSize(diagOrderListInnerParam.getPageSize());
        }
        //5.设置偏移量
        diagOrderListQuery.setOffset((diagOrderListInnerParam.getPageIndex() - 1) * diagOrderListInnerParam.getPageSize());
        //6.设置流程
        if (diagOrderListInnerParam.getSource() == null) {
            diagOrderListQuery.setSource(null);
        } else {
            diagOrderListQuery.setSource(diagOrderListInnerParam.getSource());
        }



        //9.通道
        diagOrderListQuery.setChannel(diagOrderListInnerParam.getChannel());
        diagOrderListQuery.setQueryChannel(diagOrderListInnerParam.getQueryChannel());
        //10.购药父单Id
        if (diagOrderListInnerParam.getDrugParentOrderId() != null && diagOrderListInnerParam.getDrugParentOrderId() > 0) {
            logger.info("CommonOrderListServiceImpl->buildDiagListQuery,userPin:{},drugParentOrderId:{},groupType:{}", diagOrderListInnerParam.getUserPin(), diagOrderListInnerParam.getDrugParentOrderId(), GroupTypeEnum.B2C_DISEASE_TRIAGE.getCode());
            List<NhpDiagOrderGroupDTO> nhpDiagOrderGroupDTOS = diagDetailInfoRpc.selectByGroupIdAndUserPin(diagOrderListInnerParam.getUserPin(), diagOrderListInnerParam.getDrugParentOrderId() + "", GroupTypeEnum.B2C_DISEASE_TRIAGE.getCode());
            logger.info("CommonOrderListServiceImpl->buildDiagListQuery,订单分组查询结果:{}", JsonUtil.toJSONString(nhpDiagOrderGroupDTOS));
            if (CollectionUtil.isEmpty(nhpDiagOrderGroupDTOS)) {
                logger.info("CommonOrderListServiceImpl->buildDiagListQuery,根据购药父单:{},查询不到问诊订单", diagOrderListInnerParam.getDrugParentOrderId());
                return null;
            }
            List<Long> diagIds = new ArrayList<>();
            for (NhpDiagOrderGroupDTO nhpDiagOrderGroupDTO : nhpDiagOrderGroupDTOS) {
                if (nhpDiagOrderGroupDTO.getDiagId() != null && nhpDiagOrderGroupDTO.getDiagId() > 0) {
                    diagIds.add(nhpDiagOrderGroupDTO.getDiagId());
                }
            }
            if (CollectionUtil.isEmpty(diagIds)) {
                logger.info("CommonOrderListServiceImpl->buildDiagListQuery,根据购药父单:{},提取不出任何问诊订单", diagOrderListInnerParam.getDrugParentOrderId());
                return null;
            }
            diagOrderListQuery.setDiagIds(diagIds);
        }


        // 拼接

        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptDiagTypes())){
            List<Integer> diagTypesAcceptIntList = new ArrayList<>();
            for (Integer diagType : diagOrderListInnerParam.getAcceptDiagTypes()) {

                if(DiagTypeEnum.VIDEO_FAST_DIAG.getId().equals(diagType)){
                    diagOrderListQuery.setVideoFastType(diagType);
                    continue;
                }
                diagTypesAcceptIntList.add(diagType);
            }
            diagOrderListQuery.setAcceptDiagTypes(diagTypesAcceptIntList);
        }

        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptBusinessScene())){
            diagOrderListQuery.setAcceptBusinessScene(diagOrderListInnerParam.getAcceptBusinessScene());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptBusinessType())){
            diagOrderListQuery.setAcceptBusinessType(diagOrderListInnerParam.getAcceptBusinessType());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptCancelStatus())){
            diagOrderListQuery.setAcceptCancelStatus(diagOrderListInnerParam.getAcceptCancelStatus());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptChannel())){
            diagOrderListQuery.setAcceptChannel(diagOrderListInnerParam.getAcceptChannel());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptDiagnoseStatus())){
            diagOrderListQuery.setAcceptDiagnoseStatus(diagOrderListInnerParam.getAcceptDiagnoseStatus());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptPayStatus())){
            diagOrderListQuery.setAcceptPayStatus(diagOrderListInnerParam.getAcceptPayStatus());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptServiceType())){
            diagOrderListQuery.setAcceptServiceType(diagOrderListInnerParam.getAcceptServiceType());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptSource())){
            diagOrderListQuery.setAcceptSources(diagOrderListInnerParam.getAcceptSource());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getAcceptTenantType())){
            diagOrderListQuery.setAcceptTenantType(diagOrderListInnerParam.getAcceptTenantType());
        }


        if(diagOrderListInnerParam.getPatientId() != null){
            diagOrderListQuery.setPatientId(diagOrderListInnerParam.getPatientId());
        }
        if(CollectionUtils.isNotEmpty(diagOrderListInnerParam.getWithoutBusinessScene())){
            diagOrderListQuery.setWithoutBusinessScene(diagOrderListInnerParam.getWithoutBusinessScene());
        }
        return diagOrderListQuery;
    }

    /**
     * 计算订单状态
     *
     * @param nethpDiagInfo 问诊单详情
     * @return 订单状态
     */
    private static DiagOrderStatusEnum calculateDiagOrderStatus(NethpDiagInfo nethpDiagInfo) {
        //问诊状态
        Integer diagnoseStatus = nethpDiagInfo.getDiagnoseStatus();
        //支付状态
        Integer payStatus = nethpDiagInfo.getPayStatus();
        //取消状态
        Integer cancelStatus = nethpDiagInfo.getCancelStatus();
        //取消分两大类,已取消:41,42 未取消:0,39,40,43,而且应该支持白名单,也就是说如果是不在这个范围的状态就不应该兼容
        //是否已经取消
        boolean canceled = CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus);
        //是否未取消
        boolean notCanceled = CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.APPLY_CANCEL.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.CANCEL_FAILED.getCancelStatus().equals(cancelStatus);
        //1.待支付(diag=1,17#pay=81#cancel=0,39,40,43)
        if ((DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus().equals(diagnoseStatus))
                && PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.WAIT_PAY;
        }
        //2.待接诊(diag=1,15,17#pay=82#cancel=0,39,40,43)
        //2.1-非定向单(医生分配中)
        Boolean isNotDirectionalDiag = DiagCheckUtil.checkExtremeSpeedDiag(nethpDiagInfo.getDiagType());
        if (isNotDirectionalDiag) {
            if ((DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus().equals(diagnoseStatus))
                    && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                    && notCanceled) {
                // 一问多答特殊处理
                if(DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(nethpDiagInfo.getDiagType())){
                    return DiagOrderStatusEnum.WAIT_DIAG;
                }
                return DiagOrderStatusEnum.IN_TRIAGE_DOCTOR;
            }
        }
        //2.2-定向单(待接诊)
        if ((DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus))
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.WAIT_DIAG;
        }
        //3.问诊中(diag=2#pay=82#cancel=0,39,40,43)
        if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.IN_DIAG;
        }
        //4.已完成(diag=11#pay=82#cancel=0,39,40,43)
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.FINISH_DIAG;
        }
        //5.已取消(pay=81#cancel=41,42)
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus)
                && canceled) {
            return DiagOrderStatusEnum.CANCELED;
        }
        //6.退款中(pay=82#cancel=41,42)
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && canceled) {
            return DiagOrderStatusEnum.IN_REFUND;
        }
        //7.已退款(pay=83)
        if (PayStatusEnum.REFUND.getPayStatus().equals(payStatus)) {
            return DiagOrderStatusEnum.FINISH_REFUND;
        }
        return null;
    }


    /***
     * 根据医生id获取医生头像
     * @param doctorId 医生ID
     * @return 医生头像
     */
    private DoctorBaseInfoClientDTO getDoctorHeadPortrait(Long doctorId, Long venderId, String tenantType) {
        DoctorBaseInfoClientDTO resultDto = new DoctorBaseInfoClientDTO();
        try {
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(doctorId);
            doctorDetailClientParam.setTenantId(tenantType);
            doctorDetailClientParam.setStatus(-1);
//            DoctorDetailParam param=new DoctorDetailParam();
//            param.setDoctorId(doctorId);
//            param.setTenantId(tenantType);
            logger.info("getDoctorHeadPortrait doctorId:{},venderId={},tenantType={}",doctorId,venderId,tenantType);
            if(venderId == null || VenderIdEnum.JINGDONG.getId().equals(venderId)) {
                //1.如果doctorId为空,则返回默认头像链接
                if (doctorId == null || doctorId < 0) {
                    logger.error("CommonOrderListServiceImpl->getDoctorHeadPortrait,医生ID为空,返回默认头像!");
                    resultDto.setDoctorHeadPic(DiagOrderConstants.DEFAULT_DOCTOR_HEAD_PORTRAIT);
                    resultDto.setStatus(1);
                    return resultDto;
                }
                //2.先从缓存中获取,如果获取成功则直接返回
                String doctorHeadPortrait = jimRedisService.get(DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + doctorId);
                logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},缓存命中:{}", doctorId, doctorHeadPortrait);
                if (StringUtil.isNotBlank(doctorHeadPortrait)) {
                    DoctorBaseInfoClientDTO redisDoctorDetailDTO = JsonUtil.parseObject(doctorHeadPortrait, DoctorBaseInfoClientDTO.class);
                    logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},解析后:{}", doctorId, JsonUtil.toJSONString(redisDoctorDetailDTO));
                    return redisDoctorDetailDTO;
                }
                //3.缓存中没有头像,则在线拉取医生头像
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},在线拉取命中:{}", doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO));
                if (doctorBaseInfoClientDTO != null && StringUtils.isNotBlank(doctorBaseInfoClientDTO.getDoctorHeadPic()) && doctorBaseInfoClientDTO.getStatus() != null) {
                    jimRedisService.setEx(DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO), DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT, TimeUnit.MINUTES);
                    resultDto.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
                    resultDto.setProfessionType(doctorBaseInfoClientDTO.getProfessionType());
                    resultDto.setProfessionTypeName(doctorBaseInfoClientDTO.getProfessionTypeName());
                    resultDto.setStatus(doctorBaseInfoClientDTO.getStatus());
                    return resultDto;
                }
            } else {
                //2.先从缓存中获取,如果获取成功则直接返回
                String doctorHeadPortrait = jimRedisService.get(DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + venderId + doctorId);
                logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},缓存命中:{}", doctorId, doctorHeadPortrait);
                if (StringUtil.isNotBlank(doctorHeadPortrait)) {
                    DoctorBaseInfoClientDTO redisDoctorDetailDTO = JsonUtil.parseObject(doctorHeadPortrait, DoctorBaseInfoClientDTO.class);
                    logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},解析后:{}", doctorId, JsonUtil.toJSONString(redisDoctorDetailDTO));
                    return redisDoctorDetailDTO;
                }
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                logger.info("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},在线拉取命中:{}", doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO));
                if (doctorBaseInfoClientDTO != null && StringUtils.isNotBlank(doctorBaseInfoClientDTO.getDoctorHeadPic()) && doctorBaseInfoClientDTO.getStatus() != null) {
                    jimRedisService.setEx(DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY + venderId + doctorId, JsonUtil.toJSONString(doctorBaseInfoClientDTO), DiagOrderConstants.DIAG_ORDER_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT, TimeUnit.MINUTES);
                    resultDto.setDoctorHeadPic(doctorBaseInfoClientDTO.getDoctorHeadPic());
                    resultDto.setProfessionType(doctorBaseInfoClientDTO.getProfessionType());
                    resultDto.setProfessionTypeName(doctorBaseInfoClientDTO.getProfessionTypeName());
                    resultDto.setStatus(doctorBaseInfoClientDTO.getStatus());
                    return resultDto;
                }
            }
            //4.在线无法拉取医生头像,则使用默认头像链接
            logger.error("CommonOrderListServiceImpl->getDoctorHeadPortrait,doctorId:{},在线拉取头像失败,返回默认头像!", doctorId);
            resultDto.setDoctorHeadPic(DiagOrderConstants.DEFAULT_DOCTOR_HEAD_PORTRAIT);
            resultDto.setStatus(1);
            return resultDto;
        } catch (Throwable e) {
            logger.error("CommonOrderListServiceImpl-->getDoctorHeadPortrait,返回默认医生头像,doctorId={}", doctorId, e);
            resultDto.setDoctorHeadPic(DiagOrderConstants.DEFAULT_DOCTOR_HEAD_PORTRAIT);
            resultDto.setStatus(1);
            return resultDto;
        }
    }


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.method.OrderListServiceImpl.queryDiagListToES", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpDiagInfo> queryDiagListToES(DiagOrderListQuery diagOrderListQuery) {
        NhpClientInfo client = ClientUtil.buildNhpClientInfo(null);
        List<NethpDiagInfo> defaultResult = new ArrayList<>();
        try {
            QueryEsListParam queryEsListParam = builderQueryEsListParamParam(diagOrderListQuery);
            logger.info("converted queryEsListParam value={}", JsonUtil.toJSONString(queryEsListParam));
            Result<Pagination<QueryDiagListDTO>> response = null;
            if(diagOrderListQuery.getNeed40000()!=null &&
                    diagOrderListQuery.getNeed40000() -1 ==0 ){
                response  = diagInfoQueryExport.queryAllDiagInfoList(client, queryEsListParam);
            }else{
                response = diagInfoQueryExport.queryNethpDiagInfoList(client, queryEsListParam);

            }
            logger.info("queryDiagListToES output param={}", JsonUtil.toJSONString(response));
            if (response == null && !BusinessErrorCode.SUCCESS.getCode().equals(response.getCode())
                    || response.getData() == null) {
                logger.warn("queryDiagListToES call rpc interface is fail");
                return defaultResult;
            }
            List<QueryDiagListDTO> data = response.getData().getData();
            if (org.apache.commons.collections.CollectionUtils.isEmpty(data)) {
                logger.warn("data result is empty");
                return defaultResult;
            }
            return convert2NethpDiagInfo(data);
        } catch (Exception ex) {
            logger.error("queryDiagListToES query error", ex);
        }
        return defaultResult;
    }

    private QueryEsListParam builderQueryEsListParamParam(DiagOrderListQuery param) {
        QueryEsListParam queryEsListParam = new QueryEsListParam();
        //需要注意！在es的查询接口内该参数表示页数，不是表示偏移量！最开始做切换的人没有做好该处需要注意
        queryEsListParam.setPageIndex(param.getOffset());
        queryEsListParam.setPageSize(param.getPageSize());
        queryEsListParam.setUserPin(param.getUserPin());
        queryEsListParam.setDiagIds(param.getDiagIds());
        queryEsListParam.setVenderId(param.getVenderId());
        queryEsListParam.setDoctorPin(param.getDoctorPin());
        setStatus(queryEsListParam, param);
        if (param.getChannel() != null) {
            queryEsListParam.setChannel(Collections.singletonList(param.getChannel()));
        }
        if (param.getSource() != null) {
            queryEsListParam.setSource(Collections.singletonList(param.getSource()));
        }
        if (StringUtil.isNotBlank(param.getTenantType())) {
            queryEsListParam.setTenantType(Collections.singletonList(param.getTenantType()));
        }

        queryEsListParam.setPatientName(param.getPatientName());
        if (param.getVideoFastType() != null) {
            Map<String, List<Map<String, List<String>>>> videoFastTypeMap = getVideoFastType();
            if(org.springframework.util.CollectionUtils.isEmpty(queryEsListParam.getOrDynamicParam())){
                queryEsListParam.setOrDynamicParam(videoFastTypeMap);
            }else {
                queryEsListParam.getOrDynamicParam().putAll(videoFastTypeMap);
            }
            //queryEsListParam.setOrDynamicParam(videoFastTypeMap);
        }
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getTenantTypes())) {
            queryEsListParam.setTenantType(param.getTenantTypes());
        }

        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptDiagTypes())){
            queryEsListParam.setDiagTypeList(param.getAcceptDiagTypes());
        }

        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptBusinessScene())){
            queryEsListParam.setBusinessScene(param.getAcceptBusinessScene());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptBusinessType())){
            queryEsListParam.setBusinessType(param.getAcceptBusinessType());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptCancelStatus())){
            queryEsListParam.setCancelStatus(param.getAcceptCancelStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptChannel())){
            queryEsListParam.setChannel(param.getAcceptChannel());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptDiagnoseStatus())){
            queryEsListParam.setDiagnoseStatus(param.getAcceptDiagnoseStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptPayStatus())){
            queryEsListParam.setPayStatus(param.getAcceptPayStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptServiceType())){
            queryEsListParam.setServiceType(param.getAcceptServiceType());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptSources())){
            queryEsListParam.setSource(param.getAcceptSources());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(param.getAcceptTenantType())){
            queryEsListParam.setTenantType(param.getAcceptTenantType());
        }
        if(param.getPatientId() != null){
            queryEsListParam.setPatientId(param.getPatientId());
        }
        if(CollectionUtils.isNotEmpty(param.getWithoutBusinessScene())){
            queryEsListParam.setWithoutBusinessScene(param.getWithoutBusinessScene());
        }


        // 随访sku一期需求中，40023是随访单，当前校验医患是否有进行中的问诊单需要隔离这样的服务单
        if (CollectionUtil.isNotEmpty(param.getWithoutDiagTypes())) {
            queryEsListParam.setWithoutDiagTypes(param.getWithoutDiagTypes());
        }
        return queryEsListParam;
    }
    /**
     * 设置状态
     * @param queryEsListParam
     * @param param
     */
    private void setStatus( QueryEsListParam queryEsListParam,DiagOrderListQuery param) {
        String statusFiltering=param.getStatusFiltering();
        if(com.jd.common.util.StringUtils.isEmpty(statusFiltering)){
            return;
        }
        if (statusFiltering.equals("waitPay")) {
            queryEsListParam.setDiagnoseStatus(Arrays.asList(1, 17));
            queryEsListParam.setPayStatus(Arrays.asList(81));
            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
        } else if (statusFiltering.equals("waitDiag")) {
            queryEsListParam.setDiagnoseStatus(Arrays.asList(1, 15, 17));
            queryEsListParam.setPayStatus(Arrays.asList(82));
            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
        } else if (statusFiltering.equals("inDiag")) {
            queryEsListParam.setDiagnoseStatus(Arrays.asList(2));
            queryEsListParam.setPayStatus(Arrays.asList(82));
            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
        } else if (statusFiltering.equals("finishDiag")) {
            queryEsListParam.setOrDynamicParam(finish());
/*            queryEsListParam.setDiagnoseStatus(Arrays.asList(11));
            queryEsListParam.setPayStatus(Arrays.asList(0, 39, 40, 43));*/
            queryEsListParam.setCancelStatus(Arrays.asList(41, 42));
        }
    }

    private Map<String, List<Map<String, List<String>>>> finish() {
        Map<String, List<Map<String, List<String>>>> finishedMap = new HashMap<>();
        List<Map<String, List<String>>> diagTypeList = new ArrayList<>();
        Map<String, List<String>> cancelStatus = new HashMap<>();
        cancelStatus.put("cancelStatus", Arrays.asList("0", "39", "40", "43"));
        Map<String, List<String>> diagnoseStatusMap = new HashMap<>();
        diagnoseStatusMap.put("diagnoseStatus", Arrays.asList("11"));
        diagTypeList.add(cancelStatus);
        diagTypeList.add(diagnoseStatusMap);
        finishedMap.put("cancelStatus", diagTypeList);
        return finishedMap;
    }

    /**
     * 获取极速视频参数，参数【明辉】提供
     * {"diagTypeList":[{"diagTypeList":["20000"]},{"diagnoseStatus":["1","2","10"]}]}}
     *
     * @return
     */
    private Map<String, List<Map<String, List<String>>>> getVideoFastType() {
        Map<String, List<Map<String, List<String>>>> videoFastMap = new HashMap<>();
        List<Map<String, List<String>>> diagTypeList = new ArrayList<>();
        Map<String, List<String>> diagTypeListMap = new HashMap<>();
        diagTypeListMap.put(VIDEO_FAST_KEY, Arrays.asList(DiagTypeEnum.VIDEO_FAST_DIAG.getId().toString()));
        Map<String, List<String>> diagnoseStatusMap = new HashMap<>();
        diagnoseStatusMap.put("diagnoseStatus", Arrays.asList("1", "2", "11"));
        diagTypeList.add(diagTypeListMap);
        diagTypeList.add(diagnoseStatusMap);
        videoFastMap.put(VIDEO_FAST_KEY, diagTypeList);
        return videoFastMap;
    }

    /**
     * 将返回对象转换成NethpDiagInfo
     *
     * @param dataList
     * @return
     */
    private List<NethpDiagInfo> convert2NethpDiagInfo(List<QueryDiagListDTO> dataList) {
        List<NethpDiagInfo> result = new ArrayList<>();
        if(CollectionUtil.isEmpty(dataList)){
            logger.info("dataList is null");
            return result;
        }
        for (QueryDiagListDTO item : dataList) {
            logger.info("convert2NethpDiagInfo item={}",JsonUtil.toJSONString(item));
            NethpDiagInfo diagInfo = new NethpDiagInfo();
            diagInfo.setReceptionAssistantDoctorPin(item.getReceptionDoctorPin());
            diagInfo.setVenderId(item.getVenderId());
            diagInfo.setRxStatus(item.getRxStatus());

            diagInfo.setCancelReasonCode(item.getCancelReasonCode());
            diagInfo.setOrderSettlePrice(item.getOrderSettlePrice());
            diagInfo.setStatus(item.getStatus());
            diagInfo.setHospitalCode(item.getHospitalCode());
            diagInfo.setHospitalName(item.getHospitalName());
            diagInfo.setReceptionHospitalCode(item.getReceptionHospitalCode());
            diagInfo.setReceptionHospitalName(item.getReceptionHospitalName());
            diagInfo.setDiagnoseEndCode(item.getDiagnoseEndCode());
            diagInfo.setBusinessStatus(item.getBusinessStatus());
            diagInfo.setBusinessId(item.getBusinessId());

            Date appointmentTime = DateUtil.parseDateWithPatterns(item.getAppointmentTime(), DATE_FORMAT);
            if (appointmentTime != null) {
                diagInfo.setAppointmentTime(appointmentTime);
            }
            diagInfo.setDiagLimitTimes(item.getDiagLimitTimes());
            diagInfo.setPatientAgeString(item.getPatientAgeString());
            diagInfo.setId(item.getId());
            diagInfo.setPlatformDiagId(item.getPlatformDiagId());
            diagInfo.setOrderId(item.getOrderId());
            diagInfo.setParentDiagid(item.getParentDiagid());
            diagInfo.setSubsystemDiagSource(item.getSubsystemDiagSource());
            diagInfo.setSubsystemDiagId(item.getSubsystemDiagId());
            diagInfo.setUserPin(item.getUserPin());
            diagInfo.setPatientId(item.getPatientId());
            diagInfo.setPatientName(item.getPatientName());
            diagInfo.setPatientSex(item.getPatientSex());
            Date patientBirthday = DateUtil.parseDateWithPatterns(item.getPatientBirthday(), "yyyy-MM-dd");
            if (patientBirthday != null) {
                diagInfo.setPatientBirthday(patientBirthday);
            }
            diagInfo.setPatientPhone(item.getPatientPhone());
            diagInfo.setDoctorId(item.getDoctorId());
            diagInfo.setDoctorName(item.getDoctorName());
            diagInfo.setDoctorPin(item.getDoctorPin());
            diagInfo.setSkuId(item.getSkuId());
            diagInfo.setReceptionDoctorId(item.getReceptionDoctorId());
            diagInfo.setReceptionDoctorName(item.getReceptionDoctorName());
            diagInfo.setReceptionDoctorPin(item.getReceptionDoctorPin());
            diagInfo.setReceptionSkuId(item.getReceptionSkuId());
            diagInfo.setServiceType(item.getServiceType());
            diagInfo.setBusinessType(item.getBusinessType());
            diagInfo.setDiagType(item.getDiagType());

            logger.info("convert2NethpDiagInfo orderTime={}",item.getOrderTime());
            Date orderTime = DateUtil.parseDateWithPatterns(item.getOrderTime(), DATE_FORMAT);
            if (orderTime != null) {
                diagInfo.setOrderTime(orderTime);
            }
            diagInfo.setDiseaseDesc(item.getDiseaseDesc());
            diagInfo.setTreatmentMessage(item.getTreatmentMessage());
            diagInfo.setDiagnoseStatus(item.getDiagnoseStatus());
            diagInfo.setPayStatus(item.getPayStatus());
            diagInfo.setPayType(item.getPayType());
            Date payTime = DateUtil.parseDateWithPatterns(item.getPayTime(), DATE_FORMAT);
            if (payTime != null) {
                diagInfo.setPayTime(payTime);
            }
            diagInfo.setCancelStatus(item.getCancelStatus());
            diagInfo.setCancelCode(item.getCancelCode());
            diagInfo.setCancelTime(item.getCancelTime());
            diagInfo.setCancelReason(item.getCancelReason());
            diagInfo.setDiagnoseStartTime(item.getDiagnoseStartTime());
            diagInfo.setDiagnoseEndTime(item.getDiagnoseEndTime());
            diagInfo.setOrderDueSum(item.getOrderDueSum());
            diagInfo.setOrderSum(item.getOrderSum());
            diagInfo.setOrderType(item.getOrderType());
            diagInfo.setChannel(item.getChannel());
            diagInfo.setBusinessIdentification(item.getBusinessIdentification());
            diagInfo.setBusinessData(item.getBusinessData());
            diagInfo.setTopicType(item.getTopicType());
            diagInfo.setInnerBusinessData(item.getInnerBusinessData());
            diagInfo.setCreated(item.getCreated());
            diagInfo.setModified(item.getModified());
            diagInfo.setFirstDepartmentCode(item.getFirstDepartmentCode());
            diagInfo.setFirstDepartmentName(item.getFirstDepartmentName());
            diagInfo.setSecondDepartmentCode(item.getSecondDepartmentCode());
            diagInfo.setSecondDepartmentName(item.getSecondDepartmentName());
            diagInfo.setReceptionFirstDepartmentCode(item.getReceptionFirstDepartmentCode());
            diagInfo.setReceptionFirstDepartmentName(item.getReceptionFirstDepartmentName());
            diagInfo.setReceptionSecondDepartmentCode(item.getReceptionSecondDepartmentCode());
            diagInfo.setReceptionSecondDepartmentName(item.getReceptionSecondDepartmentName());
            diagInfo.setHasRx(item.getHasRx());
            diagInfo.setEvaluated(item.getEvaluated());
            diagInfo.setNeedRx(item.getNeedRx());
            diagInfo.setDiagnoseEndReason(item.getDiagnoseEndReason());
            diagInfo.setTenantType(item.getTenantType());
            result.add(diagInfo);
        }
        logger.info("result val={}", JsonUtil.toJSONString(result));
        return result;
    }

    private List<NethpDiagInfo> convert2NethpDiagInfoV2(List<QueryDiagListDTO> dataList) {
        List<NethpDiagInfo> result = new ArrayList<>();
        if(CollectionUtil.isEmpty(dataList)){
            logger.info("dataList is null");
            return result;
        }
        for (QueryDiagListDTO item : dataList) {
            logger.info("convert2NethpDiagInfo item={}",JsonUtil.toJSONString(item));
            NethpDiagInfo diagInfo = new NethpDiagInfo();
            diagInfo.setReceptionAssistantDoctorPin(item.getReceptionDoctorPin());
            diagInfo.setVenderId(item.getVenderId());
            diagInfo.setRxStatus(item.getRxStatus());

            diagInfo.setCancelReasonCode(item.getCancelReasonCode());
            diagInfo.setOrderSettlePrice(item.getOrderSettlePrice());
            diagInfo.setStatus(item.getStatus());
            diagInfo.setHospitalCode(item.getHospitalCode());
            diagInfo.setHospitalName(item.getHospitalName());
            diagInfo.setReceptionHospitalCode(item.getReceptionHospitalCode());
            diagInfo.setReceptionHospitalName(item.getReceptionHospitalName());
            diagInfo.setDiagnoseEndCode(item.getDiagnoseEndCode());
            diagInfo.setBusinessStatus(item.getBusinessStatus());
            diagInfo.setBusinessId(item.getBusinessId());

            Date appointmentTime = DateUtil.parseDateWithPatterns(item.getAppointmentTime(), DATE_FORMAT);
            if (appointmentTime != null) {
                diagInfo.setAppointmentTime(appointmentTime);
            }
            diagInfo.setDiagLimitTimes(item.getDiagLimitTimes());
            diagInfo.setPatientAgeString(item.getPatientAgeString());
            diagInfo.setId(item.getId());
            diagInfo.setPlatformDiagId(item.getPlatformDiagId());
            diagInfo.setOrderId(item.getOrderId());
            diagInfo.setParentDiagid(item.getParentDiagid());
            diagInfo.setSubsystemDiagSource(item.getSubsystemDiagSource());
            diagInfo.setSubsystemDiagId(item.getSubsystemDiagId());
            diagInfo.setUserPin(item.getUserPin());
            diagInfo.setPatientId(item.getPatientId());
            diagInfo.setPatientName(item.getPatientName());
            diagInfo.setPatientSex(item.getPatientSex());

            logger.info("convert2NethpDiagInfo patientBirthday={}",item.getPatientBirthday());
            if (StringUtil.isNotBlank(item.getPatientBirthday())) {
                diagInfo.setPatientBirthday(new Date(Long.valueOf(item.getPatientBirthday())));
            }
            diagInfo.setPatientPhone(item.getPatientPhone());
            diagInfo.setDoctorId(item.getDoctorId());
            diagInfo.setDoctorName(item.getDoctorName());
            diagInfo.setDoctorPin(item.getDoctorPin());
            diagInfo.setSkuId(item.getSkuId());
            diagInfo.setReceptionDoctorId(item.getReceptionDoctorId());
            diagInfo.setReceptionDoctorName(item.getReceptionDoctorName());
            diagInfo.setReceptionDoctorPin(item.getReceptionDoctorPin());
            diagInfo.setReceptionSkuId(item.getReceptionSkuId());
            diagInfo.setServiceType(item.getServiceType());
            diagInfo.setBusinessType(item.getBusinessType());
            diagInfo.setDiagType(item.getDiagType());

            logger.info("convert2NethpDiagInfo orderTime={}",item.getOrderTime());
            if(StringUtil.isNotBlank(item.getOrderTime())){
                diagInfo.setOrderTime(new Date(Long.valueOf(item.getOrderTime())));
            }
            diagInfo.setDiseaseDesc(item.getDiseaseDesc());
            diagInfo.setTreatmentMessage(item.getTreatmentMessage());
            diagInfo.setDiagnoseStatus(item.getDiagnoseStatus());
            diagInfo.setPayStatus(item.getPayStatus());
            diagInfo.setPayType(item.getPayType());
            Date payTime = DateUtil.parseDateWithPatterns(item.getPayTime(), DATE_FORMAT);
            if (payTime != null) {
                diagInfo.setPayTime(payTime);
            }
            diagInfo.setCancelStatus(item.getCancelStatus());
            diagInfo.setCancelCode(item.getCancelCode());
            diagInfo.setCancelTime(item.getCancelTime());
            diagInfo.setCancelReason(item.getCancelReason());
            diagInfo.setDiagnoseStartTime(item.getDiagnoseStartTime());
            diagInfo.setDiagnoseEndTime(item.getDiagnoseEndTime());
            diagInfo.setOrderDueSum(item.getOrderDueSum());
            diagInfo.setOrderSum(item.getOrderSum());
            diagInfo.setOrderType(item.getOrderType());
            diagInfo.setChannel(item.getChannel());
            diagInfo.setBusinessIdentification(item.getBusinessIdentification());
            diagInfo.setBusinessData(item.getBusinessData());
            diagInfo.setTopicType(item.getTopicType());
            diagInfo.setInnerBusinessData(item.getInnerBusinessData());
            diagInfo.setCreated(item.getCreated());
            diagInfo.setModified(item.getModified());
            diagInfo.setFirstDepartmentCode(item.getFirstDepartmentCode());
            diagInfo.setFirstDepartmentName(item.getFirstDepartmentName());
            diagInfo.setSecondDepartmentCode(item.getSecondDepartmentCode());
            diagInfo.setSecondDepartmentName(item.getSecondDepartmentName());
            diagInfo.setReceptionFirstDepartmentCode(item.getReceptionFirstDepartmentCode());
            diagInfo.setReceptionFirstDepartmentName(item.getReceptionFirstDepartmentName());
            diagInfo.setReceptionSecondDepartmentCode(item.getReceptionSecondDepartmentCode());
            diagInfo.setReceptionSecondDepartmentName(item.getReceptionSecondDepartmentName());
            diagInfo.setHasRx(item.getHasRx());
            diagInfo.setEvaluated(item.getEvaluated());
            diagInfo.setNeedRx(item.getNeedRx());
            diagInfo.setDiagnoseEndReason(item.getDiagnoseEndReason());
            diagInfo.setTenantType(item.getTenantType());
            result.add(diagInfo);
        }
        logger.info("result val={}", JsonUtil.toJSONString(result));
        return result;
    }
}
