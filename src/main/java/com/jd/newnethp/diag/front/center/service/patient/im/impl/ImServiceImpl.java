package com.jd.newnethp.diag.front.center.service.patient.im.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.export.doctor.dto.workbench.StewardInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.TenantSessionInner;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.dto.RightImDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.im.ServiceRecommendDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorStewardService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateDoctorInfoService;
import com.jd.newnethp.diag.front.center.service.patient.im.ImService;
import com.jd.newnethp.diag.front.center.service.patient.im.recommendservice.CheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.MessageTemplateInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.ocr.AiOcrServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.MessageTemplateInfoDTO;
import com.jd.newnethp.diag.man.center.export.dto.TemplateInfoParam;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.diag.message.center.export.MessageProcesserExport;
import com.jd.newnethp.diag.message.center.export.constant.MessageSourceEnum;
import com.jd.newnethp.diag.message.center.export.constant.MessageTypeEnum;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.DongDongAppIdEnum;
import com.jd.newnethp.diag.message.center.export.dto.MarkReadDongDongMessageDTO;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidResultDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PatientRelationBaseDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.in.diag.export.im.ImDiagExport;
import com.jd.newnethp.in.diag.export.im.dto.ImPicLimit;
import com.jd.newnethp.in.diag.export.im.dto.ImPictureDTO;
import com.jd.newnethp.in.diag.export.im.dto.TenantSessionDTO;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.newnethp.trade.center.export.core.dto.PatientParticipatorDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagRoleEnum;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.nethp.auditrx.export.dto.RxInfoDTO;
import com.jd.pop.nethp.auditrx.export.service.center.RxCenterPatientExportService;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.DoctorAssistantRelationDTO;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2020-05-06 11:39
 */
@Service
public class ImServiceImpl implements ImService {

    /***/
    private final Logger logger = LogUtil.getLogger(ImServiceImpl.class);

    /**
     * nethpDiagInfoExportService
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    /**
     * doctorTeamService
     */
    @Autowired
    private DoctorTeamService doctorTeamService;

    /**
     * doctorBaseRpc
     */
    @Autowired
    private DoctorBaseRpc doctorBaseRpc;

    @Resource
    private PrivateDoctorInfoService privateDoctorInfoService;

    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;
    /**
     * reportExportRpc
     */
    @Autowired
    private ReportExportRpc reportExportRpc;
    @Autowired
    private DoctorStewardService doctorStewardService;

    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;

    /**
     * rxCenterPatientExportService
     */
    @Autowired
    private RxCenterPatientExportService rxCenterPatientExportService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DuccUtil duccUtil;

    /**
     * 随访SKU化一期rpc接口集合
     */
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Autowired
    private Map<String, CheckRuleService> checkRuleServiceMap;

    @Autowired
    private CouponInfoService couponInfoService;

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    @Resource
    private ImQueryExportRpc imQueryExportRpc;

    @Resource
    private MessageTemplateInfoExportRpc messageTemplateInfoExportRpc;

    /**
     * dongDongMessageExport
     */
    @Resource
    private DongDongMessageExport dongDongMessageExport;

    /**
     * imDiagExport
     */
    @Resource
    private ImDiagExport imDiagExport;

    /**
     * messageProcesserExport
     */
    @Resource
    private MessageProcesserExport messageProcesserExport;

    /**
     * firstOrderRightsRpc
     */
    @Resource
    private FirstOrderRightsRpc firstOrderRightsRpc;

    /**
     * imMessageExportRpc
     */
    @Resource
    private ImMessageExportRpc imMessageExportRpc;
    /**
     * 订单查询
     */
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Resource
    private ImDiagQueryExportRpc imDiagQueryExportRpc;

    @Resource
    private AiOcrServiceRpc aiOcrServiceRpc;

    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private GrayscaleService grayscaleService;


    /**
     * 医患订单rpc
     */
    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;



