package com.jd.newnethp.diag.front.center.service.patient.lrj.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjAuthService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjRxService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjBindRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 老人机处方的服务
 *
 * @author liudehui1
 * @date 2019-11-20 17:11
 */
@Service
public class LrjRxServiceImpl implements LrjRxService {
    /**
     * lrjAuthService
     */
    @Autowired
    private LrjAuthService lrjAuthService;
    /**
     * lrjBindRpc
     */
    @Autowired
    private LrjBindRpc lrjBindRpc;


    @Override
    public Result queryRxDetailByDiagId(String childrenPin, String parentPhone, Long diagId) {
        String userPin = lrjBindRpc.getParentPin(childrenPin, parentPhone);

        return null;
    }

    @Override
    public Result queryRxDetailByRxId(String childrenPin, String parentPhone, Long rxId) {

        return null;
    }
}
