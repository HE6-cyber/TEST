package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.common.util.StringUtils;
import com.jd.health.management.platform.employee.export.dto.EmployeeRightItemRpcDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserRightItemStandardDTO;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserRightItemParam;
import com.jd.health.patient.dto.PatientExaminationDTO;
import com.jd.health.triage.api.domain.IntentResultBo;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.param.DiagInfoDTOParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.ActivityCouponInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.nethp.rx.doctor.export.dto.PatientDrugStockDTO;
import com.jd.nethp.rx.doctor.export.dto.PatientDrugStockDetailDTO;
import com.jd.nethp.rx.doctor.export.param.DoctorOperateSkuParam;
import com.jd.nethp.rx.doctor.export.param.queryPatientDrugStockParam;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.domain.FreeLimitConfig;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.enums.CouponTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallAppointStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallOnlineStatusEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.TradeBusinessException;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SignatureUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorStoreDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallStorePeriodDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallStoreVerifyDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.ExternalAssetDetail;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleExternalAsset;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SkuInfoParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.factory.DiagOrderServiceFactory;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.DoctorActiveBO;
import com.jd.newnethp.diag.front.center.service.patient.medicine.MedicineService;
import com.jd.newnethp.diag.front.center.service.patient.order.DiagOrderService;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PreSubmitOrderProcessService;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto.ProcessResult;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.cart.CartTradeServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientExaminationExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.PreDiagConfigurationDataExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.IntentRecognitionServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.Lz4Util;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagSumDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShoppingCartParamDTO;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagBaseInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.coupon.DiagOrderCouponDetail;
import com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.DiagLimitInnerData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.ServiceFeeDetail;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.ServiceFeeItemDTO;
import com.jd.newnethp.trade.center.export.core.dto.submit.DiagOrderSubmitDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.*;
import com.jd.newnethp.trade.center.export.core.param.CartAddParam;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.vega.core.source.SourceManager;
import com.jd.newnethp.vega.core.source.SourceRequest;
import com.jd.newnethp.vega.core.source.SourceResponse;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.coupon.PlusCouponDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeItemDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 请填写类的描述
 *
 * @author yinqikuo
 * @date 2020-10-20 18:47
 */
@Service
public class DiagOrderServiceImpl implements DiagOrderService {
    /**
     * 日志工具
     */
    private static final Logger logger = LoggerFactory.getLogger(DiagOrderServiceImpl.class);

    /**
     * SubmitDiagExport Rpc
     */
    @Autowired
    private SubmitDiagExportRpc submitDiagExportRpc;


    /**
     * orderServiceRpc
     */
    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private ProductAdviseService productAdviseService;

    @Autowired
    private MyRightsService myRightsService;

    @Autowired
    private ProductInfoRpc productInfoRpc;

    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;

    /**
     * 优惠券接口
     */
    @Autowired
    CouponInfoService couponInfoService;

    @Autowired
    private PreDiagConfigurationDataExportRpc preDiagConfigurationDataExportRpc;

    /**
     * 门诊大厅服务
     */
    @Autowired
    private PatientHallService patientHallService;
    /**
     * 门诊大厅服务
     */
    @Autowired
    private PatientHallDoctorScheduleService patientHallDoctorScheduleService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;


    @Autowired
    private DiagOrderServiceFactory diagOrderServiceFactory;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;


    @Autowired
    private AssignControlExportRpc assignControlExportRpc;
    @Autowired
    private PatientExaminationExportServiceRpc patientExaminationExportServiceRpc;
    @Autowired
    private RightItemRecordExportServiceRpc rightItemRecordExportServiceRpc;

    @Autowired
    private OrderListService orderListService;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private ImMessageExportRpc imMessageExportRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;


    /**
     * intentIdentificationExportRpc
     */
    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Autowired
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;

    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Autowired
    private IntentRecognitionServiceRpc intentRecognitionServiceRpc;

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private CartTradeServiceRpc cartTradeServiceRpc;

    @Autowired
    private VegaService vegaService;


    @Autowired
    private SourceManager sourceManager;

    /**
     * seo提单标识
     */
    private static final String SEO_TAG = "1";

    /**
     * seo订单统一source
     */
    private static final Integer SEO_DIAG_SOURCE = 39;

    /**
     * SEO提单需要处理的场景，{businessScene-source}
     */
    private static final Set<String> SEO_DIAG_SET = new HashSet<>();

    static {
        SEO_DIAG_SET.add("14-1");//专家团队
        SEO_DIAG_SET.add("37-1");//极速电话
        SEO_DIAG_SET.add("37-9");//极速电话
        SEO_DIAG_SET.add("65-1");//义诊图文问诊
        SEO_DIAG_SET.add("66-1");//义诊预约电话
        SEO_DIAG_SET.add("67-1");//定向普通图文问诊
        SEO_DIAG_SET.add("68-1");//定向普通电话问诊
        SEO_DIAG_SET.add("69-1");//定向普通视频问诊
        SEO_DIAG_SET.add("70-1");//私人医生问诊
        SEO_DIAG_SET.add("114-1");//普通极速图文
        SEO_DIAG_SET.add("114-9");//普通极速图文
        SEO_DIAG_SET.add("115-1");//京医速诊
        SEO_DIAG_SET.add("115-9");//京医速诊
        SEO_DIAG_SET.add("127-1");//限次图文
        SEO_DIAG_SET.add("128-1");//图文追问
        SEO_DIAG_SET.add("217-1");//追问包
    }

