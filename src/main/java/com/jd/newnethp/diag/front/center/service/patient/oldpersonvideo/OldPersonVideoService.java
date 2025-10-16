package com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.PageIndexUserBeneficialDTO;
import com.jd.newnethp.diag.man.center.export.dto.StopServiceDTO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 老人机视频问诊服务
 *
 * @author wangyongpeng11
 * @date 2019-12-28 18:08
 */
public interface OldPersonVideoService {
    /**
     * 查询老年机可以的权益
     * @param userPin
     * @return
     */
    List<PageIndexUserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin);
    /**
     * 查询停诊状态
     *
     * @return StopServiceDTO
     */
    StopServiceDTO getStopDiagStatus();

}
