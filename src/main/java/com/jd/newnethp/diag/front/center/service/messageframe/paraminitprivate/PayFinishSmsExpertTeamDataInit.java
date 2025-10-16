package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PayFinishSmsExpertTeamData;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.DoctorIncludeExtendsInfoDTO;
import com.jd.pop.nethp.base.export.dto.TeamScheduleDoctorDTO;
import com.jd.pop.nethp.base.export.param.TeamScheduleDoctorParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService;
import com.jd.pop.nethp.base.export.service.DoctorTeamExportService;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * payFinishSmsExpertTeamData初始化
 *
 * @author chenweixu3
 * @date 2021-06-28 15:27
 */
@Service
public class PayFinishSmsExpertTeamDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(PayFinishSmsExpertTeamDataInit.class);

    @Autowired
    private DoctorTeamExportService doctorTeamExportService;
    @Autowired
    private DoctorInfoForSearchExportService doctorInfoForSearchExportService;
    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        PayFinishSmsExpertTeamData payFinishSmsExpertTeamData = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("PayFinishSmsExpertTeamDataInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            // 双十一优化前置判断，减少调用量，为保险增加开关
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_INIT_PRE_CHECK_SWITCH, false)) {
                if (DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType()) || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfo.getDiagType())) {
                    String doctorPin = diagInfo.getDoctorPin();
                    Long teamId = diagInfo.getTeamId();
                    TeamScheduleDoctorParam teamScheduleDoctorParam = new TeamScheduleDoctorParam();
                    teamScheduleDoctorParam.setCreateDoctorPin(doctorPin);
                    teamScheduleDoctorParam.setTeamId(teamId);
                    Date now = new Date();
                    teamScheduleDoctorParam.setScheduleEndDate(now);
                    teamScheduleDoctorParam.setScheduleStartDate(now);
                    DoctorIncludeExtendsInfoDTO doctorIncludeExtendsInfoDTO = getScheduleDoctorInfoByTeamInfo(teamScheduleDoctorParam);
                    String phone = null;
                    String doctorName = diagInfo.getDoctorName();
                    String patientName = diagInfo.getPatientName();
                    if (doctorIncludeExtendsInfoDTO != null) {
                        phone = doctorIncludeExtendsInfoDTO.getPhone();
                        doctorName = doctorIncludeExtendsInfoDTO.getDocName();
                    }
                    payFinishSmsExpertTeamData = new PayFinishSmsExpertTeamData();
                    payFinishSmsExpertTeamData.setDoctorName(doctorName);
                    payFinishSmsExpertTeamData.setPatientName(patientName);
                    payFinishSmsExpertTeamData.setPhone(phone);
                } else {
                    // doNothing
                }
            } else {
                String doctorPin = diagInfo.getDoctorPin();
                Long teamId = diagInfo.getTeamId();
                TeamScheduleDoctorParam teamScheduleDoctorParam = new TeamScheduleDoctorParam();
                teamScheduleDoctorParam.setCreateDoctorPin(doctorPin);
                teamScheduleDoctorParam.setTeamId(teamId);
                Date now = new Date();
                teamScheduleDoctorParam.setScheduleEndDate(now);
                teamScheduleDoctorParam.setScheduleStartDate(now);
                DoctorIncludeExtendsInfoDTO doctorIncludeExtendsInfoDTO = getScheduleDoctorInfoByTeamInfo(teamScheduleDoctorParam);
                String phone = null;
                String doctorName = diagInfo.getDoctorName();
                String patientName = diagInfo.getPatientName();
                if (doctorIncludeExtendsInfoDTO != null) {
                    phone = doctorIncludeExtendsInfoDTO.getPhone();
                    doctorName = doctorIncludeExtendsInfoDTO.getDocName();
                }
                payFinishSmsExpertTeamData = new PayFinishSmsExpertTeamData();
                payFinishSmsExpertTeamData.setDoctorName(doctorName);
                payFinishSmsExpertTeamData.setPatientName(patientName);
                payFinishSmsExpertTeamData.setPhone(phone);
            }
        } catch (DataInitException de) {
            logger.error("PayFinishSmsExpertTeamDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("PayFinishSmsExpertTeamDataInit#initData -> has error", e);
        }
        logger.info("PayFinishSmsExpertTeamDataInit#initData -> payFinishSmsExpertTeamData={}", JsonUtil.toJSONString(payFinishSmsExpertTeamData));
        return payFinishSmsExpertTeamData;
    }

    private DoctorIncludeExtendsInfoDTO getScheduleDoctorInfoByTeamInfo(TeamScheduleDoctorParam teamScheduleDoctorParam) {
        // 主数据查询排班接口已经下线, 运行一段时间请删除else代码 com.jd.pop.nethp.base.export.service.DoctorTeamExportService.getTeamScheduleDoctorList
        Boolean newSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "getTeamScheduleDoctorList_newLogic_switch", true);
        if (newSwitch) {
            return null;
        } else {
            List<TeamScheduleDoctorDTO> teamScheduleDoctorDTOList = this.getTeamScheduleDoctorList(teamScheduleDoctorParam);
            if (!CollectionUtil.isEmpty(teamScheduleDoctorDTOList) && teamScheduleDoctorDTOList.get(0) != null){
                return this.getDoctorInfoByDoctorId(teamScheduleDoctorDTOList.get(0).getDoctorId());
            }
            return null;
        }
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.PayFinishSmsExpertTeamDataInit.getTeamScheduleDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TeamScheduleDoctorDTO> getTeamScheduleDoctorList(TeamScheduleDoctorParam teamScheduleDoctorParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.PayFinishSmsExpertTeamDataInit.getTeamScheduleDoctorList");
        logger.debug("PayFinishSmsExpertTeamDataInit#getTeamScheduleDoctorList -> teamScheduleDoctorParam:{}", JsonUtil.toJSONString(teamScheduleDoctorParam));
        try {
            JSFClientInfo jsfClientInfo = new JSFClientInfo();
            jsfClientInfo.setAppId(FrontConstant.APP_NAME);
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("PayFinishSmsExpertTeamDataInit.getTeamScheduleDoctorList");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            JsfResult<List<TeamScheduleDoctorDTO>> teamSchedule = doctorTeamExportService.getTeamScheduleDoctorList(teamScheduleDoctorParam, jsfClientInfo);
            logger.debug("PayFinishSmsExpertTeamDataInit#getTeamScheduleDoctorList -> rpc result:{}", JsonUtil.toJSONString(teamSchedule));
            if(teamSchedule != null && BusinessErrorCode.SUCCESS.getCode().equals(teamSchedule.getCode())) {
                return teamSchedule.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("PayFinishSmsExpertTeamDataInit#getTeamScheduleDoctorList -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.JSF_CALL_ERROR);
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.PayFinishSmsExpertTeamDataInit.getDoctorInfoByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorIncludeExtendsInfoDTO getDoctorInfoByDoctorId(Long doctorId) {
        logger.debug("PayFinishSmsExpertTeamDataInit#getDoctorInfoByDoctorId -> doctorId:{}", doctorId);
        if (doctorId == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.PayFinishSmsExpertTeamDataInit.getDoctorInfoByDoctorId");
        try {
            JSFClientInfo jsfClientInfo = new JSFClientInfo();
            jsfClientInfo.setAppId(FrontConstant.APP_NAME);
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("PayFinishSmsExpertTeamDataInit.getDoctorInfoByDoctorId");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            JsfResult<DoctorIncludeExtendsInfoDTO> doctorInfo = doctorInfoForSearchExportService.queryDoctorAndExtendsByDocId(doctorId,jsfClientInfo);
            logger.debug("PayFinishSmsExpertTeamDataInit#getDoctorInfoByDoctorId -> rpc result:{}", JsonUtil.toJSONString(doctorInfo));
            if (doctorInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorInfo.getCode())) {
                return doctorInfo.getData();
            } else {
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService.queryDoctorAndExtendsByDocId error");
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("PayFinishSmsExpertTeamDataInit#getDoctorInfoByDoctorId -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService.queryDoctorAndExtendsByDocId error");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_PAYFINISHSMSEXPERTTEAMDATA_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_PAYFINISHSMSEXPERTTEAMDATA_DATA_INIT.getKey();
    }

}