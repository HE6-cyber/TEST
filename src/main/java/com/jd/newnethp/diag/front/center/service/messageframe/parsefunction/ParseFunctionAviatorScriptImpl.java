package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;


import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jdh.nethp.message.frame.util.ParseFunction;
import com.jdh.nethp.message.frame.util.ParseFunctionColonOperationImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


@Service("ParseFunction_aviator_script")
public class ParseFunctionAviatorScriptImpl implements ParseFunction {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public String execute(String param, String paramMap) {

        logger.debug("ParseFunctionAviatorScriptImpl->execute param={}",param);
        if (StringUtil.isBlank(param)) return "";
        //{用&<&来代替，}用&>&来代替
        param = param.replace("&<&", "{").replace("&>&","}");
        Object obj = null;
        try{
            Map map = JsonUtil.parseObject(paramMap,Map.class);
            obj = AviatorEvaluator.execute(param,map,true);
            logger.info("ParseFunctionAviatorScriptImpl->execute res:{}",JsonUtil.toJSONString(obj));
        }catch (Exception exception){
            logger.info("ParseFunctionAviatorScriptImpl->execute error",exception);
        }
        return Objects.isNull(obj) ? "" : obj.toString();
    }

    public static void main(String[] args) {
        ParseFunction pf = new ParseFunctionColonOperationImpl();
//
//        String s = "'${channel}'=='13' ?'/pages/login/transfer/transfer?appId=wx862d8e26109609cb&path=%2Fpages%2Flogin%2Fwv-common%2Fwv-common%3Fh5_url%3Dhttps%253A%252F%252Fyao.jkcsjd.com%252Faccount%252Forder%252Flist':'https://yao.jkcsjd.com/account/order/list?activityPlace=1647425809894'";
//        String paramAndReplace = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(s), "{\"channel\":13}");
//        System.out.println(paramAndReplace);
        Map map = new HashMap();
        map.put("channel",13);
        String res = "aa"+pf.execute("if(channel==13){return 180;} else {return 190;}", JsonUtil.toJSONString(map));
        System.out.println(res);
    }
}