    /**
     * 交易通用下单
     *
     * @param diagOrderParam
     * @return
     */
    @Override
    public com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam) {
        logger.info("DiagOrderServiceImpl-->submitOrder,param:{}", JsonUtil.toJSONString(diagOrderParam));
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO diagOrderSubmitResult = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO();
        com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param = new com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam();

        //看预问诊的场景值是否和提单的场景值匹配
        this.submitOrderCheckSceneMatching(diagOrderParam);
        //补充是否为夜间信息
        this.addDayAndNightInfo(diagOrderParam);
        //校验新冠药品库存
        this.checkCovid19DrugStock(diagOrderParam);
        //检测信息获取分诊科室、主诉、图片
        this.buildDiagOrderParamScreen(diagOrderParam);
        // 通过提单场景值或者提单来源执行提单预处理逻辑
        String serviceName = null;
        if(Objects.nonNull(diagOrderParam.getBusinessScene()) && Objects.nonNull(SubmitOrderBusinessSceneEnum.fromScenen(diagOrderParam.getBusinessScene()))){
            serviceName = SubmitOrderBusinessSceneEnum.fromScenen(diagOrderParam.getBusinessScene()).getCode();
        } else if (Objects.nonNull(diagOrderParam.getSubmitOrderSource())) {
            serviceName = diagOrderParam.getSubmitOrderSource();
        }
        PreSubmitOrderProcessService preSubmitOrderProcessService = diagOrderServiceFactory.router(serviceName);
        if (Objects.nonNull(preSubmitOrderProcessService)) {
            ProcessResult result = preSubmitOrderProcessService.preSubmitOrderProcess(diagOrderParam);
            if (!result.isResult()) {
                throw new BusinessException(result.getErrorCode());
            }
        }

        //初始化分诊数据
        this.diagTriageInit(diagOrderParam);
        //query信息
        buildBusinessData(diagOrderParam);
        // 单病种闭环
        if (String.valueOf(FrontConstant.SINGLE_DISEASE_CLOSED_LOOP).equals(diagOrderParam.getBusinessScene())) {
            if (judgePageJump(diagOrderParam, diagOrderSubmitResult)) {
                return diagOrderSubmitResult;
            }
            careCenterIdInit(diagOrderParam);
        }
        //特殊场景处理
        if("1".equals(diagOrderParam.getBusinessScene())||"154".equals(diagOrderParam.getBusinessScene())
          || "307".equals(diagOrderParam.getBusinessScene())){
            reportInit(diagOrderParam);
        }
        //云影像
        if("202".equals(diagOrderParam.getBusinessScene())){
            reportVideoInit(diagOrderParam);
        }
        // 药诊店
        if ("93".equals(diagOrderParam.getBusinessScene())) {
            drugShopInit(diagOrderParam);
        }
        // 店送
        if ("92".equals(diagOrderParam.getBusinessScene())) {
            drugShopDeliveryInit(diagOrderParam);
        }

        if ("100".equals(diagOrderParam.getBusinessScene()) || "176".equals(diagOrderParam.getBusinessScene())) {
            drugRxInit(diagOrderParam);
        }

        //送锦旗
        if ("446".equals(diagOrderParam.getBusinessScene())) {
            checkSensitiveWords(diagOrderParam.getDiseaseDesc());
        }


        // 虚拟资产兑换权益
        String paramExtendDataStr = Objects.toString(diagOrderParam.getParamExtendData(),"{}");
        JSONObject paramExtendData = JsonUtil.parseObject(paramExtendDataStr);


        //虚拟资产处理封装 根据传入标记判断走心逻辑



        //虚拟资产处理封装 根据传入标记判断走心逻辑
        if (Objects.nonNull(paramExtendData) && paramExtendData.containsKey("selectCouponList")
                && CollectionUtil.isNotEmpty(paramExtendData.getJSONArray("selectCouponList"))) {
            //活动券（医生、平台）、plus券、京东优惠券同一数据结构 数据处理
            canUseCouponAssetHandle(paramExtendData,diagOrderParam);
        } else {


            boolean plusAssetExchange = false;

            //老逻辑判断
            if (!Objects.isNull(paramExtendData) && paramExtendData.containsKey("assetExchange")
                    && paramExtendData.getBoolean("assetExchange")) {
                plusAssetExchange = true;
            }

            //新流程
            if(!Objects.isNull(paramExtendData) && BooleanUtils.toBoolean(paramExtendData.getBoolean("plusAssetExchange"))){
                plusAssetExchange = true;
            }

            if(plusAssetExchange){
                String plusBeneficialId = paramExtendData.getString("plusBeneficialId");
                if(org.apache.commons.lang3.StringUtils.isBlank(plusBeneficialId)){

                    throw new RuntimeException("plusBeneficialId 缺失");
                }

                SimpleExternalAsset asset =  new SimpleExternalAsset();
                asset.setAssetType(10001); // plus权益抵扣金额
                asset.setAssetProvider("JDH");
                asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
                Map<String, String> extMap = new HashMap<>();
                extMap.put("beneficialId", plusBeneficialId);
                asset.setExtMap(extMap);

                ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
                if(externalAssetDetail == null){
                    // 这里不传asset的金额, 由trade去确认
                    externalAssetDetail = new ExternalAssetDetail();
                }
                if(externalAssetDetail.getSimpleExternalAssets() == null){
                    externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
                }

                externalAssetDetail.getSimpleExternalAssets().add(asset);
                diagOrderParam.setExternalAssetDetail(externalAssetDetail);
            }

            String privateDomainExclusiveDoctorDiscountAmount = paramExtendData.getString("exclusiveDiscountDoctorAmount");
            if(StringUtils.isNotBlank(privateDomainExclusiveDoctorDiscountAmount)){
                String privateDomainDiscountUuid = paramExtendData.getString("exclusiveDiscountUuid");


                SimpleExternalAsset asset =  new SimpleExternalAsset();
                asset.setAssetType(10002);
                asset.setAssetProvider("JDH");
                asset.setAmount(new BigDecimal(privateDomainExclusiveDoctorDiscountAmount));
                asset.setCurrentUsedAmount(new BigDecimal(privateDomainExclusiveDoctorDiscountAmount));
                asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
                asset.setSkuId(diagOrderParam.getProductId());

                Map<String, String> extMap = new HashMap<>();
                extMap.put("exclusiveDiscountUuid", privateDomainDiscountUuid);
                asset.setExtMap(extMap);

                ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
                if(externalAssetDetail == null){
                    // 这里不传asset的金额, 由trade去确认
                    externalAssetDetail = new ExternalAssetDetail();
                }
                if(externalAssetDetail.getSimpleExternalAssets() == null){
                    externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
                }
                externalAssetDetail.getSimpleExternalAssets().add(asset);

                diagOrderParam.setExternalAssetDetail(externalAssetDetail);
            }

            String privateDomainExclusivePlatformDiscountAmount = paramExtendData.getString("exclusiveDiscountPlatformAmount");
            if(StringUtils.isNotBlank(privateDomainExclusivePlatformDiscountAmount)){
                String privateDomainDiscountUuid = paramExtendData.getString("exclusiveDiscountUuid");
                SimpleExternalAsset asset =  new SimpleExternalAsset();
                asset.setAssetType(10003);
                asset.setAssetProvider("JDH");
                asset.setAmount(new BigDecimal(privateDomainExclusivePlatformDiscountAmount));
                asset.setCurrentUsedAmount(new BigDecimal(privateDomainExclusivePlatformDiscountAmount));
                asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
                asset.setSkuId(diagOrderParam.getProductId());

                Map<String, String> extMap = new HashMap<>();
                extMap.put("exclusiveDiscountUuid", privateDomainDiscountUuid);
                asset.setExtMap(extMap);

                ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();

                if(externalAssetDetail == null){
                    // 这里不传asset的金额, 由trade去确认
                    externalAssetDetail = new ExternalAssetDetail();
                }
                if(externalAssetDetail.getSimpleExternalAssets() == null){
                    externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
                }
                externalAssetDetail.getSimpleExternalAssets().add(asset);

                diagOrderParam.setExternalAssetDetail(externalAssetDetail);
            }


            //优惠券修正 - 线上未开
            this.fixDiagOrderCouponDetail(diagOrderParam);


            //有虚拟资产,不使用推荐优惠券
//        boolean hasAsset = Objects.nonNull(diagOrderParam.getExternalAssetDetail());
            //虚拟资产 或者到手价跳过 未加车调用智能选券逻辑
            boolean justRecommendCoupons = plusAssetExchange
                    || org.apache.commons.lang3.StringUtils.isNotBlank(privateDomainExclusiveDoctorDiscountAmount)
                    || org.apache.commons.lang3.StringUtils.isNotBlank(privateDomainExclusivePlatformDiscountAmount)
                    //是否使用了到手价，到手价以传入的优惠券信息为准
                    || isFinalPriceFlag(diagOrderParam);


            String businessSceneListStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AUTO_SELECT_COUPON_BUSINESS_SCENE_LIST, "");
            if (StringUtil.isNotBlank(businessSceneListStr)) {
                logger.info("DiagOrderServiceImpl->submitOrder->businessSceneListStr={}, businessScene={}", businessSceneListStr, diagOrderParam.getBusinessScene());
                List<String> businessSceneList = Lists.newArrayList(businessSceneListStr.split(","));
                if (businessSceneList.contains(diagOrderParam.getBusinessScene()) && !justRecommendCoupons) {
                    // 处理购物车
                    cartOperation(diagOrderParam);
                }
            }

        }



        //是否有平台立减
        boolean hasPlatformDeductionAssetExchange = BooleanUtils.toBoolean(paramExtendData.getBoolean("platformDeductionAssetExchange"));
        if(hasPlatformDeductionAssetExchange){
            String platformDeductionAssetAmount =  paramExtendData.getString("platformDeductionAssetAmount");
            String platformDeductionAssetUuid = paramExtendData.getString("platformDeductionAssetUuid");


            SimpleExternalAsset asset =  new SimpleExternalAsset();
            asset.setAssetType(612);
            asset.setAssetProvider("JD");
            asset.setAmount(new BigDecimal(platformDeductionAssetAmount));
            asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
            asset.setSkuId(diagOrderParam.getProductId());

            Map<String, String> extMap = new HashMap<>();
            extMap.put("platformDeductionAssetUuid", platformDeductionAssetUuid);
            asset.setExtMap(extMap);

            ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
            if(externalAssetDetail == null){
                // 这里不传asset的金额, 由trade去确认
                externalAssetDetail = new ExternalAssetDetail();
            }
            if(externalAssetDetail.getSimpleExternalAssets() == null){
                externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
            }
            externalAssetDetail.getSimpleExternalAssets().add(asset);

            diagOrderParam.setExternalAssetDetail(externalAssetDetail);
        }

        //平台加价
        String platformDeductionAssetExchange = paramExtendData.getString("platformServiceFeeAmount");
        if(org.apache.commons.lang3.StringUtils.isNotBlank(platformDeductionAssetExchange)){

            String platformServiceFeeUuid = paramExtendData.getString("platformServiceFeeUuid");

            BigDecimal platformDeductionAssetExchangeBigDecimal = new BigDecimal(platformDeductionAssetExchange);


            ServiceFeeDetail serviceFeeDetail = new ServiceFeeDetail();
            //当前只有一个,费用综合
            serviceFeeDetail.setServiceFeeSum(platformDeductionAssetExchangeBigDecimal);

            Map<String, String> extMap = new HashMap<>();
            extMap.put("platformServiceFeeUuid", platformServiceFeeUuid);

            ServiceFeeItemDTO serviceFeeItemDTO = new ServiceFeeItemDTO();
            serviceFeeItemDTO.setServiceFee(platformDeductionAssetExchangeBigDecimal);
            serviceFeeItemDTO.setServiceProvider("JDH");
            serviceFeeItemDTO.setServiceFeeType(10001);
            serviceFeeItemDTO.setExtMap(extMap);

            serviceFeeDetail.setServiceFeeItemList(Lists.newArrayList(serviceFeeItemDTO));
            //设置明细
            param.setServiceFeeDetail(serviceFeeDetail);
        }



        // 这里采用新的模式补充其他费用
        if (paramExtendData.containsKey("finalPriceSkuFeeDetailEncrypt")) {
            String finalPriceSkuFeeDetailStr = paramExtendData.getString("finalPriceSkuFeeDetailEncrypt");
            this.processFinalPriceSkuFeeDetail(finalPriceSkuFeeDetailStr, param);
        }



        // 门诊大厅,支付前校验号源
        if ("285".equals(diagOrderParam.getBusinessScene()) || "286".equals(diagOrderParam.getBusinessScene())) {
            verifyHallDoctorStore(diagOrderParam);
        }


        if(String.valueOf(FrontConstant.PATIENT_HALL_TEXT_SCENE).equals(diagOrderParam.getBusinessScene())){
            verifyHallActiveTime(diagOrderParam);
        }
        if (String.valueOf(FrontConstant.BUY_DRUG_RECOMMEND_DOCTOR_SCENE).equals(diagOrderParam.getBusinessScene())) {
            initFamousDoctorDiagParam(diagOrderParam);
        }

        if(FrontConstant.RECOMMENDED_SCENE.contains(diagOrderParam.getBusinessScene())){
            product(diagOrderParam,param);
        }

        if (FrontConstant.DRUG_SCENE.contains(diagOrderParam.getBusinessScene())) {
            drugProduct(diagOrderParam,param);
        }

        if("359".equals(diagOrderParam.getBusinessScene())){
            if(this.convenienReview(diagOrderParam,diagOrderSubmitResult)){
                return diagOrderSubmitResult;
            }
        }

        List<String> redisKey = new ArrayList<>();
        if("65".equals(diagOrderParam.getBusinessScene()) || "66".equals(diagOrderParam.getBusinessScene())){
            boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.ACTIVITY_ROUND_TIMES_SUBMIT_ORDER_SWITCH, diagOrderParam.getUserPin(), true);
            DoctorAllInfo doctorAllInfo = this.doctorBaseInfoService.getDoctorBySkuId(diagOrderParam.getProductId());
            this.freeLimit(diagOrderParam, redisKey, doctorAllInfo);
            if(!flag){
                logger.info("DiagOrderServiceImpl->submitOrder->旧的义诊轮次提单逻辑");
                param.setAbTestStatus(2);
            }
        }
        Boolean notNeedRx = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.NOT_NEED_RX_BUSINESSSSCENE, diagOrderParam.getBusinessScene());
        // 非医来源去掉需要开方标识
        if (notNeedRx) {
            logger.info("DiagOrderServiceImpl->submitOrder remove needRx userPin={}",diagOrderParam.getUserPin());
            diagOrderParam.setNeedRx(null);
        }

        List<String> businessSceneList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_BUSINESSSSCENE, String.class);
        if (businessSceneList.contains(diagOrderParam.getBusinessScene())) {
            logger.info("DiagOrderServiceImpl->submitOrder uugParamInit userPin={}", diagOrderParam.getUserPin());
            uugParamInit(diagOrderParam);
        }

        //随访服务 获取最新的sid
        if (BusinessSceneEnum.SURVEY_SKU.getType().toString().equals(diagOrderParam.getBusinessScene())){
            setLastSid(diagOrderParam);
        }

        //设置新冠标签
        if(this.isCovid19CallAiBusinessScene(diagOrderParam.getBusinessScene())){
            this.setCovid19Tags(diagOrderParam);
        }

        //ai意图识别判断是否购药单，如是，打needRx=1，如果入参中needRx已经是1了，就不用再调用ai意图识别了
        if(!Objects.equals(diagOrderParam.getNeedRx(), NumberUtil.INTEGER_ONE)){
            this.judgeAndSetNeedRx(diagOrderParam);
        }


        //一单多品及每个一单多品特殊逻辑
        // 关爱卡、一单多搭售场景、问诊加购次卡
        this.multipleSkuPerOrder(diagOrderParam);

        //校验是否海外用户下电话问诊、极速电话问诊
        this.isOverSeaMobile(diagOrderParam);

        //提单数据封装
        this.getDiagOrderParam(diagOrderParam,param);

        //增加预先暂存信息提单处理
        this.stagedDataSubmitOrderPrevProcess(param);

        //提单预处理
        this.submitOrderPrevProcess(param);

        DiagOrderSubmitDTO diagOrderSubmitDTO = null;
        try {
            diagOrderSubmitDTO = submitDiagExportRpc.submitOrder(param);
            flushCache(param);
        }catch (TradeBusinessException e){
            throw e;
        }catch (BusinessException e){
            if(("65".equals(diagOrderParam.getBusinessScene())|| "66".equals(diagOrderParam.getBusinessScene()))){
                freeLimitRollback(redisKey);
            }
            logger.info("DiagOrderServiceImpl-->submitOrder is error",e);
            throw BusinessException.asBusinessException(e.getErrorCode());
        }catch (Throwable e){
            logger.info("DiagOrderServiceImpl-->submitOrder is error",e);
            if(("65".equals(diagOrderParam.getBusinessScene())|| "66".equals(diagOrderParam.getBusinessScene()))){
                freeLimitRollback(redisKey);
            }
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        logger.info("DiagOrderServiceImpl-->submitOrder|diagOrderSubmitDTO:{}", JsonUtil.toJSONString(diagOrderSubmitDTO));

        BeanUtil.copyProperties(diagOrderSubmitDTO, diagOrderSubmitResult);
        return diagOrderSubmitResult;
    }

    /**
     * 是否使用了到手价，到手价以传入的优惠券信息为准
     * @param diagOrderParam
     * @return
     */
    private boolean isFinalPriceFlag(DiagOrderParam diagOrderParam) {
        if (StringUtil.isBlank(diagOrderParam.getBusinessExtendData())) {
            return false;
        }

        JSONObject businessData = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        if (businessData.containsKey("finalPriceFlag") && "jdhFinalPrice".equals(businessData.getString("finalPriceFlag"))) {
            logger.info("DiagOrderServiceImpl->isFinalPriceFlag, 有到手价 userPin:{}", diagOrderParam.getUserPin());
            return true;
        }
        return false;

    }

    /**
     * 一单多品及每个一单多品特殊逻辑
     *   关爱卡、一单多搭售场景、问诊加购次卡
     * @param diagOrderParam
     */
    private void multipleSkuPerOrder(DiagOrderParam diagOrderParam) {
        //一单多品&虚拟扣减额度处理 关爱卡处理
        boolean selectCard = false;
        try {
            selectCard = setDiagCard(diagOrderParam);
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SETDIAGCARD_ERROR, String.format("一单多品&虚拟扣减额度处理，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            //关爱卡下单时， 关爱卡对应的sku、活动扣减虚拟金额在前台控制，当sku未配置或活动不存在时，直接降级为普通的购买流程
            diagOrderParam.setSkuInfoList(null);
            diagOrderParam.setExternalAssetDetail(null);
        }

        // 一单多品，问诊加购次卡处理
        boolean selectTimesCard = false;
        try {
            selectTimesCard = setTimesCard(diagOrderParam);
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SETDIAGCARD_ERROR, String.format("一单多品&问诊次卡，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            //问诊加购次卡下单时， 处理异常，直接降级为普通的购买流程
            diagOrderParam.setSkuInfoList(null);
            diagOrderParam.setExternalAssetDetail(null);
        }


        //如果不是关爱卡 & 不是问诊加购次卡 并且是一单多品
        if(!selectCard
                && !selectTimesCard
                && CollectionUtils.isNotEmpty(diagOrderParam.getSkuInfoList())){
            this.setMultiSkuSubmitParam(diagOrderParam);
        }
    }

    /**
     * 处理价格详情,
     *
     *  目前只处理了费用项
     *
     * @param finalPriceSkuFeeDetailEncrypt
     * @param param
     */
    private void processFinalPriceSkuFeeDetail(String finalPriceSkuFeeDetailEncrypt, com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param) {
        if(StringUtils.isBlank(finalPriceSkuFeeDetailEncrypt)){
            logger.info("DiagOrderServiceImpl->processFinalPriceSkuFeeDetail,jdhFinalPriceSkuFeeDetailDTO is null");
            return;
        }
        JdhFinalPriceSkuFeeDetailDTO jdhFinalPriceSkuFeeDetailDTO = this.decryptJdhFinalPriceSkuFeeDetailDTO(finalPriceSkuFeeDetailEncrypt);
        if(Objects.isNull(jdhFinalPriceSkuFeeDetailDTO)){
            return;
        }

        List<JdhFinalPriceSkuFeeItemDTO> feeList = jdhFinalPriceSkuFeeDetailDTO.getFeeList();
        if(CollectionUtils.isEmpty(feeList)){
            logger.info("DiagOrderServiceImpl->processFinalPriceSkuFeeDetail,没有加费项目,后续不处理");
            return;
        }


        BigDecimal finalPrice = jdhFinalPriceSkuFeeDetailDTO.getFinalPrice();
        ServiceFeeDetail serviceFeeDetail = param.getServiceFeeDetail();
        //初始化
        if(Objects.isNull(serviceFeeDetail)){
            serviceFeeDetail = new ServiceFeeDetail();
            serviceFeeDetail.setServiceFeeSum(new BigDecimal(0));
            serviceFeeDetail.setServiceFeeItemList(new ArrayList<>());
            param.setServiceFeeDetail(serviceFeeDetail);
        }

        for(JdhFinalPriceSkuFeeItemDTO feeDTO : feeList){
            String feeType = feeDTO.getFeeType();
            BigDecimal price = feeDTO.getPrice();

            //夜间加费
            if("nightAddPrice".equalsIgnoreCase(feeType)){

                ServiceFeeItemDTO serviceFeeItemDTO = new ServiceFeeItemDTO();
                serviceFeeItemDTO.setServiceFee(price);
                serviceFeeItemDTO.setServiceProvider("JDH");
                serviceFeeItemDTO.setServiceFeeType(10002);
//                serviceFeeItemDTO.setExtMap(new HashMap<>());

                //支付价格小于费用价格,会导致退费退不出去
                if(finalPrice.doubleValue() < price.doubleValue()){
                    String msg = String.format("支付价格小于夜间服务费,非预期情况,finalPrice=%s,price=%s, userPin=%s,logId=%s",finalPrice,price, param.getUserPin(), MDC.get(SystemConstant.RX_LOGID));
                    Profiler.businessAlarm(com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant.SUBMIT_CARD_PROCESS_ERROR,  msg);
                    logger.info("DiagOrderServiceImpl->processFinalPriceSkuFeeDetail,msg={}", msg);
                    throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
                }

                //追加费用
                serviceFeeDetail.setServiceFeeSum(serviceFeeDetail.getServiceFeeSum().add(price));
                //追加记录
                serviceFeeDetail.getServiceFeeItemList().add(serviceFeeItemDTO);
            }
        }

        //设定费用
        param.setServiceFeeDetail(serviceFeeDetail);
    }

    private JdhFinalPriceSkuFeeDetailDTO decryptJdhFinalPriceSkuFeeDetailDTO(String encrypt) {
        if(StringUtils.isBlank(encrypt)){
            return null;
        }
        String decompressEncrypt = Lz4Util.decompress(encrypt);
        logger.info("DiagOrderServiceImpl->decryptJdhFinalPriceSkuFeeDetailDTO,decompressEncrypt:{}", decompressEncrypt);

        String finalPriceKey = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "final_price_aes_key", "");
        String decryptStr = null;
        // 通过私钥解密
        try {
            decryptStr = AesUtil.decrypt(decompressEncrypt, finalPriceKey);
            return JsonUtil.parseObject(decryptStr, JdhFinalPriceSkuFeeDetailDTO.class);
        } catch (Exception e) {
            logger.info("DiagOrderServiceImpl->decryptJdhFinalPriceSkuFeeDetailDTO,error", e);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
    }

    /**
     * 活动券（医生、平台）、plus券、京东优惠券同一数据结构 数据处理
     * @param paramExtendData
     * @param diagOrderParam
     */
    private void canUseCouponAssetHandle(JSONObject paramExtendData, DiagOrderParam diagOrderParam) {
        List<CouponDTO> selectCouponList = JSONArray.parseArray(paramExtendData.getString("selectCouponList"), CouponDTO.class);
        //原入参逻辑校验
        checkCouponAsset(selectCouponList,diagOrderParam,paramExtendData);

        // 活动券
        for (CouponDTO selectCoupon : selectCouponList) {
            selectCoupon = this.getSelectedCoupon(selectCoupon.getEncrypt(),selectCoupon.getUnionId());
            logger.info("DiagOrderServiceImpl-->canUseCouponAssetHandle|canUseCoupon:{}", JsonUtil.toJSONString(selectCoupon));

            //活动券
            if ( CouponTypeEnum.ACTIVITY_COUPON_CAN_USE.getType().equals(selectCoupon.getCouponType())){
                // ActivityTypeId 95:站外拉新-医生 虚拟医生专属优惠券
                // 96:站外拉新-平台 虚拟平台专属优惠券
                // 99:视频门诊 101:京东新 102:广义京东新。109:皮肤筛查
                //ActivityIdentityFlag 1 医生优惠  2 平台优惠
                if ( Integer.valueOf(1).equals(selectCoupon.getActivityIdentityFlag())) { //活动券 医生优惠
                    canUseCouponBuildDoctorActivity(selectCoupon,diagOrderParam);
                } else { //活动券 平台优惠
                    canUseCouponBuildPlatActivity(selectCoupon,diagOrderParam);
                }
            } else if (CouponTypeEnum.JD_COUPON_CAN_USE.getType().equals(selectCoupon.getCouponType())) {
                //东券
                canUseCouponBuildJDCoupon(selectCoupon,diagOrderParam);
            } else if (CouponTypeEnum.PLUS_BENEFICIAL_COUPON_CAN_USE.getType().equals(selectCoupon.getCouponType())) {
                // plus 抵扣
                canUseCouponBuildPlus(selectCoupon, diagOrderParam);
            } else if (CouponTypeEnum.COMMON_BENEFICIAL_CAN_USE.getType().equals(selectCoupon.getCouponType())) {
                // 普通权益提单,抵扣次数
                canUseBeneficialBuild(selectCoupon, diagOrderParam, paramExtendData);
            } else {
                logger.info("DiagOrderServiceImpl-->submitOrder|券类型未知｜canUseCoupon:{}", JsonUtil.toJSONString(selectCoupon));
                throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR,"券类型未知，请刷新后重新选择");
            }
        }
    }

    /**
     * 普通权益提单,抵扣次数
     *
     * @param selectCoupon
     * @param diagOrderParam
     * @param paramExtendData
     */
    private void canUseBeneficialBuild(CouponDTO selectCoupon, DiagOrderParam diagOrderParam,
                                       JSONObject paramExtendData) {
        //构建
        diagOrderParam.setBeneficialId(selectCoupon.getCouponId());
        paramExtendData.put("submitBeneficialType", 1);
        paramExtendData.put("submitBeneficialCategory", 4);
        diagOrderParam.setParamExtendData(paramExtendData.toJSONString());
    }


    /**
     *  构建医生活动券
     */
     private void canUseCouponBuildDoctorActivity(CouponDTO selectCoupon,DiagOrderParam diagOrderParam){
         String privateDomainDiscountUuid = selectCoupon.getCouponId();
         SimpleExternalAsset asset =  new SimpleExternalAsset();
         asset.setAssetType(10002);
         asset.setAssetProvider("JDH");
         asset.setAmount(new BigDecimal(selectCoupon.getDiscount()));
         asset.setCurrentUsedAmount(new BigDecimal(selectCoupon.getDiscount()));
         asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
         asset.setSkuId(diagOrderParam.getProductId());

         Map<String, String> extMap = new HashMap<>();
         extMap.put("exclusiveDiscountUuid", privateDomainDiscountUuid);
         asset.setExtMap(extMap);

         ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
         if(externalAssetDetail == null){
             // 这里不传asset的金额, 由trade去确认
             externalAssetDetail = new ExternalAssetDetail();
         }
         if(externalAssetDetail.getSimpleExternalAssets() == null){
             externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
         }
         externalAssetDetail.getSimpleExternalAssets().add(asset);

         diagOrderParam.setExternalAssetDetail(externalAssetDetail);
     }

    /**
     *  平台活动优惠
     */
    private void canUseCouponBuildPlatActivity(CouponDTO selectCoupon,DiagOrderParam diagOrderParam){
        String privateDomainDiscountUuid = selectCoupon.getCouponId();
        SimpleExternalAsset asset =  new SimpleExternalAsset();
        asset.setAssetType(10003);
        asset.setAssetProvider("JDH");
        asset.setCurrentUsedAmount(new BigDecimal(selectCoupon.getDiscount()));
        asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
        asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
        asset.setSkuId(diagOrderParam.getProductId());

        Map<String, String> extMap = new HashMap<>();
        extMap.put("exclusiveDiscountUuid", privateDomainDiscountUuid);
        asset.setExtMap(extMap);

        ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();

        if(externalAssetDetail == null){
            // 这里不传asset的金额, 由trade去确认
            externalAssetDetail = new ExternalAssetDetail();
        }
        if(externalAssetDetail.getSimpleExternalAssets() == null){
            externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
        }
        externalAssetDetail.getSimpleExternalAssets().add(asset);

        diagOrderParam.setExternalAssetDetail(externalAssetDetail);
    }
    /**
     * 构建东券
     */
    private void canUseCouponBuildJDCoupon(CouponDTO selectCoupon,DiagOrderParam diagOrderParam){
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderCouponDetail diagOrderCouponDetail = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderCouponDetail();
        diagOrderCouponDetail.setCouponSum(new BigDecimal(selectCoupon.getDiscount()));
        List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto> couponCache = new ArrayList<>();
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto simpleRxCouponDto = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto();
        simpleRxCouponDto.setId(selectCoupon.getCouponId());
        simpleRxCouponDto.setCouponType(selectCoupon.getJdCouponType());
        simpleRxCouponDto.setCouponStyle(selectCoupon.getJdCouponStyle());
        simpleRxCouponDto.setDiscount(new BigDecimal(selectCoupon.getDiscount()));
        simpleRxCouponDto.setSupportSkuSet(selectCoupon.getSupportSkuIdSet());
        couponCache.add(simpleRxCouponDto);
        diagOrderCouponDetail.setCouponCache(couponCache);
        diagOrderParam.setDiagOrderCouponDetail(diagOrderCouponDetail);
    }
    /**
     *  构建plus  抵扣
     */
    private void canUseCouponBuildPlus(CouponDTO selectCoupon,DiagOrderParam diagOrderParam) {

        SimpleExternalAsset asset =  new SimpleExternalAsset();
        asset.setAssetType(10001); // plus权益抵扣金额
        asset.setAssetProvider("JDH");
        asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
        Map<String, String> extMap = new HashMap<>();
        Integer beneficialTimes = 0; //抵扣次数
        List<PlusCouponDTO> beneficialIdList = new ArrayList<>(); //抵扣权益ID
        for (PlusCouponDTO plusCouponDTO : selectCoupon.getPlusReduceList()) {
            beneficialTimes += plusCouponDTO.getReduceCount();
            beneficialIdList.add(plusCouponDTO);
        }
        extMap.put("beneficialTimes", String.valueOf(beneficialTimes));
        extMap.put("beneficialIdList" ,JsonUtil.toJSONString(beneficialIdList));
        asset.setExtMap(extMap);

        ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
        if(externalAssetDetail == null){
            // 这里不传asset的金额, 由trade去确认
            externalAssetDetail = new ExternalAssetDetail();
        }
        if(externalAssetDetail.getSimpleExternalAssets() == null){
            externalAssetDetail.setSimpleExternalAssets(Lists.newArrayList());
        }

        externalAssetDetail.getSimpleExternalAssets().add(asset);
        diagOrderParam.setExternalAssetDetail(externalAssetDetail);
    }


    /**
     * 原入参逻辑校验
     *
     * @param canUseCouponList
     * @param diagOrderParam
     * @param paramExtendData
     */
    private void checkCouponAsset(List<CouponDTO> canUseCouponList, DiagOrderParam diagOrderParam,JSONObject paramExtendData) {
        if (canUseCouponList.size() > 1) {
            logger.info("DiagOrderServiceImpl-->checkCouponAsset|合并优惠券信息重复 userPin:{} canUseCouponList:{}",diagOrderParam.getUserPin(),
                    JsonUtil.toJSONString(canUseCouponList));
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }

        //优惠券
        if (diagOrderParam.getDiagOrderCouponDetail() != null
                && CollectionUtil.isNotEmpty(diagOrderParam.getDiagOrderCouponDetail().getCouponCache())){
            logger.info("DiagOrderServiceImpl-->checkCouponAsset|优惠券使用冲突 userPin:{} canUseCouponList:{}",diagOrderParam.getUserPin(),
                    JsonUtil.toJSONString(canUseCouponList));
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }

        // plus抵扣
        boolean plusAssetExchange = false;

        if (!Objects.isNull(paramExtendData) && paramExtendData.containsKey("assetExchange")
                && paramExtendData.getBoolean("assetExchange")) {
            plusAssetExchange = true;
        }
        if(!Objects.isNull(paramExtendData) && BooleanUtils.toBoolean(paramExtendData.getBoolean("plusAssetExchange"))){
            plusAssetExchange = true;
        }
        if (plusAssetExchange){
            logger.info("DiagOrderServiceImpl-->checkCouponAsset|plus抵扣 userPin:{} canUseCouponList:{}",diagOrderParam.getUserPin(),
                    JsonUtil.toJSONString(canUseCouponList));
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
        //医生定向活动优惠

        String privateDomainExclusiveDoctorDiscountAmount = paramExtendData.getString("exclusiveDiscountDoctorAmount");
        if(StringUtils.isNotBlank(privateDomainExclusiveDoctorDiscountAmount)){
            logger.info("DiagOrderServiceImpl-->checkCouponAsset|医生定向活动优惠 userPin:{} canUseCouponList:{}",diagOrderParam.getUserPin(),
                    JsonUtil.toJSONString(canUseCouponList));
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
        //平台活动优惠
        String privateDomainExclusivePlatformDiscountAmount = paramExtendData.getString("exclusiveDiscountPlatformAmount");
        if(StringUtils.isNotBlank(privateDomainExclusivePlatformDiscountAmount)){
            logger.info("DiagOrderServiceImpl-->checkCouponAsset|平台活动优惠 userPin:{} canUseCouponList:{}",diagOrderParam.getUserPin(),
                    JsonUtil.toJSONString(canUseCouponList));
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
    }

    /**
     * 解密获取优惠券信息
     */
    private CouponDTO getSelectedCoupon(String selectedCouponDetailEncrypted,String unionId){
        String finalPriceKey = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "final_price_aes_key", "");
        String selectedCouponDetailStr = null;
        // 通过私钥解密
        try {
            selectedCouponDetailStr = AesUtil.decrypt(selectedCouponDetailEncrypted, finalPriceKey);
        } catch (Exception e) {
            logger.error("FinalPriceCalculateScript->getSelectedCoupon->业务异常, selectedCouponId:{}, selectedCouponDetailEncrypted:{}", unionId, selectedCouponDetailEncrypted, e);
            throw new RuntimeException(e);
        }
        if (StringUtil.isBlank(selectedCouponDetailStr)) {
            // 无法从入参的优惠券密文正确解密出明文，优惠券不合法
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
        CouponDTO selectedCouponBo = JsonUtil.parseObject(selectedCouponDetailStr, CouponDTO.class);
        if (!Objects.equals(unionId, selectedCouponBo.getUnionId())) {
            // 从密文解密的对象中的优惠券id和入参优惠券id不一样，优惠券不合法
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
        return selectedCouponBo;
    }
    /**
     * 暂存数据提单
     * @param param
     */
    private void stagedDataSubmitOrderPrevProcess(com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param){
        //判断是否有暂存内容
        if(Objects.isNull(param.getParamExtendData())){
            return;
        }

        String paramExtendData = param.getParamExtendData();
        JSONObject paramExtendDataJson = JsonUtil.parseObject(paramExtendData);
        if(Objects.isNull(paramExtendDataJson)){
            return;
        }

        String stagedDataToken = paramExtendDataJson.getString("stagedDataKey");
        if(org.apache.commons.lang3.StringUtils.isBlank(stagedDataToken)){
            return;
        }

        //获取暂存内容, 补充动param中
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("param",param);

            String scriptKey = "StagedDataSubmitOrderPrevProcess";
            SourceRequest sourceRequest = new SourceRequest();
            sourceRequest.setScriptId(scriptKey);

            SourceResponse source = sourceManager.getSource(sourceRequest);
            if(source == null){
                logger.info("DiagOrderServiceImpl->stagedDataSubmitOrderPrevProcess,跳过处理");
                return;
            }
            vegaService.executeScript(scriptKey, requestBody);
        } catch (Exception e) {
            logger.info("DiagOrderServiceImpl->stagedDataSubmitOrderPrevProcess,提单预处理异常", e);

            String msg = String.format("暂存数据提单预处理异常。logId=%s, error=", MDC.get(SystemConstant.RX_LOGID));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SUBMIT_PREV_PROCESS_ERROR,msg);
            throw e;
        }
    }

    /**
     * 设置一单多品
     * @param diagOrderParam
     */
    private void setMultiSkuSubmitParam(DiagOrderParam diagOrderParam) {
        List<SkuInfoParam> skuInfoList = diagOrderParam.getSkuInfoList();

        SkuInfoParam param = new SkuInfoParam();
        param.setSkuId(diagOrderParam.getProductId());
        param.setNum(1);
        param.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
        param.setMasterSku("1");
        //加入原始sku信息
        skuInfoList.add(param);

        //加入到sku集合中
        diagOrderParam.setSkuInfoList(skuInfoList);

        //一单多搭售场景
        diagOrderParam.setBusinessScene("650");
    }

    /**
     *
     * @param param
     * @return
     */
    private void submitOrderPrevProcess(com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param){
        try {
            String businessScene = param.getBusinessScene();
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("param",param);

            String scriptKey = DuccConstant.SUBMIT_PREV_PROCESS_PREFIX + businessScene;
            SourceRequest sourceRequest = new SourceRequest();
            sourceRequest.setScriptId(scriptKey);

            SourceResponse source = sourceManager.getSource(sourceRequest);
            if(source == null){
                logger.info("DiagOrderServiceImpl->submitOrderPrevProcess,跳过处理");
                return;
            }
            vegaService.executeScript(scriptKey, requestBody);
        } catch (Exception e) {
            logger.info("DiagOrderServiceImpl->submitOrderPrevProcess,提单预处理异常", e);

            String msg = String.format("提单预处理异常。logId=%s, error=", MDC.get(SystemConstant.RX_LOGID));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SUBMIT_PREV_PROCESS_ERROR,msg);
            throw e;
        }
    }

    private void buildDiagOrderParamScreen(DiagOrderParam diagOrderParam) {
        if (diagOrderParam == null){
            return;
        }
        String paramExtendData = diagOrderParam.getParamExtendData();
        if (StringUtil.isNotBlank(paramExtendData)){
            JSONObject jsonObject = JsonUtil.parseObject(paramExtendData);
            Long screenRecordId = jsonObject.getLong("screenRecordId");
            if (screenRecordId != null){
                ScreenRecordParam param = new ScreenRecordParam();
                param.setScreenRecordId(screenRecordId);
                param.setUserPin(diagOrderParam.getUserPin());
                ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
                if (screenRecord != null){
                    diagOrderParam.setPatientId(screenRecord.getPid());
                    if(StringUtil.isNotEmpty(screenRecord.getScreenDesc())) {
                        diagOrderParam.setDiseaseDesc(screenRecord.getScreenDesc());
                    }
                    diagOrderParam.setDepartmentCode(screenRecord.getScreenDepartmentId());
//                    jsonObject.put("triageUUID",screenRecord.getScreenRecordId().toString());
                    if (screenRecord.getScreenDepartmentId() != null){
                        jsonObject.put("triageDepCode",screenRecord.getScreenDepartmentId().toString());
                    }
                    String screenResult = getImgUrlFromScreenResult(screenRecord.getScreenResult());
                    diagOrderParam.setDiseasePic(screenResult);
                    diagOrderParam.setParamExtendData(JsonUtil.toJSONString(jsonObject));
                }
            }
        }
    }


    /**
     * 补充是否为夜间信息
     *
     * @param diagOrderParam
     */
    private void addDayAndNightInfo(DiagOrderParam diagOrderParam) {
        Boolean isNight = isNight(diagOrderParam);
        String businessExtendDataStr = diagOrderParam.getBusinessExtendData();
        JSONObject businessExtendData = JsonUtil.parseObject(businessExtendDataStr);

        if (ObjectUtils.isEmpty(businessExtendData)) {
            businessExtendData = new JSONObject();
        }

        // 从扩展信息中提取信息
        JSONObject extendInfo4SubmitOrderJson = businessExtendData.getJSONObject("extendInfo4SubmitOrder");
        if (Objects.nonNull(extendInfo4SubmitOrderJson)) {
            String checkFlag = extendInfo4SubmitOrderJson.getString("checkFlag");
            if (Objects.equals(checkFlag, "night")) {
                // 有夜间标识：night，才放入isNight标
                businessExtendData.put("isNight", isNight);
            }
            // extendInfo4SubmitOrder只是临时使用的，不入库，移除掉
            businessExtendData.remove("extendInfo4SubmitOrder");
        }

        diagOrderParam.setBusinessExtendData(businessExtendData.toJSONString());
    }

    /**
     * 判断是否为夜间
     *
     * @param diagOrderParam
     * @return
     */
    private Boolean isNight(DiagOrderParam diagOrderParam) {
        String tenantId = diagOrderParam.getTenantType();
        Map<String, Object> param = new HashMap<>();
        param.put("tenantId", tenantId);
        // 检查当前时间是否处于夜间时段内
        param.put("type", "chechCurrentTimeAtNight");

        logger.info("DiagOrderServiceImpl->isNight,param:{}", JsonUtil.toJSONString(param));
        Map map = (Map) vegaService.executeScript("GetNightTimePeriod", param);
        Boolean isNight = (Boolean) map.get("result");
        logger.info("DiagOrderServiceImpl->isNight,isNight:{}", isNight);

        return isNight;
    }

    /**
     * 判断是否需要打标needRx
     *
     * @param diagOrderParam
     */
    private void judgeAndSetNeedRx(DiagOrderParam diagOrderParam) {
        //是否ai降级
        Boolean degrade = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_NEEDRX_CALL_AI_DEGRADE_SWITCH, true);
        if (!degrade) {
            if(StringUtil.isBlank(diagOrderParam.getParamExtendData())){
                return;
            }
            JSONObject paramObject = JsonUtil.parseObject(diagOrderParam.getParamExtendData());
            String inquiryGuideScene = paramObject.getString("inquiryGuideScene");
            if(StringUtil.isBlank(inquiryGuideScene)){
                return;
            }
            Boolean judged = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_NEEDRX_CALL_AI_INQUIRY_GUIDE_SCENES, inquiryGuideScene);
            if(judged){
                IntentResultBo intentResult = intentRecognitionServiceRpc.getIntentResult(diagOrderParam.getUserPin(), null, diagOrderParam.getDiseaseDesc());
                // intentId字段含义 0：buy_medicine 1：other
                if (Objects.nonNull(intentResult) && Objects.equals(Long.valueOf(0), intentResult.getIntentId())) {
                    diagOrderParam.setNeedRx(1);
                }
            }

        }
    }

    /**
     * 预问诊场景和提单场景的匹配
     *
     * @param diagOrderParam
     */
    private void submitOrderCheckSceneMatching(DiagOrderParam diagOrderParam){
        String extendData = diagOrderParam.getParamExtendData();
        if(StringUtil.isBlank(extendData)){
            return;
        }
        JSONObject paramObject = JsonUtil.parseObject(extendData);
        String inquiryGuideScene = paramObject.getString("inquiryGuideScene");
        if(StringUtil.isBlank(inquiryGuideScene)){
            return;
        }
        String sceneMatchingConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_CHECK_SCENE_MATCHING,
                "{\n" +
                        "    \"28\":{\n" +
                        "        \"submitOrderScene\":[\"437\"]\n" +
                        "    }\n" +
                        "}"
        );
        JSONObject sceneMatchingConfig = JsonUtil.parseObject(sceneMatchingConfigStr);
        JSONObject sceneConfig = sceneMatchingConfig.getJSONObject(inquiryGuideScene);
        // 看预问诊的场景值是否和提单的场景值匹配
        if(Objects.nonNull(sceneConfig)){
            List<String> submitOrderScenes = sceneConfig.getObject("submitOrderScene", new TypeReference<List<String>>() {
            });
            if(CollectionUtil.isNotEmpty(submitOrderScenes)){
                if(!submitOrderScenes.contains(diagOrderParam.getBusinessScene())){
                    logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock 预问诊场景与提单场景不匹配");
                    throw BusinessException.asBusinessException(this.getStockWarning());
                }
            }
        }
    }

    /**
     * 库存报警
     *
     * @return
     */
    private RpcResultErrorCode getStockWarning(){
        String warningTextString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CHECK_COVID19_DRUG_STOCK_WARNING_TEXT,
                "{\n" +
                        "    \"code\":\"2023000001\",\n" +
                        "    \"hourLimit\":\"20\",\n" +
                        "    \"ltTimeLimitErrorMsg\":\"该药品晚8点限量开售，请准时进入\",\n" +
                        "    \"gteTimeLimitErrorMsg\":\"抱歉手慢了，今日药品已售罄，请明日晚8点再来\"\n" +
                        "}"
        );
        Map<String, String> warningTextConfig = JsonUtil.parseObject(warningTextString, new TypeReference<Map<String, String>>() {
        });
        LocalTime localTime = LocalTime.now();
        int nowHour = localTime.getHour();
        String hourLimit = warningTextConfig.get("hourLimit");
        int hourLimitInt = 20;
        if(StringUtil.isNotBlank(hourLimit)){
            hourLimitInt = Integer.parseInt(hourLimit);
        }
        String errorMsg = warningTextConfig.get("ltTimeLimitErrorMsg");
        if(nowHour >= hourLimitInt){
            errorMsg = warningTextConfig.get("gteTimeLimitErrorMsg");
        }
        return new RpcResultErrorCode(warningTextConfig.get("code"),errorMsg);
    }

    /**
     * 校验新冠药库存
     * @param diagOrderParam
     */
    private void checkCovid19DrugStock(DiagOrderParam diagOrderParam){
        String extendData = diagOrderParam.getParamExtendData();
        if(StringUtil.isBlank(extendData)){
            return;
        }
        JSONObject paramObject = JsonUtil.parseObject(extendData);
        if(!paramObject.containsKey("drugskuId")){
            return;
        }
        Long drugSkuId = paramObject.getLong("drugskuId");

        RpcResultErrorCode rpcResultErrorCode = this.getStockWarning();
        Boolean checkScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CHECK_COVID19_DRUG_STOCK_SCENE, diagOrderParam.getBusinessScene());
        if(!checkScene){
            return;
        }
        queryPatientDrugStockParam param = new queryPatientDrugStockParam();
        param.setUserPin(diagOrderParam.getUserPin());
        DoctorOperateSkuParam doctorOperateSkuParam =new DoctorOperateSkuParam();
        doctorOperateSkuParam.setSkuId(drugSkuId);
        doctorOperateSkuParam.setDrugAmount(1);
        param.setDrugList(Lists.newArrayList(doctorOperateSkuParam));
        boolean isSuccess = drugStockCheck(param,drugSkuId);
        if(isSuccess){
            CallerInfo callerInfoSuccess = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_SUBMIT_ORDER_GW+"_"+diagOrderParam.getBusinessScene()+"_success_"+drugSkuId);
            UmpUtil.getInstance().end(callerInfoSuccess);
        }else{
            CallerInfo callerInfoFail = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_SUBMIT_ORDER_GW+"_"+diagOrderParam.getBusinessScene()+"_fail_"+drugSkuId);
            UmpUtil.getInstance().end(callerInfoFail);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }
    }

    /**
     * 库存校验
     * @param param
     * @param drugSkuId
     * @return
     */
    private boolean drugStockCheck(queryPatientDrugStockParam param,Long drugSkuId){
        try{
            PatientDrugStockDTO patientDrugStockDTO = rxCenterPatientExportServiceRpc.queryPatientDrugStock(param);
            if(Objects.isNull(patientDrugStockDTO)){
                logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock  patientDrugStockDTO-->库存查询为空");
                return false;
            }
            Map<String, PatientDrugStockDetailDTO> patientDrugStockDetailDTOMap = patientDrugStockDTO.getPatientDrugStockDetailDTOMap();
            if(MapUtils.isEmpty(patientDrugStockDetailDTOMap)){
                logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock  patientDrugStockDetailDTOMap-->库存查询为空");
                return false;
            }
            PatientDrugStockDetailDTO patientDrugStockDetailDTO = patientDrugStockDetailDTOMap.get(String.valueOf(drugSkuId));
            if(Objects.isNull(patientDrugStockDetailDTO)){
                logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock  patientDrugStockDetailDTO-->库存查询为空");
                return false;
            }
            if (Objects.equals(patientDrugStockDetailDTO.getWarningStock(),Boolean.TRUE)){
                logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock errorMsg:{}",JsonUtil.toJSONString(patientDrugStockDetailDTO));
                return false;
            }
        }catch (BusinessException e){
            logger.info("DiagOrderServiceImpl-->checkCovid19DrugStock 库存查询异常",e);
            return false;
        }
        return true;
    }


    private void setDiagCardAndMultiSku(DiagOrderParam diagOrderParam) {

        this.setDiagCardSku2MultiSku(diagOrderParam);
        //虚拟资产扣减
        this.setJCDDeduction2MultiSku(diagOrderParam);
        //一单多品 主场景变更为463
        diagOrderParam.setBusinessScene("463");
    }

    /**
     * @param diagOrderParam
     * 处理关爱卡 业务
     */
    private boolean setDiagCard(DiagOrderParam diagOrderParam) {
        //关爱卡业务识别
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        Boolean selectCard = false;
        if (jsonObject.containsKey("selectCard")){
            selectCard = jsonObject.getBoolean("selectCard");
        }
        if (!selectCard){
            //未选择关爱卡
            return false;
        }

        //如果是一单多品
        if(CollectionUtils.isNotEmpty(diagOrderParam.getSkuInfoList())){
            this.setDiagCardAndMultiSku(diagOrderParam);
            return true;
        }

        //一单多品处理
        setDiagCardSku(diagOrderParam);
        //虚拟资产扣减
        setJCDDeduction(diagOrderParam);
        //一单多品 主场景变更为463
        diagOrderParam.setBusinessScene("463");
        return true;
    }


    /**
     * @param diagOrderParam
     * 处理问诊次卡 业务
     */
    private boolean setTimesCard(DiagOrderParam diagOrderParam) {
        //问诊次卡业务识别
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        boolean selectTimesCard = false;
        if (jsonObject.containsKey("selectTimesCard")){
            selectTimesCard = jsonObject.getBoolean("selectTimesCard");
        }

        //选择关爱卡
        Boolean selectCard = false;
        if (jsonObject.containsKey("selectCard")){
            selectCard = jsonObject.getBoolean("selectCard");
        }

        //同时选择关爱卡和次卡
        if (selectCard && selectTimesCard) {
            logger.info("DiagOrderServiceImpl->setTimesCard,同时选择了关爱卡和次卡，校验不通过");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GATE_TIMES_CARD);
        }

        if (!selectTimesCard ){
            //未选择次卡
            return false;
        }
        //信息校验
        if (diagOrderParam.getSkuInfoList() == null || diagOrderParam.getSkuInfoList().size() != 2) {
            logger.info("DiagOrderServiceImpl->setTimesCard,次卡信息异常，校验不通过");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
        }
        //信息校验
        for (SkuInfoParam skuInfoParam : diagOrderParam.getSkuInfoList()) {
            if ("1".equals(skuInfoParam.getMasterSku())) {
                skuInfoParam.setBusinessScene(BusinessSceneEnum.TIMES_SERVICE_CARD.getType());
            }

            if (skuInfoParam.getSkuId() == null
                    || skuInfoParam.getMasterSku() == null
                    || skuInfoParam.getBusinessScene() == null
                    || (BusinessSceneEnum.TIMES_SERVICE_CARD.getType().equals(skuInfoParam.getBusinessScene()) && "0".equals(skuInfoParam.getMasterSku()) ) ) {
                logger.info("DiagOrderServiceImpl->setTimesCard,次卡信息异常，校验不通过");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_COUPON_ASSET_ERROR);
            }
        }


        //前端构建参数，此处不处理 20250820

        //一单多品处理 补充问诊次卡信息