    @Override
    public DoctorTeamPageDTO getTeamInfo(Long diagId, String userPin) {
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
        if(result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        DiagInfoDTO diagInfo = result.getData();
        if(diagInfo == null || !Objects.equals(diagInfo.getUserPin(), userPin)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorTeamPageDTO doctorTeamBaseInfo = new DoctorTeamPageDTO();
        /**
         * 医生信息
         */
        String doctorPin = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin():diagInfo.getDoctorPin();
        DoctorInfoDTO doctorInfoByPin = doctorBaseRpc.getDoctorInfoByPin(doctorPin);
        DoctorTeamMemberDTO doctorTeamMemberDTO2 = null;
        if(doctorInfoByPin != null){
            doctorTeamMemberDTO2 = new DoctorTeamMemberDTO();
            doctorTeamMemberDTO2.setDoctorHeadPic(doctorInfoByPin.getImg());
            doctorTeamMemberDTO2.setDoctorName(doctorInfoByPin.getName());
            doctorTeamMemberDTO2.setDoctorTitleName(doctorInfoByPin.getTitleName());
            doctorTeamMemberDTO2.setDepartmentName(doctorInfoByPin.getFirstDepartmentName());
            doctorTeamMemberDTO2.setSecondDepartName(doctorInfoByPin.getSecondDepartmentName());
            doctorTeamMemberDTO2.setHospitalName(doctorInfoByPin.getHospitalName());
        }

        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
            DoctorTeamQueryParam queryParam = new DoctorTeamQueryParam();
            String businessData = diagInfo.getBusinessData();
            JSONObject object = JsonUtil.parseObject(businessData);
            Object teamId = object.get("teamId");
            queryParam.setHaveMember(true);
            queryParam.setCreater(false);
            queryParam.setLeadingExpert(false);
            queryParam.setTeamId(Long.parseLong(teamId.toString()));
            //只查2，已接收的群成员
            Set<Integer> doctorStateList=new HashSet<>();
            doctorStateList.add(2);
            queryParam.setDoctorStateList(doctorStateList);
            JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.DoctorTeamExportImpl.getDoctorTeamBaseInfo");
            if (doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()) {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam);
            } else {
                doctorTeamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam, jsfClientInfo);
            }
            return doctorTeamBaseInfo;
        } else if(DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfo.getDiagType()) || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfo.getDiagType())){
           List<DoctorTeamMemberDTO> doctorTeamMemberDTOList = new ArrayList<>();
            JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
            //添加医生自己的信息
            if (doctorTeamMemberDTO2 != null){
                doctorTeamMemberDTOList.add(doctorTeamMemberDTO2);
            }
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(),InnerBusinessData.class);
            if(innerBusinessData.getParticipatorDTOList()!=null){
                List<PatientParticipatorDTO> patientParticipatorDTOS  = innerBusinessData.getParticipatorDTOList();
                for (PatientParticipatorDTO participatorDTO : patientParticipatorDTOS) {
                    String roleInfo = participatorDTO.getDiagRole();
                    if(DiagRoleEnum.ASSISTANT.getRoleInfo()
                            .equals(roleInfo)){
                        StewardInfoDTO stewardInfoDTO =  doctorStewardService.getStewardInfoByPin(participatorDTO.getPin());
                        DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
                        doctorTeamMemberDTO.setDoctorHeadPic(stewardInfoDTO.getStewardHeadPic());
                        doctorTeamMemberDTO.setDoctorName(stewardInfoDTO.getStewardName());
                        doctorTeamMemberDTOList.add(doctorTeamMemberDTO);
                    }else if(DiagRoleEnum.FULL_TIME_DOCTOR.getRoleInfo()
                            .equals(roleInfo)
                            ||
                            DiagRoleEnum.PART_TIME_DOCTOR.getRoleInfo()
                                    .equals(roleInfo)){
                        DoctorInfoDTO doctorInfoDTO = doctorBaseRpc.getDoctorInfoByPin(participatorDTO.getPin());
                        DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
                        doctorTeamMemberDTO.setDoctorHeadPic(doctorInfoDTO.getImg());
                        doctorTeamMemberDTO.setDoctorName(doctorInfoDTO.getName());
                        doctorTeamMemberDTO.setDoctorTitleName(doctorInfoDTO.getTitleName());
                        doctorTeamMemberDTO.setDepartmentName(doctorInfoDTO.getFirstDepartmentName());
                        doctorTeamMemberDTO.setSecondDepartName(doctorInfoDTO.getSecondDepartmentName());
                        doctorTeamMemberDTO.setHospitalName(doctorInfoDTO.getHospitalName());
                        doctorTeamMemberDTOList.add(doctorTeamMemberDTO);
                    }
                }
            }else{
                if (jsonObject != null && jsonObject.get("assistantPin") != null && StringUtil.isNotBlank(jsonObject.get("assistantPin").toString())) {
                    /**
                     * 管家信息
                     */
                    DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
                    doctorTeamMemberDTO.setDoctorHeadPic(FrontConstant.IM_SOA_DEFAULT_HOUSEKEEPER_PIC);
                    doctorTeamMemberDTO.setDoctorName("健康管家");
                    doctorTeamMemberDTOList.add(doctorTeamMemberDTO);
                }
            }
            doctorTeamBaseInfo.setDoctorTeamMemberDTOList(doctorTeamMemberDTOList);
            return doctorTeamBaseInfo;
        }else if(DiagTypeEnum.IMAGE_TEXT_GROUP_COOPERATION.getId().equals(diagInfo.getDiagType())){
            List<DoctorTeamMemberDTO> doctorTeamMemberDTOList = new ArrayList<>();
            JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
            //添加医生自己的信息
            if (doctorTeamMemberDTO2 != null){
                doctorTeamMemberDTOList.add(doctorTeamMemberDTO2);
            }
            if (jsonObject != null && jsonObject.get("initiatorPin") != null && StringUtil.isNotBlank(jsonObject.get("initiatorPin").toString())) {
                /**
                 * 针灸师信息
                 */
                DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
                String acupDoctorPin = jsonObject.getString("initiatorPin");
                DoctorInfoDTO acupDoctor = doctorBaseRpc.getDoctorInfoByPin(acupDoctorPin);
                doctorTeamMemberDTO.setDoctorHeadPic(acupDoctor.getImg());
                doctorTeamMemberDTO.setDoctorName(acupDoctor.getName());
                doctorTeamMemberDTO.setDoctorTitleName(acupDoctor.getTitleName());
                doctorTeamMemberDTO.setDepartmentName(acupDoctor.getFirstDepartmentName());
                doctorTeamMemberDTO.setSecondDepartName(acupDoctor.getSecondDepartmentName());
                doctorTeamMemberDTO.setHospitalName(acupDoctor.getHospitalName());
                doctorTeamMemberDTOList.add(doctorTeamMemberDTO);
            }
            doctorTeamBaseInfo.setDoctorTeamMemberDTOList(doctorTeamMemberDTOList);
            return doctorTeamBaseInfo;
        }
        //医助信息
        String doctorPinN = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        if(StringUtil.isNotBlank(doctorPinN)) {

            List<DoctorAssistantRelationDTO> doctorAssistantRelationDTOS = doctorTeamService.queryAssistantDoctorByPin(doctorPinN, true);
            if(CollectionUtil.isNotEmpty(doctorAssistantRelationDTOS)) {
                List<DoctorTeamMemberDTO> doctorTeamMemberDTOList = new ArrayList<>();
                if (doctorTeamMemberDTO2 != null){
                    doctorTeamMemberDTOList.add(doctorTeamMemberDTO2);
                }
                for (DoctorAssistantRelationDTO doctorAssistantRelationDTO : doctorAssistantRelationDTOS) {
                    DoctorInfoDetailDTO assistantDoctorInfo = doctorAssistantRelationDTO.getAssistantDoctorInfo();
                    if(assistantDoctorInfo == null){
                        continue;
                    }
                    DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
                    doctorTeamMemberDTO.setDoctorHeadPic(assistantDoctorInfo.getDoctorHeadPic());
                    doctorTeamMemberDTO.setDoctorName(assistantDoctorInfo.getDoctorName());
                    doctorTeamMemberDTO.setDoctorTitleName(assistantDoctorInfo.getDoctorTitleName());
                    doctorTeamMemberDTO.setDepartmentName(assistantDoctorInfo.getDepartmentName());
                    doctorTeamMemberDTO.setSecondDepartName(assistantDoctorInfo.getSecondDepartName());
                    doctorTeamMemberDTO.setHospitalName(assistantDoctorInfo.getHospitalName());
                    doctorTeamMemberDTOList.add(doctorTeamMemberDTO);
                }
                doctorTeamBaseInfo.setDoctorTeamMemberDTOList(doctorTeamMemberDTOList);

            }
        }
        return doctorTeamBaseInfo;
    }

    @Override
    public Map checkEnterDiag(Long rxId, String userPin) {
        logger.info("ImServiceImpl.checkEnterDiag,rxId={},userPin={}", rxId, userPin);
        JsfResult<RxInfoDTO> rxInfoByRxId = rxCenterPatientExportService.getRxInfoByRxId(rxId, userPin);
        if(rxInfoByRxId == null || !BusinessErrorCode.SUCCESS.getCode().equals(rxInfoByRxId.getCode())){
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        RxInfoDTO data = rxInfoByRxId.getData();
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(data.getDiagId(), userPin);
        logger.info("ImServiceImpl.checkEnterDiag,rxId={},result={}", rxId, JsonUtil.toJSONString(result));
        if(result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        DiagInfoDTO diagInfoDTO = result.getData();
        List<String> sidListUser = getSidListUser(diagInfoDTO);
        boolean enterDiag = getNethpPatientRelation(sidListUser);
        logger.info("ImServiceImpl.checkEnterDiag,rxId={},enterDiag={}", rxId, enterDiag);
        Map map = new HashMap();
        if(enterDiag){
            map.put("type", 1);
            map.put("diagId", diagInfoDTO.getPlatformDiagId());
        } else {
            map.put("type", 0);
        }
        return map;
    }

    @Override
    public RightImDTO rightEnterIm(Long orderId, String uerPin) {
        if(orderId ==  null && StringUtil.isBlank(uerPin)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if(orderId != null){
            String sid = DongDongSIdUtil.genSid18(orderId, uerPin, FrontConstant.MESSAGE_SIE_STYLE_18);
            TenantSessionDTO tenantSessionDTO = imQueryExportRpc.queryTenantSession(uerPin, sid, FrontConstant.MESSAGE_SESSION_TYPE);
            return buildRightImDTO(tenantSessionDTO, uerPin);
        }
        if(StringUtil.isNotBlank(uerPin)) {
            //查询这个PIN下的所有会话，获取最新的一条（因为进入IM页有可能通过支付成功页，主站的链接上没有任何参数，所有拿这个PIN最新的会话进去）
            List<TenantSessionDTO> tenantSessionDTOS = imQueryExportRpc.queryTenantSessions(uerPin, FrontConstant.MESSAGE_SESSION_TYPE);
            if (CollectionUtil.isEmpty(tenantSessionDTOS)) {
                return null;
            }
            TenantSessionDTO tenantSessionDTO = tenantSessionDTOS
                    .stream()
                    .sorted(Comparator.comparing(TenantSessionDTO::getCreated).reversed())
                    .findFirst()
                    .orElse(null);
            return buildRightImDTO(tenantSessionDTO, uerPin);
        }
        return null;
    }

    /**
     * 拼接反参
     * @return
     */
    private RightImDTO buildRightImDTO(TenantSessionDTO tenantSessionDTO, String uerPin){
        if(tenantSessionDTO == null){
            logger.info("ImServiceImpl->buildRightImDTO,tenantSessionDTO is null");
            return null;
        }
        if(StringUtil.isBlank(tenantSessionDTO.getInnerData())){
            logger.info("ImServiceImpl->buildRightImDTO,innerData is null");
            return null;
        }
        TenantSessionInner tenantSessionInner = JsonUtil.parseObject(tenantSessionDTO.getInnerData(), TenantSessionInner.class);
        if(tenantSessionInner.getServiceSkuId() == null){
            logger.info("ImServiceImpl->buildRightImDTO,ServiceSkuId is null");
            return null;
        }
        TemplateInfoParam templateInfoParam = new TemplateInfoParam();
        templateInfoParam.setScene("1");
        if(tenantSessionInner.getServiceSkuId() != null) {
            templateInfoParam.setServiceSkuId(tenantSessionInner.getServiceSkuId().toString());
        }
        if(tenantSessionInner.getCommoditySkuId() != null) {
            templateInfoParam.setSkuid(tenantSessionInner.getCommoditySkuId().toString());
        }
        //判断是否上架，未上架就返回空，默认返回都是上架的数据
        List<MessageTemplateInfoDTO> messageTemplateInfoDTOS = messageTemplateInfoExportRpc.queryOnline(templateInfoParam);
        if(CollectionUtil.isEmpty(messageTemplateInfoDTOS)){
            logger.info("ImServiceImpl->buildRightImDTO,messageTemplateInfoDTOS is null");
            return null;
        }
        RightImDTO rightImDTO = new RightImDTO();
        rightImDTO.setSid(tenantSessionDTO.getSid());
        rightImDTO.setOrderId(tenantSessionInner.getOrderId());
        rightImDTO.setFriendSessionId(tenantSessionInner.getFriendSessionId());
        rightImDTO.setSidStyle(tenantSessionInner.getSidStyle());
        rightImDTO.setCommoditySkuId(tenantSessionInner.getCommoditySkuId());
        rightImDTO.setServicePackageId(tenantSessionInner.getServicePackageId());
        rightImDTO.setUserPin(uerPin);
        com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum tenantTypeEnum = com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum.fromCode(tenantSessionDTO.getTenantType());
        rightImDTO.setTenantType(tenantSessionDTO.getTenantType());
        if(tenantTypeEnum != null) {
            rightImDTO.setVenderId(tenantTypeEnum.getVenderId());
        }
        return rightImDTO;
    }

    @Override
    public DoctorDetailDTO ImPageQueryDoctorService(Map<String, Object> paramMap) {
        logger.info("DoctorServiceImpl -> ImPageQueryDoctorService -> param={}", JsonUtil.toJSONString(paramMap));
        DoctorDetailParam param = (DoctorDetailParam) paramMap.get("param");
        Map<String, Object> config = (Map<String, Object>) paramMap.get("config");
        Integer channel = (Integer)paramMap.get("channel");

        DoctorDetailDTO doctorDetailDTO;


        // 主数据接口只支持公域医生信息查询
        if(null == paramMap.get("venderId") || "8888".equals(paramMap.get("venderId").toString())) {
            doctorDetailDTO = doctorBaseInfoService.queryDoctorDetail(param, new JSONObject());
            List<ServiceRecommendDTO> serviceList = getServiceRecommendList(doctorDetailDTO,param);
            if (CollectionUtil.isNotEmpty(serviceList)){
                doctorDetailDTO.setServiceRecommendDTOS(serviceList);
            }

        } else {
            doctorDetailDTO = privateDoctorInfoService.getDoctorHospitalDoctorByVender(param.getDoctorId(), Long.valueOf(paramMap.get("venderId").toString()));
        }

        if (doctorDetailDTO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        logger.info("ImServiceImpl -> ImPageQueryDoctorService, doctorDetailDTO={}", JSON.toJSONString(doctorDetailDTO));
        // 卫材屏蔽 医生推荐服务
        if (null != paramMap.get("businessScene")) {
            if (BusinessSceneEnum.WEI_CAI_OLD_RX_DIAG.getType().equals(Integer.valueOf(paramMap.get("businessScene").toString())) || BusinessSceneEnum.WEI_CAI_NEW_RX_DIAG.getType().equals(Integer.valueOf(paramMap.get("businessScene").toString()))) {
                doctorDetailDTO.setServiceList(new ArrayList<>());
                doctorDetailDTO.setServiceRecommendDTOS(new ArrayList<>());
                return doctorDetailDTO;
            }
        }

        // 私人医生处理逻辑
        privateDoctorProcess(doctorDetailDTO);

        // 医生服务列表配置化替换
        configProcess(doctorDetailDTO, config, param, param.getPin(), channel);

        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        if (channel != null){
            asyncComputeSkuDiscountAmount(param.getPin(), doctorDetailDTO, channel);
        }
        return doctorDetailDTO;
    }

    /**
     * 获取推荐位-推荐服务
     * https://cf.jd.com/pages/viewpage.action?pageId=1045173722#id-%E5%AE%9A%E5%90%91%E9%97%AE%E8%AF%8A%E8%AE%A2%E5%8D%95%E6%8C%BD%E7%95%99-2%E3%80%81relay%E5%9C%B0%E5%9D%80
     * @param doctorDetailDTO
     * @param param
     * @return
     */
    private List<ServiceRecommendDTO> getServiceRecommendList(DoctorDetailDTO doctorDetailDTO, DoctorDetailParam param ) {
        try {
            // 加试金石切量
            Boolean notRecommend = couponInfoService.serviceRecommendAbResult(param.getPin());
            if (!notRecommend){
                return null;
            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SERVICE_NOT_ACTIVATED_RECOMMENDED_POSITION_CONFIG, "");
            logger.info("ImServiceImpl -> getServiceList, stringConfig={}", JSON.toJSONString(stringConfig));
            if (StringUtils.isBlank(stringConfig)) {
                return null;
            }
            JSONObject configJsonObject = JSON.parseObject(stringConfig);
            List<Integer> serviceTypeList = JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.NONEXISTENT_SERVICE), Integer.class);
            if (CollectionUtil.isEmpty(serviceTypeList)) {
                return null;
            }
            WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
            whetherHaveOrderRightsDTO.setUserPin(param.getPin());
            whetherHaveOrderRightsDTO.setDoctorPin(doctorDetailDTO.getDoctorPin());
            whetherHaveOrderRightsDTO.setDiagType(com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
            Boolean isAfterImage = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
            if (!isAfterImage){
                return null;
            }
            DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
            doctorServiceQueryClientParam.setDocId(param.getDoctorId());
            doctorServiceQueryClientParam.setTenantId(param.getTenantId());
            List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(doctorServiceQueryClientParam);
            if (CollectionUtil.isEmpty(doctorOpenServiceClientDTOS)){
                // 不存在定向服务则推对应的推荐位
                return JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.SERVICE_RECOMMEND), ServiceRecommendDTO.class);
            }
            // 8 OnSellStatus 上架
            List<Integer> collect = doctorOpenServiceClientDTOS.stream().filter(dto -> dto.getOnSellStatus().equals(8)).map(DoctorOpenServiceClientDTO::getServiceGroupType).collect(Collectors.toList());
            if (needPushReferralService(collect, serviceTypeList)) {
                return JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.SERVICE_RECOMMEND), ServiceRecommendDTO.class);
            }
        }catch (Throwable t){
            logger.error("ImServiceImpl -> getServiceList", t);
        }

        return null;
    }

    /**
     * 是否需要推荐服务
     * @param doctorService
     * @param configServiceTypeList
     * @return
     */
    private static boolean needPushReferralService(List<Integer> doctorService, List<Integer> configServiceTypeList) {
        for (Integer serviceType : doctorService) {
            // 如果配置的所有服务该医生都没有，则需要推送推荐服务(只要该医生的服务有一个在配置里面，就不需要显示推荐的服务)
            if (configServiceTypeList.contains(serviceType)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 根据sid 将患者端消息标记为已读
     *
     * @param
     * @param sid of type String
     * @return Boolean
     */
    @Override
    public Boolean markPatientRead(NethpDiagInfo nethpDiagInfo, String sid) {

        boolean result = false;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.IMSERVICEIMPL_MARKPATIENTREAD);
        try {
            logger.info("ImServiceImpl-->markPatientRead,sid={}", sid);
            MarkReadDongDongMessageDTO markReadDongDongMessageDTO = new MarkReadDongDongMessageDTO();
            markReadDongDongMessageDTO.setAppId(DongDongAppIdEnum.PATIENT);
            if (TenantTypeEnum.JD_RMRB.getCode().equals(nethpDiagInfo.getTenantType())) {
                markReadDongDongMessageDTO.setAppId(DongDongAppIdEnum.PATIENT_RMRB);
            }
            markReadDongDongMessageDTO.setSid(sid);
            markReadDongDongMessageDTO.setPin(nethpDiagInfo.getUserPin()); // RxClientUtil.getRxClientDTO(null),
            Result<Boolean> rpcResult = dongDongMessageExport.markReaded(RxClientUtil.getRxClientDTO(null), markReadDongDongMessageDTO);
            logger.info("ImServiceImpl-->markPatientRead,rpc result: {}", JsonUtil.toJSONString(rpcResult));
            // 调用新的清除消息数量
            Result<Boolean> resultClearUnread = imDiagExport.clearUnreadNumByPin(nethpDiagInfo.getUserPin(), sid, 2);
            logger.info("ImRpcImpl-->markDoctorRead,rpc resultClearUnread: {}", JsonUtil.toJSONString(resultClearUnread));
            if (rpcResult != null
                    && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode())
                    && Boolean.TRUE.equals(rpcResult.getData())) {
                result = true;
            } else {
                UmpUtil.getInstance().error(callerInfo);
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("ImServiceImpl-->markPatientRead,cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }

    /**
     * Method whetherDrugInfoCardSendSuccess
     *
     * @param diagId of type Long
     * @return Boolean
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center.method.ImServiceImpl.whetherDrugInfoCardSendSuccess", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean whetherDrugInfoCardSendSuccess(Long diagId) {
        logger.info("ImServiceImpl-->whetherDrugInfoCardSendSuccess,diagId:{}", diagId);
        try {
            String messageId = String.format("%s-%s-%s-%s", MessageTypeEnum.DONGDONG_MSG.name(), MessageSourceEnum.SEND_SKU_CARD.name(), diagId, "druginfocard");
            Result<Boolean> jsfResult = messageProcesserExport.whetherSendSuccess(RxClientUtil.getRxClientDTO(""), messageId);
            logger.info("ImServiceImpl-->whetherDrugInfoCardSendSuccess,jsfresult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("ImServiceImpl-->whetherDrugInfoCardSendSuccess,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "RPC查询消息是否发送成功出错");
    }

    /**
     * 查询diagId或relationId对应该进入的IM页链接
     * @param diagId
     * @param relationId
     * @param userPin
     * @return 返回的String为url,若为空则默认跳转互医IM
     */
    @Override
    public String queryDiagIMJumpUrl(Long diagId, Long relationId, String userPin) {
        String resultUrl = "";
        if (!NumberUtil.isGreaterThanZero(diagId)) {
            //根据医患关系获取问诊单ID
            com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO nethpPatientRelation = imMessageExportRpc.getNethpPatientRelationId(relationId);
            if(nethpPatientRelation == null || !userPin.equals(nethpPatientRelation.getUserPin())){
                throw new BusinessException(AppBusinessErrorCode.INCONSISTENCY_BETWEEN_USERS_AND_PATIENTS_IN_THE_DIAG);
            }
            diagId = nethpPatientRelation.getDiagId();
        }
        if (!NumberUtil.isGreaterThanZero(diagId)) {
            return resultUrl;
        }
        //用问诊单ID查询问诊单详情
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
        if (Objects.nonNull(diagInfoDTO) && Objects.nonNull(diagInfoDTO.getInnerBusinessData()) && Objects.nonNull(diagInfoDTO.getBusinessData())) {
            String businessData = diagInfoDTO.getBusinessData();
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            if (Objects.nonNull(jsonObject) && StringUtil.isNotBlank(jsonObject.getString("graySign"))) {
                String graySign = jsonObject.getString("graySign");
                //判断有无灰度标识，返回imUrl
                //家医IM页链接区分预发和生产。yfb:{"3":"https://u8s0.m.jd.com/JDF_DoctorIm/im?jdfSid="} pro:{"3":"https://hlc.m.jd.com/JDF_DoctorIm/im?jdfSid="}
                String urlJumpConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.GRAY_SIGN_IM_JUMP_URL, "");
                Map<String, String> graySignConfig = JsonUtil.parseObject(urlJumpConfig, new TypeReference<Map<String, String>>() {});
                String imJumpConfig = graySignConfig.get(graySign);
                //如果存在配置，则进一步生成链接
                if (StringUtil.isNotBlank(imJumpConfig)) {
                    String sid = StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid();
                    if (StringUtil.isNotBlank(sid)) {
                        resultUrl = imJumpConfig+sid+"&diagId="+diagId;
                    } else {
                        logger.info("ImServiceImpl.queryDiagIMJumpUrl|问诊单diagId:{}无sid",diagId);
                    }
                }
            }
        }
        return resultUrl;
    }

    @Override
    public List<String> getRecordPicByDiagId(Long diagId, String userPin) {
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.GET_RECORD_PIC_BY_DIAGID_OCR_SWITCH, userPin,true);
        //因为OCR识别存在不准的情况，所以在这里做了一个降级，不抓取图片。
        if(!flag){
            return null;
        }
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
        if(diagInfoDTO == null){
            return null;
        }
        //获取问诊单病情描述信息+聊天记录信息
        List<String> picList = getAllPicByDiag(diagInfoDTO);
        Integer picNum = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.RECORD_PIC_NUM, 9);
        List<String> result = asyOrc(picList);
        if(result.size() >= picNum){
            return result.subList(0, picNum);
        }

        Long doctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId();
        String doctorPin = diagInfoDTO.getReceptionDoctorPin() != null ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin();
        List<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO> queryDiagAfterOrderByDp = doctorPatientExportRpc.queryDiagAfterOrderByDp(userPin, doctorId, doctorPin);
        if(CollectionUtil.isEmpty(queryDiagAfterOrderByDp)){
            return result;
        }
        //获取最近的一个诊后单，理论上同一医患只有一单
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO afterDiagInfoDTO = queryDiagAfterOrderByDp.get(0);
        QueryDiagDetailByDiagIdParam queryDiagDetailByDiagIdParam = new QueryDiagDetailByDiagIdParam();
        queryDiagDetailByDiagIdParam.setDiagId(afterDiagInfoDTO.getPlatformDiagId());
        queryDiagDetailByDiagIdParam.setUserPin(userPin);
        DiagDetailDTO diagDetailDTO = diagDetailInfoRpc.queryDiagDetailByDiagId(queryDiagDetailByDiagIdParam);
        if(diagDetailDTO == null || diagDetailDTO.getDiagExtendsInfo() == null){
            return result;
        }
        //获取诊后单
        String diseasePic = diagDetailDTO.getDiagExtendsInfo().getDiseasePic();
        if(StringUtil.isBlank(diseasePic)){
            return result;
        }
        String[] diseasePicList = diseasePic.split(",");
        //通过诊后单上的主诉卡上的照片信息经过OCR后可以使用的图片进行返回
        List<String> afterResultList = asyOrc(Arrays.asList(diseasePicList));
        if(CollectionUtil.isNotEmpty(afterResultList)){
            result.addAll(afterResultList);
        }
        result = result.stream().distinct().collect(Collectors.toList());
        List<String> picNumList = result.subList(0, result.size() >= picNum ? picNum : result.size());
        return picNumList;
    }

    private List<String> asyOrc(List<String> picList){
        Map<String, CompletableFuture<Boolean>> futureMap = new HashMap<>();
        List<String> picListNew = new ArrayList<>();
        for (String pic : picList) {
            if(!pic.startsWith("https://") && !pic.startsWith("http://")){
                pic = "https://jkimg10.360buyimg.com/imagetools/" + pic;
            }
            picListNew.add(pic);
        }
        for (String pic : picListNew) {

            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Boolean> ocrFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    LogSDKUtil.setTraceId(logId, traceId);
                    Boolean ocr = aiOcrServiceRpc.healthMaterialOcr(pic);
                    return ocr;
                } catch (Exception e) {
                    return false;
                } finally {
                    LogSDKUtil.setTraceIdNull();
                }
            }, PfinderContext.executorWrapper(threadPoolTaskExecutor));
            futureMap.put(pic, ocrFuture);
        }
        List<String> result = new ArrayList<>();
        //通过OCR识别
        futureMap.forEach((key, value)->{
            try {
                Boolean ocrResult = value.get(500, TimeUnit.MILLISECONDS);
                if(ocrResult){
                    result.add(key);
                }
            } catch (Throwable e) {
                logger.error("ImServiceImpl->getRecordPicByDiagId,error", e);
            }
        });
        return result;
    }

    private List<String> getAllPicByDiag(com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO){
        List<String> picList = new ArrayList<>();
        ImPicLimit param=new ImPicLimit();
        param.setDiagId(diagInfoDTO.getPlatformDiagId().toString());
        param.setStartNum(0);
        param.setEndNum(20);
        param.setDpin(diagInfoDTO.getReceptionDoctorPin());
        param.setPid(diagInfoDTO.getPatientId());
        param.setTenantType(diagInfoDTO.getTenantType());
        //获取问诊单聊天记录中发的图片
        List<ImPictureDTO> imPic = null;
        try {
            imPic = imDiagQueryExportRpc.getImPic(param);
        } catch (Throwable e) {
            logger.error("ImServiceImpl->getRecordPicByDiagId,error", e);
        }
        if(CollectionUtil.isNotEmpty(imPic)){
            for (ImPictureDTO imPictureDTO : imPic) {
                if(!Objects.equals(imPictureDTO.getStatus(), 1)){
                    continue;
                }
                picList.add(imPictureDTO.getUrl());
            }
        }
        return picList;
    }

    /**
     *
     * @param pin
     * @param doctorDetailDTO
     */
    private void asyncComputeSkuDiscountAmount(String pin, DoctorDetailDTO doctorDetailDTO, Integer channel) {

        logger.info("DoctorServiceImpl -> asyncComputeSkuDiscountAmount param pin={} doctorDetailDTO={} channel={}", pin,JsonUtil.toJSONString(doctorDetailDTO),channel);
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for (Services services : doctorDetailDTO.getServiceList()) {
            //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价

            Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(services,pin,channel, MDC.get(SystemConstant.RX_LOGID), false);
            futuresAmount.add(amountFuture);
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("DoctorServiceImpl -> asyncComputeSkuDiscountAmount --> future.get", e);
            }
        }
    }

    /**
     * 配置化替换处理
     *
     * @param doctorDetailDTO 医生详情
     * @param config 配置信息
     */
    private void configProcess(DoctorDetailDTO doctorDetailDTO, Map<String, Object> config, DoctorDetailParam param, String pin, Integer channel) {

        if (doctorDetailDTO == null || CollectionUtil.isEmpty(doctorDetailDTO.getServiceList()) || MapUtils.isEmpty(config)){
            return;
        }

        Map<String, Map<String, Object>> serviceList = (Map<String, Map<String, Object>>) config.get("serviceList");
        if (MapUtils.isEmpty(serviceList)) {
            return;
        }

        Boolean existDiagAfter = false;
        // 查询是否为诊后订单, 影响排序
        Boolean newSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "have_after_order", true);
        if (newSwitch) {
            List<Map<String, Object>> afterOrder = afterPreDiagorderService.queryDiagAfterOrder(param.getPin(), param.getDoctorId());
            existDiagAfter = CollectionUtil.isNotEmpty(afterOrder);
        } else {
            existDiagAfter = afterPreDiagorderService.checkExistDiagAfter(param.getDoctorId(), param.getPin());
        }

        // 对配置服务排序
        List<Map.Entry<String, Map<String, Object>>> sortServiceList = new ArrayList<>(serviceList.entrySet());
        try {
            if (Objects.nonNull(existDiagAfter) && existDiagAfter) {
                sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("diagAftersort").toString())));
            } else {
                sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("sort").toString())));
            }
        } catch (Exception e) {
            logger.error("ImServiceImpl->configProcess->sortServiceList error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.IM_RECOMMEND_SERVICE_SORT_ERROR, String.format("IM推荐医生服务排序异常：traceId=%s, error= %s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }

        // 抽取医生详情内的服务信息
        int suifangNum = 0;
        Map<String, Services> serviceMap = Maps.newHashMapWithExpectedSize(doctorDetailDTO.getServiceList().size());
        for (Services services : doctorDetailDTO.getServiceList()) {
            String serviceKey;
            // 不需要sceneCode作为key的配置
            String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.SERVICETYPE_BUSINESSSCENE_NO_SCENECODE, "");
            List<String> serviceKeyList = JsonUtil.parseArray(json,String.class);
            serviceKey = services.getServiceTypeId() + "_" +services.getBusinessTypeId();
            if (CollectionUtil.isNotEmpty(serviceKeyList) && !serviceKeyList.contains(serviceKey)) {
                serviceKey = services.getServiceTypeId() + "_" +services.getBusinessTypeId()+ "_" +services.getMainSceneCode();
            }
            // 随访服务（2022/8/10 随访2.0需求中，此处需要屏蔽调0元随访服务）：1. 计数 2. 获取最低价服务（券后）
            if (services.getServiceTypeId() == 4 && services.getBusinessTypeId() == 23) {
                if ("commonZero".equals(services.getMainSceneCode())) {
                    continue;
                }
                // 计数
                suifangNum++;
                try {
                    // 获取随访服务券后价
                    if (services.getSkuId() != null && StringUtil.isNotBlank(pin) && channel != null) {
                        CouponResultVO couponResultVO = getOrderSum(services.getSkuId(), pin, channel);
                        BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
                        logger.info("ImServiceImpl#configProcess -> orderSum={}, currentPrice={}", orderSum, services.getCurrentPrice());
                        if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0){
                            services.setCurrentPrice(orderSum.stripTrailingZeros().toPlainString());
                            services.setJdPrice(couponResultVO.getOrderDueSum().stripTrailingZeros().toPlainString());
                        }
                    }
                    // 如果map中已有随访服务，比较价格，当次价格低则覆盖
                    if (serviceMap.get(serviceKey) != null) {
                        Services oldService = serviceMap.get(serviceKey);
                        String oldPrice = oldService.getCurrentPrice();
                        BigDecimal oldBigDecimal = new BigDecimal(oldPrice);
                        String newPrice = services.getCurrentPrice();
                        BigDecimal newBigDecimal = new BigDecimal(newPrice);
                        if (newBigDecimal.compareTo(oldBigDecimal) < 0){
                            serviceMap.put(serviceKey, services);
                        }
                    } else {
                        serviceMap.put(serviceKey, services);
                    }
                } catch (Exception e) {
                    logger.error("ImServiceImpl#configProcess -> foreach has error, services={}", JsonUtil.toJSONString(services));
                    serviceMap.put(serviceKey, services);
                }
            } else {
                serviceMap.put(serviceKey, services);
            }

        }
        List<Services> servicesList = new LinkedList<>();
        // 循环处理服务信息
        for (Map.Entry<String, Map<String, Object>> configServiceInfo : sortServiceList) {
            try {
                Services servicesInfo = serviceMap.get(configServiceInfo.getKey());
                if (servicesInfo == null) {
                    continue;
                }
                Map<String, Object> configMap = configServiceInfo.getValue();
                // 校验规则
                if (Objects.nonNull(configMap.get("checkRule"))) {
                    CheckRuleService checkRuleService = checkRuleServiceMap.get(configMap.get("checkRule").toString());
                    if (Objects.nonNull(checkRuleService)) {
                        Boolean checkRuleResult = checkRuleService.imServiceCheckRule(doctorDetailDTO, configMap, pin);
                        if (!checkRuleResult) {
                            continue;
                        }
                    }
                }
                logger.info("DoctorServiceImpl -> configProcess -> serviceMap={}, serviceKey={}, servicesInfo={}, configMap={}", JsonUtil.toJSONString(serviceMap), configServiceInfo.getKey(), JsonUtil.toJSONString(servicesInfo), JsonUtil.toJSONString(configMap));
                if (configMap.get("skuLinkUrl") != null && StringUtil.isNotBlank(configMap.get("skuLinkUrl").toString())) {
                    Map<String, Object> contextParam = new HashMap<>();
                    contextParam.put("doctorDetail", doctorDetailDTO);
                    String skuLinkUrl = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(configMap.get("skuLinkUrl").toString()), JsonUtil.toJSONStringWithDateFormat(contextParam));
                    logger.info("DoctorServiceImpl -> configProcess -> skuLinkUrl={}", skuLinkUrl);
                    servicesInfo.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
                }
                if (configMap.get("mainTitle") != null && StringUtil.isNotBlank(configMap.get("mainTitle").toString())) {
                    if (servicesInfo.getServiceTypeId() == 4 && servicesInfo.getBusinessTypeId() == 23) {
                        TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
                        templateQueryBySkuIdParam.setSkuId(servicesInfo.getSkuId());
                        SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
                        if (surveyTemplateDTO == null) {
                            logger.error("PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 模板随访信息获取失败");
                            servicesInfo.setServiceTypeName(configMap.get("mainTitle").toString());
                        } else {
                            if (suifangNum > 1) {
                                servicesInfo.setServiceTypeName(configMap.get("mainTitle").toString());
                            } else {
                                servicesInfo.setServiceTypeName(surveyTemplateDTO.getTemplateName());
                                servicesInfo.setSurveyLength(surveyTemplateDTO.getTaskDays());
                            }
                        }
                    } else {
                        servicesInfo.setServiceTypeName(configMap.get("mainTitle").toString());
                    }
                }
                if (configMap.get("secondaryTitle") != null && StringUtil.isNotBlank(configMap.get("secondaryTitle").toString())) {
                    servicesInfo.setSecondaryTitle(configMap.get("secondaryTitle").toString());
                }
                if (configMap.get("skuIcon") != null && StringUtil.isNotBlank(configMap.get("skuIcon").toString())) {
                    servicesInfo.setSkuIcon(configMap.get("skuIcon").toString());
                }
                if (configMap.get("labelList") != null) {
                    List<Map> labelList = JsonUtil.parseArray(configMap.get("labelList").toString(), Map.class);
                    if (CollectionUtil.isNotEmpty(labelList)) {
                        List<Map> removeList = Lists.newArrayListWithCapacity(labelList.size());
                        for (Map labelmap : labelList) {
                            if (labelmap.get("labelCode") != null && "freeClinic".equals(labelmap.get("labelCode").toString())) {
                                if (servicesInfo.getActivityType() == null || servicesInfo.getActivityType() != 1
                                        || servicesInfo.getActivityRemainingNum() == null || servicesInfo.getActivityRemainingNum() <= 0) {
                                    removeList.add(labelmap);
                                }
                            }
                        }
                        if (removeList.size() > 0) {
                            labelList.removeAll(removeList);
                        }
                        servicesInfo.setLabelList(labelList);
                    }
                }
                if (configMap.get("diagTime") != null && StringUtil.isNotBlank(configMap.get("diagTime").toString())) {
                    servicesInfo.setDiagTime(configMap.get("diagTime").toString());
                } else if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_TIME_SWITCH, true)) {
                    String diagTime;
                    if((servicesInfo.getServiceTypeId() == 1 || servicesInfo.getServiceTypeId() == 2) && servicesInfo.getBusinessTypeId() == 0){
                        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                        clientParam.setSkuId(servicesInfo.getSkuId());
                        clientParam.setTenantId(param.getTenantId());
                        clientParam.setDocId(param.getDoctorId());
                        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
                        if(doctorServiceInfoClientDTO == null){
                            diagTime = "48小时";
                        }else {
                            Integer serviceLength = null;
                            if(servicesInfo.getServiceTypeId() == 1){
                                serviceLength = doctorServiceInfoClientDTO.getServiceLength();
                            }else {
                                serviceLength = doctorServiceInfoClientDTO.getTelephoneServiceLength();
                            }

                            if(serviceLength == null || serviceLength < 300){
                                diagTime = "48小时";
                            } else {
                                diagTime = TimeUtil.minuteToHour(serviceLength);
                                logger.info("DoctorServiceImpl -> reSetDiagTime -> hour={}", diagTime);
                            }
                        }
                        servicesInfo.setDiagTime(diagTime);
                    }
                }
                // 便捷复诊功能开关开关
                Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
                if (fastServiceFlag) {
                    // 根据配置设置轮次信息
                    servicesInfo.setSessionRound((Integer) configMap.get("customSessionRound"));
                }
                servicesList.add(servicesInfo);
            } catch (Throwable e) {
                logger.info("DoctorServiceImpl -> configProcess -> config process error", e);
            }
        }
        logger.info("DoctorServiceImpl -> configProcess -> servicesList={}", JsonUtil.toJSONString(servicesList));
        doctorDetailDTO.setServiceList(servicesList);
    }

    /**
     * 获取优惠后的实付金额
     * @return
     */
    private CouponResultVO getOrderSum(Long skuId,String userPin,Integer channel){
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setUserPin(userPin);
        couponRequestDTO.setSkuId(skuId);
        couponRequestDTO.setChannel(channel);
        logger.info("ImServiceImpl#getOrderSum couponRequestDTO={}", JsonUtil.toJSONString(couponRequestDTO));
        CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
        logger.info("ImServiceImpl#getOrderSum couponResultVO={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }


    /**
     * 私人医生处理
     * 多个私人医生取价格最低的
     *
     * @param doctorDetailDTO 医生详情
     */
    private void privateDoctorProcess(DoctorDetailDTO doctorDetailDTO) {

        if (doctorDetailDTO == null || CollectionUtil.isEmpty(doctorDetailDTO.getServiceList())){
            return;
        }

        List<Services> removeList = new ArrayList<>();
        Services serviceInfo = null;
        for (Services service : doctorDetailDTO.getServiceList()) {
            if (service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 8) {
                if (serviceInfo != null) {
                    if (new BigDecimal(service.getJdPrice()).compareTo(new BigDecimal(serviceInfo.getJdPrice())) > 0) {
                        removeList.add(service);
                    } else {
                        removeList.add(serviceInfo);
                        serviceInfo = service;
                    }
                } else {
                    serviceInfo = service;
                }
            }
        }
        doctorDetailDTO.getServiceList().removeAll(removeList);
        logger.info("ImServiceImpl -> privateDoctorProcess, removeList={}, ServiceList={}", JSON.toJSONString(removeList), JSON.toJSONString(doctorDetailDTO.getServiceList()));
    }


    /**
     * 获取该用户所有的sid
     * @param nethpDiagInfo
     * @return
     */
    private List<String> getSidListUser(DiagInfoDTO nethpDiagInfo){
        //因为单聊和群里要使用GID所有直接使用这个值去查询医患关系
        if(DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(nethpDiagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(nethpDiagInfo.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(nethpDiagInfo.getDiagType())){
            List<String> sidList = new ArrayList<>();
            sidList.add(nethpDiagInfo.getGid() != null ? nethpDiagInfo.getGid() : nethpDiagInfo.getSid());
            return sidList;
        }
        ImQuerySidDTO sidDTO = new ImQuerySidDTO();
        sidDTO.setPatientUserPin(nethpDiagInfo.getUserPin());
        sidDTO.setPatientId(nethpDiagInfo.getPatientId()+"");
        String doctorPin = nethpDiagInfo.getReceptionDoctorPin() != null ? nethpDiagInfo.getReceptionDoctorPin() : nethpDiagInfo.getDoctorPin();
        sidDTO.setDoctorPin(doctorPin);
        sidDTO.setTenantTypes(TenantTypeUtil.getTenantTypeList(nethpDiagInfo.getTenantType()));
        ImQuerySidResultDTO imQuerySidResultDTO = reportExportRpc.queryHistorySession(sidDTO);

        return imQuerySidResultDTO.getSids();
    }
    /**
     * 获取医患关系
     *         //问题：当用户点击历史单时，有可能这单为旧的会话ID，所以无法通过现有数据（医患关系表仅仅支持sid查询，此时无法确定到该医患的最新sid）查询医患关系表，
     *         //解决方案：查询该医患所有的sid集合，利用sid集合遍历查询医患关系，理论为集合最后一个为最新sid，所有正常情况下第一个即可匹配到。
     * @param sids
     * @return
     */
    private boolean getNethpPatientRelation(List<String> sids){
        PatientRelationBaseDTO nethpPatientRelation = null;
        if(CollectionUtil.isEmpty(sids)){
            return false;
        }
        Collections.reverse(sids);
        for(String sid : sids){
            // 查询删除时间线、图文最后一单
            nethpPatientRelation = reportExportRpc.getPatientRelationBysid(sid);
            logger.info("NethpDiagInfoServiceImpl-->getNethpPatientRelation,sid={},nethpPatientRelation={}", sid, JsonUtil.toJSONString(nethpPatientRelation));
            if(nethpPatientRelation != null){
                break;
            }
        }
        logger.info("NethpDiagInfoServiceImpl-->getRaletionshipNewDiag,nethpPatientRelation={}", JsonUtil.toJSONString(nethpPatientRelation));
        if(nethpPatientRelation == null || (nethpPatientRelation.getTextDiagId() == null && nethpPatientRelation.getVideoDiagId() == null)){
            logger.info("NethpDiagInfoServiceImpl-->getRaletionshipNewDiag,图文最新单和视频最新单为null，所有不支持进入问诊");
            return false;
        }
        return true;
    }
}
