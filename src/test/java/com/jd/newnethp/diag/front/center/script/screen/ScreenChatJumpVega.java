package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Created with JD.com
 *
 * @Author: likaikai9
 * @Date: 2023/10/17/14:52
 * @Description: 检测工具--会话跳出脚本
 */
@Deprecated
public class ScreenChatJumpVega extends SingletonScript {
    /**
     * 用户操作标记rpc
     */
    @Autowired
    UserOperateMarkExportRpc userOperateMarkExportRpc;


    private String jump = "jump";

    private static String finish = "finish";

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenChatJumpVega-->inter");
        Map map = new HashMap();
        try {
            logger.info("ScreenChatJumpVega#run binding={}", JsonUtil.toJSONString(binding));
            map.put("chatStatus",jump);
            CommonChatMessage chatMessage = null;
            ScreenItemInfo screenItemInfo = null;
            if (binding.hasVariable("chatMessage")){
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            if (binding.hasVariable("param")){
                Object param = binding.getVariable("param");
                screenItemInfo = (ScreenItemInfo) param;
            }
            if (screenItemInfo == null){
                return map;
            }
            if (Objects.nonNull(chatMessage)){
                Boolean  isMark = isMark(chatMessage);
                logger.info("ScreenChatJumpVega#run binding={},isMark={}", JsonUtil.toJSONString(binding),JsonUtil.toJSONString(isMark));
                if (isMark != null&& isMark){
                    map.put("chatStatus",finish);
                    map.put("resultAddChat", MapUtils.EMPTY_MAP);
                }
            }
        } catch (Exception e) {
            logger.error("ScreenChatStatusVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENCHATJUMPVEGA_ERROR, String.format("ScreenChatJumpVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    /**
     * 远程查询是否已经标记
     * @param chatMessage
     * @return
     */
    private Boolean isMark(CommonChatMessage chatMessage) {
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        CommonChatInfo chatinfo = chatMessage.getBody().getChatinfo();
        //TODO 增加入参，后期需要增加
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setOperateType(null);
        userOperateMarkDTO.setPin(null);
         Boolean res = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
        return res;
    }
}
