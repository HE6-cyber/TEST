package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.ExpectPlusBeneficialRemainDTO;
import com.jd.health.management.platform.employee.export.param.PlusRightsParam;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.*;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.dto.QueryDoctorPhoneDiagServiceParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.FastServiceDoctorBaseDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.DoctorDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.SensitiveDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDiagServiceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.ActivityListUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.*;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CheckDoctorOpenServiceDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.ReceiveCouponBatchRequest;
import com.jd.newnethp.diag.front.center.service.patient.base.param.SearchDoctorListFromESParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.cmppit.rpc.CmpPitJsfServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorWorkStatusService;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataWrapperUnit;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorServiceQueryExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.DoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.scheduletemplate.ScheduleTemplateService;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.man.center.export.SensitiveDiagInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DoctorAffiliationDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.ReceiveCouponRequest;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.color.UserBaseInfoColorExport;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.review.center.export.dto.NewUserTagDTO;
import com.jd.newnethp.diag.review.center.export.service.DoctorFollowExport;
import com.jd.newnethp.trade.center.export.core.param.ArchivesInfoParam;
import com.jd.newnethp.trade.center.export.core.service.basediag.DiagPropertyUpdateExport;
import com.jd.newnethp.trade.center.export.core.service.sensitive.SensitiveDiagMessageExport;
import com.jd.newnethp.trade.center.export.core.service.sensitive.dto.PageBean;
import com.jd.newnethp.trade.center.export.core.service.sensitive.dto.SensitiveMessageDTO;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorServiceInfoDTO;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.enums.DoctorEsSortItemEnum;
import com.jd.pop.nethp.base.export.enums.SortEnum;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.pop.nethp.base.export.param.DoctorEsBaseQueryParam;
import com.jd.pop.nethp.base.export.param.DoctorQueryParam;
import com.jd.pop.nethp.base.export.param.SortParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.nethp.base.export.service.InviteDoctorRecordExportService;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.medical.chronic.protal.sdk.doctor.DoctorChronicQueryService;
import com.jdh.medical.chronic.protal.sdk.doctor.dto.DoctorServiceItemDetailsQueryCondition;
import com.jdh.medical.chronic.protal.sdk.workbench.dto.DoctorServiceItemDTO;
import com.jdh.medical.chronic.protal.sdk.workbench.dto.DoctorServiceItemSkuDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.*;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceBaseClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceQueryParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.evaluate.client.dto.*;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateTimeUnitClientDTO;
import com.jdh.nethp.schedule.client.domain.TimeRangeClientDTO;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import com.jdh.user.front.jsf.export.dto.price.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.mockito.internal.util.collections.Sets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.script.Bindings;
import javax.script.ScriptEngine;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * 医生底层服务
 *
 * @author xuheng
 * @date 2019-01-10 10:29
 */
@Service
public class DoctorBaseInfoServiceImpl implements DoctorBaseInfoService {

    /**
     * logger
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生列表页 快速问诊 坑位
     */
    public static final Integer DOCTOR_LIST_FAST_GIAG_PIT_ID = 2503;

    /**
     * 医生列表页 新人免费问诊 坑位
     */
    public static final Integer DOCTOR_LIST_NEW_USER_DIAG_PIT_ID = 2487;

    /**
     * 便捷复诊标示 1 便捷复诊
     */
    public static final Integer BJFZ_FLAG = 1;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DoctorInfoForAppExportService doctorInfoForAppExportService;

    /**
     * 查询医生白名单（目前仅家庭医生使用）
     */
    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 查询慢病服务信息
     */
    @Autowired
    private DoctorChronicQueryService doctorChronicQueryService;

    @Resource
    private SchedulePlanExportService schedulePlanExportService;
    /**
     * 医生加关注服务
     */
    @Autowired
    private DoctorFollowExport doctorFollowExport;

    /**
     * 医生状态服务
     */
    @Autowired
    private DoctorWorkStatusService doctorWorkStatusService;

    /**
     * 医生信息服务
     */
    @Autowired
    private DoctorInfoService doctorInfoService;

    @Autowired
    private DuccUtil duccUtil;
    /**
     * 优惠券组件
     */
    @Autowired
    private NethpCouponExport nethpCouponExport;

    private static final String OFFLINE_PROMPT = "医生为全职医生，当前时段为医生休息时间，医生上班后会回复您哦";

    @Autowired
    private SensitiveDiagInfoExport sensitiveDiagInfo;

    @Autowired
    private SensitiveDiagMessageExport sensitiveDiagMessageExport;

    /**
     * 医生活动相关服务
     */
    @Autowired
    private ActivityService activityService;

    @Autowired
    private DiagPropertyUpdateExport diagPropertyUpdateExport;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private TenantCommon tenantCommon;

    @Resource
    private RightsService rightsService;
    /**
     * 上架状态
     */
    private final static Integer ON_SELL=8;

    /**
     * 医生服务包
     */
    @Autowired
    private DoctorServicePackageRpc doctorServicePackageRpc;

    @Autowired
    private ScheduleTemplateExportClient scheduleTemplateExportClient;


    @Resource
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    @Value("${com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.token}")
    private String doctorInfoToken;

    /**
     * 购药开方-查询虚拟医生信息
     */
    @Resource
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Resource
    private MyRightsService myRightsService;

    @Resource
    private UserBaseInfoColorExport userBaseInfoColorExport;

    @Resource
    private InviteDoctorRecordExportService inviteDoctorRecordExportService;

    @Resource
    private CmpPitJsfServiceRpc cmpPitJsfServiceRpc;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    CouponInfoService couponInfoService;

    @Autowired
    private PatientHealthFileService patientHealthFileService;

    @Autowired
    private List<FloorDataWrapperUnit> wrapperDoctorTagUnits;

    @Value("${ducc-env}")
    private String env;

    /**
     * AI服务RPC接口
     */
    @Resource
    private NethpAICenterRpc nethpAiCenterRpc;

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Resource
    private DoctorActiveService doctorActiveService;

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    /**
     * pattern description 匹配类
     */
    Pattern pattern = Pattern.compile("(#[0-9,a-z,A-Z]+)");

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;

    @Resource
    private DoctorExportRpc doctorExportRpc;

    @Resource
    private UserInfoSDKService userInfoSDKService;

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    /**
     * vegaEngine
     */
    @Autowired
    private VegaService vegaService;

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private ScheduleTemplateExportClientRpc scheduleTemplateExportClientRpc;

    @Autowired
    private ScheduleTemplateService scheduleTemplateService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Resource
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    @Resource
    private BusinessSourceService businessSourceService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private ActivityListUtil activityListUtil;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private PlusRightsExportServiceRpc plusRightsExportServiceRpc;
    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;
    @Autowired
    private DoctorServiceQueryExportClientRpc doctorServiceQueryExportClientRpc;
    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;

    @Override
    public List<CmpPictureDTO> queryDoctorListWzWindow(String userPin) {
        // 降级开关
        Boolean showPit = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIST_PIT_DEGRADATION_KEY, Boolean.TRUE);
        if (showPit) {
            List<CmpPictureDTO> cmpPictures;
            NewUserTagDTO newUser = myRightsService.getNewUserRight(userPin, 2);
            logger.info("DoctorBaseInfoServiceImpl -> queryDoctorListWzWindow, userPin={}, showPit={}, newUser={}", userPin, showPit, JsonUtil.toJSONString(newUser));
            if (Objects.nonNull(newUser) && Objects.nonNull(newUser.getShowOrderEntry()) && newUser.getShowOrderEntry()) {
                cmpPictures = cmpPitJsfServiceRpc.getPicturesByPitId(DOCTOR_LIST_NEW_USER_DIAG_PIT_ID);
            } else {
                cmpPictures = cmpPitJsfServiceRpc.getPicturesByPitId(DOCTOR_LIST_FAST_GIAG_PIT_ID);
            }
            return cmpPictures;
        }
        return new ArrayList<>();
    }

    @Override
    public Boolean inviteDoctor(String userPin, String inviteDoctorId) {
        logger.info("DoctorBaseInfoServiceImpl -> inviteDoctor, userPin={}, inviteDoctorId={}", userPin, inviteDoctorId);
        if (StringUtils.isBlank(jimRedisService.get(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + userPin + inviteDoctorId))) {
            Result<String> mobileResult = userBaseInfoColorExport.getMobileByPin(RxClientUtil.getRxClientDTO(null), userPin);
            logger.info("DoctorBaseInfoServiceImpl -> inviteDoctor, mobileResult={}", JsonUtil.toJSONString(mobileResult));
            if (Objects.isNull(mobileResult)) {
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
            if (Objects.isNull(mobileResult.getData())) {
                throw new BusinessException(AppBusinessErrorCode.INVITE_DOCTOR_USER_MOBILE_NULL);
            }
            InviteDoctorRecordDTO inviteDoctorRecord = new InviteDoctorRecordDTO();
            inviteDoctorRecord.setInvitePin(userPin);
            inviteDoctorRecord.setInvitePhone(mobileResult.getData());
            inviteDoctorRecord.setInviteDocId(inviteDoctorId);
            JsfResult result = inviteDoctorRecordExportService.inviteDoctor(inviteDoctorRecord);
            logger.info("DoctorBaseInfoServiceImpl -> inviteDoctor, result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && (Boolean)result.getData()) {
                jimRedisService.setEx(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + userPin + inviteDoctorId, "ok", 24, TimeUnit.HOURS);
                return true;
            } else {
                logger.error("DoctorBaseInfoServiceImpl -> inviteDoctor -> call inviteDoctorRecordExportService.inviteDoctor error: {}", JsonUtil.toJSONString(result));
            }
        }
        return false;
    }
    /**
     * 搜索医生列表
     *
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorSearchResultDTO
     */
    @Override
    public DoctorSearchResultDTO searchDoctorList(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize) {

        if (doctorListParamDTO == null) {
            doctorListParamDTO = new DoctorListParamDTO();
        }
        Boolean enablePrivateDomain = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENABLE_PRIVATE_DOMAIN_SWITCH, false);
        //公私域打通，添加租户id，添加开关
        if(enablePrivateDomain){
            String tenantId = getTenderId();
            doctorListParamDTO.setTenantId(tenantId);
        }
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParamDTO, pageIndex, pageSize);
        DoctorSearchResultDTO doctorSearchResultDTO = buildDoctorSearchResultDTOViaDoctorForPageDTO(doctorForPageDTO,null);
        return doctorSearchResultDTO;
    }

    /**
     * 获取租户id
     * @return
     */
    private String getTenderId(){
        String tenantId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_DOMAIN_TENANT_ID_KEY, "");
        return tenantId;
    }

    @Override
    public DoctorDetailDTO queryDoctorDetail(DoctorDetailParam param, JSONObject jsonObject) {
        logger.info("DoctorBaseInfoServiceImpl --> queryDoctorDetail,doctorId={},param={},jsonObject={}", param.getDoctorId(), JsonUtil.toJSONString(param),JsonUtil.toJSONString(jsonObject));
        if (tenantCommon.enablePublicPrivateTenant()) {
            DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
            clientParam.setDoctorId(param.getDoctorId());
            clientParam.setDoctorPin(param.getPin());
            clientParam.setSource(param.getSource());
            clientParam.setBusinessTypeList(param.getBusinessTypeList());
            //clientParam.setTenantId(getTenderId());
            clientParam.setBusinessMode(BusinessModeEnum.PUBLIC_DOMAIN.getCode());
            clientParam.setStatus(-1);
            logger.info("DoctorBaseInfoServiceImpl --> queryDoctorDetail,doctorId={},clientParam={}", param.getDoctorId(), JsonUtil.toJSONString(clientParam));
            com.jd.medicine.b2c.base.export.domain.JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorInfoByDocId(clientParam, new NhpClientInfo());
            logger.info("DoctorBaseInfoServiceImpl-->queryDoctorDetail,查询医生详细信息. pin:{},result:{}", param.getPin(), JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                // 云影像时 只展示基本图文服务
                Integer inquiryGuideScene = jsonObject==null?null:jsonObject.getInteger(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE);
                if (inquiryGuideScene != null && inquiryGuideScene == 4) {
                    filtrationWhiteServicelist(result.getData());
                }
                //参数转换
                return publicPrivateConvertDoctorDetailDTO(result.getData(), param,jsonObject);
            }
        }else {
            logger.info("不启用私域查询分支代码开始-》》》");
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(param.getDoctorId());
            doctorDetailClientParam.setDoctorPin(param.getPin());
            doctorDetailClientParam.setTenantId("JD8888");
            doctorDetailClientParam.setBusinessTypeList(param.getBusinessTypeList());
            doctorDetailClientParam.setOnSellStatus(true);
            com.jd.medicine.b2c.base.export.domain.JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorInfoByDocId(doctorDetailClientParam, ClientUtil.buildClientInfo(doctorInfoToken));
            logger.info("DoctorBaseInfoServiceImpl-->queryDoctorDetail,查询医生详细信息. pin:{},result:{}", param.getPin(), JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                Integer inquiryGuideScene = jsonObject==null?null:jsonObject.getInteger(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE);
                if (inquiryGuideScene != null && inquiryGuideScene == 4) {
                    filtrationWhiteServicelist(result.getData());
                }
                //参数转换！！！！！！医生详情如果有参数变动这里一定要加要不前台不会显示
                return toDoctorDetailNew(result.getData(), param,jsonObject);
            }
        }
        return new DoctorDetailDTO();
    }

    private DoctorDetailDTO convertDoctorDetailDTO(DoctorInfoDetailClientDTO dto, List<DoctorServiceInfoClientDTO> serviceInfoList) {
        DoctorServiceInfoClientDTO firstDto = new DoctorServiceInfoClientDTO();
        if (serviceInfoList != null && serviceInfoList.size() > 0) {
            firstDto = serviceInfoList.get(0);
        }

        DoctorDetailDTO doctor = new DoctorDetailDTO();
        doctor.setDoctorId(dto.getDoctorId());
        doctor.setDescription(dto.getDoctorIntro());
        //doctor.setFrom(dto.getHospitalGradeName());
        doctor.setHospitalName(dto.getHospitalName());
        doctor.setImageUrl(dto.getDoctorHeadPic());
        //doctor.setIsFanzhenfeiStr(isFanzhenfeiStr);
        doctor.setName(dto.getDoctorName());
        doctor.setPefer(dto.getDoctorGoodAt());
        doctor.setPrice(firstDto.getJdPrice() != null ? firstDto.getJdPrice().toString() : null);
        doctor.setSectionName(dto.getDepartmentName());
        if(dto.getFamous()==null){
            doctor.setStar(false);
        }else {
            doctor.setStar(dto.getFamous());
        }        doctor.setTeacherId(dto.getDoctorId());
        doctor.setTeacherTitle(dto.getDoctorTitleName());
        doctor.setTeamId(dto.getHospitalId());
        doctor.setSecondDepartId(dto.getSecondDepartId());
        doctor.setSecondDepartName(dto.getSecondDepartName());

        //补全北京cf文档的字段
        doctor.setDoctorSex(dto.getDoctorSex());
        doctor.setDoctorHeadPic(dto.getDoctorHeadPic());
        doctor.setDoctorTitleId(dto.getDoctorTitleId());
        doctor.setHospitalId(dto.getHospitalId());
        doctor.setHospitalGradeId(dto.getHospitalGradeId());
        doctor.setHospitalGradeName(dto.getHospitalGradeName());
        doctor.setDepartmentId(dto.getDepartmentId());
        if(dto.getFamous()==null) {
            doctor.setFamous(false);
        }else {
            doctor.setFamous(dto.getFamous());
        }
        if(dto.getFastRx()==null) {
            doctor.setFastRx(false);
        }else {
            doctor.setFastRx(dto.getFastRx());
        }
        /** 虚拟医生标记 */
        doctor.setFictitiousFlag(dto.getFictitiousFlag());
        /** 协会**/
        doctor.setPartnerCode(dto.getPartnerCode());
        doctor.setPartnerName(dto.getPartnerName());
        doctor.setPartnerIcon(dto.getPartnerLogo());
        /** 是否是风控医生 1：是 0：否 */
        doctor.setRiskDoctor(dto.getRiskDoctor());
        doctor.setJobType(dto.getJobType());

        return doctor;
    }
    /**
     * 主数据医生详情与export接口出参转换
     *
     * @param dto
     * @param param
     * @return
     */
    private DoctorDetailDTO toDoctorDetailNew(DoctorInfoDetailClientDTO dto, DoctorDetailParam param,JSONObject jsonObject) {
        if (dto == null) {
            return null;
        }
        //新接口
        List<DoctorServiceInfoClientDTO> serviceInfoList = dto.getDoctorServiceInfoClientDTO();
        logger.info("->DoctorBaseInfoServiceImpl-->toDoctorDetailNew, 服务列表,serviceInfoList={}",JsonUtil.toJSONString(serviceInfoList));

        if (serviceInfoList == null){
            return new DoctorDetailDTO();
        }
        DoctorDetailDTO doctor = convertDoctorDetailDTO(dto, serviceInfoList);
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(dto.getDoctorId());
        //获取医生对应的活动信息
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);
        logger.info("->DoctorBaseInfoServiceImpl-->toDoctorDetailNew,获取医生活动信息|activityMap={}", JsonUtil.toJSONString(activityMap));
        List<Services> sersList = new ArrayList<>();
        doctor.setServiceList(sersList);
        Map<String,ServiceDescriptionConfig> descConfig = this.getDescConfig();
        Map<String,ServiceTypeNameReplaceConfig> typeNameConfig = this.getTypeNameConfig();

        // 展示慢病服务
        Services slowService = null;
        Services serviceLimitTime = null;
        Services serviceLimitRound = null;
        Services minPhoneService = null;
        Services privateDoctorService = null;
        Integer professionType = null;
        if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList()) && dto.getProfessionInfoList().get(0) != null) {
            professionType = dto.getProfessionInfoList().get(0).getProfessionType();
        }
        if (CollectionUtil.isNotEmpty(serviceInfoList)) {
            for (DoctorServiceInfoClientDTO item : serviceInfoList) {
                if (item == null ){
                    continue;
                }
                // 屏蔽海外服务（临时补丁）
                if (SceneCodeEnum.overseas.getCode().equals(item.getSceneCode())) {
                    continue;
                }

                // 慢病服务统一处理
                if (BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType().equals(item.getBusinessTypeId())) {
                    slowService = getDoctorServiceInfoClientDTO(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                    continue;
                }

                if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(item.getBusinessTypeId())) {
                    String skuId = item.getSkuId().toString();
                    String doctorId = dto.getDoctorId().toString();
                    ClientInfo clientInfo = getClientInfo();
                    Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId, skuId, clientInfo);
                    if (schedulePlanListByOrgId == null || schedulePlanListByOrgId.getData() == null || schedulePlanListByOrgId.getData().isEmpty()) {
                        continue;
                    }
                }
                // 普通图文轮次限制和时长限制的处理,
                // 如果轮次和时常的普通图文都出现了，记录下， 当前使用有限轮次
                if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(item.getServiceTypeId())
                        && BusinessTypeEnum.COMMON.getType().equals(item.getBusinessTypeId())){
                    if (SceneCodeEnum.basic.getCode().equals(item.getSceneCode())){
                        serviceLimitTime = getDoctorServiceInfoClientDTO(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                        continue;
                    }else if (SceneCodeEnum.ROUND.getCode().equals(item.getSceneCode())){
                        serviceLimitRound = getDoctorServiceInfoClientDTO(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                        continue;
                    }
                }

                //电话问诊返回价格最低服务
                if (ServiceTypeEnum.PHONE.getId().equals(item.getServiceTypeId())
                        && BusinessTypeEnum.COMMON.getType().equals(item.getBusinessTypeId())){
                    Services phoneService = getDoctorServiceInfoClientDTO(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                    if(minPhoneService == null){
                        minPhoneService = phoneService;
                    }else{
                        String oldPrice = minPhoneService.getCurrentPrice();
                        BigDecimal oldBigDecimal = new BigDecimal(oldPrice);
                        String newPrice = phoneService.getCurrentPrice();
                        BigDecimal newBigDecimal = new BigDecimal(newPrice);
                        if (newBigDecimal.compareTo(oldBigDecimal) < 0){
                            //找价格最低的
                            minPhoneService = phoneService;
                        }
                    }
                    continue;
                }

                //屏蔽“报告解读”服务
                if (SceneCodeEnum.PHYSICAL_REPORT_BASIC.getCode().equals(item.getSceneCode())) {
                    continue;
                }

                sersList.add(getDoctorServiceInfoClientDTO(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType));
                doctor.setFrom(item.getSourceName());
            }
        }
        if (slowService != null) {
            slowService.setServiceTypeName(FrontConstant.SLOW_DISEASE_NAME);
            sersList.add(slowService);
        }

        if (minPhoneService != null){
            logger.info("->DoctorBaseInfoServiceImpl-->toDoctorDetail, 价格最低的电话问诊:minPhoneService={}", JsonUtil.toJSONString(minPhoneService));
            sersList.add(minPhoneService);
        }
        if (privateDoctorService != null){
            logger.info("->DoctorBaseInfoServiceImpl-->toDoctorDetail, 价格最低的私人医生服务，privateDoctorService={}", JsonUtil.toJSONString(privateDoctorService));
            sersList.add(privateDoctorService);
        }

        //普通图文轮次限制和时长限制的处理, 优先轮次
        if (serviceLimitTime != null && serviceLimitRound != null){
            sersList.add(serviceLimitRound);
        }else{
            if (serviceLimitTime !=null){
                sersList.add(serviceLimitTime);
            }
            if (serviceLimitRound !=null){
                sersList.add(serviceLimitRound);
            }
        }

        doctor.setPatientEvaluationRate(dto.getPatientEvaluationRate());
        doctor.setReceivePatientNum(dto.getReceivePatientNum());
        doctor.setAverageResponseTime(dto.getAverageResponseTime());
        doctor.setFullRecommend(dto.getFullRecommend());
        if(dto.getAffiliationList()!=null){
            List<DoctorAffiliationDetailDTO> detailDTOS = new ArrayList<>(dto.getAffiliationList().size());
            doctor.setDoctorAffiliationDetailDTOS(detailDTOS);
            for(DoctorAffiliationClientDTO doctorAffiliationDTO : dto.getAffiliationList()){
                DoctorAffiliationDetailDTO detailDTO = new DoctorAffiliationDetailDTO();
                BeanUtil.copyProperties(doctorAffiliationDTO,detailDTO);
                detailDTOS.add(detailDTO);
            }
        }
        doctor.setPhone(dto.getPhone());
        doctor.setBodyImg(dto.getBodyImg());
        doctor.setDocVedioUrl(dto.getDocVedioUrl());
        doctor.setDocVedioPic(dto.getDocVedioPic());
        doctor.setLandline(dto.getLandline());
        logger.info("->DoctorBaseInfoServiceImpl-->toDoctorDetail,|最终服务列表| sersList={}",JsonUtil.toJSONString(sersList));

        try {
            //当前是否已关注
            setFollowStatus(param, doctor);
            //设置名医天团相关标签及直播属性
            setFamousDoctorInfo(dto, doctor);
            //设置活动相关标签
            setActivityTag(doctor, activityMap);
            //仅全职医生设置工作状态
            if (Integer.valueOf(2).equals(dto.getJobType())) {
                //设置医生“工作状态”与关诊文案
                setWorkStatus(doctor, dto);
            }
            //获取医生近30分钟活跃记录，并设置轮播展示数据
            setActivityRecord(doctor, param);
            //设置医生第一执业地点
            setOriginalPracticePlace(doctor);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->toDoctorDetail,e",e);
        }
        setMinPriceServicePackageToService(doctor,jsonObject);
//        processMultiPhoneDiagSku(doctor);
        addDiagTypeAndTime(sersList);
        serviceSort(doctor,sersList);
        // 设置医院简称的第一个简称
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(Sets.newSet(doctor.getHospitalId()));
        doctor.setHospitalDescOne(hospitalDescOneMap.get(doctor.getHospitalId()));
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctor),Arrays.asList("hospitalName", "hospitalDescOne"),String.valueOf(doctor.getHospitalId()),doctor.getClass());
        logger.info("DoctorBaseInfoServiceImpl-->toDoctorDetail,doctor={}",JsonUtil.toJSONString(doctor));
        return doctor;
    }
    /**
     * 设置医生工作状态
     *
     * @param doctor
     * @param dto
     */
    private void setWorkStatus(DoctorDetailDTO doctor, DoctorInfoDetailClientDTO dto) {
        //根据doctorId获取医生信息
        DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(dto.getDoctorId());
        logger.info("DoctorBaseInfoServiceImpl-->setWorkStatus, doctorBaseDTO={}", JsonUtil.toJSONString(doctorBaseDTO));
        //获取医生工作状态
        Integer workSatus = doctorWorkStatusService.queryDoctorWorkStatus(doctorBaseDTO.getPin());
        doctor.setWorkStatus(workSatus);
        //如果医生状态不是“开诊”时，返回提示文案
        if (!FrontConstant.DOCTOR_WORK_STATUS_WORKING.equals(workSatus)) {
            String offlinePrompt = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_CLOSE_CLINICAL_PROMPT, OFFLINE_PROMPT);
            doctor.setOfflinePrompt(offlinePrompt);
        }
    }
    private Services getDoctorServiceInfoClientDTO(Long doctorId, DoctorServiceInfoClientDTO item, Map<String, ActivitySkuDTO> activityMap,
                                                   Map<String,ServiceDescriptionConfig> descConfig,Map<String,ServiceTypeNameReplaceConfig> typeNameConfig,
                                                   String userPin,Integer professionType) {
        Services sers = new Services();
        if (item.getJdPrice() == null){
            throw  new BusinessException(AppBusinessErrorCode.SERVICE_PRICE_ERROR);
        }
        // 保留两位小数
        String jdPrice = item.getJdPrice().setScale(2,BigDecimal.ROUND_HALF_UP).toString();
        sers.setJdPrice(jdPrice);
        sers.setCurrentPrice(item.getCurrentPrice() != null ? item.getCurrentPrice().setScale(2,BigDecimal.ROUND_HALF_UP).toString() : jdPrice);
        sers.setSessionRound(item.getSessionRound());
        ActivitySkuDTO activitySkuDTO = activityMap.get(doctorId+"-"+item.getSkuId());
        //如果医生活动信息不为null  再去封装获得信息
        if (activitySkuDTO != null){
            sers.setActivityId(activitySkuDTO.getActivityId());
            sers.setActivityEndTime(activitySkuDTO.getActivityEndTime());
            sers.setActivityStartTime(activitySkuDTO.getActivityStartTime());
            sers.setActivityRemainingNum(activitySkuDTO.getRemainingNum());
            sers.setActivityScope(activitySkuDTO.getDoctorActivityScope());
            sers.setActivityType(activitySkuDTO.getActivityType());
        }

        sers.setServiceTypeId(item.getServiceTypeId());
        sers.setServiceTypeName(item.getServiceTypeName());
        sers.setSkuId(item.getSkuId());

        sers.setSourceId(item.getSourceId());
        sers.setSourceName(item.getSourceName());
        sers.setSkuImg(item.getSkuImg());
        sers.setSkuName(item.getSkuName());
        //
        sers.setServiceUserNum(item.getServiceUserNum());
        sers.setOnSellStatus(item.getOnSellStatus());

        sers.setSceneCode(item.getSceneCode());
        sers.setBusinessTypeId(item.getBusinessTypeId());
        sers.setTeamId(item.getTeamId());
        sers.setTeamName(item.getTeamName());
        sers.setTeamMemberAmount(item.getTeamMemberAmount());
        sers.setMainSceneCode(item.getSceneCode());
        sers.setServiceGroupId(item.getServiceGroupId());
        //设置服务活动相关信息
        setDoctorDetailActivityInfo(doctorId, sers, activityMap, userPin);

        // 设置描述信息按照配置来搞
        sers.setDescription(this.getDescription(doctorId,item,descConfig,activityMap,userPin));

        // 设置服务名称替换，按照配置来搞
        sers.setServiceTypeName(this.replaceTypeName(item,typeNameConfig, professionType));
        return sers;
    }

    /**
     * 补充服务描述信息，由duccp配置和item中的Integer属性和String属性来定
     * @param skuInfo
     * @return
     */
    private String getDescription(Long doctorId,DoctorServiceInfoClientDTO skuInfo,Map<String,ServiceDescriptionConfig> descConfig,
                                  Map<String, ActivitySkuDTO> activityMap,String userPin) {
        //拼装key
        String key = skuInfo.getServiceTypeId()+"_"+skuInfo.getBusinessTypeId()+"_"+skuInfo.getSceneCode();

        if(activityMap.containsKey(doctorId+"-"+skuInfo.getSkuId())){
            ActivitySkuDTO activitySkuDTO = activityMap.get(doctorId+"-"+skuInfo.getSkuId());
            if(ActivityTypeAndTagTypeRefEnum.VOLUNTEER_DIAG_ACTIVITY.getActivityType().equals(activitySkuDTO.getActivityType())
                    && "1_0_basic".equals(key) && activitySkuDTO.getRemainingNum()!=null && activitySkuDTO.getRemainingNum() > 0){
                String monthLimitKey = userPin+"-"+doctorId+ FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
                String dayLimitKey = userPin+FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
                String monthLimit = jimRedisService.get(monthLimitKey);
                String dayLimit = jimRedisService.get(dayLimitKey);
                logger.info("DoctorBaseInfoServiceImpl-->getDescription,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}",
                        monthLimitKey, dayLimitKey,monthLimit, dayLimit);
                if((StringUtil.isNotBlank(monthLimit) && Long.parseLong(monthLimit) <= 0) ||
                        (StringUtil.isNotBlank(dayLimit) && Long.parseLong(dayLimit) <= 0)){
                    return "";
                }
                return descConfig.get("1_0_sessionRound_ab").getDefaultDesc();
            }
        }

        if(MapUtils.isNotEmpty(descConfig) && descConfig.containsKey(key)){
            ServiceDescriptionConfig descriptionConfig = descConfig.get(key);
            String description = descriptionConfig.getDescription();
            if (StringUtil.isBlank(description)){
                return descriptionConfig.getDefaultDesc();
            }
            Matcher matcher = pattern.matcher(description);
            //找到所有的替换项，从返回类中提取
            try{
                while (matcher.find()) {
                    String skuParam = matcher.group();
                    String skuKey = skuParam.substring(1);
                    String methodName = "get" + skuKey.substring(0, 1).toUpperCase() + skuKey.substring(1);
                    Method method = skuInfo.getClass().getMethod(methodName, null);
                    Object insteadValue = method.invoke(skuInfo);
                    String replace = "\\(" + skuParam + "\\)";
                    if (insteadValue instanceof Integer) {
                        Integer value = (Integer) insteadValue;
                        description = description.replaceAll(replace, String.valueOf(value));
                    } else if (insteadValue instanceof String) {
                        String value = (String) insteadValue;
                        description = description.replaceAll(replace, value);
                    } else {
                        throw new RuntimeException("无法处理的描述处理类型");
                    }
                }
            }catch (Exception e){
                logger.warn("处理服务描述转换出现错误，使用默认的描述，description={},e={},",description,e.getMessage(),e);
                return descriptionConfig.getDefaultDesc();
            }
            return description;
        }
        return "";
    }

    /**
     * 公私域接口转换医生详情
     * @param dto
     * @param param
     * @param jsonObject
     * @return
     */
    private DoctorDetailDTO publicPrivateConvertDoctorDetailDTO(DoctorInfoDetailClientDTO dto, DoctorDetailParam param, JSONObject jsonObject){
        if (dto == null) {
            return null;
        }
        List<DoctorServiceInfoDTO> serviceInfoList =new ArrayList<>();
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTOList = dto.getDoctorServiceInfoClientDTO();
        if(CollectionUtils.isNotEmpty(doctorServiceInfoClientDTOList)) {
            for (DoctorServiceInfoClientDTO item : doctorServiceInfoClientDTOList) {
                DoctorServiceInfoDTO target=new DoctorServiceInfoDTO();
                BeanUtils.copyProperties(item,target);
                serviceInfoList.add(target);
            }
        }
        DoctorDetailDTO doctor = builderDoctorDetailDTO(dto, serviceInfoList);
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(dto.getDoctorId());
        //获取医生对应的活动信息
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);
        List<Services> sersList = new ArrayList<>();
        doctor.setServiceList(sersList);
        Map<String,ServiceDescriptionConfig> descConfig = this.getDescConfig();

        Map<String,ServiceTypeNameReplaceConfig> typeNameConfig = this.getTypeNameConfig();

        // 展示慢病服务
        Services slowService = null;
        Services serviceLimitTime = null;
        Services serviceLimitRound = null;
        Services surveyPlanService = null;
        if (CollectionUtils.isNotEmpty(serviceInfoList)) {
            for (DoctorServiceInfoDTO item : serviceInfoList) {
                // 屏蔽海外服务（临时补丁）
                if (SceneCodeEnum.overseas.getCode().equals(item.getSceneCode())) {
                    continue;
                }
                // 便捷复诊功能开关开关
                Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
                // 便捷复诊AB方案 开关开关
                Boolean fastServiceABFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH_AB, true);
                // 图文追问 便捷复诊 新增服务服务是不是展示逻辑
                if (Objects.nonNull(item.getSceneCode())
                        && ServiceTypeEnum.IMAGE_TEXT.getId().equals(item.getServiceTypeId())
                        && BusinessTypeEnum.COMMON.getType().equals(item.getBusinessTypeId())
                        && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(item.getSceneCode())
                        && fastServiceFlag) {
                    // 便捷复诊AB方案打开。不满足AB规则的过滤
                    if (fastServiceABFlag) {
                        if (!grayBoolSwitch(param.getPin())) {
                            continue;
                        }
                    }

                    //是否符合展示服务要求
                    Boolean examineMinutelyBl = checkDoctorShowFastService(param.getDoctorId(), param.getPin());
                    logger.info("ImServiceImpl#configProcess -> 是否符合展示便捷复诊服务要求  doctorId={}, userPin={}, examineMinutelyBl={}", param.getDoctorId(), param.getPin(), examineMinutelyBl);
                    // 开关打开且不符合要求 不展示服务
                    if (!examineMinutelyBl) {
                        continue;
                    }
                }
                Integer professionType = null;
                if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList()) && dto.getProfessionInfoList().get(0) != null) {
                    professionType = dto.getProfessionInfoList().get(0).getProfessionType();
                }
                // 慢病服务统一处理
                if (BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType().equals(item.getBusinessTypeId())) {
                    slowService = getServices(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                    continue;
                }

                // 逻辑开关，没有问题可删除
                Boolean judgeResult = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctorDetailJudgeKaiYaoMenZhen", true);
                // 诊后申请开药逻辑，存在申请开药服务且医生和患者存在诊后报道关系才展示服务
                if (judgeResult && Objects.nonNull(item.getSceneCode()) && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(item.getSceneCode())) {
                    if (Objects.isNull(param.getPin())) {
                        continue;
                    }
                    Boolean openFlag;
                    if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "oldInterfaceSwitch", Boolean.TRUE)) {
                        openFlag = afterPreDiagorderService.judgePrescriptionClinicShow(param.getPin(), dto.getDoctorId());
                    } else {
                        openFlag = afterPreDiagorderService.judgePrescriptionClinicServiceAndRelation(param.getPin(), dto.getDoctorId());
                    }
                    if (!openFlag) {
                        continue;
                    }
                }

