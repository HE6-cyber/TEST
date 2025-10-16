package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.newnethp.diag.front.center.export.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationItemDTO;
import java.util.List;

/**
 * 夜间速诊接口
 * author zhangshaodi
 * @date 2022/6/26 16:15
 */
public interface DiagnosisAtNightService {

    /**
     * 获取夜间速诊标签
     */
    DiagnosisAtNightTagDTO getDiagnosisAtNightTag(String userPin);
    /**
     * 获取夜间速诊弹窗
     */
    DiagnosiAtNightCouponDTO getDiagnosisAtNightPop(String userPin);
    /**
     * 获取夜间速诊服务特色
     */
    DiagnosiAtNightServiceInfoDTO getServiceFeature(Integer phoneDiag);
    /**
     * 获取夜间速诊服务能力
     */
    DiagnosiAtNightServiceAbilityDTO getServiceAbility();
    /**
     * 获取夜间速诊用户评价
     */
    List<DoctorEvaluationItemDTO> getUserEvaluate(String userPin,String tenantId);
    /**
     * 是否在夜间
     */
    Boolean isInNight();
    /**
     * 秒问京医 服务推荐卡片
     */
    DiagAtNightTrafficDistributionDTO recommendServiceAtDayTime();
    /**
     * 获取夜间速诊服务价格
     */
    DiagnosiAtNightServiceAbilityDTO getServicePrice();

}