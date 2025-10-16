package com.jd.newnethp.diag.front.center.service.script.utils;

import com.jd.medicine.base.common.util.IpUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.statistics.dto.openme.SendRobotMsgDTO;
import com.jd.ump.statistics.service.SendRobotService;
import groovy.lang.Binding;
import org.apache.groovy.util.Maps;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 发送消息脚本
 * @author pengdeman
 */
public class FrontFassSendMsgScript extends SingletonScript {

    @Autowired
    private SendRobotService sendRobotService;

    @Override
    public Object run(Binding binding) {
        SendRobotMsgDTO sendRobotMsgDTO = new SendRobotMsgDTO();
        sendRobotMsgDTO.setRequestSource("newnethpfront");
        sendRobotMsgDTO.setClientIp(IpUtil.getInet4AddressNoException());
        // 咨询助手机器人id
        sendRobotMsgDTO.setRobotId("00_2f9785cacbcf4e64");
        sendRobotMsgDTO.setContent("有人攻击系统，注意防护！");
        sendRobotMsgDTO.setErp("pengdeman");
        //sendRobotMsgDTO.setAtAll(发送群组消息时是否at全员);
        //sendRobotMsgDTO.setGroupId("群号");
        sendRobotService.sendRobotMsg(sendRobotMsgDTO);
        return Maps.of("result", "success");
    }
}