//                if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(item.getBusinessTypeId())) {
//                    String skuId = item.getSkuId().toString();
//                    String doctorId = dto.getDoctorId().toString();
//                    ClientInfo clientInfo = getClientInfo();
//                    Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId, skuId, clientInfo);
//                    if (schedulePlanListByOrgId == null || schedulePlanListByOrgId.getData() == null || schedulePlanListByOrgId.getData().isEmpty()) {
//                        continue;
//                    }
//                }

                // 普通图文轮次限制和时长限制的处理,
                // 如果轮次和时常的普通图文都出现了，记录下， 当前使用有限轮次
                if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(item.getServiceTypeId())
                        && BusinessTypeEnum.COMMON.getType().equals(item.getBusinessTypeId())){
                    if (SceneCodeEnum.basic.getCode().equals(item.getSceneCode())){
                        serviceLimitTime = getServices(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                        logger.info("DoctorBaseInfoServiceImpl-->serviceLimitTime={}",JsonUtil.toJSONString(serviceLimitTime));
                        continue;
                    }else if (SceneCodeEnum.ROUND.getCode().equals(item.getSceneCode())){
                        serviceLimitRound = getServices(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                        logger.info("DoctorBaseInfoServiceImpl-->serviceLimitRound={}",JsonUtil.toJSONString(serviceLimitRound));
                        continue;
                    }
                }

                //屏蔽“报告解读”服务
                if (SceneCodeEnum.PHYSICAL_REPORT_BASIC.getCode().equals(item.getSceneCode())) {
                    continue;
                }

                Services s = getServices(dto.getDoctorId(), item, activityMap,descConfig,typeNameConfig,param.getPin(), professionType);
                logger.info("DoctorBaseInfoServiceImpl-->publicPrivateConvertDoctorDetailDTO,Services:{}", JsonUtil.toJSONString(s));
                if(s != null){
                    //TODO 临时降级名字 让前端感知
                    if (Objects.nonNull(item.getSceneCode())
                            && ServiceTypeEnum.IMAGE_TEXT.getId().equals(item.getServiceTypeId())
                            && BusinessTypeEnum.COMMON.getType().equals(item.getBusinessTypeId())
                            && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(item.getSceneCode()) && fastServiceFlag) {
                        s.setBjfzFlag(BJFZ_FLAG);
                    }
                    sersList.add(s);
                }
                doctor.setFrom(item.getSourceName());
            }
        }

        if (slowService != null) {
            slowService.setServiceTypeName(FrontConstant.SLOW_DISEASE_NAME);
            sersList.add(slowService);
        }
        if (surveyPlanService != null) {
            sersList.add(surveyPlanService);
        }

        //普通图文轮次限制和时长限制的处理, 优先轮次   返回的serviceLimitRound会有默认值  所以加了判断其他属性
        if (serviceLimitTime != null && serviceLimitRound != null && serviceLimitRound.getSkuId() != null){
            sersList.add(serviceLimitRound);
        }else{
            if (serviceLimitTime !=null){
                sersList.add(serviceLimitTime);
            }
            //返回的serviceLimitRound会有默认值  所以加了判断其他属性
            if (serviceLimitRound != null && serviceLimitRound.getSkuId() !=null){
                sersList.add(serviceLimitRound);
            }
        }
        doctor.setPatientEvaluationRate(dto.getPatientEvaluationRate());
        doctor.setReceivePatientNum(dto.getReceivePatientNum());
        //doctor.setAverageResponseTime(dto.getAverageResponseTime());
        // 设置响应时长对象
        DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(dto.getDoctorId());
        if (responseTimeDTO != null){
            doctor.setAverageResponseTimeDTO(responseTimeDTO);
        }
        doctor.setFullRecommend(dto.getFullRecommend());
        if(dto.getAffiliationList()!=null){
            List<DoctorAffiliationDetailDTO> detailDTOS = new ArrayList<>(dto.getAffiliationList().size());
            doctor.setDoctorAffiliationDetailDTOS(detailDTOS);
            for(DoctorAffiliationClientDTO doctorAffiliationDTO : dto.getAffiliationList()){
                DoctorAffiliationDetailDTO detailDTO = new DoctorAffiliationDetailDTO();
                BeanUtil.copyProperties(doctorAffiliationDTO,detailDTO);
                detailDTOS.add(detailDTO);
            }
        }
        doctor.setPhone(dto.getPhone());
        doctor.setBodyImg(dto.getBodyImg());
        doctor.setDocVedioUrl(dto.getDocVedioUrl());
        doctor.setDocVedioPic(dto.getDocVedioPic());
        doctor.setLandline(dto.getLandline());
        try {
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PUBLICPRIVATECONVERTDOCTORDETAILDTO_SETDOCTOROTHERINFO, "setSourceAttr,setFollowStatus,setFamousDoctorInfo,setActivityTag,setWorkStatus,setActivityRecord");
            if (stringConfig.contains("setSourceAttr")){
                //设置source属性
                setSourceAttr(doctor);
            }
            if (stringConfig.contains("setFollowStatus")){
                //当前是否已关注
                setFollowStatus(param, doctor);
            }
            if (stringConfig.contains("setFamousDoctorInfo")){
                //设置名医天团相关标签及直播属性
                setFamousDoctorInfo(dto, doctor);
            }
            if (stringConfig.contains("setActivityTag")){
                //设置活动相关标签
                setActivityTag(doctor, activityMap);
            }
            if (stringConfig.contains("setWorkStatus")){
                //仅全职医生设置工作状态
                if (Integer.valueOf(2).equals(dto.getJobType())) {
                    //设置医生“工作状态”与关诊文案
                    setWorkStatus(doctor, dto);
                }
            }
            if (stringConfig.contains("setActivityRecord")){
                //获取医生近30分钟活跃记录，并设置轮播展示数据
                setActivityRecord(doctor, param);
            }
            //设置医生第一执业地点
            setOriginalPracticePlace(doctor);
            setMinPriceServicePackageToService(doctor,jsonObject);
            serviceSort(doctor,sersList);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->toDoctorDetail,e",e);
        }
        addDiagTypeAndTime(sersList);
        serviceSort(doctor,sersList);
        // 设置医院简称的第一个简称
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(Sets.newSet(doctor.getHospitalId()));
        doctor.setHospitalDescOne(hospitalDescOneMap.get(doctor.getHospitalId()));
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctor),Arrays.asList("hospitalName", "hospitalDescOne"),String.valueOf(doctor.getHospitalId()),doctor.getClass());
        logger.info("DoctorBaseInfoServiceImpl-->doctor={}",JsonUtil.toJSONString(doctor));
        return doctor;
    }


    /**
     * 便捷复诊 灰度方案 满足返回true
     * @param userPin
     * @return
     */
    private boolean grayBoolSwitch(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.EXAMINE_MINUTELY_SWITCH);
        dto.setPin(userPin==null?GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        if(grayResult.getGrayscaleResultBool()){
            return true;
        }
        logger.info("没有满足切量,不执行该组件,grayBoolSwitch");
        return false;
    }


    /**
     * 添加问诊类型名称 和时长
     *
     * @param services
     * @return
     */
    private List<Services> addDiagTypeAndTime(List<Services> services){
        if (CollectionUtils.isEmpty(services)){
            return services;
        }
        for (Services service : services) {
            if(service.getServiceTypeId() == null || service.getBusinessTypeId() == null){
                continue;
            }
            DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(service.getServiceTypeId(), service.getBusinessTypeId());
            if(diagTypeEnum == null){
                continue;
            }
            service.setDiagTypeName(diagTypeEnum.getAlias());
            if(StringUtils.isEmpty(service.getDiagTime())) {
                if (diagTypeEnum.getId().equals(DiagTypeEnum.IMAGE_TEXT_COMMON.getId())) {
                    // 图文
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_IMAGE_TEXT));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.PHONE.getId())) {
                    // 电话
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_PHONE));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.VIDEO.getId())) {
                    // 视频
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_VIDEO));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId())) {
                    // 专家团队
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_EXPERT_TEAM));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.PLUS_SIGN_DIAG.getId())) {
                    // 预约加号
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_PLUS_SIGN));
                }
            }
        }
        return services;
    }


    /**
     * 排序
     * @param doctor
     * @param sersList
     */
    public void serviceSort(DoctorDetailDTO doctor, List<Services> sersList){
        // 排序
        String sortConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_END_DOCTOR_SERVICE_SORT,"");

        if(StringUtil.isNotBlank(sortConfig)){
            // 拼装map
            Map<String,Map<String,List<Services>>> serviceMap = new HashMap<>();
            for(Services services : sersList){
                String typeKey = services.getServiceTypeId()+"-"+services.getBusinessTypeId();
                Map<String,List<Services>> sceneMap = new HashMap<>();
                if(serviceMap.containsKey(typeKey)){
                    sceneMap = serviceMap.get(typeKey);
                }
                List<Services> servicesList = new ArrayList<>();
                if(sceneMap.containsKey(services.getMainSceneCode())){
                    servicesList = sceneMap.get(services.getMainSceneCode());
                }
                servicesList.add(services);
                sceneMap.put(services.getMainSceneCode(),servicesList);
                serviceMap.put(typeKey,sceneMap);
            }
            DiagEndDoctorSkuSortDTO diagEndDoctorSkuSortDTO = JsonUtil.parseObject(sortConfig,DiagEndDoctorSkuSortDTO.class);
            List<String> typeSort = diagEndDoctorSkuSortDTO.getTypeSort();
            if(CollectionUtil.isNotEmpty(typeSort)){
                Map<String,List<String>> sceneSort = MapUtils.isNotEmpty(diagEndDoctorSkuSortDTO.getSceneSort()) ? diagEndDoctorSkuSortDTO.getSceneSort() : new HashMap<String, List<String>>();
                List<Services> sortService = new ArrayList<>();
                for(String type : typeSort){
                    Map<String,List<Services>> typeMap = serviceMap.get(type);
                    if(MapUtils.isNotEmpty(typeMap)){
                        // 如果配置中取到了排序scene,循环sku场景
                        List<String> sceneList = sceneSort.get(type);
                        if(CollectionUtil.isNotEmpty(sceneList)){
                            for(String scene : sceneList){
                                List<Services> services = typeMap.get(scene);
                                if(CollectionUtil.isNotEmpty(services)){
                                    sortService.addAll(services);
                                    // 删除已排序的
                                    typeMap.remove(scene);
                                }
                            }
                        }
                    }
                    // 走到没取到都走这里的逻辑
                    if(MapUtils.isNotEmpty(typeMap)){
                        for(List<Services> list : typeMap.values()){
                            sortService.addAll(list);
                        }
                    }
                    serviceMap.remove(type);
                }
                if(MapUtils.isNotEmpty(serviceMap)){
                    for(Map<String,List<Services>> map : serviceMap.values()){
                        for(List<Services> services : map.values()){
                            sortService.addAll(services);
                        }
                    }
                }
                doctor.setServiceList(sortService);
            }
        }
    }


    /**
     * 设置source和sourceId
     * @param doctorDetailDTO
     */
    private void setSourceAttr(DoctorDetailDTO doctorDetailDTO){
        //设置sourceId：私域 28 公域 1
        String tenantId = doctorDetailDTO.getTenantId();
        doctorDetailDTO.setSourceId(1);
        String tenantIdSourceIdMappingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.TENANT_ID_SOURCE_ID_MAPPING_KEY, "");
        if (!StringUtil.isBlank(tenantIdSourceIdMappingConfig)) {
            Map<String, Integer> tenantIdSourceIdMapping = JsonUtil.parseObject(tenantIdSourceIdMappingConfig, Map.class);
            if (MapUtils.isNotEmpty(tenantIdSourceIdMapping) && tenantIdSourceIdMapping.get(tenantId) != null) {
                doctorDetailDTO.setSourceId(tenantIdSourceIdMapping.get(tenantId));
            }
        }
        //设置公私域字段
        doctorDetailDTO.setDomainType(1);
        String tenantDomainType = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.TENANT_DOMAIN_TYPE_KEY, "");
        if (!StringUtil.isBlank(tenantDomainType)) {
            Map<String, Integer> tenantTypeMapping = JsonUtil.parseObject(tenantDomainType, Map.class);
            if (MapUtils.isNotEmpty(tenantTypeMapping) && tenantTypeMapping.get(tenantId) != null) {
                doctorDetailDTO.setDomainType(tenantTypeMapping.get(tenantId));
            }
        }
    }

    /**
     * 创建用户参数
     *
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(1102);
        clientInfo.setToken("ab321d");
        return clientInfo;
    }

    @Override
    public SearchCountDTO getSearchCount(String querySentence, String siteId) {
        // 转化和构造参数
        // Map<String, Long> resultMap = new HashMap<>();
        SearchCountDTO countDTO = new SearchCountDTO();
        DoctorListParamDTO doctorListParamDTO = new DoctorListParamDTO();
        doctorListParamDTO.setQuerySentence(querySentence);
        int pageIndex = 1;
        int pageSize = 1;
        // 调用rpc
        logger.info("DoctorBaseInfoServiceImpl-->getSearchCount doctorListParamDTO={}", JsonUtil.toJSONString(doctorListParamDTO));
        DoctorForPageDTO searchCountDto = doctorSearchRpc.searchDoctorList(doctorListParamDTO, pageIndex, pageSize);
        logger.info("DoctorBaseInfoServiceImpl-->getSearchCount searchCountDto={}", JsonUtil.toJSONString(searchCountDto));
        if (searchCountDto == null || searchCountDto.getTotalCount() == null) {
            countDTO.setResultCount(0L);
        } else {
            countDTO.setResultCount(searchCountDto.getTotalCount());
        }
        return countDTO;
    }

    @Override
    public Pagination<DoctorSearchFromESDTO> searchDoctorListFromES(SearchDoctorListFromESParam searchDoctorListFromESParam) {
        logger.info("DoctorBaseInfoServiceImpl-->searchDoctorListFromES start searchDoctorListFromESParam={}", JsonUtil.toJSONString(searchDoctorListFromESParam));
        Pagination<DoctorSearchFromESDTO> pagination = new Pagination<>();
        DoctorEsBaseQueryParam param = convertDoctorEsBaseQueryParam(searchDoctorListFromESParam);
        com.jd.pop.nethp.base.export.common.Pagination<DoctorBaseDTO> doctorBaseDTOPagination = doctorInfoForSearchExportServiceRpc.pageFromEs(param);
        if (null == doctorBaseDTOPagination || CollectionUtil.isEmpty(doctorBaseDTOPagination.getData())) {
            logger.error("DoctorBaseInfoServiceImpl-->searchDoctorListFromES msg{}", "没有查询到指定的医生列表");
            pagination.setData(new ArrayList<>());
            return pagination;
        }
        //dto转换
        List<DoctorSearchFromESDTO> dataDTO = this.ConvertDoctorToDTO(doctorBaseDTOPagination.getData());
        pagination.setData(dataDTO);
        pagination.setPageNo(doctorBaseDTOPagination.getPageNo());
        pagination.setPageSize(doctorBaseDTOPagination.getPageSize());
        pagination.setTotalCount(doctorBaseDTOPagination.getTotalCount());
        logger.info("DoctorBaseInfoServiceImpl-->searchDoctorListFromES  end searchDoctorListFromESParam={}", JsonUtil.toJSONString(pagination));
        return pagination;
    }

    private List<DoctorSearchFromESDTO> ConvertDoctorToDTO(List<DoctorBaseDTO> doctorBaseDTOS) {
        if (CollectionUtil.isEmpty(doctorBaseDTOS)) {
            return null;
        }
        List<DoctorSearchFromESDTO> list = new ArrayList<>();
        for (DoctorBaseDTO doctorBaseDTO : doctorBaseDTOS) {
            DoctorSearchFromESDTO doctorSearchFromESDTO = new DoctorSearchFromESDTO();
            BeanUtils.copyProperties(doctorBaseDTO, doctorSearchFromESDTO);
            List<DoctorServiceInfoDTO> doctorServiceInfoList = doctorBaseDTO.getDoctorServiceInfoList();
            List<DoctorServiceESInfoDTO> doctorServiceESInfoDTOList = new ArrayList<>();
            for (DoctorServiceInfoDTO doctorServiceInfoDTO : doctorServiceInfoList) {
                DoctorServiceESInfoDTO doctorServiceESInfoDTO = new DoctorServiceESInfoDTO();
                BeanUtils.copyProperties(doctorServiceInfoDTO, doctorServiceESInfoDTO);
                doctorServiceESInfoDTOList.add(doctorServiceESInfoDTO);
            }
            doctorSearchFromESDTO.setDoctorServiceInfoList(doctorServiceESInfoDTOList);
            list.add(doctorSearchFromESDTO);
        }
        return list;
    }

    /**
     * 转化参数
     *
     * @param searchDoctorListFromESParam
     * @return
     */
    private DoctorEsBaseQueryParam convertDoctorEsBaseQueryParam(SearchDoctorListFromESParam searchDoctorListFromESParam) {
        DoctorEsBaseQueryParam param = new DoctorEsBaseQueryParam();
        param.setPageIndex(searchDoctorListFromESParam.getPageIndex());
        param.setPageSize(searchDoctorListFromESParam.getPageSize());
        param.setDepartmentId(searchDoctorListFromESParam.getDepartmentId());
        param.setSecondDepartmentId(searchDoctorListFromESParam.getSecondDepartmentId());
        param.setDictionaryIdSet(searchDoctorListFromESParam.getDictionaryIdSet());
        param.setJobType(searchDoctorListFromESParam.getJobType());
        //排序 和升序降序都交给其安全来处理
        if (StringUtils.isNotBlank(searchDoctorListFromESParam.getSortItem())) {
            DoctorEsSortItemEnum doctorEsSortItemEnum = DoctorEsSortItemEnum.fromColum(searchDoctorListFromESParam.getSortItem());
            if (null != doctorEsSortItemEnum) {
                SortParam sortParam = new SortParam();
                SortEnum sortEnum = SortEnum.fromId(searchDoctorListFromESParam.getSort());
                sortParam.setSortColumName(doctorEsSortItemEnum.getColum());
                sortParam.setSortEnum(null != sortEnum ? sortEnum : SortEnum.ASC);
                param.setSortParamList(Arrays.asList(sortParam));
            }
        }
        return param;
    }

    /**
     * 查询慢病服务详情页
     *
     * @param doctorId
     * @param doctorServiceGroupId
     * @return
     */
    @Override
    public DoctorSlowDiseaseDetailDTO queryDoctorSlowDiseaseDetail(Long doctorId, Integer doctorServiceGroupId) {
        DoctorSlowDiseaseDetailDTO dto = new DoctorSlowDiseaseDetailDTO();
        // 查询医生基本信息
        DoctorDetailParam param = new DoctorDetailParam();
        param.setDoctorId(doctorId);
        JsfResult<DoctorInfoDetailDTO> jsfResult = doctorInfoForAppExportService.queryDoctorDetail(param);
        logger.info("DoctorServiceImpl->queryDoctorSlowDiseaseDetail,入参doctorId={},result={}", doctorId, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && !jsfResult.isSuccess()) {
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        // 查询慢病服务
        DoctorServiceItemDetailsQueryCondition condition = new DoctorServiceItemDetailsQueryCondition();
        condition.setDoctorId(doctorId);
        condition.setDoctorServiceGroupId(doctorServiceGroupId);
        com.jd.medicine.b2c.base.export.domain.JsfResult<List<DoctorServiceItemDTO>> resultBuilder = doctorChronicQueryService.queryDoctorServiceItemDetailsByCondition(condition);
        logger.info("DoctorServiceImpl->queryDoctorSlowDiseaseDetail|查询App慢病服务信息,入参 doctorId：{}，doctorServiceGroupId：{} 结果：{}",
                doctorId, doctorServiceGroupId, JsonUtil.toJSONString(resultBuilder));
        if (resultBuilder != null && !resultBuilder.isSuccess()) {
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        // 组装结果
        DoctorInfoDetailDTO doctorInfoDetailDTO = jsfResult.getData();
        DoctorDetailDTO doctorDetailDTO = getDoctorDetailDTO(doctorInfoDetailDTO, null);
        dto.setDoctorInfo(doctorDetailDTO);
        List<DoctorServiceItemDTO> doctorServiceItems = resultBuilder.getData();
        if (CollectionUtil.isEmpty(doctorServiceItems)) {
            logger.error("DoctorServiceImpl->buildDoctorSlowDiseaseItem|慢病服务为空 doctorId:{} doctorServiceGroupId:{}", doctorId, doctorServiceGroupId);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "无慢病服务数据");
        }
        buildDoctorSlowDiseaseItem(dto, doctorServiceItems);

        return dto;
    }

    /**
     * 优惠券信息
     *
     * @param doctorInfo
     */
    @Override
    public DoctorSearchResultDTO addcouponInfo(DoctorSearchResultDTO doctorInfo, String pin) {
        try {
            // 构造请求参数
            List<CouponForSkuDTO> couponParam = getCouponForSkuParam(doctorInfo, pin);
            if (couponParam == null) return null;
            //拼装返回对象
            Result<List<CouponDoctorPinVO>> couponResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            if (couponResult != null && couponResult.getCode() != null
                    && DefaultErrorCode.SUCCESS.getCode().equals(couponResult.getCode()) && couponResult.getData() != null) {
                getCouponResult(doctorInfo, couponResult, pin);
            }
            logger.info("PatientIndexExportImpl-->addcouponInfo,query after doctorInfo{}", JsonUtil.toJSONString(doctorInfo));
            return doctorInfo;
        } catch (Exception e) {
            logger.error("PatientIndexExportImpl-->addcouponInfo,query error", e);
            //如果优惠券出现了异常，不能影响医生主页展示，直接返回
            return doctorInfo;
        }
    }

    /**
     * 通过医生ID和用户获取不应该展示的优惠卷
     * @param
     */
    @Override
    public Map<Long, Set<Long>> getUserNotFindCouponByDoctorList(Set<Long> doctorIdList, String pin){
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        Map<Integer, Set<Long>> activityCoupon = rightsService.getActivityCoupon();
        Map<Long, CompletableFuture<Set<Long>>> futureList = new HashMap<>();
        for (Long doctorId : doctorIdList) {
            CompletableFuture<Set<Long>> future = CompletableFuture.supplyAsync(() -> {
                try {
                    if (StringUtil.isNotBlank(logId)) {
                        MDC.put(SystemConstant.RX_LOGID, logId);
                    }
                    if (StringUtil.isNotBlank(nhpTraceLogId)) {
                        MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
                    }
                    return rightsService.getUserNotFindActivityCoupon(pin, null, doctorId, activityCoupon);
                } catch (IllegalArgumentException e) {
                    logger.error("DoctorBaseInfoServiceImpl->getUserNotFindCouponByDoctorList,error", e);
                    return null;
                }
            }, threadPoolTaskExecutor);
            futureList.put(doctorId, future);
        }
        Map<Long, Set<Long>> idMap = new HashMap<>();
        futureList.forEach((key, value)->{
            if(value == null){
                return;
            }
            try {
                Set<Long> idSet = value.get();
                if(CollectionUtil.isNotEmpty(idSet)){
                    idMap.put(key, idSet);
                }
            } catch (Throwable e) {
                logger.error("DoctorBaseInfoServiceImpl->getUserNotFindCouponByDoctorList,error", e);
            }
        });
        logger.info("DoctorBaseInfoServiceImpl->getUserNotFindCouponByDoctorList,idMap={}", JsonUtil.toJSONString(idMap));
        return idMap;

    }
    /**
     * 构造返回结果
     *
     * @param doctorInfo
     * @param couponResult
     * @return
     */
    private void getCouponResult(DoctorSearchResultDTO doctorInfo, Result<List<CouponDoctorPinVO>> couponResult, String pin) {
        List<CouponDoctorPinVO> couponVOS = couponResult.getData();

        List<DoctorSearchItemDTO> doctorInfoDTOList = doctorInfo.getDoctorInfoDTOList();
        if (CollectionUtils.isEmpty(doctorInfoDTOList)) {
            return;
        }
        Map<Long, Set<Long>> userNotFindCouponByDoctorMap = null;
        if(CollectionUtil.isNotEmpty(couponVOS)) {
            Set<Long> doctorIdSet = couponVOS.stream().map(item -> item.getDoctorId()).collect(Collectors.toSet());
            //获取要排除的优惠卷信息
            userNotFindCouponByDoctorMap = getUserNotFindCouponByDoctorList(doctorIdSet, pin);
        }
        for (DoctorSearchItemDTO doctorSearchItemDTO : doctorInfoDTOList) {
            doctorSearchItemDTO.setDiscounts(false);
            for (CouponDoctorPinVO couponVO : couponVOS) {
                logger.info("PatientIndexExportImpl-->addcouponInfo,couponVO.getDoctorId{}, doctorSearchItemDTO.getDoctorId{}",
                        couponVO.getDoctorId(),doctorSearchItemDTO.getDoctorId());
                List<CouponVO> coupons = couponVO.getCoupons();
                if(coupons != null && coupons.size() > 0){
                    if(userNotFindCouponByDoctorMap != null && !userNotFindCouponByDoctorMap.isEmpty()) {
                        Set<Long> doctorIdBatchIdSet = userNotFindCouponByDoctorMap.get(couponVO.getDoctorId());
                        Iterator<CouponVO> iterator = coupons.iterator();
                        while (iterator.hasNext()) {
                            CouponVO coupon = iterator.next();
                            if (doctorIdBatchIdSet.contains(coupon.getBatchId())) iterator.remove();
                        }
                    }
                    // 去除全品类券
                    removeCouponKind(coupons);
                    if (null != doctorSearchItemDTO.getDoctorId() && doctorSearchItemDTO.getDoctorId().equals(couponVO.getDoctorId())
                            && coupons != null && coupons.size() > 0) {
                        doctorSearchItemDTO.setDiscounts(true);
                    }
                }

            }
        }
    }

    /**
     * 构造请求参数
     *
     * @param doctorInfo
     * @param pin
     * @return List<CouponForSkuDTO>
     */
    private List<CouponForSkuDTO> getCouponForSkuParam(DoctorSearchResultDTO doctorInfo, String pin) {
        List<CouponForSkuDTO> couponParam = new ArrayList<>();
        List<DoctorSearchItemDTO> doctorInfoDTOs = doctorInfo.getDoctorInfoDTOList();
        if(CollectionUtils.isEmpty(doctorInfoDTOs)){
            return null;
        }
        for (DoctorSearchItemDTO itemDTO : doctorInfoDTOs) {
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            List<Long> skus = new ArrayList<>();
            List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList = itemDTO.getDoctorServiceInfoList();
            if (CollectionUtils.isNotEmpty(doctorServiceInfoList)) {
                for (DoctorServiceInfoForSearchDTO serviceInfo : doctorServiceInfoList) {
                    if (serviceInfo.getSkuId() != null); skus.add(serviceInfo.getSkuId());
                }
            }
            couponForSkuDTO.setDoctorId(itemDTO.getDoctorId());
            couponForSkuDTO.setPin(pin);
            couponForSkuDTO.setSkus(skus);
            couponParam.add(couponForSkuDTO);
        }
        logger.info("PatientIndexExportImpl couponParam{}",JsonUtil.toJSONString(couponParam));
        return couponParam;
    }

    @Override
    public List<CouponDoctorPinVO> queryCouponsBySkus(List<CouponForSkuDTO> couponForSkus) {
        if (couponForSkus != null && !couponForSkus.isEmpty()) {
            for (CouponForSkuDTO forSkus : new ArrayList<>(couponForSkus)) {
                List<Long> skus = forSkus.getSkus();
                if (skus != null && !skus.isEmpty()) {
                    skus.removeIf(Objects::isNull);
                }
            }
        }
        logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus,couponForSkus:{}", JsonUtil.toJSONString(couponForSkus));
        Result<List<CouponDoctorPinVO>> result = nethpCouponExport.queryCouponsBySkus(couponForSkus);
        logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus,result:{}", JsonUtil.toJSONString(result));
        if (result != null && result.getCode() != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())
                && result.getData() != null) {

            List<CouponDoctorPinVO> couponDoctors = result.getData();
            if(couponDoctors != null && couponDoctors.size() > 0){
                // 排序
                CouponDoctorPinVO couponDoctorPinVO = couponDoctors.get(0);
                List<CouponVO> coupons = couponDoctorPinVO.getCoupons();
                // 异步根据活动类型查询活动id
                Map<Integer, Set<Long>> activityCoupon = rightsService.getActivityCoupon();
                //获取不展示的优惠卷,并排除掉
                Set<Long> userNotFindActivityCoupon = rightsService.getUserNotFindActivityCoupon(couponForSkus.get(0).getPin(), null, couponDoctorPinVO.getDoctorId(), activityCoupon);
                if(CollectionUtil.isNotEmpty(coupons) && CollectionUtil.isNotEmpty(userNotFindActivityCoupon)){
                    Iterator<CouponVO> iterator = coupons.iterator();
                    while (iterator.hasNext()) {
                        CouponVO coupon = iterator.next();
                        if (userNotFindActivityCoupon.contains(coupon.getBatchId())) iterator.remove();
                    }
                }
                logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus,couponDoctors1:{}", JsonUtil.toJSONString(couponDoctors));
                if(coupons != null && couponDoctors.size() > 0){
                    PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(couponForSkus.get(0).getPin(), GrayscaleConstants.REMOVE_ALL_CATEGORIES_COUPON_AB, null, null);
                    if (!pageTouchstoneResult.getGrayscaleResultBool()) {
                        removeCouponKind(coupons);
                    }
                    coupons.sort(new Comparator<CouponVO>() {
                        @Override
                        public int compare(CouponVO o1, CouponVO o2) {
                            return o1.getUserOrFind().compareTo(o2.getUserOrFind());
                        }
                    });
                }
                logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus,couponDoctors2:{}", JsonUtil.toJSONString(couponDoctors));
                // 是否存在新人活动券
                try {
                    String labelText = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NEW_USER_COUPON_LABEL_TEXT, "新人专享");
                    couponDoctors.stream().filter(couponDoctor -> CollectionUtil.isNotEmpty(couponDoctor.getCoupons())).forEach(cd -> {
                        List<Long> batchIds = cd.getCoupons().stream().map(CouponVO::getBatchId).collect(Collectors.toList());
                        cd.setNewUserLabel(this.judgeNewUserCoupon(batchIds, couponForSkus.get(0).getPin(), null));
                        cd.setNewUserLabelText(labelText);
                    });
                } catch (Exception e) {
                    logger.error("DoctorBaseInfoServiceImpl-->queryCouponsBySkus->error=", e);
                }
            }

            logger.info("DoctorBaseInfoServiceImpl-->couponsBySkus->result:{}", JsonUtil.toJSONString(couponDoctors));
            return couponDoctors;
        }
        return null;
    }

    /**
     * 这个接口入参是doctorId维度的，出参也是doctorId维度的
     * 在im页推荐医生时，推荐多个医生，但是券标志是放在列表上面的，即券的展示是跨医生的，此时入参list只有一条数据，sku集合是所有医生的sku，doctorId是第一个医生的doctorId，所以千万不用用doctorId做业务，doctorId只当做key使用，前端拿到出参后会get(0)
     * @param couponForSkus
     * @return
     */
    @Override
    public List<CouponDoctorPinDTO> queryCouponsBySkus1(List<CouponForSkuDTO> couponForSkus) {
        logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,couponForSkus:{}", JsonUtil.toJSONString(couponForSkus));
        if (couponForSkus != null && !couponForSkus.isEmpty()) {
            for (CouponForSkuDTO forSkus : new ArrayList<>(couponForSkus)) {
                List<Long> skus = forSkus.getSkus();
                if (skus != null && !skus.isEmpty()) {
                    // 使用 Iterator 进行遍历和删除
                    Iterator<Long> iterator = skus.iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next() == null) {
                            iterator.remove();
                        }
                    }
                }
            }
        }
        List<CouponDoctorPinDTO> couponDoctorPinDtos = new ArrayList<>();
        Result<List<CouponDoctorPinVO>> result = nethpCouponExport.queryCouponsBySkus(couponForSkus);
        logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,result:{}", JsonUtil.toJSONString(result));
        if (result != null && result.getCode() != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())
                && result.getData() != null) {

            List<CouponDoctorPinVO> couponDoctors = result.getData();
            if(CollectionUtil.isNotEmpty(couponDoctors)){

                // 排序
                CouponDoctorPinVO couponDoctorPinVO1 = couponDoctors.get(0);
                List<CouponVO> coupons = couponDoctorPinVO1.getCoupons();
                // 异步根据活动类型查询活动id
                Map<Long, Integer> activityCoupon1 = new HashMap<>();
                Map<Integer, Set<Long>> activityCoupon = rightsService.getActivityCoupon();
                for (Integer key : activityCoupon.keySet()) {
                    Set<Long> longSet = activityCoupon.get(key);
                    Long firstElement = null;
                    for (Long element : longSet) {
                        firstElement = element;
                        break;
                    }
                    activityCoupon1.put(firstElement,key);
                }
                logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,activityCoupon1:{}", JsonUtil.toJSONString(activityCoupon1));
//                couponDoctorPinDtos = Lists.newArrayListWithCapacity(couponDoctors.size());
//                List<CouponDoctorPinDTO> finalCouponDoctorPinDtos = couponDoctorPinDtos;
                couponDoctors.forEach(couponDoctorPinVO -> {
                    CouponDoctorPinDTO couponDoctorPinDto = new CouponDoctorPinDTO();
                    couponDoctorPinDto.setDoctorId(couponDoctorPinVO.getDoctorId());
                    List<CouponVO> coupons1 =  couponDoctorPinVO.getCoupons();
                    List<CouponDTO> couponDTOArrayList = new ArrayList<>();
                    if(CollectionUtil.isEmpty(coupons1)){
                        return;
                    }
                    for (CouponVO couponVO : coupons1){
                        CouponDTO couponDTO = new CouponDTO();
                        BeanUtils.copyProperties(couponVO, couponDTO);
                        couponDTOArrayList.add(couponDTO);
                    }
                    couponDoctorPinDto.setCoupons(couponDTOArrayList);
                    List<CouponDTO> couponsList = new ArrayList<>();
                    if(couponDoctorPinDto.getCoupons() != null && couponDoctorPinDto.getCoupons().size() > 0){
                        List<CouponDTO> coupons2 = couponDoctorPinDto.getCoupons();
                        for (CouponDTO couponVO : coupons2) {
                            Integer type = activityCoupon1.get(couponVO.getBatchId());
                            if(null!=type){
                                couponVO.setActivityType(type);
                            }else{
                                // 设置排序在后面的权重
                                couponVO.setActivityType(999999);
                            }
                            couponsList.add(couponVO);
                        }
                        // 使用 Comparator 根据 activityType 活动类型字段排序 活动展示优先级：104>105>106
                        Collections.sort(couponsList, new Comparator<CouponDTO>() {
                            @Override
                            public int compare(CouponDTO p1, CouponDTO p2) {
                                return Integer.compare(p1.getActivityType(), p2.getActivityType());
                            }
                        });
                        couponDoctorPinDto.setCoupons(couponsList);
                    }
                    couponDoctorPinDtos.add(couponDoctorPinDto);
                });
                logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,couponDoctorPinDtos:{}", JsonUtil.toJSONString(couponDoctorPinDtos));

                // 移除要移除的券（104、105、106只用来给前端返回，不做本次剔除）
                activityCoupon.remove(104);
                activityCoupon.remove(105);
                activityCoupon.remove(106);
                activityCoupon.remove(110);
                activityCoupon.remove(111);
                activityCoupon.remove(112);
                activityCoupon.remove(113);
                //获取不展示的优惠卷,并排除掉
                Set<Long> userNotFindActivityCoupon = rightsService.getUserNotFindActivityCoupon(couponForSkus.get(0).getPin(), null, couponDoctorPinVO1.getDoctorId(), activityCoupon);
                if(CollectionUtil.isNotEmpty(coupons) && CollectionUtil.isNotEmpty(userNotFindActivityCoupon)){
                    Iterator<CouponVO> iterator = coupons.iterator();
                    while (iterator.hasNext()) {
                        CouponVO coupon = iterator.next();
                        if (userNotFindActivityCoupon.contains(coupon.getBatchId())) iterator.remove();
                    }
                }
                logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,couponDoctors1:{}", JsonUtil.toJSONString(couponDoctorPinDtos));
                if(coupons != null && couponDoctorPinDtos.size() > 0){
                    PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(couponForSkus.get(0).getPin(), GrayscaleConstants.REMOVE_ALL_CATEGORIES_COUPON_AB, null, null);
                    if (!pageTouchstoneResult.getGrayscaleResultBool()) {
                        removeCouponKind(coupons);
                    }
                    coupons.sort(new Comparator<CouponVO>() {
                        @Override
                        public int compare(CouponVO o1, CouponVO o2) {
                            return o1.getUserOrFind().compareTo(o2.getUserOrFind());
                        }
                    });
                    CouponDoctorPinDTO couponDoctorPinDTO = couponDoctorPinDtos.get(0);
                    logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1,couponDoctors2:{}", JsonUtil.toJSONString(couponDoctorPinDTO.getCoupons()));
                    // 是否存在新人活动券
                    try {
                        String labelText = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NEW_USER_COUPON_LABEL_TEXT, "新人专享");
                        couponDoctorPinDtos.stream().filter(couponDoctor -> CollectionUtil.isNotEmpty(couponDoctor.getCoupons())).forEach(cd -> {
                            List<Long> batchIds = cd.getCoupons().stream().map(CouponDTO::getBatchId).collect(Collectors.toList());
                            cd.setNewUserLabel(this.judgeNewUserCoupon(batchIds, couponForSkus.get(0).getPin(), null));
                            cd.setNewUserLabelText(labelText);
                        });
                    } catch (Exception e) {
                        logger.error("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1->error=", e);
                    }
                }
            }

            // 查询plus优惠券
            queryPlusCoupons(couponForSkus, couponDoctorPinDtos);

            logger.info("DoctorBaseInfoServiceImpl-->queryCouponsBySkus1->result:{}", JsonUtil.toJSONString(couponDoctorPinDtos));
            return couponDoctorPinDtos;
        }
        return null;
    }

    /**
     * 查询可领和plus优惠券信息
     *
     * @param couponForSkus
     * @return
     */
    private List<CouponDoctorPinDTO> queryPlusCoupons(List<CouponForSkuDTO> couponForSkus, List<CouponDoctorPinDTO> couponDoctorPinDTOS) {
        if (CollectionUtil.isEmpty(couponForSkus)) {
            return couponDoctorPinDTOS;
        }
        if (StringUtil.isNotBlank(couponForSkus.get(0).getPin())) {
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(couponForSkus.get(0).getPin());
            if (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
                // 查询plus权益
                PlusRightsParam param = new PlusRightsParam();
                param.setUserPin(couponForSkus.get(0).getPin());
                param.setIsQueryVirtualRight(true);
                param.setExpectBeneficialCount(2);
                ExpectPlusBeneficialRemainDTO remainDTO = plusRightsExportServiceRpc.queryExpectPlusRightsRemain(param);
                if (Objects.nonNull(remainDTO) && Objects.nonNull(remainDTO.getTotalCount()) && remainDTO.getTotalCount() > 0) {
                    List<Set<String>> skuIdSetList = new ArrayList<>();
                    Set<String> allSkuIdSet = new HashSet<>();
                    for (CouponForSkuDTO forSkus : couponForSkus) {
                        Set<String> skuIdSetTemp = forSkus.getSkus().stream().filter(Objects::nonNull).map(String::valueOf).collect(Collectors.toSet());
                        if (CollectionUtil.isNotEmpty(skuIdSetTemp)) {
                            allSkuIdSet.addAll(skuIdSetTemp);
                        }
                    }

                    for (String skuId : allSkuIdSet) {
                        int idx = skuIdSetList.size() - 1;
                        Set<String> skuIdSetSplit = idx == -1 ? null : skuIdSetList.get(idx);
                        if (skuIdSetSplit == null || skuIdSetSplit.size() == 30) {
                            skuIdSetSplit = new HashSet<>();
                            skuIdSetList.add(skuIdSetSplit);
                        }
                        skuIdSetSplit.add(skuId);
                    }
                    Map<String, String> skuPriceMap = new HashMap<>();
                    for (Set<String> skuIdSetTemp : skuIdSetList) {
                        Map<String, String> priceMap = priceInfoServiceRpc.getRealPriceInfo(skuIdSetTemp);
                        if (MapUtils.isNotEmpty(priceMap)) {
                            skuPriceMap.putAll(priceMap);
                        }
                    }

                    if (Objects.isNull(couponDoctorPinDTOS)) {
                        couponDoctorPinDTOS = new ArrayList<>();
                    }
                    Map<Long, CouponDoctorPinDTO> doctorCouponMap = couponDoctorPinDTOS.stream().collect(Collectors.toMap(e -> e.getDoctorId(), e -> e, (k1, k2) -> k1));

                    // 如果有权益，再查sku价格，根据sku价格构造plus优惠券
                    for (CouponForSkuDTO skuDTO : couponForSkus) {
                        CouponDoctorPinDTO couponDoctorPinDTO = doctorCouponMap.get(skuDTO.getDoctorId());
                        if (Objects.isNull(couponDoctorPinDTO)) {
                            couponDoctorPinDTO = new CouponDoctorPinDTO();
                            couponDoctorPinDTOS.add(couponDoctorPinDTO);
                        }
                        List<CouponDTO> coupons = couponDoctorPinDTO.getCoupons();
                        if (Objects.isNull(coupons)) {
                            coupons = new ArrayList<>();
                            couponDoctorPinDTO.setCoupons(coupons);
                        }

                        boolean has25Sku = false;
                        for (Long skuId : skuDTO.getSkus()) {
                            String skuIdStr = String.valueOf(skuId);
                            if (skuPriceMap.containsKey(skuIdStr)) {
                                BigDecimal skuPrice = new BigDecimal(skuPriceMap.get(skuIdStr));
                                if (skuPrice.compareTo(BigDecimal.valueOf(25)) >= 0) {
                                    has25Sku = true;
                                    break;
                                }
                            }
                        }
                        // plus有满50减20和满25减10两种券，但是无论有一张券还是两张券，前端展示的文案是一样的，所以按照价格小的覆盖大的，只要有大于25的就行了
                        if (has25Sku) {
                            // 如果sku价格大于等于25
                            if (remainDTO.getTotalCount() >= 1) {
                                // 权益剩余次数大于等于1，就构造满25减10的plus优惠券
                                CouponDTO dto = new CouponDTO();
                                // 这里给个50010表示plus券，临时用
                                dto.setType(50010);
                                if (remainDTO.getTotalCount() == 1) {
                                    // 展示的标签文案
                                    dto.setName("抵10元");
                                    // 点击标签的提示语
                                    dto.setDiscountDesc("PLUS积分/权益兑换，可享部分服务满25减10");
                                    dto.setJumpUrl("https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                                } else {
                                    dto.setName("抵10或20元");
                                    dto.setDiscountDesc("PLUS积分/权益兑换，可享部分服务满25减10、满50减20");
                                    dto.setJumpUrl("https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                                }
                                dto.setQuota(new BigDecimal(25));
                                dto.setDiscount(new BigDecimal(10));
                                dto.setBatchId(Long.valueOf(RandomStringUtils.randomNumeric(10)));
                                coupons.add(0, dto);
                            }
                        }
                    }
                }
            }
        }
        return couponDoctorPinDTOS;
    }

    /**
     * 去除全品类券
     * @param coupons
     */
    private void removeCouponKind(List<CouponVO> coupons) {
        if(CollectionUtil.isEmpty(coupons)){
            return;
        }
        // 去除全品类券
        Iterator<CouponVO> iterator = coupons.iterator();
        while (iterator.hasNext()) {
            CouponVO coupon = iterator.next();
            if (coupon.getCouponKind() == 0) iterator.remove();
        }
    }

    @Override
    public List<SensitiveDTO> querySensitiveDiagDetial(Long orderId, Long pageIndex, Long pageSize) {

        //调用远程交易
        List<SensitiveDTO> sensitives = new ArrayList<>();
        com.jd.medicine.b2c.base.export.domain.JsfResult<PageBean<SensitiveMessageDTO>> jsfResult
                = sensitiveDiagMessageExport.sensitiveDiagDetial(orderId, pageIndex.intValue(), pageSize.intValue());
        logger.info("jsfResult data value={}", JsonUtil.toJSONString(jsfResult.getData()));
        if (jsfResult.isSuccess() && CollectionUtils.isNotEmpty(jsfResult.getData().getResultList())) {
            List<SensitiveMessageDTO> sensitiveMessages = jsfResult.getData().getResultList();
            logger.info("DoctorServiceImpl querySensitiveDiagDetial reult{}", JsonUtil.toJSONString(sensitiveMessages));
            for (SensitiveMessageDTO sensitiveMessage : sensitiveMessages) {
                SensitiveDTO sensitive = new SensitiveDTO();
                BeanUtils.copyProperties(sensitiveMessage, sensitive);
                sensitives.add(sensitive);
            }
        }
        return sensitives;
    }

    @Override
    public Boolean shieldDiags(Long orderId, Long visiable, String blockReason) {
        Boolean data = false;
        List<Long> orderIds = Lists.newArrayList(orderId);
        data = sensitiveDiagInfo.shieldDiags(orderIds, visiable, blockReason).getData();
        logger.info("DoctorServiceImpl shieldDiags reult{}", data);
        return data;
    }

    @Override
    public Boolean completePatientInfo(String userPin, ArchivesInfoParam archivesInfoParam) {
        Boolean data = false;
        Result<Boolean> result = diagPropertyUpdateExport.updateArchivesInfo(userPin, archivesInfoParam);
        if (result != null && result.getCode().equals(DefaultErrorCode.SUCCESS.getCode())) {
            logger.info("DoctorServiceImpl completePatientInfo reult：{}", JsonUtil.toJSONString(data));
            data = result.getData();
        }
        return data;
    }

    /**
     * 根据SKUID 来获取医生信息
     *
     * @param skuId SKUID
     * @return 医生信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.method.DoctorBaseInfoServiceImpl.getDoctorBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorAllInfo getDoctorBySkuId(Long skuId) {
        try {
            logger.info("DoctorInfoServiceImpl-->getDoctorBySkuId,查询医生详细信息,before,productId={}", skuId);
            DoctorQueryParam doctorQueryParam = new DoctorQueryParam();
            doctorQueryParam.setSkuId(skuId);
            JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryDoctorInfoByParam(doctorQueryParam);
            logger.info("DoctorInfoServiceImpl-->getDoctorBySkuId,查询医生详细信息,after,result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
                logger.error("DoctorInfoServiceImpl->getDoctorBySkuId,未查询到医生详细信息！");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_NULL);
            }
            //检查医生信息
            this.checkDoctorInfo(result.getData());
            //查询医生某服务
            DoctorSKUDTO finalSkuInfo = this.getDoctorServiceBySkuId(result.getData().getSkus(), skuId);
            //判断虚拟医生服务是否存在
            if (finalSkuInfo == null || finalSkuInfo.getSkuId() == null) {
                logger.info("DoctorInfoServiceImpl->getDoctorBySkuId->未查询到医生服务!");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_VIRTUAL_DOCTOR_NOT_HAVE_SERVICE);
            }
            DoctorAllInfo doctorAllInfo = new DoctorAllInfo();
            doctorAllInfo.setDoctorDiagDTO(result.getData());
            doctorAllInfo.setDoctorSKUDTO(finalSkuInfo);
            return doctorAllInfo;
        } catch (Throwable e) {
            logger.error("DoctorInfoServiceImpl->getDoctorBySkuId,查询医生详细信息异常", e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
        }
    }

    @Override
    public Boolean judgePrivateDoctor(DoctorDetailClientParam clientParam, NhpClientInfo nhpClientInfo) {
        try {
            logger.info("DoctorBaseInfoServiceImpl -> judgePrivateDoctor, clientParam:{}", JsonUtil.toJSONString(clientParam));
            DoctorBaseInfoClientDTO doctorBaseInfo = doctorSearchRpc.queryDoctorBaseInfoByDocId(clientParam, nhpClientInfo);
            logger.info("DoctorBaseInfoServiceImpl -> judgePrivateDoctor, doctorBaseInfo:{}", JsonUtil.toJSONString(doctorBaseInfo));
            if (Objects.nonNull(doctorBaseInfo) && Objects.nonNull(doctorBaseInfo.getTenantId())) {
                Boolean result = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_DOCTOR_TENANTID_KEY,  doctorBaseInfo.getTenantId());
                logger.info("DoctorBaseInfoServiceImpl -> judgePrivateDoctor, result:{}", result);
                if (result) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Throwable e) {
            logger.error("DoctorBaseInfoServiceImpl -> judgePrivateDoctor exception:", e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
        }
    }

    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl.receiveCouponBatch",mState = {JProEnum.TP, JProEnum.FunctionError},ignoreCodes = {"203001"})
    public Boolean receiveCouponBatch(ReceiveCouponBatchRequest request) {

        request.setShshshfp("-1");
        request.setShshshfpa("-1");
        request.setShshshfpb("-1");
        request.setJda("-1");
        request.setUserArea("-1");

        ReceiveCouponRequest receiveCouponRequest = new ReceiveCouponRequest();
        logger.info("DoctorBaseInfoServiceImpl-->receiveCouponBatch, request={}", JsonUtil.toJSONString(request));
        Boolean result = Boolean.FALSE;
        com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> responseResutlt = null;
        for (ReceiveCouponBatchRequest.Coupon coupon : request.getCoupons()) {
            BeanUtils.copyProperties(request,receiveCouponRequest);
            receiveCouponRequest.setEncryptedKey(coupon.getEncryptedKey());
            receiveCouponRequest.setRuleId(coupon.getRuleId());
            com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> response = nethpCouponExport.receiveCoupon(receiveCouponRequest);
            logger.info("DoctorBaseInfoServiceImpl-->receiveCoupon, request ={}  response={}", JsonUtil.toJSONString(receiveCouponRequest), JsonUtil.toJSONString(response));
            if(response.isSuccess()){
                //领取优惠卷，有一个成功的就算成功
                result = Boolean.TRUE;
            } else {
                responseResutlt = response;
            }
        }
        if(result){
            return true;
        }
        throw new BusinessException(RpcResultErrorCode.buildErrorResult(responseResutlt));
    }

    @Override
    public CheckDoctorOpenServiceDTO checkDoctorOpenService(String doctorPin, String tenantId, Integer serviceTypeId, Integer businessTypeId, String sceneCode) {
        try {
            // 查询医生服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorPin(doctorPin);
            if (StringUtil.isBlank(tenantId)) {
                doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            } else {
                doctorDetailClientParam.setTenantId(tenantId);
            }
            DoctorInfoDetailClientDTO doctorDetailInfo = doctorSearchRpc.queryDoctorInfoByDocPin(doctorDetailClientParam);
            if(doctorDetailInfo == null){
                return null;
            }
            CheckDoctorOpenServiceDTO checkDoctorOpenServiceDTO = new CheckDoctorOpenServiceDTO();
            checkDoctorOpenServiceDTO.setDoctorId(doctorDetailInfo.getDoctorId());
            checkDoctorOpenServiceDTO.setSecondDepartId(doctorDetailInfo.getSecondDepartId());
            if (Objects.nonNull(doctorDetailInfo) && CollectionUtil.isNotEmpty(doctorDetailInfo.getDoctorServiceInfoClientDTO())) {
                List<DoctorServiceInfoClientDTO> doctorServiceList = doctorDetailInfo.getDoctorServiceInfoClientDTO();
                List<DoctorServiceInfoClientDTO> filterResult = doctorServiceList.stream().filter(doctorService -> (serviceTypeId.equals(doctorService.getServiceTypeId())
                        && businessTypeId.equals(doctorService.getBusinessTypeId()) && sceneCode.equals(doctorService.getSceneCode())
                        && Objects.nonNull(doctorService.getOnSellStatus()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorService.getOnSellStatus()))).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(filterResult) && Objects.nonNull(filterResult.get(0))) {
                    logger.info("DoctorBaseInfoServiceImpl->checkDoctorOpenService->doctorServiceInfo={}", JsonUtil.toJSONString(filterResult));
                    checkDoctorOpenServiceDTO.setDoctorServiceInfoClientDTO(filterResult.get(0));
                }
            }
            return checkDoctorOpenServiceDTO;
        } catch (Throwable e) {
            logger.error("AfterPreDiagorderServiceImpl->checkDoctorOpenService->error=", e);
            // 自定义报警
            Profiler.businessAlarm(UmpCustomKeyConstant.CHECK_DOCTOR_OPEN_SERVICE_ERROR, String.format("校验医生开通服务异常-》doctorPin= %s, tenantId= %s, error= %s", doctorPin, tenantId, JsonUtil.toJSONString(e)));
        }
        return null;
    }

    @Override
    public DoctorSearchResultDTO searchDoctorListContext(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize, ParamContext paramContext) {
        if (doctorListParamDTO == null) {
            doctorListParamDTO = new DoctorListParamDTO();
        }
        Boolean enablePrivateDomain = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENABLE_PRIVATE_DOMAIN_SWITCH, false);
        //公私域打通，添加租户id，添加开关
        if(enablePrivateDomain){
            String tenantId = getTenderId();
            doctorListParamDTO.setTenantId(tenantId);
        }
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParamDTO, pageIndex, pageSize);
        DoctorSearchResultDTO doctorSearchResultDTO = buildDoctorSearchResultDTOViaDoctorForPageDTO(doctorForPageDTO,paramContext);
        return doctorSearchResultDTO;
    }

    @Override
    public Boolean judgeNewUserCoupon(List<Long> batchIds, String pin, String tenantType) {
        logger.info("DoctorBaseInfoServiceImpl->judgeNewUserCoupon->batchIds={}, pin={}, tenantType={}", batchIds, pin, tenantType);
        if (CollectionUtil.isEmpty(batchIds) || StringUtil.isBlank(pin)) {
            return Boolean.FALSE;
        }
        boolean result = false;
        try {
            // 查询新人活动
            List<CouponTemplateDTO> couponTemplates = couponInfoService.queryNewUserCouponList(pin, tenantType);
            if (CollectionUtil.isEmpty(couponTemplates)) {
                return Boolean.FALSE;
            }
            List<Long> newUserCouponBatchIds = couponTemplates.stream().map(CouponTemplateDTO::getBatchId).collect(Collectors.toList());
            logger.info("DoctorBaseInfoServiceImpl->judgeNewUserCoupon->newUserCouponBatchIds={}", JsonUtil.toJSONString(newUserCouponBatchIds));
            if (CollectionUtil.isEmpty(newUserCouponBatchIds)) {
                return Boolean.FALSE;
            }
            for (Long batchId : batchIds) {
                if (newUserCouponBatchIds.contains(batchId)) {
                    result = true;
                    break;
                }
            }
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl->judgeNewUserCoupon->e=", e);
        }
        logger.info("DoctorBaseInfoServiceImpl->judgeNewUserCoupon->result={}", result);
        return result;
    }

    /**
     * 查询医生列表(门诊加号)
     *
     * @param outpatientPlusSign 查询入参
     * @return
     */
    @Override
    public Boolean queryHospitalService(QueryHospitalServiceParam outpatientPlusSign) {
        logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, outpatientPlusSign={}", JSON.toJSONString(outpatientPlusSign));
        String tenantId = outpatientPlusSign.getTenantId();
        Long hospitalIdSet1 = outpatientPlusSign.getHospitalIdSet();
        Integer serviceGroup = outpatientPlusSign.getServiceGroup();
        Integer visibleStatus = outpatientPlusSign.getVisibleStatus();
        String redisKey = String.format(RedisConstant.QUERY_HOSPITAL_SERVICE, env, tenantId, hospitalIdSet1, serviceGroup,visibleStatus);
        // 缓存结果
        String redisValue = jimRedisService.get(redisKey);
        logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, redisKey={}, redisValue={}", redisKey, redisValue);
        if (StringUtil.isNotBlank(redisValue)){
            logger.info("DoctorBaseInfoServiceImpl -> 从缓存获取 queryHospitalService, redisValue={}", redisValue);
            return Boolean.valueOf(redisValue);
        }
        DoctorListClientParam doctorListClientParam = getDoctorListClientParam(tenantId, hospitalIdSet1, serviceGroup,visibleStatus);


        logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, doctorListClientParam={}", JSON.toJSONString(doctorListClientParam));
        List<DoctorInfoClientDTO> doctorInfoClientDTOS;
        Future<List<DoctorInfoClientDTO>> checkResultFuture = threadPoolTaskExecutor.submit(() ->
                doctorSearchRpc.queryDoctorInfoByDoctorIdListEs(doctorListClientParam)
        );
        try {
            Integer timeOut = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.queryDoctorListEsTimeOut, 70);
            logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, timeOut={}", timeOut);
            doctorInfoClientDTOS = checkResultFuture.get(timeOut, TimeUnit.MILLISECONDS);
        } catch (Throwable e) {
            logger.error("DoctorBaseInfoServiceImpl.queryDoctorInfoByDoctorIdListEs rpc 接口异常, param={}", JsonUtil.toJSONString(outpatientPlusSign), e);
            Profiler.businessAlarm(UmpKeyConstant.QUERY_HOSPITAL_SERVICE_RPC_TIME_OUT,
                    String.format("查询医院下是否存在特定服务的医生，医院id【%s】从主数据查询特定医院、租户、服务下的医生列表异常，logid:%s, 异常信息：%s",
                            outpatientPlusSign.getHospitalIdSet(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            return false;
        }
        logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, doctorInfoClientDTOS={}", JSON.toJSONString(doctorInfoClientDTOS));
        // 异常返回null，只要请求了，接口正常调用，没查到数据，反参是空数组
        // {"code":"0000","data":{"data":[],"nextPage":0,"offset":0,"pageNo":1,"pageSize":1,"totalPage":0},"msg":"OK","success":true}
        if (null == doctorInfoClientDTOS){
            return false;
        }
        // 只要有数据，说明有门诊加号服务的医生
        if (CollectionUtil.isNotEmpty(doctorInfoClientDTOS)){
            jimRedisService.setEx(redisKey, String.valueOf(Boolean.TRUE), RedisConstant.TEN_SECOND, TimeUnit.SECONDS);
            return true;
        }
        logger.info("DoctorBaseInfoServiceImpl -> queryHospitalService, 当前医院没有医生存在门诊加号服务");
        jimRedisService.setEx(redisKey, String.valueOf(Boolean.FALSE), RedisConstant.TEN_SECOND, TimeUnit.SECONDS);
        return false;
    }

    /**
     * 构建查询参数
     *
     * @param tenantId
     * @param hospitalIdSet1
     * @param visibleStatus
     * @return
     */
    private DoctorListClientParam getDoctorListClientParam(String tenantId, Long hospitalIdSet1, Integer serviceGroup, Integer visibleStatus) {
        DoctorListClientParam doctorListClientParam = new DoctorListClientParam();
        Set<Long> hospitalIdSet = new HashSet<>();
        hospitalIdSet.add(hospitalIdSet1);
        doctorListClientParam.setTenantId(tenantId);
        doctorListClientParam.setHospitalIdSet(hospitalIdSet);
        // 服务在线的
        doctorListClientParam.setOnSellStatus(8);
        Set<Integer> serviceGroupSet = new HashSet<>();
        serviceGroupSet.add(serviceGroup);
        doctorListClientParam.setServiceGroupTypeSet(serviceGroupSet);

        // 按条件，其实只要有一个就可以展示门诊加号入口
        doctorListClientParam.setPageSize(1);
        doctorListClientParam.setPageIndex(1);
        doctorListClientParam.setVisibleStatus(visibleStatus);
        // 指定需要的字段 测试了下，如果不指定，慢近80ms
        /*Set<String> sourceFetchSet = new HashSet<>();
        sourceFetchSet.add("docId");
        doctorListClientParam.setSourceFetchSet(sourceFetchSet);*/
        return doctorListClientParam;
    }

    /**
     * 查询医生信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 医生列表
     */
    @Override
    public List<HallDoctorDTO> queryDoctorListByScene(HallDepartmentParam hallDepartmentParam) {
        logger.info("queryDoctorList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        String sceneCode = hallDepartmentParam.getSceneCode();
        // 获取ducc配置,沟通结果无配置不需要报警,这里输出日志方便排错
        String configValue = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.RECOMMEND_DOCTOR_LIST_CONFIG, "");
        // 获取ducc配置的推荐医生数量
        String recommendCount = DoctorListConfigUtil.getRecommendCountBySceneCode(configValue, sceneCode);
        // 从AI侧查询推荐医生信息
        Map<String, Object> paramMap = PatientHallAssembler.buildAiRecommendParam(hallDepartmentParam, recommendCount, getDivison(hallDepartmentParam.getLon(), hallDepartmentParam.getLat()));
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOS = nethpAiCenterRpc.doctorRecommend(sceneCode, paramMap);
        // 根据AI返回结果初始化推荐医生数据
        List<HallDoctorDTO> initDoctorDTOS = PatientHallAssembler.initDoctorDTOS(doctorRecommendRankDTOS);
        logger.info("queryDoctorList initDoctorDTOS result:{}", JsonUtil.toJSONString(initDoctorDTOS));
        // 没有推荐的医生数据
        if (CollectionUtil.isEmpty(initDoctorDTOS)) {
            return new ArrayList<>(0);
        }
        // 从主数据查询医生信息
        List<Long> doctorIds = initDoctorDTOS.stream().map(HallDoctorDTO::getDoctorId).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, PatientHallAssembler.TEND_ID);
        List<Future<?>> futures = new ArrayList<>(4);
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        // 医生标签 某百强医院医生 专科带头人
        Map<Long, HospitalDetailInfoClientDTO> doctorTitleMap = new HashMap<>();
        futures.add(threadPoolTaskExecutor.submit(() -> {
            putThreadLogId(logId, traceId);
            getHospitalDetailInfoClientDTOMap(doctorTitleMap, doctorClientDTOS);
        }));
        // 获取医生好评列表
        Map<Long, List<SimpleEvaluationDTO>> doctor3MonthGoodEvaluation = new HashMap<>();
        // 获取医生问诊单接诊信息
        Map<Long, List<DoctorDiagInfo>> doctorDiagInfos = new HashMap<>();
        Boolean entertainingDiversionsSwitch = DoctorListConfigUtil.getEntertainingDiversionsSwitch(configValue);
        if(entertainingDiversionsSwitch) {
            futures.add(threadPoolTaskExecutor.submit(() -> {
                putThreadLogId(logId, traceId);
                getDoctor3MonthGoodEvaluation(doctor3MonthGoodEvaluation, doctorIds, configValue);
            }));
            futures.add(threadPoolTaskExecutor.submit(() -> {
                getDoctorDiagInfos(doctorDiagInfos, doctorIds, logId, traceId, configValue);
            }));
        }
        // 获取线程结果
        if (CollectionUtils.isNotEmpty(futures)) {
            for (Future<?> future : futures) {
                try {
                    future.get(DoctorListConfigUtil.getLongByConfig(configValue, "doctorMarqueeFuturesTimeOut", 300L), TimeUnit.MILLISECONDS);
                } catch (Throwable e) {
                    logger.error("DoctorBaseInfoServiceImpl.queryDoctorListByScene rpc 接口异常, param={}", JsonUtil.toJSONString(hallDepartmentParam), e);
                    Profiler.businessAlarm(UmpKeyConstant.QUERY_DOCTOR_LIST_BY_SCENE_RPC_TIME_OUT,
                            String.format("根据场景值查询医生列表（专家在线），获取底层rpc非医生数据时超时，logid:%s, 参数:%s, 异常信息：%s",
                                    MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(hallDepartmentParam), JsonUtil.toJSONString(e)));
                }
            }
        }
        // 从ducc获取医生服务配置
        String doctorServiceConfig = DoctorListConfigUtil.getPatientHallDoctorService(configValue);
        List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(doctorServiceConfig, PatientHallBO.ServiceBO.class);

        //查询疾病标签
        List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorIds.stream().map(docId -> {
            DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
            doctorDiseaseLabelParam.setDoctorId(docId);
            doctorDiseaseLabelParam.setTenantId(PatientHallAssembler.TEND_ID);
            return doctorDiseaseLabelParam;
        }).collect(Collectors.toList());
        Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap = doctorEvaluationRemoteService.queryDoctorDiseaseLabelMap(doctorDiseaseLabelParams);

        //专家在线配置信息
        Map<String, Object> configInfo = JsonUtil.parseObject(DoctorListConfigUtil.getExpertsOnlineConfig(configValue), Map.class);
        //查询医生在线状态
        Map<Long, Boolean> onlineStatus = doctorActiveService.queryOnlineStatus(doctorClientDTOS);
        Division userDivison = getDivison(hallDepartmentParam.getLon(), hallDepartmentParam.getLat());
        // 根据主数据返回转换医生信息明细,并按服务类型排序: 电话-视频
        List<HallDoctorDTO> hallDoctorDTOS = PatientHallAssembler.convertDoctorDTOList(configInfo,
                onlineStatus,
                initDoctorDTOS,
                doctorClientDTOS,
                doctorServiceBoList,
                doctorDiseaseLabelMap,
                doctorTitleMap,
                doctor3MonthGoodEvaluation,
                doctorDiagInfos,
                userDivison,
                doctorAverageResponseTimeService);
        logger.info("queryDoctorList end,the result is:{}", JsonUtil.toJSONString(hallDoctorDTOS));

        Boolean exceptionCodeCastSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SET_HALL_DOCTORDTO_TRACEID_SWITCH, false);
        if(exceptionCodeCastSwitch){
            hallDoctorDTOS = setHallDoctorDTOPriceFass(hallDoctorDTOS,doctorRecommendRankDTOS);
        }

        // 批量查询医院信息，获取医院简称
        Set<Long> hospitalIdSet = hallDoctorDTOS.stream().map(e -> e.getHospitalInfo().getHospitalId()).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);


        //医院名称隐藏
        hallDoctorDTOS.stream().forEach(temp -> {
            // 设置医院简称中的第一个简称
            temp.getHospitalInfo().setHospitalDescOne(hospitalDescOneMap.get(temp.getHospitalInfo().getHospitalId()));
            hospitalBaseInfoService.replaceHospital(Arrays.asList(temp.getHospitalInfo()),Arrays.asList("hospitalName", "hospitalDescOne"),String.valueOf(temp.getHospitalInfo().getHospitalId()),temp.getHospitalInfo().getClass());
        });
        // 接诊数合规处理
        try {
            hallDoctorDTOS.stream().forEach(temp -> {
                DoctorInfoClientDTO dto = doctorClientDTOS.stream().filter(e -> temp.getDoctorId().equals(e.getDocId())).findFirst().get();
                String receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(dto.getReceivePatientNum());
                temp.getFeedbackInfo().setReceivePatientNum(receivePatientNum);
            });
        }catch (Exception e){
            logger.error("queryDoctorListByScene->接诊数合规处理异常",e);
        }
        return hallDoctorDTOS;
    }


    /**
     * 专家在线设置医生服务价格接fass
     * @param hallDoctorDTOS
     * @param doctorRecommendRankDTOS
     * @return
     */
    private List<HallDoctorDTO> setHallDoctorDTOPriceFass(List<HallDoctorDTO> hallDoctorDTOS,List<DoctorRecommendRankDTO> doctorRecommendRankDTOS) {
        logger.info("queryDoctorList setHallDoctorDTOTraceIdFass ");
        Map<String, Object> param = new HashMap<>();
        param.put("hallDoctorDTOS", hallDoctorDTOS);
        param.put("doctorRecommendRankDTOS", doctorRecommendRankDTOS);
        hallDoctorDTOS = (List<HallDoctorDTO>)vegaService.getData("reSetHallDoctorDTOPrice", param);
        return hallDoctorDTOS;
    }

    private void putThreadLogId(String logId, String traceId) {
        if (StringUtil.isNotBlank(logId)) {
            MDC.put(SystemConstant.RX_LOGID, logId);
        }
        if (StringUtil.isNotBlank(traceId)) {
            MDC.put(SystemConstant.NHP_TRACE_LOGID, traceId);
        }
    }

    /**
     * 获取医生标签数据map
     * @param doctorTitleMap  医生标签map<医生id, 标签list>
     * @param doctorClientDTOS 医生数据信息
     */
    private void getHospitalDetailInfoClientDTOMap(Map<Long/*医生id*/, HospitalDetailInfoClientDTO> doctorTitleMap, List<DoctorInfoClientDTO> doctorClientDTOS) {
        logger.info("DoctorBaseInfoServiceImpl -> getDoctorTitleMap, doctorClientDTOS.size()={}", doctorClientDTOS.size());
        // 医院标签信息 hospitalSortTop（排名标识）
        List<Long> collect = doctorClientDTOS.stream().map(DoctorInfoClientDTO::getHospitalId).distinct().collect(Collectors.toList());
        logger.info("DoctorBaseInfoServiceImpl -> getDoctorTitleMap, collect={}", JSON.toJSONString(collect));
        Map<Long, HospitalDetailInfoClientDTO> longHospitalDetailInfoClientDTOMap = hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(collect);
        logger.info("DoctorBaseInfoServiceImpl -> getDoctorTitleMap, longHospitalDetailInfoClientDTOMap={}", JSON.toJSONString(longHospitalDetailInfoClientDTOMap));
        for (DoctorInfoClientDTO doctorClientDTO : doctorClientDTOS) {
            HospitalDetailInfoClientDTO hospitalDetailInfoClientDTO = longHospitalDetailInfoClientDTOMap.get(doctorClientDTO.getHospitalId());
            doctorTitleMap.put(doctorClientDTO.getDocId(),hospitalDetailInfoClientDTO);
        }
        logger.info("DoctorBaseInfoServiceImpl -> getDoctorTitleMap, doctorTitleMap={}", JSON.toJSONString(doctorTitleMap));
    }

    /**
     * 获取医生好评列表
     * @param doctorIds
     * @return
     */
    private void getDoctor3MonthGoodEvaluation(Map<Long, List<SimpleEvaluationDTO>> doctor3MonthGoodEvaluation, List<Long> doctorIds, String configValue) {
        if(CollectionUtil.isEmpty(doctorIds)){
            return;
        }
        List<Long> docIdListNotRedis = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            String entertainingDiversionsDoctorId = jimRedisService.get(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_EVALUATION + doctorId);
            if(StringUtil.isBlank(entertainingDiversionsDoctorId)){
                docIdListNotRedis.add(doctorId);
            } else if(!entertainingDiversionsDoctorId.equals("1")){
                List<SimpleEvaluationDTO> simpleEvaluationDTOS = JsonUtil.parseArray(entertainingDiversionsDoctorId, SimpleEvaluationDTO.class);
                doctor3MonthGoodEvaluation.put(doctorId, simpleEvaluationDTOS);
            }
        }

        if (CollectionUtil.isEmpty(docIdListNotRedis)){
            logger.info("DoctorBaseInfoServiceImpl->getDoctorDiagInfos,评价数据全走缓存");
            return;
        }

        GoodEvaluationParam goodEvaluationParam = new GoodEvaluationParam();
        goodEvaluationParam.setDoctorIds(docIdListNotRedis);
        List<GoodEvaluationDoctorDTO> last3MonthGoodEvaluation = doctorEvaluationRemoteService.getLast3MonthGoodEvaluation(goodEvaluationParam);
        if (CollectionUtil.isNotEmpty(last3MonthGoodEvaluation)){
            for (GoodEvaluationDoctorDTO goodEvaluationDoctorDTO : last3MonthGoodEvaluation) {
                if(CollectionUtil.isNotEmpty(goodEvaluationDoctorDTO.getSimpleEvaluations())) {
                    //删除掉查询到数据的
                    docIdListNotRedis.remove(goodEvaluationDoctorDTO.getDoctorId());
                    doctor3MonthGoodEvaluation.put(goodEvaluationDoctorDTO.getDoctorId(), goodEvaluationDoctorDTO.getSimpleEvaluations());
                    jimRedisService.setEx(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_EVALUATION + goodEvaluationDoctorDTO.getDoctorId(), JsonUtil.toJSONString(goodEvaluationDoctorDTO.getSimpleEvaluations()), 60, TimeUnit.SECONDS);
                }
            }
        }
        if(CollectionUtil.isNotEmpty(docIdListNotRedis)){
            for (Long docIdListNotRedi : docIdListNotRedis) {
                long timeOut = DoctorListConfigUtil.getEntertainingDiversionsRedisTimeOut(configValue);
                jimRedisService.setEx(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_EVALUATION + docIdListNotRedi, "1", timeOut, TimeUnit.MINUTES);
            }
        }

    }

    /**
     * 获取医生问诊数据信息
     * @param doctorIds
     * @return
     */
    private void getDoctorDiagInfos(Map<Long, List<DoctorDiagInfo>> doctorDiagInfos, List<Long> doctorIds, String logId, String traceId, String configValue) {
        try {
            putThreadLogId(logId,traceId);
            logger.info("DoctorBaseInfoServiceImpl -> getDoctorDiagInfos, doctorIds={}", doctorIds);
            if(CollectionUtil.isEmpty(doctorIds)){
                return;
            }
            List<Long> docIdListNotRedis = new ArrayList<>();
            for (Long doctorId : doctorIds) {
                String diagDoctor = jimRedisService.get(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_DIAG + doctorId);
                if(StringUtil.isBlank(diagDoctor)){
                    docIdListNotRedis.add(doctorId);
                } else if(!diagDoctor.equals("1")){
                    List<DoctorDiagInfo> doctorDiagInfoList = JsonUtil.parseArray(diagDoctor, DoctorDiagInfo.class);
                    doctorDiagInfos.put(doctorId, doctorDiagInfoList);
                }
            }
            if(CollectionUtil.isEmpty(docIdListNotRedis)){
                logger.info("DoctorBaseInfoServiceImpl->getDoctorDiagInfos,医生数据全走缓存");
                return;
            }
            JSONObject config = JsonUtil.parseObject(configValue);
            Integer latestHourAmount = config.getInteger("latestHourAmount");
            long timeOut = DoctorListConfigUtil.getEntertainingDiversionsRedisTimeOut(configValue);
            //跑马灯只需要返回3个，兼容通过用户PIN查询用户昵称次数
            Map<Long, List<CriticalDiagInfo>> queryDiagInfoList = doctorExportRpc.queryDiagInfoList(docIdListNotRedis, 3, latestHourAmount);
            if(MapUtils.isNotEmpty(queryDiagInfoList)) {
                List<String> userPinList = new ArrayList<>();
                queryDiagInfoList.forEach((doctorId, diagListObj) -> {
                    if(CollectionUtil.isEmpty(diagListObj)){
                        return;
                    }
                    for (CriticalDiagInfo diag : diagListObj) {
                        userPinList.add(diag.getUserPin());
                    }
                });
                Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(userPinList, null);
                if(MapUtils.isNotEmpty(queryDiagInfoList)){
                    queryDiagInfoList.forEach((doctorId, value)->{
                        if(CollectionUtil.isEmpty(value)) {
                            return;
                        }
                        docIdListNotRedis.remove(doctorId);
                        List<DoctorDiagInfo> diagList = new ArrayList<>();
                        for (CriticalDiagInfo criticalDiagInfo : value) {
                            DoctorDiagInfo doctorDiagInfo = new DoctorDiagInfo();
                            String name = userInfoByPins != null && StringUtil.isNotBlank(userInfoByPins.get(criticalDiagInfo.getUserPin())) ? userInfoByPins.get(criticalDiagInfo.getUserPin()) : criticalDiagInfo.getUserPin();
                            doctorDiagInfo.setNickName(MaskUtil.desensitizedName(name));
                            diagList.add(doctorDiagInfo);
                        }
                        doctorDiagInfos.put(doctorId, diagList);
                        jimRedisService.setEx(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_DIAG + doctorId, JsonUtil.toJSONString(diagList), timeOut, TimeUnit.MINUTES);
                    });
                }
            }
            if(CollectionUtil.isNotEmpty(docIdListNotRedis)){
                for (Long docIdListNotRedi : docIdListNotRedis) {
                    jimRedisService.setEx(env + RedisConstant.DOCTOR_ENTERTAINING_IVERSIONS_DIAG + docIdListNotRedi, "1", timeOut, TimeUnit.MINUTES);
                }
            }
            logger.info("DoctorBaseInfoServiceImpl -> getDoctorDiagInfos, doctorDiagInfos={}", JSON.toJSONString(doctorDiagInfos));
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl->getDoctorDiagInfos,error",e);
        }
    }

    /**
     * 根据医生id和上线渠道查询服务包列表
     * @param docId 医生ID
     * @param onLineChannelName 上线渠道
     * @return 服务包集合
     */
    @Override
    public List<ServicePackageClientDTO> queryServicePackageListByDocIdAndChannel(Long docId, String onLineChannelName) {
        return doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(docId, onLineChannelName);
    }

    /**
     * 拼装医生全信息
     *
     * @param doctorSkus 医生服务集合
     * @param skuId      SKUID
     * @return 医生某服务信息
     */
    private DoctorSKUDTO getDoctorServiceBySkuId(List<DoctorSKUDTO> doctorSkus, Long skuId) {
        for (DoctorSKUDTO doctorSKUDTO : doctorSkus) {
            if (doctorSKUDTO.getSkuId() != null && skuId.intValue() == doctorSKUDTO.getSkuId().intValue()) {
                return doctorSKUDTO;
            }
        }
        return null;
    }
    /**
     * 检查医生信息
     *
     * @param doctorInfo 医生信息
     */
    private void checkDoctorInfo(DoctorDiagDTO doctorInfo) {
        if (doctorInfo.getDepartmentId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_DEPART_NULL);
        }
        if (doctorInfo.getSecondDepartId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SECOND_DEPART_NULL);
        }
        if (doctorInfo.getHospitalId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_HOSPITAL_NULL);
        }
        if (doctorInfo.getDoctorId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_ID_NULL);
        }
        if (DoctorJobType.fromType(doctorInfo.getJobType()) == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_JOB_TYPE_ERROR);
        }
        if (CollectionUtil.isEmpty(doctorInfo.getSkus())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NULL);
        }
    }

    private DoctorSearchResultDTO buildDoctorSearchResultDTOViaDoctorForPageDTO(DoctorForPageDTO doctorForPageDTO,ParamContext paramContext) {
        if (doctorForPageDTO == null) {
            return null;
        }
        DoctorSearchResultDTO doctorSearchResultDTO = new DoctorSearchResultDTO();
        doctorSearchResultDTO.setPageIndex(doctorForPageDTO.getPageIndex());
        doctorSearchResultDTO.setPageSize(doctorForPageDTO.getPageSize());
        doctorSearchResultDTO.setTotalCount(doctorForPageDTO.getTotalCount());
        doctorSearchResultDTO.setHasNextPage(doctorForPageDTO.isHasNextPage());

        List<DoctorInfoDTO> doctorInfoDTOList = doctorForPageDTO.getDoctorInfoDTOList();
        if (!CollectionUtil.isEmpty(doctorInfoDTOList)) {
            //获取医生对应的活动信息
            List<Long> doctorIds = doctorInfoDTOList.stream().map(d -> d.getDoctorId()).collect(Collectors.toList());
            Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

            List<DoctorSearchItemDTO> doctorSearchItemDTOList = new ArrayList<>(doctorInfoDTOList.size());
            doctorSearchResultDTO.setDoctorInfoDTOList(doctorSearchItemDTOList);
            for (DoctorInfoDTO doctorInfoDTO : doctorInfoDTOList) {
                doctorSearchItemDTOList.add(buildDoctorSearchItemDTOViaDoctorInfoDTO(doctorInfoDTO, activityMap));
            }
        }
        try{
            //设置用户打标
            if(paramContext != null){
                paramContext.putObject(DoctorCompConstants.HOSPITAL_DOCTOR_RETURN_DATA_KEY,doctorSearchResultDTO);
                paramContext.putObject(DoctorCompConstants.HOSPITAL_DOCTOR_ORIGIN_DATA_KEY,doctorInfoDTOList);
            }
            for(FloorDataWrapperUnit unit:wrapperDoctorTagUnits){
                unit.wrapperData(paramContext);
            }
        }catch (Exception e){
            logger.error("DoctorBaseInfoServiceImpl.buildDoctorSearchItemDTOViaDoctorInfoDTO,填充组件异常",e);
        }
        return doctorSearchResultDTO;
    }

    private DoctorSearchItemDTO buildDoctorSearchItemDTOViaDoctorInfoDTO(DoctorInfoDTO doctorInfoDTO, Map<String, ActivitySkuDTO> activityMap) {
        DoctorSearchItemDTO doctorSearchItemDTO = new DoctorSearchItemDTO();
        BeanUtil.copyProperties(doctorInfoDTO, doctorSearchItemDTO, "doctorServiceInfoList");
        List<com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO> doctorServiceInfoDTOList = doctorInfoDTO.getDoctorServiceInfoList();
        if (!CollectionUtil.isEmpty(doctorServiceInfoDTOList)) {
            List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList = new ArrayList<>(doctorServiceInfoDTOList.size());
            doctorSearchItemDTO.setDoctorServiceInfoList(doctorServiceInfoList);
            for (com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO doctorServiceInfoDTO : doctorServiceInfoDTOList) {
                DoctorServiceInfoForSearchDTO doctorServiceInfo = buildDoctorServiceInfoForSearchDTOViaDoctorServiceInfoDTO(doctorServiceInfoDTO);
                //设置医生服务活动信息
                setDoctorActivityInfo(doctorSearchItemDTO, doctorServiceInfo, activityMap);
                doctorServiceInfoList.add(doctorServiceInfo);
            }
            //设置活动剩余名额
            setDoctorActivityRemainingNum(doctorSearchItemDTO, doctorServiceInfoList, activityMap);
        }


        //查询设置最低价sku
        Long lowestSku=DoctorDetailConstant.DEFALT_LOWEST_SKU;
        //服务判空处理
        if(Objects.nonNull(doctorInfoDTO.getDoctorServiceInfoList())){
            lowestSku = doctorInfoDTO.getDoctorServiceInfoList().stream().filter(service -> Objects.nonNull(service) && DoctorDetailConstant.DOCTOR_SERVICE_SPECIAL_ON_SELL.equals(service.getOnSellStatus()))
                    .min(Comparator.comparing(com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO::getJdPrice))
                    .map(service -> service.getSkuId()).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
        }
        logger.info("查询获取的最低价sku为={}", JsonUtil.toJSONString(lowestSku));
        doctorSearchItemDTO.setLowestSku(lowestSku);

        //医生标签按类型封装
        List<DoctorTagDTO> doctorTags = new ArrayList<>();

        try {
            String scriptString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DUCC_KEY_DOCTOR_TAG_LEVEL_SCRIPT, "");
            ScriptEngine scriptEngine = ScriptUtils.getEngine(ScriptUtils.SCRIPT_GROOVY);

            Bindings bindings = scriptEngine.createBindings();
            bindings.put("doctorInfoDTO", doctorInfoDTO);
            bindings.put("doctorTags", doctorTags);
            doctorTags = (List<DoctorTagDTO>) scriptEngine.eval(scriptString, bindings);
        } catch (Throwable e) {
            logger.info("DoctorBaseInfoServiceImpl-->buildDoctorSearchItemDTOViaDoctorInfoDTO,is error", e);
        }
        //获取医生打标map
        Map<Integer, List<DoctorTagSearchDTO>> doctorTagMap = doctorInfoDTO.getDoctorTagSearchDTOMap();
        if (doctorTagMap != null && !doctorTagMap.isEmpty()) {
            logger.info("DoctorBaseInfoServiceImpl-->buildDoctorSearchItemDTOViaDoctorInfoDTO, doctorTagMap={}", JsonUtil.toJSONString(doctorTagMap));
            //获取医生营销标签
            List<DoctorTagSearchDTO> doctorTagsMarketing = doctorTagMap.get(FrontConstant.DOCTOR_TAG_MARKETING);
            logger.info("DoctorBaseInfoServiceImpl-->buildDoctorSearchItemDTOViaDoctorInfoDTO, doctorTagsMarketing={}", JsonUtil.toJSONString(doctorTagsMarketing));
            if (CollectionUtils.isNotEmpty(doctorTagsMarketing)) {
                //获取营销标签展示配置
                String doctorTagsMarketingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_TAG_MARKETING_CONFIG, "{}");
                JSONObject doctorTagConfigJson = JSONObject.parseObject(doctorTagsMarketingConfig);
                //将医生营销类标签封装统一返回
                for (DoctorTagSearchDTO doctorTagSearchDTO : doctorTagsMarketing) {
                    //根据标签id获取标签属性配置，未获取到则不做后续处理
                    JSONObject doctorTagJson = doctorTagConfigJson.getJSONObject(doctorTagSearchDTO.getDictionaryId().toString());
                    if (doctorTagJson == null) {
                        continue;
                    }
                    doctorTags.add(new DoctorTagDTO(doctorTagSearchDTO.getDictionaryId().toString(),
                            doctorTagJson.getInteger("tagType"), doctorTagJson.getString("tagContent"), 0, true));
                }
            }
        }
        doctorSearchItemDTO.setDoctorTagList(doctorTags);
        return doctorSearchItemDTO;
    }

    private DoctorServiceInfoForSearchDTO buildDoctorServiceInfoForSearchDTOViaDoctorServiceInfoDTO(com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO doctorServiceInfoDTO) {
        DoctorServiceInfoForSearchDTO doctorServiceInfoForSearchDTO = new DoctorServiceInfoForSearchDTO();
        BeanUtil.copyProperties(doctorServiceInfoDTO, doctorServiceInfoForSearchDTO);
        return doctorServiceInfoForSearchDTO;
    }

    /**
     * 处理电话问诊多个服务时，只保留一个
     * @param doctor
     */
    private void processMultiPhoneDiagSku(DoctorDetailDTO doctor){
        if(doctor == null || CollectionUtils.isEmpty(doctor.getServiceList())){
            return;
        }
        List<Services> servicesList=doctor.getServiceList();
        Map<String,Services> servicesMap=new HashMap<>();
        for (Services services : servicesList) {
//            if(services.getServiceTypeId() == null || services.getBusinessTypeId()==null){
//                医生服务包services中ServiceTypeId和BusinessTypeId属性均为null（参见com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl.covertServicePackageToService）
//                所以不可以这样处理。否则会将医生服务包过滤掉，导致医生主页服务中医生服务包无法展示
//                continue;
//            }
            String key=services.getServiceTypeId()+"_"+services.getBusinessTypeId();
            //电话问诊
            if(ServiceTypeEnum.PHONE.getId().equals(services.getServiceTypeId())&& BusinessTypeEnum.COMMON.getType().equals(services.getBusinessTypeId())){
                if(servicesMap.containsKey(key)){
                    continue;
                }
            }
            servicesMap.put(key,services);
        }
        List<Services> servicesListResult=new ArrayList<>(servicesMap.values());
        doctor.setServiceList(servicesListResult);
    }

    private Map<String,ServiceDescriptionConfig> getDescConfig(){
        //获取配置信息
        String descrptionConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "service_description_config", "");
        if(StringUtil.isBlank(descrptionConfig)){
            return null;
        }
        //解析配置信息
        Map<String,ServiceDescriptionConfig> configList = null;
        try {
            configList = JsonUtil.parseObject(descrptionConfig,new TypeReference<Map<String, ServiceDescriptionConfig>>() {});
        }catch (Exception e){
            logger.error("服务描述配置信息出现错误，无法解析，config={},e={}",descrptionConfig,e.getMessage(),e);
            return null;
        }
        return configList;
    }

    private Map<String,ServiceTypeNameReplaceConfig> getTypeNameConfig(){
        //获取配置信息
        String serviceTypeNameConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "service_type_name_replace_config", "");
        if (StringUtil.isBlank(serviceTypeNameConfig)){
            return null;
        }
        //解析配置信息
        Map<String,ServiceTypeNameReplaceConfig> configList = null;
        try {
            configList = JsonUtil.parseObject(serviceTypeNameConfig,new TypeReference<Map<String, ServiceTypeNameReplaceConfig>>() {});
        }catch (Exception e){
            logger.error("服务名称配置信息出现错误，无法解析，config={},e={}",serviceTypeNameConfig,e.getMessage(),e);
        }
        return configList;
    }

    /**
     * 设置当前是否已关注状态
     *
     * @param param
     * @param doctor
     */
    private void setFollowStatus(DoctorDetailParam param, DoctorDetailDTO doctor) {
        doctor.setFollowed(false);

        if ((null != param) && !StringUtil.hasBlank(param.getPin()) && (null != param.getDoctorId())) {

            DoctorFollowDTO doctorFollowDTO = new DoctorFollowDTO();
            doctorFollowDTO.setUserPin(param.getPin());
            doctorFollowDTO.setDoctorId(param.getDoctorId());

            logger.info("DoctorBaseInfoServiceImpl-->setFollowStatus,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
            Result<Boolean> isFollowedResult = doctorFollowExport.isFollowed(doctorFollowDTO);
            logger.info("DoctorBaseInfoServiceImpl-->setFollowStatus,isFollowedResult:{}", JsonUtil.toJSONString(isFollowedResult));

            if (null != isFollowedResult && (isFollowedResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

                Boolean isFollowed = isFollowedResult.getData();
                doctor.setFollowed(isFollowed);
            }
        }
    }

    private Services getServices(Long doctorId, DoctorServiceInfoDTO item, Map<String, ActivitySkuDTO> activityMap,
                                 Map<String,ServiceDescriptionConfig> descConfig,
                                 Map<String,ServiceTypeNameReplaceConfig> typeNameConfig,
                                 String userPin,
                                 Integer professionType) {

        //只需要判断=8就展示，!=8就隐藏,8是上架状态，其他都是下架状态
        if (item == null || !ON_SELL.equals(item.getOnSellStatus())) {
            return null;
        }
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(item.getCurrentPrice()));
        sers.setJdPrice(processPrice(item.getJdPrice()));
        if(item.getJdVolunteer()==null){
            sers.setJdVolunteer(false);
        }else {
            sers.setJdVolunteer(item.getJdVolunteer());
        }
        sers.setJdVolunteerEndTime(item.getJdVolunteerEndTime());
        sers.setJdVolunteerNum(item.getJdVolunteerNum());
        sers.setJdVolunteerStartTime(item.getJdVolunteerStartTime());
        sers.setServiceTypeId(item.getServiceTypeId());
        sers.setServiceTypeName(item.getServiceTypeName());
        sers.setSkuId(item.getSkuId());

        sers.setSourceId(item.getSourceId());
        sers.setSourceName(item.getSourceName());
        sers.setSkuImg(item.getSkuImg());
        sers.setSkuName(item.getSkuName());
        sers.setJdVolunteerName(item.getJdVolunteerName());
        sers.setServiceUserNum(item.getServiceUserNum());
        sers.setOnSellStatus(item.getOnSellStatus());

        sers.setSceneCode(item.getSceneCode());
        sers.setBusinessTypeId(item.getBusinessTypeId());
        sers.setTeamId(item.getTeamId());
        sers.setTeamName(item.getTeamName());
        sers.setTeamMemberAmount(item.getTeamMemberAmount());
        sers.setMainSceneCode(item.getSceneCode());
        sers.setServiceGroupId(item.getServiceGroupId());
        sers.setSessionRound(item.getSessionRound());
        //设置服务活动相关信息
        setDoctorDetailActivityInfo(doctorId, sers, activityMap, userPin);

        // 设置描述信息按照配置来搞
        sers.setDescription(this.getDescription(doctorId,item,descConfig,activityMap,userPin));
        //因为外层ducc配置的默认值是单位是分钟，所有在这里转换成分钟
        String diagTime = null;
        Integer telephoneServiceLength = item.getTelephoneServiceLength();
        Integer serviceLength = item.getServiceLength();
        if(telephoneServiceLength != null && telephoneServiceLength > 0){
            diagTime = telephoneServiceLength /60 + "";
        } else if(serviceLength != null && serviceLength > 0){
            diagTime = serviceLength /60 + "";
        }
        sers.setDiagTime(diagTime);
        // 设置服务名称替换，按照配置来搞
        sers.setServiceTypeName(this.replaceTypeName(item,typeNameConfig, professionType));
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        return sers;
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price){
        if(price == null){
            return null;
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0.00";
        }
        String priceStr = price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        return priceStr;
    }

    /**
     * 替换serviceTypeName,如果配置了，用配置的内容来替换原来的名称
     * @param skuInfo
     * @return
     */
    private String replaceTypeName(DoctorServiceInfoClientDTO skuInfo,Map<String,ServiceTypeNameReplaceConfig> typeNameConfig, Integer professionType) {
        String key = skuInfo.getServiceTypeId()+"_"+skuInfo.getBusinessTypeId()+"_"+skuInfo.getSceneCode();
        if(MapUtils.isNotEmpty(typeNameConfig) && typeNameConfig.containsKey(key)){
            ServiceTypeNameReplaceConfig typeNameReplaceConfig = typeNameConfig.get(key);
            String serviceTypeName = typeNameReplaceConfig.getServiceTypeName();
            if(professionType != null && professionType != 1){
                //如果是非医，展示扩展名称
                serviceTypeName = typeNameReplaceConfig.getServiceTypeName2();
            }
            if (StringUtil.isBlank(serviceTypeName)){
                return typeNameReplaceConfig.getDefaultServiceTypeName();
            }
            Matcher matcher = pattern.matcher(serviceTypeName);
            //没有占位符的时候直接使用配置里的
            if(!matcher.find()){
                return serviceTypeName;
            }
            //找到所有的替换项，从返回类中提取
            try{
                while (matcher.find()) {
                    String skuParam = matcher.group();
                    String skuKey = skuParam.substring(1);
                    String methodName = "get" + skuKey.substring(0, 1).toUpperCase() + skuKey.substring(1);
                    Method method = skuInfo.getClass().getMethod(methodName, null);
                    Object insteadValue = method.invoke(skuInfo);
                    if(insteadValue == null){
                        return typeNameReplaceConfig.getDefaultServiceTypeName();
                    }
                    String replace = "\\(" + skuParam + "\\)";
                    if (insteadValue instanceof Integer) {
                        Integer value = (Integer) insteadValue;
                        serviceTypeName = serviceTypeName.replaceAll(replace, String.valueOf(value));
                    } else if (insteadValue instanceof String) {
                        String value = (String) insteadValue;
                        serviceTypeName = serviceTypeName.replaceAll(replace, value);
                    } else {
                        throw new RuntimeException("无法处理的描述处理类型");
                    }
                }
            }catch (Exception e){
                logger.error("处理服务描述转换出现错误，使用默认的描述，serviceTypeName={},e={},",serviceTypeName,e.getMessage(),e);
                return typeNameReplaceConfig.getDefaultServiceTypeName();
            }
        }
        return skuInfo.getServiceTypeName();
    }

    /**
     * 替换serviceTypeName,如果配置了，用配置的内容来替换原来的名称
     * @param skuInfo
     * @return
     */
    private String replaceTypeName(DoctorServiceInfoDTO skuInfo,Map<String,ServiceTypeNameReplaceConfig> typeNameConfig, Integer professionType) {
        String key = skuInfo.getServiceTypeId()+"_"+skuInfo.getBusinessTypeId()+"_"+skuInfo.getSceneCode();
        if(MapUtils.isNotEmpty(typeNameConfig) && typeNameConfig.containsKey(key)){
            ServiceTypeNameReplaceConfig typeNameReplaceConfig = typeNameConfig.get(key);
            String serviceTypeName = typeNameReplaceConfig.getServiceTypeName();
            if(professionType != null && professionType != 1){
                //如果是非医，展示扩展名称
                serviceTypeName = typeNameReplaceConfig.getServiceTypeName2();
            }

            if (StringUtil.isBlank(serviceTypeName)){
                return typeNameReplaceConfig.getDefaultServiceTypeName();
            }
            Matcher matcher = pattern.matcher(serviceTypeName);
            //没有占位符的时候直接使用配置里的
            if(!matcher.find()){
                return serviceTypeName;
            }
            //找到所有的替换项，从返回类中提取
            try{
                while (matcher.find()) {
                    String skuParam = matcher.group();
                    String skuKey = skuParam.substring(1);
                    String methodName = "get" + skuKey.substring(0, 1).toUpperCase() + skuKey.substring(1);
                    Method method = skuInfo.getClass().getMethod(methodName, null);
                    Object insteadValue = method.invoke(skuInfo);
                    String replace = "\\(" + skuParam + "\\)";
                    if(insteadValue == null){
                        return typeNameReplaceConfig.getDefaultServiceTypeName();
                    }
                    if (insteadValue instanceof Integer) {
                        Integer value = (Integer) insteadValue;
                        serviceTypeName = serviceTypeName.replaceAll(replace, String.valueOf(value));
                    } else if (insteadValue instanceof String) {
                        String value = (String) insteadValue;
                        serviceTypeName = serviceTypeName.replaceAll(replace, value);
                    } else {
                        throw new RuntimeException("无法处理的描述处理类型");
                    }
                }
            }catch (Exception e){
                logger.error("处理服务描述转换出现错误，使用默认的描述，serviceTypeName={},e={},",serviceTypeName,e.getMessage(),e);
                return typeNameReplaceConfig.getDefaultServiceTypeName();
            }
        }
        return skuInfo.getServiceTypeName();
    }

    /**
     * 补充服务描述信息，由duccp配置和item中的Integer属性和String属性来定
     * @param skuInfo
     * @return
     */
    private String getDescription(Long doctorId,DoctorServiceInfoDTO skuInfo,Map<String,ServiceDescriptionConfig> descConfig,
                                  Map<String, ActivitySkuDTO> activityMap,String userPin) {
        //拼装key
        String key = skuInfo.getServiceTypeId()+"_"+skuInfo.getBusinessTypeId()+"_"+skuInfo.getSceneCode();

        if(activityMap.containsKey(doctorId+"-"+skuInfo.getSkuId())){
            ActivitySkuDTO activitySkuDTO = activityMap.get(doctorId+"-"+skuInfo.getSkuId());
            if(ActivityTypeAndTagTypeRefEnum.VOLUNTEER_DIAG_ACTIVITY.getActivityType().equals(activitySkuDTO.getActivityType())
                    && "1_0_basic".equals(key) && activitySkuDTO.getRemainingNum()!=null && activitySkuDTO.getRemainingNum() > 0){
                String monthLimitKey = userPin+"-"+doctorId+ FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
                String dayLimitKey = userPin+FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
                String monthLimit = jimRedisService.get(monthLimitKey);
                String dayLimit = jimRedisService.get(dayLimitKey);
                logger.info("DoctorBaseInfoServiceImpl-->getDescription,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}",
                        monthLimitKey, dayLimitKey,monthLimit, dayLimit);
                if((StringUtil.isNotBlank(monthLimit) && Long.parseLong(monthLimit) <= 0) ||
                        (StringUtil.isNotBlank(dayLimit) && Long.parseLong(dayLimit) <= 0)){
                    return "";
                }
                return descConfig.get("1_0_sessionRound_ab").getDefaultDesc();
            }
        }

        if(MapUtils.isNotEmpty(descConfig) && descConfig.containsKey(key)){
            ServiceDescriptionConfig descriptionConfig = descConfig.get(key);
            String description = descriptionConfig.getDescription();
            if (StringUtil.isBlank(description)){
                return descriptionConfig.getDefaultDesc();
            }
            Matcher matcher = pattern.matcher(description);
            //找到所有的替换项，从返回类中提取
            try{
                while (matcher.find()) {
                    String skuParam = matcher.group();
                    String skuKey = skuParam.substring(1);
                    String methodName = "get" + skuKey.substring(0, 1).toUpperCase() + skuKey.substring(1);
                    Method method = skuInfo.getClass().getMethod(methodName, null);
                    Object insteadValue = method.invoke(skuInfo);
                    String replace = "\\(" + skuParam + "\\)";
                    if (insteadValue instanceof Integer) {
                        Integer value = (Integer) insteadValue;
                        description = description.replaceAll(replace, String.valueOf(value));
                    } else if (insteadValue instanceof String) {
                        String value = (String) insteadValue;
                        description = description.replaceAll(replace, value);
                    } else {
                        throw new RuntimeException("无法处理的描述处理类型");
                    }
                }
            }catch (Exception e){
                logger.warn("处理服务描述转换出现错误，使用默认的描述，description={},e={},",description,e.getMessage(),e);
                return descriptionConfig.getDefaultDesc();
            }
            return description;
        }
        return "";
    }

    private DoctorDetailDTO builderDoctorDetailDTO(DoctorInfoDetailClientDTO dto, List<DoctorServiceInfoDTO> serviceInfoList) {
        DoctorServiceInfoDTO firstDto = new DoctorServiceInfoDTO();
        if (serviceInfoList != null && serviceInfoList.size() > 0) {
            firstDto = serviceInfoList.get(0);
        }

        DoctorDetailDTO doctor = new DoctorDetailDTO();
        doctor.setDoctorId(dto.getDoctorId());
        doctor.setDescription(dto.getDoctorIntro());
        //doctor.setFrom(dto.getHospitalGradeName());
        doctor.setHospitalName(dto.getHospitalName());
        doctor.setImageUrl(dto.getDoctorHeadPic());
        //doctor.setIsFanzhenfeiStr(isFanzhenfeiStr);
        doctor.setName(dto.getDoctorName());
        doctor.setPefer(dto.getDoctorGoodAt());
        doctor.setPrice(firstDto.getJdPrice() != null ? firstDto.getJdPrice().toString() : null);
        doctor.setSectionName(dto.getDepartmentName());
        if(dto.getFamous()==null){
            doctor.setStar(false);
        }else {
            doctor.setStar(dto.getFamous());
        }
        doctor.setTeacherId(dto.getDoctorId());
        doctor.setTeacherTitle(dto.getDoctorTitleName());
        doctor.setTeamId(dto.getHospitalId());
        doctor.setSecondDepartId(dto.getSecondDepartId());
        doctor.setSecondDepartName(dto.getSecondDepartName());

        //补全北京cf文档的字段
        doctor.setDoctorSex(dto.getDoctorSex());
        doctor.setDoctorHeadPic(dto.getDoctorHeadPic());
        doctor.setDoctorTitleId(dto.getDoctorTitleId());
        doctor.setHospitalId(dto.getHospitalId());
        doctor.setHospitalGradeId(dto.getHospitalGradeId());
        doctor.setHospitalGradeName(dto.getHospitalGradeName());
        doctor.setDepartmentId(dto.getDepartmentId());
        if(dto.getFamous()==null) {
            doctor.setFamous(false);
        }else {
            doctor.setFamous(dto.getFamous());
        }
        if(dto.getFastRx()==null) {
            doctor.setFastRx(false);
        }else {
            doctor.setFastRx(dto.getFastRx());
        }
        /** 虚拟医生标记 */
        doctor.setFictitiousFlag(dto.getFictitiousFlag());
        /** 协会**/
        doctor.setPartnerCode(dto.getPartnerCode());
        doctor.setPartnerName(dto.getPartnerName());
        doctor.setPartnerIcon(dto.getPartnerLogo());
        /** 是否是风控医生 1：是 0：否 */
        //doctor.setRiskDoctor(dto.getRiskDoctor());
        doctor.setJobType(dto.getJobType());
        doctor.setTenantId(dto.getTenantId());
        if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList()) && dto.getProfessionInfoList().get(0) != null) {
            doctor.setProfessionType(dto.getProfessionInfoList().get(0).getProfessionType());
        }
        doctor.setDoctorPin(dto.getDoctorPin());
        doctor.setStatus(dto.getStatus());
        return doctor;
    }
    private DoctorDetailDTO getDoctorDetailDTO(DoctorInfoDetailDTO dto, List<DoctorServiceInfoDTO> serviceInfoList) {
        DoctorServiceInfoDTO firstDto = new DoctorServiceInfoDTO();
        if (serviceInfoList != null && serviceInfoList.size() > 0) {
            firstDto = serviceInfoList.get(0);
        }

        DoctorDetailDTO doctor = new DoctorDetailDTO();
        doctor.setDoctorId(dto.getDoctorId());
        doctor.setDescription(dto.getDoctorIntro());
        //doctor.setFrom(dto.getHospitalGradeName());
        doctor.setHospitalName(dto.getHospitalName());
        doctor.setImageUrl(dto.getDoctorHeadPic());
        //doctor.setIsFanzhenfeiStr(isFanzhenfeiStr);
        doctor.setName(dto.getDoctorName());
        doctor.setPefer(dto.getDoctorGoodAt());
        doctor.setPrice(firstDto.getJdPrice() != null ? firstDto.getJdPrice().toString() : null);
        doctor.setSectionName(dto.getDepartmentName());
        if(dto.getFamous()==null){
            doctor.setStar(false);
        }else {
            doctor.setStar(dto.getFamous());
        }
        doctor.setTeacherId(dto.getDoctorId());
        doctor.setTeacherTitle(dto.getDoctorTitleName());
        doctor.setTeamId(dto.getHospitalId());
        doctor.setSecondDepartId(dto.getSecondDepartId());
        doctor.setSecondDepartName(dto.getSecondDepartName());

        //补全北京cf文档的字段
        doctor.setDoctorSex(dto.getDoctorSex());
        doctor.setDoctorHeadPic(dto.getDoctorHeadPic());
        doctor.setDoctorTitleId(dto.getDoctorTitleId());
        doctor.setHospitalId(dto.getHospitalId());
        doctor.setHospitalGradeId(dto.getHospitalGradeId());
        doctor.setHospitalGradeName(dto.getHospitalGradeName());
        doctor.setDepartmentId(dto.getDepartmentId());
        if(dto.getFamous()==null) {
            doctor.setFamous(false);
        }else {
            doctor.setFamous(dto.getFamous());
        }
        if(dto.getFastRx()==null) {
            doctor.setFastRx(false);
        }else {
            doctor.setFastRx(dto.getFastRx());
        }
        /** 虚拟医生标记 */
        doctor.setFictitiousFlag(dto.getFictitiousFlag());
        /** 协会**/
        doctor.setPartnerCode(dto.getPartnerCode());
        doctor.setPartnerName(dto.getPartnerName());
        doctor.setPartnerIcon(dto.getPartnerLogo());
        /** 是否是风控医生 1：是 0：否 */
        doctor.setRiskDoctor(dto.getRiskDoctor());
        doctor.setJobType(dto.getJobType());
        doctor.setTenantId(dto.getTenantId());
        Integer professionType = null;
        if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList()) && dto.getProfessionInfoList().get(0) != null) {
            professionType = dto.getProfessionInfoList().get(0).getProfessionType();
        }
        doctor.setProfessionType(professionType);
        return doctor;
    }

    /**
     * 构建慢病服务展示信息
     *
     * @param dto
     * @param doctorServiceItems
     */
    private void buildDoctorSlowDiseaseItem(DoctorSlowDiseaseDetailDTO dto, List<DoctorServiceItemDTO> doctorServiceItems) {
        List<DoctorSlowDiseaseItemDTO> slowDiseaseItemList = new ArrayList<>();
        List<DoctorSlowDiseaseItemDTO> slowDiseaseSkuItemList = new ArrayList<>();
        for (DoctorServiceItemDTO doctorServiceItem : doctorServiceItems) {
            // 处理慢病服务名，去掉’+‘
            String doctorServiceName = doctorServiceItem.getDoctorServiceItemName().replaceAll("\\+", "");

            int skuRecommendLen = 0;
            if (CollectionUtil.isNotEmpty(doctorServiceItem.getItemSkuList())) {
                Integer servicePeriod = doctorServiceItem.getDoctorServiceItemPeriod();
                // 超值推荐按照sku长度设定，且只设置一个
                boolean haveRecommendSku = false;
                for (DoctorServiceItemSkuDTO itemSkuDTO : doctorServiceItem.getItemSkuList()) {
                    String[] skuItems = itemSkuDTO.getSkuDesc().split("\\+");
                    if (skuRecommendLen < skuItems.length) {
                        skuRecommendLen = skuItems.length;
                    }
                }

                for (DoctorServiceItemSkuDTO itemSkuDTO : doctorServiceItem.getItemSkuList()) {
                    DoctorSlowDiseaseItemDTO itemDTO = new DoctorSlowDiseaseItemDTO();
                    itemDTO.setDoctorServiceId(itemSkuDTO.getDoctorServiceId());
                    itemDTO.setDoctorServiceItemSkuId(String.valueOf(itemSkuDTO.getSkuId()));
                    itemDTO.setDoctorServiceItemPrice(itemSkuDTO.getSkuPrice());
                    itemDTO.setDoctorServiceItemPeriod(servicePeriod);
                    itemDTO.setSkuType(itemSkuDTO.getBizCode());
                    itemDTO.setSkuDesc(doctorServiceItem.getDoctorServiceItemName());
                    itemDTO.setDoctorServiceItemName(doctorServiceName);
                    itemDTO.setRecommend(false);
                    String[] skuItems = itemSkuDTO.getSkuDesc().split("\\+");
                    if (skuRecommendLen == skuItems.length && !haveRecommendSku) {
                        haveRecommendSku = true;
                        itemDTO.setRecommend(haveRecommendSku);
                    }

                    if (skuItems.length > 1) {
                        itemDTO.setMedicalHardwares(Arrays.asList(Arrays.copyOfRange(skuItems, 1, skuItems.length)));
                    }
                    slowDiseaseSkuItemList.add(itemDTO);
                }
            }

            // 慢病基础服务
            DoctorSlowDiseaseItemDTO slowDiseaseDTO = new DoctorSlowDiseaseItemDTO();
            slowDiseaseDTO.setDoctorServiceId(doctorServiceItem.getDoctorServiceId());
            slowDiseaseDTO.setDoctorServiceItemPeriod(doctorServiceItem.getDoctorServiceItemPeriod());
            slowDiseaseDTO.setDoctorServiceItemPrice(doctorServiceItem.getDoctorServiceItemPrice());
            slowDiseaseDTO.setDoctorServiceItemSkuId(String.valueOf(doctorServiceItem.getDoctorServiceItemSkuId()));
            slowDiseaseDTO.setDoctorServiceItemName(doctorServiceName);
            slowDiseaseDTO.setSkuDesc(doctorServiceItem.getDoctorServiceItemName());
            slowDiseaseDTO.setRecommend(skuRecommendLen == 0);
            slowDiseaseItemList.add(slowDiseaseDTO);
            slowDiseaseItemList.addAll(slowDiseaseSkuItemList);
        }
        dto.setDoctorSlowDiseaseItems(slowDiseaseItemList);
    }

    /**
     * 领取优惠券
     *
     * @param request
     * @return
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl.receiveCoupon",mState = {JProEnum.TP, JProEnum.FunctionError},ignoreCodes = {"203001"})
    public Boolean receiveCoupon(ReceiveCouponRequest request) {
        setDefaultValue(request);
        logger.info("DoctorBaseInfoServiceImpl-->receiveCoupon, request={}", JsonUtil.toJSONString(request));
        com.jd.medicine.b2c.base.export.domain.JsfResult<Boolean> response = nethpCouponExport.receiveCoupon(request);
        logger.info("DoctorBaseInfoServiceImpl-->receiveCoupon, response={}", JsonUtil.toJSONString(response));
        if (response != null && response.isSuccess()) {
            return response.getData();
        }
        throw new BusinessException(RpcResultErrorCode.buildErrorResult(response));
    }

    /**
     * set coupon param value
     *
     * @param param
     */
    private void setDefaultValue(ReceiveCouponRequest param) {
        param.setShshshfp("-1");
        param.setShshshfpa("-1");
        param.setShshshfpb("-1");
        param.setJda("-1");
        param.setUserArea("-1");
    }


    /**
     * 列表数据，设置医生义诊活动信息
     */
    private void setDoctorActivityInfo(DoctorSearchItemDTO doctorSearchItemDTO, DoctorServiceInfoForSearchDTO doctorServiceInfo, Map<String, ActivitySkuDTO> activityMap) {
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorActivityInfo, doctorId={}, skuId={}", doctorSearchItemDTO.getDoctorId(), doctorServiceInfo.getSkuId());
        //从map中获取医生SKU对应的活动信息
        ActivitySkuDTO activitySku = activityMap.get(doctorSearchItemDTO.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorActivityInfo, activitySku={}", JsonUtil.toJSONString(activitySku));
        if (activitySku != null) {
            doctorSearchItemDTO.setVolunteerDiag(true);
            doctorSearchItemDTO.setActivityRemainingNum(activitySku.getRemainingNum());
            //电话义诊服务
            if (BusinessTypeEnum.COMMON.getType().equals(doctorServiceInfo.getBusinessType())
                    && ServiceTypeEnum.PHONE.getId().equals(doctorServiceInfo.getServiceTypeId())) {
                doctorServiceInfo.setServiceTypeName("电话义诊");
            }
            //图文义诊服务（存在时，活动剩余名额以该服务为准）
            if (BusinessTypeEnum.COMMON.getType().equals(doctorServiceInfo.getBusinessType())
                    && ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceInfo.getServiceTypeId())) {
                doctorServiceInfo.setServiceTypeName("图文义诊");
            }
            //如果活动剩余名额大于0，设置该服务实时价格为活动价,否则设置为京东价
            if (activitySku.getRemainingNum() > 0) {
                doctorServiceInfo.setCurrentPrice(activitySku.getActivityPrice());
            } else {
                doctorServiceInfo.setCurrentPrice(doctorServiceInfo.getJdPrice());
            }
        }

    }

    /**
     * 医生详情，设置医生义诊活动信息
     */
    private void setDoctorDetailActivityInfo(Long doctorId, Services service, Map<String, ActivitySkuDTO> activityMap, String userPin) {
        //从map中获取医生SKU对应的活动信息
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, doctorId={}, skuId={}", doctorId, service.getSkuId());
        ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + service.getSkuId());
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, activitySku={}", JsonUtil.toJSONString(activitySku));
        if (activitySku != null) {
            ActivityListUtil.LimitExplain limit = activityListUtil.checkLimit(userPin, doctorId);
            logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, limit={}", limit);
            if(!Objects.equals(ActivityListUtil.LimitExplain.ALL_HAVE.getKey(),limit.getKey())){
                // 若是没有次数可用，就直接返回，不必设置任何值
                return;
            }
            //设置医生服务活动信息
            service.setActivityId(activitySku.getActivityId());
            service.setActivityStartTime(activitySku.getActivityStartTime());
            service.setActivityEndTime(activitySku.getActivityEndTime());
            service.setActivityScope(activitySku.getDoctorActivityScope());
            // 如果活动名额大于0并且义诊活动价格小于医生服务价格则替换currentPrice为义诊活动价格，否则替换为jdPrice 【义诊优化需求，义诊价格可能高于服务价格】
            if (activitySku.getRemainingNum() > 0 && Objects.nonNull(activitySku.getActivityPrice()) && activitySku.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0) {
                service.setCurrentPrice(activitySku.getActivityPrice().toString());
            } else {
                service.setCurrentPrice(service.getJdPrice());
            }
            // 如果义诊活动价格小于服务价格才显示义诊角标 【义诊优化需求，义诊价格可能高于服务价格】
            if (Objects.nonNull(activitySku.getActivityPrice()) && activitySku.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0) {
                service.setActivityType(activitySku.getActivityType());
                service.setActivityRemainingNum(activitySku.getRemainingNum());
            }

        }

    }

    /**
     * 设置医生活动剩余名额
     *
     * @param doctorSearchItemDTO
     * @param doctorServiceInfoList
     * @param activityMap
     */
    private void setDoctorActivityRemainingNum(DoctorSearchItemDTO doctorSearchItemDTO, List<DoctorServiceInfoForSearchDTO> doctorServiceInfoList, Map<String, ActivitySkuDTO> activityMap) {
        Integer remainingNum = 0;
        try {
            //取和
            for (DoctorServiceInfoForSearchDTO doctorServiceInfo : doctorServiceInfoList) {
                //从map中获取医生SKU对应的活动信息
                ActivitySkuDTO activitySku = activityMap.get(doctorSearchItemDTO.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
                if (activitySku != null) {
                    remainingNum += activitySku.getRemainingNum();
                }
            }
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setDoctorActivityRemainingNum, error:", e);
        }

        doctorSearchItemDTO.setActivityRemainingNum(remainingNum);
    }

    /**
     * 设置医生近30分钟活跃记录（被下单、接诊）
     *
     * @param doctor
     * @param param
     */
    private void setActivityRecord(DoctorDetailDTO doctor, DoctorDetailParam param) {
        try {
            List<String> activityRecords = new ArrayList<>();
            DiagESQueryExportParam queryParam = new DiagESQueryExportParam();
            Date now = new Date();
            //根据当前时间获取30分钟之前时间值
            Date queryTime = new Date(now.getTime() - 1800000);
            queryParam.setDoctorId(param.getDoctorId());
            queryParam.setMinActivityTime(queryTime);
            queryParam.setUserPin(param.getPin());
            Pagination<NethpDiagVO> pageNethpDiagVO = doctorInfoService.queryDiagInfoList(queryParam);
            logger.info("DoctorBaseInfoServiceImpl-->setActivityRecord, pageNethpDiagVO:{}", JsonUtil.toJSONString(pageNethpDiagVO));
            if (pageNethpDiagVO.getData() != null) {
                List<NethpDiagVO> nethpDiags = pageNethpDiagVO.getData();
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                for (NethpDiagVO nethpDiag : nethpDiags) {
                    try {
                        //下单时间为空，跳出循环
                        if (StringUtils.isBlank(nethpDiag.getOrderTime())) {
                            continue;
                        }

                        logger.info("DoctorBaseInfoServiceImpl-->setActivityRecord, nethpDiag:{}", JsonUtil.toJSONString(nethpDiag));
                        Date activityTime = simpleDateFormat.parse(nethpDiag.getOrderTime());
                        String activity = "";
                        if (StringUtils.isNotBlank(nethpDiag.getDiagnoseStartTime())) {
                            activityTime = simpleDateFormat.parse(nethpDiag.getDiagnoseStartTime());
                        }
                        Long timeDiff = ((now.getTime() - activityTime.getTime()) / 1000);
                        String maskPatientName = MaskUtil.maskFirstName(nethpDiag.getPatientName());
                        //如果距当前时间小于一分钟，提示为S，否则为分钟
                        if (timeDiff < 60) {
                            activity = String.format("%s%s%s咨询过", timeDiff.toString(), "秒前", maskPatientName);
                        } else {
                            timeDiff = timeDiff / 60;
                            activity = String.format("%s%s%s咨询过", timeDiff.toString(), "分钟前", maskPatientName);
                        }
                        activityRecords.add(activity);
                    } catch (ParseException e) {
                        logger.error("DoctorBaseInfoServiceImpl-->setActivityRecord, e:{}", e);
                    }
                }
            }

            doctor.setActivityRecords(activityRecords);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setActivityRecord, error", e);
        }
    }


    /**
     * 公私域医生详情-设置名医天团相关信息（标签、标签跳转、直播背景）
     */
    private void setFamousDoctorInfo(DoctorInfoDetailClientDTO dto, DoctorDetailDTO doctor) {
        try {
            if (dto.getDoctorTagDTOMap() != null && CollectionUtils.isNotEmpty(dto.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING))) {
                //获取医生营销标签集合
                List<DoctorTagClientDTO> baseDoctorTags = dto.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING);
                //获取标签相关ducc配置
                Map<String, String> duccConfigMap = getFamousDoctorDucc();

                //获取营销标签展示配置
                String doctorTagsMarketingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_TAG_MARKETING_CONFIG, "{}");
                JSONObject doctorTagConfigJson = JSONObject.parseObject(doctorTagsMarketingConfig);
                //获取名医天团、专科带头人标签默认跳转url配置
                String defaultUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMOUS_DOCTOR_TEAM_DEFAULT_URL, "{}");
                Map<String, String> defaultUrlMap = JSONObject.parseObject(defaultUrl, HashMap.class);

                List<DoctorTagDTO> doctorTags = new ArrayList<>();
                //遍历处理营销标签
                for (DoctorTagClientDTO baseDoctorTag : baseDoctorTags) {
                    //根据标签id获取标签属性配置，未获取到则不做后续处理
                    JSONObject doctorTagJson = doctorTagConfigJson.getJSONObject(baseDoctorTag.getDictionaryId().toString());
                    if (doctorTagJson == null) {
                        continue;
                    }

                    //构建标签基础信息
                    DoctorTagDTO doctorTag = new DoctorTagDTO(baseDoctorTag.getDictionaryId().toString(), doctorTagJson.getInteger("tagType"),
                            doctorTagJson.getString("tagContent"), 0, true);
                    if (DoctorTagTypeEnum.FAMOUS_DOCTOR_TEAM.getTagId().equals(baseDoctorTag.getDictionaryId()) ||
                            DoctorTagTypeEnum.SPECIALIZED_CENTER_TEAM_LEADER.getTagId().equals(baseDoctorTag.getDictionaryId())) {
                        String url = duccConfigMap.get(dto.getDoctorId().toString() + baseDoctorTag.getDictionaryId().toString());
                        //设置默认值
                        doctorTag.setTagUrl(defaultUrlMap.get(baseDoctorTag.getDictionaryId().toString()));
                        //如果配置不为空，则使用配置的值
                        if (StringUtils.isNotBlank(url)) {
                            doctorTag.setTagUrl(url);
                        }
                    }
                    if (DoctorTagTypeEnum.LIVE.getTagId().equals(baseDoctorTag.getDictionaryId())) {
                        doctorTag.setTagUrl(duccConfigMap.get(dto.getDoctorId().toString() + baseDoctorTag.getDictionaryId().toString()));
                        //直播标签特殊处理，设置背景图及展示视频
                        DoctorTagDTO doctorTagLiveBackground = new DoctorTagDTO(baseDoctorTag.getDictionaryId().toString(), FrontConstant.DOCTOR_TAG_LEVEL_7,
                                "", 0, true);
                        doctorTagLiveBackground.setTagBackgroundUrl(duccConfigMap.get(dto.getDoctorId().toString() + "liveBackground"));
                        doctorTagLiveBackground.setTagUrl(duccConfigMap.get(dto.getDoctorId().toString() + "liveVideo"));
                        doctorTags.add(doctorTagLiveBackground);
                    }

                    doctorTags.add(doctorTag);
                }
                doctor.setDoctorTagList(doctorTags);
            }
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setFamousDoctorInfo, error:", e);
        }

    }

    /**
     * 获取名医天团相关标签DUCC配置
     *
     * @return
     */
    private Map<String, String> getFamousDoctorDucc() {
        Map<String, String> duccConfig = new HashMap<>();
        //获取标签url及直播背景url配置
        String famousDoctorUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMOUS_DOCTOR_TEAM_URL, "{}");
        String specializedCenterUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SPECIALIZED_CENTER_TEAM_LEADER_URL, "{}");
        String liveRoomUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIVE_TOOM_URL, "{}");
        String liveBackgroundUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVE_BACKGROUND_URL, "{}");
        String liveVideoUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVE_VIDEO_URL, "{}");
        Map<String, String> famousDoctorUrlMap = JSONObject.parseObject(famousDoctorUrl, HashMap.class);
        Map<String, String> specializedCenterUrlMap = JSONObject.parseObject(specializedCenterUrl, HashMap.class);
        Map<String, String> liveRoomUrlMap = JSONObject.parseObject(liveRoomUrl, HashMap.class);
        Map<String, String> liveBackgroundUrlMap = JSONObject.parseObject(liveBackgroundUrl, HashMap.class);
        Map<String, String> liveVideoUrlMap = JSONObject.parseObject(liveVideoUrl, HashMap.class);
        for (Map.Entry<String, String> entry : famousDoctorUrlMap.entrySet()) {
            duccConfig.put(entry.getKey() + DoctorTagTypeEnum.FAMOUS_DOCTOR_TEAM.getTagId(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : specializedCenterUrlMap.entrySet()) {
            duccConfig.put(entry.getKey() + DoctorTagTypeEnum.SPECIALIZED_CENTER_TEAM_LEADER.getTagId(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : liveRoomUrlMap.entrySet()) {
            duccConfig.put(entry.getKey() + DoctorTagTypeEnum.LIVE.getTagId(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : liveBackgroundUrlMap.entrySet()) {
            duccConfig.put(entry.getKey() + "liveBackground", entry.getValue());
        }
        for (Map.Entry<String, String> entry : liveVideoUrlMap.entrySet()) {
            duccConfig.put(entry.getKey() + "liveVideo", entry.getValue());
        }
        return duccConfig;
    }

    /**
     * 设置医生活动相关标签
     *
     * @param doctor
     * @param activityMap
     */
    private void setActivityTag(DoctorDetailDTO doctor, Map<String, ActivitySkuDTO> activityMap) {
        try {
            if (activityMap.isEmpty()) {
                return;
            }
            List<DoctorTagDTO> doctorTags = doctor.getDoctorTagList();
            if (CollectionUtils.isEmpty(doctorTags)) {
                doctorTags = new ArrayList<>();
            }
            //获取ducc配置
            String doctorTagDefaultUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_TAG_DEFAULT_URL, "{}");
            JSONObject doctorTagDefaultUrlJson = JSONObject.parseObject(doctorTagDefaultUrl);
            //遍历获取所参加的活动类型
            Map<Integer, Integer> activityTypeMap = new HashMap<>();
            for (Map.Entry<String, ActivitySkuDTO> entry : activityMap.entrySet()) {
                activityTypeMap.put(entry.getValue().getActivityType(), entry.getValue().getActivityType());
            }
            logger.info("DoctorBaseInfoServiceImpl-->setActivityTag, activityTypeMap: {}", JsonUtil.toJSONString(activityTypeMap));
            //遍历枚举，如果该医生参加的活动类型包含在枚举配置中，则设置对应标签信息
            for (ActivityTypeAndTagTypeRefEnum activityTypeAndTagTypeRefEnum : ActivityTypeAndTagTypeRefEnum.values()) {
                if (!activityTypeMap.containsKey(activityTypeAndTagTypeRefEnum.getActivityType())) {
                    continue;
                }
                if (StringUtil.hasBlank(doctorTagDefaultUrlJson.getString(activityTypeAndTagTypeRefEnum.getTagUrlKey()))) {
                    continue;
                }
                //构造标签对象
                DoctorTagDTO doctorTag = new DoctorTagDTO();
                doctorTag.setTagContent(activityTypeAndTagTypeRefEnum.getTagContent());
                doctorTag.setTagType(activityTypeAndTagTypeRefEnum.getTagType());
                doctorTag.setTagUrl(doctorTagDefaultUrlJson.getString(activityTypeAndTagTypeRefEnum.getTagUrlKey()));
                doctorTag.setTagBackgroundUrl(doctorTagDefaultUrlJson.getString(activityTypeAndTagTypeRefEnum.getTagBackgroundUrlKey()));
                doctorTags.add(doctorTag);
            }
            doctor.setDoctorTagList(doctorTags);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setActivityTag, error", e.getMessage());
        }

    }

    /**
     * 设置医生“第一执业地点”
     * @param doctor 医生信息
     */
    private void setOriginalPracticePlace(DoctorDetailDTO doctor) {
        //医生“第一执业地点”展示开关
        boolean practicePlaceSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_ORIGINAL_PRACTICE_PLACE_SWITCH, true);
        if (!practicePlaceSwitch) {
            return;
        }
        //获取ducc配置“医生第一执业地点”信息，配置为key-value形式
        String practicePlace = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_ORIGINAL_PRACTICE_PLACE_CONFIG, "{}");
        try {
            Map<String, String> practicePlaceMap = JSONObject.parseObject(practicePlace, HashMap.class);
            //以医生id为key，判断map中是否存在数据，存在即设置值
            if (practicePlaceMap.containsKey(doctor.getDoctorId().toString())) {
                doctor.setOriginalPracticePlace(practicePlaceMap.get(doctor.getDoctorId().toString()));
            }
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setOriginalPracticePlace, error:{}", e.getMessage());
        }
    }

    /**
     * 设置最低价格医生服务包信息到服务集合
     * @param doctor 医生信息
     * @param jsonObject 参数
     */
    private void setMinPriceServicePackageToService(DoctorDetailDTO doctor, JSONObject jsonObject) {
        //获取服务包露出开关配置
        boolean queryDoctorServicePackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_DOCTOR_SERVICE_PACKAGE_SWITCH, true);
        if (!queryDoctorServicePackageSwitch) {
            logger.info("DoctorBaseInfoServiceImpl-->setMinPriceServicePackageToService, queryDoctorServicePackageSwitch is false");
            return;
        }
        if (jsonObject == null) {
            logger.info("DoctorBaseInfoServiceImpl-->setMinPriceServicePackageToService, jsonObject is null");
            return;
        }
        if (StringUtils.isBlank(jsonObject.getString("channelName"))) {
            logger.info("DoctorBaseInfoServiceImpl-->setMinPriceServicePackageToService, channelName is null");
            return;
        }
        try {
            //医生服务集合
            List<Services> sersList = new ArrayList<>();
            //获取医生服务集合
            if (CollectionUtils.isNotEmpty(doctor.getServiceList())) {
                sersList = doctor.getServiceList();
            }
            //查询医生服务包集合
            List<ServicePackageClientDTO> servicePackageClientDTOS = queryServicePackageListByDocIdAndChannel(doctor.getDoctorId(), jsonObject.getString("channelName"));
            if (CollectionUtils.isEmpty(servicePackageClientDTOS)) {
                logger.info("DoctorBaseInfoServiceImpl-->setMinPriceServicePackageToService, servicePackageClientDTOS is empty");
                return;
            }
            //获取最低价格服务包，用于医生主页展示
            ServicePackageClientDTO servicePackage = servicePackageClientDTOS.stream().min(Comparator.comparing(ServicePackageClientDTO::getServicePackagePrice)).get();
            sersList.add(covertServicePackageToService(servicePackage));
            doctor.setServiceList(sersList);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->setMinPriceServicePackageToService, doctotId:{}, channelName:{}, error:{}", doctor.getDoctorId(), jsonObject.getString("channelName"), e.getMessage());
        }
    }

    /**
     * 服务包对象转换为服务对象
     * @param servicePackage 服务包信息
     * @return 服务信息
     */
    private Services covertServicePackageToService(ServicePackageClientDTO servicePackage) {
        if (servicePackage == null) {
            return null;
        }
        Services services = new Services();
        if (servicePackage.getServicePackagePrice() != null) {
            services.setJdPrice(servicePackage.getServicePackagePrice().toString());
            services.setCurrentPrice(servicePackage.getServicePackagePrice().toString());
        }
        services.setServiceName(servicePackage.getServicePackageName());
        services.setSkuId(servicePackage.getServicePackageSku());
        services.setDoctorServiceType(DoctorServiceTypeEnum.HEALTH_MANAGE_PACKAGE.getType());
        return services;
    }
    private com.jd.medicine.inventory.export.param.ClientInfo buildClientInfo() {
        com.jd.medicine.inventory.export.param.ClientInfo clientInfo = new com.jd.medicine.inventory.export.param.ClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        return clientInfo;
    }

    /**
     * 组装义诊相关的参数
     * @param doctorIds
     * @param activityType
     * @param clientInfo
     * @return
     */
    private DoctorActivityInfoParam buildDoctorActivityInfoParam(List<Long> doctorIds, List<Integer> activityType, com.jd.medicine.inventory.export.param.ClientInfo clientInfo) {
        DoctorActivityInfoParam doctorActivityInfoParam = new DoctorActivityInfoParam();
        doctorActivityInfoParam.setDoctorIds(doctorIds);
        doctorActivityInfoParam.setActivityType(activityType);
        doctorActivityInfoParam.setClientInfo(clientInfo);
        return doctorActivityInfoParam;
    }

    /**
     * 是否超过义诊上限
     * @param userPin
     * @param doctorId
     * @return  true：超过  false：没有超过
     */
    private Boolean isOverLimit(String userPin,Long doctorId) {
        // 先查看缓存是否有
        String monthLimitKey = userPin + "-" + doctorId + FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
        String dayLimitKey = userPin + FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
        String monthLimit = jimRedisService.get(monthLimitKey);
        String dayLimit = jimRedisService.get(dayLimitKey);
        logger.info("queryDoctorPhoneDiagServiceList-->通过redis缓存中的值确认患者是否义诊过,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}", monthLimitKey, dayLimitKey, monthLimit, dayLimit);
        // 患者没有义诊过 或者 没有超过义诊上限
        if (StringUtil.isEmpty(dayLimit) || (!StringUtil.isEmpty(dayLimit) && Integer.parseInt(dayLimit) > 0)) {
            // 是否超过医生义诊上限
            if (StringUtil.isEmpty(monthLimit) || (!StringUtil.isEmpty(monthLimit) && Integer.parseInt(monthLimit) > 0)) {
                return  false;
            }
        }
        return  true;
    }

    /**
     * 义诊处理
     * @param doctorPhoneDiagDTO
     * @param doctorId
     */
    private void volunteerDeal(DoctorPhoneDiagDTO doctorPhoneDiagDTO,Long doctorId){
        List<Integer> activityTypes = new ArrayList<>();
        activityTypes.add(ActivityTypeEnum.VOLUNTEER_DIAG.getId());
        com.jd.medicine.inventory.export.param.ClientInfo clientInfo = buildClientInfo();
        DoctorActivityInfoParam doctorActivityInfoParam = buildDoctorActivityInfoParam(Lists.newArrayList(doctorId), activityTypes, clientInfo);
        List<ActivitySkuInfoDTO> activitySkuInfos = deductionInfoRpc.getDoctorActivityInfoList(doctorActivityInfoParam);
        logger.info("volunteerDeal-->如果是义诊对电话问诊服务的处理, activitySkuInfos={}", JsonUtil.toJSONString(activitySkuInfos));
        //得到医生 义诊信息
        if (CollectionUtil.isNotEmpty(activitySkuInfos)) {
            for (ActivitySkuInfoDTO activitySkuInfo : activitySkuInfos) {
                List<DoctorSkuInfoDTO> doctorSkuLists = activitySkuInfo.getDoctorSkuLists();
                if (CollectionUtil.isEmpty(doctorSkuLists)) {
                    continue;
                }
                for (DoctorSkuInfoDTO doctorSkuInfoDTO : doctorSkuLists) {
                    long nowTime = System.currentTimeMillis();
                        if (doctorSkuInfoDTO != null && doctorSkuInfoDTO.getDeadTime() != null
                                && doctorSkuInfoDTO.getEffectiveTime() != null && doctorSkuInfoDTO.getSkuId()!=null){
                            if (doctorSkuInfoDTO.getSkuId().equals(doctorPhoneDiagDTO.getSkuId()) &&
                                    nowTime > doctorSkuInfoDTO.getEffectiveTime() &&
                                    nowTime < doctorSkuInfoDTO.getDeadTime() &&
                                    doctorSkuInfoDTO.getRemainingNum() > 0) { //本月义诊次数没有超过上限
                                doctorPhoneDiagDTO.setPayPrice(doctorSkuInfoDTO.getActivityPrice());
                                doctorPhoneDiagDTO.setBusinessScene(66);  //普通电话问诊场景是68   义诊的场景是66  所以这里需要配置为66
                                doctorPhoneDiagDTO.setActivityId(doctorSkuInfoDTO.getActivityId());
                                doctorPhoneDiagDTO.setActivityType(doctorSkuInfoDTO.getActivityType());
                            }
                        }
                }
            }
        }
    }

    /**
     * 查询医生排班服务
     * @param queryDoctorPhoneDiagServiceParam
     * @return
     */
    @Override
    public List<DoctorPhoneDiagDTO> queryDoctorPhoneDiagServiceList(QueryDoctorPhoneDiagServiceParam queryDoctorPhoneDiagServiceParam) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setDocId(queryDoctorPhoneDiagServiceParam.getDoctorId());
        if (StringUtil.isBlank(queryDoctorPhoneDiagServiceParam.getTenantType())) {
            doctorServiceQueryClientParam.setTenantId("JD8888");
            queryDoctorPhoneDiagServiceParam.setTenantType("JD8888");
        }
        UserBeneficialDTO userBeneficialDTO = null;
        if(Objects.nonNull(queryDoctorPhoneDiagServiceParam.getBeneficialId())){
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(queryDoctorPhoneDiagServiceParam.getUserPin(),queryDoctorPhoneDiagServiceParam.getBeneficialId());
            if(Objects.nonNull(userBeneficialDTO)){
                Boolean flag = duccUtil.hasConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_PROVIDER_CONFIG,userBeneficialDTO.getBeneficialProvider());
                if (flag) {
                    Map<String, Object> param = Maps.newHashMap();
                    param.put("param", queryDoctorPhoneDiagServiceParam);
                    param.put("userBeneficialDTO", userBeneficialDTO);
                    param.put(FassExecuteService.SCRIPT_SCENE, "QueryDoctorPhoneServiceBusinessType1");
                    Map map = fassExecuteService.executeFaasScript(param);
                    return (List<DoctorPhoneDiagDTO>) map.get("result");
                }
            }
        }
        // 3 是原来的电话问诊服务   3001 是新开通的电话问诊服务  这是找金宝确认的
        doctorServiceQueryClientParam.setServiceGroupList(Lists.newArrayList(3, 3001));
        List<DoctorOpenServiceClientDTO> doctorServiceInfoClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(doctorServiceQueryClientParam);
        if (CollectionUtil.isNotEmpty(doctorServiceInfoClientDTOS)) {
            logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagServiceList,doctorServiceInfoClientDTOS={}", JsonUtil.toJSONString(doctorServiceInfoClientDTOS));
            List<DoctorPhoneDiagDTO> doctorPhoneDiagDTOS = new ArrayList<>();
            List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
            for (DoctorOpenServiceClientDTO doctorServiceInfoDTO : doctorServiceInfoClientDTOS) {
                if (doctorServiceInfoDTO.getOnSellStatus() == 8) { //上
                    DoctorPhoneDiagDTO doctorPhoneDiagDTO = new DoctorPhoneDiagDTO();
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    // 保留两位小时
                    doctorPhoneDiagDTO.setPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                    doctorPhoneDiagDTO.setPayPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                    doctorPhoneDiagDTO.setBusinessScene(68); //普通电话问诊服务
                    if(doctorServiceInfoDTO.getProfessionType() != null && doctorServiceInfoDTO.getProfessionType() != 1){
                        doctorPhoneDiagDTO.setBusinessScene(319); //非医普通电话问诊服务
                    }
                    Integer second = doctorServiceInfoDTO.getTelephoneServiceLength();//问诊时长
                    if (second == null || second < 60) {
                        throw new BusinessException(AppBusinessErrorCode.SERVICE_TIME_IS_NULL_ERROR);
                    }
                    // 主数据返回的是秒  需要转成分钟
                    Integer minute = second / 60; //把秒转成分钟
                    doctorPhoneDiagDTO.setServiceLength(minute);
                    doctorPhoneDiagDTO.setServiceDesc("一次通话服务，最长" + minute + "分钟");
                    doctorPhoneDiagDTO.setSkuId(doctorServiceInfoDTO.getSkuId());
                    // 患者没有义诊过 或者 没有超过义诊上限
                    if (!isOverLimit(queryDoctorPhoneDiagServiceParam.getUserPin(), queryDoctorPhoneDiagServiceParam.getDoctorId())) {
                        // 义诊--对电话问诊服务的处理
                        volunteerDeal(doctorPhoneDiagDTO, queryDoctorPhoneDiagServiceParam.getDoctorId());
                        logger.info("queryDoctorPhoneDiagServiceList-->义诊处理,doctorPhoneDiagDTO = {}", JsonUtil.toJSONString(doctorPhoneDiagDTO));
                    }
                    // 从扩展字段中取出接诊要求
                    if (StringUtil.isNotBlank(doctorServiceInfoDTO.getExtAttr())) {
                        JSONObject extAttrJson = JsonUtil.parseObject(doctorServiceInfoDTO.getExtAttr());
                        String receptionRequirements = extAttrJson.getString("receptionRequirements");
                        doctorPhoneDiagDTO.setReceptionRequirements(StringUtil.isNotBlank(receptionRequirements) ? receptionRequirements : "");
                    }
                    // 获取当前sku的最近可预约时间
                    doctorPhoneDiagDTO.setRecentlySchedule(recentlySchedule(queryDoctorPhoneDiagServiceParam.getDoctorId(), doctorServiceInfoDTO.getSkuId(), minute));
                    // 解忧树洞使用前端的提单场景值
                    if (Objects.nonNull(queryDoctorPhoneDiagServiceParam.getSubmitBusinessScene())) {
                        doctorPhoneDiagDTO.setBusinessScene(queryDoctorPhoneDiagServiceParam.getSubmitBusinessScene());
                        doctorPhoneDiagDTO.setPrice(BigDecimal.ZERO);
                        doctorPhoneDiagDTO.setPayPrice(BigDecimal.ZERO);
                    }
                    doctorPhoneDiagDTOS.add(doctorPhoneDiagDTO);
                    // 20240204 增加外部渠道的处理，互医主页直接将页面外投了，外投以后跳转到提单页获取提单信息时，外投的每个渠道提单的businessScene都不一样，这里对外部特别处理一下
                    if (Objects.nonNull(queryDoctorPhoneDiagServiceParam.getBusinessSource())) {
                        QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
                        param.setBusinessSource(queryDoctorPhoneDiagServiceParam.getBusinessSource());
                        Map<String, Object> sourceMappingInfo = businessSourceService.queryBusinessSourceMappingInfo(param);
                        if (Objects.nonNull(sourceMappingInfo)) {
                            Map<String, Object> doctorServiceList = (Map<String, Object>) sourceMappingInfo.get("doctorServiceList");
                            if (MapUtils.isNotEmpty(doctorServiceList)) {
                                String key =  new StringBuilder().append(doctorServiceInfoDTO.getServiceType()).append(FrontConstant.UNDER_LINE)
                                        .append(doctorServiceInfoDTO.getBusinessType()).append(FrontConstant.UNDER_LINE).append(doctorServiceInfoDTO.getSceneCode()).toString();
                                Map<String, Object> doctorServiceConfig = (Map<String, Object>) doctorServiceList.get(key);
                                if (MapUtils.isNotEmpty(doctorServiceConfig)) {
                                    Integer directPhoneBusinessScene = (Integer) doctorServiceConfig.get("directPhoneDoctorBusinessScene");
                                    doctorPhoneDiagDTO.setBusinessScene(directPhoneBusinessScene);
                                    if (doctorServiceInfoDTO.getProfessionType() != null && doctorServiceInfoDTO.getProfessionType() != 1) {
                                        directPhoneBusinessScene = (Integer) doctorServiceConfig.get("directPhoneNonDoctorBusinessScene");
                                        doctorPhoneDiagDTO.setBusinessScene(directPhoneBusinessScene);
                                    }
                                }
                            }
                        }
                    }
                    // 不是义诊就构造参数，后面调用到手价接口，义诊就按义诊价格展示，不再调用到手价
                    if (Objects.isNull(doctorPhoneDiagDTO.getActivityId()) && Objects.nonNull(doctorPhoneDiagDTO.getSkuId())) {
                        skuParam.setSkuId(String.valueOf(doctorPhoneDiagDTO.getSkuId()));
                        skuParam.setBusinessScene(doctorPhoneDiagDTO.getBusinessScene());
                        skuParamList.add(skuParam);
                    }
                }
            }
            // plus v2实验
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(queryDoctorPhoneDiagServiceParam.getUserPin());
            // 设置实验结果，无论走不走到手价都返回实验
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr()) && CollectionUtil.isNotEmpty(doctorPhoneDiagDTOS)) {
                for (DoctorPhoneDiagDTO diagDTO : doctorPhoneDiagDTOS) {
                    diagDTO.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
                }
            }
            // 进行实验，命中，则走到手价接口获取价格，有权益也不走到手价
            if (CollectionUtil.isNotEmpty(skuParamList) && Objects.isNull(userBeneficialDTO)) {
                if (StringUtil.isNotBlank(queryDoctorPhoneDiagServiceParam.getUserPin()) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                    // 只要不是base，就走到手价接口
                    JdhFinalPriceParam param = new JdhFinalPriceParam();
                    param.setUserPin(queryDoctorPhoneDiagServiceParam.getUserPin());
                    param.setTenantId(queryDoctorPhoneDiagServiceParam.getTenantType());
                    param.setFirstCalculate(true);
                    param.setChannel(queryDoctorPhoneDiagServiceParam.getChannel());
                    param.setSkuParamList(skuParamList);
                    param.setCalculateType("order");
                    logger.info("调用到手价接口,DoctorBaseInfoServiceImpl.queryDoctorPhoneDiagServiceList.3835");
                    JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(param);
                    for (DoctorPhoneDiagDTO diagDTO : doctorPhoneDiagDTOS) {
                        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
                        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(diagDTO.getSkuId()));
                        if (Objects.isNull(feeDetailDTO)) {
                            continue;
                        }
                        diagDTO.setPrice(feeDetailDTO.getFinalPrice());
                        diagDTO.setFinalPriceFlag("jdhFinalPrice");
                        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                            diagDTO.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
                        }

                        List<FinalPriceCouponDTO> canUseCouponList = FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList());
                        List<FinalPriceCouponDTO> canNotUseCouponList = FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList());

                        FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                        couponResultDTO.setCanUseCouponList(canUseCouponList);
                        couponResultDTO.setCanNotUseCouponList(canNotUseCouponList);

                        List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                        if (CollectionUtil.isNotEmpty(feeList)) {
                            for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                                if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                                    // 当前有plus参与计算到手价
                                    diagDTO.setShowPlusIcon(true);
                                }
                                break;
                            }
                        }

                        diagDTO.setCouponResultDTO(couponResultDTO);
                    }
                }
            }


            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("param", queryDoctorPhoneDiagServiceParam);
            scriptParam.put("doctorPhoneDiagDTOList", doctorPhoneDiagDTOS);
            scriptParam.put("userBeneficialDTO",userBeneficialDTO);
            vegaService.executeScript("PhoneDiagQueryServiceVega", scriptParam);



            logger.info("DoctorBaseInfoServiceImpl-->|查询医生电话问诊服务列表|queryDoctorPhoneDiagServiceList,result={}", JsonUtil.toJSONString(doctorPhoneDiagDTOS));
            return doctorPhoneDiagDTOS;
        }
        logger.info("DoctorBaseInfoServiceImpl-->查询医生电话问诊服务列表-电话问诊服务返回异常,result={}", JsonUtil.toJSONString(doctorServiceInfoClientDTOS));
        throw new BusinessException(AppBusinessErrorCode.UNDEFINED_ERROR, "医生信息为空");
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("DoctorBaseInfoServiceImpl.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    /**
     * 查询医生排班服务
     * @param doctorId
     * @param tenantType
     * @param userPin  患者pin
     * @return
     */
    @Override
    public List<DoctorDiagServiceDTO> getDoctorDiagServiceList(Long doctorId, String tenantType, String userPin) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setDocId(doctorId);
        if (StringUtil.isBlank(tenantType)) {
            doctorServiceQueryClientParam.setTenantId("JD8888");
        }
        // 3 是原来的电话问诊服务   3001 是新开通的电话问诊服务  这是找金宝确认的
        doctorServiceQueryClientParam.setServiceGroupList(Lists.newArrayList(1, 3, 3001));
        List<DoctorOpenServiceClientDTO> doctorServiceInfoClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(doctorServiceQueryClientParam);
        if (CollectionUtil.isNotEmpty(doctorServiceInfoClientDTOS)) {
            logger.info("DoctorBaseInfoServiceImpl-->getDoctorDiagServiceList,doctorServiceInfoClientDTOS={}", JsonUtil.toJSONString(doctorServiceInfoClientDTOS));
            List<DoctorDiagServiceDTO> doctorPhoneDiagDTOS = new ArrayList<>();
            for (DoctorOpenServiceClientDTO doctorServiceInfoDTO : doctorServiceInfoClientDTOS) {
                if (doctorServiceInfoDTO.getOnSellStatus() == 8) { //上
                    DoctorDiagServiceDTO doctorPhoneDiagDTO = new DoctorDiagServiceDTO();
                    // 保留两位小时
                    doctorPhoneDiagDTO.setPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                    doctorPhoneDiagDTO.setPayPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                    doctorPhoneDiagDTO.setServiceType(doctorServiceInfoDTO.getServiceType());
                    doctorPhoneDiagDTO.setBusinessType(doctorServiceInfoDTO.getBusinessType());
                    doctorPhoneDiagDTO.setSceneCode(doctorServiceInfoDTO.getSceneCode());
                    Integer second = doctorServiceInfoDTO.getTelephoneServiceLength() != null ? doctorServiceInfoDTO.getTelephoneServiceLength() : 0;//问诊时长
                    Integer minute =0;
                    if (second != null && second >= 60) {
                        // 主数据返回的是秒  需要转成分钟
                        minute = second / 60; //把秒转成分钟
                        doctorPhoneDiagDTO.setServiceLength(minute);
                        doctorPhoneDiagDTO.setServiceDesc("一次通话服务，最长" + minute + "分钟");
                    } else if(doctorServiceInfoDTO.getServiceGroupType() != null && (doctorServiceInfoDTO.getServiceGroupType() == 1)){
                        doctorPhoneDiagDTO.setServiceLength(second > 300 ? second/60 : 48*60);
                    }
                    doctorPhoneDiagDTO.setSkuId(doctorServiceInfoDTO.getSkuId());
                    // 从扩展字段中取出接诊要求
                    if (StringUtil.isNotBlank(doctorServiceInfoDTO.getExtAttr())) {
                        JSONObject extAttrJson = JsonUtil.parseObject(doctorServiceInfoDTO.getExtAttr());
                        String receptionRequirements = extAttrJson.getString("receptionRequirements");
                        doctorPhoneDiagDTO.setReceptionRequirements(StringUtil.isNotBlank(receptionRequirements) ? receptionRequirements : "");
                    }
                    if(doctorServiceInfoDTO.getServiceGroupType() != null && (doctorServiceInfoDTO.getServiceGroupType() == 3 || doctorServiceInfoDTO.getServiceGroupType() == 3001)) {
                        // 获取当前sku的最近可预约时间
                        doctorPhoneDiagDTO.setRecentlySchedule(recentlySchedule(doctorId, doctorServiceInfoDTO.getSkuId(), minute));
                    }
                    doctorPhoneDiagDTOS.add(doctorPhoneDiagDTO);
                }
            }
            logger.info("DoctorBaseInfoServiceImpl-->getDoctorDiagServiceList,result={}", JsonUtil.toJSONString(doctorPhoneDiagDTOS));
            return doctorPhoneDiagDTOS;
        }
        logger.info("DoctorBaseInfoServiceImpl-->getDoctorDiagServiceList,result={}", JsonUtil.toJSONString(doctorServiceInfoClientDTOS));
        throw new BusinessException(AppBusinessErrorCode.UNDEFINED_ERROR, "医生信息为空");
    }

    private String recentlySchedule(Long doctorId, Long skuId, Integer minute){
        DoctorScheduleQueryParam doctorScheduleQueryParam = new DoctorScheduleQueryParam();
        doctorScheduleQueryParam.setDoctorId(doctorId);
        doctorScheduleQueryParam.setSkuId(skuId);
//        Date todayZero = new Date();
//        todayZero.setHours(0);
//        todayZero.setMinutes(0);
//        todayZero.setSeconds(0);
//        doctorScheduleQueryParam.setFromDay(todayZero);
        LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
        doctorScheduleQueryParam.setFromDay(Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant()));
        ScheduleClientParam param = buildScheduleParam(doctorScheduleQueryParam);
        List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryNewScheduleTemplateUseful(param);
        return scheduleTemplateService.baseRecentlySchedule(scheduleTemplateClientDTOS,minute);
    }

    /**
     * 患者查询医生排班模板 ，并按时段切分，并除去了不能预约的时段（已预约时段和医生停诊的时段 且 剩余时长小于服务所需时长）
     * @param doctorScheduleQueryParam
     * @return
     */
    @Override
    public List queryDoctorPhoneDiagScheduleList(DoctorScheduleQueryParam doctorScheduleQueryParam) {
        try {
            ScheduleClientParam param = buildScheduleParam(doctorScheduleQueryParam);
            logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-查询医生电话问诊排班信息-最终请求参数,param={}", JsonUtil.toJSONStringWithDateFormat(param));
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<ScheduleTemplateClientDTO>> result = scheduleTemplateExportClient.queryNewScheduleTemplateUseful(param, ClientUtil.buildClientInfo("ab321d"));
            logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-医生端返回的医生排班信息结果,doctorId={},result={}", param.getOriginOrgId(), JsonUtil.toJSONStringWithDateFormat(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = result.getData();
                if (scheduleTemplateClientDTOS != null && scheduleTemplateClientDTOS.size() > 0) {
                    Boolean fassScriptSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "queryDoctorPhoneDiagScheduleList_fassScriptProcess_switch", true);
                    List list = new ArrayList();
                    if (fassScriptSwitch) {
                        // 使用fass脚本做数据处理
                        Map<String, Object> scriptParam = new HashMap<>();
                        scriptParam.put("scheduleTemplates", scheduleTemplateClientDTOS);
                        scriptParam.put("doctorScheduleQueryParam", doctorScheduleQueryParam);
                        Object executeResult = vegaService.executeScript("FrontFassPhoneDiagScheduleListProcess", scriptParam);
                        if (Objects.nonNull(executeResult)) {
                            list = (List) executeResult;
                        }
                    } else {
                        list = dealScheduleTime(scheduleTemplateClientDTOS, doctorScheduleQueryParam.getFromDay());
                    }
                    logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-查询医生电话问诊排班信息,scheduleList={}", JsonUtil.toJSONString(list));
                    return list;
                }
            }
        } catch (Exception e) {
            logger.error("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-查询医生电话问诊排班信息异常", e);
            throw new BusinessException(AppBusinessErrorCode.SERVICE_TIME_ERROR);
        }
        logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-查询医生电话问诊排班信息，主数据服务异常");
        throw new BusinessException(AppBusinessErrorCode.SCHEDULE_SERVICE_ERROR);
    }

    /**
     * 构建入参
     * @param doctorScheduleQueryParam
     * @return
     */
    private ScheduleClientParam buildScheduleParam(DoctorScheduleQueryParam doctorScheduleQueryParam){
        ScheduleClientParam param = new ScheduleClientParam();
        param.setFromDay(doctorScheduleQueryParam.getFromDay());
        param.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Integer rangeDays = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_PHONE_DIAG_SCHEDULE_RANGE_DAYS, 7);
        Date toDate = DateUtil.addDays(doctorScheduleQueryParam.getFromDay(), rangeDays);
        param.setToDay(toDate);
        param.setOriginOrgId(doctorScheduleQueryParam.getDoctorId().toString());
        param.setToken("ab321d");
        param.setTenantId(doctorScheduleQueryParam.getTenantType());
        if (StringUtil.isBlank(doctorScheduleQueryParam.getTenantType())) {
            param.setTenantId("JD8888");
        }
        param.setItemType(doctorScheduleQueryParam.getItemType());
        param.setOriginItemId(doctorScheduleQueryParam.getSkuId() != null ? doctorScheduleQueryParam.getSkuId().toString() : null);
        return param;
    }

    /**
     * 处理排班列表
     * @param scheduleTemplateClientDTOS
     * @param fromDate
     * @return
     */
    private List dealScheduleTime(List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS, Date fromDate){
        Boolean dealScheduleTimeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DEAL_SCHEDULE_TIME_SWITCH, true);
        List list = new ArrayList();
        for (ScheduleTemplateClientDTO scheduleTemplateClientDTO : scheduleTemplateClientDTOS) {
            List<ScheduleTemplateTimeUnitClientDTO> scheduleTemplateTimeUnitClientDTOS = scheduleTemplateClientDTO.getTimeUnitList();
            for (int i = 0; i < scheduleTemplateTimeUnitClientDTOS.size(); i++) {
                // 得到当前系统时间
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(DateUtil.parseDateWithPatterns(DateUtil.getDate(FrontConstant.PATIENTINFO_BIRTHDAY_STYLE), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE));
                // 一般只需要过滤当天的 所以 i == 0 的时候才比较-开关去掉小于一个小时逻辑-专家在线需求电话问诊逻辑：可以预约近一个小时内的排版了
                if (i == 0 && !dealScheduleTimeSwitch) {
                    List<TimeRangeClientDTO> timeRangeClientDTOs = scheduleTemplateTimeUnitClientDTOS.get(i).getTimeRangeList();
                    List<TimeRangeClientDTO> removeList = new ArrayList<>(); // 不合理的时间
                    if (timeRangeClientDTOs != null && timeRangeClientDTOs.size() > 0) {
                        for (TimeRangeClientDTO timeRangeClientDTO : timeRangeClientDTOs) {
                            Calendar latestTime = Calendar.getInstance();
                            // 可预约的时间 - 1小时，目的为了过滤离当前时间小于1小时的时间   以及过期的时间（如现在12点了，12点以前的可预约的时间段都排除）
                            if (timeRangeClientDTO.getStartHour() > 1) {
                                latestTime.set(Calendar.HOUR_OF_DAY, timeRangeClientDTO.getStartHour() - 1);
                            } else {
                                latestTime.set(Calendar.DATE, calendar.get(Calendar.DATE) - 1);
                                latestTime.set(Calendar.HOUR_OF_DAY, 23);
                            }
                            latestTime.set(Calendar.MINUTE, timeRangeClientDTO.getStartMinute());
                            // 比较两个时间
                            if (calendar.compareTo(latestTime) >= 0) { // 如果可预约的时间  离当前时间小于1小时，则过滤时间段
                                removeList.add(timeRangeClientDTO);
                                logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-移除过期时间,removeTime={}", JsonUtil.toJSONString(timeRangeClientDTO));
                            }
                        }
                    }
                    logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-移除前,timeRange={}", JsonUtil.toJSONString(timeRangeClientDTOs));
                    // 移除已过期 或者 离现在只要一小时内的排班时间
                    timeRangeClientDTOs.removeAll(removeList);
                    logger.info("DoctorBaseInfoServiceImpl-->queryDoctorPhoneDiagScheduleList-移除后,timeRange={}", JsonUtil.toJSONStringWithDateFormat(timeRangeClientDTOs));
                }
                JSONObject jsonObject = JSONObject.parseObject(JsonUtil.toJSONString(scheduleTemplateTimeUnitClientDTOS.get(i)));
                // 由于医生端返回的排班信息 没有排班日期 所以新加一个scheduleDate  字段，表示排班日期
                // jsonObject.put("scheduleDate",DateUtil.addDays(doctorScheduleQueryParam.getFromDay(),i));
                // 这种做法不优雅，如果医生端返回的排班不是连续的，如：1，2，5，7，这样处理就有问题
                Integer week = scheduleTemplateTimeUnitClientDTOS.get(i).getCycleValue(); // 主数据返回的星期数  星期1是1  以此类推
                Calendar scheduleDate = Calendar.getInstance();
                scheduleDate.setTime(fromDate);
                // calendar从星期天开始算的  所以返回的数字要处理下
                if (week < 7) {
                    week = week + 1;
                } else {
                    week = 1;
                }
                // 把星期转成日期
                scheduleDate.set(Calendar.DAY_OF_WEEK, week);
                // 假如返回的cycleValue星期是 1，而当天是星期3，这样转成的日期 是过去的星期一（已经过期），所以需要加个7，返回未来的星期一
                if (scheduleDate.getTime().getTime() < calendar.getTime().getTime()){ // 判断是否比当天还小，小就+7
                    scheduleDate.set(Calendar.DATE, scheduleDate.get(Calendar.DATE) + 7);
                }
                // 排班日期
                jsonObject.put("scheduleDate", new SimpleDateFormat("yyyy-MM-dd").format(scheduleDate.getTime()));
                list.add(jsonObject);
            }
        }
        return list;
    }

    private void filtrationWhiteServicelist(DoctorInfoDetailClientDTO detailDto) {
        if (detailDto == null || CollectionUtil.isEmpty(detailDto.getDoctorServiceInfoClientDTO())){
            return;
        }
        List<DoctorServiceInfoClientDTO> blackList = new ArrayList<>();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_DEATIL_SERVICE_WHITELIST, "");
        if (StringUtil.isBlank(stringConfig)){
            return;
        }
        List<String> duccWhiteList = JsonUtil.parseArray(stringConfig, String.class);
        for (DoctorServiceInfoClientDTO service : detailDto.getDoctorServiceInfoClientDTO()) {
            String serviceSence = service.getServiceTypeId() + "_" + service.getBusinessTypeId() + "_" + service.getSceneCode();
            if (!duccWhiteList.contains(serviceSence)){
                blackList.add(service);
            }
        }
        detailDto.getDoctorServiceInfoClientDTO().removeAll(blackList);
    }

    /**
     * 医生是否展示 便捷复诊服务
     * 查该患者pin与医生有过问诊单
     * case1 若没有，则不展示入口
     * case2 若有，查有过问诊单的pid是否都在健康档案中存在
     *     case2-1 若没有一个存在，则不展示
     *     case2-2 若有部分存在或都存在，则展示
     * @param doctorId
     * @param userPin
     * @return
     */
    @Override
    public Boolean checkDoctorShowFastService(Long doctorId, String userPin) {
        //非登陆患者直接返回false
        if (StringUtils.isEmpty(userPin)) {
            logger.info("DoctorBaseInfoServiceImpl-->checkDoctorShowFastService-非登陆患者直接返回false  doctorId={}", doctorId);
            return false;
        }
        List<IntHosPatientInfoDTO> doctorAndUserIntHosPatientInfos = patientHealthFileService.getFastServicePatientInfoList(doctorId, userPin);
        if (CollectionUtil.isNotEmpty(doctorAndUserIntHosPatientInfos)) {
            logger.info("DoctorBaseInfoServiceImpl-->checkDoctorShowFastService-健康档案中存在,doctorAndUserIntHosPatientInfos={}", JsonUtil.toJSONString(doctorAndUserIntHosPatientInfos));
            return true;
        }
        return false;
    }

    /**
     * 便捷复诊服务 提单页面获取医生信息
     *
     * @param doctorId
     * @return
     */
    @Override
    public FastServiceDoctorBaseDTO getFastServiceDoctorBaseInfo(Long doctorId) {
        //根据doctorId获取医生信息
        DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
        //ducc 配置服务规则
        List<String> ruleConfigList= duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_RULES,String.class);
        return covertDoctorBase(ruleConfigList, doctorBaseDTO);
    }

    private FastServiceDoctorBaseDTO covertDoctorBase(List<String> rules, DoctorBaseDTO doctorBaseDTO) {
        FastServiceDoctorBaseDTO fastServiceDoctorBaseDTO = new FastServiceDoctorBaseDTO();
        fastServiceDoctorBaseDTO.setDocId(doctorBaseDTO.getDocId());
        fastServiceDoctorBaseDTO.setDocHeadPic(doctorBaseDTO.getDocHeadPic());
        fastServiceDoctorBaseDTO.setDocName(doctorBaseDTO.getDocName());
        fastServiceDoctorBaseDTO.setDocGoodAt(doctorBaseDTO.getDocGoodAt());
        fastServiceDoctorBaseDTO.setDocIntro(doctorBaseDTO.getDocIntro());
        fastServiceDoctorBaseDTO.setDoctorTitleName(doctorBaseDTO.getDocTitleName());
        fastServiceDoctorBaseDTO.setFirstDepartment(doctorBaseDTO.getDepartName());
        fastServiceDoctorBaseDTO.setSecondDepartment(doctorBaseDTO.getSecondDepartName());
        fastServiceDoctorBaseDTO.setDocTitle(doctorBaseDTO.getDocTitle());
        fastServiceDoctorBaseDTO.setHospitalName(doctorBaseDTO.getHospitalName());
        fastServiceDoctorBaseDTO.setServiceRuleInfo(rules);
        hospitalBaseInfoService.replaceHospital(Arrays.asList(fastServiceDoctorBaseDTO),Arrays.asList("hospitalName"),
                String.valueOf(doctorBaseDTO.getHospitalId()),fastServiceDoctorBaseDTO.getClass());
        return fastServiceDoctorBaseDTO;
    }

    public Division getDivison(Object lng, Object lat){
        if(lng == null || lat == null){
            return null;
        }
        Double lngConv=null;
        Double latConv=null;
        try{
            lngConv=Double.valueOf(lng.toString());
            latConv=Double.valueOf(lat.toString());
        }catch (Exception e){
            logger.info("DoctorListTagServiceUnitImpl,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}