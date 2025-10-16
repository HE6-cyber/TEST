package com.jd.newnethp.diag.front.center.service.patient.page;

import com.jd.newnethp.diag.front.center.export.dto.PageDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.HomePageInfoDTO;

import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/30 17:58
 */
public interface PageExportService {


    PageDetailDTO getWaiteReplyPageData(String userPin, Long orderId,String loginType);

    /**
     * 前端标记接口
     * @param userPin
     * @param diagId
     * @param operateType
     * @return
     */
    Boolean markRead(String userPin,Long diagId,Long operateType);

    List<HomePageInfoDTO> getHomePageInfoSecondPhase(Map map);

}
