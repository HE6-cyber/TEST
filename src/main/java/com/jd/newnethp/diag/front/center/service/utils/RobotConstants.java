package com.jd.newnethp.diag.front.center.service.utils;

/**
 * @author lijinzhao6
 * @description: RobotConstants
 * @date 2025/2/20 14:46
 */
public class RobotConstants {

    /**
     * 流式sse Listener
     */
    public static final String CHAT_BOT_SSE_LISTENER = "chatbotSseListener";

    /**
     * 自定义卡片key，对应的值为字符串数组
     * 如果在listener中设置了该值（在节点CustomBiz下），则直接使用该值推出卡片，不再获取intent等其他任何配置
     */
    public static final String CUSTOM_CARD_ACTION_CODE_KEY = "customCardActionCodeList";


    /**
     * 流程编排-上下文
     */
    public static final String CHAT_BOT_FLOW_CONTEXT = "flowContext";
    /**
     * 放置节点输出数据
     */
    public static final String CHAT_BOT_COMPONENT_RESULT = "compResult";

    public static final String CHAT_BOT_LLM_RESULT = "llmCompResult";

    public static final String CHAT_BOT_COMMON_RESULT = "commonResult";
    /**
     * 节点ID
     */
    public static final String CHAT_BOT_FLOW_NODE_ID = "currentNodeId";

    /**
     * 节点的Tag，在编排的json中的nodes节点中配置的属性，这个tag主要用于在一个流程编排中 节点重入的时候，放置这个节点的result的key，如果每次执行的结果不被后续的相同node节点
     * 覆盖，就需要给这个节点设置 nodeTag，nodeTag是一个英文的，应该见名知意
     * 备注：每个流程编排自己用的什么tag，自己应该明确定义
     */
    public static final String CHAT_BOT_FLOW_NODE_TAG = "currentNodeTag";
    /**
     * 猜你想问的key
     */
    public static final String GUESS_TRACE_ASK_KEY = "guessTraceAsk";
    /**
     * 主诉的key
     */
    public static final String CHIEF_COMPLAINT_KEY = "chiefComplaint";

    public static final String EXTRACT_WORDS_KEY = "extractWords";


    public static final String DEFAULT_MODEL= "ChatBot";

    public static final String DEFAULT_MEMORY_BUSINESS_SCENE ="ai_assistant_agent";
    /**
     * 用户当前请求的query转为模型上下文对象的
     */
    public static final String USER_QUERY_MESSAGE_CONTEXT="userQueryMessageContext";

    /**
     * 模型返回的message转为模型上下文对象的
     */
    public static final String LLM_MODEL_MESSAGE_CONTEXT="llmModelMessageContext";

    /**
     * 将调用算法的上下文设置到modelParameterContext
     */
    public static final String MODEL_PARAMETER_CONTEXT_KEY ="modelParameterContextKey";

    public static final String SESSION_MEMORY_CONFIG_KEY ="sessionMemoryConfig";

    public static final String BASE_COMP_PARAM_CONFIG_KEY ="baseCompParamConfig";

    public static final String INTENT_IDENTITY_RESULT_KEY=  "intentIdentityResult";

    public static final String ACTION_CODE_LIST = "actionCodeList";

    public static final String LOGIC_CONDITION_KEY = "condition_key";

    public static final String STREAM_MODEL_TEXT_RESULT = "streamModelTextResult";
    /**
     * 环境上下文。可以存储一些环境变量，比如山河的环境变量、appToken  算法的公共参数
     */
    public static final String ENVIRONMENT_CONTEXT_KEY ="environmentVariable";
    /**
     * 提词 存储的map
     */
    public static final String CHAT_KEY_WORDS = "chatKeyWords";

    public static final String SHAN_HE_VARIABLE = "llmReqVariableInfo";

    public static final String PATIENT_SELECT_RESULT ="patientHealthyRecordInfo";

    public static final String NODE_ENTER_SOURCE = "enter_source";

    public static final String ROUTER_PLANER_RESULT = "routerPlanerResult";

}
