package com.jd.newnethp.diag.front.center.service.patient.user;

import com.jd.medicine.base.common.exception.BusinessException;

import java.util.Map;

/**
 * 用户标签上下文
 */
public class UserTagContext {

    /**
     * 用户PIN
     */
    private String userPin;

    /**
     * 标识id
     */
    private String pageId;

    private String logId;

    private String nhpTraceLogId;

    /**
     * 上下文参数
     */
    private Map<String,Object> contextParam;

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getNhpTraceLogId() {
        return nhpTraceLogId;
    }

    public void setNhpTraceLogId(String nhpTraceLogId) {
        this.nhpTraceLogId = nhpTraceLogId;
    }

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    public Map<String, Object> getContextParam() {
        return contextParam;
    }

    public void setContextParam(Map<String, Object> contextParam) {
        this.contextParam = contextParam;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }


    public <T> T find(String key, Class<T> className) {
        Object object = contextParam.get(key);
        if (object == null) {
            return null;
        }
        return formatObject(object,className);
    }

    public <T> T formatObject(Object object,Class<T> className){
        if (className.isInstance(object)) {
            return (className.cast(object));
        }
        //如果是数字型采用适配的方式进行返回
        if(Number.class.isInstance(object)){
            switch (className.getSimpleName()){
                case  "Long":
                    return className.cast(Long.parseLong(object.toString()));
                case "Integer":
                    return className.cast(Integer.parseInt(object.toString()));
                case "Short":
                    return className.cast(Short.parseShort(object.toString()));
                case "Float":
                    return className.cast(Float.parseFloat(object.toString()));
                case "Double":
                    return className.cast(Double.parseDouble(object.toString()));
                case "Byte":
                    return className.cast(Byte.parseByte(object.toString()));
            }
        }
        return null;
    }

    /**
     *
     * @param key
     * @param object
     * @throws BusinessException
     */
    public void put(String key, Object object) throws BusinessException {
        if(object == null){
            return;
        }
        contextParam.put(key, object);
    }
}
