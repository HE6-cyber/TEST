package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.Reward;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyTaskReward;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.ReceiveTaskItemRewardParam;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component("pageDisplaySurveyReceiveTaskItemRewardInit")
public class PageDisplaySurveyReceiveTaskItemRewardInit implements PageDisplayInitData {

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

        ReceiveTaskItemRewardParam param = new ReceiveTaskItemRewardParam();
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setTaskGroupId(pageDisplayContext.find("taskGroupId", Long.class));
        param.setTaskItemId(pageDisplayContext.find("taskItemId",Long.class));
        List<SurveyTaskRewardDTO> surveyTaskRewardDTOList = null;
        try{
            surveyTaskRewardDTOList = surveyPlanRpcService.receiveTaskItemReward(param);
        }catch (Exception e){
            logger.info("PageDisplaySurveyReceiveTaskItemRewardInit-->initData error",e);
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_RECEIVE_REWARD_IS_FAIL,1);
            return;
        }
        if(CollectionUtil.isEmpty(surveyTaskRewardDTOList)){
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_RECEIVE_REWARD_IS_FAIL,2);
            logger.info("PageDisplaySurveyReceiveTaskItemRewardInit-->initData-->isNull");
            return;
//            throw BusinessException.asBusinessException(AppBusinessErrorCode.SURVEY_RECEIVE_TASK_ITEM_REWARD_FAIL);
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_RECEIVE_REWARD_IS_FAIL,0);
        BusinessConfig supplementConfig = pageDisplayHandle.getSupplementConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_SURVEY_SKU);
        // 奖励类型排序
        List<Integer> rewardTypeSort = supplementConfig.getList(PageDisplayConstant.SUPPLEMENT_SURVEY_ITEM_REWARD_TYPE_SORT);
        // 奖励项处理配置
        Map<String,Object> rewardOperateMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_MAPPING);
        // 奖励Icon配置
        Map<String,Object> rewardIconMapping = supplementConfig.getMap(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_ICON_MAPPING);
        // 奖励描述脚本
        String rewardDescJslt = supplementConfig.getString(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_DESC_JSLT);
        // 领取失败的戳
        String stamp = supplementConfig.getString(PageDisplayConstant.SUPPLEMENT_SURVEY_REVIEW_REWARD_FAIL_STAMP);
        Reward reward = new Reward();
        Map<Integer, SurveyTaskReward> successMap = Maps.newHashMap();
        Map<Integer,SurveyTaskReward> failMap = Maps.newHashMap();
        for(SurveyTaskRewardDTO surveyTaskReward : surveyTaskRewardDTOList){
            // 成功的
            if(SurveyEnumCollection.ReceiveStatus.SUCCESS.getStatus().equals(surveyTaskReward.getReceiveStatus())){
                setRewardMap(successMap,surveyTaskReward,rewardOperateMapping,null,rewardIconMapping,rewardDescJslt);
            }else{
                setRewardMap(failMap,surveyTaskReward,rewardOperateMapping,stamp,rewardIconMapping,rewardDescJslt);
            }
        }
        reward.setSuccessList(sortReward(successMap,rewardTypeSort));
        reward.setFailList(sortReward(failMap,rewardTypeSort));
        reward.setBackgroundImage(supplementConfig.getString(PageDisplayConstant.SUPPLEMENT_SURVEY_REVIEW_REWARD_BACKGROUND_IMAGE));
        reward.setFailWord(supplementConfig.getString(PageDisplayConstant.SUPPLEMENT_SURVEY_REVIEW_REWARD_FAIL_WORD));
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_REVIEW_REWARD,reward);
    }

    /**
     * 按奖励类型排序
     * @param surveyTaskRewardMap
     * @param rewardTypeSort
     * @return
     */
    private List<SurveyTaskReward> sortReward(Map<Integer,SurveyTaskReward> surveyTaskRewardMap,List<Integer> rewardTypeSort){
        List<SurveyTaskReward> sortRewardList = Lists.newArrayList();
        for(Integer sort : rewardTypeSort){
            SurveyTaskReward surveyTaskReward = surveyTaskRewardMap.get(sort);
            if(Objects.nonNull(surveyTaskReward)){
                sortRewardList.add(surveyTaskReward);
            }
        }
        return sortRewardList;
    }

    private void setRewardMap(Map<Integer,SurveyTaskReward> rewardMap,SurveyTaskRewardDTO surveyTaskReward,
                              Map<String,Object> rewardOperateMapping,String stamp,Map<String,Object> rewardIconMapping,
                              String rewardDescJslt){
        SurveyTaskReward taskReward = rewardMap.get(surveyTaskReward.getRewardType());
        if(Objects.isNull(taskReward)){
            taskReward = new SurveyTaskReward();
            BeanUtil.copyProperties(surveyTaskReward,taskReward);
            /**
             * 1、随访权益领取失败原因，之前无失败原因，这次由随访侧返回
             * 2、当前类型的权益首次进入时会copy到taskReward，后面还会对多个权益的失败原因拼接，
             *    这样会导致拼接的失败原因比实际的原因多一个，比如：两个权益领取失败，但拼出的失败原因是3个，
             *    为了避免这个问题，此处对失败原因设null。
             * 3、应为没想到更好的办法，随意这样做了。
             */
            taskReward.setFailReason(null);
            taskReward.setRewardCount(0);
        }
        // 奖励项相加处理
        Object operate = rewardOperateMapping.get(String.valueOf(surveyTaskReward.getRewardType()));
        String operateStr = "";
        if(Objects.nonNull(operate)){
            operateStr = operate.toString();
        }
        // 同类项数量
        if(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_ITEM.equals(operate)){
            taskReward.setRewardCount(taskReward.getRewardCount()+1);
        }else if(PageDisplayConstant.SUPPLEMENT_SURVEY_REWARD_OPERATE_ADD_COUNT.equals(operateStr)){
            // 同类项count数量
            taskReward.setRewardCount(taskReward.getRewardCount()+(Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
        }else{
            // 用原来的
            taskReward.setRewardCount((Objects.isNull(surveyTaskReward.getRewardCount()) ? 0 : surveyTaskReward.getRewardCount()));
        }

        // 优惠券说明
        if(taskReward.getRewardType() == 2 && StringUtil.isNotBlank(rewardDescJslt)){
            Map<String, Object> rewardProperty = surveyTaskReward.getRewardProperty();
            if(MapUtils.isNotEmpty(rewardProperty)){
                String s = JSLTUtil.jsonAdapt(rewardDescJslt, rewardDescJslt, JsonUtil.toJSONString(rewardProperty));
                if(StringUtil.isNotBlank(s)){
                    String desc = taskReward.getDesc();
                    if(StringUtil.isNotBlank(desc)){
                        desc = desc+";"+s;
                    }else{
                        desc = ";"+s;
                    }
                    if(desc.indexOf(";") == 0){
                        desc = desc.substring(1);
                    }
                    taskReward.setDesc(desc);
                }
            }
        }

        /**
         * 设置失败原因
         */
        if(!SurveyEnumCollection.ReceiveStatus.SUCCESS.getStatus().equals(surveyTaskReward.getReceiveStatus())){
            String failReason = surveyTaskReward.getFailReason();
            logger.info("setRewardMap failReason={}",failReason);
            if(StringUtil.isNotBlank(failReason)){
                String failReasonDesc = taskReward.getFailReason();
                if(StringUtil.isNotBlank(failReasonDesc)){
                    failReasonDesc = failReasonDesc+";"+failReason;
                }else{
                    failReasonDesc = failReason;
                }
                taskReward.setFailReason(failReasonDesc);
            }
        }

        taskReward.setStamp(stamp);
        // icon处理
        Object iconObj = rewardIconMapping.get(String.valueOf(surveyTaskReward.getRewardType()));
        if(Objects.nonNull(iconObj)){
            taskReward.setIcon(iconObj.toString());
        }
        rewardMap.put(surveyTaskReward.getRewardType(),taskReward);
    }
}
