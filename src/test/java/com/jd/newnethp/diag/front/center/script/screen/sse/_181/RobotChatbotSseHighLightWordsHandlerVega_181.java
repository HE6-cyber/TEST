package com.jd.newnethp.diag.front.center.script.screen.sse._181;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * sse 处理高亮词
 */
public class RobotChatbotSseHighLightWordsHandlerVega_181 extends SingletonScript {

    /**
     * key代表类型 value代表要从chatKeyWords获取的词的key
     */
    private static final Map<String, String> needHandlerHighlightedWordMap = new HashMap<>();

    static {
        needHandlerHighlightedWordMap.put("aiDepartment", "departmentList");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseHighLightWordsHandlerVega_181.run binding={}", JsonUtil.toJSONString(binding));
        // 原始sse文本
        String finalText = binding.getVariable("text").toString();
        StreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (StreamEventSourceListener) chatbotSseListener;
        }
        try {
            if (Objects.isNull(listener)) {
                logger.error("RobotChatbotSseHighLightWordsHandlerVega_181.run listener为空");
                return finalText;
            }
            Map<Integer, String> chatKeyWords = listener.getVariable("chatKeyWords", Map.class);
            if (Objects.isNull(chatKeyWords) || CollectionUtils.isEmpty(chatKeyWords)) {
                logger.error("RobotChatbotSseHighLightWordsHandlerVega_181.run chatKeyWords为空");
                return finalText;
            }

            //处理文献引用为高亮可跳转的Markdown格式
            String highlightWords = highlightWords(finalText, chatKeyWords);
            logger.info("RobotChatbotSseHighLightWordsHandlerVega_181.run highlightWords={}", highlightWords);
            return highlightWords;
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseHighLightWordsHandlerVega_181.run ex", ex);
            return finalText;
        }
    }

    private String highlightWords(String text, Map<Integer, String> chatKeyWords) {
        // 匹配形如 [数字] 的引用格式
        Pattern pattern = Pattern.compile("\\[(\\d+)\\]");
        Matcher matcher = pattern.matcher(text);

        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            int citationNumber = Integer.parseInt(matcher.group(1));
            String url = chatKeyWords.get(citationNumber);

            if (url != null) {
                // 构建Markdown链接格式
                String replacement = String.format("[[%d]](%s)", citationNumber, url);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            } else {
                // 未找到对应编号时保持原样
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group()));
            }
        }
        matcher.appendTail(sb);

        return sb.toString();
    }
}
