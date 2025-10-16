package com.jd.newnethp.diag.front.center.service.message;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoQueryDTO;
import com.jd.newnethp.diag.front.center.export.message.dto.CollectMsgParam;
import com.jd.newnethp.diag.front.center.export.message.dto.DoctorTreatmentCardMessageDTO;
import com.jd.newnethp.diag.front.center.export.message.dto.KefuDongDongMsgParam;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 14:11
 */
public interface MessageService {

    /**
     * 医生接诊卡片推送
     *
     * @param doctorTreatmentCardMessageDTO
     * @param rxClientDTO
     * @return
     */
    Boolean sendMessage(RxClientDTO rxClientDTO, DoctorTreatmentCardMessageDTO doctorTreatmentCardMessageDTO);

    /**
     * 接单后发送默认消息
     *
     * @param nethpDiagEventParam
     * @return
     */
    Boolean sendDoctorDongDongDefaultMsg(NethpDiagEventParam nethpDiagEventParam);

    /**
     * 查询前台消息归档
     *
     * @param operationLogInfoQueryDTO
     * @return
     */
    Pagination<OperationLogInfoDTO> getMsgLog(OperationLogInfoQueryDTO operationLogInfoQueryDTO);

    /**
     * 获取小程序scheme
     *
     * @param appId 小程序appid
     * @param query 小程序路径所需参数（可为空）
     * @param path 小程序路径
     * @return
     */
    String getMiniProgramSchemeCode(String appId, String query, String path);

    /**
     * 消息收集
     * @param collectMsgParam
     * @return
     */
    Map<String, Object> collectMsg(CollectMsgParam collectMsgParam);

    /**
     * 异步确认用户暂存消息
     * @param userMessageStorageDTOList
     * @return
     */
    void asyncConfirmUserMessageStorage(List<UserMessageStorageDTO> userMessageStorageDTOList);

    /**
     * 医带患患者发送春节祝福语给医生
     * @param userPin
     * @param wordsId
     * @param doctorPinList
     * @return
     */
    Boolean sendDLPBlessingWords(String userPin, Integer wordsId, List<String> doctorPinList);

    /**
     * 向客服咚咚发送非医消息
     * @param param
     * @return
     */
    Boolean sendKefuDongDongMessageForNonMedical(KefuDongDongMsgParam param);

    /**
     * 催医生开方相关消息发送
     *
     * @param diagId
     * @param userPin
     * @return
     */
    Boolean sendUrgeDocRxMessage(Long diagId, String userPin);

    /**
     * 迁移消息验证接口
     */
    MessageSendResultData checkTransferMsg(SendMessageData sendMessageData);

}