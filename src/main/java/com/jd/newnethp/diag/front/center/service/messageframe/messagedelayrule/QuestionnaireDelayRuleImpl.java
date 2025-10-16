package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireWechatRemindDTO;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * 描述 问卷获取延迟时间
 * author zhangshaodi
 *
 * @date 2022/7/11 13:46
 */
@Component("questionnaireDelayRule")
public class QuestionnaireDelayRuleImpl implements MessageDelayRuleService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final String firstRemindWechat= "front_msg_questionnaire_first_remind_wechat";
    private final String secondRemindWechat= "front_msg_questionnaire_second_remind_wechat";
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {

        String businessId = sendMessageData.getBusinessId();
        String userPin = sendMessageData.getParam().get("userPin")+"";
        return getSecondsLeftToSometimeInADay(businessId,userPin);
    }

    /**
     * 默认获取到T+7  T+14 天上午10点的剩余时间
     * @param businessId
     * @return
     */
    public Long defaultDelayTime(String businessId){
        Long secondsLeftToSometimeInADay = 0L;
        if(firstRemindWechat.equals(businessId)){
            secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(7, 10);
        }else {
            secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(14, 10);
        }
        return secondsLeftToSometimeInADay;
    }


    /**
     * 获取到某天的剩余时间（秒）
     * @param businessId
     * @param userPin
     * @return
     */
    public Long getSecondsLeftToSometimeInADay(String businessId,String userPin){
        // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            logger.info("ScaleFrontServiceImpl getSecondsLeftToSometimeInADayV2-->questionnaire ducc conf is null get defaultDelayTime userPin={}",userPin);
            return defaultDelayTime(businessId);
        }

        JSONObject object = JsonUtil.parseObject(userQuestionnaire);
        String string = object.getString(businessId);
        QuestionnaireWechatRemindDTO questionnaireWechatRemindDTO = JsonUtil.parseObject(string, QuestionnaireWechatRemindDTO.class);

        //判断是否测试用户
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
        List<String> testPinList = questionnaireDTO.getTestPinList();
        if(CollectionUtil.isNotEmpty(testPinList) && testPinList.contains(userPin)){
            Integer daysTest = questionnaireWechatRemindDTO.getDaysTest();
            List<Integer> hoursTest = questionnaireWechatRemindDTO.getHoursTest();
            List<Integer> minutesTest = questionnaireWechatRemindDTO.getMinutesTest();
            List<Integer> secondsTest = questionnaireWechatRemindDTO.getSecondsTest();
            Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(daysTest, getRandom(hoursTest),getRandom(minutesTest),getRandom(secondsTest));
            logger.info("questionnaireDelayRule getSecondsLeftToSometimeInADayV2-->questionnaire userPin={},businessId={},secondsLeftToSometimeInADay={}",userPin,businessId,secondsLeftToSometimeInADay);
            return secondsLeftToSometimeInADay;
        }

        Integer day = questionnaireWechatRemindDTO.getDays();
        List<Integer> hours = questionnaireWechatRemindDTO.getHours();
        List<Integer> minutes = questionnaireWechatRemindDTO.getMinutes();
        List<Integer> seconds = questionnaireWechatRemindDTO.getSeconds();
        if(CollectionUtil.isEmpty(hours) || CollectionUtil.isEmpty(minutes) || CollectionUtil.isEmpty(seconds)){
            return defaultDelayTime(businessId);
        }
        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(day, getRandom(hours),getRandom(minutes),getRandom(seconds));
        logger.info("questionnaireDelayRule getSecondsLeftToSometimeInADayV2-->questionnaire userPin={},businessId={},secondsLeftToSometimeInADay={}",userPin,businessId,secondsLeftToSometimeInADay);
        return secondsLeftToSometimeInADay;


    }

    private Integer getRandom(List<Integer> list){
        Random random = new Random();
        int hoursIndex = random.nextInt(list.size());
        Integer randomNum=list.get(hoursIndex);
        return randomNum;
    }
}
