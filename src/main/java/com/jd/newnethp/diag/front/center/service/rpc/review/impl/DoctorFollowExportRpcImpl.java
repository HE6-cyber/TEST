package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.DoctorFollowExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.newnethp.diag.review.center.export.service.DoctorFollowExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/9/21 16:05
 */
@Service
public class DoctorFollowExportRpcImpl implements DoctorFollowExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DoctorFollowExport doctorFollowExport;
    @Override
    @JProfiler(jKey = "rpc.review.doctorFollowExport.getDoctorFollowUserList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public int getDoctorFollowUserList(Long doctorId) {
        try {
            DoctorFollowQueryDTO followQueryDTO = new DoctorFollowQueryDTO();
            followQueryDTO.setDoctorId(doctorId);
            logger.info("DoctorFollowExportRpcImpl followQueryDTO={}", JsonUtil.toJSONString(followQueryDTO));
            Result<Pagination<DoctorFollowDTO>> doctorFollowUser = doctorFollowExport.getDoctorFollowUserList(followQueryDTO);
            logger.info("DoctorFollowExportRpcImpl doctorFollowUser={}", JsonUtil.toJSONString(doctorFollowUser));
            if (doctorFollowUser != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorFollowUser.getCode())) {
                return doctorFollowUser.getData().getTotalCount();
            }
        } catch (Throwable e) {
            logger.error("DoctorHeadNewServiceImpl-->setDoctorFans, error:{}", e.getMessage());
        }
        return 0;
    }
}
