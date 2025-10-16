package com.jd.newnethp.diag.front.center.service.diag.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.gms.crs.enums.ProductBaseFieldEnum;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.medicine.settlement.purse.export.enums.BeneficialAttributeEnum;
import com.jd.medicine.settlement.purse.export.enums.BeneficialProviderEnum;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.export.doctor.dto.workbench.StewardInfoDTO;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;
import com.jd.newnethp.diag.export.triage.enums.HandleResultEnum;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.export.dto.EnterDiagDetailDTO;
import com.jd.newnethp.diag.front.center.common.domain.EnterDiagSwitchConfig;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.OrderSourceEnum;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.newnethp.diag.front.center.service.basedata.BaseDataInfoService;
import com.jd.newnethp.diag.front.center.service.commodity.CommodityService;
import com.jd.newnethp.diag.front.center.service.diag.ImInitDiagInfoService;
import com.jd.newnethp.diag.front.center.service.diag.NethpDiagInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.evaluation.EvaluationService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorStewardService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.newnethp.diag.front.center.service.patient.im.ImService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.DelayDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.DongDongAppIdEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.*;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.skurecommend.ServiceTypeMessageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.privacyhomepage.BeneficialCountDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.*;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.TimeLimitDTO;
import com.jd.newnethp.diag.review.center.export.service.RightsPackageExport;
import com.jd.newnethp.diag.review.center.export.service.TimeLimitExport;
import com.jd.newnethp.in.diag.export.delaydiag.dto.DelayDiagDTO;
import com.jd.newnethp.in.diag.export.im.dto.DiagSessionReplyDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.FamilyServiceCardInnerData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagRoleEnum;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.dto.standard.DoctorServicesDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorServicesDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.log4j.MDC;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Tuple2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import sun.misc.BASE64Encoder;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 14:52
 * @PackageName:com.jd.newnethp.diag.front.center.service.diag.impl
 * @ClassName: NethpDiagInfoServiceImpl
 * @Description: 互医问诊信息服务实现类
 * @Version 1.0
 */
@Service
public class NethpDiagInfoServiceImpl implements NethpDiagInfoService {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(NethpDiagInfoServiceImpl.class);

    /**
     * grayscaleService
     */
    @Resource
    private GrayscaleService grayscaleService;

    /**
     * diagInfoQueryExportRpc
     */
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    /**
     * reportExportRpc
     */
    @Resource
    private ReportExportRpc reportExportRpc;

    /**
     * dongDongMessageExportRpc
     */
    @Resource
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    /**
     * tenantCommon 
     */
    @Resource
    private TenantCommon tenantCommon;

    /**
     * duccUtil 
     */
    @Resource
    private DuccUtil duccUtil;

    /**
     * doctorTeamService
     */
    @Resource
    private DoctorTeamService doctorTeamService;

    /**
     * doctorServiceRpc 
     */
    @Resource
    private DoctorServiceRpc doctorServiceRpc;


    /**
     * delayDiagExportRpc 
     */
    @Resource
    private DelayDiagExportRpc delayDiagExportRpc;

    /**
     * evaluationService 评价
     */
    @Resource
    private EvaluationService evaluationService;

    /**
     * taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * triageInfoServiceRpc
     */
    @Resource
    private TriageInfoServiceRpc triageInfoServiceRpc;

    /**
     *
     */
    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;

    /**
     * commodityService
     */
    @Resource
    private CommodityService commodityService;

    /**
     * userAccountForAppExportServiceRpc
     */
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private RightsPackageService rightsPackageService;
   

    /**
     * doctorSearchRpc 
     */
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * doctorStewardService 
     */
    @Resource
    private DoctorStewardService doctorStewardService;

    /**
     * timeLimitExport 
     */
    @Resource
    private TimeLimitExport timeLimitExport;

    /**
     * baseDataInfoService
     */
    @Resource
    private BaseDataInfoService baseDataInfoService;

    /**
     * rightsPackageExport
     */
    @Resource
    private RightsPackageExport rightsPackageExport;

    /**
     * ImService
     */
    @Resource
    private ImService imService;
    
    /**
     * imMessageExportRpc
     */
    @Resource
    private ImMessageExportRpc imMessageExportRpc;

    @Resource
    private VegaService vegaService;

    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    /**
     * 患者端进入问诊接口
     * 1、获取订单 核心接口不可降级
     * 2、获取最新单 降级：最新单=当前单 开关front_doctor_patient_new_diag_indiag_switch
     * 3、构建返参 参看buildEnterDiagDetailDTO
     * 4、设置mid 开关enterdiag_setmid_switch
     *
     * @param diagId
     * @param userPin
     * @param venderId
     * @param body
     * @return
     */
    @Override
    public EnterDiagDetailDTO enterDiag(Long diagId, String userPin, Long venderId, String body) {
        LogSDKUtil.addCountMonitorBusiness("com.jd.newnethp.diag.front.center.service.patient.im.impl.ImServiceImpl.enterDiag",
                "进入问诊_有单进入问诊_入参", diagId, userPin, "paramDiagId,userPin,venderId", diagId, userPin, venderId);
        //进入问诊接口表明该问诊单已经确定某个医生，普通图文下单后就可以进入问诊，但是快速或者购药开方的问诊单在未接诊时进入假页面，并不访问该接口。
        logger.info("NethpDiagInfoServiceImpl-->enterDiag,diagId={},userPin={},body={}", diagId, userPin,body);
        NethpDiagInfo diagInfo = null;
        String imConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_ENTER_IM_CONFIG, "{}");
        ImInitDiagInfoService imInitDiagInfoService = SpringContextHolder.getBean(this.getDiagBeen(body,imConfig));
        if (Objects.nonNull(imInitDiagInfoService)){
            diagInfo = imInitDiagInfoService.getDiag(userPin,body);
        }
        //记录最新单
        NethpDiagInfo nethpDiagInfo = diagInfo;
        if (diagInfo == null || !diagInfo.getUserPin().equals(userPin)) {
            logger.info("NethpDiagInfoServiceImpl-->enterDiag,订单查询不到无法进入会话, diagId={}", diagId);
            throw new BusinessException(AppBusinessErrorCode.INCONSISTENCY_BETWEEN_USERS_AND_PATIENTS_IN_THE_DIAG);
        }
        diagId = nethpDiagInfo.getPlatformDiagId();
        // 校验是否进入聊天页
        checkIsEnterDiag(diagId, diagInfo);

