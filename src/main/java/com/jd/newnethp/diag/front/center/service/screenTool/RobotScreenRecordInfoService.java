package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;

public interface RobotScreenRecordInfoService {
    /**
     * 统计一个流程id下的检测id数量
     * @param param
     * @return
     */
    Long  getScreenRecordCount(RobotBaseParam param);

    void  addScreenRecordCountToCache(Long  screenItemId);


}