//        this.setDiagTimesCardSku(diagOrderParam);
//
//        //一单多品 主场景变更为463
//        diagOrderParam.setBusinessScene(String.valueOf(BusinessSceneEnum.TIMES_CARD.getType()));
        return true;
    }


    /**
     * 京采豆减免
     * @param diagOrderParam
     */
    private void setJCDDeduction(DiagOrderParam diagOrderParam) {
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        if (jsonObject.containsKey(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY)){
            Long activityId = jsonObject.getLong(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY);
            ActivityQueryParam param = new ActivityQueryParam();
            param.setActivityId(activityId);

            ActivityCouponInfoDTO activityCouponInfoDTO = deductionInfoRpc.queryActivityServiceInfo(param);
            if (activityCouponInfoDTO == null || activityCouponInfoDTO.getActivityTypeId() == null){
                //活动异常 异常中断
                BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_ACTIVITY_NULL);
            }
            Double virtualAmount = activityCouponInfoDTO.getVirtualAmount();
            if (virtualAmount != null){
                ExternalAssetDetail assetDetail = diagOrderParam.getExternalAssetDetail();
                if(assetDetail == null){
                    assetDetail = new ExternalAssetDetail();
                }
                if(assetDetail.getSimpleExternalAssets() == null){
                    assetDetail.setSimpleExternalAssets(Lists.newArrayList());
                }

//                assetDetail.setAssetSum(new BigDecimal(virtualAmount));

                SimpleExternalAsset asset = new SimpleExternalAsset();
                // 虚拟资产类型 610=问诊优惠（互医）  https://cf.jd.com/pages/viewpage.action?pageId=265221246
                asset.setAssetType(610);
                asset.setAmount(new BigDecimal(virtualAmount));
                asset.setCurrentUsedAmount(new BigDecimal(virtualAmount));
                asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
                asset.setSkuId(diagOrderParam.getProductId());

                assetDetail.getSimpleExternalAssets().add(asset);

                diagOrderParam.setExternalAssetDetail(assetDetail);
            }
            Integer activityTypeId = activityCouponInfoDTO.getActivityTypeId();
            jsonObject.put(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITYTYPEID_KEY,activityTypeId);
            diagOrderParam.setBusinessExtendData(JsonUtil.toJSONString(jsonObject));

        }


    }

    /**
     * 关爱卡一单多品处理
     * @param diagOrderParam
     */
    private void setDiagCardSku(DiagOrderParam diagOrderParam) {

        List<SkuInfoParam> list = new ArrayList<>();
        SkuInfoParam param = new SkuInfoParam();
        String businessScene = diagOrderParam.getBusinessScene();
        Long productId = diagOrderParam.getProductId();
        param.setSkuId(productId);
        param.setNum(1);
        param.setBusinessScene(Integer.valueOf(businessScene));
        param.setMasterSku("1");
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        if (StringUtil.isNotEmpty(businessExtendData) && businessExtendData.contains("submitSkuNum")){
            JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
            Integer submitSkuNum = jsonObject.getInteger("submitSkuNum");
            param.setNum(submitSkuNum);
        }
        //加入原始sku信息
        list.add(param);
        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        if (jsonObject.containsKey(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY)){
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAGCARD_ACTIVITYID_SKUID,"");
            JSONObject jsonObject1 = JsonUtil.parseObject(config);
            Long skuId = jsonObject1.getLong(jsonObject.getString(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY));
            if (skuId == null){
                //关爱卡sku未配置  异常中断
                BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_ACTIVITY_SKU);
            }
            SkuInfoParam param1 = new SkuInfoParam();
            param1.setSkuId(skuId);
            param1.setNum(1);
            //关爱卡sku不需要场景值
            //加入关爱卡固定sku信息
            list.add(param1);
            //活动sku加车
            activitySkuAddCart(diagOrderParam,skuId,1);
        }
        diagOrderParam.setSkuInfoList(list);
    }

    private void setDiagCardSku2MultiSku(DiagOrderParam diagOrderParam) {
        List<SkuInfoParam> skuInfoList = diagOrderParam.getSkuInfoList();

        SkuInfoParam masterSkuInfoParam = new SkuInfoParam();
        String businessScene = diagOrderParam.getBusinessScene();
        Long productId = diagOrderParam.getProductId();
        masterSkuInfoParam.setSkuId(productId);
        masterSkuInfoParam.setMasterSku("1");
        masterSkuInfoParam.setNum(1);
        masterSkuInfoParam.setBusinessScene(Integer.valueOf(businessScene));
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        if (StringUtil.isNotEmpty(businessExtendData) && businessExtendData.contains("submitSkuNum")){
            JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
            Integer submitSkuNum = jsonObject.getInteger("submitSkuNum");
            masterSkuInfoParam.setNum(submitSkuNum);
        }
        //加入原始sku信息
        skuInfoList.add(masterSkuInfoParam);


        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        if (jsonObject.containsKey(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY)){
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAGCARD_ACTIVITYID_SKUID,"");
            JSONObject jsonObject1 = JsonUtil.parseObject(config);
            Long skuId = jsonObject1.getLong(jsonObject.getString(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY));
            if (skuId == null){
                //关爱卡sku未配置  异常中断
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_ACTIVITY_SKU);
            }
            SkuInfoParam careCardSkuInfoParam = new SkuInfoParam();
            careCardSkuInfoParam.setSkuId(skuId);
            careCardSkuInfoParam.setNum(1);
            //关爱卡sku不需要场景值
            //加入关爱卡固定sku信息
            skuInfoList.add(careCardSkuInfoParam);
            //活动sku加车
            activitySkuAddCart(diagOrderParam,skuId,1);
        }

        diagOrderParam.setSkuInfoList(skuInfoList);
    }


    /**
     * 京采豆减免
     * @param diagOrderParam
     */
    private void setJCDDeduction2MultiSku(DiagOrderParam diagOrderParam) {
        String businessExtendData = diagOrderParam.getBusinessExtendData();
        JSONObject jsonObject = JsonUtil.parseObject(businessExtendData);
        if (jsonObject.containsKey(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY)){
            Long activityId = jsonObject.getLong(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY);
            ActivityQueryParam param = new ActivityQueryParam();
            param.setActivityId(activityId);

            ActivityCouponInfoDTO activityCouponInfoDTO = deductionInfoRpc.queryActivityServiceInfo(param);
            if (activityCouponInfoDTO == null || activityCouponInfoDTO.getActivityTypeId() == null){
                //活动异常 异常中断
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_ACTIVITY_NULL);
            }
            Double virtualAmount = activityCouponInfoDTO.getVirtualAmount();
            if (virtualAmount != null){
                ExternalAssetDetail assetDetail = diagOrderParam.getExternalAssetDetail();
                if(assetDetail == null){
                    assetDetail = new ExternalAssetDetail();
                }
                if(assetDetail.getSimpleExternalAssets() == null){
                    assetDetail.setSimpleExternalAssets(Lists.newArrayList());
                }

//                assetDetail.setAssetSum(new BigDecimal(virtualAmount));
                SimpleExternalAsset asset = new SimpleExternalAsset();
                // 虚拟资产类型 610=问诊优惠（互医）  https://cf.jd.com/pages/viewpage.action?pageId=265221246
                asset.setAssetType(610);
                asset.setAmount(new BigDecimal(virtualAmount));
                asset.setCurrentUsedAmount(new BigDecimal(virtualAmount));
                asset.setBusinessScene(Integer.valueOf(diagOrderParam.getBusinessScene()));
                asset.setSkuId(diagOrderParam.getProductId());


                assetDetail.getSimpleExternalAssets().add(asset);
                diagOrderParam.setExternalAssetDetail(assetDetail);
            }
            Integer activityTypeId = activityCouponInfoDTO.getActivityTypeId();
            jsonObject.put(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITYTYPEID_KEY,activityTypeId);
            diagOrderParam.setBusinessExtendData(JsonUtil.toJSONString(jsonObject));
        }
    }

    /**
     * 活动sku加车
     * @param diagOrderParam
     * @param skuId
     * @param i
     */
    private void activitySkuAddCart(DiagOrderParam diagOrderParam, Long skuId, int i) {
        CartAddParam param2 = new CartAddParam();
        param2.setUserPin(diagOrderParam.getUserPin());
        com.jd.newnethp.trade.center.export.core.param.SkuInfoParam  skuInfoParam = new com.jd.newnethp.trade.center.export.core.param.SkuInfoParam ();
        skuInfoParam.setSkuId(skuId);
        skuInfoParam.setNum(i);
        param2.setSkuInfoList(Lists.newArrayList(skuInfoParam));
        param2.setDiagChannel(diagOrderParam.getChannel());
        boolean b = cartTradeServiceRpc.addItems(param2);
        if (!b){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_ACTIVITY_SKU_ADDCART);
        }
    }

    /**
     * 是否是新冠关心的
     *
     * @param businessScene
     * @return
     */
    private boolean isCovid19CallAiBusinessScene(String businessScene){
        return duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_COVID_19_CALL_AI_BUSINESS_SCENES, businessScene);
    }

    /**
     *  设置covid19标
     * @param diagOrderParam
     */
    private void setCovid19Tags(DiagOrderParam diagOrderParam) {
        boolean isCovid19Order = true;

        //是否ai降级
        Boolean degrade = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_COVID_19_CALL_AI_DEGRADE_SWITCH, false);

        if(!degrade){
            String result = intentIdentificationExportRpc.isCovid19(diagOrderParam.getDiseaseDesc());
            //业务默认为新冠标签,因为入口是新冠
            //0为明确返回不为新冠
            if("0".equals(result)){
                isCovid19Order = false;
            }
        }

        if(!isCovid19Order){
            logger.info("DiagOrderServiceImpl->setCovid19Tags,订单不为新冠标,不进行后续处理");
            return;
        }

        Map<String,Object> triageInfo = new HashMap<>();
        triageInfo.put("tags", Sets.newHashSet("covid19"));
        //3为约定的类型(标签类型)
        triageInfo.put("triageFlag", 3);

        String businessParam = diagOrderParam.getBusinessExtendData();
        JSONObject businessObject = JsonUtil.parseObject(businessParam);
        if(businessObject == null){
            businessObject = new JSONObject();
        }
        businessObject.put("triageInfo", triageInfo);
        diagOrderParam.setBusinessExtendData(businessObject.toJSONString());
    }

    /**
     * 设置最新回话id
     * @param diagOrderParam
     */
    private void setLastSid(DiagOrderParam diagOrderParam) {
        logger.info("setLastSid productionId:{}",diagOrderParam.getProductId());
        DoctorAllInfo doctorAllInfo = this.doctorBaseInfoService.getDoctorBySkuId(diagOrderParam.getProductId());
        PatientRelationBaseDTO relationInfo = imMessageExportRpc
                .getRelationInfoByTenantInfo(diagOrderParam.getPatientId(), doctorAllInfo.getDoctorDiagDTO().getPin(),
                        doctorAllInfo.getDoctorDiagDTO().getTenantId());
        // 针对2023年12月19日返现的问题对该逻辑做一些报警的优化
        if (Objects.isNull(relationInfo)){
            return;
        }

        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfo = diagInfoQueryExportRpc
                .getDiagInfoByDiagIdAndUserPin(relationInfo.getDiagId(), relationInfo.getUserPin());
        //todo 抛出异常
        if (Objects.isNull(diagInfo)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_QUERY_DIAG_ERROR);
        }

        String businessParam = diagOrderParam.getBusinessExtendData();
        JSONObject businessObject = new JSONObject();
        if(StringUtil.isNotBlank(businessParam)){
            businessObject = JsonUtil.parseObject(businessParam);
        }
        businessObject.put("gdiagSid", StringUtils.isEmpty(diagInfo.getSid())?diagInfo.getGid():diagInfo.getSid());
        diagOrderParam.setBusinessExtendData(businessObject.toJSONString());
    }

    /**
     * 便捷复诊
     * @param diagOrderParam
     * @param diagOrderSubmitResult
     * @return
     */
    private boolean convenienReview(DiagOrderParam diagOrderParam,com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO diagOrderSubmitResult){
        String businessExtend = diagOrderParam.getBusinessExtendData();
        if(StringUtil.isBlank(businessExtend)){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        Long parentDiagId = businessExtendObject.getLong("parentDiagId");
        if(Objects.isNull(parentDiagId)){
            Profiler.businessAlarm(UmpKeyConstant.SUBMIT_ORDER_CONVENIENT_REVIEW_NO_PARENT_ID,
                    String.format("submitOrder便捷复诊(场景359)提单入参parentDiagId为空!!，pin=%s,logId=[%s]",diagOrderParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 先查询B单
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTOB =
                orderListService.queryValidDiagInfoByParentDiagId(diagOrderParam.getUserPin(),parentDiagId);
        // 查询不到B单判断A单
        if(Objects.isNull(diagInfoDTOB)){
            com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTOA = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(parentDiagId, diagOrderParam.getUserPin());
            // 待接诊或者进行中的且不是取消的
            if(((Objects.equals(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus(),diagInfoDTOA.getDiagnoseStatus()) ||
                    Objects.equals(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus(),diagInfoDTOA.getDiagnoseStatus())) &&
                    !(Objects.equals(CancelStatusEnum.WAIT_CANCEL.getCancelStatus(),diagInfoDTOA.getCancelStatus()) ||
                            Objects.equals(CancelStatusEnum.CANCELED.getCancelStatus(),diagInfoDTOA.getCancelStatus())))){
                return false;
            }else{
                logger.info("DiagOrderServiceImpl->convenienReview A单不是正常进行中的问诊单!");
                throw new BusinessException(AppBusinessErrorCode.PARENT_DIAG_OVER);
            }
        }else{
            // 查询到B单判断B单是否是待支付
            if(Objects.equals(PayStatusEnum.WAIT_PAY.getPayStatus(),diagInfoDTOB.getPayStatus()) &&
                    !(Objects.equals(CancelStatusEnum.WAIT_CANCEL.getCancelStatus(),diagInfoDTOB.getCancelStatus()) ||
                            Objects.equals(CancelStatusEnum.CANCELED.getCancelStatus(),diagInfoDTOB.getCancelStatus()))){
                diagOrderSubmitResult.setDiagId(diagInfoDTOB.getPlatformDiagId());
                diagOrderSubmitResult.setOrderId(diagInfoDTOB.getOrderId());
                return true;
            }
            logger.info("DiagOrderServiceImpl->convenienReview B单不是正常待支付的订单!");
            throw new BusinessException(AppBusinessErrorCode.A_HAVE_B);
        }
    }

    private void buildBusinessData(DiagOrderParam diagOrderParam){
        String businessParam = diagOrderParam.getBusinessExtendData();
        JSONObject businessObject = new JSONObject();
        if(StringUtil.isNotBlank(businessParam)){
            businessObject = JsonUtil.parseObject(businessParam);
        }
        Long configId = businessObject.getLong("configId");
        Integer configType = businessObject.getInteger("configType");
        String material = businessObject.getString("material");
        if(configId != null && configType != null && configType.equals(AdviceConfigEnumCollection.ConfigType.QUERY.getType())){
            businessObject.put("queryWord", material);
        }
        diagOrderParam.setBusinessExtendData(businessObject.toJSONString());
    }
    /**
     * 清除优惠券缓存
     * @param diagOrderParam
     */
    public void flushCache(com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam diagOrderParam){

        DiagOrderCouponDetail diagOrderCouponDetail = diagOrderParam.getDiagOrderCouponDetail();
        if(diagOrderCouponDetail != null){
            List<SimpleRxCouponDto> couponCache = diagOrderCouponDetail.getCouponCache();
            if(CollectionUtil.isNotEmpty(couponCache)){
                for(SimpleRxCouponDto simpleRxCouponDto : couponCache){
                    Set<Long> supportSkuSet = simpleRxCouponDto.getSupportSkuSet();

                    for (Long skuId:supportSkuSet){
                        logger.info("DiagOrderServiceImpl-->flushCache userPin={}", diagOrderParam.getUserPin());
                        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
                        couponRequestDTO.setUserPin(diagOrderParam.getUserPin());
                        couponRequestDTO.setSkuId(skuId);
                        couponRequestDTO.setChannel(diagOrderParam.getChannel());
                        couponInfoService.flushCache(couponRequestDTO);
                    }
                }
            }
        }

        //申请开药提单后清空购物车
        //上线稳定后开关可去掉
        Boolean getPrescriptionClinicSceneSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_PRESCRIPTION_CLINIC_SCENE_SWITCH, false);
        Boolean prescriptionClinicScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PRESCRIPTION_CLINIC_SCENE, diagOrderParam.getBusinessScene());
        if(getPrescriptionClinicSceneSwitch){
            if (prescriptionClinicScene){
                medicineService.truncateShoppingCartV2(diagOrderParam.getPatientId(),diagOrderParam.getTenantType());
            }
        }else {
            if (prescriptionClinicScene){
                medicineService.truncateShoppingCart(diagOrderParam.getPatientId());
            }
        }
    }
    /**
     * 单病种提单-跳转页面判断
     * @param diagOrderParam 接口入参
     * @param diagOrderSubmitResult 返回结果
     *
     * @return 跳转判断结果
     */
    private boolean judgePageJump(DiagOrderParam diagOrderParam, com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO diagOrderSubmitResult) {
        QueryDiagListDTO diagInfo = getDiagInfo(diagOrderParam);
        if (Objects.nonNull(diagInfo)) {
            // 问诊单为待接诊状态直接返回问诊单ID跳待接诊页面
            if (DiagListStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())
                    && CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfo.getCancelStatus())) {
                diagOrderSubmitResult.setDiagId(diagInfo.getPlatformDiagId());
                return true;
            }
            // 存在单病种畅聊包则直接返回问诊单ID跳IM页面
            FollowUpPackageDTO followUpPackage = getFllowUpPackage(diagInfo, diagOrderParam);
            if (Objects.nonNull(followUpPackage) && followUpPackage.getFollowUpPackageType() == 1) {
                diagOrderSubmitResult.setDiagId(diagInfo.getPlatformDiagId());
                return true;
            }
            // 如果问诊单不是结束状态需要关注
            if (!DiagListStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                logger.error("single disease diag status error");
                Profiler.businessAlarm(UmpCustomKeyConstant.SINGLE_DISEASE_DIAG_STATUS_ERROR, System.currentTimeMillis(), "single disease diag status error");
            }
        }
        return false;
    }

    /**
     * 查询诊后畅聊包
     *
     * @param diagInfo 问诊单信息
     * @param diagOrderParam 参数
     * @return 追问包详情
     */
    private FollowUpPackageDTO getFllowUpPackage(QueryDiagListDTO diagInfo, DiagOrderParam diagOrderParam) {
        if (Objects.isNull(diagInfo.getInnerBusinessDataInfo())) {
            return null;
        }
        RightsPackageDTO rightsPackage = new RightsPackageDTO();
        rightsPackage.setDoctorPin(diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin());
        rightsPackage.setUserPin(diagOrderParam.getUserPin());
        rightsPackage.setPatientId(diagOrderParam.getPatientId());
        rightsPackage.setSid(diagInfo.getInnerBusinessDataInfo().getGid() != null ? diagInfo.getInnerBusinessDataInfo().getGid() : diagInfo.getInnerBusinessDataInfo().getSid());
        rightsPackage.setTenantType(diagInfo.getTenantType());
        return rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackage);
    }

    /**
     * 通过患者ID+单病种提单场景值查询问诊单信息
     *
     * @param diagOrderParam 入参
     */
    private QueryDiagListDTO getDiagInfo(DiagOrderParam diagOrderParam) {
        QueryEsListParam queryParam = new QueryEsListParam();
        queryParam.setPageIndex(1);
        queryParam.setPageSize(100);
        queryParam.setPatientId(diagOrderParam.getPatientId());
        queryParam.setBusinessScene(Lists.newArrayList(FrontConstant.SINGLE_DISEASE_CLOSED_LOOP));
        List<QueryDiagListDTO> diagList = orderServiceRpc.queryAllDiagInfoList(ClientUtil.buildNhpClientInfo(null), queryParam);
        if (CollectionUtils.isNotEmpty(diagList)) {
            for (QueryDiagListDTO diag : diagList) {
                JSONObject businessObject = new JSONObject();
                if(StringUtil.isNotBlank(diag.getBusinessData())){
                    businessObject = JsonUtil.parseObject(diag.getBusinessData());
                }
                if (Objects.nonNull(businessObject.getString("careCenterId")) && diagOrderParam.getCareCenterId().equals(businessObject.getString("careCenterId"))) {
                    return diag;
                }
            }
        }
        return null;
    }

    /**
     * 单病种提单-关爱中心单病种项目ID
     * 不存在问诊单，将关爱中心单病种项目的ID放入扩展字段里进行提单操作
     *
     * @param diagOrderParam 接口入参
     */
    private void careCenterIdInit(DiagOrderParam diagOrderParam) {
        String businessParam = diagOrderParam.getBusinessExtendData();
        JSONObject businessObject = new JSONObject();
        if(StringUtil.isNotBlank(businessParam)){
            businessObject = JsonUtil.parseObject(businessParam);
        }
        businessObject.put("careCenterId", diagOrderParam.getCareCenterId());
        diagOrderParam.setBusinessExtendData(businessObject.toJSONString());
    }

    private void reportVideoInit(DiagOrderParam diagOrderParam) {
        String paramExtend = diagOrderParam.getParamExtendData();
        if (StringUtil.isBlank(paramExtend)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject paramExtendObject = JsonUtil.parseObject(diagOrderParam.getParamExtendData());

        String businessExtend = diagOrderParam.getBusinessExtendData();
        JSONObject businessExtendObject = new JSONObject();
        if(StringUtil.isNotBlank(businessExtend)){
            businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        }
        if (!paramExtendObject.containsKey(FrontConstant.CLOUD_VIDEO_REPORT_RECORD_KEY) ) {
            logger.error("DiagOrderServiceImpl->reportInit,没有找到体检报告id");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.REPORT_ID_NOT_FOUND);
        }
        businessExtendObject.putAll(paramExtendObject);
        paramExtendObject.put(FrontConstant.INSPECTION_REPORT_ID_LIST,Arrays.asList(paramExtendObject.get(FrontConstant.CLOUD_VIDEO_REPORT_RECORD_KEY)));
        diagOrderParam.setParamExtendData(paramExtendObject.toJSONString());
        diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());

    }

    /**
     * 药品提单参数构建（免费付费逻辑）
     *
     * @param diagOrderParam 参数
     */
    private void drugProduct(DiagOrderParam diagOrderParam,com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam tradeParam) {

        if(!this.getAB(diagOrderParam.getUserPin(),GrayscaleConstants.DRUG_SUBMIT_ORDER).getGrayscaleResultBool()){
            tradeParam.setAbTestStatus(2);
            return;
        }


        String extendData = diagOrderParam.getParamExtendData();
        JSONObject paramObject = new JSONObject();
        if(StringUtil.isNotBlank(extendData)){
            paramObject = JsonUtil.parseObject(extendData);
        }

        Long drugSkuId = paramObject.getLong("drugSkuId");
        // 查询sku信息，获取二级类目
        SkuInfoVO skuInfo = productInfoRpc.getSkuInfoVO(drugSkuId.toString());
        if (Objects.isNull(skuInfo) || Objects.isNull(skuInfo.getCid2())) {
            logger.info("DiagOrderServiceImpl -> submitOrder -> drugProduct -> skuInfo or cid2 is null, skuInfo={}", JsonUtil.toJSONString(skuInfo));
            return;
        }
        String drugConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRO_DIAG_GUIDE_COMPONENT_DRUG,"");
        if(StringUtil.isNotBlank(drugConfigStr)) {
            String[] cid3List = drugConfigStr.split(",");
            List<String> strings = Arrays.asList(cid3List);
            if(strings.contains(skuInfo.getCid()+"")){
                // 判断免费付费逻辑
                boolean freeYn = judgeFree(FrontConstant.BUSINESS_DRUG_PRODUCTS, paramObject, diagOrderParam.getUserPin());
                if (freeYn) {
                    paramObject.put("mainDataCode","feverFree");
                    paramObject.put("categoryRightId",FrontConstant.BUSINESS_DRUG_PRODUCTS);
                } else {
                    paramObject.put("mainDataCode","basic");
                }
            }
        }

        diagOrderParam.setParamExtendData(paramObject.toJSONString());

    }

    private PageTouchstoneResult getAB(String pin,String testId){
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(pin);
        pageABTestDTO.setBoolDefaultValue(true);
        pageABTestDTO.setPageName(testId);
        return grayscaleService.pageTouchstone(pageABTestDTO);

    }

    private boolean judgeFree(String cid, JSONObject paramObject, String userPin) {
        // 通过二级类目查询权益信息
        RightsInfoDTO param = new RightsInfoDTO();
        param.setThirdBusinessId(cid);
        param.setBusinessName("category");
        RightsInfoDTO rightsInfo = myRightsService.getRightsInfoBySku(param);
        if (Objects.nonNull(rightsInfo) && Objects.nonNull(rightsInfo.getOccupyCode()) && rightsInfo.getOccupyCode() > 0) {
            // 查询是否有药品医生指导免费权益
            OccupyDTO occupyDTO = new OccupyDTO();
            occupyDTO.setUserPin(userPin);
            occupyDTO.setOccupyCode(rightsInfo.getOccupyCode());
            Boolean flag = myRightsService.haveRights(occupyDTO);
            if(flag){
                paramObject.put("needPayHaveRight",1);
            }
            return flag;
        } else {
            logger.info("DiagOrderServiceImpl -> submitOrder -> drugProduct -> judgeFree error, rightsInfo={}", JsonUtil.toJSONString(rightsInfo));
        }
        return false;
    }

    /**
     * 商详页问医生
     * @param param
     */
    private void product(DiagOrderParam param,com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam tradeParam){
        String extendData = param.getParamExtendData();
        JSONObject paramObject = new JSONObject();
        if(StringUtil.isNotBlank(extendData)){
            paramObject = JsonUtil.parseObject(extendData);
        }
        String businessParam = param.getBusinessExtendData();
        JSONObject businessObject = new JSONObject();
        if(StringUtil.isNotBlank(businessParam)){
            businessObject = JsonUtil.parseObject(businessParam);
        }
        Long drugSkuId = paramObject.getLong("drugSkuId");
        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoBySkuId(drugSkuId,"JD8888");
        if(productAdviseDTO != null){
            Set<Integer> tag = new HashSet<>();
            tag.add(CustomerTagEnum.HAVE_COOPERATION.getTagType());
            paramObject.put("customerTags",tag);
        }
        //问诊sku改价需求
        boolean changePrice = grayscaleService.simpleGrayscale(GrayscaleConstants.CHANG_HEALTH_ADVICE_PRICE, param.getUserPin(), true);
        String sceneCode = "basic";
        if(changePrice){
            sceneCode = "healthAdvice";
        }

        if("49".equals(param.getBusinessScene()) || "137".equals(param.getBusinessScene()) || "280".equals(param.getBusinessScene())){
            if(productAdviseDTO == null){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.RIGHT_PRE_FALSE);
            }else{
                if("280".equals(param.getBusinessScene())){
                    businessObject.put("materialId",productAdviseDTO.getMaterialId());
                }else{
                    // 是免费的
                    boolean isFree = cooperativeIsFree(productAdviseDTO,drugSkuId,param.getUserPin(),paramObject);
                    if(isFree){
                        paramObject.put("fastDiagOrderScene",11);
                        paramObject.put("mainDataCode","newCustomer");
                    }else{
                        paramObject.put("mainDataCode",sceneCode);
                    }
                    paramObject.put("cooperativeAgencyId",productAdviseDTO.getCooperationOrgId());
                    Set<Integer> tag = new HashSet<>();
                    tag.add(CustomerTagEnum.HAVE_COOPERATION.getTagType());
                    paramObject.put("customerTags",tag);
                }
            }
        }else if("52".equals(param.getBusinessScene()) || "138".equals(param.getBusinessScene()) || "54".equals(param.getBusinessScene())){
            // 查询类目
            SkuInfoVO skuCategory = this.getCategory(drugSkuId);
            ProductAdviseDTO productAdviseDTOCategory = productAdviseService.queryProductAdviseInfoByCategoryId(Long.valueOf(skuCategory.getCid()),"JD8888");
            if(productAdviseDTOCategory == null){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.RIGHT_PRE_FALSE);
            }else{
                if(FrontConstant.PRODUCT_ADVISE_NOT_NEED_PAY.equals(productAdviseDTOCategory.getNeedUserPay())){
                    paramObject.put("fastDiagOrderScene",12);
                    paramObject.put("mainDataCode","newCustomer");
                    if("52".equals(param.getBusinessScene())){
                        if(this.getAB(param.getUserPin(),GrayscaleConstants.DRUG_SUBMIT_ORDER).getGrayscaleResultBool()){
                            boolean flag = this.judgeFree(FrontConstant.BUSINESS_HEALTH_PRODUCTS, paramObject, param.getUserPin());
                            if(flag){
                                paramObject.put("categoryRightId",FrontConstant.BUSINESS_HEALTH_PRODUCTS);
                            }else{
                                paramObject.remove("fastDiagOrderScene");
                                paramObject.put("mainDataCode",sceneCode);
                            }
                        }else{
                            tradeParam.setAbTestStatus(2);
                        }
                    }
                }else{
                    paramObject.put("mainDataCode",sceneCode);
                }
                paramObject.put("cooperativeAgencyId",productAdviseDTOCategory.getCooperationOrgId());
            }
            businessObject.put("materialId",productAdviseDTOCategory.getMaterialId());
        }
        param.setNeedRx(null);
        param.setBusinessExtendData(businessObject.toJSONString());
        param.setParamExtendData(paramObject.toJSONString());
    }

    private boolean cooperativeIsFree(ProductAdviseDTO productAdviseDTO,Long drugSkuId,String userPin,JSONObject jsonObject){
        if(FrontConstant.PRODUCT_ADVISE_NOT_NEED_PAY.equals(productAdviseDTO.getNeedUserPay())){
            return true;
        }else{
            RightsInfoDTO param = new RightsInfoDTO();
            param.setThirdBusinessId(drugSkuId+"");
            RightsInfoDTO rightsInfoDTO = myRightsService.getRightsInfoBySku(param);
            if(rightsInfoDTO != null && rightsInfoDTO.getOccupyCode() != null && rightsInfoDTO.getOccupyCode() > 0){
                OccupyDTO occupyDTO = new OccupyDTO();
                occupyDTO.setUserPin(userPin);
                occupyDTO.setOccupyCode(rightsInfoDTO.getOccupyCode());
                Boolean flag = myRightsService.haveRights(occupyDTO);
                if(flag){
                    jsonObject.put("needPayHaveRight",1);
                }
                return flag;
            }
        }
        return false;
    }

    private SkuInfoVO getCategory(Long drugSkuId){
        // 无合作的
        logger.info("QuickDiagOrderServiceImpl->getCategory,查询药品");
        Map<Long, Map<String, String>> resultMap;
        //1.调用查询接口
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(String.valueOf(drugSkuId));
        //2.检查查询结果 查询报错重试，查询不到走正常预问诊
        if (skuInfoVO == null) {
            logger.info("QuickDiagOrderServiceImpl->getCategory,查询商品详情为空,放弃执行!");
            return null;
        }
        return skuInfoVO;
    }

    /**
     * 体检相关业务
     * @param diagOrderParam
     */
    private void reportInit(DiagOrderParam diagOrderParam){
        String paramExtend = diagOrderParam.getParamExtendData();
        if (StringUtil.isBlank(paramExtend)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
//        if (diagOrderParam.getPatientId() == null) {
//            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
//        }
        JSONObject paramExtendObject = JsonUtil.parseObject(diagOrderParam.getParamExtendData());

        String businessExtend = diagOrderParam.getBusinessExtendData();
        JSONObject businessExtendObject = new JSONObject();
        if(StringUtil.isNotBlank(businessExtend)){
            businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        }


        if (!paramExtendObject.containsKey("reportId") && !paramExtendObject.containsKey(FrontConstant.INSPECTION_REPORT_ID_LIST)) {
            logger.error("DiagOrderServiceImpl->reportInit,没有找到体检报告id");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.REPORT_ID_NOT_FOUND);
        }

        //<editor-fold desc="小鸟快验">
        if (paramExtendObject.containsKey(FrontConstant.INSPECTION_REPORT_ID_LIST)) {
            String businessId = paramExtendObject.getString("businessId");
            if (StringUtil.isBlank(businessId)) {
                logger.error("DiagOrderServiceImpl->reportInit,没有找到业务id");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
            }

            Boolean validateSignature = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_VALIDATE_SIGNATURE_KEY, false);

            //参数签名校验
            if (validateSignature) {

                String token = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_SIGNATURE_TOKEN_KEY);
                String paramStr = String.format("orderId=%s&patientId=%s", businessId, diagOrderParam.getPatientId());
                String signatureStr = SignatureUtil.getSignatureStr(token, paramStr);
                logger.info("DiagOrderServiceImpl-->reportInit,signatureStr:{}", signatureStr);

                if (!signatureStr.equals(paramExtendObject.getString("signature"))) {

                    logger.error("DiagOrderServiceImpl-->reportInit, 小鸟快验参数签名校验失败");
                    throw BusinessException.asBusinessException(BusinessErrorCode.INVALID_SIGN_VALUE);
                }
            }
            //覆写业务Id
            paramExtendObject.put("businessId",FrontConstant.INSPECTION_BUSINESS_ID_PREFIX + businessId);

        }
        if("307".equals(diagOrderParam.getBusinessScene())){
            QueryUserRightItemParam queryUserRightItemParam = new QueryUserRightItemParam();
            queryUserRightItemParam.setUserPin(diagOrderParam.getUserPin());
            queryUserRightItemParam.setBusinessUserRightItemId(Long.valueOf(diagOrderParam.getBeneficialId()));
            UserRightItemStandardDTO userRightItemStandardDTO = userAccountForAppExportServiceRpc.queryStandardUserRightItemInfo(queryUserRightItemParam);
            businessExtendObject.put("businessRightItemId",userRightItemStandardDTO.getBusinessRightItemId());
        }
        businessExtendObject.putAll(paramExtendObject);
        diagOrderParam.setParamExtendData(paramExtendObject.toJSONString());
        diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());
    }
    /**
     * 根据场景值设置分诊数据
     * @param diagOrderParam
     */
    private void diagTriageInit(DiagOrderParam diagOrderParam){

        //判断 BusinessExtendData 是否为空 为空新创建一个
        JSONObject businessExtendObject = null;
        if(StringUtil.isBlank(diagOrderParam.getBusinessExtendData())){
            businessExtendObject = new JSONObject();
        }else {
            businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        }

        //分诊数据配置信息
        setTriageConfig(diagOrderParam,businessExtendObject);

        //分诊信息添加职业id
        setProfessionId(diagOrderParam,businessExtendObject);

        logger.info("DiagOrderServiceImpl-->diagTriageInit businessExtendObject={}",businessExtendObject.toJSONString());
    }

    /**
     * 海外用户下单校验
     * @param diagOrderParam
     */
    public void isOverSeaMobile(DiagOrderParam diagOrderParam){
        logger.info("DiagOrderServiceImpl-->isOverSeaMobile");
        if(StringUtil.isBlank(diagOrderParam.getBusinessExtendData())){
            return;
        }

        Long productId = diagOrderParam.getProductId();
        if(productId == null){
            return;
        }

        JSONObject businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());

        String phoneCountryCode = businessExtendObject.getString("phoneCountryCode");
        logger.info("DiagOrderServiceImpl-->isOverSeaMobile phoneCountryCode={}",phoneCountryCode);
        if(StringUtil.isNotBlank(phoneCountryCode) && !"86".equals(phoneCountryCode)){
            DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
            doctorServiceQueryClientParam.setSkuId(diagOrderParam.getProductId());
            doctorServiceQueryClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());

            DoctorInfoDetailClientDTO doctorInfoDetail = doctorSearchRpc.queryDoctorInfoBySkuId(doctorServiceQueryClientParam);
            logger.info("DiagOrderServiceImpl-->isOverSeaMobile doctorInfoDetail={}",JsonUtil.toJSONString(doctorInfoDetail));
            if (doctorInfoDetail == null) {
                return ;
            }

            if (CollectionUtil.isEmpty(doctorInfoDetail.getDoctorServiceInfoClientDTO())) {
                return;
            }

            DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(doctorInfoDetail.getDoctorServiceInfoClientDTO().get(0).getServiceTypeId(), doctorInfoDetail.getDoctorServiceInfoClientDTO().get(0).getBusinessTypeId());
            if(diagTypeEnum == null){
               return;
            }

            if(diagTypeEnum.getId() == 30000 || diagTypeEnum.getId() == 30003){
                throw new BusinessException(AppBusinessErrorCode.OVER_SEA_MOBILE_SUBMIT_ORDER_ERROR);
            }
        }
    }



    public void uugParamInit(DiagOrderParam diagOrderParam){
        //拼接主诉
        splicingMainComplaint(diagOrderParam);
        //查BeneficialId
        getBeneficialId(diagOrderParam);
    }

    /**
     * 拼接主诉
     * @param diagOrderParam
     */
    public void splicingMainComplaint (DiagOrderParam diagOrderParam){
        boolean tenantSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.SPLICING_MAIN_COMPLAINT_TENANTID_SWITCH, diagOrderParam.getUserPin(), true);
        String tenantId = "8888";
        if(tenantSwitch){
            tenantId = StringUtil.isNotBlank(diagOrderParam.getTenantType()) ? diagOrderParam.getTenantType() : "JD8888";
        }
        JSONObject businessData = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        Integer type = 1;
        if(businessData.containsKey("reportSourceId")){
            //如果reportSourceId认为是寄回模式的逻辑
            if(Objects.equals(businessData.getString("reportSourceId"),"6")){
                type = 2;
            }
        }
        List<PatientExaminationDTO> patientExaminationDTOS = patientExaminationExportServiceRpc.queryPatientExamination(diagOrderParam.getUserPin(), tenantId, type, null);
        if(CollectionUtil.isNotEmpty(patientExaminationDTOS)){
            String result = patientExaminationDTOS.get(0).getResult();
            logger.info("DiagOrderServiceImpl-->diagTriageInit result={}",result);
            if(StringUtil.isBlank(result)){
                return;
            }
            String resultConfig = null;
            if(Objects.equals(type,1)){
                String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_EXAMINATION_CONFIG, "");
                JSONObject configJson = JSONObject.parseObject(duccConfig);
                logger.info("DiagOrderServiceImpl-->diagTriageInit configJson={}",JsonUtil.toJSONString(configJson));
                 resultConfig = configJson.getString(result);
                logger.info("DiagOrderServiceImpl-->diagTriageInit resultConfig={}",resultConfig);
            }else if(Objects.equals(type,2)){
                JSONObject jsonResult = JsonUtil.parseObject(result);
                if(jsonResult!=null && jsonResult.containsKey("value")){
                    resultConfig = jsonResult.getString("value");
                }
            }
            String diseaseDesc = diagOrderParam.getDiseaseDesc();
            diagOrderParam.setDiseaseDesc(diseaseDesc+resultConfig);
        }
    }

    /**
     * 查BeneficialId
     * @param diagOrderParam
     */
    public void getBeneficialId(DiagOrderParam diagOrderParam){
        if(StringUtil.isBlank(diagOrderParam.getBusinessExtendData())){
            logger.info("DiagOrderServiceImpl-->diagTriageInit businessExtendData is null");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        JSONObject businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        Long servicePackageId = businessExtendObject.getLong("servicePackageId");
        if(servicePackageId == null){
            logger.info("DiagOrderServiceImpl-->diagTriageInit servicePackageId is null");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        List<EmployeeRightItemRpcDTO> rightItems = rightItemRecordExportServiceRpc.getRightItems(diagOrderParam.getUserPin(), servicePackageId);
        if(CollectionUtil.isEmpty(rightItems)){
            logger.info("DiagOrderServiceImpl-->diagTriageInit rightItems is null");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.NO_USABLE_RIGHT);
        }

        Long businessUserRightItemId = null;
        for (EmployeeRightItemRpcDTO employeeRightItemRpcDTO : rightItems){
            //status：状态：1未过期（已生效）、2已过期、3已作废(已退款)、4待生效、5已用完
            Integer status = employeeRightItemRpcDTO.getStatus();
            if(!Objects.equals(status, 1)){
                continue;
            }
            businessUserRightItemId = employeeRightItemRpcDTO.getBusinessUserRightItemId();
            break;
        }
        if(businessUserRightItemId == null){
            logger.info("DiagOrderServiceImpl-->diagTriageInit businessUserRightItemId is null");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.NO_USABLE_RIGHT);
        }
        diagOrderParam.setBeneficialId(businessUserRightItemId+"");
        logger.info("DiagOrderServiceImpl-->diagTriageInit diagOrderParam={}",JsonUtil.toJSONString(diagOrderParam));
    }


    //分诊数据配置信息
    public void setTriageConfig(DiagOrderParam diagOrderParam,JSONObject businessExtendObject){
        logger.info("DiagOrderServiceImpl-->setTriageConfig");
        //分诊数据配置信息
        String businessSceneTriageConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUSINESS_SCENE_TRIAGE_CONFIG,"");
        if(StringUtil.isBlank(businessSceneTriageConfig)){
            return;
        }

        Map<String, JSONObject> skuSceneConfigs = JSONObject.parseObject(businessSceneTriageConfig, HashMap.class);
        String businessScene = diagOrderParam.getBusinessScene();
        JSONObject businessSceneObject = skuSceneConfigs.get(businessScene);
        if(businessSceneObject == null){
            return;
        }

        Set<Map.Entry<String, Object>> entries = businessSceneObject.entrySet();

        for(Map.Entry entry:entries){
            businessExtendObject.put(entry.getKey()+"",entry.getValue());
        }

        diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());
    }

    //分诊信息添加职业id
    public void setProfessionId(DiagOrderParam diagOrderParam,JSONObject businessExtendObject){
        logger.info("DiagOrderServiceImpl-->setProfessionId");

        String businessScene = diagOrderParam.getBusinessScene();
        //只有非医的才放职业Id
        if("297".equals(businessScene) || "347".equals(businessScene) || "348".equals(businessScene)){
            String paramExtend = diagOrderParam.getParamExtendData();
            if (StringUtil.isBlank(paramExtend)) {
                return;
            }
            JSONObject paramExtendObject = JsonUtil.parseObject(diagOrderParam.getParamExtendData());
            Integer professionId = paramExtendObject.getInteger("professionId");
            Long configId = paramExtendObject.getLong("configId");
            JSONObject triageInfo = new JSONObject();
            triageInfo.put("triageFlag",0);
            if(professionId != null) {
                List<Integer> professionIdList = new ArrayList<>();
                professionIdList.add(professionId);
                triageInfo.put("professionTypeSet", professionIdList);
            }
            if(configId != null) {
                AssignControlQueryDTO assignControlQueryDTO = new AssignControlQueryDTO();
                assignControlQueryDTO.setTenantType("JD8888");
                assignControlQueryDTO.setThirdBizId(String.valueOf(configId));
                AssignControlDetailQueryResDTO assignControlDetailQueryResDTO = assignControlExportRpc.queryControl(assignControlQueryDTO);

                if(assignControlDetailQueryResDTO != null && CollectionUtil.isNotEmpty(assignControlDetailQueryResDTO.getProfessionTypeList())){
                    triageInfo.put("professionTypeSet",assignControlDetailQueryResDTO.getProfessionTypeList());
                }
                if(assignControlDetailQueryResDTO != null && CollectionUtil.isNotEmpty(assignControlDetailQueryResDTO.getWhitelistKeyList())){
                    triageInfo.put("whitelistKeyList",assignControlDetailQueryResDTO.getWhitelistKeyList());
                    triageInfo.put("triageFlag",1);
                }
            }
            businessExtendObject.put("triageInfo",triageInfo);
            diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());
        }
    }

    /**
     * 义诊限次回滚
     * @param redisKey
     */
    private void freeLimitRollback(List<String> redisKey){
        if(CollectionUtil.isNotEmpty(redisKey)){
            redisKey.forEach(item-> {
                Long incBy = jimRedisService.incBy(item,1);
                logger.info("DiagOrderServiceImpl-->freeLimitRollback inc key:{},value:{}",item,incBy);
            });
        }
    }

    /**
     * 义诊限制
     * @param diagOrderParam
     */
    private void freeLimit(DiagOrderParam diagOrderParam,List<String> redisKey,DoctorAllInfo doctorAllInfo){
        Map<String,FreeLimitConfig> freeLimitConfigMap = this.getFreeLimitConfig();
        //先查看缓存是否有
        String monthLimitKey = diagOrderParam.getUserPin()+"-"+doctorAllInfo.getDoctorDiagDTO().getDoctorId()+ FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
        String dayLimitKey = diagOrderParam.getUserPin()+FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
        String monthLimitValue = jimRedisService.get(monthLimitKey);
        String dayLimitValue = jimRedisService.get(dayLimitKey);
        logger.info("DiagOrderServiceImpl-->freeLimit init monthLimitKey:{},monthLimitValue:{},dayLimitKey:{},dayLimitValue:{}",monthLimitKey,monthLimitValue,dayLimitKey,dayLimitValue);
        // 当前时间
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // redis中有
        if(StringUtil.isNotBlank(monthLimitValue)){
            if(Long.parseLong(monthLimitValue) <= 0){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.MONTH_FREE_CLINIC_NUM_IS_ZERO);
            }
//        }else{
//            // redis中没有
//            FreeLimitConfig freeLimitDoctorConfig = freeLimitConfigMap.get("doctor");
//            Long seconds = getSubTime(now,df,freeLimitDoctorConfig);
//            jimRedisService.setEx(monthLimitKey,freeLimitDoctorConfig.getLimitNum()+"",seconds,TimeUnit.SECONDS);
        }

        if(StringUtil.isNotBlank(dayLimitValue)){
            if(Long.parseLong(dayLimitValue) <= 0){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.DAY_FREE_CLINIC_NUM_IS_ZERO);
            }
