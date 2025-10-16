package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.JPeasRequestParam;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.order.center.query.export.param.QueryDiagInfoListByParentDiagIdParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 皮肤科-答题结果页信息
 * FrontFassQuestionnaireResultsPageData
 */
public class QuestionnaireResultsPageData extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Autowired
    private JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    /**
     * 京豆个数
     */
    private static final Integer amount = 50;
    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = new JSONObject(variables);
        if(StringUtils.isBlank(param.getString("pin"))){
            throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
        }
        String pin = param.getString("pin");
        Long diagId = param.getLong("diagId");
        Map result = new HashMap();
        try {
            DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(pin, diagId);
            if(diagInfoDTO == null || !Objects.equals(diagInfoDTO.getUserPin(), pin)){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setOperateType(55L);
            userOperateMarkDTO.setSpare(0L);
            userOperateMarkDTO.setPin(String.format("%s_%s", pin, diagId));
            UserOperateMarkDTO resultMark = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
            //提单按钮状态：1：可以提单 2：问诊权益已使用 3：问诊权益已过期
            result.put("submitButtonType", 1);
            result.put("amount", amount);
            result.put("businessScene", 495);
            if (resultMark == null) {
                result.put("timeout", 7*24*60*60*1000);
                //领取状态，0：未领取，1：已领取
                result.put("receiveStatu", 0);
                //发放京豆
                //Boolean s = jingBeanJsfFacadeRpc.incomeBeans(buildJPeasRequestParam(pin, diagId));
                //if(BooleanUtils.isTrue(s)){
                    //如果发放成功了，就标记已发放
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
                //}
            } else {
                result.put("receiveStatu", 1);
                Date modified = resultMark.getModified();
                long l = modified.getTime() + 7 * 24 * 60 * 60 * 1000 - System.currentTimeMillis();
                if(l > 0){
                    result.put("timeout", l);
                    QueryDiagInfoListByParentDiagIdParam queryDiagInfoListByParentDiagIdParam = new QueryDiagInfoListByParentDiagIdParam();
                    queryDiagInfoListByParentDiagIdParam.setParentDiagId(diagId);
                    queryDiagInfoListByParentDiagIdParam.setUserPin(pin);
                    queryDiagInfoListByParentDiagIdParam.setType(1);
                    List<DiagInfoDTO> diagInfoDTOS = diagDetailInfoRpc.queryDiagDetailListByParentDiagId(queryDiagInfoListByParentDiagIdParam);
                    diagInfoDTOS = diagInfoDTOS.stream().filter(item->  item.getInnerBusinessData() != null && Objects.equals(JsonUtil.parseObject(item.getInnerBusinessData()).getInteger("businessScene"), 495)).collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(diagInfoDTOS)){
                        result.put("submitButtonType", 2);
                    }
                } else {
                    result.put("timeout", 0);
                    result.put("submitButtonType", 3);
                }
            }
            return result;
        } catch (Exception e) {
            logger.error("QuestionnaireResultsPageData.operateDetail->run|业务异常|Exception:{}", e);
        }
        return null;
    }
    private JPeasRequestParam buildJPeasRequestParam(String userPin, Long diagId){
        JPeasRequestParam jPeasRequestParam = new JPeasRequestParam();
        jPeasRequestParam.setUserPin(userPin);
        jPeasRequestParam.setCallerId("767");
        jPeasRequestParam.setBusinessId("1604404");
        jPeasRequestParam.setTopBusinessId("10000");
        jPeasRequestParam.setSecondBusinessId("10105");
        jPeasRequestParam.setKey("7da4ea6ab2da4431a891f19b84b5c50b");
        jPeasRequestParam.setAmount(amount);
        jPeasRequestParam.setBusinessBill1(diagId +"");
        jPeasRequestParam.setTitle("皮肤医院专属激励");
        return jPeasRequestParam;
    }

}
