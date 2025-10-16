package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.medicine.base.common.util.JsonUtil;

import java.util.List;
import java.util.Map;

/**
 * @author lijinzhao6
 * @description: 请求模型入参
 * @date 2024/4/23 15:16
 */
public class ChatModelParam {

    private String userPin;
    private String sessionId;
    private String streamChatId;
    private String businessId;
    private String preMessageId;
    private String chatBotPin;
    private Long screenItemId;


    /**
     * 应用标识
     */
    private String app_key;
    /**
     * 方法名
     */
    private String method;
    /**
     * 场景标识
     */
    private String scene_code;
    /**
     * 会话编码(由接入 步骤三 创建)
     */
    private String chat_code;
    /**
     * 模型名称
     */
    private String model;
    /**
     * 用户消息
     */
    private List<Message> messages;

    /**
     * 是否流式，默认非流式
     */
    private Boolean stream;

    private Parameter parameter;

    private String configMessage;

    /**
     * 内部使用参数传递，不传递给算法
     */
    private Map internalParamters;

    /**
     * 算法侧一级策略编码
     */
    private String router_code;
    /**
     * 算法侧二级策略编码
     */
    private String biz_code;

    public static class Parameter {
        private List<Sku> sku_info_list;

        /**
         * ocr识别结果
         */
        private Object ocr;

        /**
         * 卡片选择文本内容
         */
        private String card_input;

        /**
         * 患者ID(健康管家场景需要)
         */
        private String patient_id;

        /**
         * 是否切换角色，默认Fasle
         */
        private Boolean switch_role;

        /**
         * 操作方式: 卡片填写('label')/手动输入('input')/症状自查('self_check')/拍照提问('ask_photo')；默认为 'input'
         */
        private String operation_method = "input";

        private ProcedureId procedure_id;

        private String intent;

        private String subcommand;

        private List<String> drug_id;

        private Map knowledges;
        /**
         * sku说明书字段，器械、营养中提示词参数
         */
        private String product_instructions;
        /**
         * 营养师提示词说明书参数，暂用
         */
        private String nutrition_instructions;
        /**
         * sku qa字段，营养师中提示词
         */
        private Object similar_QA_knowledges;

        private String outputFormat;

        /**
         * 是否开启markdown格式
         */
        private boolean markdown_mode = false;
        /**
         * 业务自定义参数，算法帮助带入到接口中使用，当前是搜索商品接口
         */
        private Map<String,Object> __proxy_simple_param;
        /**
         * 白名单
         */
        private Object  whiteList;
        /**
         *  黑名单
         */
        private Object  blackList;

        /**
         * 0: 主入口  1: 预问诊
         */
        private Integer   entrance_source;
        /**
         * 详细问诊状态
         */
        private String  detailed_qa_status;

        /**
         * 业务流程节点
         */
        private String node;

        /**
         * 营养师怎么挑流程，带入产品人群关系到提示词
         */
        private String productAndGroups;
        /**
         * 营养师定制方案流程，带入历史记录
         */
        private String memory;

        /*
        * 营养师定制方案流程，带入商品信息
        */
        private String nutrition_skudata;

        //产品名
        private Long screenItemId;

        // 原始routercode
        private String source_router_code;

        /**
         *  历史会话
         */
        private Object  message_history;

        /**
         * 上一轮病情补充卡的发送及用户回复状态
         * 上一轮没有推病情补充卡--2
         * 上一轮推病情补充卡，但是用户自由回复--1
         * 上一轮推病情补充卡，用户点击卡片--0
         */
        private String inputmode;

        /**
         * 带入提示词的变量
         */
        private String caring_words;

        /**
         * 知识库
         */
        private String knowledge_scene;
        /**
         * 药企名称
         */
        private String yq_name;

        /**
         * 问答详情
         */
        private String qaDetail;

        /**
         * 医生姓名
         */
        private String name;
        /**
         * 医生职业
         */
        private String occupation;
        /**
         * 医生二级科室
         */
        private String department;
        /**
         * 医生擅长
         */
        private String adopt;

        /**
         * 医生服务
         */
        private String service;

        /**
         * 医生简介
         */
        private String introduction;

        /**
         * 医生id
         */
        private String doctorId;

        private Boolean __use_websearch;

        /**
         * 模型返回剩余轮次
         */
        private Integer remaining_round;

        /**
         * 预设答案
         */
        private String presetAnswer;

        /**
         * 真实剩余轮次
         */
        private Integer realRemianingRound;

        public Integer getRealRemianingRound() {
            return realRemianingRound;
        }

        public void setRealRemianingRound(Integer realRemianingRound) {
            this.realRemianingRound = realRemianingRound;
        }

        public Boolean get__use_websearch() {
            return __use_websearch;
        }

