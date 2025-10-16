package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Maps
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.UserIdentityExportRpc
import com.jd.newnethp.diag.review.center.export.dto.UserIdentityDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 用户取消问诊单
 * 用户取消专用，内部有默认取消原因
 * @author zhangyafeng1
 * @date 2023-11-27 16:39
 */
class FrontFassPlusAndNewUserFlagScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassPlusAndNewUserFlagScript.class);

    @Autowired
    private TradeDiagStatusChangeExportRpc tradeDiagStatusChangeExportRpc;
    @Autowired
    private UserIdentityExportRpc userIdentityExportRpc;

    @Override
    Object run(Binding binding) {
        String userPin = binding.getVariable("pin") as String;
        if (StringUtil.isEmpty(userPin)){
            // 不是自己的单，不能取消
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        logger.info("FrontFassPlusAndNewUserFlagScript->run,userPin:{}", userPin);
        Map map = Maps.newHashMap();
        // rpc查询用户身份
        UserIdentityDTO userIdentity = userIdentityExportRpc.queryUserIdentity(userPin)
        if (Objects.isNull(userIdentity)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        map.put("type",userIdentity.getType());
        map.put("desc",userIdentity.getDesc());
        map.put("plusRightRemainingNum",userIdentity.getPlusRightRemainingNum());
        return map
    }
}
