package com.jd.newnethp.diag.front.center.service.screenTool;

import java.io.Serializable;
import java.util.List;

public class ShanHeChatModelStreamingResponse implements Serializable {

    /**
     * 状态码 0000:属于成功。其他都是失败
     */
    private String code;
    /**
     * 对话Id
     */
    private String conversationId;
    /**
     * 日志id
     */
    private String logId;


    private String id;

    private Long   created;

    private String model;

    private Usage  usage;

    private List<Choice> choices;
    /**
     * 错误消息
     */
    private ErrorMessage errorMessage;


    public static class ErrorMessage {
        private String code;

        private String msg;

        public ErrorMessage() {

        }

        public ErrorMessage(String code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getCreated() {
        return created;
    }

    public void setCreated(Long created) {
        this.created = created;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Usage getUsage() {
        return usage;
    }

    public void setUsage(Usage usage) {
        this.usage = usage;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }


    public static class Choice {
        private Integer index;

        private String finish_reason;

        private Delta delta;

        public Integer getIndex() {
            return index;
        }

        public void setIndex(Integer index) {
            this.index = index;
        }

        public String getFinish_reason() {
            return finish_reason;
        }

        public void setFinish_reason(String finish_reason) {
            this.finish_reason = finish_reason;
        }

        public Delta getDelta() {
            return delta;
        }

        public void setDelta(Delta delta) {
            this.delta = delta;
        }
    }

    public static class Delta {
        private String role;

        private String content;

        /**
         * 深度思考
         */
        private String reasoning_content;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }


        public String getReasoning_content() {
            return reasoning_content;
        }

        public void setReasoning_content(String reasoning_content) {
            this.reasoning_content = reasoning_content;
        }
    }



    public static class Usage {
        private Integer total_tokens;

        private Integer completion_tokens;

        private String prompt_tokens;


        public Integer getTotal_tokens() {
            return total_tokens;
        }

        public void setTotal_tokens(Integer total_tokens) {
            this.total_tokens = total_tokens;
        }

        public Integer getCompletion_tokens() {
            return completion_tokens;
        }

        public void setCompletion_tokens(Integer completion_tokens) {
            this.completion_tokens = completion_tokens;
        }

        public String getPrompt_tokens() {
            return prompt_tokens;
        }

        public void setPrompt_tokens(String prompt_tokens) {
            this.prompt_tokens = prompt_tokens;
        }
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public ErrorMessage getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(ErrorMessage errorMessage) {
        this.errorMessage = errorMessage;
    }
}
