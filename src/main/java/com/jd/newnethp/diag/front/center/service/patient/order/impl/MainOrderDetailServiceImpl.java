package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.FamilyServiceCardInnerData;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PictureInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PriceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.JumpLinkReplacementService;
import com.jd.newnethp.diag.front.center.service.patient.order.MainOrderDetailService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.PicInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.pop.nethp.auditrx.export.enums.RxTypeEnum;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.patient.client.util.DateUtils;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 主站订单详情接口
 * MainOrderDetailServiceImpl
 *
 * @author lijile1
 * @date 2019-04-09 16:11
 */
@Slf4j
@Service
public class MainOrderDetailServiceImpl implements MainOrderDetailService {

    /**
     * 标准传统的订单详情页的跳转类型
     */
    private final static Integer STANDARD_ORDER_DETAIL_PAGE = 1;
    /**
     * 家庭服务卡特殊订单详情页的跳转类型
     */
    private final static Integer FAMILY_CARD_ORDER_DETAIL_PAGE = 2;

    @Autowired
    private RxCenterDoctorExportService rxExportService;
    @Autowired(required = false)
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;
    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Resource
    private OrderDetailAsyncService orderDetailAsyncService;
    @Autowired
    private VegaService vegaService;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Autowired
    private GrayscaleService grayscaleService;


