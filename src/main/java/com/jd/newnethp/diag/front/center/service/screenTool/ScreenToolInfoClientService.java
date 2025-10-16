package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoParam;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenRecordInfoParam;

/**
 * @ClassName ScreenToolInfoClientService
 * @Author gaoyanguo3
 * @Description
 * @Date 15:46 2025/6/5
 **/
public interface ScreenToolInfoClientService {


    /**
     * 创建或者更新流程信息
     * @param param
     * @return
     */
    ScreenItemInfoDTO   createOrUpdateScreenItemInfo(ScreenItemInfoParam param);

    /**
     * 创建检测Id信息
     * @param param
     * @return
     */
    ScreenBaseInfoDTO   createScreenRecordInfo(ScreenRecordInfoParam param);



}
