package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.service.WechatNoticeSelectService;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 获取用户pin接收通知的公众号
 * @author songyuntong1
 * @date 2022-09-14 17:25
 */
@Slf4j
@Service("ParseFunction_NoticeWechatAppId")
public class ParseNoticeWechatAppIdImpl implements ParseFunction {

    /**
     * 获取需要发送的公众号服务
     */
    @Autowired
    private WechatNoticeSelectService wechatNoticeSelectService;

    /**
     * userPin不可为空
     * param:"userPin,appId,msgGroupId"
     * @param param
     * @param paramMap
     * @return
     */
    @Override
    public String execute(String param, String paramMap) {
        log.info("ParseNoticeWechatAppIdImpl.execute,入参param:{}",param);
        if (StringUtil.isBlank(param)) {
            log.error("ParseNoticeWechatAppIdImpl.execute|获取需要发送的公众号服务,传参有误,不进行公众号通知");
            return Boolean.FALSE.toString();
        }
        //传参解析
        String[] paramsList =param.split(",");
        if (paramsList.length < 1) {
            log.error("ParseNoticeWechatAppIdImpl.execute|获取需要发送的公众号服务,传参有误,不进行公众号通知");
            return Boolean.FALSE.toString();
        }
        //用户pin校验
        String userPin = paramsList[0];
        if (StringUtil.isBlank(userPin)) {
            log.info("ParseNoticeWechatAppIdImpl.execute|没有userPin信息,不发送公众号通知");
            return Boolean.FALSE.toString();
        }
        //需要发送的appId
        String expectedAppId = "";
        if (paramsList.length >= 2) {
            expectedAppId = paramsList[1];
        }
        //如果没有指定要发送的appId,那么认定为发送,到亮哥那里再去校验用户是否真正关注公众号再发送
        if (StringUtil.isBlank(expectedAppId)) {
            log.info("ParseNoticeWechatAppIdImpl.execute|未指定appId,userPin:{}默认发送",userPin);
            return Boolean.TRUE.toString();
        }
        //消息groupId,可选参数,如果有groupId则会查询该定制化消息组的appId优先级配置,如果没有专门配置则会采用兜底(default)的appId配置
        String msgGroupId = "";
        if (paramsList.length > 2) {
            msgGroupId = paramsList[2];
        }
        List<String> noticeAppIds = null;
        try {
            noticeAppIds = wechatNoticeSelectService.getNoticeAppIds(userPin, msgGroupId);
        } catch (Exception e) {
            log.error("ParseNoticeWechatAppIdImpl.execute|执行是否发送公众号消息出错,默认降级返回TRUE,发送消息", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_WECHAT_NOTICE_ERROR, "执行是否发送公众号消息出错,默认降级返回TRUE,发送消息");
            return Boolean.TRUE.toString();
        }
        if (CollectionUtil.isEmpty(noticeAppIds)) {
            //用户未关注公众号
            log.info("ParseNoticeWechatAppIdImpl.execute|用户userPin:{}未关注公众号不发送",userPin);
            return Boolean.FALSE.toString();
        }
        //最后返回结果
        if (noticeAppIds.contains(expectedAppId)) {
            log.info("ParseNoticeWechatAppIdImpl.execute|用户userPin:{},该条消息满足发送规则,规则校验通过",userPin);
            return Boolean.TRUE.toString();
        } else {
            log.info("ParseNoticeWechatAppIdImpl.execute|用户userPin:{},该条消息不满足发送规则,规则校验不通过",userPin);
            return Boolean.FALSE.toString();
        }
    }

}