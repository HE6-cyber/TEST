package com.jd.newnethp.diag.front.center.service.commoncomponent;

import java.util.Map;

/**
 * 组件数据处理
 * @author zhangkai317
 */
public interface ComponentDataHandel {

    <T> T findParamVal(String key, Class<T> className);

    <T> T findContextVal(String key, Class<T> className);

    default <T> T findVal(Map<String,Object> map, String key, Class<T> className){
        Object object = map.get(key);
        if (object == null) {
            return null;
        }
        if (className.isInstance(object)) {
            return (className.cast(object));
        }
        //如果是数字型采用适配的方式进行返回
        if(object instanceof Number){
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
}
