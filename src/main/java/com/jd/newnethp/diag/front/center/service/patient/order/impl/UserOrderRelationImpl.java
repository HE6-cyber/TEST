package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.UserOrderRelation;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 用户 订单关系接口
 *
 * @author liujiangshan1
 * @date 2022-07-08 20:12
 */
@Service
public class UserOrderRelationImpl implements UserOrderRelation {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private ImDiagQueryExportRpc imDiagQueryExportRpc;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Override
    public Long getRecentFirstDeptId(String userPin) {
        try{
            if(StringUtil.isEmpty(userPin)){
                return null;
            }
            //获取用户最近orderId
            List<CurrentContentDTO> sessionList= imDiagQueryExportRpc.queryRecentUserSession(userPin);
            CurrentContentDTO currentContentDTO=Optional.ofNullable(sessionList).orElse(Collections.emptyList()).stream().filter(item->{return item.getDiagId()!=null;}).findFirst().orElse(null);
            if(currentContentDTO == null){
                return null;
            }
            DiagDetailDTO diagFixedInfoDTO=orderServiceRpc.getNethpDiagDetailByDiagId(currentContentDTO.getDiagId(),userPin);
            if(diagFixedInfoDTO != null){
                //先获取接诊科室，如果接诊科室为空 则返回下单科室
                if(diagFixedInfoDTO.getDiagInfoDTO().getReceptionFirstDepartmentCode()!=null){
                    logger.info("UserOrderRelationImpl,匹配的一级科室code:{}",diagFixedInfoDTO.getDiagInfoDTO().getReceptionFirstDepartmentCode());
                    return diagFixedInfoDTO.getDiagInfoDTO().getReceptionFirstDepartmentCode();
                }
                logger.info("UserOrderRelationImpl,匹配的一级科室code:{}",diagFixedInfoDTO.getDiagInfoDTO().getFirstDepartmentCode());
                return diagFixedInfoDTO.getDiagInfoDTO().getFirstDepartmentCode();
            }
            return null;
        }catch (Exception e){
            logger.error("UserOrderRelationImpl,查询用户最近一单报错:{}",e);
            return null;
        }
    }
}