        public void set__use_websearch(Boolean __use_websearch) {
            this.__use_websearch = __use_websearch;
        }

        public String getPresetAnswer() {
            return presetAnswer;
        }

        public void setPresetAnswer(String presetAnswer) {
            this.presetAnswer = presetAnswer;
        }

        public Integer getRemaining_round() {
            return remaining_round;
        }

        public void setRemaining_round(Integer remaining_round) {
            this.remaining_round = remaining_round;
        }

        public String getDoctorId() {
            return doctorId;
        }

        public void setDoctorId(String doctorId) {
            this.doctorId = doctorId;
        }

        public String getInputmode() {
            return inputmode;
        }

        public void setInputmode(String inputmode) {
            this.inputmode = inputmode;
        }
        public List<Sku> getSku_info_list() {
            return sku_info_list;
        }

        public void setSku_info_list(List<Sku> sku_info_list) {
            this.sku_info_list = sku_info_list;
        }

        public Object getOcr() {
            return ocr;
        }

        public void setOcr(Object ocr) {
            this.ocr = ocr;
        }

        public String getCard_input() {
            return card_input;
        }

        public void setCard_input(String card_input) {
            this.card_input = card_input;
        }

        public String getPatient_id() {
            return patient_id;
        }

        public void setPatient_id(String patient_id) {
            this.patient_id = patient_id;
        }

        public Boolean getSwitch_role() {
            return switch_role;
        }

        public void setSwitch_role(Boolean switch_role) {
            this.switch_role = switch_role;
        }

        public String getOperation_method() {
            return operation_method;
        }

        public void setOperation_method(String operation_method) {
            this.operation_method = operation_method;
        }

        public ProcedureId getProcedure_id() {
            return procedure_id;
        }

        public void setProcedure_id(ProcedureId procedure_id) {
            this.procedure_id = procedure_id;
        }

        public String getIntent() {
            return intent;
        }

        public void setIntent(String intent) {
            this.intent = intent;
        }

        public String getSubcommand() {
            return subcommand;
        }

        public void setSubcommand(String subcommand) {
            this.subcommand = subcommand;
        }

        public List<String> getDrug_id() {
            return drug_id;
        }

        public void setDrug_id(List<String> drug_id) {
            this.drug_id = drug_id;
        }

        public Map getKnowledges() {
            return knowledges;
        }

        public void setKnowledges(Map knowledges) {
            this.knowledges = knowledges;
        }

        public String getProduct_instructions() {
            return product_instructions;
        }

        public void setProduct_instructions(String product_instructions) {
            this.product_instructions = product_instructions;
        }

        public String getNutrition_instructions() {
            return nutrition_instructions;
        }

        public void setNutrition_instructions(String nutrition_instructions) {
            this.nutrition_instructions = nutrition_instructions;
        }

        public Object getSimilar_QA_knowledges() {
            return similar_QA_knowledges;
        }

        public void setSimilar_QA_knowledges(Object similar_QA_knowledges) {
            this.similar_QA_knowledges = similar_QA_knowledges;
        }

        public String getOutputFormat() {
            return outputFormat;
        }

        public void setOutputFormat(String outputFormat) {
            this.outputFormat = outputFormat;
        }

        public boolean getMarkdown_mode() {
            return markdown_mode;
        }

        public void setMarkdown_mode(boolean markdown_mode) {
            this.markdown_mode = markdown_mode;
        }

        public Map<String, Object> get__proxy_simple_param() {
            return __proxy_simple_param;
        }

        public void set__proxy_simple_param(Map<String, Object> __proxy_simple_param) {
            this.__proxy_simple_param = __proxy_simple_param;
        }

        public Object getWhiteList() {
            return whiteList;
        }

        public void setWhiteList(Object whiteList) {
            this.whiteList = whiteList;
        }

        public Object getBlackList() {
            return blackList;
        }

        public void setBlackList(Object blackList) {
            this.blackList = blackList;
        }

        public Integer getEntrance_source() {
            return entrance_source;
        }

        public void setEntrance_source(Integer entrance_source) {
            this.entrance_source = entrance_source;
        }

        public String getDetailed_qa_status() {
            return detailed_qa_status;
        }

        public void setDetailed_qa_status(String detailed_qa_status) {
            this.detailed_qa_status = detailed_qa_status;
        }

        public String getNode() {
            return node;
        }

        public void setNode(String node) {
            this.node = node;
        }

        public String getProductAndGroups() {
            return productAndGroups;
        }

        public void setProductAndGroups(String productAndGroups) {
            this.productAndGroups = productAndGroups;
        }

        public String getMemory() {
            return memory;
        }

        public void setMemory(String memory) {
            this.memory = memory;
        }

