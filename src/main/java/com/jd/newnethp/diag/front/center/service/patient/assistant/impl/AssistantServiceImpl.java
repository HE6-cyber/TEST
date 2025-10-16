package com.jd.newnethp.diag.front.center.service.patient.assistant.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.ai.schedule.api.domain.*;
import com.jd.health.ai.schedule.api.enums.DialogueRoleEnums;
import com.jd.health.ai.schedule.api.enums.ResponseCodeEnums;
import com.jd.health.ai.schedule.api.response.ServiceResponse;
import com.jd.health.ai.schedule.api.service.AssistantConsultationForDepService;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.assistant.AssistantQuestionDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.assistant.AssistantQuestionSuggestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.assistant.OptionDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.assistant.QuectionOptionDTO;
import com.jd.newnethp.diag.front.center.service.patient.assistant.AssistantService;
import com.jd.newnethp.diag.front.center.service.patient.assistant.vo.AssistantResultVo;
import com.jd.newnethp.diag.front.center.service.patient.assistant.vo.ConversationVo;
import com.jd.newnethp.diag.front.center.service.patient.assistant.vo.OptionVo;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.param.UpdateBusinessStatusParam;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagUpdateStatusExportService;
import com.jd.pop.patient.client.util.DateUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * AI辅诊
 *
 * @author ext.yuanguolei
 * @date 2020-04-24 13:39
 */
@Service
public class AssistantServiceImpl implements AssistantService {
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private AssistantConsultationForDepService assistantConsultationForDepService;

    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Autowired
    private NethpDiagUpdateStatusExportService nethpDiagUpdateStatusExportService;

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * ai缓存问题答案key
     */
    private static final String AI_QUESTION_ANSWER_CACHE_KEY = "ai_question_answer_cache_%s_%s";

    /**
     * ai缓存问题答案过期时间 1天
     */
    public static final long AI_QUESTION_ANSWER_CACHE_EXPIRE_TIMES = 24 * 3600;

    /**
     * 查询辅诊问题
     * @param conversationVo 问诊单ID和患者PIN信息
     * @return
     */
    @Override
    public AssistantQuestionDTO queryAssistantQuestion(ConversationVo conversationVo) {

        PreAssistantConsultationResultBo assistantConsultationResultBo = queryAssistantConsultationResult(conversationVo.getDiagId(), 0);
        logger.info("AssistantServiceImpl-->queryAssistantQuestion jsf接口返回的data数据： assistantConsultationResultBo={}", JSONObject.toJSONString(assistantConsultationResultBo));

        AssistantQuestionDTO assistantQuestionDTO = new AssistantQuestionDTO();
        this.assembleVo(assistantQuestionDTO, assistantConsultationResultBo, conversationVo.getDiagId());
        logger.info("AssistantServiceImpl-->queryAssistantQuestion assistantResultBo={}", JSONObject.toJSONString(assistantQuestionDTO));

        return assistantQuestionDTO;
    }

    /**
     * 组装返回数据
     * @param assistantQuestionDTO
     * @param assistantConsultationResultBo
     */
    private void assembleVo(AssistantQuestionDTO assistantQuestionDTO, PreAssistantConsultationResultBo assistantConsultationResultBo, Long diagId) {
        logger.info("查询结束，开始组装返回参数");

        //查询缓存，若患者已答题，返回答案信息
        Map<String, String> answerCache = null;
        if (diagId != null) {
            String key = String.format(AI_QUESTION_ANSWER_CACHE_KEY, diagId, assistantConsultationResultBo.getCurrentGroup());
            answerCache = jimRedisService.hGetAll(key);
            logger.info("AssistantServiceImpl-->queryAssistantQuestion key={},answerCache={}", key, JSONObject.toJSONString(answerCache));
        }

        assistantQuestionDTO.setCurrentGroup(assistantConsultationResultBo.getCurrentGroup());
        assistantQuestionDTO.setSchedulePercent(assistantConsultationResultBo.getSchedulePercent());
        assistantQuestionDTO.setIsLastPage(assistantConsultationResultBo.getIsLastPage());
        if(assistantConsultationResultBo.getIsLastPage() && diagId != null){
            //根据卡单状态判断是否已答题完成
            logger.info("AssistantServiceImpl-->getNethpDiagInfoByDiagId,diagId={}", diagId);
            Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, null);
            logger.info("AssistantServiceImpl-->getNethpDiagInfoByDiagId,result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
                throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
            }
            DiagInfoDTO diagInfo = result.getData();
            if (BusinessStatusEnum.isStop(diagInfo.getBusinessStatus(), BusinessStatusEnum.PRE_DIAG_NOT_FINISH)) {
                assistantQuestionDTO.setIsFinish(Boolean.FALSE);
            } else {
                assistantQuestionDTO.setIsFinish(Boolean.TRUE);
            }
        }

