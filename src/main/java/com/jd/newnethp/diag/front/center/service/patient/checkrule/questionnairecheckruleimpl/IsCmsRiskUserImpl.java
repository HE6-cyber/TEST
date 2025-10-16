package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.crm.csms.facade.jsf.domain.CustomerLevelVo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.rpc.datacenter.DataCenterRemoteServiceRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/11/7 18:47
 */
@Service("isCmsRiskUser")
public class IsCmsRiskUserImpl implements QuestionnaireCheckBlackService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private DataCenterRemoteServiceRpc dataCenterRemoteServiceRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Boolean runCheckBlack(String userPin) {
        try {
            //通过用户pin和系统来源查询用户tagDataCode
            CustomerLevelVo customerLevelVo = dataCenterRemoteServiceRpc.queryCsmsInfoByCustomerVo(userPin);
            if (customerLevelVo != null) {

                String tagDataCode = customerLevelVo.getTagDataCode();
                logger.info("isCmsRiskUser-->queryCsmsInfoByCustomerVo csms tagDataCode={}", tagDataCode);
                if (StringUtil.hasBlank(tagDataCode)) {
                    logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms tagDataCode is null userPin={}", userPin);
                    return false;
                }
                String[] split = tagDataCode.split(";");

                //获取风险用户tagDataCode配置
                String csmsconf = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CSMS_USER_MARK, "");
                if (StringUtil.isBlank(csmsconf)) {
                    logger.info("isCmsRiskUser-->queryCsmsInfoByCustomerVo csms ducc conf is null userPin={}", userPin);
                    return false;
                }
                JSONObject jsonObject = JsonUtil.parseObject(csmsconf);

                //遍历判断 客服用户返回的用户tagDataCode  是否在风险用户tagDataCode配置中
                for (int i = 0; i < split.length; i++) {
                    String tagDataCodeconf = jsonObject.getString(split[i]);
                    logger.info("isCmsRiskUser-->queryCsmsInfoByCustomerVo csms tagDataCodeconf={}", tagDataCodeconf);
                    if (!StringUtil.hasBlank(tagDataCodeconf)) {
                        logger.info("isCmsRiskUser-->queryCsmsInfoByCustomerVo csms userPin={}", userPin);
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("isCmsRiskUser-->queryCsmsInfoByCustomerVo csms exception");
            return false;
        }
    }
}
