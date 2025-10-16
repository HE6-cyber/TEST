package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 根据pin和租户ID查询医生基本信息（不包含医生服务、医生标签信息   pin+租户ID）
 * @author chenweixu3
 * @date 2022/3/21 11:21 AM
 **/
@Service
public class DoctorBaseInfoClientDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorBaseInfoClientDTOInit.class);

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        JSONObject jsonObject = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("DoctorBaseInfoClientDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (StringUtil.hasBlank(diagInfo.getDoctorPin(), diagInfo.getTenantType())) {
                logger.info("DoctorBaseInfoClientDTOInit#initData -> 问诊单医生pin或租户为空, diagId={}", diagInfo.getPlatformDiagId());
            } else {
                DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
                queryParam.setDoctorPin(diagInfo.getDoctorPin());
                queryParam.setTenantId(diagInfo.getTenantType());
                logger.debug("DoctorBaseInfoClientDTOInit#queryDoctorBaseInfo -> 入参 queryParam={}", JsonUtil.toJSONString(queryParam));
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
                if (Objects.nonNull(doctorBaseInfoClientDTO)) {
                    String doctorGoodAt = doctorBaseInfoClientDTO.getDocGoodAt();
                    if(StringUtil.isNotBlank(doctorGoodAt)){
                        // 修复医生擅长包含换行符 00010080 无法正常展示 @陈伟旭
                        doctorGoodAt = doctorGoodAt.replaceAll("\n", "");
                        doctorGoodAt = doctorGoodAt.replaceAll("\r", "");
                        // 修复医生擅长超过100字符 00010080 无法正常展示 @张凯
                        if (doctorGoodAt.length() > 100) {
                            doctorGoodAt = doctorGoodAt.substring(0,100) + "...";
                        }
                    }
                    doctorBaseInfoClientDTO.setDocGoodAt(doctorGoodAt);
                    jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(doctorBaseInfoClientDTO));
                    // 称谓 如果是医生的话，主任和副主任叫主任，其他职称和其他职业都叫老师
                    if(Objects.equals(1, doctorBaseInfoClientDTO.getProfessionType())){
                        if(Objects.equals(1,doctorBaseInfoClientDTO.getDoctorTitleId()) || Objects.equals(2,doctorBaseInfoClientDTO.getDoctorTitleId())){
                            jsonObject.put("appellation","主任");
                        }else {
                            jsonObject.put("appellation","老师");
                        }
                    }else {
                        jsonObject.put("appellation","老师");
                    }

                }
            }
        } catch (DataInitException de) {
            logger.error("DoctorBaseInfoClientDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DoctorBaseInfoClientDTOInit#initData -> has error", e);
        }
        logger.info("DoctorBaseInfoClientDTOInit#initData -> jsonObject={}", JsonUtil.toJSONString(jsonObject));
        return jsonObject;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}