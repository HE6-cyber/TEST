package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.common.Result;
import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.nethp.export.service.DoctorExportToDoctorAppService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DoctorInfoVO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagTypeCheckUtil;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorDTO;
import com.jd.pop.nethp.base.export.service.standard.HospitalDoctorExportService;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * doctorInfoByVenderId初始化
 * 【注】如只需要医生基本信息，请使用 DoctorBaseInfoClientDTOInit
 * @author chenweixu3
 * @date 2021-04-19 18:27
 */
@Service
public class DoctorInfoByVenderIdInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorInfoByVenderIdInit.class);

    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private DoctorExportToDoctorAppService doctorExportToDoctorAppServiceJsf;
    @Autowired
    private HospitalDoctorExportService hospitalDoctorExportService;
    @Autowired
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DoctorInfoVO doctorInfoByVenderId = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("DoctorInfoByVenderIdInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Long doctorId = diagInfo.getDoctorId();
            String doctorPin = diagInfo.getDoctorPin();
            Long venderId = diagInfo.getVenderId();
            String tenantType = diagInfo.getTenantType();
            // 优化查询开关
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_DOCTOR_INFO_BY_VENDER_ID_INIT_SWITCH, true)) {
                // 2022.12.26这个美丽的夜晚，经与艳国沟通
                // JD1000、PET1000、JD8888、JD1111、JD1112、JD1113 + PUBLIC_PRIVATE_TENANT_LIST 在主数据为公域模式查询
                // 该接口兼容私域模式查询，但要将venderId转成字符串放在tenantId字段上
                // 测试数据：
                // 私域模式
                // doctor_id	vender_id
                // 232010622801	10213162
                // 282211497645	10277554
                // 259810983384	10381666
                // 261311014081	10391245
                // 283911547606	10608254
                // 305712023325	11750970
                // 305612019610	10511703
                // 公域模式
                // doc_id	tenant_id
                // 282111506402	JD1000
                // 306112042407	JD10165608
                // 301311970807	JD10213162
                // 305112012402	JD10333666
                // 306412038429	JD11470921
                // 310812118804	JD11734513
                // 306512047609	JD11801265
                // 307112061204	JD11801266
                // 306512044002	JD11801465
                // 165610043293	JD8888
                // 300211940804	PET1000
                boolean b = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_DOCTOR_SENSITIVE_INFO_JD_TENANT_ID_LIST, tenantType)
                        || duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PUBLIC_PRIVATE_TENANT_LIST, tenantType);
                DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = queryDoctorSensitiveInfo(doctorId, b ? tenantType : venderId + "");
                doctorInfoByVenderId = new DoctorInfoVO()
                        .setDoctorName(doctorInfoDetailClientDTO.getDoctorName())
                        .setPhone(doctorInfoDetailClientDTO.getPhone())
                        .setFirstDeptName(doctorInfoDetailClientDTO.getDepartmentName())
                        .setSecondDeptName(doctorInfoDetailClientDTO.getSecondDepartName())
                        .setHospitalName(doctorInfoDetailClientDTO.getHospitalName());
            } else {
                if (DiagTypeCheckUtil.whetherPriNhpOrder(venderId)) {
                    // 公私域打通，新增私域医院医生采用新查询方式
                    if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PUBLIC_PRIVATE_TENANT_LIST, tenantType)) {
                        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = queryDoctorSensitiveInfo(doctorId, tenantType);
                        doctorInfoByVenderId = new DoctorInfoVO()
                                .setDoctorName(doctorInfoDetailClientDTO.getDoctorName())
                                .setPhone(doctorInfoDetailClientDTO.getPhone())
                                .setFirstDeptName(doctorInfoDetailClientDTO.getDepartmentName())
                                .setSecondDeptName(doctorInfoDetailClientDTO.getSecondDepartName())
                                .setHospitalName(doctorInfoDetailClientDTO.getHospitalName());
                    } else {
                        HospitalDoctorDTO priDoctorDTO = getPriDoctorInfo(doctorPin, venderId);
                        doctorInfoByVenderId = new DoctorInfoVO()
                                .setDoctorName(priDoctorDTO.getName())
                                .setPhone(priDoctorDTO.getPhone())
                                .setFirstDeptName(priDoctorDTO.getFirstDepartmentName())
                                .setSecondDeptName(priDoctorDTO.getSecondDepartmentName())
                                .setHospitalName(priDoctorDTO.getHospitalName());
                    }
                } else {
                    com.jd.nethp.export.dto.DoctorInfoDTO jdDoctorInfo = getJdDoctorInfo(doctorPin);
                    doctorInfoByVenderId = new DoctorInfoVO()
                            .setDoctorName(jdDoctorInfo.getName())
                            .setPhone(jdDoctorInfo.getPhone())
                            .setFirstDeptName(jdDoctorInfo.getFirstDepartmentName())
                            .setSecondDeptName(jdDoctorInfo.getSecondDepartmentName())
                            .setHospitalName(jdDoctorInfo.getHospitalName());
                }
            }
        } catch (DataInitException de) {
            logger.error("DoctorInfoByVenderIdInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DoctorInfoByVenderIdInit#initData -> has error", e);
        }
        logger.info("DoctorInfoByVenderIdInit#initData -> doctorInfoByVenderId={}", JsonUtil.toJSONString(doctorInfoByVenderId));
        return doctorInfoByVenderId;
    }

    public HospitalDoctorDTO getPriDoctorInfo(String doctorPin, Long venderId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DoctorInfoByVenderIdInit_getPriDoctorInfo");
        logger.info("DoctorInfoByVenderIdInit#getPriDoctorInfo -> doctorPin:{}, venderId:{}", doctorPin, venderId);
        try {
            if (StringUtil.isBlank(doctorPin) || venderId == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "请求参数错误");
            }
            JSFClientInfo jsfClientInfo = new JSFClientInfo();
            jsfClientInfo.setAppId(FrontConstant.JDOS_APP_NAME);
            jsfClientInfo.setAppName(FrontConstant.JDOS_APP_NAME);
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            jsfClientInfo.setTraceArgs(MDC.get(SystemConstant.RX_LOGID));
            jsfClientInfo.setSourceMethod("DoctorInfoByVenderIdInit.getPriDoctorInfo");
            JsfResult<HospitalDoctorDTO> doctorInfoByPin = null;
            doctorInfoByPin = hospitalDoctorExportService.getDoctorInfoByPin(doctorPin, venderId, jsfClientInfo);
            logger.info("DoctorInfoByVenderIdInit#getPriDoctorInfo -> rpc result:{}", JsonUtil.toJSONString(doctorInfoByPin));
            if (doctorInfoByPin != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorInfoByPin.getCode()) && doctorInfoByPin.getData() != null) {
                return doctorInfoByPin.getData();
            } else {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.pop.nethp.base.export.service.standard.HospitalDoctorExportService.getDoctorInfoByPin error");
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoByVenderIdInit#getPriDoctorInfo -> cause error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.pop.nethp.base.export.service.standard.HospitalDoctorExportService.getDoctorInfoByPin error");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    public DoctorInfoDetailClientDTO queryDoctorSensitiveInfo(Long doctorId, String tenantType) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DoctorInfoByVenderIdInit_queryDoctorSensitiveInfo");
        logger.info("DoctorInfoByVenderIdInit#queryDoctorSensitiveInfo -> doctorId={}, tenantType={}", doctorId, tenantType);
        try {
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(doctorId);
            doctorDetailClientParam.setTenantId(tenantType);
            com.jd.medicine.b2c.base.export.domain.JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorSensitiveInfo(doctorDetailClientParam, new NhpClientInfo());
            logger.info("DoctorInfoByVenderIdInit#queryDoctorSensitiveInfo -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            } else {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.queryDoctorSensitiveInfo error");
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoByVenderIdInit#queryDoctorSensitiveInfo -> cause error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.queryDoctorSensitiveInfo error");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    public DoctorInfoDTO getJdDoctorInfo(String doctorPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DoctorInfoByVenderIdInit_getJdDoctorInfo");
        logger.info("DoctorInfoByVenderIdInit#getJdDoctorInfo -> doctorPin:{}", doctorPin);
        try {
            if (StringUtils.isBlank(doctorPin)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "请求参数错误");
            }
            Result<DoctorInfoDTO> doctorInfo = doctorExportToDoctorAppServiceJsf.getDoctorInfoByPin(doctorPin);
            logger.info("DoctorInfoByVenderIdInit#getJdDoctorInfo -> rpc result:{}", JsonUtil.toJSONString(doctorInfo));
            if (doctorInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorInfo.getCode())) {
                return doctorInfo.getData();
            } else {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.nethp.export.service.DoctorExportToDoctorAppService.getDoctorInfoByPin error");
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoByVenderIdInit#getJdDoctorInfo -> cause error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.nethp.export.service.DoctorExportToDoctorAppService.getDoctorInfoByPin error");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORINFOBYVENDERID_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORINFOBYVENDERID_OF_MESSAGE_DATA_INIT.getKey();
    }

}