        // 辅助问诊建议
        List<AssistantQuestionSuggestDTO> assistantQuestionSuggestDTOS = new ArrayList<>();
        if (!CollectionUtils.isEmpty(assistantConsultationResultBo.getConsultationSuggestBos())) {
            // 循环所有查询接口得到的问题
            for (ConsultationSuggestBo consultationSuggestBo : assistantConsultationResultBo.getConsultationSuggestBos()) {
                AssistantQuestionSuggestDTO assistantQuestionSuggestDTO = new AssistantQuestionSuggestDTO();
                Long suggestId = consultationSuggestBo.getSuggestId();
                assistantQuestionSuggestDTO.setSuggestId(suggestId);
                assistantQuestionSuggestDTO.setSuggestDesc(consultationSuggestBo.getSuggestDesc());
                assistantQuestionSuggestDTO.setQuestionType(consultationSuggestBo.getQuestionType());
                assistantQuestionSuggestDTO.setQuestionFrom(consultationSuggestBo.getQuestionFrom());
                assistantQuestionSuggestDTO.setGroupId(consultationSuggestBo.getGroupId());
                if(answerCache != null){
                    String answer = answerCache.get(suggestId.toString());
                    if(StringUtil.isNotBlank(answer)){
                        buildAnswerInfo(assistantQuestionSuggestDTO, answer);
                    }
                }

                // 建议选项
                List<QuectionOptionDTO> quectionOptionDTOS = new ArrayList<>();
                if (!CollectionUtils.isEmpty(consultationSuggestBo.getOptionBoList())) {
                    for (OptionBo optionBo : consultationSuggestBo.getOptionBoList()) {
                        QuectionOptionDTO quectionOptionDTO = new QuectionOptionDTO();
                        quectionOptionDTO.setOptionId(optionBo.getOptionId());
                        quectionOptionDTO.setOption(optionBo.getOption());
                        quectionOptionDTO.setButtonLabel(optionBo.getButtonLabel());
                        quectionOptionDTOS.add(quectionOptionDTO);
                    }
                }
                assistantQuestionSuggestDTO.setQuectionOptionDTOS(quectionOptionDTOS);

                assistantQuestionSuggestDTOS.add(assistantQuestionSuggestDTO);
            }
        }
        assistantQuestionDTO.setAssistantQuestionSuggestDTOS(assistantQuestionSuggestDTOS);
    }

    private void buildAnswerInfo(AssistantQuestionSuggestDTO assistantQuestionSuggestDTO, String answer) {
        AssistantResultVo assistantResultVo = JsonUtil.parseObject(answer,AssistantResultVo.class);
        assistantQuestionSuggestDTO.setIsAnswered(Boolean.TRUE);
        assistantQuestionSuggestDTO.setIsSelected(assistantResultVo.getIsSelected());
        if(assistantResultVo.getOptions() != null){
            List<OptionDTO> options = new ArrayList<>();
            for (OptionVo option : assistantResultVo.getOptions()) {
                OptionDTO optionDTO = new OptionDTO();
                optionDTO.setOptionId(option.getOptionId());
                optionDTO.setOption(option.getOption());
                optionDTO.setOptionInput(option.getOptionInput());
                options.add(optionDTO);
            }
            assistantQuestionSuggestDTO.setOptions(options);
        }
        assistantQuestionSuggestDTO.setDialogue(assistantResultVo.getDialogue());
    }

    /**
     * 发送辅诊问题答案
     * @param conversationVo
     * @return
     */
    @Override
    public AssistantQuestionDTO sendAssistantQuestionResult(ConversationVo conversationVo) {
        logger.info("AssistantServiceImpl-->sendAssistantQuestionResult,diagId={},param={}", conversationVo.getDiagId(), JSONObject.toJSONString(conversationVo));
        // 封装请求参数
        PreConversationBo preConversationBo = new PreConversationBo();
        preConversationBo.setSessionId(conversationVo.getDiagId().toString());
        // 组装医生信息
        DoctorBo doctorBo = new DoctorBo();
        doctorBo.setDoctorPin("systemDoctor");
        preConversationBo.setDoctorBo(doctorBo);
        // 组装患者信息
        this.assemblePatient(preConversationBo, conversationVo);
        //组装答案信息
        this.assembleParams(preConversationBo, conversationVo);
        // 调用接口
        logger.info("AssistantServiceImpl-->sendAssistantQuestionResult before rpc conversationBo={}", JsonUtil.toJSONString(preConversationBo));
        ServiceResponse<PreAssistantConsultationResultBo> serviceResponse = assistantConsultationForDepService.preReciveConversation(preConversationBo);
        logger.info("AssistantServiceImpl-->sendAssistantQuestionResult jsfResult={}", JsonUtil.toJSONString(serviceResponse));
        if (null == serviceResponse || !ResponseCodeEnums.SUCCESS.getCode().equals(serviceResponse.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        AssistantQuestionDTO assistantQuestionDTO = new AssistantQuestionDTO();
        this.assembleVo(assistantQuestionDTO,serviceResponse.getData(),null);
        return assistantQuestionDTO;
    }

    @Override
    public Boolean cacheAssistantQuestionResult(ConversationVo conversationVo) {
        logger.info("AssistantServiceImpl-->cacheAssistantQuestionResult,diagId={},param={}", conversationVo.getDiagId(), JSONObject.toJSONString(conversationVo));
        Long diagId = conversationVo.getDiagId();
        Integer groupId = conversationVo.getGroupId();
        List<AssistantResultVo> assistantResultVos = conversationVo.getAssistantResultVos();
        if(groupId == null){
            return Boolean.TRUE;
        }
        String key = String.format(AI_QUESTION_ANSWER_CACHE_KEY, diagId, groupId);
        for (AssistantResultVo assistantResultVo : assistantResultVos) {
            if(assistantResultVo.getSuggestId() == null){
                continue;
            }
            logger.info("AssistantServiceImpl-->cacheAssistantQuestionResult,key={},suggestId={},answer={}", key, assistantResultVo.getSuggestId(), JSONObject.toJSONString(assistantResultVo));
            jimRedisService.hSet(key,assistantResultVo.getSuggestId().toString(),JsonUtil.toJSONString(assistantResultVo));
            jimRedisService.expire(key,AI_QUESTION_ANSWER_CACHE_EXPIRE_TIMES);
        }
        return Boolean.TRUE;
    }

    /**
     * 查询并组装患者信息
     * @param conversationBo
     */
    private void assemblePatient(PreConversationBo conversationBo, ConversationVo conversationVo){
        Long diagId = conversationVo.getDiagId();
        String userPin = conversationVo.getUserPin();
        logger.info("AssistantServiceImpl-->assemblePatient diagId={}, userPin={}", diagId, userPin);
        /*
         * 封装患者信息
         */
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
        logger.info("AssistantServiceImpl-->assemblePatient patientResult={}", JsonUtil.toJSONString(result));
        if (result == null || result.getData() == null) {
            throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
        }
        DiagInfoDTO diagInfoDTO = result.getData();
        PatientBo patientBo = new PatientBo();
        patientBo.setPatientPin(userPin);
        patientBo.setPatientAge(DateUtils.birthdayToAgeInteger(diagInfoDTO.getPatientBirthday(), new Date()));
        patientBo.setPatientSex(diagInfoDTO.getPatientSex());
        conversationBo.setPatientBo(patientBo);
        conversationBo.setDepartmentFlag(DiagInfoUtil.getSubmitDepartmentCode(diagInfoDTO));
    }

    /**
     * 组装答案信息
     * @param conversationBo
     * @param conversationVo
     */
    private void assembleParams(PreConversationBo conversationBo, ConversationVo conversationVo) {
        PreDialogueBo dialogueBo = new PreDialogueBo();
        dialogueBo.setDialogueId(UUID.randomUUID().toString().replace("-", ""));
        dialogueBo.setRole(DialogueRoleEnums.PATIENT.getRoleName());
        dialogueBo.setCreateTime(conversationVo.getCreateDate());
        dialogueBo.setIsSelected(Boolean.TRUE);
        List<PreConsultationSuggestBo> preConsultationSuggestBos = new ArrayList<>();
        StringBuilder dialogue = new StringBuilder();
        for (AssistantResultVo assistantResultVo : conversationVo.getAssistantResultVos()) {
            PreConsultationSuggestBo preConsultationSuggestBo = new PreConsultationSuggestBo();
            preConsultationSuggestBo.setSuggestId(assistantResultVo.getSuggestId());
            preConsultationSuggestBo.setOptionInput(assistantResultVo.getDialogue());
            if(StringUtil.isNotBlank(assistantResultVo.getDialogue())){
                dialogue.append(assistantResultVo.getDialogue()).append(", ");
            }
            if(CollectionUtil.isNotEmpty(assistantResultVo.getOptions())){
                List<OptionBo> optionList = new ArrayList<>();
                for (OptionVo option : assistantResultVo.getOptions()) {
                    OptionBo optionBo = new OptionBo();
                    optionBo.setOptionId(option.getOptionId());
                    optionBo.setOption(option.getOption());
                    if(StringUtil.isNotBlank(option.getOption())){
                        dialogue.append(option.getOption()).append(", ");
                    }
                    optionBo.setOptionInput(option.getOptionInput());
                    if(StringUtil.isNotBlank(option.getOptionInput())){
                        dialogue.append(option.getOptionInput()).append(", ");
                    }
                    optionList.add(optionBo);
                }
                preConsultationSuggestBo.setOptionList(optionList);
            }
            preConsultationSuggestBos.add(preConsultationSuggestBo);
        }
        String dialogueString = dialogue.toString();
        if (dialogueString.endsWith(", ")) {
            dialogueString = dialogueString.substring(0, dialogueString.length()-2);
        }
        dialogueBo.setDialogue(dialogueString);
        dialogueBo.setSuggestAndOptions(preConsultationSuggestBos);
        conversationBo.setPreDialogueBo(dialogueBo);
    }

    @Override
    public Boolean aiPreDiagnoseFinish(Long diagId, String userPin) {
        //保存小结并取消卡单
        PreAssistantConsultationResultBo assistantConsultationResultBo = queryAssistantConsultationResult(diagId, 0);
        UpdateBusinessStatusParam updateBusinessStatusParam = new UpdateBusinessStatusParam(diagId, BusinessStatusEnum.PRE_DIAG_NOT_FINISH);
        updateBusinessStatusParam.setAiPreDiagSummary(assistantConsultationResultBo.getPreSummary());
        logger.info("AssistantServiceImpl-->updateBusinessStatus before rpc updateBusinessStatusParam={}", JsonUtil.toJSONString(updateBusinessStatusParam));
        Result<Boolean> result = nethpDiagUpdateStatusExportService.updateBusinessStatus(updateBusinessStatusParam);
        logger.info("AssistantServiceImpl-->updateBusinessStatus result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || !Boolean.TRUE.equals(result.getData())) {
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return Boolean.TRUE;
    }

    private PreAssistantConsultationResultBo queryAssistantConsultationResult(Long diagId, int times) {
        logger.info("AssistantServiceImpl-->queryAssistantConsultationResult before rpc diagId={}", diagId);
        ServiceResponse<PreAssistantConsultationResultBo> response = assistantConsultationForDepService.queryPreReciveConversation(diagId.toString());
        logger.info("AssistantServiceImpl-->queryAssistantConsultationResult result={}", JsonUtil.toJSONString(response));
        if (response == null || !ResponseCodeEnums.SUCCESS.getCode().equals(response.getCode()) || response.getData() == null) {
            if (times < 5 && ResponseCodeEnums.SESSION_ON_DOING.getCode().equals(response.getCode())) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                times++;
                return queryAssistantConsultationResult(diagId, times);
            }
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return response.getData();
    }

}
