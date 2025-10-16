package com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy;

import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;

import javax.servlet.http.HttpServletResponse;

public interface ChatbotProcessStrategy {
    /**
     * 处理逻辑
     * @param requestParam
     * @param response
     * @return
     */
    void process(ChatbotStreamRequestParam requestParam, HttpServletResponse response);


}
