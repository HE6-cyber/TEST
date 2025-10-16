package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;

import java.io.Serializable;
import java.util.List;

public class ChatModelStreamingResponse implements Serializable {

    /**
     * 是否结束
     */
    private Boolean isFinish;
    /**
     * 对话Id
     */
    private String conversationId;
    /**
     * 是不是异常
     */
    private Boolean isError = false;


    private String id;

    private Long created;

    private String model;

    private Usage usage;

    private List<Choice> choices;

    private Integer code;

    private Integer sub_code;

    private String message;

    public static String getIntent(ChatModelStreamingResponse.Attachment attachment) {
        if (StringUtil.isBlank(attachment.getContent())) {
            return null;
        }
        final Object o = JSON.parseArray(attachment.getContent()).get(0);
        final JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(o));
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isNotEmpty(intentArray)) {
            return (String) intentArray.get(0);
        }
        return null;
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

    public Boolean getError() {
        return isError;
    }

    public void setError(Boolean error) {
        isError = error;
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

        private List<Attachment> attachment;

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

        public List<Attachment> getAttachment() {
            return attachment;
        }

        public void setAttachment(List<Attachment> attachment) {
            this.attachment = attachment;
        }
    }

    public static class Attachment {
        /**
         * 附件类型
         */
        private String  type;
        /**
         * 附件内容
         */
        private String  content;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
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


    public Boolean getFinish() {
        return isFinish;
    }

    public void setFinish(Boolean finish) {
        isFinish = finish;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Integer getSub_code() {
        return sub_code;
    }

    public void setSub_code(Integer sub_code) {
        this.sub_code = sub_code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
