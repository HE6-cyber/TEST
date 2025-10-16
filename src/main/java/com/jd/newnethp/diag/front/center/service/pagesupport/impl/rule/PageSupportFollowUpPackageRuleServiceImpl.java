package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 触发追问包弹框按钮特殊校验
 *
 * @author zhaobaolin1
 * @date 2022-03-01 8:29 PM
 **/
@Slf4j
@Service("pageSupportFollowUpPackageRule")
public class PageSupportFollowUpPackageRuleServiceImpl implements PageSupportComponentRule {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportFollowUpPackageRuleServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfo == null){
            logger.info("PageSupportFollowUpPackageRuleServiceImpl->check,diagInfo is null");
            return false;
        }
        List<ChatMessage> chatMessages = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_HISTORY_MESSAGE, List.class);
        if (CollectionUtil.isEmpty(chatMessages)) {
            logger.info("PageSupportFollowUpPackageRuleServiceImpl->check,chatMessages is null");
            return false;
        }
        String content="";
        for(int i=chatMessages.size();i>0;i--){
            ChatMessage chatMessage=chatMessages.get(i-1);
            logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> chatMessage={}", JsonUtil.toJSONString(chatMessage));
            //如果消息的时间在下单时间前  说明这条消息是前一单的消息，不用展示追问包弹窗
            Long timestamp = chatMessage.getTimestamp();
            logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> timestamp={}",timestamp);
            if(isBeforeOrderDate(timestamp,diagInfo)){
                logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> messageDate before orderDate");
                return false;
            }

            String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
            if("server".equals(sendFrom)){
                continue;
            }
            if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                return false;
            }
            content = chatMessage.getBody().getContent();
            break;
        }
        if (StringUtil.isBlank(content)) {
            return true;
        }
        //不需触发追问弹窗的话
        String needNotTouchFollowUpPackageContent= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NEED_NOT_TOUCH_FOLLOW_UP_PACKAGE_CONTENT, "");
        if(StringUtil.hasBlank(needNotTouchFollowUpPackageContent)){
            return  false;
        }
        String[] uccValues = needNotTouchFollowUpPackageContent.split(",");
        for(String uccValue:uccValues){
            if(content.contains(uccValue)){
                return  false;
            }
        }
        return  true;
    }

    /**
     * 消息时间是否在下单前
     * @param timestamp
     * @param diagInfo
     * @return
     */
    public Boolean isBeforeOrderDate(Long timestamp,DiagInfoDTO diagInfo){
        Boolean isBeforeOrderDate = false;
        Date messageDate = new Date(timestamp);
        Date orderDate = diagInfo.getOrderTime();
        if(TimeUtil.isBefore(messageDate,orderDate)){
            isBeforeOrderDate = true;
        }
        logger.info("ButtonListServiceImpl-->isBeforeOrderDate={}",isBeforeOrderDate);
        return  isBeforeOrderDate;
    }
}