    @Override
    public Integer queryOrderJumpType(Long orderId, String userPin) {
        log.info("MainOrderServiceImpl-->queryOrderJumpType,userPin={},orderId={}", userPin, orderId);

        DiagInfoDTO info = diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(orderId, userPin);
        log.info("MainOrderServiceImpl-->queryOrderJumpType,info={}", JsonUtil.toJSONString(info));
        if(null == info){
            throw new BusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        //根据特殊租户跳转页面判断逻辑，ducc为{租户类型：跳转类型}键值对配置
        String tenantJumpTypeConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.ORDER_JUMP_TYPE_CONFIG,"");
        Map<String, Integer> tenantJumpTypeMap = new HashMap<>();
        try {
            tenantJumpTypeMap = JsonUtil.parseObject(tenantJumpTypeConfig, Map.class);
        } catch (Exception e) {
            log.error("MainOrderServiceImpl-->queryOrderJumpType,parseMap error={}", e.getMessage());
        }
        //匹配规则：租户_类型_场景
        if (info.getInnerBusinessDataInfo() != null){
            String formatScene = String.format("%s_%s_%s", info.getTenantType(), info.getDiagType(),info.getInnerBusinessDataInfo().getBusinessScene());
            if(tenantJumpTypeMap.containsKey(formatScene)){
                return tenantJumpTypeMap.get(formatScene);
            }
        }
        //匹配规则：租户_类型
        String format = String.format("%s_%s", info.getTenantType(), info.getDiagType());
        if(tenantJumpTypeMap.containsKey(format)){
            return tenantJumpTypeMap.get(format);
        }
        //匹配规则：租户
        String tenantType = info.getTenantType();
        if(tenantJumpTypeMap.containsKey(tenantType)){
            return tenantJumpTypeMap.get(tenantType);
        }
        Boolean familyCardPage = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DiagOrderConstants.ORDER_DETAIL_JUMP_ON_TWO_PAGE_DIAG_TYPE, info.getDiagType().toString());
        log.info("MainOrderServiceImpl-->queryOrderJumpType,familyCardPage={}", familyCardPage);
        if(familyCardPage){
            return FAMILY_CARD_ORDER_DETAIL_PAGE;
        } else {
            return STANDARD_ORDER_DETAIL_PAGE;
        }
    }

    @Override
    public MainOrderDetailDTO queryPrimarySiteOrderDetailV2(OrderDetailParam orderDetailParam) {
        Long orderId = orderDetailParam.getOrderId();
        String userPin = orderDetailParam.getUserPin();
        log.info("MainOrderServiceImpl->queryPrimarySiteOrderDetail->orderId:{},userPin:{}", orderId, userPin);
        try {
            DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
            if (diagDetailDTO == null || diagDetailDTO.getDiagInfoDTO() == null || diagDetailDTO.getDiagExtendsInfoDTO() == null) {
                return null;
            }
            //默认强校验pin,订单暂时没有提供 orderId和pin 的强校验接口
            if(!diagDetailDTO.getDiagInfoDTO().getUserPin().equals(userPin)){
                log.error("queryPrimarySiteOrderDetail,orderId:{}与登录pin:{}不匹配.",orderId,userPin);
                return null;
            }
            Integer businessScene = diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene();
            OrderDetailContextDTO orderDetailContextDTO = new OrderDetailContextDTO();
            orderDetailContextDTO.setOrderDetailParam(orderDetailParam);
            // 问诊单信息
            NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
            BeanUtil.copyProperties(diagDetailDTO.getDiagInfoDTO(), nethpDiagInfo);
            orderDetailContextDTO.setNethpDiagInfo(nethpDiagInfo);
            // 问诊单扩展信息
            NethpDiagExtendsInfo nethpDiagExtendsInfo = new NethpDiagExtendsInfo();
            BeanUtil.copyProperties(diagDetailDTO.getDiagExtendsInfoDTO(), nethpDiagExtendsInfo);            // 问诊单扩展信息
            orderDetailContextDTO.setNethpDiagExtendsInfo(nethpDiagExtendsInfo);
            //返回实体
            MainOrderDetailDTO result = new MainOrderDetailDTO();
            BeanUtil.copyProperties(nethpDiagInfo, result);
            orderDetailContextDTO.setResult(result);

            OrderDetailModuleDTO orderDetailModuleDTO = initModule(orderDetailParam);
            if(CollectionUtils.isEmpty(orderDetailModuleDTO.getOrderDetailModuleList())){
                log.warn("订单详情模块配置信息有误!orderDetailModuleDTO val={}",JSON.toJSONString(orderDetailModuleDTO));
                return null;
            }
            orderDetailContextDTO.setOrderDetailModuleDTO(orderDetailModuleDTO);
            orderDetailContextDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
            orderDetailContextDTO.setTraceId(MDC.get(SystemConstant.NHP_TRACE_LOGID));

            List<String> moduleList = orderDetailModuleDTO.getOrderDetailModuleList();
            log.info("MainOrderDetailServiceImpl->queryPrimarySiteOrderDetail->moduleList={}", JSON.toJSONString(moduleList));
            Collection<Future<Boolean>> futures = new ArrayList<>();
            for (String module : moduleList) {
                Future<Boolean> moduleQueryFuture = orderDetailAsyncService.queryOrderDetailScheduling(module,orderDetailContextDTO);
                futures.add(moduleQueryFuture);
            }
            for (Future<Boolean> future : futures) {
                try {

                    Integer orderDetailTimeOut = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_TIME_OUT, 0);
                    if(orderDetailTimeOut != null && orderDetailTimeOut > 0){
                        future.get(orderDetailTimeOut, TimeUnit.MILLISECONDS);
                    }else{
                        future.get();
                    }

                } catch (Exception e) {
                    log.error("MainOrderDetailServiceImpl -> queryPrimarySiteOrderDetail --> future.get", e);
                }
            }
            hospitalBaseInfoService.replaceHospital(Arrays.asList(result),Arrays.asList("hospitalName", "hospitalDescOne"),String.valueOf(result.getHospitalId()),result.getClass());
            // 设置院区和院区地址
            buildCampusDetail(nethpDiagInfo,result);
            // 将diseasePic的http强转为https
            boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVERT_HTTP_TO_HTTOS_SWITCH,true);
            if(flag&& StringUtil.isNotBlank(result.getDiseasePic()) && result.getDiseasePic().contains("http://")){
                String newUrl = result.getDiseasePic().replace("http://","https://");
                result.setDiseasePic(newUrl);
            }
            String switchSceneConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_SWITCH_SCENE_LIST, "{}");
            Map<String, Set<Integer>> switchSceneConfig = JsonUtil.parseObject(switchSceneConfigStr, new TypeReference<Map<String, Set<Integer>>>() {});
            if(switchSceneConfig.get("baseScene").contains(businessScene) || businessScene > 690){
                Map<String, Object> extendMap = result.getExtendMap();
                if(Objects.isNull(extendMap)){
                    extendMap = Maps.newHashMap();
                    result.setExtendMap(extendMap);
                }
                if(switchSceneConfig.get("finalScene").contains(businessScene) || switchSceneConfig.get("finalProvider").contains(getProvider(diagDetailDTO.getDiagInfoDTO())) || switchSceneConfig.get("orderType").contains(diagDetailDTO.getDiagInfoDTO().getOrderType()) || businessScene > 690){
                    extendMap.put("jumpNewOrderDetailPage",true);
                }else if(switchSceneConfig.get("doingScene").contains(businessScene)){
                    PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
                    pageUserABTestDTO.setPageName("orderDetailUserAB");
                    pageUserABTestDTO.setBoolDefaultValue(false);
                    pageUserABTestDTO.setExperimenter(orderDetailParam.getUserPin());
                    PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
                    extendMap.put("userAbResult",userResult);
                    if(userResult.getGrayscaleResultBool()){
                        extendMap.put("jumpNewOrderDetailPage",userResult.getGrayscaleResultBool());
                    }
                }
            }
            log.info("MainOrderServiceImpl->queryPrimarySiteOrderDetail->result:{}", JsonUtil.toJSONString(result));
            return result;
        } catch (Throwable t) {
            log.error("MainOrderServiceImpl->queryPrimarySiteOrderDetail error", t);
        }
        return null;
    }

    private Integer getProvider(DiagInfoDTO diagInfoDTO){
        String businessData = diagInfoDTO.getBusinessData();
        if(StringUtil.isBlank(businessData)){
            return null;
        }
        JSONObject bus = JsonUtil.parseObject(businessData);
        List<Integer> providerList = bus.getObject("rightProvider",new TypeReference<List<Integer>>(){});
        if(CollectionUtil.isEmpty(providerList)){
            return null;
        }
        return providerList.get(0);
    }

    /**
     * 预约加号 医院院区信息
     * @param nethpDiagInfo
     * @param result
     */
    private void buildCampusDetail(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        try {
            if (StringUtil.isBlank(nethpDiagInfo.getBusinessData())) {
                return;
            }
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            if (jsonObject.containsKey("campusLocation")){
                result.setCampusLocation(jsonObject.getString("campusLocation"));
            }
            if (jsonObject.containsKey("campusName")){
                result.setCampusName(jsonObject.getString("campusName"));
            }
            if (jsonObject.containsKey("hospitalName")){
                result.setOutCallHospitalName(jsonObject.getString("hospitalName"));
            }
            if (jsonObject.containsKey("hospitalAddress")){
                result.setHospitalAddress(jsonObject.getString("hospitalAddress"));
            }

        } catch (Exception e) {
            log.error("OrderDetailOrderInfoFass buildCampusDetail error", e);
        }
    }


    private OrderDetailModuleDTO initModule(OrderDetailParam orderDetailParam) {
        OrderDetailModuleDTO moduleDTO = initModule(DuccConstant.ORDER_DETAIL_CONFIG);
        moduleDTO.setPin(orderDetailParam.getUserPin());
        return moduleDTO;
    }

    /**
     * 根据配置获取组件模块
     * @param configKey ducc配置key
     * @return
     */
    private OrderDetailModuleDTO initModule(String configKey) {
        OrderDetailModuleDTO moduleDTO = new OrderDetailModuleDTO();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, configKey, "");
        log.info("MainOrderServiceImpl.initModule|stringConfig val={}",stringConfig);
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                log.info("MainOrderServiceImpl.initModule|configMap val={}", JsonUtil.toJSONString(configMap));
                moduleDTO.setOrderDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.ORDER_DETAIL_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        log.error("orderDetailFloor值为空，出现异常需要处理");
                        log.info("orderDetailFloor val={}", JSON.toJSONString(floorConfig));
                    }
                    moduleDTO.setOrderDetailModuleList(floorConfig);
                }
            }catch (Exception ex){
                log.error("initOrderDetailFloor error",ex);
            }
        }
        log.info("MainOrderServiceImpl->initOrderDetailFloor->moduleDTO={}", JsonUtil.toJSONString(moduleDTO));
        return moduleDTO;
    }

    /**
     * 问诊单信息处理
     *
     * @param nethpDiagExtendsInfo 问诊单扩展信息
     * @param nethpDiagInfo 问诊单信息
     * @param result 主站订单详情信息
     */
    private void convertDiagOrderInfo(NethpDiagExtendsInfo nethpDiagExtendsInfo, NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result, String userPin) {

        result.setDiagId(nethpDiagInfo.getPlatformDiagId());
        result.setDiagnoseStatus(convertDiagnoseStatus(nethpDiagInfo));
        result.setAddNumDiagnoseStatus(convertAddNumDiagnoseStatus(nethpDiagInfo));
        result.setOrderTime(nethpDiagInfo.getOrderTime() != null ? DateFormatUtils.format(nethpDiagInfo.getOrderTime(), "yyyy-MM-dd HH:mm:ss") : null);
        result.setAppointmentTime(nethpDiagInfo.getAppointmentTime() != null ? DateFormatUtils.format(nethpDiagInfo.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss") : null);
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MAINORDERDETAIL_APPOINTMENTTIME_DIAGTYPE_CONFIG,"{}");
        if (StringUtil.isNotEmpty(config) && config.contains(nethpDiagInfo.getDiagType().toString())){
            JSONObject jsonObject = JsonUtil.parseObject(config);
            String string = jsonObject.getString(nethpDiagInfo.getDiagType().toString());
            result.setAppointmentTime(string);
        }
        result.setPayTime(nethpDiagInfo.getPayTime() != null ? DateFormatUtils.format(nethpDiagInfo.getPayTime(), "yyyy-MM-dd HH:mm:ss") : null);
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        // 优惠券价格
        result.setCoupon(Objects.isNull(nethpDiagExtendsInfo.getCouponSum()) ? new BigDecimal("0.00") : nethpDiagExtendsInfo.getCouponSum());
        // 原价
        result.setRealPaySum(nethpDiagInfo.getOrderDueSum());
        // 最终支付价格
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            result.setOrderSum(innerBusinessData.getPrice());
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice());
            // 支付扣减金额是否大于0
            if(BigDecimal.ZERO.compareTo(subtract)<0){
                result.setFinanceDiscountPrice(subtract);
            }
        }

        //价格展示处理
        result.setPriceList(managePrice(nethpDiagInfo,nethpDiagExtendsInfo));
        result.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(nethpDiagInfo.getDiseaseDesc(),"convert2DTO_desc"));
        result.setDiseasePic(nethpDiagExtendsInfo.getDiseasePic());
        result.setHasDiagRecord(hasDiagRecord(nethpDiagInfo));
        result.setAgeString(nethpDiagInfo.getPatientBirthday() != null && nethpDiagInfo.getCreated() != null ? DateUtils.birthdayToAge(nethpDiagInfo.getPatientBirthday(),nethpDiagInfo.getCreated()) : null);
        result.setInterestedCard(isInterestedCard(nethpDiagInfo.getInnerBusinessData()) ? true : null);
        convertFamilyCardInfo(nethpDiagInfo, result);
        result.setRxType(convertRxType(nethpDiagInfo));
        result.setTreatmentLocation(convertTreatmentLocation(nethpDiagInfo));
        result.setShowType(convertShowType(nethpDiagInfo));
        result.setPicInfos(convertPicInfos(nethpDiagExtendsInfo));
        result.setRxId(queryRxIdFromDiagId(result.getDiagId()));
        result.setPatientName(convertPatientName(result, userPin));
        convertTaskGroupId(nethpDiagInfo,result);
        result.setDiagnoseEndCode(nethpDiagInfo.getDiagnoseEndCode());
        result.setDiagType(nethpDiagInfo.getDiagType());
        //门诊大厅优化新增场景值
        result.setBusinessScene(Objects.isNull(innerBusinessData) ?  null : innerBusinessData.getBusinessScene());
        //电话掩码
        result.setAppointmentPhone(MaskUtil.maskMobile(result.getAppointmentPhone()));
        // 标记处理
        convertInImFlag(nethpDiagInfo,result);
    }

    private List<PriceDTO> managePrice(NethpDiagInfo nethpDiagInfo, NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        List<PriceDTO> priceList = new ArrayList<>();
        //订单金额=订单原价
        if (nethpDiagInfo != null){
            PriceDTO dto = new PriceDTO("订单金额","","￥",nethpDiagInfo.getOrderDueSum().setScale(2,BigDecimal.ROUND_HALF_UP), "dingDanJinE");
            priceList.add(dto);
        }
        //问诊优惠=优惠券抵扣金额
        String couponDetail = nethpDiagExtendsInfo.getCouponDetail();
        if (StringUtil.isNotEmpty(couponDetail)){
            List<SimpleRxCouponDto> simpleRxCouponDtos = JsonUtil.parseArray(couponDetail, SimpleRxCouponDto.class);
            if (CollectionUtil.isNotEmpty(simpleRxCouponDtos)){
                for (SimpleRxCouponDto simpleRxCouponDto : simpleRxCouponDtos) {
                    String couponName = simpleRxCouponDto.getCouponName();
                    couponName = couponName != null ? couponName : "优惠减免";
                    PriceDTO dto = new PriceDTO(couponName,"-","￥",simpleRxCouponDto.getDiscount().setScale(2,BigDecimal.ROUND_HALF_UP), "youHuiJianMian");
                    priceList.add(dto);
                }
            }
        }
        //支付优惠=券后价-实付金额
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice()).setScale(2,BigDecimal.ROUND_HALF_UP);
            // 支付扣减金额是否大于0
            if(BigDecimal.ZERO.compareTo(subtract)<0){
                PriceDTO dto = new PriceDTO("支付优惠","-","￥",subtract, "zhiFuYouHui");
                priceList.add(dto);
            }
        }
        //应付款=结算金额
        if (com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.WAIT_PAY.getPayStatus().equals(nethpDiagInfo.getPayStatus())){
            BigDecimal orderDueSum = nethpDiagInfo.getOrderSum().setScale(2,BigDecimal.ROUND_HALF_UP);
            PriceDTO dto = new PriceDTO("应付款","","￥",orderDueSum, "yingFuKuan");
            priceList.add(dto);
        }else {
            //实付款
            BigDecimal orderSum = nethpDiagInfo.getOrderSum().setScale(2,BigDecimal.ROUND_HALF_UP);
            if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
                orderSum = innerBusinessData.getPrice().setScale(2,BigDecimal.ROUND_HALF_UP);
            }
            PriceDTO dto = new PriceDTO("实付款","","￥",orderSum, "shiFuKuan");
            priceList.add(dto);
        }
        return priceList;
    }

    public void convertDiagButton(MainOrderDetailDTO result,NethpDiagInfo nethpDiagInfo){
        //todo  1、设置DiagButtonDTO内容
        //判断按钮类型
        String sceneValue = "JD8888____";//查看聊天记录
        String text = "";
        //租户_businessscene_showtype_servicetype_diagnoseStatus_diagType
        int[] arr = new int[]{390,391,392,393,394,395,396};//一病多问场景值
        if(nethpDiagInfo.getInnerBusinessDataInfo() != null
                && nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene()!= null
                && ArrayUtils.contains(arr,nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene())){
            text ="JD8888__${businessScene}__";
            sceneValue = FrontParseParamterUtil.findParamAndReplace(text, JsonUtil.toJSONString(result));
        }
        //ducc获取配置
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.Tenant_Scene, "");
        if(!StringUtil.isBlank(stringConfig)) {
            JSONObject configJson = JSONObject.parseObject(stringConfig);
            JSONObject sceneValueObject = configJson.getJSONObject(sceneValue);
            if (sceneValueObject != null) {
                String button = sceneValueObject.getString("button");
                String url = sceneValueObject.getString("url");
                String ruleName = sceneValueObject.getString("ruleName");
                JumpLinkReplacementService jumpLinkReplacementService = (JumpLinkReplacementService) ApplicationContextHelper.getBean(ruleName);
                String jsonString = jumpLinkReplacementService.replacementRule(nethpDiagInfo);
                String drumpurl = FrontParseParamterUtil.findParamAndReplace(url, jsonString);
                DiagButtonDTO diagButtonDTO = new DiagButtonDTO();
                diagButtonDTO.setButtonString(button);
                diagButtonDTO.setUrl(drumpurl);
                result.setDiagButtonDTO(diagButtonDTO);
            }
        }

    }

    /**
     * 标记操作
     * @param nethpDiagInfo
     * @param result
     */
    private void convertInImFlag(NethpDiagInfo nethpDiagInfo,MainOrderDetailDTO result) {
        Integer cancelStatus = nethpDiagInfo.getCancelStatus();
        Integer diagnoseStatus = nethpDiagInfo.getDiagnoseStatus();
        Integer businessScene = Objects.isNull(nethpDiagInfo.getInnerBusinessDataInfo()) ? null : nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene();
        if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST,String.valueOf(businessScene))){
            // 未取消,且是待接诊状态不能进入问诊要提示
            if(!(CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||
                    CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus))
                    && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
                result.setInImFlag(2);
                result.setInImToast(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.CONVENIENT_FOLLOW_IN_IM_TOAST,"您和医生还在沟通中，便捷复诊将在问诊结束后生效"));
            }
        }
    }

    /**
     * 随访计划-健康指导任务ID
     * @param nethpDiagInfo
     * @param result
     */
    private void convertTaskGroupId(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result){
        if (StringUtil.isNotBlank(nethpDiagInfo.getBusinessData()) && DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(nethpDiagInfo.getDiagType())) {
            JSONObject jsonObject = JsonUtil.parseObject(nethpDiagInfo.getBusinessData());
            result.setTaskGroupId(jsonObject.getLong("taskGroupId"));
        }
    }

    /**
     * 医生信息处理
     *
     * @param nethpDiagInfo 问诊单信息
     * @param result 主站订单详情信息
     */
    private void convertDoctorInfo(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        // 查询医生详情
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(nethpDiagInfo.getDoctorId());
        doctorDetailClientParam.setTenantId(nethpDiagInfo.getTenantType());
        doctorDetailClientParam.setStatus(-1);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
        log.info("MainOrderServiceImpl->convertDoctorInfo->doctorDetailDTO:{}", JsonUtil.toJSONString(doctorBaseInfoClientDTO));
        result.setDoctorId(nethpDiagInfo.getReceptionDoctorId() != null ? nethpDiagInfo.getReceptionDoctorId() : nethpDiagInfo.getDoctorId());
        result.setDoctorPin(nethpDiagInfo.getReceptionDoctorPin() != null ? nethpDiagInfo.getReceptionDoctorPin() : nethpDiagInfo.getDoctorPin());
        result.setDoctorSkuId(nethpDiagInfo.getSkuId());
        result.setDoctorName(convertDoctorName(nethpDiagInfo));
        // 获取医生职称和头像信息
        buildDoctorTitleAndHeadPic(nethpDiagInfo, result);
        result.setDepartmentName(departmentName(nethpDiagInfo));
        result.setHospitalName(nethpDiagInfo.getReceptionHospitalName() != null ? nethpDiagInfo.getReceptionHospitalName() :nethpDiagInfo.getHospitalName());
        result.setHospitalId(doctorBaseInfoClientDTO.getHospitalId());
        if (doctorBaseInfoClientDTO != null) {
            result.setStatus(doctorBaseInfoClientDTO.getStatus());
        }

    }

    /**
     * 构建医生头像和职称信息
     *
     * @param result 主站订单详情信息
     */
    private void buildDoctorTitleAndHeadPic(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        try {
            Long productId = nethpDiagInfo.getReceptionSkuId() == null ? nethpDiagInfo.getSkuId() : nethpDiagInfo.getReceptionSkuId();
            // 医生头像缓存key
            final String headPicCacheKey = RedisConstant.DOCTOR_HEAD_PIC + productId;
            // 医生职称缓存key
            final String doctorTitleCacheKey = RedisConstant.DOCTOR_TITLE + productId;
            log.info("MainOrderDetailServiceImpl->buildDoctorTitleAndHeadPic->headPicCacheKey={}, doctorTitleCacheKey={}", headPicCacheKey, doctorTitleCacheKey);
            String headPic = jimRedisService.get(headPicCacheKey);
            String doctorTitle = jimRedisService.get(doctorTitleCacheKey);
            if (StringUtil.isBlank(headPic) || StringUtil.isBlank(doctorTitle)) {
                JsfResult<DoctorDiagDTO> doctorDiagResult = doctorInfoForDiagExportService.queryDoctorInfoBySkuId(productId);
                if(doctorDiagResult != null && (doctorDiagResult.getData()) != null){
                    headPic = doctorDiagResult.getData().getDoctorHeadPic();
                    doctorTitle = doctorDiagResult.getData().getDoctorTitleName();
                    jimRedisService.setEx(headPicCacheKey, headPic, 60*30, TimeUnit.SECONDS);
                    jimRedisService.setEx(doctorTitleCacheKey, doctorTitle, 60*30, TimeUnit.SECONDS);
                }
            }
            result.setDoctorHeadPic(headPic);
            result.setDocTitle(doctorTitle);
        } catch (Throwable t) {
            log.error("MainOrderDetailServiceImpl->buildDoctorTitleAndHeadPic-> error", t);
        }
    }

    /**
     * 根据患者隐私状态转换患者姓名
     *
     * @param result 主站订单详情信息
     * @param userPin 用户pin
     * @return 患者姓名
     */
    private String convertPatientName(MainOrderDetailDTO result, String userPin) {
        Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
        return res ? result.getPatientName() : MaskUtil.maskPrivacyName(result.getPatientName());
    }

    /**
     * 大图信息转换
     *
     * @param nethpDiagExtendsInfo 问诊单扩展信息
     * @return 大图信息
     */
    private List<PictureInfo> convertPicInfos(NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        if(nethpDiagExtendsInfo != null && nethpDiagExtendsInfo.getPicInfos() != null){
            List<PictureInfo> pictureInfos = new ArrayList<>();
            for (PicInfoDTO picInfoDTO : nethpDiagExtendsInfo.getPicInfos()) {
                PictureInfo pictureInfo = bulidPictureInfo(picInfoDTO);
                if(pictureInfo != null){
                    pictureInfos.add(pictureInfo);
                }
            }
            return pictureInfos;
        }
        return null;
    }

    public static PictureInfo bulidPictureInfo(PicInfoDTO picInfoDTO) {
        PictureInfo pictureInfo = new PictureInfo();
        pictureInfo.setOriginalImgKey(picInfoDTO.getPicKey());
        if (picInfoDTO.getOriginalPicInfoDTO() != null) {
            pictureInfo.setOriginalImgUrl(picInfoDTO.getOriginalPicInfoDTO().getOriginalUrl());
            pictureInfo.setOriginalImgHeight(picInfoDTO.getOriginalPicInfoDTO().getPicHigh());
            pictureInfo.setOriginalImgWidth(picInfoDTO.getOriginalPicInfoDTO().getPicWide());
        }
        if (picInfoDTO.getSmallPicInfoDTO() != null) {
            pictureInfo.setCompressImgHeight(picInfoDTO.getSmallPicInfoDTO().getPicHigh());
            pictureInfo.setCompressImgWidth(picInfoDTO.getSmallPicInfoDTO().getPicWide());
            pictureInfo.setCompressImgUrl(picInfoDTO.getSmallPicInfoDTO().getOriginalUrl());
            pictureInfo.setCompressImgShortUrl(picInfoDTO.getSmallPicInfoDTO().getCompressUrl());
        }
        return pictureInfo;
    }

    /**
     * 转换展示方式
     * 1：正常，2：商品推荐问诊
     *
     * @param nethpDiagInfo 问诊单信息
     * @return 展示方式
     */
    public Integer convertShowType(NethpDiagInfo nethpDiagInfo) {
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = nethpDiagInfo.getInnerBusinessDataInfo();
        if(Objects.isNull(innerBusinessData)){
            return MainOrderDetailDTO.SHOW_TYPE_DEFAULT;
        }
        Boolean sceneHave = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.MAIN_ORDER_CONVERT_SHOW_TYPE_SCENE_LIST, innerBusinessData.getBusinessScene() + "");
        return sceneHave ? MainOrderDetailDTO.SHOW_TYPE_RECOMMENDED : MainOrderDetailDTO.SHOW_TYPE_DEFAULT;
    }

    /**
     * 转换就诊地址
     *
     * @param nethpDiagInfo 问诊单详情
     * @return 就诊地址
     */
    private String convertTreatmentLocation(NethpDiagInfo nethpDiagInfo) {
        JSONObject jsonObject = JSONObject.parseObject(nethpDiagInfo.getBusinessData());
        if (jsonObject == null){
            return "";
        }
        String hospitalName = jsonObject.getString("hospitalName") ;
        String treatmentLocation = jsonObject.getString("treatmentLocation");
        hospitalName = hospitalName == null ? "" : hospitalName;
        treatmentLocation = treatmentLocation == null ? "" : treatmentLocation;
        return hospitalName + treatmentLocation;
    }

    /**
     * 开方类型信息转换
     * 默认是普通处方，hasRx=2表示长处方，hasRx=3表示用药建议
     *
     * @param nethpDiagInfo 问诊单信息
     * @return 开方类型
     */
    private Integer convertRxType(NethpDiagInfo nethpDiagInfo) {
        Integer rxType = 0;
        //判断长处方
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(nethpDiagInfo.getBusinessIdentification()))) {
            if (HasRxEnum.YES_NOT_HAS_STANDARD_RX.getStatus().equals(AnalysisBusinessIdentification.getHasRxIndexNum(nethpDiagInfo.getBusinessIdentification()))) {
                rxType=1;
            }
        }
        //判断用药建议
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(nethpDiagInfo.getBusinessIdentification()))) {
            if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(AnalysisBusinessIdentification.getHasRxIndexNum(nethpDiagInfo.getBusinessIdentification()))) {
                rxType=2;
            }
        }
        return rxType;
    }

    /**
     * 针对于使用家庭服务卡下的极速问诊的问诊单，返回关联问诊单类型和权益名称
     *
     * @param nethpDiagInfo 问诊单信息
     */
    private void convertFamilyCardInfo(NethpDiagInfo nethpDiagInfo, MainOrderDetailDTO result) {
        if (!StringUtil.hasBlank(nethpDiagInfo.getInnerBusinessData())) {
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
            if(innerBusinessData.getFamilyServiceCardInnerData() != null){
                result.setRelationDiagtype(DiagTypeEnum.FAMILY_CARD.getId());
                result.setBeneficialName(innerBusinessData.getFamilyServiceCardInnerData().getBeneficialName());
            }
        }
    }

    /**
     * 转换医生姓名
     *
     * @param nethpDiagInfo 问诊单信息
     * @return 医生姓名
     */
    private String convertDoctorName(NethpDiagInfo nethpDiagInfo) {
        if(!DiagCheckUtil.checkExtremeSpeedDiag(nethpDiagInfo.getDiagType())){
            return nethpDiagInfo.getDoctorName();
        }
        if(DiagCheckUtil.checkDiagStatusHasEnd(nethpDiagInfo.getDiagnoseStatus(), nethpDiagInfo.getCancelStatus())){
            return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : nethpDiagInfo.getDoctorName();
        } else {
            // 一问多答特殊处理
            if(DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(nethpDiagInfo.getDiagType())){
                return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : nethpDiagInfo.getDoctorName();
            }
            return nethpDiagInfo.getReceptionDoctorName() != null ? nethpDiagInfo.getReceptionDoctorName() : "医生分配中...";
        }
    }

    private boolean isInterestedCard(String innerBusinessData){
        if(StringUtil.isBlank(innerBusinessData)){
            return false;
        }
        InnerBusinessData businessData = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class);
        FamilyServiceCardInnerData familyServiceCardInnerData = businessData.getFamilyServiceCardInnerData();
        if(familyServiceCardInnerData == null){
            return false;
        }
        return familyServiceCardInnerData.getOpenRx() != null
                || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getDepartments())
                || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getDoctorTitles()) || CollectionUtil.isNotEmpty(familyServiceCardInnerData.getHospitalGrades());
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
     * 获取科室名称
     * @param nethpDiagInfo  问诊单信息
     * @return               科室信息
     */
    private String departmentName(NethpDiagInfo nethpDiagInfo){
        boolean isNext = true;
        String departmentName = null;
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getReceptionSecondDepartmentName())){
            departmentName = nethpDiagInfo.getReceptionSecondDepartmentName();
            isNext = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getReceptionFirstDepartmentName())){
            departmentName = nethpDiagInfo.getReceptionFirstDepartmentName();
            isNext  = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getSecondDepartmentName())){
            departmentName = nethpDiagInfo.getSecondDepartmentName();
            isNext = false;
        }
        if(isNext && StringUtil.isNotBlank(nethpDiagInfo.getFirstDepartmentName())){
            departmentName = nethpDiagInfo.getFirstDepartmentName();
        }
        return departmentName;
    }

    /**
     * 根据问诊单ID获取当前处方ID
     *
     * @param diagId  问诊单id
     * @return        处方单号
     */
    private Long queryRxIdFromDiagId(Long diagId) {
        log.info("[MainOrderServiceImpl-->queryRxIdFromDiagId]:传入参数{}", diagId);
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<RxInfoDTO>> rxInfoResult = rxExportService.findRxInfoListByDiagId(diagId, null);
            List<RxInfoDTO> infos = rxInfoResult.getData();
            if(CollectionUtil.isEmpty(infos)){
                return null;
            }
            for (RxInfoDTO rxInfoDTO : infos) {
                if(rxInfoDTO == null){
                    continue;
                }
                // 屏蔽长处方
                if(RxTypeEnum.LONG_RX.getType().equals(rxInfoDTO.getRxType())){
                    continue;
                }
                // 屏蔽状态不对的问诊单
                if(Integer.valueOf(5).equals(rxInfoDTO.getRxStatus()) || Integer.valueOf(7).equals(rxInfoDTO.getRxStatus())){
                    continue;
                }
                if(rxInfoDTO!=null){
                    return rxInfoDTO.getRxId();
                }
            }
        } catch (Exception e) {
            log.error("[MainOrderServiceImpl-->queryRxIdFromDiagId]{}", e);
            //throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }

        return null;
    }

    /**
     * 状态转化
     *
     * @param diagInfo  问诊单信息
     * @return          状态枚举
     */
    private Integer convertDiagnoseStatus(NethpDiagInfo diagInfo) {
        Integer cancelStatus = diagInfo.getCancelStatus();
        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        Integer payStatus = diagInfo.getPayStatus();
        Integer serviceType = diagInfo.getServiceType();
        //待接诊（普通图文）
        boolean isWaited = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)
                && JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus().equals(diagnoseStatus);
        if (isWaited) {
            return JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        }
        //待接诊（电话/视频）
        boolean condition = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                && (JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus().equals(diagnoseStatus)
                || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus))
                && (ServiceTypeEnum.VIDEO.getId().equals(serviceType)
                ||  ServiceTypeEnum.PHONE.getId().equals(serviceType)
                || com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(diagInfo.getDiagType()));
        if (condition) {
            return JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        }

        //问诊中
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus )
                && JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus().equals(diagnoseStatus)
                ) {
            return JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus();
        }
        //已完成
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                &&CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                &&JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus().equals(diagnoseStatus)
                ) {
            return JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus();
        }
        //已取消
        boolean isCanceled =   PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||  CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isCanceled) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }

        if (PayStatusEnum.REFUND.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus))) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }
        //退款中
        boolean isRefunding = PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isRefunding) {
            return JmiBusinessOrderStatusEnum.AFTER_SALE_AND_CANCELED.getStatus();
        }
        //待付款
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            return JmiBusinessOrderStatusEnum.WAIT_PAY.getStatus();
        }
        return diagInfo.getDiagnoseStatus();
    }

    /**
     * 是否有问诊记录
     *
     * @param diagInfo  问诊单
     * @return          是否有问诊记录
     */
    private boolean hasDiagRecord(NethpDiagInfo diagInfo) {
        Integer payStatus = diagInfo.getPayStatus();
        Integer serviceType = diagInfo.getServiceType();
        Integer businessType = diagInfo.getBusinessType();
        Integer cancelStatus = diagInfo.getCancelStatus();
        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        Integer businessScene = Objects.isNull(diagInfo.getInnerBusinessDataInfo()) ? null : diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        boolean condition = BusinessTypeEnum.FAST_DIAG.getType().equals(businessType)
                && (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus)
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)))
                && diagnoseStatus == JmiBusinessOrderStatusEnum.WAIT_DOCTOR_REPLY.getStatus();
        //快速提问已取消未接单
        if (condition) {
            return false;
        }
        //电话问诊
        if (ServiceTypeEnum.PHONE.getId().equals(serviceType)) {
            return false;
        }

        if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST,String.valueOf(businessScene))){
            // 取消状态是已取消或者取消中且问诊单状态不是进行中和已完成的,屏蔽进入问诊
            if((CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||
                    CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus))
               && !(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus) ||
                    DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus))){
                return false;
            }
        }
        //待支付
        //已取消未支付
        return !PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus);
    }

}