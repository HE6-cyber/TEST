package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.UserMessageStorageBackDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.trade.center.export.core.dto.PictureDTO;
import com.jd.newnethp.trade.center.export.core.dto.SmallPicInfoDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;


/**
 * 用户消息暂存消息初始化
 *
 * @author zhangshaodi
 * @date 2021-05-24 15:05
 */
@Service
public class DiagReplyUserMessageStorageInit implements MessageDataInit {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        UserMessageStorageBackDTO userMessageStorageBackDTO = null;
        try{
            Long diagId = Long.valueOf(sendMessageData.getParam().get("diagId") + "");
            Integer mesType = Integer.parseInt(sendMessageData.getParam().get("mesType")+"");
            String mesValue=sendMessageData.getParam().get("mesValue") + "";
            Integer id = Integer.parseInt(sendMessageData.getParam().get("id")+"");
            logger.debug("DiagReplyUserMessageStorageInit#initData -> diagId={},mesType={},mesValue={}",diagId,mesType,mesValue);
            userMessageStorageBackDTO = bulidUserMessageStorageBackDTO(mesValue, mesType,id);
        }catch (Exception e){
            logger.debug("DiagReplyUserMessageStorageInit#initData -> has error", e);
        }
        logger.info("DiagReplyUserMessageStorageInit#initData -> userMessageStorageBackDTO={}",JsonUtil.toJSONString(userMessageStorageBackDTO));
        return userMessageStorageBackDTO;
    }

    private UserMessageStorageBackDTO bulidUserMessageStorageBackDTO(String mesValue,Integer mesType,Integer id){
        logger.info("DiagReplyUserMessageStorageInit#bulidUserMessageStorageBackDTO -> mesValue={},mesType={}",mesValue,mesType);
        UserMessageStorageBackDTO userMessageStorageBackDTO = new UserMessageStorageBackDTO();
        userMessageStorageBackDTO.setMesType(mesType);
        userMessageStorageBackDTO.setId(id);
        if (mesType == 3) {
            JSONObject jsonObject = JSONObject.parseObject(mesValue);
            String msgUrl = jsonObject.getString("msg");
            userMessageStorageBackDTO.setDiseasePic(msgUrl);
        } else if (mesType == 2) {
            bulidParam(userMessageStorageBackDTO,mesValue);
        } else {
            userMessageStorageBackDTO.setDiseaseDesc(mesValue);
        }
        return userMessageStorageBackDTO;
    }

    private void bulidParam(UserMessageStorageBackDTO userMessageStorageBackDTO,String mesValue){
        logger.debug("DiagReplyUserMessageStorageInit#bulidParam -> mesValue={}",mesValue);
        JSONObject jsonObject = JSONObject.parseObject(mesValue);
        logger.debug("DiagReplyUserMessageStorageInit#bulidParam -> mesValue={}",JsonUtil.toJSONString(jsonObject));
        String picKey=jsonObject.getString("picKey");
        userMessageStorageBackDTO.setOriginalImgKey(picKey);
        PictureDTO pictureDTO = jsonObject.getObject("originalPicInfoDTO", PictureDTO.class);
        if(pictureDTO!=null){
            userMessageStorageBackDTO.setOriginalImgUrl(pictureDTO.getOriginalUrl());
            userMessageStorageBackDTO.setOriginalImgHeight(pictureDTO.getPicHigh());
            userMessageStorageBackDTO.setOriginalImgWidth(pictureDTO.getPicWide());
        }
        SmallPicInfoDTO smallPicInfoDTO = jsonObject.getObject("smallPicInfoDTO", SmallPicInfoDTO.class);
        if(smallPicInfoDTO!=null){
            userMessageStorageBackDTO.setCompressImgHeight(smallPicInfoDTO.getPicHigh());
            userMessageStorageBackDTO.setCompressImgWidth(smallPicInfoDTO.getPicWide());
            userMessageStorageBackDTO.setCompressImgUrl(smallPicInfoDTO.getOriginalUrl());
            userMessageStorageBackDTO.setCompressImgShortUrl(smallPicInfoDTO.getCompressUrl());
        }
        logger.info("DiagReplyUserMessageStorageInit#bulidParam -> userMessageStorageBackDTO={}",JsonUtil.toJSONString(userMessageStorageBackDTO));
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_USERMESSAGESTORAGE_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_USERMESSAGESTORAGE_OF_MESSAGE_DATA_INIT.getKey();
    }

}