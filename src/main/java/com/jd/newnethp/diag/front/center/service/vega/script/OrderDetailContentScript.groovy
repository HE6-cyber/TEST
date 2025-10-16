package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Lists
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value;

/**
 * 订单详情页的文本信息
 * @author zhangjunyi7
 * @version 1.0
 * @date 2023/5/12 17:38
 */
class OrderDetailContentScript  extends SingletonScript {

    /**
     * 日志
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 问诊单类型
     * 所有定向
     */
    private final static List<Integer> diagTypeList = Lists.newArrayList(
            DiagTypeEnum.IMAGE_TEXT_COMMON.getId(),
            DiagTypeEnum.AFTER_IMAGE_TEXT.getId(),
            DiagTypeEnum.IMAGE_TEXT_YUN_DTP.getId(),
            DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId(),
            DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId(),
            DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId(),
            DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId(),
            DiagTypeEnum.IMAGE_TEXT_SLOW_DIAG.getId(),
            DiagTypeEnum.IMAGE_TEXT_GROUP_COOPERATION.getId(),
            DiagTypeEnum.VIDEO.getId(),
            DiagTypeEnum.PHONE.getId(),
            DiagTypeEnum.PHONE_MENTALITY.getId(),
            DiagTypeEnum.PLUS_SIGN_DIAG.getId(),
            DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId(),
            DiagTypeEnum.INDIAG_PHONE.getId());


    /**
     * 环境
     */
    @Value('${ducc-env}')
    private String env;

    @Autowired
    DoctorSearchRpc doctorSearchRpc

    @Override
    Object run(Binding binding) {
        logger.info("OrderDetailContentScript -> run(); env={}", env)
        // 1、获取上下文
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("OrderDetailButtonFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("OrderDetailContentScript run(); orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        // 设置取消原因
        this.setCancelReason(result)
        // 判断是否为非医, 不是非医则直接返回
        if (!this.isNonDoctor(nethpDiagInfo)) {
            return
        }
        // 初始化扩展信息对象，后续如果外层代码初始化后，则可以直接删除
        this.initExtendMap(result)
        // 获得非医文本
        this.createNonDoctorContent(result)
    }

    /**
     * 初始化扩展信息
     * @param result
     * @return
     */
    private def initExtendMap(MainOrderDetailDTO result) {
        if (!result.getExtendMap()) {
            result.extendMap = [:]
        }
    }

    /**
     * 是定向单
     * @return
     */
    private boolean isDirectional (NethpDiagInfo nethpDiagInfo) {
        //获取问诊单类型
        Integer diagType = nethpDiagInfo.getDiagType()
        if (diagTypeList.contains(diagType)) {
            //封装为您推荐标识
            return true
        }
        return false
    }

    /**
     * 检查医生是否为非医
     * @param doctorId
     * @return
     */
    private boolean isNonDoctor(NethpDiagInfo nethpDiagInfo) {
        def doctorId
        // 定向情况
        if (this.isDirectional(nethpDiagInfo)) {
            doctorId = nethpDiagInfo.getDoctorId()
        } else {
            doctorId = nethpDiagInfo.getReceptionDoctorId()
        }
        //def doctorId = nethpDiagInfo.getReceptionDoctorId()
        if (!doctorId) {
            return false
        }
        DoctorDetailClientParam clientParam = new DoctorDetailClientParam()
        clientParam.setDoctorId(doctorId)
        NhpClientInfo nhpClientInfo = new NhpClientInfo(
                appCode : FrontConstant.APP_ID,
                appToken: "GetYinfatongIndexScript",
                clientIp: IpUtil.getInet4AddressNoException()
        )
        logger.info("OrderDetailContentScript -> isNonDoctor clientParam:{},nhpClientInfo{}",JsonUtil.toJSONString(clientParam), JsonUtil.toJSONString(nhpClientInfo))
        DoctorBaseInfoClientDTO doctorBaseInfoClient = doctorSearchRpc.queryDoctorBaseInfoByDocId(clientParam, nhpClientInfo)
        logger.info("OrderDetailContentScript -> isNonDoctor doctorBaseInfoClient:{}", JsonUtil.toJSONString(doctorBaseInfoClient))
        // doctorBaseInfoClient为空，或者 doctorBaseInfoClient.getProfessionType 不等于1 的情况下，说明是非医，则返回
        if (!1.equals(doctorBaseInfoClient?.getProfessionType())) {
            return true
        }
        return false
    }

    /**
     * 创建非医文本
     */
    private void createNonDoctorContent(MainOrderDetailDTO result) {
        def extendMap = result.getExtendMap()
        // 前端定义的字段名称，看起来不是存文案的，但就是存文案的
        extendMap.nonDoctorContent =  [
                "patientInfo": "咨询人信息",
                "diseaseDesc": "问题描述",
                "showAskDetailText": "查看咨询记录",
                "serviceTypeTitle": "服务类型",
                "reDiagnosisBtnText": "再次咨询"
        ]
    }

    /**
     * 设置取消原因
     * @param result
     */
    private void setCancelReason(MainOrderDetailDTO result) {
        if (CancelReasonCodeEnum.USER_CANCEL_NOT_PAY.getCode() == result.cancelReasonCode) {
            result.cancelReason = "未支付取消订单，已取消"
        }
    }
}
