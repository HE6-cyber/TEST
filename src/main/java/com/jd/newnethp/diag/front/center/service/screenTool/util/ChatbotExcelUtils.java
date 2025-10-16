package com.jd.newnethp.diag.front.center.service.screenTool.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ChatbotExcelUtils {

    public static   InputStream getInputStream(String ossUrl) {
        InputStream inputStream = null;
        try {
            String newOssUrl = convert2IntranetUrl(ossUrl);
            inputStream = getInputStreamByUrl(newOssUrl);
        }catch (Throwable ex){
            log.error("ChatbotExcelUtils.getInputStream 文件解析失败 ossUrl={}", ossUrl);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        return inputStream;
    }

    public static String convert2IntranetUrl(String url) {
        if (url == null) {
            return null;
        }
        if (url.startsWith("https")) {
            url = url.replaceFirst("https", "http");
        }
        url = url.replaceFirst("jkstorage\\.360buyimg\\.com", "storage.jd.local");
        url = url.replaceFirst("storage\\.jd\\.com", "storage.jd.local");
        url = url.replaceFirst("storage\\.360buyimg\\.com", "storage.jd.local");
        return url;
    }



    public static InputStream getInputStreamByUrl(String url) {
        try {
            HttpResponse execute = HttpRequest.get(url).execute();
            if (HttpStatus.SC_OK == execute.getStatus()){
                InputStream inputStream = execute.bodyStream();
                return inputStream;
            }
        }catch (Throwable ex){
            log.error("ChatbotExcelUtils.getInputStream==>error",ex);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        return null;
    }


    /**
     * 解析出来有可能存在空数据
     *
     * @param inputStream
     * @param clazz
     * @param <T>
     * @return
     */
    public static <T> List<T> parseFromInputSteam(InputStream inputStream, Class<T> clazz) {
        List<T> res = new ArrayList<>();
        long limit = 60000;
        EasyExcel.read(inputStream, clazz, new AnalysisEventListener<T>() {
            public final List<T> dataList = new ArrayList<>();

            @Override
            public void invoke(T data, AnalysisContext context) {
                if (dataList.size() > limit) {
                    throw new RuntimeException("excel文件中数量不能超过" + limit + "条");
                }
                dataList.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                res.addAll(dataList);
            }
        }).sheet().doRead();
        return res;
    }

    /**
     * 读取excel文件
     * @param ossUrl
     * @return
     * @param <T>
     */
    public static List<Map<String,String>> parseMapFromFile(String ossUrl) {
        InputStream inputStream = getInputStream(ossUrl);
        List<Map<String, String>> dataList = new ArrayList<>();
        List<String> headers = new ArrayList<>(); // 存储列名
        // 使用MapListener，它会将每行数据以Map的形式返回
        long limit = 60000;
        EasyExcel.read(inputStream, new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                headers.clear();
                // 解析表头（安全处理索引顺序）
                int maxIndex = headMap.keySet().stream().max(Integer::compare).orElse(-1);
                for (int i = 0; i <= maxIndex; i++) {
                    headers.add(headMap.get(i));
                }
                if (CollectionUtil.isEmpty(headers)) {
                    throw new RuntimeException("表头为空");
                }
            }

            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
                if (dataList.size() > limit) {
                    throw new RuntimeException("excel文件中数量不能超过" + limit + "条");
                }
                Map<String, String> stringMap = new LinkedHashMap<>();
                for (Map.Entry<Integer, String> entry : data.entrySet()) {
                    stringMap.put(headers.get(entry.getKey()), entry.getValue() == null ? null : entry.getValue());
                }
                dataList.add(stringMap);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();
        return dataList;
    }

}
