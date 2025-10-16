package com.jd.newnethp.diag.front.center.service.screenTool.sse.context;

import com.alibaba.fastjson.annotation.JSONField;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.ump.profiler.CallerInfo;
import lombok.Data;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * @ClassName ProcessContext
 * @Author gaoyanguo3
 * @Description
 * @Date 13:33 2025/4/14
 **/

@Data
public class ProcessContext {
    /**
     * 请求参数
     */
    private ChatbotStreamRequestParam  requestParam;

    private ScreenItemInfo screenItemInfo;

    /**
     * 纯ducc的流程配置信息
     */
    private ScreenItemInfo templateItemInfo;

    private final StringBuilder finalText = new StringBuilder();

    private final List<Object> attachments = new ArrayList<>();

    private final List<Object> intentAttachmentList = new ArrayList<>();

    private final Map<String,Object>  customBizMap =new HashMap<>();

    private boolean isError = false;

    private boolean sseHaveError = false;

    private long startTime;

    private String traceId;

    private String defaultErrMsg;

    @JSONField(serialize = false)
    private StreamEventSourceListener listener;

    @JSONField(serialize = false)
    private HttpServletResponse response;
    /**
     * 结束的data
     */
    private  ChatbotSseApiResponseData endData;
    /**
     * 高亮词
     */
    private  String  finalHighLightWordsText ;

    private  String  chatbotTextCacheValue;

    private  boolean  evaluate= true;

    private  boolean  isFirstToken =false;

    private boolean isStop = false;

    private ChatbotFlowProcessContext processContext;

    private CallerInfo sseFirstCharItemIdCallerInfo;

    public ProcessContext(ChatbotStreamRequestParam param) {
        this.requestParam = param;
    }


    // 链式调用方法
    public ProcessContext setScreenItemInfo(ScreenItemInfo info) {
        this.screenItemInfo = info;
        return this;
    }

    public ProcessContext appendText(String text) {
        if (text != null) {
            this.finalText.append(text);
        }
        return this;
    }

    public ProcessContext addAttachment(Object attachment) {
        if (attachment != null) {
            if (attachment instanceof List){
                this.attachments.addAll((Collection<?>) attachment);
            }else {
                this.attachments.add(attachment);
            }
        }
        return this;
    }

    public ProcessContext addIntentAttachment(Object IntentAttachment) {
        if (IntentAttachment != null) {
            if (IntentAttachment instanceof List){
                this.intentAttachmentList.addAll((Collection<?>) IntentAttachment);
            }else {
                this.intentAttachmentList.add(IntentAttachment);
            }
        }
        return this;
    }

    public ProcessContext putCustomBizMap(Object customBiz) {
        if (customBiz instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) customBiz;
            if (!map.isEmpty()) {
                this.customBizMap.putAll(map);
            }
        }
        return this;
    }


    public String getUserPin() { return requestParam.getUserPin(); }

    public Long getScreenRecordId() { return requestParam.getScreenRecordId();
    }
    public String getStreamChatId() { return requestParam.getStreamChatId(); }

    public String getFinalText() { return finalText.toString(); }

    public Long getScreenItemId() { return requestParam.getScreenItemId(); }

    public Boolean getIsStream(){return requestParam.getStream();}

    public boolean isStop() {
        return isStop;
    }

    public void setStop(boolean stop) {
        isStop = stop;
    }

    public CallerInfo getSseFirstCharItemIdCallerInfo() {
        return sseFirstCharItemIdCallerInfo;
    }

    public void setSseFirstCharItemIdCallerInfo(CallerInfo sseFirstCharItemIdCallerInfo) {
        this.sseFirstCharItemIdCallerInfo = sseFirstCharItemIdCallerInfo;
    }
}
