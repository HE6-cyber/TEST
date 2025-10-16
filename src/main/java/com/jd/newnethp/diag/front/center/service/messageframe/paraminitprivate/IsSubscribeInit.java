package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.hub.export.dto.WechatTemplateSubscribeDTO;
import com.jd.hub.export.param.SearchTemplateSubParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @ClassName : IsSubscribeInit
* @Description :  是否订阅微信模板
* @Author : ext.guoshuai5
* @Date: 2022/6/29 18:42
*/
@Deprecated
@Service
public class IsSubscribeInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(IsSubscribeInit.class);


    @Autowired
    private WxServiceRpc wxServiceRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String templateId = "B0eVXi6d24Lc4jbFsf0di4Sp-sbmg77EAzcD68lPvG8";
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("IsSubscribeInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            //判断是否订阅
            SearchTemplateSubParam subParam = new SearchTemplateSubParam();
            subParam.setUserPin(diagInfo.getUserPin());
            subParam.setAppId("wx405077c71110dad9");
            List<WechatTemplateSubscribeDTO> wechatTemplateSubscribeDTOS = wxServiceRpc.findWechatTemplateSub(subParam);
            logger.info("IsSubscribeInit-->initData, 返回的订阅列表：wechatTemplateSubscribeDTOS={}", JSONObject.toJSONString(wechatTemplateSubscribeDTOS));
            if (wechatTemplateSubscribeDTOS != null && wechatTemplateSubscribeDTOS.size() > 0) {
                for (WechatTemplateSubscribeDTO wechatTemplateSubscribeDTO : wechatTemplateSubscribeDTOS) {
                    if (wechatTemplateSubscribeDTO.getTemplateId().equals(templateId) && Integer.valueOf(1).equals(wechatTemplateSubscribeDTO.getStatus())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception de) {
            logger.error("IsSubscribeInit#initData -> has error", de);
            return false;
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.IS_SUBSCRIBE_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.IS_SUBSCRIBE_INIT.getKey();
    }

}