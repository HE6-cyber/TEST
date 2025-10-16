package com.jd.newnethp.diag.front.center.service.messageframe;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.message.frame.client.DefaultMessageFrameService;
import com.jdh.nethp.message.frame.domain.MessageLevelManager;
import com.jdh.nethp.message.frame.domain.MsgSendMethodEnum;
import com.jdh.nethp.message.frame.domain.MsgSendType;
import com.jdh.nethp.message.frame.domain.SyncSwitchManager;
import org.slf4j.Logger;

/**
 * DefaultMessageFrameService子类
 *
 * @author chenweixu3
 */
public class FrontMessageFrameService extends DefaultMessageFrameService {

    private final Logger logger = LogUtil.getLogger(getClass());

    private final static String MESSAGE_SEND_SWITCH_KEY = "message_send_type_switch";
    private final static String MESSAGE_SEND_KEY = "message_send_type";
    private final static String MESSAGE_LEVEL_SWITCH_KEY = "message_level_switch";
    private final static String MESSAGE_LEVEL_KEY = "message_level";
    private final static String BUSINESS_BLACKLIST = "message_business_black_list";

    private DuccUtil duccUtil;

    /**
     * @return 异常时返回不进行降级
     */
    @Override
    public SyncSwitchManager getSyncSwitchManager() {
        SyncSwitchManager syncSwitchManager = new SyncSwitchManager();
        syncSwitchManager.setSyncSwitch(false);
        try {
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MESSAGE_SEND_SWITCH_KEY, false)) {
                String sendType = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MESSAGE_SEND_KEY, "2");
                syncSwitchManager.setSyncSwitch(true);
                syncSwitchManager.setSendMethod(MsgSendMethodEnum.getMsgSendMethodEnumBySendType(sendType));
                syncSwitchManager.setBusinessBlacklist(duccUtil.getListConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, BUSINESS_BLACKLIST, String.class));
            }
        } catch (Exception e) {
            logger.error("MessageFrameService#getSyncSwitchManager has error 返回不进行降级", e);
        }
        return syncSwitchManager;
    }

    /**
     * @return 异常时返回不进行降级
     */
    @Override
    public MessageLevelManager getMessageLevelManager() {
        MessageLevelManager messageLevelManager = new MessageLevelManager();
        messageLevelManager.setLevelSwitch(false);
        try {
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MESSAGE_LEVEL_SWITCH_KEY, false)) {
                String messageLevel = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MESSAGE_LEVEL_KEY, "3");
                messageLevelManager.setLevelSwitch(true);
                messageLevelManager.setMsgLevel(messageLevel);
            }
        } catch (Exception e) {
            logger.error("MessageFrameService#getMessageLevelManager has error 返回不进行降级", e);
        }
        return messageLevelManager;
    }

    public DuccUtil getDuccUtil() {
        return duccUtil;
    }

    public void setDuccUtil(DuccUtil duccUtil) {
        this.duccUtil = duccUtil;
    }

}