package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserLevelExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/11/7 18:51
 */
@Service("isReviewBlackUser")
public class IsReviewBlackUserImpl implements QuestionnaireCheckBlackService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserLevelExportRpc userLevelExportRpc;
    @Override
    public Boolean runCheckBlack(String userPin) {
        try {
            UserLevelDTO userLevel = userLevelExportRpc.getUserLevel(userPin, "black");
            logger.info("isReviewBlackUser-->getUserLevel userLevel={}", JsonUtil.toJSONString(userLevel));
            if (userLevel != null) {
                logger.info("isReviewBlackUser-->getUserLevel in black table userPin={}", userPin);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("isReviewBlackUser-->getUserLevel exception");
            return false;
        }
    }
}