        Date delTimePatient = null;
        Integer sessionStatus = 1;
        List<String> sidListOld = getSidListUser(diagInfo);
        if (OrderSourceEnum.BAIDU_DIAGNOSE.getId().equals(diagInfo.getSubsystemDiagSource()) && diagInfo.getPatientId() == null
                || DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())) {
            //先把当前的SID放入sid集合中
        } else {
            com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO nethpPatientRelation = null;
            try {
                String simpleKey = diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getBusinessScene() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessScene().toString() : diagInfo.getDiagType().toString();
                Boolean newDiagSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.FRONT_DOCTOR_PATIENT_NEW_DIAG_INDIAG_SWITCH, simpleKey, false);
                if (!newDiagSwitch){
                    nethpPatientRelation = imMessageExportRpc.getPatientRelationBysid(nethpDiagInfo.getGid() != null ? nethpDiagInfo.getGid() : nethpDiagInfo.getSid());
                }
            } catch (Exception e) {
                //进入问诊gid获取最新单异常
                Profiler.businessAlarm(UmpCustomKeyConstant.ENTERDIAG_SERVICE_GET_NEWDIAG_ERROR, String.format("有单进入问诊获取最新单异常,logId:%s,traceId:%s,diagId:%s,调用依赖接口%s，建议关闭前台ducc=simple_grayscale_config.front_doctor_patient_new_diag_indiag_switch",
                        MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),nethpDiagInfo.getPlatformDiagId(),"com.jd.newnethp.in.diag.export.im.ImMessageExport.getPatientRelationBysid"));
                logger.error("EnterDiagExportImpl->enterDiag,获取最新单异常.gid={},sid={}",nethpDiagInfo.getGid(),nethpDiagInfo.getSid(),e);
            }
            if(nethpPatientRelation != null){
                delTimePatient = nethpPatientRelation.getDelTimePatient();
                if(Objects.equals(nethpPatientRelation.getDelpStatus(), 2)){
                    sessionStatus = 0;
                }
            }
            if(nethpPatientRelation != null && nethpPatientRelation.getDelpStatus() != null && nethpPatientRelation.getDelpStatus() == 1) {
                NethpDiagInfo dpNewDiag = getDPNewDiag(nethpPatientRelation, diagInfo);
                String simpleKey = diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getBusinessScene() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessScene().toString() : diagInfo.getDiagType().toString();
                boolean orderTimeCheck = grayscaleService.simpleGrayscale(GrayscaleConstants.ENTER_DIAG_ORDER_TIME_CHECK, simpleKey, false);
                //送锦旗类型的问诊单不支持进入问诊，所以直接拿最新单即可，因为下面getOrderTime会校验不通过，随后可能都不校验
                if(orderTimeCheck){
                    nethpDiagInfo = dpNewDiag;
                } else {
                    if (dpNewDiag != null) {
                        //最新单和当前单时间进行比对如果最新单时间比当前单时间新才用最新单
                        if (!dpNewDiag.getPlatformDiagId().equals(diagInfo.getPlatformDiagId())) {
                            logger.info("EnterDiagExportImpl->enterDiag,最新单和当前单不一致，newdiagid={},diagidid={}", dpNewDiag.getPlatformDiagId(), diagInfo.getPlatformDiagId());
                            if (diagInfo.getOrderTime() != null && dpNewDiag.getOrderTime() != null
                                    && diagInfo.getOrderTime().getTime() < dpNewDiag.getOrderTime().getTime()) {
                                nethpDiagInfo = dpNewDiag;
                            } else {
                                logger.info("NethpDiagInfoServiceImpl->enterDiag,最新单和入参问诊单不一致，并且入参问诊单订单时间为最新,diagId={},payStatus={},diagnoseStatus={},cancelStatus={},newDiagId={},newpayStatus={},newdiagnoseStatus={},newcancelStatus={}"
                                        , diagInfo.getPlatformDiagId(), diagInfo.getPayStatus(), diagInfo.getDiagnoseStatus(), diagInfo.getCancelStatus(), dpNewDiag.getPlatformDiagId(), dpNewDiag.getPayStatus(), dpNewDiag.getDiagnoseStatus(), dpNewDiag.getCancelStatus());
                                UmpUtil.getInstance().startAndEnd(UmpKeyConstant.ENTERDIAG_ORDERTIMECHECK);
                            }
                        }
                    }
                }
            }
            try {
                if(!Objects.equals(nethpDiagInfo.getPlatformDiagId(), nethpPatientRelation.getDiagId())){
                    logger.info("NethpDiagInfoServiceImpl->enterDiag,医患关系上最新的字段和业务逻辑不一致,业务最新单={},医患关系最新单={}", nethpDiagInfo.getPlatformDiagId(), nethpPatientRelation.getDiagId());
                    UmpUtil.getInstance().startAndEnd(UmpKeyConstant.ENTERDIAG_NETHPPATIENTRELATIONDIAGIDCHECK);
                }
            } catch (Throwable e) {
                logger.error("NethpDiagInfoServiceImpl->enterDiag,校验最新的异常", e);
            }
        }
        //构建前端返回值信息
        EnterDiagDetailDTO enterDiagDetailDTO = buildEnterDiagDetailDTO(nethpDiagInfo, delTimePatient, venderId);
        enterDiagDetailDTO.setSessionStatus(sessionStatus);
        //设置原订单患者信息
        enterDiagDetailDTO.setOriginalPatienName(diagInfo.getPatientName());
        enterDiagDetailDTO.setOriginalPatientId(diagInfo.getPatientId());
        enterDiagDetailDTO.setOriginalPatientAgeString(diagInfo.getPatientAgeString());
        enterDiagDetailDTO.setOriginalPatientPin(diagInfo.getUserPin());
        enterDiagDetailDTO.setOriginalPatientPhone(MaskUtil.maskMobile(diagInfo.getPatientPhone()));
        enterDiagDetailDTO.setOriginalDiseaseDesc(diagInfo.getDiseaseDesc());
        enterDiagDetailDTO.setOriginalPatientSex(diagInfo.getPatientSex());
        enterDiagDetailDTO.setOriginalTreatmetMessage(diagInfo.getTreatmentMessage());
        enterDiagDetailDTO.setSidList(sidListOld);

        //NPS提升赠送追问
        enterDiagDetailDTO.setDepartmentId(diagInfo.getReceptionFirstDepartmentCode() == null ? diagInfo.getFirstDepartmentCode() : diagInfo.getReceptionFirstDepartmentCode());
        enterDiagDetailDTO.setDepartmentName(diagInfo.getFirstDepartmentName());
        enterDiagDetailDTO.setSecondDepartId(diagInfo.getReceptionSecondDepartmentCode() == null ? diagInfo.getSecondDepartmentCode() : diagInfo.getReceptionSecondDepartmentCode());
        enterDiagDetailDTO.setSecondDepartName(diagInfo.getReceptionSecondDepartmentName());
        boolean enterDiagDefaultMidSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "enterDiagDefaultMid_switch", true);
        // 查询第一条消息mid，用于锚点使用
        enterDiagDetailDTO.setMid(!enterDiagDefaultMidSwitch ? -1L : null);
        if(!DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())){
            String simpleKey = diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getBusinessScene() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessScene().toString() : diagInfo.getDiagType().toString();
            Boolean midSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.ENTERDIAG_SETMID_SWITCH, simpleKey, false);
            if (!midSwitch){
                try {
                    boolean enterDiagGetMidSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "enterDiagGetMid_switch", true);
                    if(enterDiagGetMidSwitch){
                        DiagSessionReplyDTO diagSessionReplyDTO = imMessageExportRpc.queryByDiagIdAndType(nethpDiagInfo.getPlatformDiagId(), 4);
                        if(diagSessionReplyDTO != null){
                            enterDiagDetailDTO.setMid(diagSessionReplyDTO.getMid());
                        } else {
                            //因为诊中系统中没有历史数据，所有在这里加一下监控，当返回空的调用次数很少的时候就可以全量切到诊中，mid不影响业务只是定位消息位置，
                            //默认mid=-1时是定位到会话维度的第一条消息，mid=null的时候定位会话维度最后一句话，全量后默认到最后一句话即可
                            UmpUtil.getInstance().startAndEnd(UmpKeyConstant.ENTERDIAG_ORDERTIMECHECK);
                            enterDiagDetailDTO.setMid(dongDongMessageExportRpc.getImStartMidByDiagId(nethpDiagInfo.getPlatformDiagId()));
                        }
                    } else {
                        enterDiagDetailDTO.setMid(dongDongMessageExportRpc.getImStartMidByDiagId(nethpDiagInfo.getPlatformDiagId()));
                    }
                } catch (Throwable e) {
                    Profiler.businessAlarm(UmpCustomKeyConstant.ENTERDIAG_SERVICE_SETMID_ERROR, String.format("有单进入问诊设置mid异常,logId:%s,traceId:%s,diagId:%s，建议关闭前台ducc=simple_grayscale_config.enterdiag_setmid_switch",
                            MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),nethpDiagInfo.getPlatformDiagId()));
                }
            }
        }
        LogSDKUtil.addCountMonitorBusiness("com.jd.newnethp.diag.patient.center.service.core.diag.impl.NethpDiagInfoServiceImpl.enterDiag",
                "进入问诊_有单进入问诊_结果", diagId, userPin,
                "paramDiagId,resultDiagId,orderId,userPin,venderId,diagStu,diagType,sid,doctorPin",
                diagId, enterDiagDetailDTO.getDiagId(), enterDiagDetailDTO.getOrderId(), userPin, venderId, enterDiagDetailDTO.getDiagStu(), enterDiagDetailDTO.getDiagType(), enterDiagDetailDTO.getSid(), enterDiagDetailDTO.getDoctorPin());
        return enterDiagDetailDTO;
    }

    /**
     * @param body
     * @param imConfig {"enterim_haveDiagId":{"dangqianDiag":"imInitDiagInfoByBeneficialId","newDiag":"xxx"}}
     * @return
     */
    private String getDiagBeen(String body, String imConfig) {
        if (StringUtil.isAnyEmpty(body,imConfig)){
            return "imInitDiagInfoByDiagId";
        }
        String beenName = "imInitDiagInfoByDiagId";
        JSONObject enterimConfig = null;
        JSONObject jsonObject = JsonUtil.parseObject(imConfig);
        JSONObject bodyJson = JsonUtil.parseObject(body);
        Long diagId = bodyJson.getLong("diagId");
        Long beneficialId = bodyJson.getLong("beneficialId");
        if (beneficialId != null){
            enterimConfig = jsonObject.getJSONObject("enterim_beneficialId");
        }else if (diagId != null){
            enterimConfig = jsonObject.getJSONObject("enterim_haveDiagId");
        }else if (bodyJson.containsKey("imSource")){
            enterimConfig = jsonObject.getJSONObject(bodyJson.getString("imSource"));
        }
        if (enterimConfig != null){
            beenName = enterimConfig.getString("dangqianDiag");
        }
        return beenName;
    }

    /**
     * 无单-进入问诊接口
     * 1、relationId获取订单 核心接口不可降级
     * 2、获取最新单 降级：最新单=当前单 开关front_doctor_patient_new_diag_switch
     * 3、构建返参 参看buildEnterDiagDetailDTO
     * @param relationIdLong
     * @param userPin
     * @param venderId
     * @return
     */
    @Override
    public EnterDiagDetailDTO enterDiagNoDiagId(Long relationIdLong, String userPin, Long venderId) {
        LogSDKUtil.addCountMonitorBusiness("com.jd.newnethp.diag.patient.center.service.core.diag.impl.NethpDiagInfoServiceImpl.enterDiag",
                "进入问诊_无单进入问诊_入参", null, userPin, "relationId,userPin,venderId", relationIdLong, userPin, venderId);
        logger.info("NethpDiagInfoServiceImpl-->enterDiag,userPin={},relationIdLong={}", userPin, relationIdLong);
        com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO nethpPatientRelation = imMessageExportRpc.getNethpPatientRelationId(relationIdLong);
        if(nethpPatientRelation == null || nethpPatientRelation.getDelpStatus() == null || nethpPatientRelation.getDelpStatus() != 1){
            EnterDiagDetailDTO enterDiagDetailDTO = new EnterDiagDetailDTO();
            enterDiagDetailDTO.setSessionStatus(0);
            return enterDiagDetailDTO;
        }
        if(!userPin.equals(nethpPatientRelation.getUserPin())){
            throw new BusinessException(AppBusinessErrorCode.INCONSISTENCY_BETWEEN_USERS_AND_PATIENTS_IN_THE_DIAG);
        }
        NethpDiagInfo detailDTO = getDPNewDiag(nethpPatientRelation, null);
        if (detailDTO == null || (detailDTO.getBusinessStatus() != null && detailDTO.getBusinessStatus() > 0)) {
            logger.info("NethpDiagInfoServiceImpl-->enterDiag,订单冻结中，不可进入im");
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
        List<String> sidList = getSidListUser(detailDTO);
        //构建前端返回值信息
        EnterDiagDetailDTO enterDiagDetailDTO = buildEnterDiagDetailDTO(detailDTO, nethpPatientRelation.getDelTimePatient(), venderId);
        enterDiagDetailDTO.setSidList(sidList);
        enterDiagDetailDTO.setSessionStatus(1);
        //清空未读
        //patientClearUnRead(detailDTO);
        LogSDKUtil.addCountMonitorBusiness("com.jd.newnethp.diag.patient.center.service.core.diag.impl.NethpDiagInfoServiceImpl.enterDiag",
                "进入问诊_无单进入问诊_结果", null, userPin,
                "relationId,resultDiagId,orderId,userPin,venderId,diagStu,diagType,sid,doctorPin",
                relationIdLong, enterDiagDetailDTO.getDiagId(), enterDiagDetailDTO.getOrderId(), userPin, venderId, enterDiagDetailDTO.getDiagStu(), enterDiagDetailDTO.getDiagType(), enterDiagDetailDTO.getSid(), enterDiagDetailDTO.getDoctorPin());
        return enterDiagDetailDTO;
    }

    @Override
    public NethpDiagInfo queryNethpDiagInfo(Long diagId, String userPin) {
        logger.info("NethpDiagInfoServiceImpl->queryNethpDiagInfo,diagId={},userPin={}", diagId, userPin);
        if (ObjectUtils.isEmpty(diagId)) {
            return null;
        }
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, userPin);
        if (result != null) {
            //交易问诊问诊单对象转患者中心问诊单对象工具
            NethpDiagInfo nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            logger.info("NethpDiagInfoServiceImpl->queryNethpDiagInfo->nethpDiagInfo={}", JsonUtil.toJSONString(nethpDiagInfo));
            return nethpDiagInfo;
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }


    /**
     * 获取问诊单信息
     *
     * @param diagId
     * @param userPin
     * @return
     */
    private NethpDiagInfo buildNethpDiagInfo(Long diagId, String userPin) {
        logger.info("NethpDiagInfoServiceImpl-->buildNethpDiagInfo,diagId={},userPin={}", diagId, userPin);
        if (ObjectUtils.isEmpty(diagId)) {
            return null;
        }
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, userPin);
        if (result != null) {
            //交易问诊问诊单对象转患者中心问诊单对象工具
            NethpDiagInfo nethpDiagInfo = NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            //logger.info("NethpDiagInfoServiceImpl-->getNethpDiagInfoByDiagId,nethpDiagInfo={}", JsonUtil.toJSONString(nethpDiagInfo));
            return nethpDiagInfo;
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 校验是否进入聊天页
     * @param diagId  问诊单id
     * @param diagInfo 问诊单信息
     */
    private void checkIsEnterDiag(Long diagId, NethpDiagInfo diagInfo) {
        //考虑到自动转诊，前端无法感知到，用户一直在IM页时，再次请求接口时候，这单没有医生信息，无法判断哪个医患关系，所以返回提示，
        if (diagInfo.getReceptionDoctorPin() == null && diagInfo.getDoctorPin() == null) {
            logger.info("NethpDiagInfoServiceImpl-->enterDiag,订单查询不到无法进入会话, diagId={}", diagId);
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
        Integer businessStatus = diagInfo.getBusinessStatus();
        if (businessStatus != null && businessStatus > 0) {
            logger.info("NethpDiagInfoServiceImpl-->enterDiag,订单冻结中，不可进入im, diagId={}，businessStatus={}", diagId, Integer.toBinaryString(businessStatus));
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
        Integer diagType = diagInfo.getDiagType();
        if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            logger.info("NethpDiagInfoServiceImpl-->enterDiag,加号订单，不可进入im, diagId={}，", diagId);
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
    }

    /**
     * 获取该用户所有的sid
     *
     * @param nethpDiagInfo
     * @return
     */
    private List<String> getSidListUser(NethpDiagInfo nethpDiagInfo) {
        List<String> sidList = new ArrayList<>();
        //因为单聊和群里要使用GID所有直接使用这个值去查询医患关系
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(nethpDiagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(nethpDiagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(nethpDiagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(nethpDiagInfo.getDiagType())) {

            sidList.add(nethpDiagInfo.getGid() != null ? nethpDiagInfo.getGid() : nethpDiagInfo.getSid());
            return sidList;
        }
        //有GID的直接用gid
        if (nethpDiagInfo.getGid() != null) {
            logger.info("zhangkai test-->gid -->{}", nethpDiagInfo.getGid());
            sidList.add(nethpDiagInfo.getGid());
            return sidList;
        }
        // @zhangkai317 不用考虑单号生产的会话了
        sidList.add(nethpDiagInfo.getSid());
        return sidList;
    }

    /**
     * 获取医患关系
     * //问题：当用户点击历史单时，有可能这单为旧的会话ID，所以无法通过现有数据（医患关系表仅仅支持sid查询，此时无法确定到该医患的最新sid）查询医患关系表，
     * //解决方案：查询该医患所有的sid集合，利用sid集合遍历查询医患关系，理论为集合最后一个为最新sid，所有正常情况下第一个即可匹配到。
     *
     * @param sids
     * @return
     */
    private PatientRelationBaseDTO getPatientRelationBaseDTO(List<String> sids) {
        PatientRelationBaseDTO nethpPatientRelation  = null;
        if (CollectionUtil.isEmpty(sids)) {
            return null;
        }
        Collections.reverse(sids);
        for (String sid : sids) {
            // 查询删除时间线、图文最后一单
            nethpPatientRelation = reportExportRpc.getPatientRelationBysid(sid);
            logger.info("NethpDiagInfoServiceImpl-->getNethpPatientRelation,sid={},nethpPatientRelation={}", sid, JsonUtil.toJSONString(nethpPatientRelation));
            if (nethpPatientRelation != null) {
                break;
            }
        }
        return nethpPatientRelation;
    }
    /**
     * 获取医患最新单
     *
     * @return
     */
    private NethpDiagInfo getDPNewDiag(com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO patientRelationBaseDTO, NethpDiagInfo currentDiagInfo) {

        if(patientRelationBaseDTO == null){
            return currentDiagInfo;
        }
        boolean getDpNewDiagSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "get_dp_new_diag_switch", true);
        if(getDpNewDiagSwitch){
            if(currentDiagInfo == null || !patientRelationBaseDTO.getDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getDiagId(), patientRelationBaseDTO.getUserPin());
                return NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            }
            return currentDiagInfo;
        }
        if(patientRelationBaseDTO.getPhoneDiagId() != null) {
            NethpDiagInfo raletionshipNewDiag = currentDiagInfo;
            if(currentDiagInfo == null || !patientRelationBaseDTO.getPhoneDiagId().equals(currentDiagInfo.getPlatformDiagId())) {
                //调交易系统接口获取订单信息
                com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getPhoneDiagId(), patientRelationBaseDTO.getUserPin());
                raletionshipNewDiag = NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            }
            if (raletionshipNewDiag != null && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(raletionshipNewDiag.getDiagnoseStatus()) &&
                    (CancelStatusEnum.DEFAULT.getCancelStatus().equals(raletionshipNewDiag.getCancelStatus()) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(raletionshipNewDiag.getCancelStatus()))) {
                //电话优先1
                return raletionshipNewDiag;
            }
        }
        if(patientRelationBaseDTO.getVideoDiagId() != null) {
            NethpDiagInfo raletionshipNewDiag = currentDiagInfo;
            if(currentDiagInfo == null || !patientRelationBaseDTO.getVideoDiagId().equals(currentDiagInfo.getPlatformDiagId())) {
                //调交易系统接口获取订单信息
                com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getVideoDiagId(), patientRelationBaseDTO.getUserPin());
                raletionshipNewDiag = NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            }

            if (raletionshipNewDiag != null && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(raletionshipNewDiag.getDiagnoseStatus()) &&
                    (CancelStatusEnum.DEFAULT.getCancelStatus().equals(raletionshipNewDiag.getCancelStatus()) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(raletionshipNewDiag.getCancelStatus()))) {
                //视频优先2
                return raletionshipNewDiag;
            }

        }
        if(patientRelationBaseDTO.getTextDiagId() != null) {
            if(currentDiagInfo == null || !patientRelationBaseDTO.getTextDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getTextDiagId(), patientRelationBaseDTO.getUserPin());
                return NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            } else {
                return currentDiagInfo;
            }
        }
        if(patientRelationBaseDTO.getDiagId() != null){
            if(currentDiagInfo == null || !patientRelationBaseDTO.getDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO result = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getDiagId(), patientRelationBaseDTO.getUserPin());
                return NethpDiagToTradeUtil.buildNethpDiagInfo(result);
            } else {
                return currentDiagInfo;
            }
        }
        return currentDiagInfo;
    }

    public static void main(String[] args) {
        com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO patientRelationBaseDTO = JsonUtil.parseObject(
                "{\n" +
                        "        \"businessFlag\":0,\n" +
                        "        \"created\":1673269130000,\n" +
                        "        \"delpStatus\":1,\n" +
                        "        \"departmentCode\":\"7300230\",\n" +
                        "        \"departmentName\":\"全科\",\n" +
                        "        \"diagId\":220488787698163,\n" +
                        "        \"doctorName\":\"测试zouyu11\",\n" +
                        "        \"doctorPin\":\"小鱼_zouy\",\n" +
                        "        \"doctorTitle\":\"主任医师\",\n" +
                        "        \"hospitalCode\":\"16211954401\",\n" +
                        "        \"hospitalName\":\"测试医院-互医很长很长很长很长医院名称很长医院名称很长医院名称很长医院名称很长医院名称很长\",\n" +
                        "        \"innerBusinessData\":\"{\\\"busScene\\\":68,\\\"diagId\\\":220488783065845,\\\"diagType\\\":30000,\\\"jdhLabelName\\\":\\\"京东医生\\\",\\\"realReceptionDoctorPin\\\":\\\"小鱼_zouy\\\",\\\"receptionDoctorPin\\\":\\\"小鱼_zouy\\\",\\\"sidStyle\\\":10,\\\"textDiagId\\\":220488783065845}\",\n" +
                        "        \"modified\":1673270365000,\n" +
                        "        \"patientBirthday\":725817600000,\n" +
                        "        \"patientId\":12565148551629,\n" +
                        "        \"patientName\":\"测试邹余四\",\n" +
                        "        \"patientSex\":2,\n" +
                        "        \"phoneDiagId\":220488787698163,\n" +
                        "        \"platformDoctorId\":311412132771,\n" +
                        "        \"relationId\":51270589074026,\n" +
                        "        \"sid\":\"1060002385804\",\n" +
                        "        \"sidStyle\":10,\n" +
                        "        \"textDiagId\":220488783065845,\n" +
                        "        \"userPin\":\"hyxinren117\"\n" +
                        "    }",
                com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO.class);
        NethpDiagInfo currentDiagInfo = new  NethpDiagInfo();
        currentDiagInfo.setPlatformDiagId(220488787698163L);
        getDPNewDiag1(patientRelationBaseDTO,currentDiagInfo);
    }

    /**
     * 获取医患最新单
     *
     * @return
     */
    private static NethpDiagInfo getDPNewDiag1(com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO patientRelationBaseDTO, NethpDiagInfo currentDiagInfo) {
        if(patientRelationBaseDTO == null){
            return currentDiagInfo;
        }
        if(patientRelationBaseDTO.getPhoneDiagId() != null) {
            if(currentDiagInfo == null || !patientRelationBaseDTO.getPhoneDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                System.out.println("电话");
            }
        }
        if(patientRelationBaseDTO.getVideoDiagId() != null) {
            if(currentDiagInfo == null || !patientRelationBaseDTO.getVideoDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                System.out.println("视频");
            }

        }
        if(patientRelationBaseDTO.getTextDiagId() != null) {
            if(currentDiagInfo == null || !patientRelationBaseDTO.getTextDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                System.out.println("图文");
            }
        }
        if(patientRelationBaseDTO.getDiagId() != null){
            if(currentDiagInfo == null || !patientRelationBaseDTO.getDiagId().equals(currentDiagInfo.getPlatformDiagId())){
                System.out.println("默认");
            }
        }
        return currentDiagInfo;
    }

    /**
     * 获取医患最新单
     *
     * @return
     */
    private Long getRelationShipNewDiag(PatientRelationBaseDTO nethpPatientRelation) {
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpPatientRelation={}", JsonUtil.toJSONString(nethpPatientRelation));
        if (nethpPatientRelation == null || nethpPatientRelation.getDiagId() == null) {
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
        NethpDiagInfo nethpDiagInfoPhone = buildNethpDiagInfo(nethpPatientRelation.getPhoneDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoPhone={}", JsonUtil.toJSONString(nethpDiagInfoPhone));
        if (isRelationShipNewDiag(nethpDiagInfoPhone)) {
            //电话优先1
            return nethpPatientRelation.getPhoneDiagId();
        }
        NethpDiagInfo nethpDiagInfoVideo = buildNethpDiagInfo(nethpPatientRelation.getVideoDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoVideo={}", JsonUtil.toJSONString(nethpDiagInfoVideo));
        if (isRelationShipNewDiag(nethpDiagInfoVideo)) {
            //视频优先2
            return nethpPatientRelation.getVideoDiagId();
        }
        NethpDiagInfo nethpDiagInfoText = buildNethpDiagInfo(nethpPatientRelation.getTextDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoText={}", JsonUtil.toJSONString(nethpDiagInfoText));
        return nethpDiagInfoText != null ? nethpPatientRelation.getTextDiagId() : nethpPatientRelation.getDiagId();
    }

    /**
     * 获取当前 问诊场景的 问诊id get the consultation id of the current consultation scene
     * @param nethpDiagInfo  nthDiagInfo
     * @return 需要获取当前问诊场景 问诊id
     */
    private boolean isRelationShipNewDiag(NethpDiagInfo nethpDiagInfo) {
        return nethpDiagInfo != null && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfo.getDiagnoseStatus()) &&
                (CancelStatusEnum.DEFAULT.getCancelStatus().equals(nethpDiagInfo.getCancelStatus()) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(nethpDiagInfo.getCancelStatus()));
    }

    /**
     * 构建EnterDiagDetailDTO
     * 1、医生信息 缓存query_doctor_detail_cache_switch
     * 2、设置会话相关字段 开关enter_diag_switch_config
     * 3、处理标为已读 开关enter_diag_switch_config
     * 4、查询诊中转诊信息 开关enter_diag_switch_config
     * 5、设置评价信息 开关enter_diag_switch_config
     * 6、发送药品弹窗 开关enter_diag_switch_config
     * 7、获取“权益包” 开关enter_diag_switch_config
     * @return
     */
    private EnterDiagDetailDTO buildEnterDiagDetailDTO(NethpDiagInfo diagInfo, Date delTimePatient, Long venderId) {
        venderId = diagInfo.getVenderId();
        //获取功能降级开关配置
        EnterDiagSwitchConfig enterDiagSwitchConfig = getEnterDiagSwitchConfig(diagInfo);
        //因为IM页暂时gid和sid不共存，所有在这里重写下sid返回给前端，和查询医患关系使用
        if (StringUtil.isNotBlank(diagInfo.getGid())) {
            diagInfo.setSid(diagInfo.getGid());
        }
        EnterDiagDetailDTO enterDiagDetailDTO = new EnterDiagDetailDTO();
        //控制 评价和 问诊状态的开关，默认是开
        setShowSwitch(enterDiagDetailDTO, "evaluation", 1);
        setShowSwitch(enterDiagDetailDTO, "diagStatus", 1);
        // 底部隐藏
        setShowSwitch(enterDiagDetailDTO, "footerStatus", 1);

        //公私域打通开关
        if (tenantCommon.enablePublicPrivateTenant()) {
            //设置医生信息 公私域打通需求 查医生信息用了主数据的新接口
            setDoctorInfoNew(enterDiagDetailDTO, diagInfo, venderId);
        } else {
            //设置医生信息
            setDoctorInfo(enterDiagDetailDTO, diagInfo, venderId);
        }

        //设置前端所需状态
        setDiagStu(enterDiagDetailDTO, diagInfo);
        enterDiagDetailDTO.setNewAfterDiag(OrderSourceEnum.AFTER_DIAG.getId().equals(diagInfo.getSubsystemDiagSource()));
        enterDiagDetailDTO.setHasTextUnFinished(getHasTextUnFinished(diagInfo));
        enterDiagDetailDTO.setDiagId(diagInfo.getPlatformDiagId());
        enterDiagDetailDTO.setOrderId(diagInfo.getOrderId());
        enterDiagDetailDTO.setAppointmentTime(diagInfo.getAppointmentTime());
        enterDiagDetailDTO.setAppointmentPhone(diagInfo.getAppointmentPhone());
        enterDiagDetailDTO.setCancelReasonCode(diagInfo.getCancelReasonCode());
        enterDiagDetailDTO.setSkuId(diagInfo.getReceptionSkuId() != null && diagInfo.getReceptionSkuId() >0 ? diagInfo.getReceptionSkuId() : diagInfo.getSkuId());
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.NEW_PRIVATE_DOCTOR.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())) {
            enterDiagDetailDTO.setEvaluatedStuInt(2);
            setShowSwitch(enterDiagDetailDTO, "evaluation", 2);
        } else {
            enterDiagDetailDTO.setEvaluatedStuInt(diagInfo.getEvaluatedInteger());
        }
        enterDiagDetailDTO.setHelpline(ConfigConstants.IM_SOA_HELPLINE);
        enterDiagDetailDTO.setDiagType(diagInfo.getDiagType());
        enterDiagDetailDTO.setReplyLimitNumbers(diagInfo.getReplyLimitNumbers());
        enterDiagDetailDTO.setParentDiagId(diagInfo.getParentDiagid());
        enterDiagDetailDTO.setPatientBirthday(diagInfo.getPatientBirthday());
        enterDiagDetailDTO.setOrderTime(diagInfo.getOrderTime());
        enterDiagDetailDTO.setPullHistoryNumber(50);
        enterDiagDetailDTO.setPatienName(diagInfo.getPatientName());
        enterDiagDetailDTO.setPatientId(diagInfo.getPatientId());
        enterDiagDetailDTO.setPatientSex(diagInfo.getPatientSex());
        enterDiagDetailDTO.setPatientPin(diagInfo.getUserPin());
        enterDiagDetailDTO.setPatientAgeString(DateUtils.birthdayToAge(diagInfo.getPatientBirthday(), diagInfo.getOrderTime()));
        enterDiagDetailDTO.setPatientPhone(diagInfo.getPatientPhone());

        //NPS提升赠送追问
        enterDiagDetailDTO.setDepartmentId(diagInfo.getReceptionFirstDepartmentCode() == null ? diagInfo.getFirstDepartmentCode() : diagInfo.getReceptionFirstDepartmentCode());
        enterDiagDetailDTO.setDepartmentName(diagInfo.getFirstDepartmentName());
        enterDiagDetailDTO.setSecondDepartId(diagInfo.getReceptionSecondDepartmentCode() == null ? diagInfo.getSecondDepartmentCode() : diagInfo.getReceptionSecondDepartmentCode());
        enterDiagDetailDTO.setSecondDepartName(diagInfo.getReceptionSecondDepartmentName());

        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
        if (innerBusinessData != null) {
            enterDiagDetailDTO.setBusinessScene(innerBusinessData.getBusinessScene());
            enterDiagDetailDTO.setAssistStatus(innerBusinessData.getAssistDiagAi());
            if (innerBusinessData.getBusinessScene() != null) {
                Boolean sceneConfig = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ConfigConstants.ENTER_DIAG_FOOTER_SHIELD_SCENE, innerBusinessData.getBusinessScene() + "");
                if (sceneConfig) {
                    setShowSwitch(enterDiagDetailDTO, "footerStatus", 2);
                }
                // 使用视频类型,腾讯,咚咚
                String useVideo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ConfigConstants.USE_VIDEO_SERVICE_TYPE, "");
                if (StringUtil.isNotBlank(useVideo)) {
                    JSONObject userVideoJson = JsonUtil.parseObject(useVideo);
                    Integer videoType = userVideoJson.getInteger(innerBusinessData.getBusinessScene() + "");
                    if (videoType != null) {
                        setShowSwitch(enterDiagDetailDTO, "useVideoType", videoType);
                    }
                }
                List<Integer> showTipsList = new ArrayList<>();
                showTipsList.add(innerBusinessData.getBusinessScene());
                enterDiagDetailDTO.setShowTips(showTipsList);
                //权益id
                FamilyServiceCardInnerData familyServiceCardInnerData = innerBusinessData.getFamilyServiceCardInnerData();
                if (familyServiceCardInnerData != null){
                    enterDiagDetailDTO.setBeneficialId(familyServiceCardInnerData.getBeneficialId());
                }
            }
        }
        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        if (overSeas) {
            enterDiagDetailDTO.setPatientAgeString(PatientAgeUtil.englishAgeString(diagInfo.getPatientBirthday(), diagInfo.getOrderTime()));
        }
        String businessData = diagInfo.getBusinessData();
        if (StringUtil.isNotBlank(businessData)) {
            Object teamId = JsonUtil.parseObject(businessData).get("teamId");
            enterDiagDetailDTO.setTeamId(teamId != null ? teamId.toString() : null);
        }
        enterDiagDetailDTO.setDiseaseDesc(diagInfo.getDiseaseDesc());
        String patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC;
        if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 1) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_MAN;
        } else if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 2) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_WOMAN;
        }
        if (diagInfo.getPatientId() == null) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_NO_PATIENT_PIC;
        }
        enterDiagDetailDTO.setPatientImag(patientImg);
        enterDiagDetailDTO.setTreatmetMessage(diagInfo.getTreatmentMessage());
        if (TenantTypeEnum.JD_RMRB.getCode().equals(diagInfo.getTenantType())) {
            enterDiagDetailDTO.setDoctorApp(DongDongAppIdEnum.DOCTOR_RMRB.getAppId());
            enterDiagDetailDTO.setPatientApp(DongDongAppIdEnum.PATIENT_RMRB.getAppId());
        } else {
            enterDiagDetailDTO.setDoctorApp(DongDongAppIdEnum.JD_DOCTOR.getAppId());
            enterDiagDetailDTO.setPatientApp(DongDongAppIdEnum.PATIENT.getAppId());
        }
        //此时已有医生信息和businessScene，根据医生职业和问诊类型，获取问诊类型展示内容
        enterDiagDetailDTO.setDiagTypeShowName(getDiagTypeShowName(enterDiagDetailDTO,diagInfo));
        TimeOut timeOut = getTimeOut(diagInfo);
        enterDiagDetailDTO.setTimeout(timeOut.timeOut);
        enterDiagDetailDTO.setTimeoutSecond(timeOut.timeOutSecond);
        Boolean needLoadOtherSid = true;
        // 判断是否是永久根据问诊单id产生会话id的订单（目前指药诊店bpin订单）,如果是药诊店bpin下单,，前端不需要加载医患之间其他的sid且直接返回当前问诊单信息即可
        if ((DiagTypeEnum.IMAGE_TEXT_DRUG_STORE_DIAG.getId().equals(diagInfo.getDiagType()) &&
                OrderSourceEnum.DRUG_STORE.getId().equals(diagInfo.getSubsystemDiagSource())) || DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())){
            needLoadOtherSid = false;
        }
        enterDiagDetailDTO.setNeedLoadOtherSid(needLoadOtherSid);
        enterDiagDetailDTO.setVenderId(diagInfo.getVenderId());
        enterDiagDetailDTO.setTenantType(diagInfo.getTenantType());
        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        BASE64Encoder encoder = new BASE64Encoder();
        String doctorPin = encoder.encode(doctorPinN.getBytes());
        enterDiagDetailDTO.setDoctorPin(doctorPin);
        //设置会话相关字段
        setSidDetail(enterDiagDetailDTO, diagInfo, delTimePatient, enterDiagSwitchConfig);
        Integer businessScene = 0;
        if (innerBusinessData != null && innerBusinessData.getBusinessScene() != null) {
            businessScene = innerBusinessData.getBusinessScene();
        }
        TransferApplyDTO transferApplyDTO = null;
        try {
            //排除一些场景
            boolean imButtenSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.IM_BUTTEN_TRANSFER_APPLY_SWITC, businessScene.toString(), false);
            //根据降级配置信息判断是否获取诊中转诊最新信息
            if (enterDiagSwitchConfig.getTransferApply() && !imButtenSwitch) {
                //查看诊中转诊最新信息
                transferApplyDTO = triageInfoServiceRpc.getTransferApplyByOrderIdAndUserPin(diagInfo.getUserPin(), diagInfo.getOrderId());
            }
        } catch (Throwable e) {
            logger.error("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,getTransferApplyByOrderIdAndUserPin error, but ignore", e);
        }
        if (transferApplyDTO != null) {
            enterDiagDetailDTO.setInterrogationReferralId(transferApplyDTO.getBillNo());
            Integer interrogationReferralStatus = 0;
            if (!HandleResultEnum.PENDING.getCode().equals(transferApplyDTO.getDisposeResult())) {
                if (transferApplyDTO.getResultCode() != null) {
                    interrogationReferralStatus = 1;
                } else {
                    interrogationReferralStatus = 2;
                }
            }
            enterDiagDetailDTO.setInterrogationReferralStatus(interrogationReferralStatus);
        }
        //根据降级配置信息判断是否获取“评价状态”
        if (enterDiagSwitchConfig.getEvaluation()) {
            //评价状态标记位
            setEvaluationInfo(enterDiagDetailDTO, diagInfo);
        }
        // 设置是否弹窗提示发送商品详情链接
        try {
            if (enterDiagSwitchConfig.getSendDrug()){
                configDrugInfo(diagInfo, enterDiagDetailDTO);
                if (innerBusinessData != null && innerBusinessData.getFamilyServiceCardInnerData() != null
                        && innerBusinessData.getFamilyServiceCardInnerData().getPackageId() != null) {
                    Long packageId = innerBusinessData.getFamilyServiceCardInnerData().getPackageId();
                    if(diagInfo.getBusinessData() != null) {
                        JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
                        //因为前端接受Long类型，过长的时候丢失数据，所以返回String类型
                        String servicePackageId = jsonObject.get("servicePackageId") != null ? jsonObject.get("servicePackageId").toString() : null;
                        enterDiagDetailDTO.setServicePackageId(servicePackageId);
                    }
                    enterDiagDetailDTO.setRightPackageId(packageId);
                    UserBeneficialPackageDTO userBeneficialPackageDTO = null;
                    //根据降级配置信息判断是否获取“权益包”
                    if (enterDiagSwitchConfig.getShowUserBeneficialPackage()) {
                        userBeneficialPackageDTO = userAccountForAppExportServiceRpc.queryFamilyDoctorBeneficialPackage(diagInfo.getUserPin(), packageId);
                    }
                    if (userBeneficialPackageDTO != null && CollectionUtil.isNotEmpty(userBeneficialPackageDTO.getUserBeneficialDetailDTOList())) {
                        List<BeneficialDetailDTO> userBeneficialDetailList = new ArrayList<>();
                        for (UserBeneficialDetailDTO userBeneficialDetailDTO : userBeneficialPackageDTO.getUserBeneficialDetailDTOList()) {
                            //家庭医生暂时只展示: 挂号剩余次数+名医问诊次数+极速视频问诊次数+极速电话问诊次数+电话问诊次数+视频问诊次数
                            if (BeneficialAttributeEnum.OUTPATIENT_DEPARTMENT_LUTONG.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())
                                    || BeneficialAttributeEnum.FAMOUS_REFERRAL.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())
                                    || BeneficialAttributeEnum.FAST_VIDEO.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())
                                    || BeneficialAttributeEnum.FAST_PHONE.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())
                                    || BeneficialAttributeEnum.VIDEO.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())
                                    || BeneficialAttributeEnum.PHONE.getCode().equals(userBeneficialDetailDTO.getBeneficialAttribute())) {
                                BeneficialDetailDTO beneficialDetailDTO = new BeneficialDetailDTO();
                                beneficialDetailDTO.setBeneficialId(userBeneficialDetailDTO.getBeneficialId());
                                beneficialDetailDTO.setBeneficialName(userBeneficialDetailDTO.getBeneficialName());
                                beneficialDetailDTO.setBeneficialAttribute(userBeneficialDetailDTO.getBeneficialAttribute());
                                beneficialDetailDTO.setResidueCount(userBeneficialDetailDTO.getResidueCount());
                                beneficialDetailDTO.setTotalCount(userBeneficialDetailDTO.getTotalCount());
                                userBeneficialDetailList.add(beneficialDetailDTO);
                            }

                        }
                        enterDiagDetailDTO.setTitleLabel(userBeneficialPackageDTO.getBeneficialProvider());
                        // 家庭医生试用版
                        if (BeneficialProviderEnum.ON_TRIAL.getCode().equals(userBeneficialPackageDTO.getBeneficialProvider())) {
                            logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO 试用生效时间 time={}", DateUtil.formatDate(userBeneficialPackageDTO.getEffectiveDate(), "yyyy-MM-dd HH:mm:ss"));
                            logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO 试用失效时间 time={}", DateUtil.formatDate(userBeneficialPackageDTO.getExpiryDate(), "yyyy-MM-dd HH:mm:ss"));
                            Long time = userBeneficialPackageDTO.getExpiryDate().getTime() - System.currentTimeMillis();
                            if (userBeneficialPackageDTO.getCurrentStatus() != 1 && userBeneficialPackageDTO.getCurrentStatus() != 2) {
                                time = 0L;
                            }
                            time = time > 0 ? time : 0L;
                            enterDiagDetailDTO.setRightsRemainingTime(time / 1000);
                            String skuRecommend = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.STRING_SERVICE_PACKAGE_SKU_RECOMMEND);
                            logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO skuRecommend config={}", skuRecommend);
                            Map<String, List<ServiceTypeMessageDTO>> skuRecommendDTOList = JsonUtil.parseObject(skuRecommend, new TypeReference<Map<String, List<ServiceTypeMessageDTO>>>() {
                            });

                            List<ServiceTypeMessageDTO> typeMessage = new ArrayList<>();
                            for (String key : skuRecommendDTOList.keySet()) {
                                if (Integer.valueOf(key).equals(userBeneficialPackageDTO.getBeneficialProvider())) {
                                    typeMessage = skuRecommendDTOList.get(key);
                                }
                            }
                            if (CollectionUtils.isNotEmpty(typeMessage)) {
                                List<String> skuList = new ArrayList<>();
                                for (ServiceTypeMessageDTO typeMessageDTO : typeMessage) {
                                    skuList.add(typeMessageDTO.getSku());
                                }
                                try {
                                    // 根据sku取价格
                                    logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO getRealPriceInfoList param={}", JsonUtil.toJSONStringWithDateFormat(skuList));
                                    Map<String, BigDecimal> priceMap = priceInfoServiceRpc.getRealPriceInfoList(skuList);
                                    logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO getRealPriceInfoList result={}", JsonUtil.toJSONStringWithDateFormat(priceMap));
                                    // 根据sku取商品信息
                                    logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO queryCommodityBaseList param={}", JsonUtil.toJSONStringWithDateFormat(skuList));
                                    Map<Long, Map<String, String>> skuInfoMap = commodityService.queryCommodityBaseList(skuList);
                                    logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO queryCommodityBaseList result={}", JsonUtil.toJSONStringWithDateFormat(skuInfoMap));
                                    for (ServiceTypeMessageDTO typeMessageDTO : typeMessage) {
                                        String sku = typeMessageDTO.getSku();
                                        BigDecimal price = priceMap.get(sku);
                                        if (price != null) {
                                            typeMessageDTO.setPrice(NumberUtil.format(price.doubleValue()));
                                        }
                                        Map<String, String> skuInfo = skuInfoMap.get(Long.valueOf(sku));
                                        if (org.apache.commons.collections4.MapUtils.isNotEmpty(skuInfo)) {
                                            String name = skuInfo.get(ProductBaseFieldEnum.NAME.getField());
                                            if (StringUtils.isNotBlank(name)) {
                                                typeMessageDTO.setSkuName(name);
                                            }

                                        }
                                    }
                                    // 设置家庭医生试用推荐列表
                                    enterDiagDetailDTO.setServiceTypeMessageDTOS(typeMessage);
                                } catch (Exception e) {
                                    logger.info("NethpDiagInfoServiceImpl--->buildEnterDiagDetailDTO 查询家庭医生试用sku失败！！skuList:{}", JsonUtil.toJSONString(skuList));
                                    logger.error("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,configDrugInfo error, but ignore", e);
                                }
                            }

                        }
                        enterDiagDetailDTO.setUserBeneficialDetailList(userBeneficialDetailList);
                        // 权益次数计算
                        BeneficialCountDTO beneficialCountDTO = this.getBeneficialCountDTO(userBeneficialDetailList);
                        enterDiagDetailDTO.setBeneficialCountDTO(beneficialCountDTO);
                    }
                }

            }
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.ENTERDIAG_SERVICE_SENDDRUG_ERROR, String.format("有单进入问诊发送商品异常,logId:%s,traceId:%s,diagId:%s，建议关闭前台ducc=enter_diag_switch_config",
                    MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),diagInfo.getPlatformDiagId()));
            logger.error("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,configDrugInfo error, but ignore", e);
        }

        // 蚂蚁慢病诊后 对话框设置
        if (com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.MA_YI_CHRONIC_DISEASE.getType().equals(innerBusinessData.getBusinessScene())) {
            openInputBox(diagInfo, enterDiagDetailDTO, 1);
        }

        // 添加私人医生 对话框设置
        if (DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())) {
            openInputBox(diagInfo, enterDiagDetailDTO, 2);
        }
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ConfigConstants.ENTER_DIAG_OPENINPUTBOX_MEMBER, "");
        if (StringUtil.isNotEmpty(stringConfig) && innerBusinessData.getBusinessScene() != null){
            JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
            if (jsonObject.containsKey(innerBusinessData.getBusinessScene().toString())){
                openInputBox(diagInfo, enterDiagDetailDTO, jsonObject.getInteger(innerBusinessData.getBusinessScene().toString()));
            }
        }
        Map<String, Object> param = new HashMap<>();
        param.put("diagInfo", diagInfo);
        param.put("enterDiagDetailDTO", enterDiagDetailDTO);
        Object vegaData = vegaService.executeScript(VegaScriptIdConstants.NHFENTERDIAGOPENINPUTBOX, param);
        JSONObject openInputBoxMap = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(vegaData));
        if(MapUtils.isNotEmpty(openInputBoxMap)){
            Integer openInputBox = openInputBoxMap.getInteger("openInputBox");
            if(openInputBox != null){
                enterDiagDetailDTO.setOpenInputBox(openInputBox);
            }
        }
        //先设置默认值
        enterDiagDetailDTO.setShowMedicationAdvice(false);
        logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,enterDiagDetailDTO={}", JsonUtil.toJSONString(enterDiagDetailDTO));
        return enterDiagDetailDTO;
    }

    /**
     * 从前端迁移过来的问诊类型，部分  todo
     */
    private String getDiagTypeShowName(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo){
        try{
            Integer professionTypeCode = enterDiagDetailDTO.getProfessionTypeCode();
            boolean isDoctor = professionTypeCode == null || Objects.equals(professionTypeCode, 1);

            // 私人医生
            try {
                if (DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(enterDiagDetailDTO.getDiagType()) || DiagTypeEnum.NEW_PRIVATE_DOCTO.getId().equals(enterDiagDetailDTO.getDiagType())
                        || (enterDiagDetailDTO.getBusinessScene() != null
                        && Arrays.asList(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(),
                        BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(),
                        BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(),
                        BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType()).contains(enterDiagDetailDTO.getBusinessScene()))){

//                    Tuple2<MemberInfoDTO,MemberInfoDTO> memberInfoDTOs = getPrivateMember(diagInfo);
//                    logger.info("PageSupportPrivateDoctorMessageShow memberInfoDTO:{}",JsonUtil.toJSONString(memberInfoDTOs));
//                    if(!Objects.isNull(memberInfoDTOs)){
                        // 权益私人医生
                        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), enterDiagDetailDTO.getBusinessScene())) { //496
                            return isDoctor ? "私人医生" : "会员服务";
                        }
                        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), enterDiagDetailDTO.getBusinessScene())) { //497
                            return isDoctor ? "私人医生-图文" : "会员服务-图文";
                        }
                        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), enterDiagDetailDTO.getBusinessScene())) { //498
                            return isDoctor ? "私人医生-电话" : "会员服务-电话";
                        }
                        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), enterDiagDetailDTO.getBusinessScene())) { //499
                            return isDoctor ? "私人医生-视频" : "会员服务-视频";
                        }
                        return isDoctor ? "私人医生" : "会员服务";
