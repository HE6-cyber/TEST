package com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement;

import com.alibaba.druid.util.StringUtils;
import com.jayway.jsonpath.JsonPath;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 问诊单列表-跳转链接format工具
 * 使用占位符及jsonPath来完成
 *
 * @author chenweixu3
 * @date 2023/3/14 6:37 PM
 **/
@Slf4j
public class ContentReplaceUtil {

    /**
     * 动态参数正则表示
     */
    private final static String NORMAL_PARAMETER_REGEX = "\\$\\{.*?(?=})";
    /**
     * 方法参数正则表示
     */
    private final static String METHOD_PARAMETER_REGEX = "#[\\w]+\\{.*?}";
    /**
     * 方法名正则表示
     */
    private final static String METHOD_NAME_REGEX = "#[\\w]+\\{";
    /**
     * 方法内容正则表示
     */
    private final static String METHOD_VALUE_REGEX = "\\{.*?}";

    /**
     * 问诊单列表-获取参数化转换后的跳转链接
     *
     * @param inputString 输入字符串
     * @param paramJsonStr 参数的jsonString
     * @return
     */
    public static String getReplaceCompletedContent(String inputString, String paramJsonStr) {
        String result = inputString;
        // 存在替换项
        if (result.contains("$")) {
            result = replacePlaceholderByParam(inputString, paramJsonStr, false);
        }
        // 存在动态方法
        if (result.contains("#")) {
            result = executeFunction(result);
        }
        return result;
    }


    private static String replacePlaceholderByParam(String inputString, String paramJsonStr, boolean throwError) {
        String result = inputString;
        try {
            if (StringUtil.isBlank(result)) {
                return result;
            }
            // 得到所有${}中字符串
            Set<String> jsonPathStrList = findAllPlaceholder(inputString);
            for (String jsonPathStr : jsonPathStrList) {
                Object value = getValueByJsonPath(paramJsonStr, jsonPathStr);
                // 正则替换，字符串中正在保留 字段需转义处理
                String replaceAll = jsonPathStr.replaceAll("\\[", Matcher.quoteReplacement("\\\\["));
                result = result.replaceAll("\\$\\{" + replaceAll + "}", Matcher.quoteReplacement(value.toString()));
            }
        } catch (Exception e) {
            log.error("ContentReplaceUtil#replacePlaceholderByParam -> has error", e);
            result = "";
            if (throwError) {
                throw e;
            }
        }
        return result;
    }

    private static Set<String> findAllPlaceholder(String inputString) {
        Set<String> result = new HashSet<>();
        if (StringUtil.isBlank(inputString)) {
            return result;
        }
        Pattern pattern = Pattern.compile(NORMAL_PARAMETER_REGEX);
        Matcher matcher = pattern.matcher(inputString);
        while (matcher.find()) {
            String group = matcher.group();
            result.add(group.substring(2));
        }
        return result;
    }

    private static Object getValueByJsonPath(String paramJsonStr, String jsonPathStr) {
        StringBuilder jsonPathString = new StringBuilder("$.").append(jsonPathStr);
        Object result;
        try {
            result = JsonPath.read(paramJsonStr, jsonPathString.toString());
        } catch (Exception e) {
            log.error("ContentReplaceUtil#getValueByJsonPath -> has error", e);
            result = "";
        }
        return result;
    }

    private static String executeFunction(String inputString) {
        if (StringUtil.isBlank(inputString)) {
            return null;
        }
        List<String> methodStringList = findAllMethod(inputString);
        List<String> methodNameList = findAllMethodName(inputString);
        List<String> methodValueList = getMethodValue(methodStringList);
        // 方法名称集合与方法字符串集合大小相同，并且一一对应
        if (methodNameList.size() != methodStringList.size()) {
            return null;
        }
        StringBuilder beansName;
        StringBuilder result;
        for (int i = 0; i < methodNameList.size(); i++) {
            beansName = new StringBuilder("FormatFunction_").append(methodNameList.get(i));
            ContentReplaceFunction ff = SpringContextHolder.getBean(beansName.toString());
            // 调用Spring获取beans调用执行方法
            String execute = "";
            try {
                execute = ff.execute(methodValueList.get(i));
                if (StringUtils.isEmpty(execute)) {
                    execute = "";
                }
            } catch (Exception e) {
                log.error("ContentReplaceUtil#executeFunction#ContentReplaceFunction -> 执行异常", e);
            }
            result = new StringBuilder(execute);
            inputString = inputString.replace(methodStringList.get(i), result.toString());
        }
        return inputString;
    }

    private static List<String> findAllMethod(String inputString) {
        List<String> result = new ArrayList<>();
        if (StringUtil.isBlank(inputString)) {
            return result;
        }
        Pattern pattern = Pattern.compile(METHOD_PARAMETER_REGEX);
        Matcher matcher = pattern.matcher(inputString);
        while (matcher.find()) {
            result.add(matcher.group());
        }
        return result;

    }

    private static List<String> findAllMethodName(String inputString) {
        List<String> result = new ArrayList<>();
        if (StringUtil.isBlank(inputString)) {
            return result;
        }
        Pattern patternUrl = Pattern.compile(METHOD_PARAMETER_REGEX);
        Pattern patternMeth = Pattern.compile(METHOD_NAME_REGEX);
        Matcher matcherUrl = patternUrl.matcher(inputString);
        int startOfMatcherMethodString;
        int endOfMatcherMethodString;
        while (matcherUrl.find()) {
            startOfMatcherMethodString = matcherUrl.start();
            endOfMatcherMethodString = matcherUrl.end();
            Matcher matcherMethod = patternMeth.matcher(inputString.substring(startOfMatcherMethodString, endOfMatcherMethodString));
            if (matcherMethod.find()) {
                String stringOfGroup = matcherMethod.group();
                result.add(stringOfGroup.substring(1, stringOfGroup.length() - 1));
            }
        }
        return result;
    }

    private static List<String> getMethodValue(List<String> methodStringList) {
        List<String> result = new ArrayList<>();
        Pattern pattern = Pattern.compile(METHOD_VALUE_REGEX);
        Matcher matcher;
        for (String str : methodStringList) {
            matcher = pattern.matcher(str);
            while (matcher.find()) {
                StringBuilder sb = new StringBuilder(matcher.group());
                result.add(sb.substring(1, sb.length() - 1));
            }
        }
        return result;
    }

}