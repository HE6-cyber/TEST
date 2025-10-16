package com.jd.newnethp.diag.front.center.service.patient.card.param;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.impl.FindDoctorFloorElementServiceImpl;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:23
 */
public class ParamContext {
    private final static Logger logger = LogUtil.getLogger(ParamContext.class);


    private Map<String,Object> paramMap=new ConcurrentHashMap<>();

    public String getString(String key){
        Object obj=paramMap.get(key);
        return obj==null?null:obj.toString();
    }

    public Object getObject(String key){
       return paramMap.get(key);
    }

    public void putObject(String key,Object value){
        if(key == null || value == null){
            return ;
        }
        paramMap.put(key,value);
    }

    public <T> T putObjectReturn(String key,T value){
        if(key == null || value == null){
            return value;
        }
        paramMap.put(key,value);
        return value;
    }


    public Map<String,Object> toSingleMap(){
        return paramMap;
    }

    public <T> T  getParamObj(String key){
        Object obj=paramMap.get(key);
        if(obj == null){
            return null;
        }
        try{
            return (T) obj;
        }catch (Exception e){
            logger.error("ParamContext,参数转化异常",e);
        }
        return null;
    }

    public <T> T  getParamObjOrDefault(String key,T defaultV){
        Object obj=paramMap.get(key);
        if(obj == null){
            return defaultV;
        }
        try{
            return (T) obj;
        }catch (Exception e){
            logger.error("ParamContext,参数转化异常",e);
        }
        return defaultV;
    }

}
