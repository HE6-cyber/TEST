package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 电话、视频医生关闭诊前交流，屏蔽输入框上方按钮
 * @author ：zhangna12
 * @date ：2023/11/29 11:03 上午
 */
public class PageSupportDiagOpenInputBoxInit extends SingletonScript {
    private static final Logger log = LoggerFactory.getLogger(PageSupportDiagOpenInputBoxInit.class);

    private static final List<Integer> mediaBusinessSceneList = new ArrayList<>();

    static {
        mediaBusinessSceneList.add(66);
        mediaBusinessSceneList.add(68);
        mediaBusinessSceneList.add(69);
        mediaBusinessSceneList.add(319);
        mediaBusinessSceneList.add(320);
        mediaBusinessSceneList.add(409);
        mediaBusinessSceneList.add(499);
        mediaBusinessSceneList.add(507);
        mediaBusinessSceneList.add(582);
        mediaBusinessSceneList.add(584);
    }


    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }

        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);

        JSONObject result = new JSONObject();

        //读取医生的诊前交流设置开关
        InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
        if (innerBusinessDataInfo != null && diagInfo.getAppointmentTime()!= null && diagInfo.getAppointmentTime().getTime() > System.currentTimeMillis() && mediaBusinessSceneList.contains(innerBusinessDataInfo.getBusinessScene())){
            if(diagInfo.getBusinessData() != null) {
                JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
                Object allowImageTextContact = jsonObject.get("allowImageTextContact");
                log.info("PageSupportDiagOpenInputBoxServiceImpl -> run, allowImageTextContact={}", allowImageTextContact);
                if (allowImageTextContact != null && (Boolean)allowImageTextContact){
                    result.put("turnOffCommunication", false);
                } else {
                    result.put("turnOffCommunication", true);
                }
            }
        }
        return result;
    }
}
