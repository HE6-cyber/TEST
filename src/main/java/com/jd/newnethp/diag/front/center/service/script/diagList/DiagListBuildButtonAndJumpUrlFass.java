package com.jd.newnethp.diag.front.center.service.script.diagList;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.dto.GiftSwitch;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListDuccConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.DiagListButtonAsyncService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.DiagListButtonShieldConfig;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.NethpGdiagInfoRPC;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.PatientImPageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.SensitiveDiagInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.url.VirtualUserCommomExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;
import com.jd.newnethp.in.diag.export.impage.dto.PatientImPageSwitch;
import com.jd.newnethp.sentinel.adapter.jsf.utils.UmpManager;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author xuheng
 * @Classname DiagListBuildButtonAndJumpUrlFass 依赖：diagListCalculateDiagOrderStatus
 * @Description 问诊单列表数据加工-构建按钮及跳转链接
 * @Date 2024/11/20 下午7:52
 */
public class DiagListBuildButtonAndJumpUrlFass extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Autowired
    private NethpGdiagInfoRPC nethpGdiagInfoRPC;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;
    @Autowired
    private SensitiveDiagInfoExportRpc sensitiveDiagInfoExportRpc;
    @Autowired
    private DiagListButtonAsyncService diagListButtonAsyncService;
    /**
     * 镁信链接
     */
    @Autowired
    private VirtualUserCommomExportRpc virtualUserCommomExportRpc;

    /**
     * 查询患者IM新跳转链接的切量服务
     */
    @Resource
    private PatientImPageExportRpc patientImPageExportRpc;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private PennantService pennantService;

    @Value("${ducc-env}")
    private String env;

    @Override
    public Object run(Binding binding) {
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            logger.info("diagLaistBuildButtonAndJumpUrlFass#process -> queryBen={}, beanConfig={}", queryBean, JsonUtil.toJSONString(beanConfig));
            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
                return null;
            }

            Map<String, Object> contextParam = context.getContextParam();
            DiagOrderListParam requestParam = (DiagOrderListParam)contextParam.get("requestParam");

            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            Collection<Future<Boolean>> futures = new ArrayList<>();
            Map<Long, GiftSwitch> doctorPennantMap = null;
            try {
                List<Long> doctorIds = queryDataMap.values().stream().filter(v-> v.getReceptionDoctorId() != null).map(QueryDiagListDTO::getReceptionDoctorId).collect(Collectors.toList());
                FloatingParam param = new FloatingParam();
                param.setPage("diagList");
                param.setChannel(requestParam.getQueryChannel());
                param.setSource(requestParam.getSource());
                param.setTenantId(requestParam.getTenantType());
                doctorPennantMap = pennantService.getDoctorPennantVisibleStatusByDoctorIds(doctorIds, "patient", param);
                logger.info("DiagListBuildButtonAndJumpUrlImpl.process,批量获取医生锦旗开关，问诊单列表锦旗入口:{}", JsonUtil.toJSONString(doctorPennantMap));
            } catch (Exception e) {
                logger.error("DiagListBuildButtonAndJumpUrlImpl.process,批量获取医生锦旗开关异常，问诊单列表锦旗入口关闭:", e);
            }
            // 查询新IM切量跳转链接的入参集合
            List<PatientImPageSwitch> patientImPageSwitchList = new ArrayList<>();
            for (DiagOrderListItemResult item : processDataList) {
                DiagOrderListItemResult finitem = item;
                Map<Long, GiftSwitch> finalDoctorPennantMap = doctorPennantMap;

                //异步构建问诊单列表页按钮信息（单维度的异步）
                CompletableFuture<Boolean> completableFutureBuildButton = CompletableFuture.supplyAsync(() -> {
                    try{
                        long startTime = System.currentTimeMillis();
                        finitem.setDiagListButton(new ArrayList<>());
                        LogSDKUtil.setTraceId(logId, traceId);
                        // 构建按钮列表
                        buildButtonList(finitem, queryDataMap.get(finitem.getDiagId() + ""), finalDoctorPennantMap,requestParam);
                        // 构建跳转链接
                        buildJumpUrlList(finitem, queryDataMap.get(finitem.getDiagId() + ""), patientImPageSwitchList);
                        //构建按钮信息
                        buildButton(finitem, queryDataMap.get(finitem.getDiagId() + ""),requestParam);
                        long endTime = System.currentTimeMillis();
                        logger.info("diagListBuildButtonAndJumpUrlFass userTime={}",endTime-startTime);
                        return true;
                    }catch (BusinessException e) {
                        logger.error("diagListBuildButtonAndJumpUrlFass--> setPatientNameAndRxId.businessError 执行异常",e);
                    } catch (Throwable e){
                        logger.error("diagListBuildButtonAndJumpUrlFass--> setPatientNameAndRxId.error 执行异常",e);
                    }finally {
                        LogSDKUtil.setTraceIdNull();
                    }
                    return false;
                }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
                futures.add(completableFutureBuildButton);
            }

            //超时时间
            for (Future<Boolean> future : futures) {
                try {
                    future.get(1000, TimeUnit.MILLISECONDS);
                }catch (Exception e){
                    logger.error("diagListBuildButtonAndJumpUrlFass buildService error",e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DIAG_LIST_BUTTON_ERROR, String.format("问诊单列表构建按钮异常, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                }
            }
            try{
                // 查询新的im跳转链接 300毫秒超时 超时就不取了 等后面切量全量了，这个接口不调用了 我们自己加到IM链接的后缀上
                logger.info("查询新的im跳转链接object,patientImPageSwitchList:{}",JSONObject.toJSONString(patientImPageSwitchList));
                Future newImJumpUrlFuture = getEnterDiagSwitchJsf(patientImPageSwitchList);
                Object object = newImJumpUrlFuture.get(300, TimeUnit.MILLISECONDS);
                logger.info("查询新的im跳转链接object->object:{}", JSONObject.toJSONString(object));
                List<PatientImPageSwitch> patientList = (List<PatientImPageSwitch>) object;
                Map<Long, PatientImPageSwitch> mapResult = patientList.stream().collect(Collectors.toMap(PatientImPageSwitch::getDiagId,patient -> patient));
                if (com.jd.jdbc.common.util.CollectionUtils.isNotEmpty(mapResult)) {
                    for (DiagOrderListItemResult item : processDataList) {
                        if(item.getDiagId() != null && mapResult.containsKey(item.getDiagId())){
                            item.getExtendInfo().putAll(mapResult.get(item.getDiagId()).getUrlMap());
                        }
                    }
                }
            } catch (Throwable e) {
                logger.error("获取新的im跳转链接rpc结果超时或者异常", e);
            }

        } catch (Throwable e){
            logger.error("问诊单列表数据加工-构建按钮及跳转链接异常error.e", e);
        }
        return null;
    }

    /**
     * 构建按钮列表
     */
    private void buildButtonList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, Map<Long, GiftSwitch> doctorPennantMap, DiagOrderListParam requestParam) {
        List<String> buttonList = new ArrayList<>(10);
        diagOrderListItemResult.setButtonList(buttonList);
        List<DiagListButtonDTO> diagListButton = diagOrderListItemResult.getDiagListButton();
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 如果是预约加号
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            buildButtonListForAddNumDiag(diagOrderListItemResult, queryDiagListDTO, buttonList);
        }
        // 如果是随访SKU化一期
        else if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            buildButtonListForSurveyDiag(diagOrderListItemResult, queryDiagListDTO, buttonList);
        }
        // 通用处理
        else {
            logger.info("diagListBuildButtonAndJumpUrlFass.process,buildButtonList:{}", JsonUtil.toJSONString(doctorPennantMap));
            buildButtonList(diagOrderListItemResult, queryDiagListDTO, buttonList,doctorPennantMap,requestParam);
            // 以前的buttonList只返回了buttonKey，信息太少，需要在前端做很多逻辑，后面将button控制的行为由后端进行下发，本次在定向问诊取消中先将几个定向问诊的取消按钮放入新的buttonList中，以后逐渐将其他业务的按钮也迁移过来
            buildButtonListNew(diagOrderListItemResult, queryDiagListDTO, diagListButton,doctorPennantMap);
        }
    }

    /**
     * 构建按钮列表-预约加号类型订单
     */
    private void buildButtonListForAddNumDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, List<String> buttonList) {
        Integer status = convertAddNumDiagnoseStatus(queryDiagListDTO);
        if (status != null) {
            diagOrderListItemResult.setOrderStatus(status.toString());
            // 待接诊
            if (status.equals(AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode())
            ) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL_RETENTION.getCode());
                buttonList.add(DiagOrderListButtonEnum.SHOW_ORDER_DETAIL.getCode());
            }
            // 医生拒绝，医生取消，医生未接单，患者取消
            else if (status.equals(AddNumDiagStatusEnum.DOCTOR_REJECT.getCode())
                    || status.equals(AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode())
                    || status.equals(AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode())
                    || status.equals(AddNumDiagStatusEnum.PATIENT_CANCEL.getCode())
                    || status.equals(AddNumDiagStatusEnum.SUCCESS_END.getCode())
            ) {
                buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
            }
            // 预约成功
            else if (status.equals(AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode())) {
                buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                buttonList.add(DiagOrderListButtonEnum.CANCEL_RETENTION.getCode());
                buttonList.add(DiagOrderListButtonEnum.SHOW_ORDER_DETAIL.getCode());
            }
        }
        logger.info("diagListBuildButtonAndJumpUrlFass#buildButtonListForAddNumDiag -> diagId={}, buttonList={}", queryDiagListDTO.getPlatformDiagId(), JSONObject.toJSONString(buttonList));
    }

    /**
     * 构建按钮列表-随访类型订单
     */
    private void buildButtonListForSurveyDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, List<String> buttonList) {
        // 订单状态（取组件计算后的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // 订单取消状态
        Integer orderCancelStatus = queryDiagListDTO.getCancelStatus();
        // 完成、取消、已退款 所有问诊均可删除
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)
        ) {
            buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
        }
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
                if (DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(queryDiagListDTO.getDiagnoseEndCode())) {
                    buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                }
                // 到期结束
                else {
                    buttonList.add(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                    buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                }
            }
        }
        logger.info("diagListBuildButtonAndJumpUrlFass#buildButtonListForSurveyDiag -> diagId={}, buttonList={}", queryDiagListDTO.getPlatformDiagId(), JSONObject.toJSONString(buttonList));
    }

    /**
     * 构建按钮列表-通用处理
     */
    private void buildButtonListNew(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, List<DiagListButtonDTO> buttonList, Map<Long, GiftSwitch> doctorPennantMap)  {
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 订单状态（取其他组件重新计算的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        Integer payStatus = diagOrderListItemResult.getPayStatus();
        // 已支付待接诊状态下，这些问诊类型返回新的按钮-取消按钮
        if (Objects.equals(PayStatusEnum.PAID.getPayStatus(), payStatus) && Objects.equals(DiagOrderStatusEnum.WAIT_DIAG.getCode(), orderStatus)) {
            // 20231107 新增规则：当问诊类型是专家团队（10013）、定向电话（30000）、定向视频（20000）、定向图文（10000）、私人医生（10008、10030） 就出取消按钮 https://cf.jd.com/pages/viewpage.action?pageId=1380337885 第4条
            boolean matchDiagType = Objects.equals(Integer.valueOf(10013), diagType)
                    || Objects.equals(Integer.valueOf(30000), diagType)
                    || Objects.equals(Integer.valueOf(20000), diagType)
                    || Objects.equals(Integer.valueOf(10000), diagType)
                    || Objects.equals(Integer.valueOf(10008), diagType)
                    || Objects.equals(Integer.valueOf(10030), diagType)
                    || Objects.equals(Integer.valueOf(10037), diagType)
                    ;
            if (matchDiagType) {
                DiagListButtonDTO dto = new DiagListButtonDTO();
                dto.setCode(DiagOrderListButtonEnum.CANCEL.getCode());
                dto.setButtonName("取消订单");
                dto.setType(1);
                if (Objects.equals(FrontConstant.PRODUCTION_ENV, env)) {
                    dto.setJumpUrl("https://laputa.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + diagOrderListItemResult.getOrderId());
                } else {
                    dto.setJumpUrl("https://laputa-yf.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + diagOrderListItemResult.getOrderId());
                }
                buttonList.add(dto);
            }
        }

        //送锦旗按钮，问诊单是进行中或已完成且不是非医角色露出送锦旗按钮，一问一答(395)和一问多答(394)两个场景不出新春送锦旗按钮，因为这俩场景没有会话，送完锦旗进不去im
        if (doctorPennantMap != null && !doctorPennantMap.isEmpty() && queryDiagListDTO.getReceptionDoctorId() != null
                && doctorPennantMap.containsKey(queryDiagListDTO.getReceptionDoctorId())) {
            GiftSwitch giftSwitch = doctorPennantMap.get(queryDiagListDTO.getReceptionDoctorId());
            if (giftSwitch != null && BooleanUtils.isTrue(giftSwitch.getSwitchStatus()) && StringUtil.isNotBlank(giftSwitch.getButtonName())
                    && (CollectionUtil.isEmpty(giftSwitch.getNotAllowedDiagBusinessScene()) || !giftSwitch.getNotAllowedDiagBusinessScene().contains(diagOrderListItemResult.getBusinessScene()))
                    && (DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus) || DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus))
                    && !DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                    && !DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)) {
                DiagListButtonDTO dto = new DiagListButtonDTO();
                dto.setCode(DiagOrderListButtonEnum.PENNANT_CHINESE_NEW_YEAR.getCode());
                dto.setButtonName(giftSwitch.getButtonName());
                dto.setType(1);
                dto.setSort(99);
                dto.setJumpUrl("https://m.healthjd.com/sendBrocadeFlag/brocadeFlag/index?doctorId=" + queryDiagListDTO.getReceptionDoctorId() + "&page=diagList&diagId=" + diagOrderListItemResult.getDiagId());
                buttonList.add(dto);
            }
        }
    }
    private void buildButtonList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO, List<String> buttonList, Map<Long, GiftSwitch> doctorPennantMap, DiagOrderListParam requestParam)  {
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 服务类型
        Integer serviceType = queryDiagListDTO.getServiceType();
        // 订单状态（取其他组件重新计算的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // 问诊状态
        Integer diagStatus = diagOrderListItemResult.getDiagStatus();
        // 订单取消状态
        Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
        // 订单场景值
        Integer businessScene = diagOrderListItemResult.getBusinessScene();
        // now
        long now = System.currentTimeMillis();
        // innerBusinessData
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
        // innerBusinessDataInfo
        InnerBusinessData innerBusinessDataInfo = queryDiagListDTO.getInnerBusinessDataInfo();
        // appointmentTime
//        Date appointmentTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss");
        // payTime
        Date payTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getPayTime(), "yyyy-MM-dd HH:mm:ss");

        // 1.取消按钮-----------------------------------------------------------------------------------------------------
        // 1.1 未支付 所有问诊均可取消
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
            buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
        }
        // 1.2 待接诊
        else if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)) {
            // 20231107 新增规则：当问诊类型是专家团队（10013）、定向电话（30000）、定向视频（20000）、定向图文（10000）、私人医生（10008、10030） 就出取消按钮 https://cf.jd.com/pages/viewpage.action?pageId=1380337885 第4条
            boolean matchDiagType = Objects.equals(Integer.valueOf(10013), diagType)
                    || Objects.equals(Integer.valueOf(30000), diagType)
                    || Objects.equals(Integer.valueOf(20000), diagType)
                    || Objects.equals(Integer.valueOf(10000), diagType)
                    || Objects.equals(Integer.valueOf(10008), diagType)
                    || Objects.equals(Integer.valueOf(10030), diagType)
                    || Objects.equals(Integer.valueOf(20035), diagType)
                    || Objects.equals(Integer.valueOf(10037), diagType)
                    ;
            if (matchDiagType) {
                buttonList.add(DiagOrderListButtonEnum.CANCEL_RETENTION.getCode());
            }

            // 电话问诊在预约前1个小时[可以取消](*) 20231107 删除此规则
            // 视频问诊在预约接诊前都可以取消 20231107 删除此规则
            // 40025 医患问答 支付后超过15分钟如果还未接诊则[可以取消](*)
            if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)) {
                if ((now - payTime.getTime()) > ListConstants.DIAG_LIST_NOT_DIRECTIONAL_DIAG_TIMEOUT) {
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                }
            }
        }
        // 1.3 医生分配中
        else if (DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)) {
            // 极速电话问诊用户五分钟后显示取消按钮
            if (BusinessSceneEnum.FAST_MOBIL_PHONE.getType().equals(innerBusinessData.getBusinessScene()) && payTime != null) {
                if ((now - payTime.getTime()) > ListConstants.DIAG_LIST_QUICK_PHONE_USER_CANCEL) {
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                }
            }
            // 图文非定向支付后超过15分钟如果还未分出医生则[可以取消](*)
            if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                if (payTime != null && (now - payTime.getTime()) > ListConstants.DIAG_LIST_NOT_DIRECTIONAL_DIAG_TIMEOUT) {
                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                }
            }
        }

        // 2.删除按钮----------------------------------------------------------------------------------------------------
        // 完成、取消、已退款 所有问诊均可删除
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)
        ) {
            buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
        }

        // 3.送锦旗按钮，问诊单是进行中或已完成且不是非医角色露出送锦旗按钮，一问一答(395)和一问多答(394)两个场景不出新春送锦旗按钮，因为这俩场景没有会话，送完锦旗进不去im
        GiftSwitch giftSwitch = null;
        if (doctorPennantMap != null && !doctorPennantMap.isEmpty() && queryDiagListDTO.getReceptionDoctorId() != null
                && doctorPennantMap.containsKey(queryDiagListDTO.getReceptionDoctorId())){
            giftSwitch = doctorPennantMap.get(queryDiagListDTO.getReceptionDoctorId());
            if (giftSwitch != null && BooleanUtils.isTrue(giftSwitch.getSwitchStatus()) && StringUtil.isNotBlank(giftSwitch.getButtonName())
                    && (CollectionUtil.isEmpty(giftSwitch.getNotAllowedDiagBusinessScene()) || !giftSwitch.getNotAllowedDiagBusinessScene().contains(businessScene))
                    && (DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus) || DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus))
                    && !DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                    && !DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)) {
                buttonList.add(DiagOrderListButtonEnum.PENNANT_CHINESE_NEW_YEAR.getCode());
            }
        }



        // 3.查看处方按钮/用药建议------------------------------------------------------------------------------------------
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(queryDiagListDTO.getBusinessIdentification()))) {
            Integer hasRx = AnalysisBusinessIdentification.getHasRxIndexNum(queryDiagListDTO.getBusinessIdentification());
            if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(hasRx)) {
                buttonList.add(DiagOrderListButtonEnum.SHOW_SUGGESTED.getCode());
            } else if (HasRxEnum.YES.getStatus().equals(hasRx)) {
                buttonList.add(DiagOrderListButtonEnum.SHOW_RX.getCode());
            }
        }



        // 4.进入问诊----------------------------------------------------------------------------------------------------
        // 待接诊、接诊、医生分配中
        if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
        ) {
            // 图文类的可以进入问诊 会诊单不可进入IM页
            if ((ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)) ||
                    Objects.equals(businessScene,649) || Objects.equals(businessScene,648)
                    || Objects.equals(businessScene, 680)
            ) {
                buttonList.add(DiagOrderListButtonEnum.ENTER_DIAG.getCode());
            }
        }

        // 5.评价--------------------------------------------------------------------------------------------------------
        // 已评价 展示评价详情
        if (AnalysisBusinessIdentification.getIsEvaluatedIndex(queryDiagListDTO.getBusinessIdentification())) {
            buttonList.add(DiagOrderListButtonEnum.EVALUATE_DETAIL.getCode());
        }
        // 未评价
        else {
            // 在问诊单完成状态下，除去家庭医生和专家团队 展示评价按钮
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagType)
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
            ) {
                buttonList.add(DiagOrderListButtonEnum.EVALUATE.getCode());
            }
        }

        // 7.构造复诊按钮
        buildReviewButton(businessScene, cancelStatus, diagStatus, orderStatus, queryDiagListDTO, diagType, buttonList, innerBusinessDataInfo, diagOrderListItemResult);

        // 8.待支付------------------------------------------------------------------------------------------------------
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
            buttonList.add(DiagOrderListButtonEnum.GO_PAY.getCode());
        }

        // TODO 9.查看发票按钮

        // 10.查看会诊报告按钮---------------------------------------------------------------------------------------------
        // 完成状态，且订单类型是专家会诊
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus())) {
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                Long gdiagId = jsonObject.getLong("gdiagId");
                ConsultationInfoDTO consultationDetail = null;
                try {
                    consultationDetail = nethpGdiagInfoRPC.getConsultationDetail(queryDiagListDTO.getDoctorPin(), gdiagId);
                } catch (Exception e) {
                    // 异常时不影响主流业务
                    logger.error("diagListBuildButtonAndJumpUrlFass#buildButtonList#nethpGdiagInfoRPC.getConsultationDetail -> has error", e);
                }
                if (consultationDetail != null && consultationDetail.getConclusionDiagnosis() != null) {
                    buttonList.add(DiagOrderListButtonEnum.SHOW_CONSULTATION.getCode());
                }
            }
        }

        // 11.脱敏按钮---------------------------------------------------------------------------------------------------
        // 完成状态 普通图文、极速问诊、京医速诊 主动评价5星
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
            try {
                // 查询该问诊单是否公开展示 获取评价分不为空 并且评价分是5星的
                SensitiveEvaLuaDTO sensitiveEvaLuaDTO = sensitiveDiagInfoExportRpc.queryDiagDetailByDiagId(queryDiagListDTO.getPlatformDiagId());
                if (sensitiveEvaLuaDTO != null) {
                    if (sensitiveEvaLuaDTO.getVisiable()) {
                        buttonList.add(DiagOrderListButtonEnum.DISVISIABLE.getCode());
                    } else {
                        buttonList.add(DiagOrderListButtonEnum.VISIABLE.getCode());
                    }
                }
            } catch (Throwable e) {
                // 异常时不影响主流业务
                logger.error("diagListBuildButtonAndJumpUrlFass#buildButtonList#sensitiveDiagInfoExportRpc.queryDiagDetailByDiagId -> has error", e);
            }
        }

        // 配置化按钮屏蔽
        buttonShieldHandle(queryDiagListDTO, buttonList,giftSwitch,requestParam);

        logger.info("diagListBuildButtonAndJumpUrlFass#buildButtonList -> diagId={}, buttonList={}", queryDiagListDTO.getPlatformDiagId(), JSONObject.toJSONString(buttonList));
    }

    /**
     * 计算预约加号的状态
     * 1 已经预约 等待医生接单 cancelStatus为0并且dbdiagnoseStatus为1
     * 2 预约成功 请及时就诊 cancelStatus为0并且dbdiagnoseStatus为2
     * 3 预约关闭 医生拒绝 cancelStatus为42并且cancelCode为12
     * 4 预约关闭 医生取消（停诊） cancelStatus为42并且cancelCode为13
     * 5 预约关闭 医生超时未结单 cancelStatus为42并且cancelCode为12并且cancelReasonCode为25
     * 6 预约已经取消 cancelStatus为42并且cancelCode为11
     * 7 就诊已经完成 cancelStatus为0并且dbdiagnoseStatus为11
     * @param queryDiagListDTO
     * @return AddNumDiagStatusEnum
     */
    private Integer convertAddNumDiagnoseStatus(QueryDiagListDTO queryDiagListDTO) {
        Integer cancelStatus = queryDiagListDTO.getCancelStatus();
        Integer diagnoseStatus = queryDiagListDTO.getDiagnoseStatus();
        Integer cancelCode = queryDiagListDTO.getCancelCode();
        Integer cancelReasonCode = queryDiagListDTO.getCancelReasonCode();
        // 非取消
        if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
            } else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.SUCCESS_END.getCode();
            }
        }
        // 取消
        else {
            if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
            } else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                    return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                } else {
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }
            } else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
            }
        }
        return  0;
    }

    /**
     * 按钮屏蔽服务
     */
    private void buttonShieldHandle(QueryDiagListDTO queryDiagListDTO, List<String> buttonList, GiftSwitch giftSwitch, DiagOrderListParam requestParam) {
        if (Objects.isNull(queryDiagListDTO) || CollectionUtil.isEmpty(buttonList)) {
            return;
        }
        // 获取DUCC配置，需要屏蔽的场景及屏蔽类型
        List<DiagListButtonShieldConfig> buttonShieldConfigs = listDuccConfigManager.getButtonShieldConfigs();
        if (!CollectionUtils.isEmpty(buttonShieldConfigs)) {
            // businessData和innerBusinessData转为object，使得jsonpath可以取businessData里面的字段
            String businessData = queryDiagListDTO.getBusinessData();
            String innerBusinessData = queryDiagListDTO.getInnerBusinessData();
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(queryDiagListDTO));
            if (StringUtil.isNotBlank(businessData)) {
                jsonObject.put("businessData",JsonUtil.parseObject(businessData));
            }
            if (StringUtil.isNotBlank(innerBusinessData)) {
                jsonObject.put("innerBusinessData",JsonUtil.parseObject(innerBusinessData));
            }
            if (requestParam != null) {
                jsonObject.put("requestParam",JsonUtil.parseObject(JsonUtil.toJSONString(requestParam)));
            }
            BusinessConfig diagInfoJson = new JsonObjectConfig(JsonUtil.toJSONString(jsonObject));
            for (DiagListButtonShieldConfig config : buttonShieldConfigs) {
                if (StringUtil.isBlank(config.getShieldKeyPath()) || CollectionUtil.isEmpty(config.getShieldIndicators()) || CollectionUtil.isEmpty(config.getShieldButtons())) {
                    continue;
                }
                // 获取问诊单屏蔽指标，如果获取不到该指标则不进行屏蔽
                String shieldIndicator = diagInfoJson.getString(config.getShieldKeyPath());
                if (config.getShieldIndicators().contains(shieldIndicator)) {
                    logger.info("diagListBuildButtonAndJumpUrlFass#buttonShieldHandle -> ShieldButtons={}", JsonUtil.toJSONString(config.getShieldButtons()));
                    buttonList.removeAll(config.getShieldButtons());
                }
            }
        }
        if (giftSwitch != null && giftSwitch.getButtonLimitNum() != null){
            List<String> list = Arrays.asList("delete","evaluateDetail","viewInvoice","visiable","disvisiable");
            List<String> tempList = JsonUtil.parseArray(JsonUtil.toJSONString(buttonList), String.class);
            tempList.removeAll(list);
            if (tempList.size() > giftSwitch.getButtonLimitNum()){
                buttonList.remove(DiagOrderListButtonEnum.PENNANT_CHINESE_NEW_YEAR.getCode());
            }
        }
    }
    /**
     * 构建跳转链接
     */
    private void buildJumpUrlList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO,List<PatientImPageSwitch> patientImPageSwitchList) {
        String jumpUrlConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_JUMP_URL, "");
        if (StringUtil.isBlank(jumpUrlConfigStr)) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buildJumpUrlList -> jumpUrlConfigStr is null");
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!diag_list_jump_url为空");
            return;
        }
        JSONObject jumpUrlConfigJson = JsonUtil.parseObject(jumpUrlConfigStr);
        if (Objects.isNull(jumpUrlConfigJson)) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buildJumpUrlList -> jumpUrlConfigJson is null");
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!diag_list_jump_url解析失败");
            return;
        }
        JSONObject paramJsonObj = new JSONObject();
        paramJsonObj.put("queryDiagListDTO", queryDiagListDTO);
        paramJsonObj.put("diagOrderListItemResult", diagOrderListItemResult);
        paramJsonObj.put("businessData", JsonUtil.parseObject(queryDiagListDTO.getBusinessData()));
        paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData()));
        Map<String, String> urlMap = new HashMap<>();
        // 1.去评价、评价详情----------------------------------------------------------------------------------------------
        // 卫材
        if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
            urlMap.put(DiagListJumpUrlEnum.EVALUATE_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DOCTOR_EVALUATE_URL.getKey()), paramJsonObj.toJSONString()));
            urlMap.put(DiagListJumpUrlEnum.EVALUATE_DETAIL_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DOCTOR_EVALUATE_DETAIL_URL.getKey()), paramJsonObj.toJSONString()));
        }
        // 非卫材
        else {
            urlMap.put(DiagListJumpUrlEnum.EVALUATE_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.EVALUATE_URL.getKey()),paramJsonObj.toJSONString()));
            urlMap.put(DiagListJumpUrlEnum.EVALUATE_DETAIL_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.EVALUATE_DETAIL_URL.getKey()), paramJsonObj.toJSONString()));
        }

        // 2.查看用药----------------------------------------------------------------------------------------------------
        urlMap.put(DiagListJumpUrlEnum.VIEW_MEDICATION_URL.getCode(),
                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.VIEW_MEDICATION_URL.getKey()), paramJsonObj.toJSONString()));

        // 3.查看报告----------------------------------------------------------------------------------------------------
        urlMap.put(DiagListJumpUrlEnum.VIEW_REPORT_URL.getCode(),
                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.VIEW_REPORT_URL.getKey()), paramJsonObj.toJSONString()));

        // 4.重新提问----------------------------------------------------------------------------------------------------
        if (com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum.FINANCIAL_MEMBER.getId().equals(diagOrderListItemResult.getSource())) {
            urlMap.put(DiagListJumpUrlEnum.ASK_AGAIN_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FINANCIAL_MEMBER_ASK_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
        } else if (Objects.nonNull(queryDiagListDTO.getDiagType()) && Objects.equals(queryDiagListDTO.getDiagType(),40025)){
            urlMap.put(DiagListJumpUrlEnum.ASK_AGAIN_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ASK_AGAIN_URL_YBDW.getKey()), paramJsonObj.toJSONString()));
        } else {
            urlMap.put(DiagListJumpUrlEnum.ASK_AGAIN_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ASK_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
        }

        // 5.去支付------------------------------------------------------------------------------------------------------
        String toPayBackUrl = "undefined";
        if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
            toPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.IMAGE_TEXT_EXPERT_CONSULTATION_TO_PAY_BACK_URL.getKey()), paramJsonObj.toJSONString());
        } else if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.GATE.getId().equals(diagOrderListItemResult.getDiagType()) || Objects.equals(40039,diagOrderListItemResult.getDiagType())) {
            Long sonDiagId = getSonDiagId(queryDiagListDTO);
            if (Objects.nonNull(sonDiagId)) {
                paramJsonObj.put("GATE_SonDiagId", sonDiagId);
                //parentDiagType  20003 是极速视频 10010是京医速诊
                if (Objects.equals(20003,getParentDiagType(queryDiagListDTO))) {
                    toPayBackUrl = "https://im.healthjd.com/im/waitVideo?diagId="+sonDiagId;
                } else {
                    toPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.CARE_TO_PAY_BACK_URL.getKey()), paramJsonObj.toJSONString());
                }

            }
        } else if (Integer.valueOf(675).equals(diagOrderListItemResult.getBusinessScene())) {
            toPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(
                    jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.QUICKVIDEO_TOPAYBACKURL.getKey()),
                    paramJsonObj.toJSONString()
            );
        }
        urlMap.put(DiagListJumpUrlEnum.TO_PAY_BACK_URL.getCode(), toPayBackUrl);
        if (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene())
                && DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus())
        ) {
            String privateDoctorToPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.PRIVATE_DOCTOR_TO_PAY_BACK_URL.getKey()), paramJsonObj.toJSONString());
            urlMap.put(DiagListJumpUrlEnum.TO_PAY_MINI_BACK_URL.getCode(), privateDoctorToPayBackUrl);
        } else {
            urlMap.put(DiagListJumpUrlEnum.TO_PAY_MINI_BACK_URL.getCode(), toPayBackUrl);
        }


        // 5. 送锦旗-----------------------------------------------------------------------------------------------------
        String pennantUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.PENNANT_CHINESE_NEW_YEAR_URL.getKey()), paramJsonObj.toJSONString());
        urlMap.put(DiagListJumpUrlEnum.PENNANT_CHINESE_NEW_YEAR_URL.getCode(), pennantUrl);


        // 6.复诊--------------------------------------------------------------------------------------------------------
        if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
            urlMap.put(DiagListJumpUrlEnum.REVIEW_DIAG_TYPE_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_DIAG_TYPE_URL.getKey()), paramJsonObj.toJSONString()));
        }
        if (ServiceTypeEnum.SUPPLEMENT.getId().equals(diagOrderListItemResult.getServiceType())) {
            if(Objects.equals(queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene(),650)){
                urlMap.put(DiagListJumpUrlEnum.REVIEW_DOCTOR_HOME_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_QIAN_REN_URL.getKey()), paramJsonObj.toJSONString()));
            }else{
                urlMap.put(DiagListJumpUrlEnum.REVIEW_SERVICE_TYPE_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_SERVICE_TYPE_URL.getKey()), paramJsonObj.toJSONString()));

                //预约加号-复诊的
                urlMap.put(DiagListJumpUrlEnum.REVIEW_DOCTOR_HOME_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_DOCTOR_HOME_URL.getKey()), paramJsonObj.toJSONString()));

                //预约加号-订单详情的
                urlMap.put(DiagListJumpUrlEnum.NORMAL_ORDER_DETAIL_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NORMAL_ORDER_DETAIL_URL.getKey()), paramJsonObj.toJSONString()));

                //预约加号（卫材订单详情的）
                urlMap.put(DiagListJumpUrlEnum.WEICAI_ORDER_DETAIL_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.WEICAI_ORDER_DETAIL_URL.getKey()), paramJsonObj.toJSONString()));
            }
        }

        // 7.随访（再次加入、进入服务、服务反馈）-----------------------------------------------------------------------------
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())) {
            Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            // 已取消
            if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                    || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
            ) {
                urlMap.put(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
            }
            // 未取消
            else {
                // 待支付
                if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
                    urlMap.put(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode(),
                            ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
                }
                // 进行中
                if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
                        || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                ) {
                    urlMap.put(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode(),
                            ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ENTER_SERVICE_URL.getKey()), paramJsonObj.toJSONString()));
                }
                // 已完成
                else if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
                    // 手动终止
                    if (DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(queryDiagListDTO.getDiagnoseEndCode())) {
                        urlMap.put(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
                        urlMap.put(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ENTER_SERVICE_URL.getKey()), paramJsonObj.toJSONString()));
                    }
                    // 到期结束
                    else {
                        urlMap.put(DiagListJumpUrlEnum.FEED_BACK_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FEED_BACK_URL.getKey()), paramJsonObj.toJSONString()));
                        urlMap.put(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()), paramJsonObj.toJSONString()));
                        urlMap.put(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ENTER_SERVICE_URL.getKey()), paramJsonObj.toJSONString()));
                    }
                }
            }
        }

        // 8.获取支付完成后跳转页面-----------------------------------------------------------------------------------------
        if ((ListConstants.TRIAGESCHEDULE_2.equals(diagOrderListItemResult.getTriageSchedule()) && !DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus()))
                || (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene()) && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus()))
        ) {
            Integer businessStatus = queryDiagListDTO.getBusinessStatus();
            if (businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)) {
                //患者信息需要补全
                String afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.AFTER_PAY_URL.getKey()), paramJsonObj.toJSONString());
                if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType()) && jumpUrlConfigJson.containsKey("image_text_buchongxinxi_afterPayUrl")){
                    afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString("image_text_buchongxinxi_afterPayUrl"), paramJsonObj.toJSONString());
                }
                if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType()) && !PayStatusEnum.PAID.getPayStatus().equals(queryDiagListDTO.getPayStatus())){
                    afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString("review"), paramJsonObj.toJSONString());
                }
                // 患者信息需要补全
                urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),afterPayUrl);
            } else {
                // 卫材
                if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                    // 卫材非复诊续方 https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=xxxxxx
                    if (!BusinessSceneEnum.WEICAI_FZXF_OLD.getType().equals(diagOrderListItemResult.getBusinessScene())
                            && !BusinessSceneEnum.WEICAI_FZXF_NEW.getType().equals(diagOrderListItemResult.getBusinessScene())
                    ) {
                        urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.WC_AFTER_PAY_URL.getKey()), paramJsonObj.toJSONString())
                        );
                    } else {
                        urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FZ_AFTER_PAY_URL.getKey()), paramJsonObj.toJSONString()));
                    }
                } else {
                    Integer businessScene = queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene();
                    if(Objects.equals(businessScene,648)){
                        urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                "https://im.healthjd.com/im/?diagId="+queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId()
                        );
                    } else if(Objects.equals(businessScene,649)){
                        Long receptionDoctorId = queryDiagListDTO.getReceptionDoctorId();
                        if(Objects.isNull(receptionDoctorId)){
                            urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                    "https://m.healthjd.com/s/quickinquirybeforeaccept?diagId="+queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId()
                            );
                        }else{
                            urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                    "https://im.healthjd.com/im/?diagId="+queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId()
                            );
                        }
                    }else {
                        urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NO_WC_FZ_AFTER_PAY_URL.getKey()), paramJsonObj.toJSONString()));
                    }
                }
            }
        }

        // 特出处理一下团队有multipleTeams==1的跳转链接
        Integer businessScene = queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene();
        if(Objects.equals(businessScene,14)){
            // 待接诊
            boolean waitReply = Objects.equals(PayStatusEnum.PAID.getPayStatus(), diagOrderListItemResult.getPayStatus())
                    && (Objects.equals(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus(), diagOrderListItemResult.getDiagnoseStatus())
                    || Objects.equals(DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus(), diagOrderListItemResult.getDiagnoseStatus()))
                    && Objects.equals(CancelStatusEnum.DEFAULT.getCancelStatus(), diagOrderListItemResult.getCancelStatus());
            if (waitReply) {
                // 专家团队支付完成后跳待接诊页，待接诊页链接特殊处理
                // https://m.healthjd.com/quickinquirybeforeaccept?diagId=xxx&orderId=xxx&sourceId=1
                boolean jumpToSpecialWaitReplyPage = false;
                if (StringUtil.isNotBlank(queryDiagListDTO.getBusinessData())) {
                    JSONObject businessDataJson = JSONObject.parseObject(queryDiagListDTO.getBusinessData());
                    if (businessDataJson.containsKey("orderTags")) {
                        JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
                        if (Objects.equals(orderTagsJson.get("multipleTeams"), "1")) {
                            // 是需要医生分派的问诊单，返回特殊的待接诊页链接
                            jumpToSpecialWaitReplyPage = true;
                        }
                    }
                }
                logger.info("diagListBuildButtonAndJumpUrlFass->buildJumpUrlList->diagId:{},TriageSchedule:{}, OrderStatus:{}, BusinessScene:{}, OrderStatus:{}, BusinessStatus:{}, TenantType:{}, ReceptionDoctorId:{}, jumpToSpecialWaitReplyPage:{}"
                        , diagOrderListItemResult.getDiagId()
                        , diagOrderListItemResult.getTriageSchedule()
                        , diagOrderListItemResult.getOrderStatus()
                        , diagOrderListItemResult.getBusinessScene()
                        , diagOrderListItemResult.getOrderStatus()
                        , queryDiagListDTO.getBusinessStatus()
                        , diagOrderListItemResult.getTenantType()
                        , queryDiagListDTO.getReceptionDoctorId(), jumpToSpecialWaitReplyPage);
                if (jumpToSpecialWaitReplyPage) {
                    urlMap.put(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode(),
                            "https://m.healthjd.com/s/quickinquirybeforeaccept?testTeam=testTeamList&diagId=" + queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId() + "&orderId=" + queryDiagListDTO.getOrderId() + "&sourceId=" + queryDiagListDTO.getSubsystemDiagSource());
                }
            }
        }

        // 9.triageScheduleUrl------------------------------------------------------------------------------------------
        String businessSceneStr = diagOrderListItemResult.getBusinessScene() != null ? String.valueOf(diagOrderListItemResult.getBusinessScene()) : "";
        if (ListConstants.TRIAGESCHEDULE_1.equals(diagOrderListItemResult.getTriageSchedule())
                && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(diagOrderListItemResult.getOrderStatus())
        ) {
            boolean flag = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_JUMP_URL_CONFIG, businessSceneStr);
            if (flag) {
                urlMap.put(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getCode(),
                        ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DRUG_TRIAGE_SCHEDULE_URL.getKey()), paramJsonObj.toJSONString()));
            } else {
                if (diagOrderListItemResult.getBusinessScene().equals(BusinessSceneEnum.NIGHT_FAST_DIAG.getType())) {
                    urlMap.put(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getCode(),
                            ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NIGHT_FAST_DIAG_TRIAGE_SCHEDULE_URL.getKey()), paramJsonObj.toJSONString()));
                } else {
                    urlMap.put(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getCode(),
                            ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.QUICK_TRIAGE_SCHEDULE_URL.getKey()), paramJsonObj.toJSONString()));
                }
            }
        }

        // 10.answerDetailUrl-------------------------------------------------------------------------------------------
        if (Objects.nonNull(queryDiagListDTO.getDiagType()) && Objects.equals(queryDiagListDTO.getDiagType(), 40025)){
            urlMap.put(DiagListJumpUrlEnum.ANSWER_DETAIL_URL.getCode(),
                    ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ANSWER_DETAIL_URL.getKey()), paramJsonObj.toJSONString()));
        }
        // 11.cancelRetationUrl 取消挽留页链接----------------------------------------------------------------------------
        urlMap.put(DiagListJumpUrlEnum.CANCEL_RETENTION_URL.getCode(),
                ContentReplaceUtil.getReplaceCompletedContent(jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.CANCEL_RETENTION_URL.getKey()), paramJsonObj.toJSONString()));

        logger.info("diagListBuildButtonAndJumpUrlFass#buildJumpUrlList -> diagId={}, urlMap={}", queryDiagListDTO.getPlatformDiagId(), JsonUtil.toJSONString(urlMap));
        try{
            // 获取配置的需要替换域名的场景值
//            List<Integer> duccMxJumpUrlReplace= duccUtil.getListConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.MX_JUMP_URL_REPLACE, Integer.class);
//            InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
//            if(duccMxJumpUrlReplace.contains(innerBusinessData.getBusinessScene())){
//                Set<String> keys = urlMap.keySet();
//                List<String> urlStringList = new ArrayList<>();
//                for (String key : keys) {
//                    String oldUrl = urlMap.get(key);
//                    // 获取需要替换的页面url
//                    urlStringList.add(oldUrl);
//                }
//                // 更换镁信链接
//                Map<String,String> stringMap = virtualUserCommomExportRpc.urlChangeDomain(queryDiagListDTO.getUserPin(), urlStringList);
//                for (String key : keys) {
//                    String oldUrl = urlMap.get(key);
//                    String newUrl = stringMap.get(oldUrl);
//                    if(StringUtil.isNotBlank(newUrl)){
//                        urlMap.put(key,newUrl);
//                    }
//                    // 免登的im需要改成新的特殊路径
//                    if(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode().equals(key) && !oldUrl.equals(newUrl)){
//                        urlMap.put(key,"https://outim.healthjd.com/chat/inquiry?diagId="+queryDiagListDTO.getPlatformDiagId());
//                    }
//                }
//                // 屏蔽三个点的按钮
//            }
            Set<String> keys = urlMap.keySet();
            List<String> urlStringList = new ArrayList<>();
            for (String key : keys) {
                String oldUrl = urlMap.get(key);
                // 获取需要替换的页面url
                urlStringList.add(oldUrl);
            }
            // 更换镁信链接
            Map<String,String> stringMap = virtualUserCommomExportRpc.urlChangeDomain(queryDiagListDTO.getUserPin(), urlStringList);
            for (String key : keys) {
                String oldUrl = urlMap.get(key);
                String newUrl = stringMap.get(oldUrl);
                if(StringUtil.isNotBlank(newUrl)){
                    urlMap.put(key,newUrl);
                }
                // 免登的im需要改成新的特殊路径
                if(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode().equals(key) && !oldUrl.equals(newUrl)){
                    urlMap.put(key,"https://outim.healthjd.com/chat/inquiry?diagId="+queryDiagListDTO.getPlatformDiagId());
                }
            }
            logger.info("diagListBuildButtonAndJumpUrlFass#buildJumpUrlList -> diagId={},mxUrlMap={}", queryDiagListDTO.getPlatformDiagId(), JsonUtil.toJSONString(urlMap));
        } catch (Throwable e) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buildJumpUrlList is error", e);
        }

        // 构建查询新IM跳转链接的入参
        PatientImPageSwitch patientImPageSwitch = new PatientImPageSwitch();
        patientImPageSwitch.setDiagId(diagOrderListItemResult.getDiagId());
        patientImPageSwitch.setBusinessScene(diagOrderListItemResult.getBusinessScene());
        patientImPageSwitch.setUrlMap(urlMap);
        patientImPageSwitchList.add(patientImPageSwitch);
        diagOrderListItemResult.getExtendInfo().putAll(urlMap);
    }

    private Integer getParentDiagType(QueryDiagListDTO queryDiagListDTO) {
        try {
            if (StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                if (jsonObject != null && jsonObject.containsKey("parentDiagType")) {
                    return (Integer) jsonObject.get("parentDiagType");
                }
            }
        } catch (Exception e) {
            logger.error("diagListBuildButtonAndJumpUrlFass#getParentDiagType is error", e);
        }
        return null;
    }

    private Future getEnterDiagSwitchJsf(List<PatientImPageSwitch> patientImPageSwitchList) {
        Future<Object> future = threadPoolTaskExecutor.submit(new Callable<Object>() {
            @Override
            public Object call() throws Exception {
                long startTime = System.currentTimeMillis();
                logger.info("OrderDetailDiagDetailScript->queryNewImJumpUrl->getEnterDiagSwitchJsf,startTime={},param:{}", startTime,JSONObject.toJSONString(patientImPageSwitchList));
                Object object = patientImPageExportRpc.getEnterDiagSwitchJsf(patientImPageSwitchList);
                long endTime = System.currentTimeMillis();
                logger.info("OrderDetailDiagDetailScript->queryNewImJumpUrl->getEnterDiagSwitchJsf,endTime={},count={},result:{}", endTime,endTime-startTime,JSONObject.toJSONString(object));
                return object;
            }
        });
        return future;
    }

    private Long getSonDiagId(QueryDiagListDTO queryDiagListDTO) {
        Long sonDiagId = null;
        try {
            if (StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                String skuInfos = jsonObject.getString("skuInfos");
                if (StringUtil.isNotEmpty(skuInfos)){
                    List<JSONObject> jsonObjects = JsonUtil.parseArray(skuInfos, JSONObject.class);
                    for (JSONObject object : jsonObjects) {
                        sonDiagId = object.getLong("diagId");
                        if (sonDiagId != null){
                            break;
                        }
                    }
                    for (JSONObject object : jsonObjects) {
                        if (object.containsKey("consultation") && "1".equals(object.getString("consultation"))) {
                            sonDiagId = object.getLong("diagId");
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("diagListBuildButtonAndJumpUrlFass#getSonDiagId is error", e);
        }
        return sonDiagId;
    }

    /**
     *
     * @param diagOrderListItemResult
     * @param queryDiagListDTO
     * @param requestParam
     */
    private void buildButton(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO,DiagOrderListParam requestParam) {
        //问诊单列表-跳转链接配置
        String jumpUrlConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_JUMP_URL, "");
        if (StringUtil.isBlank(jumpUrlConfigStr)) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buildButton -> jumpUrlConfigStr is null");
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!diag_list_jump_url为空");
            return;
        }
        JSONObject jumpUrlConfigJson = JsonUtil.parseObject(jumpUrlConfigStr);
        if (Objects.isNull(jumpUrlConfigJson)) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buildButton -> jumpUrlConfigJson is null");
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!diag_list_jump_url解析失败");
            return;
        }

        //准备问诊单数据，为后续替换跳转链接上的参数准备
        JSONObject paramJsonObj = new JSONObject();
        paramJsonObj.put("queryDiagListDTO", queryDiagListDTO);
        paramJsonObj.put("diagOrderListItemResult", diagOrderListItemResult);
        paramJsonObj.put("businessData", JsonUtil.parseObject(queryDiagListDTO.getBusinessData()));
        paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData()));


        //问诊单列表-按钮基础配置
        List<ButtonBaseConfig> buttonBaseConfigList = buttonBaseConfigList(requestParam);
        if(CollectionUtil.isNotEmpty(buttonBaseConfigList)){
            //异步构建每个单的按钮
            buildButtonAsync(buttonBaseConfigList,diagOrderListItemResult,queryDiagListDTO,jumpUrlConfigJson,paramJsonObj,requestParam);
        }
    }

    /**
     * 问诊单列表-按钮基础配置
     * @param requestParam
     * @return
     */
    private List<ButtonBaseConfig> buttonBaseConfigList(DiagOrderListParam requestParam){
        List<ButtonBaseConfig> buttonBaseConfigList = new ArrayList<>();
        /**
         * ducckey 的规则是 diag_list_button_base_config_租户_页面来源
         * 目前线上入参只有页面来源（pageSource），没有租户。
         * 公域的pageSource是预先指定的值，私域的是把租户作为值通过pageSource传过来的
         * 所以公域的租户默认设为JD8888，私域的租户就是pageSource里的值
         */

        //问诊单列表-按钮基础配置
        String pageSource = "default";
        if(StringUtil.isNotBlank(requestParam.getPageSource())){
            pageSource = requestParam.getPageSource();
        }

        String duccKey = ListDuccConstants.DIAG_LIST_BUTTON_BASE_CONFIG;
        boolean privatePageSource = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_BUTTON_PRIVATE_TENANT_TYPE, pageSource);
        if(privatePageSource){
            String tenantType = requestParam.getTenantType();
            if(StringUtil.isBlank(tenantType)){
                tenantType = pageSource;
            }
            duccKey = duccKey+tenantType+"_"+pageSource;
        }else {
            String tenantType = "JD8888";
            if(StringUtil.isNotBlank(requestParam.getTenantType())){
                tenantType = requestParam.getTenantType();
            }
            duccKey = duccKey+tenantType+"_"+pageSource;
        }

        String diagListButtonBaseConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "");
        if (StringUtil.isBlank(diagListButtonBaseConfig)) {
            logger.error("diagListBuildButtonAndJumpUrlFass#buttonBaseConfigList -> diagListButtonBeanConfig is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.DIAG_LIST_BUTTON_BEAN_CONFIG_ERROR, String.format("diagListBuildButtonAndJumpUrlFass buildButton diag_list_button_bean_config is null ，logId:%s", MDC.get(SystemConstant.RX_LOGID)));
            return buttonBaseConfigList;
        }
        buttonBaseConfigList = JsonUtil.parseObject(diagListButtonBaseConfig, new TypeReference<List<ButtonBaseConfig>>() {});
        logger.info("diagListBuildButtonAndJumpUrlFass buttonBaseConfigList pageSource={},buttonBaseConfigList={}",pageSource,JsonUtil.toJSONString(buttonBaseConfigList));
        return buttonBaseConfigList;
    }

    /**
     *
     * @param buttonBaseConfigList
     * @param diagOrderListItemResult
     * @param queryDiagListDTO
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param requestParam
     */

    private void buildButtonAsync(List<ButtonBaseConfig> buttonBaseConfigList,DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO,JSONObject jumpUrlConfigJson,JSONObject paramJsonObj,DiagOrderListParam requestParam){
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for(ButtonBaseConfig buttonBaseConfig : buttonBaseConfigList){
            BuildButtonParam buildButtonParam = new BuildButtonParam();
            buildButtonParam.setDiagOrderListItemResult(diagOrderListItemResult);
            buildButtonParam.setRequestParam(requestParam);
            buildButtonParam.setJumpUrlConfigJson(jumpUrlConfigJson);
            buildButtonParam.setParamJsonObj(paramJsonObj);
            buildButtonParam.setButtonBaseConfig(buttonBaseConfig);
            Future<Boolean> booleanFuture = diagListButtonAsyncService.buildButtonAsync(buildButtonParam,queryDiagListDTO,logId,traceId);
            futures.add(booleanFuture);
        }

        //超时时间
        Integer diagListBuildButtonTimeOut = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_BUILD_BUTTON_ASYNC_TIME_OUT, 200);
        //阻塞主线程，等到其他线程返回结果才取消阻塞  超时时间设置为1秒
        for (Future<Boolean> future : futures) {
            try {
                future.get(diagListBuildButtonTimeOut, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                logger.error("diagListBuildButtonAndJumpUrl buildButtonAsync error",e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DIAG_LIST_BUILD_BUTTON_ASYNC_ERROR, String.format("问诊单列表异步构建按钮异常, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            }
        }

        //对按钮排序
        diagOrderListItemResult.getDiagListButton().sort(Comparator.comparing(DiagListButtonDTO::getSort));
    }

    /**
     * 构造复诊按钮
     * @param businessScene
     * @param cancelStatus
     * @param diagStatus
     * @param orderStatus
     * @param queryDiagListDTO
     * @param diagType
     * @param buttonList
     * @param innerBusinessDataInfo
     * @param diagOrderListItemResult
     */
    private void buildReviewButton(Integer businessScene, Integer cancelStatus, Integer diagStatus, String orderStatus, QueryDiagListDTO queryDiagListDTO, Integer diagType, List<String> buttonList, InnerBusinessData innerBusinessDataInfo, DiagOrderListItemResult diagOrderListItemResult) {
        // 6.复诊按钮----------------------------------------------------------------------------------------------------
        // 复诊续方三方单不返回复诊按钮
        // 进入终态(完成、取消、已退款)的问诊单，且venderId不是安定、河南中医院、南开、卫材，且问诊类型不是家庭医生、专家团队
        // 1.非定向单,如果接诊过显示复诊,如果没有接诊,显示重新提问；一病多问,完成显示重新提问；
        // 2.定向单存在sid或gid显示复诊
        // 3.不是商品三期推荐scene
        // 4.便捷复诊-已取消,并且不是诊中,完成屏蔽复诊按钮
        boolean fuZhenXuFangSanFangDiag = isFuZhenXuFangSanFangDiag(queryDiagListDTO.getBusinessData());
        if (fuZhenXuFangSanFangDiag) {
            // 复诊续方三方单不返回复诊按钮
            return;
        }
        boolean reviewButtonShieldFlag = FrontConstant.RECOMMENDED_SCENE.contains(businessScene + "")
                || (
                duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST, businessScene + "")
                        &&
                        (
                                CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                                        ||
                                        CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                        )
                        &&
                        !(
                                DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagStatus)
                                        ||
                                        DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagStatus)
                        )
        );
        if ((DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus))
        ) {
            if (!VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.WEICAI.getTenantType().equals(queryDiagListDTO.getTenantType())
            ) {
                if (!DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                        && !DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)
                ) {
                    // 非定向单
                    if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                        // 一病多问（40025）完成显示重新提问
                        if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)){
                            buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                        }
                        // 非一病多问（40025）
                        else {
                            // 如果接诊过，且医生未注销，显示复诊
                            if (queryDiagListDTO.getReceptionDoctorId() != null) {
                                if (innerBusinessDataInfo != null && (StringUtil.isNotEmpty(innerBusinessDataInfo.getSid()) || StringUtil.isNotEmpty(innerBusinessDataInfo.getGid()))) {
                                    if (!ListConstants.DIAG_LIST_DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
                                        if (!reviewButtonShieldFlag) {
                                            buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                                        }
                                    }
                                }
                            }
                            // 如果没有接诊，且业务场景值非家医，显示重新提问
                            else {
                                if (innerBusinessDataInfo != null && innerBusinessDataInfo.getBusinessScene() != null) {
                                    if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_FAMILY_DOCTOR_BUSINESS_SCENE, innerBusinessDataInfo.getBusinessScene() + "")) {
                                        buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                                    }
                                } else {
                                    buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                                }
                            }
                        }
                    }
                    // 定向单
                    else {
                        if (innerBusinessDataInfo != null && (StringUtil.isNotEmpty(innerBusinessDataInfo.getSid()) || StringUtil.isNotEmpty(innerBusinessDataInfo.getGid()))) {
                            // 医生未注销 展示复诊
                            if (!DiagOrderConstants.DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
                                if (!reviewButtonShieldFlag) {
                                    buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isFuZhenXuFangSanFangDiag(String businessData) {
        if (StringUtil.isBlank(businessData)) {
            return false;
        }
        JSONObject businessDataJson = JsonUtil.parseObject(businessData);
        JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
        if (Objects.isNull(orderTagsJson)) {
            return false;
        }
        String shieldDoctorHomePage = orderTagsJson.getString("shieldDoctorHomePage");
        // shieldDoctorHomePage == "1" 代表是复诊续方三方问诊单
        return Objects.equals("1", shieldDoctorHomePage);
    }

}
