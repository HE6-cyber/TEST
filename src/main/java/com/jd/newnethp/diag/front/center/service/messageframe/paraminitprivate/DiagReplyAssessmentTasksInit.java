package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.cache.DiagCacheExportService;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemResultDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemResultParam;
import com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient;

import java.util.*;

/**
 * 量表任务
 *
 * @author anyongcong
 * @date 2023-07-25 18:27
 */
@Service
public class DiagReplyAssessmentTasksInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyAssessmentTasksInit.class);

    @Autowired
    private DiagCacheExportService diagCacheExportServiceJsf;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private SurveyItemQueryClient surveyItemQueryClient;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        List<Map<String, Object>> assessmentTaskList = new ArrayList<>();
        try {
            //问诊信息
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyAssessmentTasksInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            //量表配置
            String assessmentTaskConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.ASSESSMENT_TASK_CONFIG, "");
            JSONObject jsonObject = JsonUtil.parseObject(assessmentTaskConfig);
            if (StringUtil.isEmpty(assessmentTaskConfig) || jsonObject == null){
                logger.debug("DiagReplyAssessmentTasksInit#initData -> assessmentTaskConfig is null");
                throw new DataInitException(DataInitErrorCode.DYNAMIC_INIT_DATA_ERROR);
            }
            //默认个人信息
            assessmentTaskList = this.defaultAssessmentTaskList(jsonObject,diagInfo);
            //数据过滤
            String businessData = diagInfo.getBusinessData();
            if (StringUtil.isEmpty(businessData)){
                logger.debug("DiagReplyAssessmentTasksInit#initData -> businessData is null");
                return assessmentTaskList;
            }
            JSONObject businessDataJson = JSONObject.parseObject(businessData);
            if (Objects.isNull(businessDataJson) ||
                !businessDataJson.containsKey("surveyItemIdList") ||
                Objects.equals(businessDataJson.getString("channelSource"), "psychologicalSscale")
            ) {
                logger.debug("DiagReplyAssessmentTasksInit#initData -> businessData转Object为空");
                return assessmentTaskList;
            }
            //量表idList
            List<Long> surveyItemIdList = JsonUtil.parseArray(businessDataJson.getString("surveyItemIdList"), Long.class);
            if (CollectionUtil.isEmpty(surveyItemIdList)){
                logger.debug("DiagReplyAssessmentTasksInit#initData -> surveyItemIdList为空");
                return assessmentTaskList;
            }
            //量表信息
            SurveyTaskItemResultParam surveyTaskItemResultParam = new SurveyTaskItemResultParam();
            surveyTaskItemResultParam.setItemIds(surveyItemIdList);
            List<SurveyTaskItemResultDTO> itemResultDTOList = getItemResult(surveyTaskItemResultParam);
            if (CollectionUtil.isEmpty(itemResultDTOList)){
                logger.debug("DiagReplyAssessmentTasksInit#getItemResult -> 获取随访信息失败，默认未答题");
                return assessmentTaskList;
            }
            //评估任务量表信息
            for (SurveyTaskItemResultDTO surveyTaskItemResultDTO : itemResultDTOList) {
                if (surveyTaskItemResultDTO == null){
                    continue;
                }
                JSONObject surveyConfig = JsonUtil.parseObject(jsonObject.getString(surveyTaskItemResultDTO.getItemName()));
                if (surveyConfig != null) {
                    Map<String, Object> serveyMap = new HashMap<>();
                    serveyMap.put("title", surveyConfig.getString("title"));
                    serveyMap.put("ico", surveyConfig.getString("ico"));
                    serveyMap.put("buttonName", surveyConfig.getString("buttonName"));
                    serveyMap.put("buttonUrl", surveyTaskItemResultDTO.getJumpUrl() + surveyConfig.getString("buttonUrl") + diagInfo.getPlatformDiagId() + "}");
                    serveyMap.put("surveyId", surveyTaskItemResultDTO.getItemId());
                    assessmentTaskList.add(serveyMap);
                }
            }
        } catch (DataInitException de) {
            logger.error("DiagReplyAssessmentTasksInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyAssessmentTasksInit#initData -> has error", e);
        }
        logger.info("DiagReplyAssessmentTasksInit#initData -> assessmentTaskList={}", JsonUtil.toJSONString(assessmentTaskList));
        return assessmentTaskList;
    }

    /**
     * 默认评估任务卡片--个人信息
     * @param jsonObject
     * @param diagInfo
     * @return
     */
    private List<Map<String, Object>> defaultAssessmentTaskList(JSONObject jsonObject, DiagInfoTransferDTO diagInfo) {
        List<Map<String, Object>> assessmentTaskList = new ArrayList<>();
        JSONObject personInfoConfig = JsonUtil.parseObject(jsonObject.getString("personInfo"));
        Map<String, Object> personInfo = new HashMap<>();
        personInfo.put("title", personInfoConfig.getString("title"));
        personInfo.put("ico", personInfoConfig.getString("ico"));
        personInfo.put("buttonName", personInfoConfig.getString("buttonName"));
        personInfo.put("buttonUrl", personInfoConfig.getString("buttonUrl") + diagInfo.getPatientId());
        assessmentTaskList.add(personInfo);
        return assessmentTaskList;
    }

    /**
     * 量表信息
     * @param surveyTaskItemResultParam
     * @return
     */
    private List<SurveyTaskItemResultDTO> getItemResult(SurveyTaskItemResultParam surveyTaskItemResultParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.DiagReplyWelcomeMsgSendRule.getItemResult");
        List<SurveyTaskItemResultDTO> result = null;
        logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> surveyTaskItemResultParam:{}", JsonUtil.toJSONString(surveyTaskItemResultParam));
        try {
            JsfResult<List<SurveyTaskItemResultDTO>> jsfResult = surveyItemQueryClient.getItemResult(surveyTaskItemResultParam, RxClientUtil.getNhpClientInfo());
            logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                result = jsfResult.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DiagReplyWelcomeMsgSendRule#getItemResult -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.DIAGREPLYASSESSMENTTASKSINIT_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.DIAGREPLYASSESSMENTTASKSINIT_OF_MESSAGE_DATA_INIT.getKey();
    }

}