package com.jd.newnethp.diag.front.center.service.rpc.doublecall;

import com.jd.newnethp.media.diag.export.media.param.DoubleCallParam;


/**
* @ClassName : DoubleMobileCallRpc
* @Description :  电话双呼Rpc
* @Author : ext.guoshuai5
* @Date: 2022/7/4 18:02
*/
public interface DoubleMobileCallRpc {

    /**
     * 电话双呼接口
     * @param doubleCallParam
     * @return
     */
    Boolean doubleMobileCall( DoubleCallParam doubleCallParam);

}
