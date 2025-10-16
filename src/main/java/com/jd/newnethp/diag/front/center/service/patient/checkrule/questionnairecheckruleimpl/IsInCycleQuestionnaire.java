package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * nps问卷发送规则（是否在周期内）
 * author zhangshaodi
 *
 * @date 2022/11/17 14:07
 */
@Service("isInCycleQuestionnaire")
public class IsInCycleQuestionnaire implements QuestionnaireCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    private static String QUESTIONNAIRE_CYCLE_START_TIME = "09:59:59";
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Override
    public Boolean runCheckRule(String userPin, QuestionnaireDTO questionnaireDTO) {
        try {
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            //26 nps标记用户下的问诊单  如果查不到，说明用户还没下过对应的问诊单，不弹窗
            userOperateMarkDTO.setOperateType(26L);
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            UserOperateMarkDTO userOperateMarkDTOReturn = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
            if(userOperateMarkDTOReturn == null){
                logger.info("isInCycleQuestionnaire userOperateMarkDTOReturn is null return false");
                return false;
            }

            Integer cycleShowStart = questionnaireDTO.getCycleShowStart();
            Integer cycleShowLength = questionnaireDTO.getCycleShowLength();

            Boolean isTestUser = isTestUser(questionnaireDTO, userPin);
            if(isTestUser){
                cycleShowStart = questionnaireDTO.getCycleShowStartTest();
                cycleShowLength = questionnaireDTO.getCycleShowLengthTest();
            }
            logger.info("isInCycleQuestionnaire cycleShowStart={},cycleShowLength={}",cycleShowStart,cycleShowLength);
            Date startDate;
            if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_SWITCH_V2,false)){
                startDate = buildStartDate(questionnaireDTO,userOperateMarkDTOReturn.getModified(),cycleShowStart,isTestUser);
            }else {
                startDate = TimeUtil.addMinute(userOperateMarkDTOReturn.getModified(),cycleShowStart);
            }

            Date endDate =TimeUtil.addMinute(userOperateMarkDTOReturn.getModified(),cycleShowStart+cycleShowLength);
            logger.info("isInCycleQuestionnaire startDate={},endDate={}",startDate,endDate);
            Boolean timeBetweenAppointTime = TimeUtil.isTimeBetweenAppointTime(new Date(), startDate, endDate);
            logger.info("isInCycleQuestionnaire timeBetweenAppointTime={}",timeBetweenAppointTime);

            questionnaireDTO.setDiagId(userOperateMarkDTOReturn.getDiagId());
            return timeBetweenAppointTime;
        }catch (Exception e){
            logger.error("isInCycleQuestionnaire exception", e);
        }
        return false;
    }

    private Boolean isTestUser(QuestionnaireDTO questionnaireDTO,String userPin){
        List<String> testPinList = questionnaireDTO.getTestPinList();
        logger.info("isInCycleQuestionnaire testPinList={},isContain={}",testPinList,testPinList.contains(userPin));
        if(CollectionUtil.isNotEmpty(testPinList) && testPinList.contains(userPin)){
            return true;
        }
        return false;
    }

    /**
     * 构建问卷周期内的开始时间
     * @param questionnaireDTO
     * @param modified
     * @param cycleShowStart
     * @param isTestUser
     * @return
     * @throws ParseException
     */
    private Date buildStartDate(QuestionnaireDTO questionnaireDTO,Date modified,Integer cycleShowStart,Boolean isTestUser) throws ParseException {

        if(isTestUser){
            return TimeUtil.addMinute(modified,cycleShowStart);
        }
        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        logger.info("isInCycleQuestionnaire buildStartDate modifiedDate={}",sdf1.format(modified));
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
        String formatDate = sdf2.format(modified);
        logger.info("isInCycleQuestionnaire buildStartDate formatDate={}",formatDate);

        String questionnaireCycleStartTime = questionnaireDTO.getQuestionnaireCycleStartTime();
        if(StringUtil.isBlank(questionnaireCycleStartTime)){
            questionnaireCycleStartTime = QUESTIONNAIRE_CYCLE_START_TIME;
        }

        Date startDate = sdf1.parse(formatDate+" "+questionnaireCycleStartTime);
        logger.info("isInCycleQuestionnaire buildStartDate startDate={}",sdf1.format(startDate));
        Date startDateReturn = TimeUtil.addMinute(startDate,cycleShowStart);
        return startDateReturn;
    }



    public static void main(String[] args) throws ParseException {
        String  aa = "{\"appEnum\":2,\"diagId\":219945576269386,\"modified\":1668589111000,\"operateType\":26,\"pin\":\"jd_77409e00eec43\",\"spare\":0}";

        UserOperateMarkDTO data = JsonUtil.parseObject(aa, new TypeReference<UserOperateMarkDTO>() {});
        Date modified = data.getModified();
        System.out.println(modified);

        SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println(sdf3.format(modified));
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
        String format2 = sdf2.format(modified);
        System.out.println("format2:"+format2);


//        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
        Date aaqq = sdf3.parse(format2+" "+"09:59:59");
        System.out.println(sdf3.format(aaqq));



    }
}
