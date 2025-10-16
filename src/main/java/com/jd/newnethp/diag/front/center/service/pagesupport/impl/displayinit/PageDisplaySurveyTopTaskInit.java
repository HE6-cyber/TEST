package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.NumberTransformChineseUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyTaskItem;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyTaskReward;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemQueryParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component("pageDisplaySurveyTopTaskInit")
public class PageDisplaySurveyTopTaskInit implements PageDisplayInitData {

    @Autowired
    private PageDisplayHandle pageDisplayHandle;
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        SurveyTaskGroupDTO surveyTaskGroupDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, SurveyTaskGroupDTO.class);
        if(Objects.isNull(surveyTaskGroupDTO)){
            return;
        }
        Integer taskGroupStatus = surveyTaskGroupDTO.getTaskGroupStatus();

        Long taskGroupId = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_TOP_TASK_GROUP_ID, Long.class);
        String tenantType = pageDisplayContext.find("tenantType", String.class);

        SurveyTaskItemQueryParam param = new SurveyTaskItemQueryParam();
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setTaskGroupId(taskGroupId);
        param.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888" : tenantType);
        param.setBusinessLine(1);
        param.setGroupLevel(0);
        List<SurveyTaskItemDTO> taskItemDTOS = surveyPlanRpcService.queryTaskItem(param);
        if (CollectionUtil.isEmpty(taskItemDTOS)) {
            log.info("PageDisplaySurveyTopTaskInit#initData -> taskItemDTOS is null");
            return;
        }

        BusinessConfig supplementConfig = pageDisplayHandle.getSupplementConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_SURVEY_SKU);

        // 奖励mapping
        Map<String, Object> rewardOperateMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_MAPPING);
        List<SurveyTaskItem> taskItems = Lists.newArrayList();
        for (int i = 0; i < taskItemDTOS.size(); i++) {
            SurveyTaskItemDTO surveyTaskItemDTO = taskItemDTOS.get(i);
            SurveyTaskItem surveyTaskItem = new SurveyTaskItem();
            surveyTaskItem.setSurveyTaskItemDTO(surveyTaskItemDTO);
            surveyTaskItem.setHaveReward(SurveyEnumCollection.HaveReward.NO.getStatus());
            List<SurveyTaskRewardDTO> rewardList = surveyTaskItemDTO.getTaskRewards();
            if (CollectionUtil.isNotEmpty(rewardList)) {
                // 如果有奖励,设置为有奖励的状态
                surveyTaskItem.setHaveReward(SurveyEnumCollection.HaveReward.HAVE.getStatus());
                List<SurveyTaskReward> surveyTaskRewards = Lists.newArrayList();
                // 将奖励按照key=奖励类型,value=自定义奖励对象
                Map<Integer, SurveyTaskReward> surveyTaskRewardMap = Maps.newHashMap();
                for (SurveyTaskRewardDTO surveyTaskReward : rewardList) {
                    SurveyTaskReward taskReward = surveyTaskRewardMap.get(surveyTaskReward.getRewardType());
                    if (Objects.isNull(taskReward)) {
                        taskReward = new SurveyTaskReward();
                        BeanUtil.copyProperties(surveyTaskReward, taskReward);
                        taskReward.setRewardCount(0);
                    }
                    // 奖励项相加处理
                    Object operate = rewardOperateMapping.get(String.valueOf(surveyTaskReward.getRewardType()));
                    String operateStr = "";
                    if (Objects.nonNull(operate)) {
                        operateStr = operate.toString();
                    }
                    // 同类项数量
                    if (PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_ITEM.equals(operate)) {
                        taskReward.setRewardCount(taskReward.getRewardCount() + 1);
                    } else if (PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_COUNT.equals(operateStr)) {
                        // 同类项count数量
                        taskReward.setRewardCount(taskReward.getRewardCount() + (Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
                    } else {
                        // 用原来的
                        taskReward.setRewardCount((Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
                    }
                    surveyTaskRewardMap.put(surveyTaskReward.getRewardType(), taskReward);
                }
                // 将奖励按照配置类型排序
                if (MapUtils.isNotEmpty(surveyTaskRewardMap)) {
                    List<Integer> rewardTypeSort = supplementConfig.getList(PageDisplayConstant.SUPPLEMENT_SURVEY_ITEM_REWARD_TYPE_SORT);
                    for (Integer sort : rewardTypeSort) {
                        SurveyTaskReward surveyTaskReward = surveyTaskRewardMap.get(sort);
                        if (Objects.nonNull(surveyTaskRewardMap.get(sort))) {
                            surveyTaskRewards.add(surveyTaskReward);
                        }
                    }
                }
                surveyTaskItem.setRewardList(surveyTaskRewards);
            }
            // 如果领奖状态是空,设置为0,默认未开始领奖
            if (Objects.isNull(surveyTaskItemDTO.getReceiveRewardStatus())) {
                surveyTaskItemDTO.setReceiveRewardStatus(SurveyEnumCollection.ReceiveRewardStatus.NOT_RECEIVE.getStatus());
            }
            // 如果没有奖励且任务已经完成了领取状态修改为成功
            if (
                    SurveyEnumCollection.HaveReward.NO.getStatus().equals(surveyTaskItem.getHaveReward()) &&
                    SurveyEnumCollection.TaskStatus.DONE.getStatus().equals(surveyTaskItemDTO.getTaskItemStatus())
            ) {
                surveyTaskItemDTO.setReceiveRewardStatus(SurveyEnumCollection.ReceiveRewardStatus.SUCCESS.getStatus());
            }
            this.setSupplementData(surveyTaskItem, supplementConfig, taskGroupStatus);
            // 设置中文名称
            surveyTaskItem.setChineseNum(NumberTransformChineseUtil.int2chineseNum(i + 1));
            taskItems.add(surveyTaskItem);
        }
        if (CollectionUtil.isNotEmpty(taskItems)) {
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TOP_TASK_ITEM_LIST, taskItems);
            // 当置顶任务有且只有一个，且是硬件任务-设备绑定时，根据绑定状态返回该标识
            if (CollectionUtil.size(taskItems) == 1) {
                SurveyTaskItem surveyTaskItem = taskItems.get(0);
                if (
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(surveyTaskItem.getSurveyTaskItemDTO().getItemType()) &&
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.HARDWARE_TASKS_DEVICE_BINDING.getSecondCode().equals(surveyTaskItem.getSurveyTaskItemDTO().getToolSecondType())
                ) {
                    if (StringUtil.isNotBlank(surveyTaskItem.getSurveyTaskItemDTO().getDeviceName())) {
                        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TOP_TASK_BINDING_FLAG, 1);
                    } else {
                        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TOP_TASK_BINDING_FLAG, 0);
                    }
                }
            }
        }
    }

    /**
     * 设置补充信息
     * @param surveyTaskItem
     * @param supplementConfig
     * @param taskGroupStatus
     */
    private void setSupplementData(SurveyTaskItem surveyTaskItem, BusinessConfig supplementConfig, Integer taskGroupStatus) {
        log.info("PageDisplaySurveyTopTaskInit#setSupplementData -> surveyTaskItem:{}", JsonUtil.toJSONString(surveyTaskItem));
        // 设置按钮名称
        this.setButtonName(surveyTaskItem, taskGroupStatus, supplementConfig);
        // 设置操作类型
        this.setOperationType(surveyTaskItem, taskGroupStatus);
        // 设置跳转url
        this.setJumpURL(surveyTaskItem);
        // 设置icon和title
        this.setOther(surveyTaskItem, supplementConfig);
    }

    /**
     * 设置按钮名称
     * 总状态为1-未开始,2-进行中,3-完成
     * 子状态为1-未开始,2-进行中,3-完成
     * 总状态为4-停止(随访系统会把子状态为1和2的改为4,子任务状态为3的不动)
     * 子状态为3-完成,4-停止
     * 类型 1：量表，2：问诊表，3：患教文案，4：提醒事项 5：随访计划
     * 领奖状态:0：未开始领奖，1：领取成功，2：领取失败  其中没有奖励的任务只有在完成后才将领取状态改为成功
     * 有无奖励 0 :无奖励,1:有奖励
     * 推理
     * 主子状态关系
     * 1:当子状态是1,2时,主状态必定不为4
     * 2:当子状态是4时,主状态必然为4
     * 3:当子状态是3时,主状态可能是 2,3,4 针对子状态是3的情况要带主状态逻辑
     * <p>
     * 1:立即填写
     * 只有进行中(子状态=1|2)的量表(任务类型=1),问诊表(任务类型=2)才能是立即填写
     * 根据主子状态关系可忽略主状态判断
     * 结论:if(子状态=1|2 && 任务类型=1|2)
     * 2:立即查看
     * 只有进行中(子状态=1|2)的文章(任务类型=3)才能是立即查看
     * 根据主子状态关系可忽略主状态判断
     * 结论:if(子状态=1|2 && 任务类型=3)
     * 3:我知道了
     * 只有进行中(子状态=1|2)的提醒(任务类型=4)才能是我知道了
     * 根据主子状态关系可忽略主状态判断
     * 结论:if(子状态=1|2 && 任务类型=4)
     * 4:领取奖励
     * 只有完成的(子状态=3)任务未领取任务奖励且有任务配置
     * 主任务结束也展示可忽略主任务状态
     * 结论:if(子状态=3 && 有无奖励=1 && 领奖状态=0|1)
     * 5:已完成
     * 领取完奖励的任务或者没有奖励的
     * 主任务结束也展示可忽略主任务状态
     * 结论:if(子状态=3 && (领取状态=1 || 有无奖励=0))-根据当子状态为完成会将奖励的领取状态改为1所以精简为如下
     * 最终结论:if(子状态=3 && 领取状态=1)
     * 6:已结束
     * 子状态结束
     * 根据主子状态关系可忽略主状态判断
     * 结论:if(子状态=4)
     * @param surveyTaskItem
     */
    private void setButtonName(SurveyTaskItem surveyTaskItem, Integer taskGroupStatus, BusinessConfig supplementConfig) {
        Map<String, Object> configMap = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_TASK_ITEM_BUTTON_NAME_MAPPING);
        SurveyTaskItemDTO surveyTaskItemDTO = surveyTaskItem.getSurveyTaskItemDTO();
        // 任务类型
        Integer itemType = surveyTaskItemDTO.getItemType();
        // 任务子类型
        Integer itemSecondType = surveyTaskItemDTO.getToolSecondType();
        // 奖励领取状态
        Integer receiveRewardStatus = surveyTaskItemDTO.getReceiveRewardStatus();
        // 任务状态
        Integer taskItemStatus = surveyTaskItemDTO.getTaskItemStatus();
        // 有无奖励
        Integer haveReward = surveyTaskItem.getHaveReward();

        //复诊提醒
        if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
            if(SurveyPlanSkuConstants.ToolSecondTypeEnum.FOLLOW_UP_REMINDER.getSecondCode().equals(surveyTaskItemDTO.getToolSecondType())) {
                surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.ASK_DOCTOR.getKey()).toString());
                return;
            }
        }
        // 不用关心总任务
        // 子任务状态：未开始 或 进行中
        if ((SurveyEnumCollection.TaskStatus.TODO.getStatus().equals(taskItemStatus) || SurveyEnumCollection.TaskStatus.DOING.getStatus().equals(taskItemStatus))) {
            // 任务类型：量表 或 问诊表 或 CRF表
            if (
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType)
            ) {
                surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.FILL_IN_NOW.getKey()).toString());
            }
            // 任务类型：查看文章
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType)) {
                surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.VIEW_NOW.getKey()).toString());
            }
            // 任务类型：提醒
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
                surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.GO_VIEW.getKey()).toString());
            }
            // 任务类型：硬件任务
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType)) {
                // 子任务类型：设备绑定
                if (SurveyPlanSkuConstants.ToolSecondTypeEnum.HARDWARE_TASKS_DEVICE_BINDING.getSecondCode().equals(itemSecondType)) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.BINDING.getKey()).toString());
                }
            }
            // 任务类型：数据上传
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType)) {
                // 子任务类型：图文视频上传 或 血糖仪 或 血压计 或 毫米波雷达
                if (
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_IMAGE_AND_VIDEO_UPLOAD.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_BLOOD_SUGAR.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_BLOOD_PRESSURE.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_MILLIMETER_WAVE_RADAR.getSecondCode().equals(itemSecondType)
                ) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.UPLOAD.getKey()).toString());
                }
                // 子任务类型：饮食打卡 或 运动打卡
                else if (
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_DIETARY_TASKS.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.DATA_UPLOAD_SPORTS.getSecondCode().equals(itemSecondType)
                ) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.CLOCK_IN.getKey()).toString());
                }
            }
            // 任务类型：运动计步
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType)) {
                // 子任务类型：步数上传
                if (SurveyPlanSkuConstants.ToolSecondTypeEnum.SPORTS_RECORD_STEPS.getSecondCode().equals(itemSecondType)) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.UPLOAD.getKey()).toString());
                }
            }
            // 任务类型：临床辅助检查
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType)) {
                // 子任务类型：肌电图检查 或 眼科检查 或 造影术检查 或 胃镜检查 或 直肠镜检查 或 胶囊内镜检查
                if (
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.ELECTROMYOGRAPHY.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.OPHTHALMIC_EXAMINATION_I.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.ANGIOGRAPHIC_EXAMINATION.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.GASTROSCOPY.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.RECTOSCOPY.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.CAPSULE_ENDOSCOPY.getSecondCode().equals(itemSecondType)
                ) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.UPLOAD.getKey()).toString());
                }
            }
            // 任务类型：实验室检查
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)) {
                // 子任务类型：血常规 或 尿常规 或 便常规 或 内科检查 或 尿妊娠定性试验 或 眼科检查 或 精液检查 或 性激素 或 肾功能检查 或 肝功能检查 或 血液化学 或 淀粉酶 或 血糖血脂测定
                // 子任务类型：生化检查 或 心肌功能检查 或 肿瘤标志物检测 或 妇科微生物检测 或 基因检测
                if (
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.ROUTINE_BLOOD_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.ROUTINE_URINE_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.STOOL_ROUTINE.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.MEDICAL_EXAMINATION.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.URINE_PREGNANCY_QUALITATIVE_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.OPHTHALMIC_EXAMINATION_II.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.SEMEN_EXAMINATION.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.SEX_HORMONE.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.RENAL_FUNCTION_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.LIVER_FUNCTION_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.BLOOD_CHEMISTRY.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.AMYLASE.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.BLOOD_GLUCOSE_LIPID_ASSAY.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.BIOCHEMICAL_EXAMINATION.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.MYOCARDIAL_FUNCTION_TESTS.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.TUMOR_MARKER_DETECTION.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.GYNECOLOGICAL_MICROBIOLOGIC_TEST.getSecondCode().equals(itemSecondType) ||
                        SurveyPlanSkuConstants.ToolSecondTypeEnum.GENETIC_TEST.getSecondCode().equals(itemSecondType)
                ) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.UPLOAD.getKey()).toString());
                }
            }

        }
        // 子任务状态：完成
        else if (SurveyEnumCollection.TaskStatus.DONE.getStatus().equals(taskItemStatus)) {
            // 有奖励
            if (SurveyEnumCollection.HaveReward.HAVE.getStatus().equals(haveReward)) {
                // 领取状态：未领取 或 领取失败
                if (
                        SurveyEnumCollection.ReceiveRewardStatus.NOT_RECEIVE.getStatus().equals(receiveRewardStatus) ||
                        SurveyEnumCollection.ReceiveRewardStatus.FAIL.getStatus().equals(receiveRewardStatus)
                ) {
                    // 主任务状态：已结束
                    if (SurveyEnumCollection.TaskStatus.STOP.getStatus().equals(taskGroupStatus)) {
                        surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.DONE.getKey()).toString());
                    }
                    // 主任务状态：其他
                    else {
                        surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.RECEIVE_REWARD.getKey()).toString());
                    }
                }
                // 领取状态：成功
                else if (SurveyEnumCollection.ReceiveRewardStatus.SUCCESS.getStatus().equals(receiveRewardStatus)) {
                    surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.DONE.getKey()).toString());
                }
            }
            // 无奖励
            else {
                surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.DONE.getKey()).toString());
            }
        }
        // 子任务状态：已停止
        else if (SurveyEnumCollection.TaskStatus.STOP.getStatus().equals(taskItemStatus)) {
            surveyTaskItem.setButtonName(configMap.get(SurveyEnumCollection.ButtonName.STOP.getKey()).toString());
        }
    }

    /**
     * 设置操作类型
     * 1：请求，2：请求并跳转，3：请求并弹窗，4：只跳转，5：toast提示，6：只展示按钮
     * 总状态为1-未开始,2-进行中,3-完成
     * 子状态为1-未开始,2-进行中,3-完成
     * 总状态为4-停止(随访系统会把子状态为1和2的改为4,子任务状态为3的不动)
     * 子状态为3-完成,4-停止
     * 类型 1：量表，2：问诊表，3：患教文案，4：提醒事项 5：随访计划
     * 领奖状态:0：未开始领奖，1：领取成功，2：领取失败  其中没有奖励的任务只有在完成后才将领取状态改为成功
     * 有无奖励 0 :无奖励,1:有奖励
     * 推理↓
     * 主子状态
     * 1:当子状态是1,2时,主状态必定不为4
     * 2:当子状态是4时,主状态必然为4
     * 3:当子状态是3时,主状态可能是 2,3,4 针对子状态是3的情况要带主状态逻辑
     * 操作类型
     * 1:请求
     * 只有进行中(子状态=2)状态的事项提醒(任务类型=4)的任务类型才会只有请求
     * 根据主子状态变换条件推理出子状态是2时主状态不可能为4,所以此条件能够忽略主状态的判断
     * 结论:if(子状态==2 && 类型==4)
     * 2:请求并跳转
     * 只有进行中(子状态=2)状态的患教文章(任务类型=3)才会请求并跳转,量表和问诊表在进行中状态时只能跳转,答完题后随访系统接收mq改状态为完成
     * 根据主子状态变换条件推理出子状态是2时主状态不可能为4,所以此条件能够忽略主状态的判断
     * 结论:if(子状态==2 && 类型==3)
     * 3:请求并弹窗
     * 所有任务类型只有完成后(子状态=3)才能领奖,还要看领奖状态(领奖状态=0||领奖状态=2)和有没有奖励(有无奖励=1)
     * 根据主子状态变换条件推理出子状态是3时主状态可能为4,所以此条件不能够忽略主状态的判断
     * 结论:if(子状态==3 && 主状态!=4 && 领奖状态是0||2 && 有奖励)
     * 4:只跳转
     * 进行中(子状态=2)状态只有量表(任务类型=1)和问诊表(任务类型=2)只能跳转-答完题后随访系统接收mq改状态为完成
     * 完成(子状态=3)状态只有已领取(领奖状态=1)奖励的量表(任务类型=1),问诊表(任务类型=2),文章(任务类型=3)只能跳转
     * 由于跳转不受主状态影响所以直接忽略主状态判断
     * 结论:if((子状态==2 && 任务类型==1|2) || (子状态==3 && 已领奖 && (任务类型=1|2|3)))
     * 5:toast提示
     * 只有操作不了才会提示
     * 根据状态转换推理,只判断子状态为1或4即可
     * 结论:if(子状态==1 || 子状态==4)
     * 6:不用判断不是上述的几个
     * 前端交互结论
     * 操作类型1:调用完成接口
     * 操作类型2:调用完成接口跳转
     * 操作类型3:调用领奖接口弹窗
     * 操作类型4:跳转
     * 操作类型5:提示
     * 操作类型6:啥也不干
     * 操作类型7:弹窗并请求
     * @param surveyTaskItem
     * @param taskGroupStatus
     */
    private void setOperationType(SurveyTaskItem surveyTaskItem, Integer taskGroupStatus) {
        SurveyTaskItemDTO surveyTaskItemDTO = surveyTaskItem.getSurveyTaskItemDTO();
        // 任务类型
        Integer itemType = surveyTaskItemDTO.getItemType();
        // 奖励领取状态
        Integer receiveRewardStatus = surveyTaskItemDTO.getReceiveRewardStatus();
        // 任务状态
        Integer taskItemStatus = surveyTaskItemDTO.getTaskItemStatus();
        // 有无奖励
        Integer haveReward = surveyTaskItem.getHaveReward();

        //复诊提醒
        if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
            if(SurveyPlanSkuConstants.ToolSecondTypeEnum.FOLLOW_UP_REMINDER.getSecondCode().equals(surveyTaskItemDTO.getToolSecondType())) {
                if(SurveyEnumCollection.TaskStatus.DOING.getStatus().equals(surveyTaskItemDTO.getTaskItemStatus())) {
                    surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.REQUEST_JUMP.getType());
                } else {
                    surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.JUMP.getType());
                }
                return;
            }
        }

        // 子任务状态：待接受
        if (SurveyEnumCollection.TaskStatus.WAIT_ACCEPT.getStatus().equals(taskItemStatus)) {
            // do nothing
        }
        // 子任务状态：未开始
        else if (SurveyEnumCollection.TaskStatus.TODO.getStatus().equals(taskItemStatus)) {
            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.TOAST.getType());
        }
        // 子任务状态：进行中
        else if (SurveyEnumCollection.TaskStatus.DOING.getStatus().equals(taskItemStatus)) {
            // 任务类型：提醒事项
            if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
                surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.POPUP_REQUEST.getType());
            }
            // 任务类型：患教文章
            else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType)) {
                surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.REQUEST_JUMP.getType());
            }
            // 任务类型：量表 或 问诊表 或 CRF表 或 硬件任务 或 数据上传 或 运动计步
            else if (
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType) ||
                        SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)
            ) {
                surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.JUMP.getType());
            }
        }
        // 子任务状态：已完成
        else if (SurveyEnumCollection.TaskStatus.DONE.getStatus().equals(taskItemStatus)) {
            // 无奖励
            if (SurveyEnumCollection.HaveReward.NO.getStatus().equals(haveReward)) {
                // 任务类型：提醒事项
                if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
                    surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.POPUP_REQUEST.getType());
                }
                // 任务类型：量表 或 问诊表 或 CRF表 或 患教文章 或 硬件任务 或 数据上传 或 运动计步
                else if (
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType) ||
                            SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)
                ) {
                    surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.JUMP.getType());
                }
                // 任务类型：其他
                else {
                    surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.NOTHING.getType());
                }
            }
            // 有奖励
            else if (SurveyEnumCollection.HaveReward.HAVE.getStatus().equals(haveReward)) {
                // 领取状态：领取成功
                if (SurveyEnumCollection.ReceiveRewardStatus.SUCCESS.getStatus().equals(receiveRewardStatus)) {
                    // 任务类型：提醒事项
                    if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
                        surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.POPUP_REQUEST.getType());
                    }
                    // 任务类型：量表 或 问诊表 或 CRF表 或 患教文章 或 硬件任务 或 数据上传 或 运动计步
                    else if (
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType) ||
                                SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)
                    ) {
                        surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.JUMP.getType());
                    }
                    // 任务类型：其他
                    else {
                        surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.NOTHING.getType());
                    }
                }
                // 领取状态：未领取 或 领取失败
                else if (SurveyEnumCollection.ReceiveRewardStatus.NOT_RECEIVE.getStatus().equals(receiveRewardStatus) || SurveyEnumCollection.ReceiveRewardStatus.FAIL.getStatus().equals(receiveRewardStatus)) {
                    // 主任务状态：已停止
                    if (SurveyEnumCollection.TaskStatus.STOP.getStatus().equals(taskGroupStatus)) {
                        // 任务类型：提醒事项
                        if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
                            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.POPUP_REQUEST.getType());
                        }
                        // 任务类型：量表 或 问诊表 或 CRF表 或 患教文章 或 硬件任务 或 数据上传 或 运动计步
                        else if (
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType) ||
                                    SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)
                        ) {
                            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.JUMP.getType());
                        }
                        // 任务类型：其他
                        else {
                            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.NOTHING.getType());
                        }
                    }
                    // 主任务状态：其他
                    else {
                        surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.REQUEST_POPUP.getType());
                    }
                }
            }
        }
        // 子任务状态：已停止
        else if (SurveyEnumCollection.TaskStatus.STOP.getStatus().equals(taskItemStatus)) {
            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.TOAST.getType());
        }
        // 其他
        else {
            surveyTaskItem.setOperationType(SurveyEnumCollection.OperationType.NOTHING.getType());
        }
    }

    /**
     * 设置跳转链接-只考虑跳转链接能不能跳由setOperationType控制
     * @param surveyTaskItem
     */
    private void setJumpURL(SurveyTaskItem surveyTaskItem) {
        SurveyTaskItemDTO surveyTaskItemDTO = surveyTaskItem.getSurveyTaskItemDTO();
        // 任务类型
        Integer itemType = surveyTaskItemDTO.getItemType();
        // 任务状态
        Integer taskItemStatus = surveyTaskItemDTO.getTaskItemStatus();

        // 任务类型：患教文章
        if (SurveyPlanSkuConstants.TemplateItemTypeEnum.ARTICLE.getCode().equals(itemType)) {
            surveyTaskItem.setJumpURL(surveyTaskItemDTO.getPreviewUrl());
        } else if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(itemType)) {
            if(SurveyPlanSkuConstants.ToolSecondTypeEnum.FOLLOW_UP_REMINDER.getSecondCode().equals(surveyTaskItemDTO.getToolSecondType())) {
                surveyTaskItem.setJumpURL(surveyTaskItem.getSurveyTaskItemDTO().getLinkUrl());
            }
        }
        // 任务类型：量表 或 问诊表 或 CRF表 或 硬件任务 或 数据上传 或 运动计步
        else if (
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemType) ||
                    SurveyPlanSkuConstants.TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemType)
        ) {
            // 子任务状态：进行中
            if (SurveyEnumCollection.TaskStatus.DOING.getStatus().equals(taskItemStatus)) {
                surveyTaskItem.setJumpURL(surveyTaskItemDTO.getPatientAnswerUrl());
            }
            // 子任务状态：已完成
            else if (SurveyEnumCollection.TaskStatus.DONE.getStatus().equals(taskItemStatus)) {
                surveyTaskItem.setJumpURL(surveyTaskItemDTO.getPatientViewAnswerUrl());
            }
        }
    }

    /**
     * 设置icon和title和奖励描述
     * @param surveyTaskItem
     * @param supplementConfig
     */
    private void setOther(SurveyTaskItem surveyTaskItem, BusinessConfig supplementConfig) {
        String itemKey = null;
        if (Objects.isNull(surveyTaskItem.getSurveyTaskItemDTO().getToolSecondType())) {
            itemKey = surveyTaskItem.getSurveyTaskItemDTO().getItemType() + "";
        } else {
            itemKey = surveyTaskItem.getSurveyTaskItemDTO().getItemType() + "_" + surveyTaskItem.getSurveyTaskItemDTO().getToolSecondType();
        }
        // 配置中获取 设置icon
        Map<String, Object> iconMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_TASK_ITEM_ICON_MAPPING);
        Object iconObj = iconMapping.get(itemKey);
        if (Objects.nonNull(iconObj)) {
            surveyTaskItem.setIcon(iconObj.toString());
        }
        // 配置中获取 设置title
        Map<String, Object> titleMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_TASK_ITEM_TITLE_MAPPING);
        Object titleObj = titleMapping.get(itemKey);
        if (Objects.nonNull(titleObj)) {
            surveyTaskItem.setTitle(titleObj.toString());
        }
        if (SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode().equals(surveyTaskItem.getSurveyTaskItemDTO().getItemType())) {
            if(SurveyPlanSkuConstants.ToolSecondTypeEnum.FOLLOW_UP_REMINDER.getSecondCode().equals(surveyTaskItem.getSurveyTaskItemDTO().getToolSecondType())) {
                if (Objects.nonNull(iconObj)) {
                    surveyTaskItem.setIcon(surveyTaskItem.getIcon() + surveyTaskItem.getSurveyTaskItemDTO().getServiceImgUrl());
                }
                surveyTaskItem.setItemRewardDesc(surveyTaskItem.getSurveyTaskItemDTO().getServiceIntroduce());
                surveyTaskItem.setHaveReward(1);
                return;
            }
        }
        // 配置中获取 设置奖励描述
        if (SurveyEnumCollection.HaveReward.HAVE.getStatus().equals(surveyTaskItem.getHaveReward())) {
            Map<String, Object> itemRewardDescMap = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_TASK_ITEM_REWARD_DESC_MAPPING);
            Object itemRewardDesc = itemRewardDescMap.get(itemKey);
            if (Objects.nonNull(itemRewardDesc)) {
                surveyTaskItem.setItemRewardDesc(itemRewardDesc.toString());
            }
        }
    }

    // 单测类代码，保持和主方法代码一致才能使用
    public List<SurveyTaskItem> initData(PageDisplayContext pageDisplayContext, String test) {
        SurveyTaskGroupDTO surveyTaskGroupDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, SurveyTaskGroupDTO.class);
        Integer taskGroupStatus = surveyTaskGroupDTO.getTaskGroupStatus();
        Long taskGroupId = pageDisplayContext.find("taskGroupId", Long.class);
        String tenantType = pageDisplayContext.find("tenantType", String.class);

        SurveyTaskItemQueryParam param = new SurveyTaskItemQueryParam();
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setTaskGroupId(taskGroupId);
        param.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888" : tenantType);
        param.setBusinessLine(1);
        param.setGroupLevel(0);
        List<SurveyTaskItemDTO> taskItemDTOS = surveyPlanRpcService.queryTaskItem(param);
        if (CollectionUtil.isEmpty(taskItemDTOS)) {
            log.info("PageDisplaySurveyTopTaskInit#initData -> taskItemDTOS is null");
            return null;
        }

        BusinessConfig supplementConfig = pageDisplayHandle.getSupplementConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_SURVEY_SKU);

        // 奖励mapping
        Map<String, Object> rewardOperateMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_MAPPING);
        List<SurveyTaskItem> taskItems = Lists.newArrayList();
        for (int i = 0; i < taskItemDTOS.size(); i++) {
            SurveyTaskItemDTO surveyTaskItemDTO = taskItemDTOS.get(i);
            SurveyTaskItem surveyTaskItem = new SurveyTaskItem();
            surveyTaskItem.setSurveyTaskItemDTO(surveyTaskItemDTO);
            surveyTaskItem.setHaveReward(SurveyEnumCollection.HaveReward.NO.getStatus());
            List<SurveyTaskRewardDTO> rewardList = surveyTaskItemDTO.getTaskRewards();
            if (CollectionUtil.isNotEmpty(rewardList)) {
                // 如果有奖励,设置为有奖励的状态
                surveyTaskItem.setHaveReward(SurveyEnumCollection.HaveReward.HAVE.getStatus());
                List<SurveyTaskReward> surveyTaskRewards = Lists.newArrayList();
                // 将奖励按照key=奖励类型,value=自定义奖励对象
                Map<Integer, SurveyTaskReward> surveyTaskRewardMap = Maps.newHashMap();
                for (SurveyTaskRewardDTO surveyTaskReward : rewardList) {
                    SurveyTaskReward taskReward = surveyTaskRewardMap.get(surveyTaskReward.getRewardType());
                    if (Objects.isNull(taskReward)) {
                        taskReward = new SurveyTaskReward();
                        BeanUtil.copyProperties(surveyTaskReward, taskReward);
                        taskReward.setRewardCount(0);
                    }
                    // 奖励项相加处理
                    Object operate = rewardOperateMapping.get(String.valueOf(surveyTaskReward.getRewardType()));
                    String operateStr = "";
                    if (Objects.nonNull(operate)) {
                        operateStr = operate.toString();
                    }
                    // 同类项数量
                    if (PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_ITEM.equals(operate)) {
                        taskReward.setRewardCount(taskReward.getRewardCount() + 1);
                    } else if (PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_COUNT.equals(operateStr)) {
                        // 同类项count数量
                        taskReward.setRewardCount(taskReward.getRewardCount() + (Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
                    } else {
                        // 用原来的
                        taskReward.setRewardCount((Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
                    }
                    surveyTaskRewardMap.put(surveyTaskReward.getRewardType(), taskReward);
                }
                // 将奖励按照配置类型排序
                if (MapUtils.isNotEmpty(surveyTaskRewardMap)) {
                    List<Integer> rewardTypeSort = supplementConfig.getList(PageDisplayConstant.SUPPLEMENT_SURVEY_ITEM_REWARD_TYPE_SORT);
                    for (Integer sort : rewardTypeSort) {
                        SurveyTaskReward surveyTaskReward = surveyTaskRewardMap.get(sort);
                        if (Objects.nonNull(surveyTaskRewardMap.get(sort))) {
                            surveyTaskRewards.add(surveyTaskReward);
                        }
                    }
                }
                surveyTaskItem.setRewardList(surveyTaskRewards);
            }
            // 如果领奖状态是空,设置为0,默认未开始领奖
            if (Objects.isNull(surveyTaskItemDTO.getReceiveRewardStatus())) {
                surveyTaskItemDTO.setReceiveRewardStatus(SurveyEnumCollection.ReceiveRewardStatus.NOT_RECEIVE.getStatus());
            }
            // 如果没有奖励且任务已经完成了领取状态修改为成功
            if (
                    SurveyEnumCollection.HaveReward.NO.getStatus().equals(surveyTaskItem.getHaveReward()) &&
                            SurveyEnumCollection.TaskStatus.DONE.getStatus().equals(surveyTaskItemDTO.getTaskItemStatus())
            ) {
                surveyTaskItemDTO.setReceiveRewardStatus(SurveyEnumCollection.ReceiveRewardStatus.SUCCESS.getStatus());
            }
            this.setSupplementData(surveyTaskItem, supplementConfig, taskGroupStatus);
            // 设置中文名称
            surveyTaskItem.setChineseNum(NumberTransformChineseUtil.int2chineseNum(i + 1));
            taskItems.add(surveyTaskItem);
        }
        if (CollectionUtil.isNotEmpty(taskItems)) {
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TOP_TASK_ITEM_LIST, taskItems);
        }
        return taskItems;
    }

}