//                    }
                }
            } catch (Throwable t){
                logger.error("NethpDiagInfoServiceImpl -> getDiagTypeShowName 私人医生服务顶部名称 error, diagId={}", diagInfo.getPlatformDiagId(), t);
            }

            //问诊单类型
            if (DiagTypeEnum.PHONE.getId().equals(enterDiagDetailDTO.getDiagType())){
                if(isDoctor){
                    return "电话问诊";
                }else{
                    return "电话咨询";
                }
            }
            if (DiagTypeEnum.VIDEO.getId().equals(enterDiagDetailDTO.getDiagType())){
                if(isDoctor){
                    return "视频问诊";
                }else{
                    return "视频咨询";
                }
            }
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(enterDiagDetailDTO.getDiagType())){
                return "专家团队";
            }

            //配置的场景值和问诊类型
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ConfigConstants.ENTER_DIAG_DIAGTYPE_SHOWNAME, "");
            JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
            //场景值
            JSONObject businessSceneJsonObj = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject.get("businessScene")));
            String showName = businessSceneJsonObj.getString(enterDiagDetailDTO.getBusinessScene().toString());
            if (StringUtil.isNotBlank(showName)){
                return showName;
            }
            //问诊类型
            JSONObject diagTypeJsonObj = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject.get("diagType")));
            String diagTypeShowName = diagTypeJsonObj.getString(enterDiagDetailDTO.getDiagType().toString());
            if (StringUtil.isNotBlank(diagTypeShowName)){
                return diagTypeShowName;
            }
        } catch (Throwable t){
            logger.error("NethpDiagInfoServiceImpl -> getDiagTypeShowName error, diagId={}", diagInfo.getPlatformDiagId(), t);
        }

        return "";
    }

    /**
     * 查私人医生服务（只查新私人医生服务）
     * @param diagInfo
     * @return
     */
    private Tuple2<MemberInfoDTO,MemberInfoDTO> getPrivateMember(NethpDiagInfo diagInfo){

        if(diagInfo.getPatientId() == null){
            return  null;
        }
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setPatientPin(diagInfo.getUserPin());
        memberInfoQueryDTO.setPatientId(diagInfo.getPatientId());

        Long doctorId = diagInfo.getReceptionDoctorId() == null ? diagInfo.getDoctorId() : diagInfo.getReceptionDoctorId();
//        Long doctorId = diagInfo.getDoctorId();
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setQueryType(4);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));

        //查私人医生服务
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        logger.info("NethpDiagInfoServiceImpl memberInfoDTOS:{}", JsonUtil.toJSONString(memberInfoDTOS));
        if(org.springframework.util.CollectionUtils.isEmpty(memberInfoDTOS)){
            return null;
        }

        //服务上的患者是否删除
        PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(diagInfo.getUserPin(), diagInfo.getPatientId());
        logger.info("NethpDiagInfoServiceImpl patientBaseInfoDTO:{}", JsonUtil.toJSONString(patientBaseInfoDTO));
        if(patientBaseInfoDTO == null){
            return null;
        }


        Date nowDate = new Date();
        List<MemberInfoDTO> oldList = memberInfoDTOS.stream().filter(memberInfoDTO -> {
            Date memberStartTime = memberInfoDTO.getMemberStartTime();
            Date memberEndTime = memberInfoDTO.getMemberEndTime();
            boolean memberEndTimeBeforeNowDate = TimeUtil.isTimeBetweenAppointTime(nowDate,memberStartTime,memberEndTime);
            return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1 && memberInfoDTO.getMemberType() == 2;
        }).collect(Collectors.toList());
        // 新私人医生
        List<MemberInfoDTO> newList = memberInfoDTOS.stream().filter(memberInfoDTO -> {
            Date memberStartTime = memberInfoDTO.getMemberStartTime();
            Date memberEndTime = memberInfoDTO.getMemberEndTime();
            boolean memberEndTimeBeforeNowDate = TimeUtil.isTimeBetweenAppointTime(nowDate,memberStartTime,memberEndTime);
            return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1 && memberInfoDTO.getMemberType() == 4;
        }).collect(Collectors.toList());

        Tuple2<MemberInfoDTO,MemberInfoDTO> tuple2 = new Tuple2<>(
                CollectionUtil.isNotEmpty(oldList) ? oldList.get(0) : null,
                CollectionUtil.isNotEmpty(newList) ? newList.get(0) : null);
        return tuple2;
    }

    /**
     * 设置对话框是否打开或者关闭
     *
     * @param diagInfo
     * @param enterDiagDetailDTO
     * @param memberType
     */
    private void openInputBox(NethpDiagInfo diagInfo, EnterDiagDetailDTO enterDiagDetailDTO, Integer memberType) {
        MemberInfoDTO memberInfoDTO = new MemberInfoDTO();
        memberInfoDTO.setDiagId(diagInfo.getPlatformDiagId());
        memberInfoDTO.setPatientPin(diagInfo.getUserPin());
        //  2是私人医生复诊权益类型
        memberInfoDTO.setMemberType(memberType);
        MemberInfoDTO result = null;
        try {
            result = rightsPackageService.queryByPatientPinAndDiagIdAndType(memberInfoDTO);
        } catch (Throwable e) {
            logger.error("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,queryByPatientPinAndDiagIdAndType,error", e);
        }
        if (result != null && result.getMemberEndTime() != null) {
            if (DateUtil.compareDate(result.getMemberEndTime(), new Date()) == 1) {
                enterDiagDetailDTO.setOpenInputBox(1);
                setShowSwich(enterDiagDetailDTO, "diagStatus", 2);
                enterDiagDetailDTO.setMemberEndTimeOut((result.getMemberEndTime().getTime() - System.currentTimeMillis()) / 1000);
            } else {
                enterDiagDetailDTO.setMemberEndTimeOut(0L);
            }
        }
        if (result != null && DateUtil.compareDate(result.getMemberEndTime(), new Date()) == 1) {
            enterDiagDetailDTO.setOpenInputBox(1);
        }
    }

    /**
     * 设置是否展示的开关详见进入问诊cf中的showSwichMap字段释义
     * https://cf.jd.com/pages/viewpage.action?pageId=147958407
     *
     * @param enterDiagDetailDTO
     * @param key
     * @param status
     * @return
     */
    private void setShowSwich(EnterDiagDetailDTO enterDiagDetailDTO, String key, Integer status) {
        Map<String, Integer> swichMap = enterDiagDetailDTO.getShowSwichMap();
        if (swichMap == null) {
            //定长map
            swichMap = new HashMap<>(64);
            enterDiagDetailDTO.setShowSwichMap(swichMap);
        }
        swichMap.put(key, status);
    }

    /**
     * 计算权益次数
     * <p>
     * 99999 99999，剩余次数：-1，不显示角标，显示按钮
     * 99999 0，剩余次数：-1，不显示角标，显示按钮
     * 99999 1，剩余次数：1，显示角标和按钮
     * 1 0，剩余次数：1，显示角标和按钮
     * 1 1，剩余次数：2，显示角标和按钮
     * 0 0，剩余次数：0，不显示按钮
     *
     * @param userBeneficialDetailList 权益包内权益列表
     * @return
     */
    private BeneficialCountDTO getBeneficialCountDTO(List<BeneficialDetailDTO> userBeneficialDetailList) {
        BeneficialCountDTO beneficialCountDTO = new BeneficialCountDTO();
        if (CollectionUtil.isNotEmpty(userBeneficialDetailList)) {
            Map<Integer, Integer> beneficialResidueMap = new HashMap<>();
            for (BeneficialDetailDTO beneficialDetailDTO : userBeneficialDetailList) {
                if (beneficialDetailDTO == null || beneficialDetailDTO.getResidueCount() == null) {
                    continue;
                }
                // 将不限次数（-1)次，换成（99999）次
                Integer residueCount = beneficialDetailDTO.getResidueCount() == -1 ? 99999 : beneficialDetailDTO.getResidueCount();
                beneficialResidueMap.put(beneficialDetailDTO.getBeneficialAttribute(), residueCount);
            }

            // 极速视频剩余次数
            Integer fastVideoResidueCount = beneficialResidueMap.get(BeneficialAttributeEnum.FAST_VIDEO.getCode());
            fastVideoResidueCount = fastVideoResidueCount == null ? 0 : fastVideoResidueCount;
            // 极速电话剩余次数
            Integer fastPhoneResidueCount = beneficialResidueMap.get(BeneficialAttributeEnum.FAST_PHONE.getCode());
            fastPhoneResidueCount = fastPhoneResidueCount == null ? 0 : fastPhoneResidueCount;
            // 预约视频剩余次数
            Integer videoResidueCount = beneficialResidueMap.get(BeneficialAttributeEnum.VIDEO.getCode());
            videoResidueCount = videoResidueCount == null ? 0 : videoResidueCount;
            // 预约电话剩余次数
            Integer phoneResidueCount = beneficialResidueMap.get(BeneficialAttributeEnum.PHONE.getCode());
            phoneResidueCount = phoneResidueCount == null ? 0 : phoneResidueCount;

            // 极速视频+极速电话次数
            Integer allVideosCount = fastVideoResidueCount + videoResidueCount;
            if (allVideosCount == 99999 || allVideosCount == 2 * 99999) {
                allVideosCount = -1;
            }
            allVideosCount = allVideosCount > 99999 ? allVideosCount - 99999 : allVideosCount;

            // 预约视频+预约电话次数
            Integer allPhonesCount = fastPhoneResidueCount + phoneResidueCount;
            if (allPhonesCount == 99999 || allPhonesCount == 2 * 99999) {
                allPhonesCount = -1;
            }
            allPhonesCount = allPhonesCount > 99999 ? allPhonesCount - 99999 : allPhonesCount;

            beneficialCountDTO.setVideosCount(allVideosCount);
            beneficialCountDTO.setPhonesCount(allPhonesCount);
        } else {
            beneficialCountDTO.setVideosCount(0);
            beneficialCountDTO.setPhonesCount(0);
        }
        logger.info("NethpDiagInfoServiceImpl-->getBeneficialCountDTO,result={}", JsonUtil.toJSONString(beneficialCountDTO));
        return beneficialCountDTO;
    }

    /**
     * Method configDrugInfo
     * 在患者进入问诊时根据条件弹窗提示可以发送商品链接
     * 1、图文问诊-快速提问 和 图文问诊-京医速诊
     * 2、问诊单状态为正在进行中（已接诊 & 未取消）
     * 3、未弹过窗
     *
     * @param diagInfoDTO        of type NethpDiagInfo
     * @param enterDiagDetailDTO of type EnterDiagDetailDTO
     */
    private void configDrugInfo(NethpDiagInfo diagInfoDTO, EnterDiagDetailDTO enterDiagDetailDTO) {

        // 判断问诊单类型 处理急速问诊：图文问诊-快速提问 和 图文问诊-京医速诊
        if (!DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfoDTO.getDiagType()) &&
                !DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId().equals(diagInfoDTO.getDiagType())) {
            logger.info("NethpDiagInfoServiceImpl-->configDrugInfo,非图文问诊-快速提问 和 图文问诊-京医速诊，不做处理");
            return;
        }
        // 判断是否正在进行 处理：问诊单状态为 2 取消状态不等于 41 42
        boolean isDiagIng = DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus());
        boolean isNotCanceled = !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus()) &&
                !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus());
        if (!isDiagIng || !isNotCanceled) {
            logger.info("NethpDiagInfoServiceImpl-->configDrugInfo,非正在进行,不做处理,isDiagIng:{},isNotCanceled:{}", isDiagIng, isNotCanceled);
            return;
        }

        // 校验参数
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            logger.error("NethpDiagInfoServiceImpl-->configDrugInfo,转换InnerBusinessData出错");
        }
        if (innerBusinessData == null ||
                innerBusinessData.getDrugCommodityInfoInnerData() == null ||
                StringUtil.hasBlank(innerBusinessData.getDrugCommodityInfoInnerData().getSkuName(), innerBusinessData.getDrugCommodityInfoInnerData().getMainImagePath())) {
            logger.info("NethpDiagInfoServiceImpl-->configDrugInfo,drugCommodityInfoInnerData无数据,不做处理");
            return;
        }

        // 是否发送过
        Boolean whetherDrugInfoCardSendSuccess = imService.whetherDrugInfoCardSendSuccess(diagInfoDTO.getPlatformDiagId());
        if (Boolean.FALSE.equals(whetherDrugInfoCardSendSuccess)) {
            DrugInfo drugInfo = new DrugInfo();
            drugInfo.setSkuName(innerBusinessData.getDrugCommodityInfoInnerData().getSkuName());
            drugInfo.setShowInfoCard(Boolean.TRUE);
            drugInfo.setMedicalRecordsUrl(String.format("https://item.yiyaojd.com/%s.html", innerBusinessData.getDrugCommodityInfoInnerData().getSkudId()));
            drugInfo.setMainImagePath(innerBusinessData.getDrugCommodityInfoInnerData().getMainImagePath());
            //前端需要skuid
            drugInfo.setSkudId(innerBusinessData.getDrugCommodityInfoInnerData().getSkudId());
            enterDiagDetailDTO.setDrugInfo(drugInfo);
        }
    }


    /**
     * 获取timeout时间
     *
     * @return
     */
    private TimeOut getTimeOut(NethpDiagInfo diagInfo) {
        TimeOut time = new TimeOut();

        Long timeout = -1L;
        Long timeOutSecond = -1L;
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())) {
            time.timeOut = timeout;
            time.timeOutSecond = timeOutSecond;
            return time;
        }
        //待接诊时，在进入问诊这里只可能是普通图文、云DTP。因为快速之类的待接诊时肯定是进入假页面,诊后为限次问诊单，所以不需要此字段
        if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
            //计算待接诊等待时间, 最大等待时间3天
            timeout = TimeOutUtil.calPastMin(diagInfo.getPayTime(), ConfigConstants.MAX_WATING_DAY);
            timeOutSecond = TimeOutUtil.calPastMinSecond(diagInfo.getPayTime(), ConfigConstants.MAX_WATING_DAY);
        } else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
            //问诊中
            Integer times = diagInfo.getDiagLimitTimes();
            if (times != null) {
                timeout = TimeOutUtil.calDownMin(diagInfo.getDiagnoseStartTime(), times);
                timeOutSecond = TimeOutUtil.calDownMinSecond(diagInfo.getDiagnoseStartTime(), times);
            } else {
                com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = diagInfo.getInnerBusinessData() != null ? JsonUtil.parseObject(diagInfo.getInnerBusinessData(), com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData.class) : null;
                //如果支持延诊的，需要查询延诊时间
                boolean checkDelayDiag = DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId().equals(diagInfo.getDiagType())
                        || (DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfo.getDiagType()) && innerBusinessData != null
                        && FastDiagOrderSceneEnum.PLUS.getType().equals(innerBusinessData.getFastDiagOrderScene()))
                        || (innerBusinessData != null && com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.REPORT.getType().equals(innerBusinessData.getBusinessScene()));
                //计算问诊持续时间，全职医生问诊类型动态获取，快速提问1天, 最大等待时间3天
                if (checkDelayDiag) {
                    //截止时间线
                    long limitTime = getFullTimeDoctorLimitTime(diagInfo);
                    long nowTime = System.currentTimeMillis();
                    timeout = (limitTime - nowTime) / (60 * 1000);
                    timeOutSecond = (limitTime - nowTime) / (1000);
                } else if (DiagCheckUtil.checkExtremeSpeedDiag(diagInfo.getDiagType())) {
                    timeout = TimeOutUtil.calPastMin(diagInfo.getDiagnoseStartTime(), ConfigConstants.MAX_DOCACCEPT_DAY_QUICKLY_DIAG);
                    timeOutSecond = TimeOutUtil.calPastMinSecond(diagInfo.getDiagnoseStartTime(), ConfigConstants.MAX_DOCACCEPT_DAY_QUICKLY_DIAG);
                } else {
                    timeout = TimeOutUtil.calPastMin(diagInfo.getDiagnoseStartTime(), ConfigConstants.MAX_DOCACCEPT_DAY);
                    timeOutSecond = TimeOutUtil.calPastMinSecond(diagInfo.getDiagnoseStartTime(), ConfigConstants.MAX_DOCACCEPT_DAY);
                }
            }
        }

        //视频问诊超时时间为预约时间后一天
        if (DiagTypeEnum.VIDEO.getId().equals(diagInfo.getDiagType())
                && !DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
            Integer diagLimitTimes = diagInfo.getDiagLimitTimes() == null ? ConfigConstants.MAX_WATING_DAY * 24 * 60 : diagInfo.getDiagLimitTimes();
            //timeout = TimeOutUtil.calPastMin(diagInfo.getAppointmentTime(), ConfigConstants.MAX_WATING_DAY);
            //timeOutSecond = TimeOutUtil.calPastMinSecond(diagInfo.getAppointmentTime(), ConfigConstants.MAX_WATING_DAY);
            //预约结束时间
            InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
            Integer telephoneServiceLength = innerBusinessDataInfo != null && innerBusinessDataInfo.getTelephoneServiceLength() != null ? innerBusinessDataInfo.getTelephoneServiceLength() : 15 * 60;
            Date appointmentEndTime = DateUtil.addSeconds(diagInfo.getAppointmentTime(), telephoneServiceLength);
            timeout = TimeOutUtil.calDownMin(appointmentEndTime, diagLimitTimes);
            timeOutSecond = TimeOutUtil.calDownMinSecond(appointmentEndTime, diagLimitTimes);
        }
        //电话问诊超时时间为预约时间开始计算
        if (DiagTypeEnum.PHONE.getId().equals(diagInfo.getDiagType())
                && !DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
            Integer diagLimitTimes = diagInfo.getDiagLimitTimes() == null ? ConfigConstants.MAX_WATING_DAY * 24 * 60 : diagInfo.getDiagLimitTimes();
            //预约结束时间
            InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
            Integer telephoneServiceLength = innerBusinessDataInfo != null && innerBusinessDataInfo.getTelephoneServiceLength() != null ? innerBusinessDataInfo.getTelephoneServiceLength() : 15 * 60;
            Date appointmentEndTime = DateUtil.addSeconds(diagInfo.getAppointmentTime(), telephoneServiceLength);
            timeout = TimeOutUtil.calDownMin(appointmentEndTime, diagLimitTimes);
            timeOutSecond = TimeOutUtil.calDownMinSecond(appointmentEndTime, diagLimitTimes);
        }
        time.timeOut = timeout;
        time.timeOutSecond = timeOutSecond;
        return time;
    }

    /**
     * 获取全职医生问诊的问诊截止时间
     * 获取延诊，不存在延诊时，以接诊时间 + 15 分钟
     *
     * @return 问诊截止时间毫秒值
     */
    private long getFullTimeDoctorLimitTime(NethpDiagInfo diagInfo) {
        String doctorPin = diagInfo.getReceptionAssistantDoctorPin();
        if (StringUtil.isEmpty(doctorPin)) {
            doctorPin = diagInfo.getReceptionDoctorPin();
        }
        DelayDiagDTO delayDiagDTO = delayDiagExportRpc.queryNewDelayDiag(diagInfo.getUserPin(), doctorPin, diagInfo.getPlatformDiagId());
        if (delayDiagDTO == null) {
            Date startTime = diagInfo.getDiagnoseStartTime();
            if (startTime != null) {
                com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = diagInfo.getInnerBusinessData() != null ? JsonUtil.parseObject(diagInfo.getInnerBusinessData(), com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData.class) : null;
                if (DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId().equals(diagInfo.getDiagType())) {
                    return startTime.getTime() + (15 * 60 * 1000);
                } else if (DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfo.getDiagType()) && innerBusinessData != null
                        && FastDiagOrderSceneEnum.PLUS.getType().equals(innerBusinessData.getFastDiagOrderScene())) {
                    return startTime.getTime() + (30 * 60 * 1000);
                } else if (innerBusinessData != null && com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.REPORT.getType().equals(innerBusinessData.getBusinessScene())) {
                    return startTime.getTime() + (20 * 60 * 1000);
                }
            }
            logger.error("NethpDiagInfoServiceImpl-->getFullTimeDoctorLimitTime getDiagnoseStartTime is empty");
            return -1;
        } else {
            Date endTime = delayDiagDTO.getEndTime();
            return endTime.getTime();
        }
    }

    /**
     * 是否存在进行中的图文类问诊单-客户端利用该字段判断在IM页发送消息时是否携带diagId来区分是否使用了免费咨询包
     *
     * @param diagInfo
     * @return
     */
    private boolean getHasTextUnFinished(NethpDiagInfo diagInfo) {
        //因为单聊和群聊不锁定输入框，再次说话的时候就重新下单了，这时候前端靠这个字段判断发送消息体里面是否带diagid，所有这里强制返回true
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
            return true;
        }
        //是否存在进行中的图文类问诊单-客户端利用该字段判断在IM页发送消息时是否携带diagId来区分是否使用了免费咨询包
        // 如果是诊后新流程，则默认认为是无单，发消息不需要携带diagId
        boolean hasTextUnFinished = !OrderSourceEnum.AFTER_DIAG.getId().equals(diagInfo.getSubsystemDiagSource())
                && (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())
                || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus()))
                && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())
                && !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus());
        logger.info("NethpDiagInfoServiceImpl->getHasTextUnFinished,hasTextUnFinished={}", hasTextUnFinished);
        return hasTextUnFinished;
    }


    private class TimeOut {
        /**
         * 超时（分钟）
         */
        long timeOut;
        /**
         * 超时（秒）
         */
        long timeOutSecond;
    }

    /**
     * 设置是否展示的开关详见进入问诊cf中的showSwichMap字段释义
     * https://cf.jd.com/pages/viewpage.action?pageId=147958407
     *
     * @param enterDiagDetailDTO
     * @param key
     * @param status
     * @return
     */
    private void setShowSwitch(EnterDiagDetailDTO enterDiagDetailDTO, String key, Integer status) {
        Map<String, Integer> swichMap = enterDiagDetailDTO.getShowSwichMap();
        if (swichMap == null) {
            //定长map
            swichMap = new HashMap<>(64);
            enterDiagDetailDTO.setShowSwichMap(swichMap);
        }
        swichMap.put(key, status);
    }

    /**
     * 进入问诊-获取功能降级开关
     *
     * @return
     * @param diagInfo
     */
    private EnterDiagSwitchConfig getEnterDiagSwitchConfig(NethpDiagInfo diagInfo) {
        String switchConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ConfigConstants.ENTER_DIAG_SWITCH_CONFIG, "{}");
        EnterDiagSwitchConfig enterDiagSwitchConfig = new EnterDiagSwitchConfig();
        try {
            enterDiagSwitchConfig = JsonUtil.parseObject(switchConfig, EnterDiagSwitchConfig.class);
            String simpleKey = diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getBusinessScene() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessScene().toString() : diagInfo.getDiagType().toString();
            boolean b = grayscaleService.simpleGrayscale(GrayscaleConstants.ENTERDIAG_ENTERDIAGSWITCHCONFIG_SWITCH, simpleKey, false);
            if (b){
                //命中=启用降级方案
                enterDiagSwitchConfig.setTransferApply(false);
                enterDiagSwitchConfig.setSettingTimeLimit(false);
                enterDiagSwitchConfig.setEvaluation(false);
                enterDiagSwitchConfig.setShowUserBeneficialPackage(false);
                enterDiagSwitchConfig.setShowMedicationAdvice(false);
                enterDiagSwitchConfig.setSettingDiagEnhance(false);
                enterDiagSwitchConfig.setShowInspection(false);
                enterDiagSwitchConfig.setMarkPatientRead(false);
                enterDiagSwitchConfig.setSendDrug(false);
            }
        } catch (Exception e) {
            logger.error("NethpDiagInfoServiceImpl-->getEnterDiagHaveDiagIdSwitchConfig--> error:{}", e.getMessage());
        }
        return enterDiagSwitchConfig;
    }

    /**
     * 设置医生信息 公私域打通需求 查医生信息用了主数据的新接口
     */
    private void setDoctorInfoNew(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo, Long venderId) {

        String doctorPin = "";
        Long doctorId = null;
        if(diagInfo.getReceptionDoctorPin() != null) {
            doctorPin = diagInfo.getReceptionDoctorPin();
            doctorId = diagInfo.getReceptionDoctorId();
        }else{
            doctorPin = diagInfo.getDoctorPin();
            doctorId = diagInfo.getDoctorId();
        }
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
        //公域用新接口  兼容注销的医生查询，私域的还走老逻辑
        if(venderId == null || VenderIdEnum.JINGDONG.getId().equals(venderId)){
            DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
            clientParam.setDoctorId(doctorId);
            clientParam.setTenantId(diagInfo.getTenantType());
            clientParam.setStatus(-1);
            doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(clientParam);
            if(doctorInfoDetailClientDTO != null){
                enterDiagDetailDTO.setDoctorStatus(doctorInfoDetailClientDTO.getStatus());
            }
        }else {
            DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
            clientParam.setDoctorPin(doctorPin);
            clientParam.setTenantId(diagInfo.getTenantType());
            doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocPin(clientParam);
        }
        //如果非公域的，都通过私域接口查询医生信息，因为公域,[医生信息依据端走]
        if (venderId != null && !VenderIdEnum.JINGDONG.getId().equals(venderId) && doctorInfoDetailClientDTO == null) {
            setPriDoctorInfo(enterDiagDetailDTO, diagInfo, venderId);
            return;
        }

        if (doctorInfoDetailClientDTO == null) {
            logger.warn("NethpDiagInfoServiceImpl-->enterDiag|doctorDiagDTO is null, throw {}", AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
            throw new BusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
        }

        Integer isHasService = 0;
        List<DoctorServiceInfoClientDTO> DoctorServiceInfoClientDTOList = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isNotEmpty(DoctorServiceInfoClientDTOList)) {
            for (DoctorServiceInfoClientDTO doctorServiceInfoClientDTO : DoctorServiceInfoClientDTOList) {
                //若是诊后管理添加普通图文价格,因为诊后三次免费问诊之后需要展示该医生的普通问题的价格
                if (BusinessTypeEnum.AFTER_IMAGE_TEXT.getType().equals(diagInfo.getBusinessType())) {
                    if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceInfoClientDTO.getServiceTypeId()) && BusinessTypeEnum.COMMON.getType().equals(doctorServiceInfoClientDTO.getBusinessTypeId())) {
                        enterDiagDetailDTO.setPrice(doctorServiceInfoClientDTO.getJdPrice());
                        enterDiagDetailDTO.setCommonDiagSkuId(doctorServiceInfoClientDTO.getSkuId());
                    }
                }
                if (diagInfo.getBusinessType().equals(doctorServiceInfoClientDTO.getBusinessTypeId())) {
                    isHasService = 1;
                }
            }
        }
        List<ProfessionInfoClientDTO> professionInfoClientDTOS = doctorInfoDetailClientDTO.getProfessionInfoList();

        if (CollectionUtil.isNotEmpty(professionInfoClientDTOS)) {
            ProfessionInfoClientDTO professionInfoClientDTO = professionInfoClientDTOS.get(0);
            enterDiagDetailDTO.setProfessionType(professionInfoClientDTO.getProfessionName());
            enterDiagDetailDTO.setProfessionTypeCode(professionInfoClientDTO.getProfessionType());
        }

        enterDiagDetailDTO.setLandline(doctorInfoDetailClientDTO.getLandline());
        enterDiagDetailDTO.setIsHasService(isHasService);
        enterDiagDetailDTO.setDoctorName(doctorInfoDetailClientDTO.getDoctorName());
        enterDiagDetailDTO.setDoctorId(doctorInfoDetailClientDTO.getDoctorId());
        enterDiagDetailDTO.setDoctorGoodAt(doctorInfoDetailClientDTO.getDoctorGoodAt());
        enterDiagDetailDTO.setDoctorTitleName(doctorInfoDetailClientDTO.getDoctorTitleName());
        enterDiagDetailDTO.setHospitalGradeName(doctorInfoDetailClientDTO.getHospitalGradeName());
        enterDiagDetailDTO.setHospitalName(doctorInfoDetailClientDTO.getHospitalName());
        enterDiagDetailDTO.setReceptionAssistantDoctorPin(diagInfo.getReceptionAssistantDoctorPin());
        String departmentName;
        //购药开方的问诊单类型，只返回一级科室
        if (DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId().equals(diagInfo.getDiagType())) {
            departmentName = doctorInfoDetailClientDTO.getDepartmentName();
        } else {
            departmentName = doctorInfoDetailClientDTO.getSecondDepartName() != null ? doctorInfoDetailClientDTO.getSecondDepartName() : doctorInfoDetailClientDTO.getDepartmentName();
        }
        enterDiagDetailDTO.setDoctorDepartmentName(departmentName);
        enterDiagDetailDTO.setDoctorImag(doctorInfoDetailClientDTO.getDoctorHeadPic());

        com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData.class);
        boolean overSeas = com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        if (overSeas) {
            Long skuId = diagInfo.getReceptionSkuId() != null ? diagInfo.getReceptionSkuId() : diagInfo.getSkuId();
            DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(skuId);
            if (doctorEnglishInfoEnum != null) {
                enterDiagDetailDTO.setDoctorName(doctorEnglishInfoEnum.getDoctorName());
                //enterDiagDetailDTO.setDoctorGoodAt(doctorDetail.getDoctorGoodAt());
                enterDiagDetailDTO.setDoctorTitleName(doctorEnglishInfoEnum.getDoctorTitle());
                enterDiagDetailDTO.setHospitalGradeName(doctorEnglishInfoEnum.getHospitalLevel());
                enterDiagDetailDTO.setHospitalName(doctorEnglishInfoEnum.getHospitalName());
                enterDiagDetailDTO.setDoctorDepartmentName(doctorEnglishInfoEnum.getDoctorDept());
            }
        }
        enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + " " + enterDiagDetailDTO.getDoctorDepartmentName());
        if (BusinessConstants.RECOMMENDED_SCENE.contains(innerBusinessData.getBusinessScene() + "")) {
            String professionType = StringUtil.isNotBlank(enterDiagDetailDTO.getProfessionType()) ? " " + enterDiagDetailDTO.getProfessionType() : "";
            enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + professionType);
        }
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())) {
            if (innerBusinessData.getParticipatorDTOList() != null) {
                Integer count = 2 + innerBusinessData.getParticipatorDTOList().size();
                enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + "医生团队(" + count + ")");
            } else {
                enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + "医生团队(3)");
            }
        }
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())) {
            enterDiagDetailDTO.setTitle("健康管家");
        }
        if (com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.NURSERY_TEACHER_NO_COOPERATION.getType().equals(innerBusinessData.getBusinessScene())
                || com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.NURSERY_TEACHER_HAVE_COOPERATION.getType().equals(innerBusinessData.getBusinessScene())) {
            enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + " 育婴师");
        }
        //构建群聊成员
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = buildChatMemberInfoDTONew(diagInfo, doctorInfoDetailClientDTO, enterDiagDetailDTO, innerBusinessData);
        enterDiagDetailDTO.setChatMemberInfoDTOList(chatMemberInfoDTOList);
    }

    /**
     * 设置医生信息
     */
    private void setPriDoctorInfo(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo, Long venderId) {
        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        HospitalDoctorServicesDTO doctorDetail = doctorServiceRpc.getDoctorHospitalDoctorServicesDTO(doctorPinN, venderId);
        if (doctorDetail == null) {
            logger.warn("NethpDiagInfoServiceImpl-->enterDiag|doctorDiagDTO is null, throw {}", AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
            throw new BusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
        }

        int isHasService = 0;
        List<DoctorServicesDTO> doctorServiceDetailInfoDTOList = doctorDetail.getDoctorServicesDTOS();
        if (CollectionUtil.isNotEmpty(doctorServiceDetailInfoDTOList)) {
            for (DoctorServicesDTO doctorServiceDetailInfoDTO : doctorServiceDetailInfoDTOList) {
                //若是诊后管理添加普通图文价格,因为诊后三次免费问诊之后需要展示该医生的普通问题的价格
                if (BusinessTypeEnum.AFTER_IMAGE_TEXT.getType().equals(diagInfo.getBusinessType())) {
                    if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceDetailInfoDTO.getServiceType()) && BusinessTypeEnum.COMMON.getType().equals(doctorServiceDetailInfoDTO.getBusinessType())) {
                        enterDiagDetailDTO.setPrice(doctorServiceDetailInfoDTO.getSkuPrice());
                        enterDiagDetailDTO.setCommonDiagSkuId(doctorServiceDetailInfoDTO.getSkuId());
                    }
                }
                if (diagInfo.getBusinessType().equals(doctorServiceDetailInfoDTO.getBusinessType())) {
                    isHasService = 1;
                }
            }
        }
        enterDiagDetailDTO.setIsHasService(isHasService);
        enterDiagDetailDTO.setDoctorName(doctorDetail.getName());
        enterDiagDetailDTO.setDoctorId(doctorDetail.getDoctorId());
        enterDiagDetailDTO.setDoctorGoodAt(doctorDetail.getGoodAt());
        enterDiagDetailDTO.setDoctorTitleName(doctorDetail.getTitleName());
        enterDiagDetailDTO.setHospitalGradeName(doctorDetail.getHospitalGradeName());
        enterDiagDetailDTO.setHospitalName(doctorDetail.getHospitalName());
        enterDiagDetailDTO.setReceptionAssistantDoctorPin(diagInfo.getReceptionAssistantDoctorPin());
        String departmentName;
        //购药开方的问诊单类型，只返回一级科室
        if (DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId().equals(diagInfo.getDiagType())) {
            departmentName = doctorDetail.getFirstDepartmentName();
        } else {
            departmentName = doctorDetail.getSecondDepartmentName() != null ? doctorDetail.getSecondDepartmentName() : doctorDetail.getFirstDepartmentName();
        }
        enterDiagDetailDTO.setDoctorDepartmentName(departmentName);
        enterDiagDetailDTO.setDoctorImag(doctorDetail.getHeadPic());
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = priBuildMember(diagInfo, doctorDetail);
        enterDiagDetailDTO.setChatMemberInfoDTOList(chatMemberInfoDTOList);
    }

    private List<ChatMemberInfoDTO> priBuildMember(NethpDiagInfo diagInfo, HospitalDoctorServicesDTO doctorDetail) {
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = new ArrayList<>();
        //患者信息
        ChatMemberInfoDTO chatMemberInfoDTO1 = new ChatMemberInfoDTO();
        String patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC;
        if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 1) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_MAN;
        } else if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 2) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_WOMAN;
        }
        if (diagInfo.getPatientId() == null) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_NO_PATIENT_PIC;
        }
        chatMemberInfoDTO1.setHeaderUrl(patientImg);
        chatMemberInfoDTO1.setMemberName(diagInfo.getPatientName());
        chatMemberInfoDTO1.setMemberPin(diagInfo.getUserPin());
        chatMemberInfoDTO1.setMemberType(1);
        chatMemberInfoDTO1.setMemberDoctorId(diagInfo.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO1);

        /**
         * 医生信息
         */
        ChatMemberInfoDTO chatMemberInfoDTO3 = new ChatMemberInfoDTO();
        chatMemberInfoDTO3.setHeaderUrl(doctorDetail.getHeadPic());
        chatMemberInfoDTO3.setMemberName(doctorDetail.getName());
        chatMemberInfoDTO3.setMemberPin(doctorDetail.getPin());
        chatMemberInfoDTO3.setMemberType(3);
        chatMemberInfoDTO3.setMemberDoctorId(doctorDetail.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO3);
        return chatMemberInfoDTOList;
    }


    /**
     *
     * @param diagInfo
     * @param doctorInfoDetailClientDTO
     * @param enterDiagDetailDTO
     * @param innerBusinessData
     * @return
     */
    private List<ChatMemberInfoDTO> buildChatMemberInfoDTONew(NethpDiagInfo diagInfo, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, EnterDiagDetailDTO enterDiagDetailDTO, com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData) {
        logger.info("NethpDiagInfoServiceImpl-->buildChatMemberInfoDTONew diagId={}",diagInfo.getPlatformDiagId());
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = new ArrayList<>();
        //患者信息
        ChatMemberInfoDTO chatMemberInfoDTO1 = new ChatMemberInfoDTO();
        String patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC;
        if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 1) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_MAN;
        } else if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 2) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_WOMAN;
        }
        if (diagInfo.getPatientId() == null) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_NO_PATIENT_PIC;
        }

        chatMemberInfoDTO1.setHeaderUrl(patientImg);
        chatMemberInfoDTO1.setMemberName(diagInfo.getPatientName());
        chatMemberInfoDTO1.setMemberPin(diagInfo.getUserPin());
        chatMemberInfoDTO1.setMemberType(1);
        chatMemberInfoDTO1.setMemberDoctorId(diagInfo.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO1);
        /**
         * 医生信息
         */
        ChatMemberInfoDTO chatMemberInfoDTO3 = new ChatMemberInfoDTO();
        chatMemberInfoDTO3.setHeaderUrl(doctorInfoDetailClientDTO.getDoctorHeadPic());
        chatMemberInfoDTO3.setMemberName(doctorInfoDetailClientDTO.getDoctorName());
        logger.info("NethpDiagInfoServiceImpl-->buildChatMemberInfoDTONew doctorPin={}",doctorInfoDetailClientDTO.getDoctorPin());
        chatMemberInfoDTO3.setMemberPin(doctorInfoDetailClientDTO.getDoctorPin());
        chatMemberInfoDTO3.setMemberType(3);
        chatMemberInfoDTO3.setMemberDoctorId(doctorInfoDetailClientDTO.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO3);

        if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
            String businessData = diagInfo.getBusinessData();
            JSONObject object = JsonUtil.parseObject(businessData);
            Object teamId = object.get("teamId");
            DoctorTeamQueryParam doctorTeamQueryParam = new DoctorTeamQueryParam();
            doctorTeamQueryParam.setTeamId(Long.parseLong(teamId.toString()));
            doctorTeamQueryParam.setHaveMember(true);
            doctorTeamQueryParam.setCreater(false);
            doctorTeamQueryParam.setLeadingExpert(false);
            //只查2，已接收的群成员
            Set<Integer> doctorStateList = new HashSet<>();
            doctorStateList.add(2);
            doctorTeamQueryParam.setDoctorStateList(doctorStateList);
            JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.ImServiceimpl.buildChatMemberInfoDTONew");
            DoctorTeamPageDTO doctorTeamBaseInfo;
            if (doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()) {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam);
            } else {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam,jsfClientInfo);
            }
            if (doctorTeamBaseInfo == null || CollectionUtil.isEmpty(doctorTeamBaseInfo.getDoctorTeamMemberDTOList())) {
                return null;
            }
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null) {
                    String teamName = jsonObject.get("teamName") != null ? jsonObject.get("teamName").toString() : doctorInfoDetailClientDTO.getDoctorName() + "团队";
                    enterDiagDetailDTO.setTitle(teamName + "(" + doctorTeamBaseInfo.getDoctorTeamMemberDTOList().size() + ")");
                }
            }
            for (DoctorTeamMemberDTO doctorTeamMemberDTO : doctorTeamBaseInfo.getDoctorTeamMemberDTOList()) {
                ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                chatMemberInfoDTO.setHeaderUrl(doctorTeamMemberDTO.getDoctorHeadPic());
                chatMemberInfoDTO.setMemberName(doctorTeamMemberDTO.getDoctorName());
                chatMemberInfoDTO.setMemberPin(doctorTeamMemberDTO.getDoctorPin());
                chatMemberInfoDTO.setMemberType(3);
                chatMemberInfoDTO.setMemberDoctorId(doctorTeamMemberDTO.getDoctorId());
                chatMemberInfoDTOList.add(chatMemberInfoDTO);
            }
            return chatMemberInfoDTOList;
        }

        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())) {
            if (innerBusinessData.getParticipatorDTOList() != null) {
                List<com.jd.newnethp.diag.patient.center.export.core.dto.PatientParticipatorDTO> patientParticipatorDTOS = innerBusinessData.getParticipatorDTOList();
                for (com.jd.newnethp.diag.patient.center.export.core.dto.PatientParticipatorDTO participatorDTO : patientParticipatorDTOS) {
                    String roleInfo = participatorDTO.getDiagRole();
                    if (DiagRoleEnum.ASSISTANT.getRoleInfo()
                            .equals(roleInfo)) {
                        StewardInfoDTO stewardInfoDTO = doctorStewardService.getStewardInfoByPin(participatorDTO.getPin());
                        /**
                         * 管家信息
                         */
                        ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                        chatMemberInfoDTO2.setHeaderUrl(stewardInfoDTO.getStewardHeadPic());
                        chatMemberInfoDTO2.setMemberName(stewardInfoDTO.getStewardName());
                        chatMemberInfoDTO2.setMemberPin(participatorDTO.getPin());
                        chatMemberInfoDTO2.setMemberType(2);
                        chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                    } else if (DiagRoleEnum.FULL_TIME_DOCTOR.getRoleInfo()
                            .equals(roleInfo)
                            ||
                            DiagRoleEnum.PART_TIME_DOCTOR.getRoleInfo()
                                    .equals(roleInfo)) {
                        DoctorDetailInfoDTO doctorDetailInfoDTO = doctorServiceRpc.getDoctorDetailInfoForPin(participatorDTO.getPin());
                        ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                        chatMemberInfoDTO.setHeaderUrl(doctorDetailInfoDTO.getDoctorHeadPic());
                        chatMemberInfoDTO.setMemberName(doctorDetailInfoDTO.getDoctorName());
                        chatMemberInfoDTO.setMemberPin(participatorDTO.getPin());
                        chatMemberInfoDTO.setMemberType(2);
                        chatMemberInfoDTO.setMemberDoctorId(doctorDetailInfoDTO.getDoctorId());
                        chatMemberInfoDTOList.add(chatMemberInfoDTO);
                    }
                }
            } else {
                JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
                if (jsonObject != null && jsonObject.get("assistantPin") != null && StringUtil.isNotBlank(jsonObject.get("assistantPin").toString())) {
                    /**
                     * 管家信息
                     */
                    ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                    chatMemberInfoDTO2.setHeaderUrl(ConfigConstants.IM_SOA_DEFAULT_HOUSEKEEPER_PIC);
                    chatMemberInfoDTO2.setMemberName("健康管家");
                    chatMemberInfoDTO2.setMemberPin(jsonObject.get("assistantPin").toString());
                    chatMemberInfoDTO2.setMemberType(2);
                    chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                }
                return chatMemberInfoDTOList;
            }
        }

        if (DiagTypeEnum.IMAGE_TEXT_GROUP_COOPERATION.getId().equals(diagInfo.getDiagType())) {

            if (StringUtil.isNotBlank(innerBusinessData.getInitiatorPin())) {
                String initiatorPin = innerBusinessData.getInitiatorPin();
                enterDiagDetailDTO.setTitle(diagInfo.getDoctorName() + " 团队问诊");
                DoctorDetailInfoDTO doctorDetailInfoDTO = doctorServiceRpc.getDoctorDetailInfoForPin(initiatorPin);
                if (doctorDetailInfoDTO != null) {
                    ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                    chatMemberInfoDTO2.setHeaderUrl(doctorDetailInfoDTO.getDoctorHeadPic());
                    chatMemberInfoDTO2.setMemberName(doctorDetailInfoDTO.getDoctorName());
                    chatMemberInfoDTO2.setMemberPin(doctorDetailInfoDTO.getPin());
                    chatMemberInfoDTO2.setMemberType(3);
                    chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                }
            }

        }

        //医助信息
        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        if (StringUtil.isNotBlank(doctorPinN)) {
            List<DoctorAssistantRelationDTO> doctorAssistantRelationDTOS = null;
            try {
                doctorAssistantRelationDTOS = doctorTeamService.queryAssistantDoctorByPin(doctorPinN, true);
            } catch (Throwable e) {
                logger.error("NethpDiagInfoServiceImpl->buildChatMemberInfoDTONew,查询医助信息异常");
            }
            if (CollectionUtil.isNotEmpty(doctorAssistantRelationDTOS)) {
                for (DoctorAssistantRelationDTO doctorAssistantRelationDTO : doctorAssistantRelationDTOS) {
                    ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                    DoctorInfoDetailDTO assistantDoctorInfo = doctorAssistantRelationDTO.getAssistantDoctorInfo();
                    if (assistantDoctorInfo == null) {
                        continue;
                    }
                    chatMemberInfoDTO.setHeaderUrl(assistantDoctorInfo.getDoctorHeadPic());
                    chatMemberInfoDTO.setMemberName(assistantDoctorInfo.getDoctorName());
                    chatMemberInfoDTO.setMemberPin(doctorAssistantRelationDTO.getAssistantDoctorPin());
                    chatMemberInfoDTO.setMemberType(3);
                    chatMemberInfoDTO.setMemberDoctorId(assistantDoctorInfo.getDoctorId());
                    chatMemberInfoDTOList.add(chatMemberInfoDTO);
                }
            }
        }
        return chatMemberInfoDTOList;
    }

    /**
     * 设置医生信息
     */
    private void setDoctorInfo(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo, Long venderId) {

        //如果非公域的，都通过私域接口查询医生信息，因为公域,[医生信息依据端走]
        if (venderId != null && !VenderIdEnum.JINGDONG.getId().equals(venderId)) {
            setPriDoctorInfo(enterDiagDetailDTO, diagInfo, venderId);
            return;
        }

        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        DoctorDetailInfoDTO doctorDetail = doctorServiceRpc.getDoctorDetailInfoForPin(doctorPinN);
        if (doctorDetail == null) {
            logger.warn("NethpDiagInfoServiceImpl-->enterDiag|doctorDiagDTO is null, throw {}", AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
            throw new BusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
        }

        Integer isHasService = 0;
        List<DoctorServiceDetailInfoDTO> doctorServiceDetailInfoDTOList = doctorDetail.getDoctorServiceDetailInfoDTOList();
        if (CollectionUtil.isNotEmpty(doctorServiceDetailInfoDTOList)) {
            for (DoctorServiceDetailInfoDTO doctorServiceDetailInfoDTO : doctorServiceDetailInfoDTOList) {
                //若是诊后管理添加普通图文价格,因为诊后三次免费问诊之后需要展示该医生的普通问题的价格
                if (BusinessTypeEnum.AFTER_IMAGE_TEXT.getType().equals(diagInfo.getBusinessType())) {
                    if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceDetailInfoDTO.getServiceTypeId()) && BusinessTypeEnum.COMMON.getType().equals(doctorServiceDetailInfoDTO.getBusinessTypeId())) {
                        enterDiagDetailDTO.setPrice(doctorServiceDetailInfoDTO.getJdPrice());
                        enterDiagDetailDTO.setCommonDiagSkuId(doctorServiceDetailInfoDTO.getSkuId());
                    }
                }
                if (diagInfo.getBusinessType().equals(doctorServiceDetailInfoDTO.getBusinessTypeId())) {
                    isHasService = 1;
                }
            }
        }
        List<ProfessionInfoDTO> professionInfoDTOS = doctorDetail.getProfessionInfoList();

        if (CollectionUtil.isNotEmpty(professionInfoDTOS)) {
            ProfessionInfoDTO professionInfoDTO = professionInfoDTOS.get(0);
            enterDiagDetailDTO.setProfessionType(professionInfoDTO.getProfessionName());
        }

        enterDiagDetailDTO.setLandline(doctorDetail.getLandline());
        enterDiagDetailDTO.setIsHasService(isHasService);
        enterDiagDetailDTO.setDoctorName(doctorDetail.getDoctorName());
        enterDiagDetailDTO.setDoctorId(doctorDetail.getDoctorId());
        enterDiagDetailDTO.setDoctorGoodAt(doctorDetail.getDoctorGoodAt());
        enterDiagDetailDTO.setDoctorTitleName(doctorDetail.getDoctorTitleName());
        enterDiagDetailDTO.setHospitalGradeName(doctorDetail.getHospitalGradeName());
        enterDiagDetailDTO.setHospitalName(doctorDetail.getHospitalName());
        enterDiagDetailDTO.setReceptionAssistantDoctorPin(diagInfo.getReceptionAssistantDoctorPin());
        String departmentName;
        //购药开方的问诊单类型，只返回一级科室
        if (DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId().equals(diagInfo.getDiagType())) {
            departmentName = doctorDetail.getDepartmentName();
        } else {
            departmentName = doctorDetail.getSecondDepartName() != null ? doctorDetail.getSecondDepartName() : doctorDetail.getDepartmentName();
        }
        enterDiagDetailDTO.setDoctorDepartmentName(departmentName);
        enterDiagDetailDTO.setDoctorImag(doctorDetail.getDoctorHeadPic());
        com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData.class);
        boolean overSeas = com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
        if (overSeas) {
            Long skuId = diagInfo.getReceptionSkuId() != null ? diagInfo.getReceptionSkuId() : diagInfo.getSkuId();
            DoctorEnglishInfoEnum doctorEnglishInfoEnum = DoctorEnglishInfoEnum.fromId(skuId);
            if (doctorEnglishInfoEnum != null) {
                enterDiagDetailDTO.setDoctorName(doctorEnglishInfoEnum.getDoctorName());
                //enterDiagDetailDTO.setDoctorGoodAt(doctorDetail.getDoctorGoodAt());
                enterDiagDetailDTO.setDoctorTitleName(doctorEnglishInfoEnum.getDoctorTitle());
                enterDiagDetailDTO.setHospitalGradeName(doctorEnglishInfoEnum.getHospitalLevel());
                enterDiagDetailDTO.setHospitalName(doctorEnglishInfoEnum.getHospitalName());
                enterDiagDetailDTO.setDoctorDepartmentName(doctorEnglishInfoEnum.getDoctorDept());
            }
        }
        enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + " " + enterDiagDetailDTO.getDoctorDepartmentName());
        if (BusinessConstants.RECOMMENDED_SCENE.contains(innerBusinessData.getBusinessScene() + "")) {
            String professionType = StringUtil.isNotBlank(enterDiagDetailDTO.getProfessionType()) ? " " + enterDiagDetailDTO.getProfessionType() : "";
            enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + professionType);
        }
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())) {
            if (innerBusinessData.getParticipatorDTOList() != null) {
                Integer count = 2 + innerBusinessData.getParticipatorDTOList().size();
                enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + "医生团队(" + count + ")");
            } else {
                enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + "医生团队(3)");
            }
        }
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())) {
            enterDiagDetailDTO.setTitle("健康管家");
        }
        if (com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.NURSERY_TEACHER_NO_COOPERATION.getType().equals(innerBusinessData.getBusinessScene())
                || com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum.NURSERY_TEACHER_HAVE_COOPERATION.getType().equals(innerBusinessData.getBusinessScene())) {
            enterDiagDetailDTO.setTitle(enterDiagDetailDTO.getDoctorName() + " 育婴师");
        }
        //构建群聊成员
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = buildChatMemberInfoDTO(diagInfo, doctorDetail, enterDiagDetailDTO, innerBusinessData);
        enterDiagDetailDTO.setChatMemberInfoDTOList(chatMemberInfoDTOList);
    }

    /**
     * buildChatMemberInfoDTO
     * @param diagInfo
     * @param doctorDetail
     * @param enterDiagDetailDTO
     * @param innerBusinessData
     * @return
     */
    private List<ChatMemberInfoDTO> buildChatMemberInfoDTO(NethpDiagInfo diagInfo, DoctorDetailInfoDTO doctorDetail, EnterDiagDetailDTO enterDiagDetailDTO, com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData) {
        List<ChatMemberInfoDTO> chatMemberInfoDTOList = new ArrayList<>();
        //患者信息
        ChatMemberInfoDTO chatMemberInfoDTO1 = new ChatMemberInfoDTO();
        String patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC;
        if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 1) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_MAN;
        } else if (diagInfo.getPatientSex() != null && diagInfo.getPatientSex() == 2) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_PATIENT_PIC_WOMAN;
        }
        if (diagInfo.getPatientId() == null) {
            patientImg = ConfigConstants.IM_SOA_DEFAULT_NO_PATIENT_PIC;
        }

        chatMemberInfoDTO1.setHeaderUrl(patientImg);
        chatMemberInfoDTO1.setMemberName(diagInfo.getPatientName());
        chatMemberInfoDTO1.setMemberPin(diagInfo.getUserPin());
        chatMemberInfoDTO1.setMemberType(1);
        chatMemberInfoDTO1.setMemberDoctorId(diagInfo.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO1);
        /**
         * 医生信息
         */
        ChatMemberInfoDTO chatMemberInfoDTO3 = new ChatMemberInfoDTO();
        chatMemberInfoDTO3.setHeaderUrl(doctorDetail.getDoctorHeadPic());
        chatMemberInfoDTO3.setMemberName(doctorDetail.getDoctorName());
        chatMemberInfoDTO3.setMemberPin(doctorDetail.getPin());
        chatMemberInfoDTO3.setMemberType(3);
        chatMemberInfoDTO3.setMemberDoctorId(doctorDetail.getDoctorId());
        chatMemberInfoDTOList.add(chatMemberInfoDTO3);

        if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
            String businessData = diagInfo.getBusinessData();
            JSONObject object = JsonUtil.parseObject(businessData);
            Object teamId = object.get("teamId");
            DoctorTeamQueryParam doctorTeamQueryParam = new DoctorTeamQueryParam();
            doctorTeamQueryParam.setTeamId(Long.parseLong(teamId.toString()));
            doctorTeamQueryParam.setHaveMember(true);
            doctorTeamQueryParam.setCreater(false);
            doctorTeamQueryParam.setLeadingExpert(false);
            //只查2，已接收的群成员
            Set<Integer> doctorStateList = new HashSet<>();
            doctorStateList.add(2);
            doctorTeamQueryParam.setDoctorStateList(doctorStateList);
            JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.ImServiceimpl.buildChatMemberInfoDTO");
            DoctorTeamPageDTO doctorTeamBaseInfo;
            if (doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()) {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam);
            } else {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam, jsfClientInfo);
            }
            if (doctorTeamBaseInfo == null || CollectionUtil.isEmpty(doctorTeamBaseInfo.getDoctorTeamMemberDTOList())) {
                return null;
            }
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null) {
                    String teamName = jsonObject.get("teamName") != null ? jsonObject.get("teamName").toString() : doctorDetail.getDoctorName() + "团队";
                    enterDiagDetailDTO.setTitle(teamName + "(" + doctorTeamBaseInfo.getDoctorTeamMemberDTOList().size() + ")");
                }
            }
            for (DoctorTeamMemberDTO doctorTeamMemberDTO : doctorTeamBaseInfo.getDoctorTeamMemberDTOList()) {
                ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                chatMemberInfoDTO.setHeaderUrl(doctorTeamMemberDTO.getDoctorHeadPic());
                chatMemberInfoDTO.setMemberName(doctorTeamMemberDTO.getDoctorName());
                chatMemberInfoDTO.setMemberPin(doctorTeamMemberDTO.getDoctorPin());
                chatMemberInfoDTO.setMemberType(3);
                chatMemberInfoDTO.setMemberDoctorId(doctorTeamMemberDTO.getDoctorId());
                chatMemberInfoDTOList.add(chatMemberInfoDTO);
            }
            return chatMemberInfoDTOList;
        }

        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())) {
            if (innerBusinessData.getParticipatorDTOList() != null) {
                List<com.jd.newnethp.diag.patient.center.export.core.dto.PatientParticipatorDTO> patientParticipatorDTOS = innerBusinessData.getParticipatorDTOList();
                for (com.jd.newnethp.diag.patient.center.export.core.dto.PatientParticipatorDTO participatorDTO : patientParticipatorDTOS) {
                    String roleInfo = participatorDTO.getDiagRole();
                    if (DiagRoleEnum.ASSISTANT.getRoleInfo()
                            .equals(roleInfo)) {
                        StewardInfoDTO stewardInfoDTO = doctorStewardService.getStewardInfoByPin(participatorDTO.getPin());
                        /**
                         * 管家信息
                         */
                        ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                        chatMemberInfoDTO2.setHeaderUrl(stewardInfoDTO.getStewardHeadPic());
                        chatMemberInfoDTO2.setMemberName(stewardInfoDTO.getStewardName());
                        chatMemberInfoDTO2.setMemberPin(participatorDTO.getPin());
                        chatMemberInfoDTO2.setMemberType(2);
                        chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                    } else if (DiagRoleEnum.FULL_TIME_DOCTOR.getRoleInfo()
                            .equals(roleInfo)
                            ||
                            DiagRoleEnum.PART_TIME_DOCTOR.getRoleInfo()
                                    .equals(roleInfo)) {
                        DoctorDetailInfoDTO doctorDetailInfoDTO = doctorServiceRpc.getDoctorDetailInfoForPin(participatorDTO.getPin());
                        ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                        chatMemberInfoDTO.setHeaderUrl(doctorDetailInfoDTO.getDoctorHeadPic());
                        chatMemberInfoDTO.setMemberName(doctorDetailInfoDTO.getDoctorName());
                        chatMemberInfoDTO.setMemberPin(participatorDTO.getPin());
                        chatMemberInfoDTO.setMemberType(2);
                        chatMemberInfoDTO.setMemberDoctorId(doctorDetailInfoDTO.getDoctorId());
                        chatMemberInfoDTOList.add(chatMemberInfoDTO);
                    }
                }
            } else {
                JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
                if (jsonObject != null && jsonObject.get("assistantPin") != null && StringUtil.isNotBlank(jsonObject.get("assistantPin").toString())) {
                    /**
                     * 管家信息
                     */
                    ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                    chatMemberInfoDTO2.setHeaderUrl(ConfigConstants.IM_SOA_DEFAULT_HOUSEKEEPER_PIC);
                    chatMemberInfoDTO2.setMemberName("健康管家");
                    chatMemberInfoDTO2.setMemberPin(jsonObject.get("assistantPin").toString());
                    chatMemberInfoDTO2.setMemberType(2);
                    chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                }
                return chatMemberInfoDTOList;
            }
        }

        if (DiagTypeEnum.IMAGE_TEXT_GROUP_COOPERATION.getId().equals(diagInfo.getDiagType())) {
            if (StringUtil.isNotBlank(innerBusinessData.getInitiatorPin())) {
                String initiatorPin = innerBusinessData.getInitiatorPin();
                enterDiagDetailDTO.setTitle(diagInfo.getDoctorName() + " 团队问诊");
                DoctorDetailInfoDTO doctorDetailInfoDTO = doctorServiceRpc.getDoctorDetailInfoForPin(initiatorPin);
                if (doctorDetailInfoDTO != null) {
                    ChatMemberInfoDTO chatMemberInfoDTO2 = new ChatMemberInfoDTO();
                    chatMemberInfoDTO2.setHeaderUrl(doctorDetailInfoDTO.getDoctorHeadPic());
                    chatMemberInfoDTO2.setMemberName(doctorDetailInfoDTO.getDoctorName());
                    chatMemberInfoDTO2.setMemberPin(doctorDetailInfoDTO.getPin());
                    chatMemberInfoDTO2.setMemberType(3);
                    chatMemberInfoDTOList.add(chatMemberInfoDTO2);
                }
            }

        }

        //医助信息
        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        if (StringUtil.isNotBlank(doctorPinN)) {
            List<DoctorAssistantRelationDTO> doctorAssistantRelationDTOS = doctorTeamService.queryAssistantDoctorByPin(doctorPinN, true);
            if (CollectionUtil.isNotEmpty(doctorAssistantRelationDTOS)) {
                for (DoctorAssistantRelationDTO doctorAssistantRelationDTO : doctorAssistantRelationDTOS) {
                    ChatMemberInfoDTO chatMemberInfoDTO = new ChatMemberInfoDTO();
                    DoctorInfoDetailDTO assistantDoctorInfo = doctorAssistantRelationDTO.getAssistantDoctorInfo();
                    if (assistantDoctorInfo == null) {
                        continue;
                    }
                    chatMemberInfoDTO.setHeaderUrl(assistantDoctorInfo.getDoctorHeadPic());
                    chatMemberInfoDTO.setMemberName(assistantDoctorInfo.getDoctorName());
                    chatMemberInfoDTO.setMemberPin(doctorAssistantRelationDTO.getAssistantDoctorPin());
                    chatMemberInfoDTO.setMemberType(3);
                    chatMemberInfoDTO.setMemberDoctorId(assistantDoctorInfo.getDoctorId());
                    chatMemberInfoDTOList.add(chatMemberInfoDTO);
                }
            }
        }
        return chatMemberInfoDTOList;
    }

    /**
     * 设置前端所需状态
     *
     * @param enterDiagDetailDTO
     * @param diagInfo
     */
    private void setDiagStu(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo) {
        Map<String, Object> param = new HashMap<>();
        param.put("diagInfo", diagInfo);
        param.put("enterDiagDetailDTO", enterDiagDetailDTO);
        JSONObject diagStuMap = new JSONObject();
        try {
            Object vegaData = vegaService.executeScript(VegaScriptIdConstants.NHFENTERDIAGBUILDSTATU, param);
            diagStuMap = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(vegaData));
        } catch (Throwable e) {
            logger.error("NethpDiagInfoServiceImpl->setDiagStu,error", e);
        }
        //转换问诊状态到咚咚显示状态  1 待接诊 | 2 问诊中 | 3 已取消 | 4 已结束。
        int status = 1; //默认待接诊
        String statusDesc = "等待医生接诊";
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())) {
            status = 3; //已取消
            statusDesc = CancelStatusEnum.CANCELED.getDesc();
        } else {
            if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                status = 1; //待接诊
                statusDesc = DiagStatusEnum.WAIT_DOCTOR_REPLY.getDesc();
            } else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                // 问诊中
                status = 2;
                statusDesc = DiagStatusEnum.DOCTOR_REPLIED.getDesc();
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                status = 4; // 已结束
                statusDesc = DiagStatusEnum.DIAG_FINISH_ALL.getDesc();
            }
        }
        enterDiagDetailDTO.setDiagStu(diagStuMap.getInteger("diagStu") != null ? diagStuMap.getInteger("diagStu") : status);
        enterDiagDetailDTO.setDiagStuDesc(diagStuMap.getString("diagStuDesc"));
        enterDiagDetailDTO.setDiagStuDescTimeOut(diagStuMap.getLong("diagStuDescTimeOut"));
        enterDiagDetailDTO.setCancelCode(diagInfo.getCancelCode());
        enterDiagDetailDTO.setCancelStatus(diagInfo.getCancelStatus());
        enterDiagDetailDTO.setDiagnoseStatus(diagInfo.getDiagnoseStatus());
    }

    /**
     * 设置评价信息
     *
     * @param enterDiagDetailDTO 进入问诊信息
     * @param diagInfo           问诊信息
     */
    public void setEvaluationInfo(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo) {
        Integer status = diagInfo.getDiagnoseStatus();
        //问诊中或者正常结束
        if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(status) || DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(status)) {
            enterDiagDetailDTO.setShowDoctorEvaluation(true);
            try {
                //目前203、215等等场景值从前端推送评价卡片迁移至后端推送卡片，由消息系统监听问诊单事件进行推送，前端依赖showDoctorEvaluation来判断是否发送评价卡片
                List<Integer> notShowDoctorEvaluation = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.NOTSHOWDOCTOREVALUATION_BUSINESSSCENE, Integer.class);
                InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPin(diagInfo.getUserPin());
                pageABTestDTO.setPageName("xinZhiQiangHuaV2");
                //试金石判断走新老页面
                PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
                Boolean grayscaleResultBool = result.getGrayscaleResultBool();
                if(innerBusinessData != null && innerBusinessData.getBusinessScene() != null && notShowDoctorEvaluation.contains(innerBusinessData.getBusinessScene()) && grayscaleResultBool){
                    enterDiagDetailDTO.setShowDoctorEvaluation(false);
                }
            } catch (Exception e) {
                logger.error("NethpDiagInfoServiceImpl->setEvaluationInfo,error");
            }
            DoctorEvaluationDTO evaluationByDiagOrderIdAndPin = null;
            try {
                //查询评价信息
                evaluationByDiagOrderIdAndPin = evaluationService.getEvaluationByDiagOrderIdAndPin(diagInfo.getOrderId(), diagInfo.getUserPin());
            } catch (Throwable e) {
                logger.error("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO,getEvaluationByDiagOrderIdAndPin,error", e);
            }
            if (evaluationByDiagOrderIdAndPin == null) {
                //无评价时展示新增评价
                enterDiagDetailDTO.setShowAddDoctorEvaluation(true);
            } else {
                enterDiagDetailDTO.setShowAddDoctorEvaluation(false);
                enterDiagDetailDTO.setShowDoctorEvaluationInfo(true);
                enterDiagDetailDTO.setCompositeScore(evaluationByDiagOrderIdAndPin.getCompositeScore());
            }

        }
    }

    /**
     * 会话相关字段
     */
    private void setSidDetail(EnterDiagDetailDTO enterDiagDetailDTO, final NethpDiagInfo diagInfo, Date delTimePatient, EnterDiagSwitchConfig enterDiagSwitchConfig) {
        String doctorPin = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        //判断是否设置会话轮次
        if (enterDiagSwitchConfig.getSettingTimeLimit()) {
            //交互轮次限制
            setTimeLimit(enterDiagDetailDTO, diagInfo);
        }
        if(enterDiagSwitchConfig.getMarkPatientRead()) {
            //异步处理标为已读
            threadPoolTaskExecutor.submit(LogIdTtlRunable.get(new Runnable() {
                @Override
                public void run() {
                    //当用户进入问诊的时候调用咚咚标记消息为已读
                    imService.markPatientRead(diagInfo, diagInfo.getSid());
                }
            }));
        }
        enterDiagDetailDTO.setSid(diagInfo.getSid());
        // 加密doctorPin返回
        enterDiagDetailDTO.setDoctorPinForIm(PatientCenterRsaUtil.encryptUtf8(doctorPin));
        //存在删除时间线
        if (delTimePatient != null) {
            enterDiagDetailDTO.setDeleteTimeLine(DateUtil.formatDate(delTimePatient, "yyyy-MM-dd HH:mm:ss"));
            enterDiagDetailDTO.setDeleteTimeLineTime(delTimePatient.getTime());
        }
        //图文最新单
        if (diagInfo.getPlatformDiagId() != null) {
            enterDiagDetailDTO.setLastId(diagInfo.getPlatformDiagId());
        }
    }

    private void setTimeLimit(EnterDiagDetailDTO enterDiagDetailDTO, NethpDiagInfo diagInfo) {
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfo.getDiagType())) {
            //单聊，群聊不显示追问包
            return;
        }
        Integer imLimitType = 0;
        //问诊单是否限制交互轮次
        if (diagInfo.getReplyLimitNumbers() != null && !DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
            imLimitType = 1;
        }
        enterDiagDetailDTO.setImLimitType(imLimitType);
        // 问诊中 查询轮次限制信息
        if (enterDiagDetailDTO.getDiagStu() == 2) {
            if (diagInfo.getReplyLimitNumbers() == null) {
                return;
            }
            TimeLimitDTO timeLimitDTO = new TimeLimitDTO();
            timeLimitDTO.setDiagId(diagInfo.getPlatformDiagId());
            timeLimitDTO.setUserPin(diagInfo.getUserPin());
            logger.info("NethpDiagInfoServiceImpl-->getRestTime-->timeLimitDTO:{}", JsonUtil.toJSONStringWithDateFormat(timeLimitDTO));
            Result<com.jd.newnethp.diag.review.center.export.dto.TimeLimitRestInfoDTO> diagInResult = timeLimitExport.getRestTime(RxClientUtil.getRxClientDTO(null), timeLimitDTO);
            logger.info("NethpDiagInfoServiceImpl-->getRestTime-->result:{}", JsonUtil.toJSONStringWithDateFormat(diagInResult));
            if (diagInResult != null && BusinessErrorCode.SUCCESS.getCode().equals(diagInResult.getCode()) && diagInResult.getData() != null) {
                enterDiagDetailDTO.setTimeLimitRestInfo(transferTimeLimitRestInfoDTO(diagInResult.getData()));
            } else {
                TimeLimitRestInfoDTO timeLimitRestInfoDTO = new TimeLimitRestInfoDTO();
                timeLimitRestInfoDTO.setTotalTime(NumberUtil.INTEGER_ZERO);
                timeLimitRestInfoDTO.setRestTime(NumberUtil.INTEGER_ZERO);
                enterDiagDetailDTO.setTimeLimitRestInfo(timeLimitRestInfoDTO);
            }
            enterDiagDetailDTO.getTimeLimitRestInfo().setDiagPeriod(1);
        }
        // 非问诊中，查询追问包信息
        else {
            // 初始化 TimeLimitRestInfoDTO
            TimeLimitRestInfoDTO timeLimitRestInfoDTO = new TimeLimitRestInfoDTO();
            timeLimitRestInfoDTO.setRestTime(NumberUtil.INTEGER_ZERO);
            enterDiagDetailDTO.setTimeLimitRestInfo(timeLimitRestInfoDTO);
            // 初始化 FollowUpPackageDTO
            FollowUpPackageDTO followUpPackageDTO = new FollowUpPackageDTO();
            followUpPackageDTO.setFollowUpPackageType(2);
            followUpPackageDTO.setFollowUpPackageNum(NumberUtil.INTEGER_ZERO);
            enterDiagDetailDTO.setFollowUpPackageDTO(followUpPackageDTO);
            // 查询复诊系统接口，获取追问包权益信息
            String doctorPin = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
            if (doctorPin != null) {
                RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
                rightsPackageDTO.setPatientId(diagInfo.getPatientId());
                rightsPackageDTO.setUserPin(diagInfo.getUserPin());
                rightsPackageDTO.setDoctorPin(doctorPin);
                rightsPackageDTO.setSid(diagInfo.getSid());
                rightsPackageDTO.setTenantType(diagInfo.getTenantType());
                // 复诊中心追问包支持限时包，新旧接口开关
                logger.info("NethpDiagInfoServiceImpl-->getFollowUpPackageRestInfo-->rightsPackageDTO:{}", JsonUtil.toJSONStringWithDateFormat(rightsPackageDTO));
                Result<com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO> queryResult = rightsPackageExport.getFollowUpPackageRestInfo(RxClientUtil.getRxClientDTO(null), rightsPackageDTO);
                logger.info("NethpDiagInfoServiceImpl-->getFollowUpPackageRestInfo-->result:{}", JsonUtil.toJSONStringWithDateFormat(queryResult));
                if (queryResult != null && BusinessErrorCode.SUCCESS.getCode().equals(queryResult.getCode()) && queryResult.getData() != null) {
                    enterDiagDetailDTO.setFollowUpPackageDTO(transferFollowUpPackageDTO(queryResult.getData()));
                    enterDiagDetailDTO.getTimeLimitRestInfo().setRestTime(queryResult.getData().getFollowUpPackageNum());
                    enterDiagDetailDTO.getTimeLimitRestInfo().setLastMid(queryResult.getData().getFollowUpPackageLastMid());
                    enterDiagDetailDTO.getTimeLimitRestInfo().setLastReplyRole(queryResult.getData().getFollowUpPackageLastReplyRole());
                }
            }
            enterDiagDetailDTO.getTimeLimitRestInfo().setDiagPeriod(2);
            //兼容原追问包，理论上没什么用
            enterDiagDetailDTO.setRestRightsNum(enterDiagDetailDTO.getTimeLimitRestInfo().getRestTime());
        }
        Integer rightPackageNum = baseDataInfoService.getRightPackageNum();
        enterDiagDetailDTO.setRightPackageNum(rightPackageNum);
    }

    /**
     * 对象转换
     * @param followUpPackageDTO
     * @return FollowUpPackageDTO
     */
    private FollowUpPackageDTO transferFollowUpPackageDTO(com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO followUpPackageDTO) {
        FollowUpPackageDTO followUpPackage = new FollowUpPackageDTO();
        BeanUtil.copyProperties(followUpPackageDTO, followUpPackage);
        return followUpPackage;
    }

    /**
     * 对象转换
     * @param timeLimitRestInfoDTO
     * @return TimeLimitRestInfoDTO
     */
    private TimeLimitRestInfoDTO transferTimeLimitRestInfoDTO(com.jd.newnethp.diag.review.center.export.dto.TimeLimitRestInfoDTO timeLimitRestInfoDTO) {
        TimeLimitRestInfoDTO timeLimit = new TimeLimitRestInfoDTO();
        BeanUtil.copyProperties(timeLimitRestInfoDTO, timeLimit);
        return timeLimit;
    }

    /**
     * 获取医患最新单
     *
     * @return
     */
    private Long getRelationShipNewDiag(com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO nethpPatientRelation) {
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpPatientRelation={}", JsonUtil.toJSONString(nethpPatientRelation));
        if (nethpPatientRelation == null || nethpPatientRelation.getDiagId() == null) {
            throw new BusinessException(AppBusinessErrorCode.NOT_NETHP_PATIENT_DOCTOR_RELATION);
        }
        NethpDiagInfo nethpDiagInfoPhone = buildNethpDiagInfo(nethpPatientRelation.getPhoneDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoPhone={}", JsonUtil.toJSONString(nethpDiagInfoPhone));
        if (isRelationShipNewDiag(nethpDiagInfoPhone)) {
            //电话优先1
            return nethpPatientRelation.getPhoneDiagId();
        }
        NethpDiagInfo nethpDiagInfoVideo = buildNethpDiagInfo(nethpPatientRelation.getVideoDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoVideo={}", JsonUtil.toJSONString(nethpDiagInfoVideo));
        if (isRelationShipNewDiag(nethpDiagInfoVideo)) {
            //视频优先2
            return nethpPatientRelation.getVideoDiagId();
        }
        NethpDiagInfo nethpDiagInfoText = buildNethpDiagInfo(nethpPatientRelation.getTextDiagId(), nethpPatientRelation.getUserPin());
        logger.info("NethpDiagInfoServiceImpl-->getRelationShipNewDiag,nethpDiagInfoText={}", JsonUtil.toJSONString(nethpDiagInfoText));
        return nethpDiagInfoText != null ? nethpPatientRelation.getTextDiagId() : nethpPatientRelation.getDiagId();
    }

}