        public String getNutrition_skudata() {
            return nutrition_skudata;
        }

        public void setNutrition_skudata(String nutrition_skudata) {
            this.nutrition_skudata = nutrition_skudata;
        }

        public Long getScreenItemId() {
            return screenItemId;
        }

        public void setScreenItemId(Long screenItemId) {
            this.screenItemId = screenItemId;
        }

        public String getSource_router_code() {
            return source_router_code;
        }

        public void setSource_router_code(String source_router_code) {
            this.source_router_code = source_router_code;
        }

        public Object getMessage_history() {
            return message_history;
        }

        public void setMessage_history(Object message_history) {
            this.message_history = message_history;
        }

        public String getCaring_words() {
            return caring_words;
        }

        public void setCaring_words(String caring_words) {
            this.caring_words = caring_words;
        }

        public String getKnowledge_scene() {
            return knowledge_scene;
        }

        public void setKnowledge_scene(String knowledge_scene) {
            this.knowledge_scene = knowledge_scene;
        }

        public String getYq_name() {
            return yq_name;
        }

        public void setYq_name(String yq_name) {
            this.yq_name = yq_name;
        }

        public String getQaDetail() {
            return qaDetail;
        }

        public void setQaDetail(String qaDetail) {
            this.qaDetail = qaDetail;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getOccupation() {
            return occupation;
        }

        public void setOccupation(String occupation) {
            this.occupation = occupation;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getAdopt() {
            return adopt;
        }

        public void setAdopt(String adopt) {
            this.adopt = adopt;
        }

        public String getService() {
            return service;
        }

        public void setService(String service) {
            this.service = service;
        }

        public String getIntroduction() {
            return introduction;
        }

        public void setIntroduction(String introduction) {
            this.introduction = introduction;
        }
    }

    public static class ProcedureId {
        private String llm_response;
        private List<String> attachments;

        public String getLlm_response() {
            return llm_response;
        }

        public void setLlm_response(String llm_response) {
            this.llm_response = llm_response;
        }

        public List<String> getAttachments() {
            return attachments;
        }

        public void setAttachments(List<String> attachments) {
            this.attachments = attachments;
        }
    }

    public static class Sku {
        /**
         * sku_id
         */
        private String sku_id;
        /**
         * sku_name
         */
        private String sku_name;

        public String getSku_id() {
            return sku_id;
        }

        public void setSku_id(String sku_id) {
            this.sku_id = sku_id;
        }

        public String getSku_name() {
            return sku_name;
        }

        public void setSku_name(String sku_name) {
            this.sku_name = sku_name;
        }
    }


    public static class Message {
        /**
         * 用户角色(固定为user)
         */
        private String role = "user";
        /**
         * 用户问题
         */
        private Object content;


        public java.lang.String getRole() {
            return role;
        }

        public void setRole(java.lang.String role) {
            this.role = role;
        }

        public Object getContent() {
            return content;
        }

        public void setContent(Object content) {
            this.content = content;
        }
    }

    public String getApp_key() {
        return app_key;
    }

    public void setApp_key(String app_key) {
        this.app_key = app_key;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getScene_code() {
        return scene_code;
    }

    public void setScene_code(String scene_code) {
        this.scene_code = scene_code;
    }

    public String getChat_code() {
        return chat_code;
    }

    public void setChat_code(String chat_code) {
        this.chat_code = chat_code;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public Parameter getParameter() {
        return parameter;
    }

    public void setParameter(Parameter parameter) {
        this.parameter = parameter;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getStreamChatId() {
        return streamChatId;
    }

    public void setStreamChatId(String streamChatId) {
        this.streamChatId = streamChatId;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getPreMessageId() {
        return preMessageId;
    }

    public void setPreMessageId(String preMessageId) {
        this.preMessageId = preMessageId;
    }

    public String getChatBotPin() {
        return chatBotPin;
    }

    public void setChatBotPin(String chatBotPin) {
        this.chatBotPin = chatBotPin;
    }

    public Long getScreenItemId() {
        return screenItemId;
    }

    public void setScreenItemId(Long screenItemId) {
        this.screenItemId = screenItemId;
    }

    public String getConfigMessage() {
        return configMessage;
    }

    public void setConfigMessage(String configMessage) {
        this.configMessage = configMessage;
    }

    public Map getInternalParamters() {
        return internalParamters;
    }

    public void setInternalParamters(Map internalParamters) {
        this.internalParamters = internalParamters;
    }

    public String getRouter_code() {
        return router_code;
    }

    public void setRouter_code(String router_code) {
        this.router_code = router_code;
    }

    public String getBiz_code() {
        return biz_code;
    }

    public void setBiz_code(String biz_code) {
        this.biz_code = biz_code;
    }
}
