package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.abtest.sdk.utils.CollectionUtils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.message.AIIMPageExportRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.order.center.query.export.model.DiagSupplyInfoDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagSupplyInfoListParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 待接诊页IM 是否到医院就诊过
 */
public class PageSupportDiagSupplyInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Resource
    private DuccUtil duccUtil;

    @Resource
    private AlgorithmServiceRpc algorithmServiceRpc;

    /**
     * dongDongMessageExportRpc
     */
    @Resource
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Resource
    private AIIMPageExportRpc aiimPageExportRpc;

    @JsfActuator(export = "com.jd.newnethp.in.diag.export.impage.ai.AIIMPageExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfAiYf;

    @JsfActuator(export = "com.jd.newnethp.in.diag.export.impage.ai.AIIMPageExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy jsfAiOl;

    @Autowired
    private EnvUtil envUtil;


    /**
     * AI诊前收集问题消息标记
     */
    private static String WAIT_DIAG_AI_QUESTION_MSG_FLAG = "001142";

    /**
     * AI诊前收集问题消息标记-最后一题
     */
    private static String WAIT_DIAG_AI_QUESTION_MSG_FLAG_END = "001144";

    @Override
    public Object run(Binding binding) {
        logger.info("PageSupportDiagSupplyInit -> run start.");
        try{

            Object paramObj = binding.getVariable("param");
            if(Objects.isNull(paramObj)){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
            if(Objects.isNull(param)){
                return null;
            }
            JSONObject contextParam = param.getJSONObject("contextParam");
            if(Objects.isNull(contextParam)){
                return null;
            }
            JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
            if(Objects.isNull(diagInfoJson)){
                return null;
            }
            DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
            JSONObject duccConfig = duccUtil.getObjectConfig(DuccResource.YUN_YING_CONFIG,"supplement_chief_complaint_doctor_blackList", JSONObject.class, null);
            String blackListStr = duccConfig.getString("blackList");
            if(duccConfig != null && StringUtil.isNotBlank(blackListStr)){
                String[] split = blackListStr.split(",");
                List<String> blackList = Arrays.asList(split);
                if(blackList.contains(diagInfo.getDoctorPin())){
                    return null;
                }
            }

            JSONObject init = new JSONObject();
            //判断待接诊AI收集问题流程，判断条件：1、场景值；2、订单染色，https://joyspace.jd.com/pages/8I6XkIlEqE4cmSLrQpVL
            Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();

            //待接诊，128不收集问题，且屏蔽输入框
            if (diagInfo.getDiagnoseStatus() == 1 && diagInfo.getCancelStatus() != 41 && diagInfo.getCancelStatus() != 42 && businessScene != null && 128 == businessScene){
                //问题收集结束，则不再展示输入框
                init.put("aiOpenInputBox", 3);
                return init;
            }

            List<Integer> aiBusinessSceneList = Arrays.asList(new Integer[]{14,65,67,68,69,127,318,319,320,497,498,499});
            if (aiBusinessSceneList.contains(businessScene) && aiimPageExportRpc.aiPreDiagCollectionSwitch(diagInfo.getPlatformDiagId(), diagInfo.getUserPin())) {
                //过滤消息中最新一条带actionCode的消息，消息格式：https://joyspace.jd.com/sheets/d03ThrQoFlr8JPouw7Fr
                QueryMsgParam queryMsgParam = new QueryMsgParam();
                queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
                queryMsgParam.setPin(diagInfo.getUserPin());
                queryMsgParam.setSid(diagInfo.getSid() == null ? diagInfo.getGid() : diagInfo.getSid());
                //开始时间用订单最早时间，结束时间用当前时间加1秒，获取会话中问诊单时间内所有消息，按时间倒序
                queryMsgParam.setStartTime(diagInfo.getCreated().getTime());
                queryMsgParam.setEndTime(DateUtil.addSeconds(new Date(),1).getTime());
                logger.info("PageSupportDiagSupplyInit -> run, queryMsgParam={}", JsonUtil.toJSONString(queryMsgParam));
                List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDescForIm(queryMsgParam);

                //AI流程的关键，消息接口如果异常，会中断流程，导致待接诊状态，患者没有输入框也没有提示，解决办法：通知前端刷新接口，一次异常最多重试1次
                if (CollectionUtil.isEmpty(chatMessages) && contextParam.getString("refreshImForError") == null){
                    init.put("refreshImForError", true);
                    return init;
                }

                //待接诊状态
                if (CollectionUtils.isNotEmpty(chatMessages) && diagInfo.getDiagnoseStatus() == 1 && diagInfo.getCancelStatus() != 41 && diagInfo.getCancelStatus() != 42){
                    AtomicBoolean lastAiQuestion = new AtomicBoolean(false);

                    //遍历消息
                    chatMessages.stream().forEach(chatMessage -> {
                        //如果是最新一条AI问题
                        if(lastAiQuestion.get() == false && chatMessage.getBody().getAction()!= null && chatMessage.getBody().getAction().getCode() != null && WAIT_DIAG_AI_QUESTION_MSG_FLAG.equals(chatMessage.getBody().getAction().getCode())){
                            logger.info("PageSupportDiagSupplyInit -> run, last 001142 chatMessage={}", JsonUtil.toJSONString(chatMessage));
                            init.put("lastAiMessageMid", chatMessage.getMid());

                            //AI问题未回答，根据消息内容，通知前端展示健康史/线下就诊记录/用药情况，并控制输入框
                            if (chatMessage.getBody().getChange() == null){
                                //如果ai问题缺少关键信息，报警
                                if (chatMessage.getBody().getChatinfo().getCustomJsonData() == null
                                        || JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData()).getString("AIQuestionMsgInfo") == null
                                        || JsonUtil.parseObject(JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData()).getString("AIQuestionMsgInfo")).getString("operation") == null){
                                    Profiler.businessAlarm("diag-front-PageSupportDiagSupplyInit", String.format("diag-front-PageSupportDiagSupplyInit 001142消息异常，阻断ai流程，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
                                    init.put("aiOpenInputBox", 1);
                                    return;
                                }
                                String operation = JsonUtil.parseObject(JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData()).getString("AIQuestionMsgInfo")).getString("operation");
                                List<String> actionList = Arrays.asList(operation.split(","));
                                Optional.ofNullable(actionList).orElse(new ArrayList<>()).stream().forEach(action ->{
                                    if ("OpenHealthHistory".equals(action)){
                                        init.put("openHealthHistory", true);
                                        init.put("aiOpenInputBox", 2);
                                    } else if ("OpenOfflineVisitRecord".equals(action)){
                                        init.put("tagName", "visitRecord");
                                        init.put("aiOpenInputBox", 2);
                                    } else if ("OpenMedicationSituation".equals(action)){
                                        init.put("tagName", "drugRecord");
                                        init.put("aiOpenInputBox", 2);
                                    } else if ("OpenInputBox".equals(action)){
                                        init.put("aiOpenInputBox", 1);
                                    }
                                    init.put("AIQuestionMsgInfo", JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData()).getString("AIQuestionMsgInfo"));
                                    lastAiQuestion.set(true);
                                });
                            } else{
                                //AI问题已回答，屏蔽输入框，给出提示，等待AI推出下一题
                                JSONObject changeObject = JsonUtil.parseObject(chatMessage.getBody().getChange());
                                String aiQuestionMsgInfoStr = changeObject.getString("AIQuestionMsgInfo");
                                if (StringUtil.isNotBlank(aiQuestionMsgInfoStr)){
                                    JSONObject aiQuestionMsgInfoObj = JsonUtil.parseObject(aiQuestionMsgInfoStr);
                                    Integer status = aiQuestionMsgInfoObj.getInteger("status");
                                    if (status != null && status == 1){
                                        //已回答，则不再展示输入框
                                        init.put("aiOpenInputBox", 2);
                                    }
                                    lastAiQuestion.set(true);
                                }
                            }
                        }

                        //如果是最后一题
                        if(lastAiQuestion.get() == false && chatMessage.getBody().getAction()!= null  && WAIT_DIAG_AI_QUESTION_MSG_FLAG_END.equals(chatMessage.getBody().getAction().getCode())){
                            logger.info("PageSupportDiagSupplyInit -> run, last 001144 chatMessage={}", JsonUtil.toJSONString(chatMessage));
                            init.put("lastAiMessageMid", chatMessage.getMid());
                            //问题收集结束，则不再展示输入框
                            init.put("aiOpenInputBox", 3);
                            lastAiQuestion.set(true);
                        }
                    });
                    logger.info("PageSupportDiagSupplyInit -> run 新流程, init={}", JsonUtil.toJSONString(init));
                }
                return init;
            }

            //走算法答题场景值
            List<Integer> algorithmBusinessSceneList = Arrays.asList(new Integer[]{65,67,68,69,127,128,318,319,320,419,499,506,507});
            if(!algorithmBusinessSceneList.contains(businessScene)){
                return null;
            }
            //如果消息中没有AI action消息，或者是已接诊状态，继续执行老流程弹出线下就诊记录/用药情况
            JSONObject inferBody = new JSONObject();
            inferBody.put("patPin", diagInfo.getUserPin());
            inferBody.put("docPin", StringUtil.isNotBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin());
            inferBody.put("docId", diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
            inferBody.put("firstDepartId", diagInfo.getFirstDepartmentCode());
            inferBody.put("secondDepartId", diagInfo.getSecondDepartmentCode());
            inferBody.put("mainSuit", diagInfo.getDiseaseDesc());
            inferBody.put("type", "target");
            JSONObject inferParam = new JSONObject();
            inferParam.put("chainName","questions.prune");
            inferParam.put("scene","medicalInfo");
            inferParam.put("body", inferBody);
//
//            JSONObject inferResult = algorithmServiceRpc.inferByJsonStringT(inferParam.toJSONString());
//            if(inferResult == null){
//                return null;
//            }
//            JSONArray questionIds = inferResult.getJSONArray("questionIds");
            JSONArray questionIds = this.aiMedicalInfo(diagInfo.getPlatformDiagId(), diagInfo.getUserPin());
            if(CollectionUtil.isEmpty(questionIds)){
                return null;
            }

            //ai返回需要用户补充哪些信息      "questionIds": [0, 1]  // 0/1分别代表”请填写您的线下就诊情况“/”请填写您的用药情况“两个问题
            List<String> supplyEnumList = new ArrayList<>();
            if(questionIds.contains(0)){
                supplyEnumList.add("visitRecord");
            }
            if(questionIds.contains(1)){
                supplyEnumList.add("drugRecord");
            }
            if(CollectionUtil.isEmpty(supplyEnumList)){
                return null;
            }
            Boolean isReadVisitRecord = contextParam.getBoolean(PageSupportConstant.CONTEXT_PARAM_IS_READ + 62);
            Boolean isReadDrugRecord = contextParam.getBoolean(PageSupportConstant.CONTEXT_PARAM_IS_READ + 63);
            //List<String> supplyEnumList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_CARD_DETAIL_RECORD_CODE_LIST, String.class);
            QueryDiagSupplyInfoListParam queryDiagSupplyInfoListParam = new QueryDiagSupplyInfoListParam();
            queryDiagSupplyInfoListParam.setUserPin(diagInfo.getUserPin());
            queryDiagSupplyInfoListParam.setDiagId(diagInfo.getPlatformDiagId());
            queryDiagSupplyInfoListParam.setSupplyEnumList(supplyEnumList);
            List<DiagSupplyInfoDTO> diagSupplyInfoDTOS = diagDetailInfoRpc.queryDiagSupplyInfoListByDiagId(queryDiagSupplyInfoListParam);
            List<String> tagNameList = diagSupplyInfoDTOS.stream().map(DiagSupplyInfoDTO::getTagName).collect(Collectors.toList());
            //当用户没有填写线下医院资料或者没点击过不填写按钮时返回让用户填写
            if(!tagNameList.contains("visitRecord") && !isReadVisitRecord && supplyEnumList.contains("visitRecord")){
                init.put("tagName", "visitRecord");
            } else if(!tagNameList.contains("drugRecord") && !isReadDrugRecord && supplyEnumList.contains("drugRecord")){
                init.put("tagName", "drugRecord");
            }
            logger.info("PageSupportDiagSupplyInit -> run, init={}", JsonUtil.toJSONString(init));
            return init;
        }catch (Throwable t){
            logger.error("PageSupportDiagSupplyInit -> run error.", t);
            return null;
        }
    }

    private JSONArray aiMedicalInfo(Long diagId, String userPin){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDiagSupplyInit.aiMedicalInfo");
        try {
            logger.info("PageSupportDiagSupplyInit->aiMedicalInfo,diagId={}", diagId);
            JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? jsfAiYf : jsfAiOl;
            String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.RxClientDTO", "java.lang.Long", "java.lang.String"};
            // 参数对象
            Object[] args = new Object[]{ClientUtil.getRxClientDTO(null), diagId, userPin};
            Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("aiMedicalInfo", parameterTypes, args);
            logger.info("PageSupportDiagSupplyInit->aiMedicalInfo,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
            if(jsfResultObj == null){
                return null;
            }
            JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONObject dataJson = result.getJSONObject("data");
            if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && dataJson == null){
                return null;
            }
            JSONArray questionIds = dataJson.getJSONArray("questionIds");
            return questionIds;
        } catch (Throwable e) {
            logger.error("PageSupportDiagSupplyInit->aiMedicalInfo,error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
