package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.math.NumberUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value

/**
 * 主站风控查询
 * @ClassName FrontFassPreDiagSensitiveWordCheck
 * @Description
 * @Author lvyifan
 * @Date 2023/5/23 11:44
 * */
public class FrontFassPreDiagSensitiveWordCheck extends SingletonScript {

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(FrontFassPreDiagSensitiveWordCheck.class);

    @Value('${com-env}')
    String comEnv;

    @JsfActuator(export = "com.jd.sensitiveword.service.SensitiveWordJsfService", alias = 'sensitiveword_small_text_ht', isDynamicToken = true, token = '')
    private JsfActuatorProxy jsfResourceSensitiveWordCheckHt;

    @JsfActuator(export = "com.jd.sensitiveword.service.SensitiveWordJsfService", alias = 'sensitiveword_small_text_lf', isDynamicToken = true, token = '')
    private JsfActuatorProxy jsfResourceSensitiveWordCheckLf;

    /**
     * 机房垂直调用获取过敏词服务
     * */
    private JsfActuatorProxy getJsfResourceSensitiveWordCheck() {
        if (comEnv.equals("ht")) {
            logger.info("FrontFassPreDiagSensitiveWordCheck -> getJsfResourceSensitiveWordCheck comEnv={}", comEnv);
            return this.jsfResourceSensitiveWordCheckHt;
        } else {
            logger.info("FrontFassPreDiagSensitiveWordCheck -> getJsfResourceSensitiveWordCheck comEnv={}", comEnv);
            return this.jsfResourceSensitiveWordCheckLf;
        }
    }

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        //1.校验主诉文本必传
        logger.info("FrontFassPreDiagSensitiveWordCheck text:{}", binding.getVariable("text"));
        def text = binding.getVariable("text") as String;
        if (StringUtil.isBlank(text)) {
            logger.error("FrontFassPreDiagSensitiveWordCheck text is null");
            return [isPass: true]
//            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        //校验最少5个字，少于5个字toast提示：请至少输入5个字
        if (text.length() < 5) {
            logger.error("FrontFassPreDiagSensitiveWordCheck text Less than 5 words");
            throw new BusinessException(new RpcResultErrorCode("201900", "请至少输入5个字"));
        }

        // 参数类型
        String[] parameterTypes = new String[]{"com.jd.sensitiveword.domain.SensitiveWordCheckRequest"};
        // 参数对象
        Map checkRequest = new HashMap();
        checkRequest.put("text", text);
        checkRequest.put("useCategory", 355);
        checkRequest.put("subCategorys", Lists.newArrayList("0"));
        Object[] args = new Object[]{checkRequest};
        //泛化调用
        logger.info("FrontFassPreDiagSensitiveWordCheck checkSensitiveWord args:{}", JsonUtil.toJSONString(args))
        Object jsfResultObj = this.getJsfResourceSensitiveWordCheck().generalizationInvoke("checkSensitiveWord", parameterTypes, args);
        logger.info("FrontFassPreDiagSensitiveWordCheck checkSensitiveWord result:{}", JsonUtil.toJSONString(jsfResultObj))

        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));

        Integer state = jsonObject.getInteger("state");
        //调用失败 如超时、服务异常等情况时返回 1；接口成功调用返回 0
        //处理接口调用失败的情况
        if (!NumberUtils.INTEGER_ZERO.equals(state)) {
            logger.error("FrontFassPreDiagSensitiveWordCheck checkSensitiveWord fail message:{}", jsonObject.getString("message"));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        //是否通过: 请求体中存在一个或多个敏感词时 返回false;请求体中不包含敏感词 返回true
        def isPass = jsonObject.getBoolean("isPass")
        if (isPass) {
            return [isPass: true]
        }
        logger.error("FrontFassPreDiagSensitiveWordCheck checkSensitiveWord fail words:{}, message:{}", jsonObject.getJSONArray("words"), jsonObject.getString("message"));
        throw BusinessException.asBusinessException(new RpcResultErrorCode("201901", "病情描述存在敏感内容，请重新编辑后再提交"));
    }
}