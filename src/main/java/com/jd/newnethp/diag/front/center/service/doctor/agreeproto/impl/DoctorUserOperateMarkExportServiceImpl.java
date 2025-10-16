package com.jd.newnethp.diag.front.center.service.doctor.agreeproto.impl;

import com.jd.newnethp.diag.front.center.service.doctor.agreeproto.DoctorUserOperateMarkExportService;
import com.jd.newnethp.diag.front.center.service.doctor.agreeproto.rpc.DoctorUserOperateMarkExportServiceRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * service层调用 rpc 层
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:38
 */
@Service
public class DoctorUserOperateMarkExportServiceImpl implements DoctorUserOperateMarkExportService {

    @Autowired
    private DoctorUserOperateMarkExportServiceRpc userOperateMarkExportServiceRpc;

    @Override
    public Boolean isRead(UserOperateMarkDTO userOperateMarkDTO) {
        return userOperateMarkExportServiceRpc.isRead(userOperateMarkDTO);
    }

    @Override
    public Boolean markRead(UserOperateMarkDTO userOperateMarkDTO) {
        return userOperateMarkExportServiceRpc.markRead(userOperateMarkDTO);
    }
}
