package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.TaskGroupStatusEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.TimeLimitDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.diag.review.center.export.service.RightsPackageExport;
import com.jd.newnethp.diag.review.center.export.service.TimeLimitExport;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component("pageDisplaySurveyTaskGroupInit")
public class PageDisplaySurveyTaskGroupInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Autowired
    private PageDisplayHandle pageDisplayHandle;
    @Autowired
    RightsPackageExport rightsPackageExport;

    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Resource
    private JimRedisService jimRedisService;
    @Resource
    RightsPackageExportRpc rightsPackageExportRpc;
    @Resource
    private NethpDiagInfoExportService nethpDiagInfoExportService;
    @Resource
    TimeLimitExport timeLimitExport;
    @Resource
    ImMessageExportRpc imMessageExportRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Long taskGroupId = pageDisplayContext.find("taskGroupId", Long.class);
        Long diagId = pageDisplayContext.find("diagId", Long.class);
        String tenantType = pageDisplayContext.find("tenantType", String.class);
        Long businessUserRightItemId = pageDisplayContext.find("businessUserRightItemId", Long.class);

        SurveyTaskGroupQueryParam param = new SurveyTaskGroupQueryParam();
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setTaskGroupId(taskGroupId);
        param.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888" : tenantType);
        param.setBusinessLine(1);
        SurveyTaskGroupDTO surveyTaskGroupDTO = null;
        if (Objects.nonNull(diagId) && diagId > 0) {
            param.setSourceOrderId(String.valueOf(diagId));
            surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroupBySourceOrderId(param);
        } else if (Objects.nonNull(taskGroupId) && taskGroupId > 0) {
            surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroup(param);
        } else if (Objects.nonNull(businessUserRightItemId) && businessUserRightItemId > 0) {
            param.setSourceOrderId(String.valueOf(businessUserRightItemId));
            surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroupBySourceOrderId(param);
        }
        if (Objects.isNull(surveyTaskGroupDTO)) {
            logger.info("PageDisplaySurveyTaskGroupInit-->initData,surveyTaskGroupDTO-->isNull");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SURVEY_TASK_UNOPENED);
        }
        //查询剩余轮次
        FollowUpPackageDTO followUpPackageDTO = getFollowUpPackageDTO(surveyTaskGroupDTO);
        logger.info("PageDisplaySurveyTaskGroupInit initData ->followUpPackageDTO:{}", JsonUtil.toJSONString(followUpPackageDTO));
        //查询患者是否是第一次进入履约页
        boolean signBoolean = pinSign(pageDisplayContext.getUserPin());
        logger.info("PageDisplaySurveyTaskGroupInit initData ->signBoolean:{}", JsonUtil.toJSONString(signBoolean));
        long surveyTaskDiffDay = FrontDateUtil.getBetweenDayInLocalDate(new Date(), surveyTaskGroupDTO.getTaskExpectedEndTime());
        if (Objects.equals(TaskGroupStatusEnum.NOT_START.getCode(), surveyTaskGroupDTO.getTaskGroupStatus())) {
            surveyTaskDiffDay = FrontDateUtil.getBetweenDayInLocalDate(new Date(), surveyTaskGroupDTO.getTaskStartTime());
        }
        // 奖励排序
        BusinessConfig surveyTaskGroupSupplementConfig = pageDisplayHandle.getSupplementConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_SURVEY_SKU);
        //对患者第一个字进行脱敏
        String patientName = MaskUtil.maskPatientName(surveyTaskGroupDTO.getPatientName());
        surveyTaskGroupDTO.setPatientName(patientName);
        // 奖励统计
        // 基础奖励统计
        List<SurveyTaskRewardDTO> taskRewards = surveyTaskGroupDTO.getTaskRewards();
        Map<Integer, SurveyTaskRewardDTO> baseRewardMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(taskRewards)) {
            baseRewardMap = taskRewards.stream().collect(Collectors.toMap(SurveyTaskRewardDTO::getRewardType, reward -> reward));
        }
        // 任务奖励统计
        List<SurveyTaskRewardTypeCountDTO> rewardCounts = surveyTaskGroupDTO.getRewardCounts();
        Map<Integer, SurveyTaskRewardTypeCountDTO> taskRewardMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(rewardCounts)) {
            taskRewardMap = rewardCounts.stream().collect(Collectors.toMap(SurveyTaskRewardTypeCountDTO::getRewardType, reward -> reward));
        }
        // 奖励排序合并（复用原任务奖励字段返回给前端，减少前端修改）
        List<Integer> rewardTypeSort = surveyTaskGroupSupplementConfig.getList(PageDisplayConstant.SUPPLEMENT_SURVEY_TASK_REWARD_TYPE_SORT);
        List<SurveyTaskRewardTypeCountDTO> sortReward = Lists.newArrayList();
        for (Integer sort : rewardTypeSort) {
            SurveyTaskRewardTypeCountDTO taskReward = taskRewardMap.get(sort);
            SurveyTaskRewardDTO baseReward = baseRewardMap.get(sort);
            if (Objects.isNull(taskReward) && Objects.isNull(baseReward)) {
                continue;
            }
            int count = 0;
            int receiveCount = 0;
            if (Objects.nonNull(taskReward)) {
                if (taskReward.getPatientRewardCount() != null) {
                    count += Objects.nonNull(taskReward.getPatientRewardCount()) ? taskReward.getPatientRewardCount() : 0;
                    receiveCount += Objects.nonNull(taskReward.getPatientReceiveCount()) ? taskReward.getPatientReceiveCount() : 0;
                } else {
                    count += Objects.nonNull(taskReward.getRewardCount()) ? taskReward.getRewardCount() : 0;
                    receiveCount += Objects.nonNull(taskReward.getReceiveCount()) ? taskReward.getReceiveCount() : 0;
                }
            }
            if (Objects.nonNull(baseReward)) {
                count += Objects.nonNull(baseReward.getRewardCount()) ? baseReward.getRewardCount() : 0;
                receiveCount += Objects.nonNull(baseReward.getRewardCount()) ? baseReward.getRewardCount() : 0;
            }
            SurveyTaskRewardTypeCountDTO reward = new SurveyTaskRewardTypeCountDTO();
            reward.setRewardType(sort);
            reward.setRewardName(Objects.nonNull(taskReward) ? taskReward.getRewardName() : baseReward.getRewardName());
            reward.setRewardCount(count);
            reward.setReceiveCount(receiveCount);
            reward.setMaxRewardDesc(Objects.nonNull(taskReward) ? taskReward.getMaxRewardDesc() : null);
            sortReward.add(reward);
        }
        surveyTaskGroupDTO.setRewardCounts(sortReward);
        //取患者任务数
        if (CollectionUtil.isNotEmpty(surveyTaskGroupDTO.getItemCounts())) {
            int sum = surveyTaskGroupDTO.getItemCounts().stream().mapToInt(SurveyTaskItemTypeCountDTO::getUserTypeCount).sum();
            surveyTaskGroupDTO.setItemCount(sum);
            if (sum == 0) {
                //如果无患者任务,非新人进入
                signBoolean = true;
            }
        }

        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_DIFF_DAY, surveyTaskDiffDay);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, surveyTaskGroupDTO);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_FOLLOW_UP_PACKAGE, followUpPackageDTO);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SIGN_PIN, signBoolean);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_TOP_TASK_GROUP_ID, surveyTaskGroupDTO.getTaskGroupId());
        logger.info("PageDisplaySurveyTaskGroupInit->initData pageDisplayContext:{}", JsonUtil.toJSONString(pageDisplayContext));
    }

    /**
     * 查询诊中轮次
     * @param pageDisplayContext
     * @param followUpPackageDTO
     * @param diagId
     */
    private void getDiagInResult(PageDisplayContext pageDisplayContext, FollowUpPackageDTO followUpPackageDTO, Long diagId) {
        TimeLimitDTO timeLimitDTO = new TimeLimitDTO();
        timeLimitDTO.setDiagId(diagId);
        timeLimitDTO.setUserPin(pageDisplayContext.getUserPin());
        logger.info("PageDisplaySurveyTaskGroupInit.initData timeLimitDTO:{}", JsonUtil.toJSONString(timeLimitDTO));
        Result<com.jd.newnethp.diag.review.center.export.dto.TimeLimitRestInfoDTO> diagInResult = timeLimitExport.getRestTime(RxClientUtil.getRxClientDTO(null), timeLimitDTO);
        logger.info("PageDisplaySurveyTaskGroupInit.initData diagInResult:{}", JsonUtil.toJSONString(diagInResult));
        if (diagInResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(diagInResult.getCode())) {
            followUpPackageDTO.setFollowUpPackageNum(0);
        }
        followUpPackageDTO.setFollowUpPackageNum(diagInResult.getData().getRestTime());
    }

    /**
     * 查询追问报次数
     * @param surveyTaskGroupDTO
     * @return
     */
    private FollowUpPackageDTO getFollowUpPackageDTO(SurveyTaskGroupDTO surveyTaskGroupDTO) {
        FollowUpPackageDTO followUpPackageDTO;//获取剩余轮次
        RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
        rightsPackageDTO.setSid(surveyTaskGroupDTO.getSid());
        rightsPackageDTO.setTenantType(StringUtil.isNotEmpty(surveyTaskGroupDTO.getTenantType()) ? surveyTaskGroupDTO.getTenantType() : TenantTypeEnum.JD_JD.getCode());
        followUpPackageDTO = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
        return followUpPackageDTO;
    }


    /**
     * 标记
     * @param pin 患者pin
     * @return true :成功 ，false:失败
     */
    public boolean pinSign(String pin) {
        // 标记业务唯一码（患者第一次进入履约页时）
        Long operateType = 42L;
        String cacheKey = RedisConstant.NOVICE_GUIDANCE_SIGN_PIN + pin + "_" + operateType;
        logger.info("PageDisplaySurveyTaskGroupInit pinSign :{}", JsonUtil.toJSONString(cacheKey));
        String sign = jimRedisService.get(cacheKey);
        logger.info("PageDisplaySurveyTaskGroupInit sign:{}", JsonUtil.toJSONString(sign));
        if (StringUtil.isNotBlank(sign)) {
            if (sign.equals("true")) {
                return Boolean.TRUE;
            }
        }
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setPin(pin);
        Boolean result = userOperateMarkExportRpc.isRead(userOperateMarkDTO);

        logger.info("PageDisplaySurveyTaskGroupInit.pinSign result:{}", JsonUtil.toJSONString(result));
        if (result.equals(Boolean.FALSE)) { //如果result==false,代表患者是第一次进入
            Boolean aBoolean = userOperateMarkExportRpc.markRead(userOperateMarkDTO);
            logger.info("PageDisplaySurveyTaskGroupInit.pinSign aBoolean:{}", JsonUtil.toJSONString(aBoolean));
        }
        //加入缓存
        jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(Boolean.TRUE), 30, TimeUnit.DAYS);
        return result;
    }


}
