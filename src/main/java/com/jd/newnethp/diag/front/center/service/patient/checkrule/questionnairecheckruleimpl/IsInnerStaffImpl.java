package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AccountInfoExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

/**
 * 是否是内部员工
 * author zhangshaodi
 *
 * @date 2022/11/7 20:15
 */
@Service("isInnerStaff")
public class IsInnerStaffImpl implements QuestionnaireCheckBlackService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    private static String INNER_STAFF = "isInnerStaff_";
    private static String IS_INNER_STAFF = "isInnerStaff";
    private static String NOT_INNER_STAFF = "notInnerStaff";
    @Autowired
    private AccountInfoExportRpc accountInfoExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Override
    public Boolean runCheckBlack(String userPin) {

        try {
            String cacheKey = INNER_STAFF+userPin;
            String cacheValue = jimRedisService.get(cacheKey);
            if(StringUtil.isNotBlank(cacheValue) && IS_INNER_STAFF.equals(cacheValue)){
                logger.info("IsInnerStaffImpl-->runCheckBlack isInnerStaff userPin={} ", userPin);
                return true;
            }
            if(StringUtil.isNotBlank(cacheValue) && NOT_INNER_STAFF.equals(cacheValue)){
                logger.info("IsInnerStaffImpl-->runCheckBlack notInnerStaff userPin={} ", userPin);
                return false;
            }

            Boolean result = accountInfoExportRpc.queryBindAccountInfo(userPin);
            logger.info("IsInnerStaffImpl-->runCheckBlack userPin={} result={}", userPin,result);

            if(result){
                jimRedisService.setEx(cacheKey, IS_INNER_STAFF, 60, TimeUnit.MINUTES);
            }else {
                jimRedisService.setEx(cacheKey, NOT_INNER_STAFF, 60, TimeUnit.MINUTES);
            }

            return result;
        } catch (Exception e) {
            logger.error("isInnerStaff-->queryBindAccountInfo exception",e);
        }
        return false;
    }
}
