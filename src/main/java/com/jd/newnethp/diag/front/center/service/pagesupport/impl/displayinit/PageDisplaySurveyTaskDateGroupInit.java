package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.TaskGroupStatusEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyTaskDateGroup;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskDateGroupQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component("pageDisplaySurveyTaskDateGroupInit")
public class PageDisplaySurveyTaskDateGroupInit implements PageDisplayInitData {
    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        SurveyTaskGroupDTO surveyTaskGroupDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, SurveyTaskGroupDTO.class);
        if(Objects.isNull(surveyTaskGroupDTO)){
            return;
        }
        Long taskGroupId = surveyTaskGroupDTO.getTaskGroupId();
        String tenantType = pageDisplayContext.find("tenantType", String.class);
        SurveyTaskDateGroupQueryParam param = new SurveyTaskDateGroupQueryParam();
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setTaskGroupId(taskGroupId);
        param.setTenantType("JD8888");
        param.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
        param.setBusinessLine(1);
        List<SurveyTaskDateGroupDTO> taskDateGroupDTOList = surveyPlanRpcService.queryTaskDateGroup(param);
        if(CollectionUtil.isEmpty(taskDateGroupDTOList)){
            logger.info("PageDisplaySurveyTaskDateGroupInit-->initData,taskDateGroupDTOList-->isNull");
//            throw BusinessException.asBusinessException(AppBusinessErrorCode.SURVEY_TASK_UNOPENED);
            return;
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_DATE,this.getSurveyTaskDateGroup(taskDateGroupDTOList, surveyTaskGroupDTO));
    }

    /**
     * 获取随访taskDateGroup数据
     * @param taskDateGroupDTOList
     * @return
     */
    private List<SurveyTaskDateGroup> getSurveyTaskDateGroup(List<SurveyTaskDateGroupDTO> taskDateGroupDTOList, SurveyTaskGroupDTO surveyTaskGroupDTO){
        BusinessConfig surveyTaskGroupSupplementConfig = pageDisplayHandle.getSupplementConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_SURVEY_SKU);
        Map<String, Object> weekMapping = surveyTaskGroupSupplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_WEEK_MAPPING);
        LocalDate now = LocalDate.now();
        List<SurveyTaskDateGroup> list = Lists.newArrayList();
        long day = 0;
        for(int i = 0;i<taskDateGroupDTOList.size();i++){
            SurveyTaskDateGroupDTO surveyTaskDateGroupDTO = taskDateGroupDTOList.get(i);
            SurveyTaskDateGroup surveyTaskDateGroup = new SurveyTaskDateGroup();
            BeanUtil.copyProperties(surveyTaskDateGroupDTO,surveyTaskDateGroup);
            if (Objects.equals(surveyTaskDateGroupDTO.getTaskStatus(), TaskGroupStatusEnum.WAIT_START.getCode()) || surveyTaskGroupDTO.getTaskStartTime() == null) {
                surveyTaskDateGroup.setTimeLineType(2);
                if (i == 0) {
                    surveyTaskDateGroup.setChecked(true);
                }
            } else {
                LocalDate groupDateTime = FrontDateUtil.dateToLocalDate(surveyTaskDateGroupDTO.getDateGroupTime());
                int value = groupDateTime.getDayOfWeek().getValue();
                // 设置星期
                surveyTaskDateGroup.setWeekName(weekMapping.get(String.valueOf(value)).toString());
                long subDay = FrontDateUtil.getBetweenDay(now,groupDateTime);
                // 过去
                if(subDay < 0){
                    surveyTaskDateGroup.setTimeLineType(-1);
                }else if(subDay > 0){
                    // 将来
                    surveyTaskDateGroup.setTimeLineType(1);
                }else{
                    // 今天
                    surveyTaskDateGroup.setTimeLineType(0);
                }
                if(i == 0){
                    surveyTaskDateGroup.setChecked(true);
                }else{
                    // 将来不选中
                    if(subDay > 0){
                        surveyTaskDateGroup.setChecked(false);
                    }else{
                        // 过去以及今天要选中
                        if(subDay > day){
                            surveyTaskDateGroup.setChecked(true);
                            // 前一个选中的删除
                            list.get(i-1).setChecked(false);
                        }
                    }
                }
                day = subDay;
            }
            list.add(surveyTaskDateGroup);
        }
        return list;
    }

    public static void main(String[] args) {
//        List<SurveyTaskDateGroupDTO> taskDateGroupDTOList = new ArrayList<>();
//        for(int i =1;i<=10;i++){
//            SurveyTaskDateGroupDTO surveyTaskDateGroupDTO = new SurveyTaskDateGroupDTO();
//            LocalDateTime localDateTime;
//            if(i<=5){
//                localDateTime = LocalDateTime.now().plusDays(5-i);
//            }else{
//                localDateTime = LocalDateTime.now().plusDays(i);
//            }
//            surveyTaskDateGroupDTO.setDateGroupTime(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
//            surveyTaskDateGroupDTO.setTaskGroupId(Long.parseLong(i+""));
//            taskDateGroupDTOList.add(surveyTaskDateGroupDTO);
//        }
//        LocalDateTime now = LocalDateTime.now();
//        List<SurveyTaskDateGroup> list = new ArrayList<>();
//        long day = 0;
//        for(int i = 0;i<taskDateGroupDTOList.size();i++){
//            SurveyTaskDateGroupDTO surveyTaskDateGroupDTO = taskDateGroupDTOList.get(i);
//            Date replayTime = surveyTaskDateGroupDTO.getDateGroupTime();
//            Instant instant = replayTime.toInstant();
//            ZoneId zoneId = ZoneId.systemDefault();
//            LocalDateTime endTime = instant.atZone(zoneId).toLocalDateTime();
//            Duration between = Duration.between(now, endTime);
//            SurveyTaskDateGroup surveyTaskDateGroup = new SurveyTaskDateGroup();
//            surveyTaskDateGroup.setTaskGroupId(surveyTaskDateGroupDTO.getTaskGroupId());
//            long subDay = between.toDays();
//            // 过去
//            if(subDay < 0){
//                surveyTaskDateGroup.setTimeLineType(-1);
//            }else if(subDay > 0){
//                // 将来
//                surveyTaskDateGroup.setTimeLineType(1);
//            }else{
//                // 今天
//                surveyTaskDateGroup.setTimeLineType(0);
//            }
//            if(i == 0){
//                surveyTaskDateGroup.setChecked(true);
//            }else{
//                if(subDay > 0){
//                    surveyTaskDateGroup.setChecked(false);
//                }else{
//                    if(subDay > day){
//                        surveyTaskDateGroup.setChecked(true);
//                        list.get(i-1).setChecked(false);
//                    }
//                }
//            }
//            day = subDay;
//            list.add(surveyTaskDateGroup);
//        }

//        System.out.println(JsonUtil.toJSONString(list));
    }

}

