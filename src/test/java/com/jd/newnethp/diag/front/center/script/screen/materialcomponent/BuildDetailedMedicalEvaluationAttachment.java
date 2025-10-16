package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName BuildDetailedMedicalEvaluationAttachment
 * @Author gaoyanguo3
 * @Description 详细问诊评价卡片
 * @Date 14:39 2025/4/17
 **/
public class BuildDetailedMedicalEvaluationAttachment extends SingletonScript {





    @Override
    public Object run(Binding binding) {
        logger.info("BuildDetailedMedicalEvaluationAttachment.run binding={}", JsonUtil.toJSONString(binding));
        Long screenRecordId = (Long) binding.getVariable("screenRecordId");
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
        ChatBotDetailQaInfo detailedQaDataInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(detailedQaDataInfo)){
            logger.info("BuildDetailedMedicalEvaluationAttachment.run 详细问诊数据为空 detailedQaDataInfo为空");
            return null;
        }


        JSONObject jsonObject = new JSONObject();
        JSONObject dataObj = new JSONObject();
        // 在多角色融合流程中，定制化标题
        if (Objects.equals(listener.getScreenItemInfo().getScreenItemId(),174L)) {
            dataObj.put("title", "邀请您评价（您可继续补充信息或提问）");
        } else if (Objects.equals(listener.getScreenItemInfo().getScreenItemId(),177L)) {
            dataObj.put("title", "邀请您评价（您可继续补充信息或提问）");
        } else {
            dataObj.put("title", "邀请您评价本次大为的服务");
        }
        dataObj.put("evaluateId",String.valueOf(detailedQaDataInfo.getDetailedQaId()));
        dataObj.put("diagId",detailedQaDataInfo.getDiagId());
        dataObj.put("screenRecordId",screenRecordId);
        dataObj.put("list", buildEvaluateTemplateData());
        jsonObject.put("data",dataObj);
        jsonObject.put("code", "00010265");
        jsonObject.put("position", "suffix");
        return jsonObject;
    }


    private List<JSONObject>   buildEvaluateTemplateData(){
        List<JSONObject>  dataList =new ArrayList<>();
        JSONObject   helpJsonObject = new JSONObject();
        helpJsonObject.put("icon","https://img14.360buyimg.com/imagetools/jfs/t1/329096/22/73/2166/68a3000cF3de96234/92d21f96b370173e.png");
        helpJsonObject.put("text","需改进");
        helpJsonObject.put("code","noHelpEvaluate");
        dataList.add(helpJsonObject);

        JSONObject   noHelpJsonObject = new JSONObject();
        noHelpJsonObject.put("icon","https://img14.360buyimg.com/imagetools/jfs/t1/298644/22/25366/2494/687ef46cF5d352afa/0d7c12afd3069206.png");
        noHelpJsonObject.put("text","赏好评");
        noHelpJsonObject.put("code","helpEvaluate");
        dataList.add(noHelpJsonObject);

        return dataList;
    }


}
