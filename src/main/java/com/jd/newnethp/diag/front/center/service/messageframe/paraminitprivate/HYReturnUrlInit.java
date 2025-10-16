package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.FulfilFinishData;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.LandPageEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.Date;

/**
 * 其他人 勿用。离线消息专用
* @ClassName : HYReturnUrlInit
* @Description :  互医返回跳转url
* @Author : ext.guoshuai5
* @Date: 2022/7/1 9:38
*/
@Service
public class HYReturnUrlInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(HYReturnUrlInit.class);


    /**
     * 迁移自消息的服务
     */
    @Autowired
    private ShortUrlService shortUrlService;

    @Resource
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String pagepath = "";
        ChatMessage chatMessage = null;
        try {
            //设置URL
            String url;
            chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
            Object diagId = sendMessageData.getParam().get("diagId");
            Long venderId = chatMessage.getBody().getChatinfo().getVenderId();
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT.getKey());
            if (null != diagInfo) {
                venderId = diagInfo.getVenderId();
            }
            if(VenderIdEnum.HUIAI.getId().equals(venderId) || VenderIdEnum.ANDING.getId().equals(venderId)){
                return FrontConstant.EMPYT_STR;
            }
            String sid = chatMessage.getBody().getChatinfo().getSid();
            PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(sid);
            url = shortUrlService.buildUrl(LandPageEnum.IM_WITHOUT_DIAG.name(), venderId, patientRelationBaseDTO.getRelationId());
//            if(diagId != null) {
//                url = shortUrlService.buildUrl(LandPageEnum.IM.name(), venderId, diagId);
//            } else {
//                PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(sid);
//                url = shortUrlService.buildUrl(LandPageEnum.IM_WITHOUT_DIAG.name(), venderId, patientRelationBaseDTO.getRelationId());
//            }
            pagepath = URLEncoder.encode(url, "utf-8");
        } catch (DataInitException de) {
            logger.error("HYReturnUrlInit#initData -> has DataInitException, chatMessage={}", JsonUtil.toJSONString(chatMessage), de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("HYReturnUrlInit#initData -> has error, chatMessage={}", JsonUtil.toJSONString(chatMessage), e);
        }
        logger.info("HYReturnUrlInit#initData -> pagepath={}", pagepath);
        return pagepath;


    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.HY_URL_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.HY_URL_INIT.getKey();
    }

}