package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.health.management.platform.employee.export.dto.AppOrderDetailDTO;
import com.jd.health.management.platform.employee.export.dto.CouponDetailDTO;
import com.jd.health.management.platform.employee.export.dto.ServiceChannelUrlDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.param.OrderQueryParam;
import com.jd.health.management.platform.employee.export.service.OrderFulfilApiService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.enums.BeneficialProviderEnum;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.NethpOrderSku;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.JmiBusinessOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageSupportParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportService;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.invoice.InvoiceService;
import com.jd.newnethp.diag.front.center.service.patient.order.FamilyDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagOrderSkuExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.diag.review.center.export.service.FamilyDoctorFirstOrderExport;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.order.center.query.export.model.DiagOrderSkuDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagOrderSkuListParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagExtendsInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.CheckProductReceivedParam;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil.SID_STYLE_GROUP_RIGHTSID_AND_USERPIN;

/**
 * 家庭医生服务
 *
 * @author zhaobaolin
 * @date 2019-06-12 14:24
 */
@Service
public class FamilyDoctorServiceImpl implements FamilyDoctorService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(FamilyDoctorServiceImpl.class);

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DiagDetailExportRpc diagDetailExportRpc;

    @Resource
    private OrderServiceRpc orderServiceRpc;

    /**
     * familyDoctorRemoteService
     */
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private FamilyDoctorFirstOrderExport familyDoctorFirstOrderExport;

    /**
     * Field invoiceService
     */
    @Resource
    private InvoiceService invoiceService;

    /**
     * dongDongMessageService
     */
    @Resource
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    /**
     * imCurrentService
     */
    @Resource
    private ImDiagQueryExportRpc imCurrentService;

    @Resource
    private OrderFulfilApiService orderFulfilApiService;

    @Resource
    private DuccUtil duccUtil;

    /**
     * 订单sku服务
     */
    @Resource
    private DiagOrderSkuExportRpc diagOrderSkuExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private PageSupportService pageSupportService;
    @Resource
    private VegaService vegaService;
    @Resource
    private OrderDetailAsyncService orderDetailAsyncService;
    /**
     * 该方法强制校验pin和orderid的关系，调用的时候需要注意
     * @param orderId
     * @param channel
     * @param userPin
     * @return
     */
    @Override
    public FamilyCardOrderDetailDTO familyDoctorOrderDetail(Long orderId, Integer channel, String userPin, DiagDetailDTO diagDetailDTO) {
        logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetail,orderId={},userPin={},channel={}", orderId, userPin, channel);
        //查询问诊单信息
        DiagDetailDTO nethpDiagDetailByOrderId = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        //默认强校验pin,订单暂时没有提供 orderId和pin 的强校验接口
        if(nethpDiagDetailByOrderId == null || nethpDiagDetailByOrderId.getDiagInfoDTO() == null
                || !nethpDiagDetailByOrderId.getDiagInfoDTO().getUserPin().equals(userPin)){
            logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetail|无问诊单或问诊单pin与登录pin不一致");
            return null;
        }
        DiagInfoDTO diagInfoByOrderId = nethpDiagDetailByOrderId.getDiagInfoDTO();
        //查询sku信息
        List<NethpOrderSku> nethpOrderSkus = queryOrderSku(diagInfoByOrderId.getPlatformDiagId(), userPin);
        logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetail,orderId={},nethpOrderSkus={}", orderId, JsonUtil.toJSONString(nethpOrderSkus));
        //构建权益信息
        FamilyCardOrderDetailDTO familyCardOrderDetailDTO = buildFamilyCardOrderDetailDTO(nethpDiagDetailByOrderId, nethpOrderSkus);
        // 查询发票链接
        String invoiceUrl = null;
        try {
            Map<Long, String> orderInvoiceUrl = invoiceService.findOrderInvoiceUrl(userPin, Collections.singletonList(orderId), channel);
            if(orderInvoiceUrl != null) {
                invoiceUrl = orderInvoiceUrl.get(orderId);
            }
        } catch (Exception e) {
            logger.error("FamilyDoctorServiceImpl-->familyDoctorOrderDetail,get invoice url cause error,but ignore", e);
        }
        familyCardOrderDetailDTO.setInvoiceUrl(invoiceUrl == null ? StringUtil.EMPTY : invoiceUrl);
        // 是否是待收货状态，待收货状态需展示确认收货按钮
        Boolean productReceived = checkProductReceived(diagInfoByOrderId.getPlatformDiagId(), userPin);
        familyCardOrderDetailDTO.setProductReceived(productReceived);

        OrderDetailContextDTO orderDetailContextDTO = new OrderDetailContextDTO();
        OrderDetailParam orderDetailParam = new OrderDetailParam();
        orderDetailParam.setUserPin(userPin);
        orderDetailParam.setOrderId(orderId);
        orderDetailContextDTO.setOrderDetailParam(orderDetailParam);
        //返回实体
        orderDetailContextDTO.setFamilyCardResult(familyCardOrderDetailDTO);
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        BeanUtil.copyProperties(diagInfoByOrderId, nethpDiagInfo);
        orderDetailContextDTO.setNethpDiagInfo(nethpDiagInfo);
        OrderDetailModuleDTO orderDetailModuleDTO = initModule(orderDetailParam);
        orderDetailContextDTO.setOrderDetailModuleDTO(orderDetailModuleDTO);
        orderDetailContextDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        orderDetailContextDTO.setTraceId(MDC.get(SystemConstant.NHP_TRACE_LOGID));

        List<String> moduleList = orderDetailModuleDTO.getOrderDetailModuleList();
        logger.info("FamilyDoctorServiceImpl->queryPrimarySiteOrderDetail->moduleList={}", JSON.toJSONString(moduleList));
        Collection<Future<Boolean>> futures = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(moduleList)){
            for (String module : moduleList) {
                Future<Boolean> moduleQueryFuture = orderDetailAsyncService.queryOrderDetailScheduling(module,orderDetailContextDTO);
                futures.add(moduleQueryFuture);
            }
            for (Future<Boolean> future : futures) {
                try {
                    future.get(300, TimeUnit.SECONDS);
                } catch (Exception e) {
                    logger.error("FamilyDoctorServiceImpl -> queryPrimarySiteOrderDetail --> future.get", e);
                }
            }
        }
        Integer businessScene = diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene();
        String switchSceneConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_SWITCH_SCENE_LIST, "{}");
        Map<String, Set<Integer>> switchSceneConfig = JsonUtil.parseObject(switchSceneConfigStr, new TypeReference<Map<String, Set<Integer>>>() {});
        Map<String, Object> extendMap = familyCardOrderDetailDTO.getExtendMap();
        if(MapUtils.isEmpty(extendMap)){
            extendMap = Maps.newConcurrentMap();
        }
        extendMap.put("businessScene",diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene());
        if(switchSceneConfig.get("baseScene").contains(businessScene) || businessScene > 690){
            if(switchSceneConfig.get("finalScene").contains(businessScene) || switchSceneConfig.get("finalProvider").contains(getProvider(diagDetailDTO.getDiagInfoDTO())) || switchSceneConfig.get("orderType").contains(diagDetailDTO.getDiagInfoDTO().getOrderType()) || businessScene > 690){
                extendMap.put("jumpNewOrderDetailPage",true);
            }else if(switchSceneConfig.get("doingScene").contains(businessScene)){
                PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
                pageUserABTestDTO.setPageName("orderDetailUserAB");
                pageUserABTestDTO.setBoolDefaultValue(false);
                pageUserABTestDTO.setExperimenter(userPin);
                PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
                extendMap.put("userAbResult",userResult);
                if(userResult.getGrayscaleResultBool()){
                    extendMap.put("jumpNewOrderDetailPage",userResult.getGrayscaleResultBool());
                }
            }
        }
        logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetail,orderId={},familyCardOrderDetailDTO={}", orderId, JsonUtil.toJSONString(familyCardOrderDetailDTO));
        return familyCardOrderDetailDTO;
    }



    @Override
    public FamilyCardOrderDetailDTO familyDoctorOrderDetailV2(Long orderId, Integer channel, String userPin) {
        DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        //默认强校验pin,订单暂时没有提供 orderId和pin 的强校验接口
        if(diagDetailDTO == null || diagDetailDTO.getDiagInfoDTO() == null
                || !diagDetailDTO.getDiagInfoDTO().getUserPin().equals(userPin)){
            logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetailV2|无问诊单或问诊单pin与登录pin不一致");
            return null;
        }
        // 不是京练(599)订单调familyDoctorOrderDetail
        if (!Objects.equals(Integer.valueOf(599), diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo().getBusinessScene())) {
            return familyDoctorOrderDetail(orderId, channel, userPin, diagDetailDTO);
        }

        DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
        Integer businessScene = diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene();
        //查询sku信息
        List<NethpOrderSku> nethpOrderSkus = queryOrderSku(diagInfoDTO.getPlatformDiagId(), userPin);
        logger.info("FamilyDoctorServiceImpl-->familyDoctorOrderDetailV2,orderId={},nethpOrderSkus={}", orderId, JsonUtil.toJSONString(nethpOrderSkus));

        // 查询发票链接
        String invoiceUrl = null;
        try {
            Map<Long, String> orderInvoiceUrl = invoiceService.findOrderInvoiceUrl(userPin, Collections.singletonList(orderId), channel);
            if(orderInvoiceUrl != null) {
                invoiceUrl = orderInvoiceUrl.get(orderId);
            }
        } catch (Exception e) {
            logger.error("FamilyDoctorServiceImpl-->familyDoctorOrderDetailV2,get invoice url cause error,but ignore", e);
        }
        //构建信息
        FamilyCardOrderDetailDTO familyCardOrderDetailDTO = buildJinglianOrderDetailDTO(diagDetailDTO, nethpOrderSkus);
        familyCardOrderDetailDTO.setInvoiceUrl(invoiceUrl);
        Map<String, Object> extendMap = familyCardOrderDetailDTO.getExtendMap();
        if(Objects.isNull(extendMap)){
            extendMap = Maps.newConcurrentMap();
            familyCardOrderDetailDTO.setExtendMap(extendMap);
        }
        extendMap.put("businessScene",diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene());
        String switchSceneConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_SWITCH_SCENE_LIST, "{}");
        Map<String, Set<Integer>> switchSceneConfig = JsonUtil.parseObject(switchSceneConfigStr, new TypeReference<Map<String, Set<Integer>>>() {});
        if(switchSceneConfig.get("baseScene").contains(businessScene) || businessScene > 690){
            if(switchSceneConfig.get("finalScene").contains(businessScene) || switchSceneConfig.get("finalProvider").contains(getProvider(diagDetailDTO.getDiagInfoDTO())) || switchSceneConfig.get("orderType").contains(diagDetailDTO.getDiagInfoDTO().getOrderType()) || businessScene > 690){
                extendMap.put("jumpNewOrderDetailPage",true);
            }else if(switchSceneConfig.get("doingScene").contains(businessScene)){
                PageABTestDTO pageUserABTestDTO = new PageABTestDTO();
                pageUserABTestDTO.setPageName("orderDetailUserAB");
                pageUserABTestDTO.setBoolDefaultValue(false);
                pageUserABTestDTO.setExperimenter(userPin);
                PageTouchstoneResult userResult = grayscaleService.pageTouchstone(pageUserABTestDTO);
                extendMap.put("userAbResult",userResult);
                if(userResult.getGrayscaleResultBool()){
                    extendMap.put("jumpNewOrderDetailPage",userResult.getGrayscaleResultBool());
                }
            }
        }
        return familyCardOrderDetailDTO;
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


    private OrderDetailModuleDTO initModule(OrderDetailParam orderDetailParam) {
        OrderDetailModuleDTO moduleDTO = initModule(DuccConstant.FAMILYDOCTOR_ORDER_DETAIL_CONFIG);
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
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                logger.info("FamilyDoctorServiceImpl.initModule|configMap val={}", JsonUtil.toJSONString(configMap));
                moduleDTO.setOrderDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.ORDER_DETAIL_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        logger.error("FamilyDoctorServiceImpl.orderDetailFloor val={},值为空，出现异常需要处理", JSON.toJSONString(floorConfig));
                    }
                    moduleDTO.setOrderDetailModuleList(floorConfig);
                }
            }catch (Exception ex){
                logger.error("FamilyDoctorServiceImpl.initOrderDetailFloor error",ex);
            }
        }
        logger.info("FamilyDoctorServiceImpl->initOrderDetailFloor->stringConfig val={},moduleDTO={}", stringConfig,JsonUtil.toJSONString(moduleDTO));
        return moduleDTO;
    }

    /**
     * 是否待收货状态
     *
     * @param diagId  问诊单id
     * @param userPin 用户pin
     * @return 是否展示确认收货按钮
     */
    private Boolean checkProductReceived(Long diagId, String userPin) {
        CheckProductReceivedParam checkProductReceivedParam = new CheckProductReceivedParam();
        checkProductReceivedParam.setDiagId(diagId);
        checkProductReceivedParam.setUserPin(userPin);
        return orderServiceRpc.checkProductReceived(ClientUtil.buildNhpClientInfo(null), checkProductReceivedParam);
    }



    /**
     * 构建返回信息
     * @param nethpOrderSkus
     * @return
     */
    private FamilyCardOrderDetailDTO buildFamilyCardOrderDetailDTO(DiagDetailDTO nethpDiagDetailByOrderId, List<NethpOrderSku> nethpOrderSkus){
        DiagInfoDTO diagInfo = nethpDiagDetailByOrderId.getDiagInfoDTO();
        FamilyCardOrderDetailDTO familyCardOrderDetailDTO = new FamilyCardOrderDetailDTO();
        //设置问诊单基本信息与sku信息
        setDiagInfoAndSku(familyCardOrderDetailDTO, nethpDiagDetailByOrderId, nethpOrderSkus);
        //使用DUCC开关控制是否调用健管服务
        boolean isQueryServicePackage = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.IS_QUERY_SERVICE_PACKAGE, true);
        if (!isQueryServicePackage) {
            return familyCardOrderDetailDTO;
        }
        // 根据订单信息查询用户服务包&用户权益信息列表接口
        AppOrderDetailDTO appOrderDetailDTO = queryServicePackageListByOrder(diagInfo.getOrderId(),diagInfo.getUserPin(),nethpOrderSkus);
        // 保存所有skuID
        List<Long> rpcSkuIdList = new ArrayList<>();
        //用provider做过滤，服务包里有的provider单项权益不展示
        Set<Integer> providerSet = new HashSet<>();
        logger.info("FamilyDoctorRemoteService-->buildFamilyCardOrderDetailDTO,familyCardOrderDetailDTO={}", JsonUtil.toJSONString(familyCardOrderDetailDTO));

        //设置默认服务包类型
        familyCardOrderDetailDTO.setServiceTypeString("健康服务包");
        //一、用户服务包&用户权益信息列表
        if(appOrderDetailDTO!=null){

            List<UserServicePackageDTO> userServicePackageDTOList = appOrderDetailDTO.getUserServicePackageDTOList() ;
            //是否展示"查看我的服务"
            Integer showMyServiceJumpUrl = 0;
            //1、对健管返回的UserServicePackageDTO进行改造，主要设置extendsInfo
            if(CollectionUtil.isNotEmpty(userServicePackageDTOList)){
                logger.info("2|FamilyDoctorRemoteService-->buildFamilyCardOrderDetailDTO,familyCardOrderDetailDTO={}", JsonUtil.toJSONString(familyCardOrderDetailDTO));

                for (UserServicePackageDTO servicePackageDTO : userServicePackageDTOList) {
                    servicePackageDTO.setStatus(StatusToStatus(servicePackageDTO.getStatus()));
                    providerSet.add(servicePackageDTO.getRightProvider());
                    //1.1、家医个人版url从后台下发
                    String string = servicePackageDTO.getTwoLevelCategory() == null ? null : servicePackageDTO.getTwoLevelCategory().toString();
                    String provider = servicePackageDTO.getRightProvider() == null ? null : servicePackageDTO.getRightProvider().toString();
                    Boolean hasUccConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_TWOLEVELCATEGOR_LIST, string);
                    Boolean hasProviderConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_PROVIDER_LIST, provider);
                    JSONObject extendsInfo = new JSONObject();
                    if(DiagOrderConstants.SERVICE_PACKAGE_FAMILYDOCTOR_PERSONAGE_PROVIDER.equals(servicePackageDTO.getRightProvider())
                            || hasUccConfigByValue || hasProviderConfigByValue){
                        logger.info("3|FamilyDoctorRemoteService-->buildFamilyCardOrderDetailDTO,familyCardOrderDetailDTO={}", JsonUtil.toJSONString(familyCardOrderDetailDTO));

                        String urlParam = getJDHAppFamilyDoctorPersonageUrl(servicePackageDTO.getRecordId(), servicePackageDTO.getSkuNo(), servicePackageDTO.getCoupon(), diagInfo.getOrderId());
                        extendsInfo.put("url",urlParam);
                        //履约方式：1、兑换码、2直冲
                        extendsInfo.put("performanceType",2);
                        extendsInfo.put("isUser",1);
                        //家庭医生2期_1: 这里先填写家庭医生服务
                        familyCardOrderDetailDTO.setServiceTypeString("家庭医生服务");
                    }
                    //1.2、订单详情要处理的权益provider集合
                    String rightProvider = servicePackageDTO.getRightProvider() == null ? "" : servicePackageDTO.getRightProvider().toString();
                    //患者端ducc配置  NEWNETHP_FAMILY_ORDER 也需要兼容新类型
                    Boolean rightProviderProcess = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_DETAIL_RIGHT_PROVIDER_LIST, rightProvider);
                    if (rightProviderProcess) {
                        if (CollectionUtil.isNotEmpty(servicePackageDTO.getChannelUrlSetFive())) {
                            for (ServiceChannelUrlDTO serviceChannelUr : servicePackageDTO.getChannelUrlSetFive()) {
                                //对立即使用类型的添加url到extendsInfo中，每个package都有个extendsInfo，其中有个url
                                if (!DiagOrderConstants.ORDER_PAGE_CHANNEL_URL_TYPE_H5.equals(serviceChannelUr.getType())) {
                                    continue;
                                }
                                extendsInfo.put("url",serviceChannelUr.getUrl());
                            }
                            servicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                        }
                        if (extendsInfo.get("url") == null) {
                            Profiler.businessAlarm(UmpKeyConstant.ORDER_DETAIL_LVTONG_PACKAGE_URL_IS_NULL, System.currentTimeMillis(),
                                    String.format("主站订单详情页绿通服务包立即使用URL为空,orderId=%s,pin=%s", diagInfo.getOrderId(), diagInfo.getUserPin()));
                        }
                    }
                    //1.3、对ExtendsInfo做汇总处理
                    //这个针对(!rightProviderProcess)情况下没有set的情况
                    if(StringUtil.isBlank(servicePackageDTO.getExtendsInfo())){
                        servicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                    }else{
                        //综合一下
                        JSONObject extend = JsonUtil.parseObject( servicePackageDTO.getExtendsInfo());
                        extend.putAll(extendsInfo);
                        servicePackageDTO.setExtendsInfo(extend.toJSONString());
                    }
                    showMyServiceJumpUrl = showMyServiceJumpUrl + (servicePackageDTO.getIsShowMyService() == null ? 0 : servicePackageDTO.getIsShowMyService());
                    rpcSkuIdList.add(servicePackageDTO.getSkuNo());
                }
            }
            logger.info("4|FamilyDoctorRemoteService-->buildFamilyCardOrderDetailDTO,familyCardOrderDetailDTO={}", JsonUtil.toJSONString(familyCardOrderDetailDTO));

            //2兑换码处理
            List<CouponDetailDTO> couponDetailDTOList = appOrderDetailDTO.getCouponDetailDTOList();
            if(couponDetailDTOList!=null){
                if(userServicePackageDTOList==null){
                    userServicePackageDTOList = new ArrayList<>();
                }
                for (CouponDetailDTO detailDTO : couponDetailDTOList) {
                    providerSet.add(detailDTO.getRightProvider());
                    UserServicePackageDTO userServicePackageDTO = new UserServicePackageDTO();
                    userServicePackageDTO.setRecordId(detailDTO.getRecordId());
                    userServicePackageDTO.setServicePackageConfigId(detailDTO.getServicePackageConfigId());
                    userServicePackageDTO.setServicePackageName(detailDTO.getServicePackageName());
                    userServicePackageDTO.setUserPin(detailDTO.getUserPin());
                    if(detailDTO.getStatus()!=null ){
                        if(detailDTO.getStatus()-1==0){
                            userServicePackageDTO.setStatus(coupponStatusToStatus(detailDTO.getCouponStatus()));
                        }else{
                            userServicePackageDTO.setStatus(StatusToStatus(detailDTO.getStatus()));
                        }
                    }else{
                        userServicePackageDTO.setStatus(coupponStatusToStatus(detailDTO.getCouponStatus()));
                    }
                    userServicePackageDTO.setServiceBegin(detailDTO.getCouponBegin());
                    userServicePackageDTO.setServiceEnd(detailDTO.getCouponEnd());
                    userServicePackageDTO.setEnterpriseId(detailDTO.getEnterpriseId());
                    userServicePackageDTO.setEnterpriseName(detailDTO.getEnterpriseName());
                    userServicePackageDTO.setRecordIdStr(detailDTO.getRecordId()+"");
                    userServicePackageDTO.setOrderId(diagInfo.getOrderId());
                    userServicePackageDTO.setSkuNo(detailDTO.getSkuNo());
                    userServicePackageDTO.setCoupon(detailDTO.getCoupon());
                    userServicePackageDTO.setRightProvider(detailDTO.getRightProvider());
                    userServicePackageDTO.setExtendsInfo("");
                    userServicePackageDTO.setSkipTip(detailDTO.getSkipTip());
                    userServicePackageDTO.setDescription(detailDTO.getDescription());
                    //家医个人版url从后台下发
                    String string = detailDTO.getTwoLevelCategory() == null ? null : detailDTO.getTwoLevelCategory().toString();
                    String provider = detailDTO.getRightProvider() == null ? null : detailDTO.getRightProvider().toString();
                    Boolean hasUccConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_TWOLEVELCATEGOR_LIST, string);
                    Boolean hasProviderConfigByValue = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.JDHAPP_FAMILYDOCTOR_PERSONAGE_URL_PROVIDER_LIST, provider);
                    if(DiagOrderConstants.SERVICE_PACKAGE_FAMILYDOCTOR_PERSONAGE_PROVIDER.equals(detailDTO.getRightProvider())
                            || hasUccConfigByValue || hasProviderConfigByValue){
                        JSONObject extendsInfo = new JSONObject();
                        String urlParam = getJDHAppFamilyDoctorPersonageUrl(detailDTO.getRecordId(),detailDTO.getSkuNo(),detailDTO.getCoupon(),diagInfo.getOrderId());
                        extendsInfo.put("url",urlParam);
                        //履约方式：1、兑换码、2直冲
                        extendsInfo.put("performanceType",1);
                        if(     StringUtil.isBlank(detailDTO.getUserPin()) ||
                                diagInfo.getUserPin().equals(detailDTO.getUserPin())
                                ){
                            extendsInfo.put("isUser",1);
                        }else{
                            extendsInfo.put("isUser",0);
                        }
                        userServicePackageDTO.setExtendsInfo(extendsInfo.toJSONString());
                    }
                    showMyServiceJumpUrl = showMyServiceJumpUrl + (detailDTO.getIsShowMyService() == null ? 0 : detailDTO.getIsShowMyService());
                    rpcSkuIdList.add(detailDTO.getSkuNo());
                    userServicePackageDTOList.add(userServicePackageDTO);
                }
            }
            if (showMyServiceJumpUrl > 0) {
                String myServiceJumpUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ORDER_PAGE_MY_SERVICE_JUMP_URL, "");
                familyCardOrderDetailDTO.setMyServiceJumpUrl(myServiceJumpUrl);
            }

            familyCardOrderDetailDTO.setUserServicePackageDTOList(userServicePackageDTOList);
        }
        //二、问诊权益摘要信息，（不包含userServicePackageDTOList中的权益，根据SkuId和BeneficialProvider进行过滤）
        List<UserBeneficialSummaryInfoDTO> userBeneficialSummaryInfoDTOList = userAccountForAppExportServiceRpc.queryDiagBeneficialByOrderES(diagInfo.getUserPin(), diagInfo.getOrderId());
        logger.info("FamilyDoctorRemoteService-->queryDiagBeneficialByOrderES,userBeneficialSummaryInfoDTOList={}", JsonUtil.toJSONString(userBeneficialSummaryInfoDTOList));
        if(CollectionUtil.isNotEmpty(userBeneficialSummaryInfoDTOList)){
            List<UserBeneficialSummaryInfoPCDTO> userBeneficialSummaryInfoDTOS = new ArrayList<>();
            String beneficialOperationConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_OPERATION_CONFIG, "{}");
            Map<Integer, JSONObject> beneficialOperationMap = JSONObject.parseObject(beneficialOperationConfig, Map.class);

            for(UserBeneficialSummaryInfoDTO userBeneficialSummaryInfoDTO : userBeneficialSummaryInfoDTOList){
                // 如果userBeneficialSummaryInfoDTO的skuID在rpcSkuIDList里面，则排除这个userBeneficialSummaryInfoDTO
                if (rpcSkuIdList.contains(userBeneficialSummaryInfoDTO.getSkuId())){
                    continue;
                }
                if(providerSet.contains(userBeneficialSummaryInfoDTO.getBeneficialProvider())){
                    continue;
                }
                UserBeneficialSummaryInfoPCDTO userBeneficialSummaryInfoDTO1 = new UserBeneficialSummaryInfoPCDTO();
                BeanUtil.copyProperties(userBeneficialSummaryInfoDTO, userBeneficialSummaryInfoDTO1);
                addRid(diagInfo.getUserPin(), userBeneficialSummaryInfoDTO1);
                //设置权益使用显示属性
                setBeneficialOperation(userBeneficialSummaryInfoDTO1, beneficialOperationMap, nethpDiagDetailByOrderId);
                userBeneficialSummaryInfoDTOS.add(userBeneficialSummaryInfoDTO1);
            }
            familyCardOrderDetailDTO.setUserBeneficialSummaryInfoDTOS(userBeneficialSummaryInfoDTOS);
        }

        //三、pageSupport,我的服务链接,暂未启用
        Object pageSupport = buildPageSupport(diagInfo);
        familyCardOrderDetailDTO.setPageSupport(pageSupport);


        return familyCardOrderDetailDTO;
    }

    private FamilyCardOrderDetailDTO buildJinglianOrderDetailDTO(DiagDetailDTO diagDetailDTO, List<NethpOrderSku> nethpOrderSkus) {
        DiagInfoDTO diagInfo = diagDetailDTO.getDiagInfoDTO();
        FamilyCardOrderDetailDTO familyCardOrderDetailDTO = new FamilyCardOrderDetailDTO();
        //设置问诊单基本信息与sku信息
        setDiagInfoAndSku(familyCardOrderDetailDTO, diagDetailDTO, nethpOrderSkus);
        //设置默认服务包类型
        familyCardOrderDetailDTO.setServiceTypeString("课程");
        familyCardOrderDetailDTO.getExtendMap().put("isJinglianOrder", true);
        return familyCardOrderDetailDTO;
    }

    private String getJDHAppFamilyDoctorPersonageUrl(Long recordId, Long skuNo, String coupon, Long orderId) {
        String urlParam = "";
        JSONObject backUrlJsonData = new JSONObject();
        backUrlJsonData.put("category","jump");
        backUrlJsonData.put("des","familyDoctorActivation");
        backUrlJsonData.put("userServicePackageId",recordId);
        backUrlJsonData.put("skuId",skuNo);
        backUrlJsonData.put("couponCode",coupon);
        backUrlJsonData.put("orderId",orderId);
        backUrlJsonData.put("sceneCode","1521");
        try {
            urlParam+=URLEncoder.encode("openApp.jdHealth://virtual?params="+backUrlJsonData.toJSONString(),"utf-8");
        } catch (UnsupportedEncodingException e) {
            logger.error("FamilyDoctorRemoteService-->queryOwnBeneficialsByOrderId,backUrlJsonData:{}",backUrlJsonData.toJSONString(),e);
        }
        return urlParam;
    }

    /**
     * 添加 rid
     * @param userPin
     * @param userBeneficialSummaryInfoDTO
     */
    private void addRid(String userPin, UserBeneficialSummaryInfoPCDTO userBeneficialSummaryInfoDTO) {
        try {
            Integer beneficialProvider = userBeneficialSummaryInfoDTO.getBeneficialProvider();
            // 只处理慢病的
            if (BeneficialProviderEnum.JD_CHRONIC_DISEASES_BLOOD_SUGAR.getCode().equals(beneficialProvider) ||
                    BeneficialProviderEnum.JD_CHRONIC_DISEASES_BLOOD_PRESSURE.getCode().equals(beneficialProvider)) {
                String ruleKey9 = DongDongSIdUtil.genGidRuleKey9(userPin, userBeneficialSummaryInfoDTO.getBeneficialId(), SID_STYLE_GROUP_RIGHTSID_AND_USERPIN);
                List<String> rules = new ArrayList<>();
                rules.add(ruleKey9);
                Map<String, String> result = dongDongMessageExportRpc.queryByRkeys(rules);
                if (result == null || result.isEmpty()) {
                    return;
                }
                String sid = result.get(ruleKey9);
                if (StringUtil.isNotBlank(sid)) {
                    //查询会话信息
                    List<CurrentContentDTO> contentDTOS = imCurrentService.queryPatientNewMessage(userPin, new ArrayList<>(result.values()));
                    if (CollectionUtil.isEmpty(contentDTOS)) {
                        return;
                    }
                    CurrentContentDTO currentContentDTO = contentDTOS.get(0);
                    if (currentContentDTO == null) {
                        return;
                    }
                    userBeneficialSummaryInfoDTO.setRid(currentContentDTO.getRelationId());
                }

            }

        } catch (Exception e) {
            logger.info("FamilyDoctorServiceImpl-->addRid ignore", e);
        }

    }

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=320735358
     * @param orderId
     * @param userPin
     * @param nethpOrderSkus
     * @return
     */
    private AppOrderDetailDTO queryServicePackageListByOrder(Long orderId,String userPin,List<NethpOrderSku> nethpOrderSkus) {

        // 查询建管权益
        OrderQueryParam orderQueryParam = new OrderQueryParam();
        orderQueryParam.setPin(userPin);
        orderQueryParam.setOrderId(orderId);
        List<Long> skuIdList = new ArrayList<>();
        for (NethpOrderSku orderSkus : nethpOrderSkus) {
            skuIdList.add(orderSkus.getSkuId());
        }
        orderQueryParam.setSkus(skuIdList);
        logger.info("FamilyDoctorServiceImpl-->queryServicePackageListByOrder,orderQueryParam={}", JsonUtil.toJSONString(orderQueryParam));
        JsfResult<AppOrderDetailDTO> jsfResult = orderFulfilApiService.queryOrderDetailByOrder(orderQueryParam);
        logger.info("FamilyDoctorServiceImpl-->queryServicePackageListByOrder,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null){
            return null;
        }
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }

    /**
     * 状态转化
     *
     * @param diagInfo  问诊单信息
     * @return          状态枚举
     */
    private Integer convertDiagnoseStatus(DiagInfoDTO diagInfo) {
        logger.info("FamilyDoctorServiceImpl-->convertDiagnoseStatus,familyCardOrderDetailDTO={}", JsonUtil.toJSONString(diagInfo));
        Integer cancelStatus = diagInfo.getCancelStatus();
        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        Integer payStatus = diagInfo.getPayStatus();
        //问诊中
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus )
                && JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus().equals(diagnoseStatus)
                ) {
            return JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus();
        }
        //已完成
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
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
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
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
     * 主站家医服务包问诊单状态转化
     * @param diagInfo
     * @return
     */
    private Integer convertDiagnoseStatusFass(DiagInfoDTO diagInfo) {
        Map param = new HashMap<String,Object>();
        param.put("diagInfo",diagInfo);
        Integer diagStatus = (Integer)vegaService.getData("FamilyCardGetDiagnoseStatus", param);
        logger.info("FamilyDoctorServiceImpl vegaService.getData diagStatus:{}",diagStatus);
        return diagStatus;
    }

    /**
     * 设置权益使用显示属性
     * @param userBeneficialSummaryInfo
     * @param beneficialOperationMap
     */
    private void setBeneficialOperation(UserBeneficialSummaryInfoPCDTO userBeneficialSummaryInfo, Map<Integer, JSONObject> beneficialOperationMap, DiagDetailDTO nethpDiagDetailByOrderId) {
        try {
            if (beneficialOperationMap == null || beneficialOperationMap.isEmpty()) {
                return;
            }

            /**
             * 通过beneficialType 获取权益跳转地址
             */
            JSONObject operationConfigJson = beneficialOperationMap.get(userBeneficialSummaryInfo.getBeneficialType());
            UserBeneficialOperationConfigDTO userBeneficialOperationConfig = JSONObject.toJavaObject(operationConfigJson, UserBeneficialOperationConfigDTO.class);

            /**
             * 权益类跳转地址问题：后端返回链接了 就跳后端返的链接 没返时 前端根据逻辑判断进入哪些页面
             */
            if (userBeneficialOperationConfig == null) {
                return;
            }
            //判断权益是否有绑定医生，设置对应的跳转链接
            String jumpUrl = "";
            if (userBeneficialSummaryInfo.getRelationId() == null) {
                jumpUrl = userBeneficialOperationConfig.getNoRelationDoctorjumpUrl();
            } else {
                jumpUrl = userBeneficialOperationConfig.getHasRelationDoctorjumpUrl();
            }
            logger.info("FamilyDoctorServiceImpl->setBeneficialOperation,jumpUrl:{} ", jumpUrl);
            //将对象转换为map
            Map<String, Object> beneficialMap = objectToMap(userBeneficialSummaryInfo);
            if(nethpDiagDetailByOrderId != null && nethpDiagDetailByOrderId.getDiagInfoDTO() != null) {
                beneficialMap.put("orderId", nethpDiagDetailByOrderId.getDiagInfoDTO().getOrderId());
            }
            logger.info("FamilyDoctorServiceImpl->setBeneficialOperation,beneficialMap:{} ", JsonUtil.toJSONString(beneficialMap));
            //解析跳转url
            String operationUrl = analysisUrlParam(beneficialMap, jumpUrl);
            logger.info("FamilyDoctorServiceImpl->setBeneficialOperation,operationUrl:{} ", operationUrl);
            userBeneficialSummaryInfo.setJumpUrl(operationUrl);
            userBeneficialSummaryInfo.setOperationButtonName(userBeneficialOperationConfig.getOperationButtonName());
        } catch (Exception e) {
            logger.error("FamilyDoctorServiceImpl->setBeneficialOperation,设置权益跳转操作信息失败, ", e);
        }
    }

    /**
     * 将Object对象里面的属性和值转化成Map对象
     *
     * @param obj
     * @return
     * @throws IllegalAccessException
     */
    private Map<String, Object> objectToMap(Object obj) throws IllegalAccessException {
        Map<String, Object> map = new HashMap<String,Object>();
        Class<?> clazz = obj.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            String fieldName = field.getName();
            map.put(fieldName, field.get(obj));
        }
        return map;
    }

    /**
     * url参数解析拼接
     * @param beneficialMap
     * @param jumpUrl
     * @return
     */
    private String analysisUrlParam(Map<String, Object> beneficialMap, String jumpUrl) {
        if (StringUtil.hasBlank(jumpUrl)) {
            return "";
        }
        //如果url中不包含“?”,直接返回原值
        if (jumpUrl.indexOf("?") < 0) {
            return jumpUrl;
        }
        String[] urls = jumpUrl.split("\\?");
        //如果url中“?”符号后无字符,返回分割后第一段字符串
        if (urls.length == 1) {
            return urls[0];
        }
        String urlParam = urls[1];
        for (Map.Entry<String, Object> entry : beneficialMap.entrySet()) {
            //如果参数中不包含当前字段，直接跳过
            if (urlParam.indexOf("{" + entry.getKey() + "}") < 0) {
                continue;
            }
            //如果参数中包含的字段为空，返回空
            if (entry.getValue() == null) {
                return "";
            }
            urlParam = urlParam.replaceAll("\\{" + entry.getKey() + "}", entry.getValue().toString());
        }
        logger.info("FamilyDoctorServiceImpl->analysisUrlParam,urlParam:{} ", urlParam);
        return urls[0] + "?" + urlParam;
    }

    /**
     *
     *
     * 兑换码状态
     *
     * (0,"产码中"),——3
     * (1, "已兑换"),——1
     * (2, "待兑换"),——4
     * (3, "已过期"),——2
     * (4, "已冻结"),——6
     * (5, "已作废"),——5
     * (7, "产码失败"),——5
     * coupponStatus 转前端status
     * 1、跳服务包页面
     * 2、再次购买（已过期）
     * 3、本页刷新
     * 4、跳兑换页面
     * 5、再次购买（已作废）
     * 6、在此购买（已冻结）
     * @param status
     * @return
     */
    private Integer coupponStatusToStatus(Integer status){
        switch (status){
            case 0:return 3;
            case 1:return 1;
            case 2:return 4;
            case 3:return 2;
            case 4:return 6;
            case 5:return 5;
            case 7:return 7;
        }
        return 3;
    }

    /**
     * 直冲权益包跳转逻辑
     * @param status 健管服务包上的状态 1未过期、2已过期、3已作废(已退款)、4待生效、5已用完
     * @return 返回给前端的状态码 1:服务中,2:已过期,3:产码中,4:待兑换,5:已作废,6:已冻结,7:产码失败(其中1和4又被前端转为已生效)
     */
    private Integer StatusToStatus(Integer status){
        switch (status){
            case 1:return 1;
            case 2:return 2;
            case 3:return 5;
            case 5:return 1;
        }
        return 1;
    }

    /**
     * 设置问诊单基本信息、sku信息
     * @param familyCardOrderDetailDTO 详情页对象
     * @param nethpOrderSkus sku信息
     */
    private void setDiagInfoAndSku(FamilyCardOrderDetailDTO familyCardOrderDetailDTO, DiagDetailDTO nethpDiagDetailByOrderId, List<NethpOrderSku> nethpOrderSkus){
        DiagExtendsInfoDTO extendsInfo = nethpDiagDetailByOrderId.getDiagExtendsInfoDTO();
        DiagInfoDTO diagInfo = nethpDiagDetailByOrderId.getDiagInfoDTO();
        familyCardOrderDetailDTO.setOrderId(diagInfo.getOrderId());
        familyCardOrderDetailDTO.setDiagId(diagInfo.getPlatformDiagId());
        familyCardOrderDetailDTO.setDiagType(diagInfo.getDiagType());
        //设置问诊单类型
        Boolean fassSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.ORDER_DETAIL_PASS_SWITCH,true);
        if(fassSwitch){
            familyCardOrderDetailDTO.setDiagStuts(convertDiagnoseStatusFass(diagInfo));
        }else {
            familyCardOrderDetailDTO.setDiagStuts(convertDiagnoseStatus(diagInfo));
        }

        familyCardOrderDetailDTO.setOrderTime(diagInfo.getOrderTime());
        //前端直接取的orderTime，页面展示成了时间戳，所以给前端返回string类型的下单时间
        familyCardOrderDetailDTO.setOrderTimeString(diagInfo.getOrderTime() != null ? DateFormatUtils.format(diagInfo.getOrderTime(), TimeUtil.DEFAULT_PATTERN) : null);
        familyCardOrderDetailDTO.setOrderSum(diagInfo.getOrderSum());
        familyCardOrderDetailDTO.setOrderDueSum(diagInfo.getOrderDueSum());
        familyCardOrderDetailDTO.setCouponSum(extendsInfo.getCouponSum());
        //InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
        //familyCardOrderDetailDTO.setBusinessScene(innerBusinessData.getBusinessScene());
        //SKU信息
        List<FamilyCardOrderDetailSkuDTO> familyCardOrderDetailSkuDTOList = new ArrayList<>();
        for(NethpOrderSku nethpOrderSku : nethpOrderSkus){
            FamilyCardOrderDetailSkuDTO familyCardOrderDetailSkuDTO = new FamilyCardOrderDetailSkuDTO();
            familyCardOrderDetailSkuDTO.setSkuId(nethpOrderSku.getSkuId());
            familyCardOrderDetailSkuDTO.setSkuName(nethpOrderSku.getSkuName());
            familyCardOrderDetailSkuDTO.setSkuImage(nethpOrderSku.getSkuImage());
            familyCardOrderDetailSkuDTO.setBuyNum(nethpOrderSku.getBuyNum());
            familyCardOrderDetailSkuDTO.setPayPrice(nethpOrderSku.getPayPrice());

            familyCardOrderDetailSkuDTOList.add(familyCardOrderDetailSkuDTO);
        }
        familyCardOrderDetailDTO.setFamilyCardOrderDetailSkuDTOList(familyCardOrderDetailSkuDTOList);
        //价格展示处理
        familyCardOrderDetailDTO.setPriceList(cardOrderManagePrice(nethpDiagDetailByOrderId.getDiagInfoDTO(),nethpDiagDetailByOrderId.getDiagExtendsInfoDTO()));
    }

    private List<PriceDTO> cardOrderManagePrice(DiagInfoDTO nethpDiagInfo, DiagExtendsInfoDTO nethpDiagExtendsInfo) {
        List<PriceDTO> priceList = new ArrayList<>();
        //订单金额=订单原价
        if (nethpDiagInfo != null){
            PriceDTO dto = new PriceDTO("订单金额","","￥",nethpDiagInfo.getOrderDueSum(), "dingDanJinE");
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
                    PriceDTO dto = new PriceDTO(couponName,"-","￥",simpleRxCouponDto.getDiscount(), "youHuiJianMian");
                    priceList.add(dto);
                }
            }
        }

        //支付优惠=券后价-实付金额
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
        if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
            // 用减去优惠券后的金额减去最终支付金额,剩下的就是支付扣减金额
            BigDecimal subtract = nethpDiagInfo.getOrderSum().subtract(innerBusinessData.getPrice());
            // 支付扣减金额是否大于0
            if(BigDecimal.ZERO.compareTo(subtract)<0){
                PriceDTO dto = new PriceDTO("支付优惠","-","￥",subtract, "zhiFuYouHui");
                priceList.add(dto);
            }
        }
        //应付款=结算金额
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(nethpDiagInfo.getPayStatus())){
            BigDecimal orderDueSum = nethpDiagInfo.getOrderSum();
            PriceDTO dto = new PriceDTO("应付款","","￥",orderDueSum, "yingFuKuan");
            priceList.add(dto);
        }else {
            //实付款
            BigDecimal orderSum = nethpDiagInfo.getOrderSum();
            if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getPrice())){
                orderSum = innerBusinessData.getPrice();
            }
            PriceDTO dto = new PriceDTO("实付款","","￥",orderSum, "shiFuKuan");
            priceList.add(dto);
        }
        return priceList;
    }

    /**
     * 查询订单sku信息
     * @param diagId 问诊单ID
     * @param userPin 用户pin
     * @return sku集合
     */
    private List<NethpOrderSku> queryOrderSku(Long diagId, String userPin) {
        if (diagId == null || StringUtil.isBlank(userPin)) {
            return new ArrayList<>();
        }
        List<NethpOrderSku>  skuList = new ArrayList<>();
        List<DiagOrderSkuDTO> diagOrderSkuDTOS = new ArrayList<>();
        QueryDiagOrderSkuListParam queryDiagOrderSkuListParam = new QueryDiagOrderSkuListParam();
        queryDiagOrderSkuListParam.setDiagId(diagId);
        queryDiagOrderSkuListParam.setUserPin(userPin);
        try {
            diagOrderSkuDTOS = diagOrderSkuExportRpc.queryDiagOrderSkuList(queryDiagOrderSkuListParam);
        } catch (Throwable t) {
            logger.error("DiagOrderSkuExportRpcImpl-->queryOrderSku error ", t);
        }
        if (CollectionUtil.isEmpty(diagOrderSkuDTOS)) {
            return new ArrayList<>();
        }
        for (DiagOrderSkuDTO diagOrderSkuDTO : diagOrderSkuDTOS) {
            NethpOrderSku orderSku = new NethpOrderSku();
            BeanUtil.copyProperties(diagOrderSkuDTO, orderSku);
            skuList.add(orderSku);
        }
        return skuList;
    }



    /**
     * pageSupport
     * @param diagInfo
     * @return
     */
    private Object buildPageSupport(DiagInfoDTO diagInfo) {
        PageSupportParamDTO pageSupportParamDTO = new PageSupportParamDTO();
        pageSupportParamDTO.setPin(diagInfo.getUserPin());
        pageSupportParamDTO.setPageId(PageSupportConstant.DIAG_LONG_IMAGE_TEXT_SCENE_PAGE_ID);
        Map<String, Object> params = new HashMap<>();
        params.put("diagId", diagInfo.getPlatformDiagId());
        params.put("orderId", diagInfo.getOrderId());
        //因为已经这里查询了diagInfo，所以直接使用diagInfo，不需要初始化
        params.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, diagInfo);
        if(diagInfo.getInnerBusinessDataInfo() != null) {
            params.put(PageSupportConstant.CONTEXT_PARAM_INNER_BUSINESS_DATA, diagInfo.getInnerBusinessDataInfo());
        }
        if(StringUtil.isNotBlank(diagInfo.getBusinessData())) {
            params.put(PageSupportConstant.CONTEXT_PARAM_BUSINESS_DATA, JsonUtil.parseObject(diagInfo.getBusinessData()));
        }
        pageSupportParamDTO.setParams(params);
        Object pageSupport = pageSupportService.pageSupport(pageSupportParamDTO);
        return pageSupport;
    }




}