//        }else{
//            // redis中没有
//            FreeLimitConfig freeLimitPatientConfig = freeLimitConfigMap.get("patient");
//            Long seconds = getSubTime(now,df,freeLimitPatientConfig);
//            jimRedisService.setEx(dayLimitKey,freeLimitPatientConfig.getLimitNum()+"",seconds,TimeUnit.SECONDS);
        }
//        Long monthDecrValue = jimRedisService.decrBy(monthLimitKey,1);
//        Long dayDecrValue = jimRedisService.decrBy(dayLimitKey,1);
//        logger.info("DiagOrderServiceImpl-->freeLimit decrNum monthLimitKey:{},monthLimitValue:{},dayLimitKey:{},dayLimitValue:{}",monthLimitKey,monthDecrValue,dayLimitKey,dayDecrValue);
        redisKey.add(monthLimitKey);
        redisKey.add(dayLimitKey);

    }

    /**
     * 获取限制配置
     * @return
     */
    private Map<String,FreeLimitConfig> getFreeLimitConfig(){
        String freeLimitConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.FREE_LIMIT_CONFIG,"");
        logger.info("DiagOrderServiceImpl-->getFreeLimitConfig-->freeLimitConfig:{}",freeLimitConfig);
        Map<String, FreeLimitConfig> freeLimitConfigMap = null;
        if(StringUtil.isNotBlank(freeLimitConfig)){
            try{
                freeLimitConfigMap = JsonUtil.parseObject(freeLimitConfig,new TypeReference<Map<String,FreeLimitConfig>>(){});
            }catch (Exception e){
                logger.info("DiagOrderServiceImpl-->getFreeLimitConfig error",e);
            }
        }
        if(MapUtils.isEmpty(freeLimitConfigMap)){
            freeLimitConfigMap = new HashMap<>();
            FreeLimitConfig doctorConfig = new FreeLimitConfig();
            doctorConfig.setRole("doctor");
            doctorConfig.setLimitType(2);
            doctorConfig.setLimitNum(1);
            doctorConfig.setLimitTimeUnit("MONTH");
            doctorConfig.setLimitTime(1L);
            FreeLimitConfig patientConfig = new FreeLimitConfig();
            patientConfig.setRole("patient");
            patientConfig.setLimitType(2);
            patientConfig.setLimitNum(3);
            patientConfig.setLimitTimeUnit("DAY");
            patientConfig.setLimitTime(1L);
            freeLimitConfigMap.put("doctor",doctorConfig);
            freeLimitConfigMap.put("patient",patientConfig);
        }
        return freeLimitConfigMap;
    }

    private Long getSubTime(LocalDateTime now,DateTimeFormatter df,FreeLimitConfig freeLimitConfig){
        LocalDateTime plusTime = null;
        if(Integer.valueOf(1).equals(freeLimitConfig.getLimitType())){
            if("MINUTE".equals(freeLimitConfig.getLimitTimeUnit())){
                plusTime = now.plusMinutes(freeLimitConfig.getLimitTime());
            }else if("HOUR".equals(freeLimitConfig.getLimitTimeUnit())){
                plusTime = now.plusHours(freeLimitConfig.getLimitTime());
            }else if("DAY".equals(freeLimitConfig.getLimitTimeUnit())){
                plusTime = now.plusDays(freeLimitConfig.getLimitTime());
            }else if("MONTH".equals(freeLimitConfig.getLimitTimeUnit())){
                plusTime = now.plusMonths(freeLimitConfig.getLimitTime());
            }
        }else{
            if("MINUTE".equals(freeLimitConfig.getLimitTimeUnit())){
                LocalDateTime plusTime1 = now.plusMinutes(freeLimitConfig.getLimitTime());
                String plusStr = plusTime1.getYear()+"-"+
                        ((plusTime1.getMonthValue()+"").length()>1 ? plusTime1.getMonthValue() : "0"+plusTime1.getMonthValue())+
                        "-"+((plusTime1.getDayOfMonth()+"").length()>1 ? plusTime1.getDayOfMonth() : "0"+plusTime1.getDayOfMonth())+
                        " "+((plusTime1.getHour()+"").length()>1 ? plusTime1.getHour() : "0"+plusTime1.getHour())+
                        ":"+((plusTime1.getMinute()+"").length()>1 ? plusTime1.getMinute() : "0"+plusTime1.getMinute())+":00";
                plusTime = LocalDateTime.parse(plusStr,df);
            }else if("HOUR".equals(freeLimitConfig.getLimitTimeUnit())){
                LocalDateTime plusTime1 = now.plusHours(freeLimitConfig.getLimitTime());
                String plusStr = plusTime1.getYear()+"-"+
                        ((plusTime1.getMonthValue()+"").length()>1 ? plusTime1.getMonthValue() : "0"+plusTime1.getMonthValue())+
                        "-"+((plusTime1.getDayOfMonth()+"").length()>1 ? plusTime1.getDayOfMonth() : "0"+plusTime1.getDayOfMonth())
                        +" "+((plusTime1.getHour()+"").length()>1 ? plusTime1.getHour() : "0"+plusTime1.getHour())+
                        ":00:00";
                plusTime = LocalDateTime.parse(plusStr,df);
            }else if("DAY".equals(freeLimitConfig.getLimitTimeUnit())){
                LocalDateTime plusTime1 = now.plusDays(freeLimitConfig.getLimitTime());
                String plusStr = plusTime1.getYear()+"-"+
                        ((plusTime1.getMonthValue()+"").length()>1 ? plusTime1.getMonthValue() : "0"+plusTime1.getMonthValue())+
                        "-"+((plusTime1.getDayOfMonth()+"").length()>1 ? plusTime1.getDayOfMonth() : "0"+plusTime1.getDayOfMonth())+" 00:00:00";
                plusTime = LocalDateTime.parse(plusStr,df);
            }else if("MONTH".equals(freeLimitConfig.getLimitTimeUnit())){
                LocalDateTime plusTime1 = now.plusMonths(freeLimitConfig.getLimitTime());
                String plusStr = plusTime1.getYear()+"-"+
                        ((plusTime1.getMonthValue()+"").length()>1 ? plusTime1.getMonthValue() : "0"+plusTime1.getMonthValue())+
                        "-01 00:00:00";
                plusTime = LocalDateTime.parse(plusStr,df);
            }
        }
        Duration durationDay = Duration.between(now,plusTime);
        return durationDay.getSeconds();
    }

    private Long getSubDayTime(LocalDateTime now,DateTimeFormatter df){
        // 加一天以后的时间
        LocalDateTime plusDays = now.plusDays(1);
        // 加一天之后的时间字符串
        String plusDaysStr = plusDays.getYear()+"-"+
                ((plusDays.getMonthValue()+"").length()>1 ? plusDays.getMonthValue() : "0"+plusDays.getMonthValue())+
                "-"+plusDays.getDayOfMonth()+" 00:00:00";
        LocalDateTime plusDaysInit = LocalDateTime.parse(plusDaysStr,df);
        // 加一天后的0点时间和当前时间相减
        Duration durationDay = Duration.between(now,plusDaysInit);
        return durationDay.getSeconds();
    }

    private Long getSubMonthTime(LocalDateTime now,DateTimeFormatter df){
        // 加一个月之后的时间
        LocalDateTime plusMonth = now.plusMonths(1);
        // 加一个月只有的时间字符串
        String dateMonthStr = plusMonth.getYear()+"-"+
                ((plusMonth.getMonthValue()+"").length()>1 ? plusMonth.getMonthValue() : "0"+plusMonth.getMonthValue())+
                "-01 00:00:00";
        LocalDateTime plusMonthInit = LocalDateTime.parse(dateMonthStr,df);
        // 加一个后的1号0点时间和当前时间相减
        Duration durationMonth = Duration.between(now,plusMonthInit);
        return durationMonth.getSeconds();
    }

    @Override
    public DrugDiagOrderResultDTO drugDiagSubmitOrder(DrugDiagOrderParamDTO drugDiagOrderParamDTO) {
        DiagInfoDTOParam diagInfoDTOParam = new DiagInfoDTOParam();
        diagInfoDTOParam.setOrderId(drugDiagOrderParamDTO.getDrugOrderId());
        diagInfoDTOParam.setUserPin(drugDiagOrderParamDTO.getUserPin());
        diagInfoDTOParam.setBusinessScene(drugDiagOrderParamDTO.getBusinessScene());

        DiagInfoDTO diagInfoDTO = null;
        try{
            diagInfoDTO = submitDiagExportRpc.submitDiag(diagInfoDTOParam);
        }catch (BusinessException e){
            logger.info("DiagOrderServiceImpl-->drugDiagSubmitOrder businessError! param:{}",JsonUtil.toJSONString(drugDiagOrderParamDTO),e);
            throw e;
        }catch (Throwable t){
            logger.info("DiagOrderServiceImpl-->drugDiagSubmitOrder systemError! param:{}",JsonUtil.toJSONString(drugDiagOrderParamDTO),t);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        DrugDiagOrderResultDTO dto = new DrugDiagOrderResultDTO();
        BeanUtil.copyProperties(diagInfoDTO,dto);
        if(diagInfoDTO.getDiagId() != null){
            DiagQueryParam diagQueryParam = new DiagQueryParam();
            diagQueryParam.setDiagId(diagInfoDTO.getDiagId());
            diagQueryParam.setInner(InnerVisiable.SHOW.getCode());
            DiagBaseInfoDTO diagBaseInfoDTO = orderServiceRpc.getNethpDiagInfoAndInnerByDiagId(new NhpClientInfo(),diagQueryParam);
            if(diagBaseInfoDTO.getInnerBusinessDataInfo()!=null && diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene()!=null){
                dto.setBusinessScene(diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene());
            }
            dto.setDiagOrderId(diagBaseInfoDTO.getOrderId());
        }
        return dto;
    }

    /**
     * 购物车操作
     * @param param
     */
    private void cartOperation(DiagOrderParam param){
        if(Objects.isNull(param.getProductId()) || param.getProductId()<=0){
            return;
        }
        ShoppingCartParamDTO shoppingCartParamDTO = new ShoppingCartParamDTO();
        shoppingCartParamDTO.setPin(param.getUserPin());
        shoppingCartParamDTO.setSkuId(param.getProductId()+"");
        shoppingCartParamDTO.setChannel(param.getChannel());
        Boolean checkCar = false;
        try{
            checkCar = submitDiagExportRpc.checkCartForSku(shoppingCartParamDTO);
        }catch (Exception e){
            logger.info("DiagOrderServiceImpl-->cartOperation checkCar error!",e);
        }
        // 没有加车
        if(!checkCar){
            // 加车
            submitDiagExportRpc.addToCar(param.getUserPin(),param.getChannel(),param.getProductId());
            // 智能选券
            submitDiagExportRpc.recommendUsableCoupons(param.getUserPin(),param.getChannel());
        }

        // 查看选中的券
        List<com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto> couponResult = submitDiagExportRpc.getCouponCache(param.getUserPin(), param.getChannel());
        if(CollectionUtil.isNotEmpty(couponResult)){
            DiagSumDTO diagSumDTO = submitDiagExportRpc.getNethpOrderSum(param.getUserPin(),param.getChannel(),param.getProductId());
            couponOperation(param,couponResult,diagSumDTO);
        }else{
            param.setDiagOrderCouponDetail(null);
        }
    }

    private void fixDiagOrderCouponDetail(DiagOrderParam param){
        boolean run = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "diagOrderServiceImpl_fixDiagOrderCouponDetail_method_run", false);
        if(!run){
            return;
        }
        if(Objects.isNull(param) || Objects.isNull(param.getDiagOrderCouponDetail())){
            return;
        }

        List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto> couponCache = param.getDiagOrderCouponDetail().getCouponCache();
        BigDecimal couponSum = param.getDiagOrderCouponDetail().getCouponSum();
        if(Objects.isNull(couponSum)){
            couponSum = new BigDecimal(0);
        }

        BigDecimal totalCouponSum = new BigDecimal(0);
        for(com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto couponDTO: couponCache){
            if(Objects.nonNull(couponDTO.getDiscount())){
                totalCouponSum = totalCouponSum.add(couponDTO.getDiscount());
            }
        }

        //计算出来的和传入的不一致
        if(totalCouponSum.compareTo(couponSum) != 0){
            logger.info("DiagOrderServiceImpl->fixDiagOrderCouponDetail,优惠券扣减总金额错误,couponSum:{},修正后:{},couponCache:{}", couponSum, totalCouponSum, JsonUtil.toJSONString(couponCache));
            param.getDiagOrderCouponDetail().setCouponSum(totalCouponSum);
        }
    }


    private void couponOperation(DiagOrderParam param,List<com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto> couponResult,DiagSumDTO diagSumDTO){
        List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto> couponCache = new ArrayList<>();
        for(com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto simpleRxCouponDto : couponResult){
            com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto simpleRxCouponDto1 = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto();
            BeanUtil.copyProperties(simpleRxCouponDto,simpleRxCouponDto1);
            couponCache.add(simpleRxCouponDto1);
        }
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderCouponDetail diagOrderCouponDetail = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderCouponDetail();
        diagOrderCouponDetail.setCouponSum(diagSumDTO.getCouponSum());
        diagOrderCouponDetail.setCouponCache(couponCache);
        param.setDiagOrderCouponDetail(diagOrderCouponDetail);
    }

    /**
     * 购药推荐名医问诊
     *
     * @param param
     */
    private void initFamousDoctorDiagParam(DiagOrderParam param) {
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(param.getParamExtendData())) {
            jsonObject = JsonUtil.parseObject(param.getParamExtendData());
        }

        String extendDataString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUY_DRUG_RECOMMEND_DOCTOR_EXTEND_DATA_KEY);
        DiagLimitInnerData diagLimitInnerData = JsonUtil.parseObject(extendDataString, DiagLimitInnerData.class);
        jsonObject.put("diagLimitInnerData", diagLimitInnerData);
        param.setParamExtendData(jsonObject.toJSONString());
    }

    /**
     * 购药开方
     *
     * @param param
     */
    private void drugRxInit(DiagOrderParam param) {
        String paramExtend = param.getParamExtendData();
        if (StringUtil.isBlank(paramExtend)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject paramExtendJson = JsonUtil.parseObject(paramExtend);
        if (paramExtendJson.get("relevanceDiagId") == null) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Long relevanceDiagId = paramExtendJson.getLong("relevanceDiagId");
        DiagDetailDTO diagDetail = orderServiceRpc.getNethpDiagDetailByDiagId(relevanceDiagId, null);
        param.setUserPin(diagDetail.getDiagInfoDTO().getUserPin());
        param.setDiseaseDesc(diagDetail.getDiagInfoDTO().getDiseaseDesc());
        param.setDiseasePic(diagDetail.getDiagExtendsInfoDTO().getDiseasePic());
    }


    /**
     * 药诊店扩展参数拼接
     *
     * @param param
     */
    private void drugShopInit(DiagOrderParam param) {
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(param.getBusinessExtendData())) {
            jsonObject = JsonUtil.parseObject(param.getBusinessExtendData());
        }
        JSONObject paramJson = StringUtil.isNotBlank(param.getParamExtendData()) ? JsonUtil.parseObject(param.getParamExtendData()) : new JSONObject();
        jsonObject.put("shopId", paramJson.getString("shopId"));
        jsonObject.put("shopName", paramJson.getString("shopName"));
        Map<Long, Integer> drugSkuIds = paramJson.getObject("drugSkuIds", new TypeReference<Map<Long, Integer>>() {
        });
        List<JSONObject> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(drugSkuIds)) {
            for (Long sku : drugSkuIds.keySet()) {
                JSONObject skuJson = new JSONObject();
                skuJson.put("drugId", sku);
                skuJson.put("num", drugSkuIds.get(sku));
                skuList.add(skuJson);
            }

        }
        jsonObject.put("drugIdInfos", skuList);
        jsonObject.put("diseaseLabel", param.getDiseaseLabelList());
        param.setNeedRx(1);
        param.setBusinessExtendData(jsonObject.toJSONString());

    }

    /**
     * 店送扩展字段拼接
     *
     * @param param
     */
    private void drugShopDeliveryInit(DiagOrderParam param) {
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(param.getBusinessExtendData())) {
            jsonObject = JsonUtil.parseObject(param.getBusinessExtendData());
        }
        JSONObject paramJson = StringUtil.isNotBlank(param.getParamExtendData()) ? JsonUtil.parseObject(param.getParamExtendData()) : new JSONObject();
        jsonObject.put("drugParentOrderId", paramJson.getLong("drugOrderId"));
        jsonObject.put("merchantId", paramJson.getString("merchantId"));
        jsonObject.put("shopId", paramJson.getString("shopId"));
        Map<Long, Integer> drugSkuIds = paramJson.getObject("drugSkuIds", new TypeReference<Map<Long, Integer>>() {
        });
        List<JSONObject> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(drugSkuIds)) {
            for (Long sku : drugSkuIds.keySet()) {
                JSONObject skuJson = new JSONObject();
                skuJson.put("skuId", sku);
                skuJson.put("num", drugSkuIds.get(sku));
                skuList.add(skuJson);
            }

        }
        jsonObject.put("drugIdInfos", skuList);
        param.setNeedRx(1);
        param.setBusinessExtendData(jsonObject.toJSONString());

    }

    private void getDiagOrderParam(DiagOrderParam diagOrderParam, com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param) {
        if (diagOrderParam == null) {
            return;
        }
        param.setDoctorId(diagOrderParam.getDoctorId());
        param.setNeedRx(diagOrderParam.getNeedRx());
        param.setBeneficialId(diagOrderParam.getBeneficialId());
        param.setGwParams(diagOrderParam.getGwParams());
        if (diagOrderParam.getDiagOrderCouponDetail() != null) {
            DiagOrderCouponDetail diagOrderCouponDetail = new DiagOrderCouponDetail();
            diagOrderCouponDetail.setCouponSum(diagOrderParam.getDiagOrderCouponDetail().getCouponSum());
            List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto> couponCache = diagOrderParam.getDiagOrderCouponDetail().getCouponCache();
            if (CollectionUtil.isNotEmpty(couponCache)) {
                List<SimpleRxCouponDto> couponCacheTrade = new ArrayList<>();
                for (com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto simpleRxCouponDTO : couponCache) {
                    SimpleRxCouponDto simpleRxCouponDto = new SimpleRxCouponDto();
                    simpleRxCouponDto.setId(simpleRxCouponDTO.getId());
                    simpleRxCouponDto.setCouponType(simpleRxCouponDTO.getCouponType());
                    simpleRxCouponDto.setCouponStyle(simpleRxCouponDTO.getCouponStyle());
                    simpleRxCouponDto.setDiscount(simpleRxCouponDTO.getDiscount());
                    simpleRxCouponDto.setSupportSkuSet(simpleRxCouponDTO.getSupportSkuSet());
                    couponCacheTrade.add(simpleRxCouponDto);
                }
                diagOrderCouponDetail.setCouponCache(couponCacheTrade);
            }
            param.setDiagOrderCouponDetail(diagOrderCouponDetail);
        }
        param.setUserPin(diagOrderParam.getUserPin());
        param.setChannel(diagOrderParam.getChannel());
        param.setSource(diagOrderParam.getSource());
        param.setPayType(diagOrderParam.getPayType());
        param.setPatientId(diagOrderParam.getPatientId());
        param.setDiseaseDesc(diagOrderParam.getDiseaseDesc());
        param.setDiseasePic(diagOrderParam.getDiseasePic());
        param.setProductId(diagOrderParam.getProductId());
        param.setParamExtendData(diagOrderParam.getParamExtendData());
        param.setBusinessExtendData(diagOrderParam.getBusinessExtendData());
        param.setVenderId(diagOrderParam.getVenderId());
        param.setTenantType(diagOrderParam.getTenantType());
        param.setJdv(diagOrderParam.getJdv());
        param.setBusinessScene(diagOrderParam.getBusinessScene());
        param.setPicInfo(diagOrderParam.getPicInfo());
        List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SkuInfoParam> skuInfoList = diagOrderParam.getSkuInfoList();
        if (CollectionUtil.isNotEmpty(skuInfoList)){
            List<com.jd.newnethp.trade.center.export.core.param.SkuInfoParam> skuInfoParams = JsonUtil.parseArray(JsonUtil.toJSONString(skuInfoList), com.jd.newnethp.trade.center.export.core.param.SkuInfoParam.class);
            param.setSkuInfoList(skuInfoParams);
        }
        ExternalAssetDetail externalAssetDetail = diagOrderParam.getExternalAssetDetail();
        if (externalAssetDetail != null){
            com.jd.newnethp.trade.center.export.core.dto.coupon.ExternalAssetDetail externalAssetDetail1 = JsonUtil.parseObject(JsonUtil.toJSONString(externalAssetDetail), com.jd.newnethp.trade.center.export.core.dto.coupon.ExternalAssetDetail.class);
            param.setExternalAssetDetailList(externalAssetDetail1);
        }
        //SEO提单参数处理
        setSeoDiagSource(param);
    }

    /**
     * 设置SEO提单相关参数
     * @param param
     */
    private void setSeoDiagSource(com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam param) {
        logger.info("DiagOrderServiceImpl-->setSeoDiagSource, param:{}",JsonUtil.toJSONString(param));
        //根据开关判断是否设置提单参数
        boolean setSeoSourceSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SET_SEO_SOURCE_SWITCH, false);
        if (!setSeoSourceSwitch) {
            return;
        }
        if (StringUtil.isBlank(param.getBusinessExtendData())) {
            return;
        }
        try {
            JSONObject businessExtendObject  = JsonUtil.parseObject(param.getBusinessExtendData());
            if (!SEO_TAG.equals(businessExtendObject.getString("seoTag"))) {
                logger.info("DiagOrderServiceImpl-->setSeoDiagSource, seoTag:{}",businessExtendObject.getString("seoTag"));
                return;
            }
            if (!SEO_DIAG_SET.contains(String.format("%s%s%s", param.getBusinessScene(), "-", param.getSource()))) {
                logger.info("DiagOrderServiceImpl-->setSeoDiagSource, sceneSource:{}",String.format("%s%s%s", param.getBusinessScene(), "-", param.getSource()));
                return;
            }
            param.setSource(SEO_DIAG_SOURCE);
        } catch (Throwable e) {
            logger.error("DiagOrderServiceImpl-->setSeoDiagSource", e);
        }
    }

    /**
     * 门诊大厅校验号源
     *
     * @param diagOrderParam 条件
     */
    private void verifyHallDoctorStore(DiagOrderParam diagOrderParam) {
        JSONObject paramData=JsonUtil.parseObject(diagOrderParam.getParamExtendData());
        Long storeId=paramData.getLong("storeId");
        Long doctorId=paramData.getLong("doctorId");
        // 查询当前医生最近7天所有号源信息
        HallDoctorParam param = new HallDoctorParam();
        param.setDoctorId(doctorId);
        List<HallDoctorStoreDTO> doctorStoreDTOS = patientHallService.queryDoctorStoreList(param);
        HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(doctorStoreDTOS);
        logger.info("DiagOrderServiceImpl-->submitOrder verifyHallDoctorStore hallStoreVerifyDTO:{}",
                JsonUtil.toJSONString(hallStoreVerifyDTO));
        // 若医生离线,代表未来7天全部号源约满,给予提示
        if (HallOnlineStatusEnum.OFF_LINE.getStatus().equals(hallStoreVerifyDTO.getOnlineStatus())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_STORE_OUT);
        }
         //若医生在线,但不是当前时刻在线,代表当前时刻号源已被预约,给予提示，判断号源是否被占用
        if(storeId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //找到提单的这个号源id
        HallStorePeriodDTO findDto=doctorStoreDTOS.stream().flatMap(item->item.getPeriodList().stream()).filter(item->storeId.equals(item.getStoreId())).findFirst().orElse(null);
        if(findDto == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_CURRENT_STORE_OUT);
        }
        if(!HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(findDto.getStoreStatus())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_CURRENT_STORE_OUT);
        }
        if((System.currentTimeMillis()+10*60*1000)>=findDto.getStoreStartTime().getTime()){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_CURRENT_STORE_TIME);
        }
        //初始化参数
        String businessExtend = diagOrderParam.getBusinessExtendData();
        JSONObject businessExtendObject = new JSONObject();
        if(StringUtil.isNotBlank(businessExtend)){
            businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        }
        businessExtendObject.put("storeTimeSecond",(findDto.getStoreEndTime().getTime()-findDto.getStoreStartTime().getTime())/1000);
        businessExtendObject.put("scheduleService",findDto.getScheduleService());
        businessExtendObject.put("scheduleType",findDto.getScheduleType());
        diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());
        logger.info("DiagOrderServiceImpl-->submitOrder verifyHallDoctorStore success,doctor online now!!!");
    }

    /**
     * 门诊大厅校验号源
     *
     * @param diagOrderParam 条件
     */
    private void verifyHallActiveTime(DiagOrderParam diagOrderParam) {
        JSONObject paramData=JsonUtil.parseObject(diagOrderParam.getParamExtendData());
        Long doctorId=paramData.getLong("doctorId");
        DoctorActiveBO inActivityNow=patientHallDoctorScheduleService.doctorInActivityNow(doctorId);
        if(!inActivityNow.isActive()){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_SCHEDULE_TIME_END);
        }
        //初始化参数
        String businessExtend = diagOrderParam.getBusinessExtendData();
        JSONObject businessExtendObject = new JSONObject();
        if(StringUtil.isNotBlank(businessExtend)){
            businessExtendObject = JsonUtil.parseObject(diagOrderParam.getBusinessExtendData());
        }
        businessExtendObject.put("scheduleService",inActivityNow.getScheduleService());
        businessExtendObject.put("scheduleType",inActivityNow.getScheduleType());
        diagOrderParam.setBusinessExtendData(businessExtendObject.toJSONString());
        logger.info("DiagOrderServiceImpl-->submitOrder verifyHallDoctorStore success,doctor online now!!!");
    }

    private void checkSensitiveWords(String text){
        List<String> sensitiveWords = sensitiveFiltrationUtil.textRedLineDetect(text);
        if(CollectionUtil.isNotEmpty(sensitiveWords)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SENSITIVE_WORD_NOT_ALLOW);
        }
    }

    private String getImgUrlFromScreenResult(String screenResult) {
        if (StringUtil.isBlank(screenResult)) {
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            Object object = mapper.readValue(screenResult, Object.class);
            if (object instanceof Map) {
                Map map = JsonUtil.parseObject(screenResult, Map.class);
                Object diags = map.get("diags");
                if (Objects.nonNull(diags)) {
                    List<Map> mapList = JsonUtil.parseArray(JsonUtil.toJSONString(diags), Map.class);
                    if (CollectionUtil.isNotEmpty(mapList)) {
                        for (Map map1 : mapList) {
                            if (map1.containsKey("oriUrl")) {
                                return map1.get("oriUrl").toString();
                            }
                        }
                    }
                }
            } else if (object instanceof List) {
                List resultList = (List) object;
                Map resultMap = (Map) resultList.get(resultList.size() - 1);
                return resultMap.get("oriUrl").toString();
            }
        } catch (IOException e) {
            logger.error("DiagOrderServiceImpl-->getImgUrlFromScreenResult error", e);
        }
        return null;
    }
}
