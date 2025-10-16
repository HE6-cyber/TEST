package com.jd.newnethp.diag.front.center.service.commonlist.dto;

import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections.MapUtils;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 列表查询-基础上下文
 *
 * @author chenweixu3
 * @date 2023/3/16 6:10 PM
 **/
@Builder
public class ListBaseContext {

    /**
     * 业务线
     */
    @Getter
    @NotNull(message = "所属业务线不能为空!")
    private final String businessLine;
    /**
     * userPin
     */
    @Getter
    private final String userPin;
    /**
     * 页面参数
     */
    @Getter
    private final Map<String, Object> pageParam;
    /**
     * 扩展参数
     */
    @Getter
    private final Map<String, Object> contextParam;
    /**
     * 查询结果列表数据
     */
    private ConcurrentHashMap<String, Map<String, ?>> queryResultData;
    /**
     * 转换后的待加工列表数据
     */
    private ConcurrentHashMap<String, List<?>> processResultData;
    /**
     * 合并后返回的列表数据
     */
    private List<Object> mergedResult;
    /**
     * logId
     */
    @Getter
    @Setter
    private String logId;
    /**
     * nhpTraceLogId
     */
    @Getter
    @Setter
    private String nhpTraceLogId;
    /**
     * 异常
     */
    @Getter
    @Setter
    private Exception exception;

    public ConcurrentHashMap<String, Map<String, ?>> getQueryResultData() {
        if (MapUtils.isEmpty(queryResultData)) {
            synchronized (this) {
                if (MapUtils.isEmpty(queryResultData)) {
                    queryResultData = new ConcurrentHashMap<>(1);
                }
            }
        }
        return queryResultData;
    }

    public ConcurrentHashMap<String, List<?>> getProcessResultData() {
        if (MapUtils.isEmpty(processResultData)) {
            synchronized (this) {
                if (MapUtils.isEmpty(processResultData)) {
                    processResultData = new ConcurrentHashMap<>(1);
                }
            }
        }
        return processResultData;
    }

    public List<Object> getMergedResult() {
        if (CollectionUtil.isEmpty(mergedResult)) {
            synchronized (this) {
                if (CollectionUtil.isEmpty(mergedResult)) {
                    mergedResult = new ArrayList<>(10);
                }
            }
        }
        return mergedResult;
    }

    public void putQueryResultData(String key, Map<String, Object> value) {
        if (MapUtils.isEmpty(queryResultData)) {
            synchronized (this) {
                if (MapUtils.isEmpty(queryResultData)) {
                    queryResultData = new ConcurrentHashMap<>(1);
                }
            }
        }
        if (queryResultData.containsKey(key)) {
            throw new BusinessException(new ErrorCode() {
                @Override
                public String getCode() {
                    return "987654";
                }
                @Override
                public String getDescription() {
                    return "putQueryResultData对已存在的key进行覆盖";
                }
            });
        }
        queryResultData.put(key, value);
    }

    public void putProcessResultData(String key, List<Object> value) {
        if (MapUtils.isEmpty(processResultData)) {
            synchronized (this) {
                if (MapUtils.isEmpty(processResultData)) {
                    processResultData = new ConcurrentHashMap<>(1);
                }
            }
        }
        if (processResultData.containsKey(key)) {
            throw new BusinessException(new ErrorCode() {
                @Override
                public String getCode() {
                    return "987654";
                }
                @Override
                public String getDescription() {
                    return "putProcessResultData对已存在的key进行覆盖";
                }
            });
        }
        processResultData.put(key, value);
    }

    public void addMergedResult(List<?> value) {
        if (CollectionUtil.isEmpty(mergedResult)) {
            synchronized (this) {
                if (CollectionUtil.isEmpty(mergedResult)) {
                    mergedResult = new ArrayList<>(10);
                }
            }
        }
        mergedResult.addAll(value);
    }

}