package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.jsf.gd.util.JsonUtils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.data.extract.export.dto.DoctorSortScoreDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DoctorCardConfigVO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DoctorOtherInfoDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorIndexQueryExportRpc;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description:* 卡片内容：
 * * 1. 实名认证、资质已审核，为固定标签（后端返回）
 * * 2. 医生头像、医生姓名、医生职称，
 * * 使用${doctorBaseInfoClientDTO.xxx}获取
 * * 3. 从业年限，单独接口提供，接口咨询
 * * 4. 营销类标签，单独接口提供，接口咨询
 * * 5. 好评数（少于90%不返回）、接单数（低于100不返回），单独接口提供，接口咨询 com.jd.nethp.data.extract.export.DoctorIndexQueryExport#queryCommonDoctorIndex
 * *
 * *
 * * 跳转链接：
 * * 1. 咨询  提供链接地址，后端拼接医生id
 * * @Author:liuliangliang1
 * * @date:2022/9/21 16:03
 * @Author:liuliangliang1
 * @date:2022/9/21 16:00
 */
@Service
public class DoctorOtherInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorOtherInfoInit.class);


    @Autowired
    private DoctorIndexQueryExportRpc doctorIndexQueryExportRpc;

    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AutoUmpUtil autoUmpUtil;

    //患者好评率
    private static final Integer PATIENT_EVALUATION_RATE = 6;

    //接诊人数
    private static final Integer RECEIVE_PATIENT_NUM = 7;

    //打标type：1-医生分类；2-营销标签
    public static final Integer MASKER_TYPE = 2;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DoctorOtherInfoDTO doctorOtherInfoDTO = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            logger.info("DoctorOtherInfoInit#initData   diagInfo:{}", JsonUtils.toJSONString(diagInfo));
            if (null == diagInfo) {
                logger.info("DoctorOtherInfoInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            //构建医生卡片信息
            doctorOtherInfoDTO = buildDoctorCardInfo(diagInfo.getDoctorId());
        } catch (DataInitException de) {
            logger.error("DoctorOtherInfoInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DoctorOtherInfoInit#initData -> has error", e);
        }
        logger.info("DoctorOtherInfoInit#initData -> doctorOtherInfoDTO={}", JSONObject.toJSONString(doctorOtherInfoDTO));
        return doctorOtherInfoDTO;
    }

    private DoctorOtherInfoDTO buildDoctorCardInfo(Long doctorId) {
        logger.info("DoctorOtherInfoInit -> buildDoctorCardInfo doctorId:{}", doctorId);
        //ducc获取医生卡片显示阈值配置
        String doctorCardConfigVOString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_RELAY_CARD_CONFIG, "");
        logger.info("DoctorOtherInfoInit -> buildDoctorCardInfo doctorCardConfig:{}", doctorCardConfigVOString);
        if (StringUtil.isEmpty(doctorCardConfigVOString)) {
            logger.error("DoctorOtherInfoInit -> buildDoctorCardInfo   ducc获取医生卡片配置信息失败");
            return null;
        }
        DoctorCardConfigVO doctorCardConfigVO = JsonUtils.parseObject(doctorCardConfigVOString, DoctorCardConfigVO.class);
        //构建返回结果DTO
        DoctorOtherInfoDTO doctorOtherInfoDTO = new DoctorOtherInfoDTO();
        //设置通用标签
        doctorOtherInfoDTO.setCommonLabels(FrontConstant.DOCTOR_COMMENT_LABELS);
        //点击医生卡片的跳转链接
        doctorOtherInfoDTO.setJumpUrl(FrontConstant.DOCTOR_INDEX_PAGE_PREFIX + doctorId);
        try {
            //查询医生好评率  接单数
            List<DoctorSortScoreDTO> doctorSortScoreDTOS = doctorIndexQueryExportRpc.queryCommonDoctorIndex(doctorId, null);
            logger.info("DoctorOtherInfoInit#buildDoctorCardInfo -> doctorSortScoreDTOS={}", JSONObject.toJSONString(doctorSortScoreDTOS));
            if (!CollectionUtil.isEmpty(doctorSortScoreDTOS)) {
                //设置好评率
                Double goodRatio = null;
                for (DoctorSortScoreDTO doctorSortScoreDTO : doctorSortScoreDTOS) {
                    //PATIENT_EVALUATION_RATE(6,"患者好评率")
                    if (doctorSortScoreDTO.getScoreType().equals(PATIENT_EVALUATION_RATE)) {
                        goodRatio = doctorSortScoreDTO.getScore();
                    }
                }
                //好评率大于90%(ducc配置) 返回
                logger.info("DoctorOtherInfoInit#buildDoctorCardInfo 当前好评率goodRatio:{},好评率阈值goodRatio:{}",goodRatio,doctorCardConfigVO.getGoodRatio());
                if (null != goodRatio && doctorCardConfigVO.getGoodRatio() != null && goodRatio > doctorCardConfigVO.getGoodRatio()) {
                    doctorOtherInfoDTO.setGoodRatio(goodRatio.toString());
                }
                //设置接单数
                Double orderReceiveNum = null;
                for (DoctorSortScoreDTO doctorSortScoreDTO : doctorSortScoreDTOS) {
                    //RECEIVE_PATIENT_NUM(7,"接诊人数")
                    if (doctorSortScoreDTO.getScoreType().equals(RECEIVE_PATIENT_NUM)) {
                        orderReceiveNum = doctorSortScoreDTO.getScore();
                    }
                }
                //接单数大于100(ducc配置) 返回
                logger.info("DoctorOtherInfoInit#buildDoctorCardInfo 当前接单数orderReceiveNum:{},接单数阈值orderReceiveNum:{}",orderReceiveNum,doctorCardConfigVO.getOrderReceiveNum());
                if (orderReceiveNum != null && doctorCardConfigVO.getOrderReceiveNum() != null && orderReceiveNum >= doctorCardConfigVO.getOrderReceiveNum()) {
                    doctorOtherInfoDTO.setOrderReceiveNum(orderReceiveNum.intValue() + "");
                }
            }
            //调用rpc设置医生营销标签
            DoctorDetailClientParam param = new DoctorDetailClientParam();
            param.setDoctorId(doctorId);
            param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(param);
            logger.info("DoctorOtherInfoInit#buildDoctorCardInfo -> doctorInfoDetailClientDTO={}", JSONObject.toJSONString(doctorInfoDetailClientDTO));
            if (doctorInfoDetailClientDTO != null && doctorInfoDetailClientDTO.getDoctorTagDTOMap() != null) {
                Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap =
                        doctorInfoDetailClientDTO.getDoctorTagDTOMap();
                //获取营销标签数据
                List<DoctorTagClientDTO> doctorTagClientDTOS = doctorTagDTOMap.get(MASKER_TYPE);
                List<String> marketingLabelsList = null;
                if (!CollectionUtil.isEmpty(doctorTagClientDTOS)) {
                    marketingLabelsList = doctorTagClientDTOS.stream().map(x -> {
                        return x.getDictionaryDesc();
                    }).collect(Collectors.toList());
                }
                if (!CollectionUtil.isEmpty(marketingLabelsList)) {
                    doctorOtherInfoDTO.setMarketingLabels(marketingLabelsList.toArray(new String[marketingLabelsList.size()]));
                }
            }
        } catch (Exception e) {
            logger.error("DoctorOtherInfoInit#buildDoctorCardInfo -> 执行异常", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.DOCTOROTHERINFO_INIT_ERROR, "DoctorOtherInfoInit初始化异常，请查看初始化类中rpc接口调用，logId=" + MDC.get(SystemConstant.RX_LOGID));
            return null;
        }
        return doctorOtherInfoDTO;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.DOCTOR_OTHER_INFO_DTO_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.DOCTOR_OTHER_INFO_DTO_INIT.getKey();
    }
}
