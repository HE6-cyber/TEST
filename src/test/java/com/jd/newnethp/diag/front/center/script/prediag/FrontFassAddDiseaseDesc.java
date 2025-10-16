package com.jd.newnethp.diag.front.center.script.prediag;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiseaseDescDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.AddDiseaseDescParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * 提交补充资料接口
 */
public class FrontFassAddDiseaseDesc extends SingletonScript {

    @Autowired
    private TradeDiagInfoChangeExportRpc tradeDiagInfoChangeExportRpc;

    /**
     * 通用脚本线程池
     */
    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    /**
     * 发送卡片消息接口
     */
    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassAddDiseaseDesc script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();

        Map param = binding.getVariables();
        if (Objects.isNull(param) || Objects.isNull(param.get("pin"))) {
            logger.error("FrontFassAddDiseaseDesc script param is null");
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        AddDiseaseDescParam addDiseaseDescParam=new AddDiseaseDescParam();
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(param));
        String userPin = jsonObject.getString("pin");
        addDiseaseDescParam.setUserPin(userPin);
        Long diagId = jsonObject.getLong("diagId");
        addDiseaseDescParam.setDiagId(diagId);
        DiseaseDescDTO diseaseDescDTO = jsonObject.getObject("diseaseDescDTO", DiseaseDescDTO.class);
        diseaseDescDTO.setCreateTime(new Date().getTime());
        addDiseaseDescParam.setDiseaseDescDTO(diseaseDescDTO);
        addDiseaseDescParam.setSupplementType(DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT.getType());
       /* AddDiseaseDescParam addDiseaseDescParam = JsonUtil.parseObject(JsonUtil.toJSONString(param), AddDiseaseDescParam.class);
        addDiseaseDescParam.setUserPin(param.get("pin").toString());
        DiseaseDescDTO diseaseDescDTO = addDiseaseDescParam.getDiseaseDescDTO();
        diseaseDescDTO.setCreateTime(new Date().getTime());
        addDiseaseDescParam.setDiseaseDescDTO(diseaseDescDTO);*/
        Boolean addResult = tradeDiagInfoChangeExportRpc.addDiseaseDesc(addDiseaseDescParam);
        result.put("addResult", addResult);
        if (addResult) {
            result.put("msg", "补充资料成功");
            //异步发送补充信息会话消息
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                logger.info("FrontFassAddDiseaseDesc -> run start 异步发送补充信息消息");
                //发送患者补充信息会话消息
                SendMessageData sendSuppleMessageData = new SendMessageData();
                sendSuppleMessageData.setBusinessId("front_msg_dd_add_disease_result");
                sendSuppleMessageData.setEvent("diag");
                sendSuppleMessageData.setEventType("FRONT_MSG_DD_ADD_DISEASE_RESULT");
                Map<String, Object> suppleParam = new HashMap<>();
                suppleParam.put("userPin", param.get("pin").toString());
                suppleParam.put("diagId", Long.valueOf(param.get("diagId").toString()));
                sendSuppleMessageData.setParam(suppleParam);
                logger.info("FrontFassAddDiseaseDesc -> run start, sendSuppleMessageData={}", JsonUtil.toJSONString(sendSuppleMessageData));
                Map<String, MessageSendResultData> suppleMsgResult = messageFrameUtil.senMsg(sendSuppleMessageData);
                logger.info("FrontFassAddDiseaseDesc -> run suppleMsgResult={}", JsonUtil.toJSONString(suppleMsgResult));
                return null;
            }, commonThreadPoolTaskExecutor);
        } else {
            result.put("msg", "补充病情资料失败");
        }

        logger.info("FrontFassAddDiseaseDesc script result={}", JsonUtil.toJSONString(result));
        return result;
    }
}
