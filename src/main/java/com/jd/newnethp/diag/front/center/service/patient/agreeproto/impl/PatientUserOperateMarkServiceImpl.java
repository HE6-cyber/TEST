package com.jd.newnethp.diag.front.center.service.patient.agreeproto.impl;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.OperateMarkPostFilter;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.PatientUserOperateMarkService;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * service层调用 rpc 层
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:38
 */
@Service
public class PatientUserOperateMarkServiceImpl implements PatientUserOperateMarkService {

    /** logger */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private PatientUserOperateMarkServiceRpc userOperateMarkServiceRpc;

    @Autowired(required = false)
    private List<OperateMarkPostFilter> filterList;

    @Override
    public Boolean isRead(UserOperateMarkDTO userOperateMarkDTO) {
        return userOperateMarkServiceRpc.isRead(userOperateMarkDTO);
    }

    @Override
    public Boolean markRead(UserOperateMarkDTO userOperateMarkDTO) {
        return userOperateMarkServiceRpc.markRead(userOperateMarkDTO);
    }

    @Override
    public Boolean isReadContext(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {
        readBefore(userOperateMarkDTO,paramContext);
        Boolean result=userOperateMarkServiceRpc.isRead(userOperateMarkDTO);
        readAfter(userOperateMarkDTO,paramContext,result);
        return result;
    }




    @Override
    public Boolean markReadContext(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {
        markBefore(userOperateMarkDTO,paramContext);
        Boolean result=userOperateMarkServiceRpc.markRead(userOperateMarkDTO);
        markAfter(userOperateMarkDTO,paramContext,result);
        return result;
    }

    private void markAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext, Boolean result) {
        try{
            if(CollectionUtil.isEmpty(filterList)){
                logger.info("PatientUserOperateMarkServiceImpl filter is empyt skip");
                return;
            }
            for(OperateMarkPostFilter filterItem:filterList){
                try{
                    filterItem.postMarkAfter(userOperateMarkDTO,paramContext,result);
                }catch (Exception e){
                    logger.error("PatientUserOperateMarkServiceImpl#markAfter,error",e);
                }
            }
        }catch (Exception e){
            logger.error("PatientUserOperateMarkServiceImpl#markAfter,error",e);
        }

    }

    private void markBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {
        try{
            if(CollectionUtil.isEmpty(filterList)){
                logger.info("PatientUserOperateMarkServiceImpl#markBefore filter is empyt skip");
                return;
            }
            for(OperateMarkPostFilter filterItem:filterList){
                try{
                    filterItem.postMarkBefore(userOperateMarkDTO,paramContext);
                }catch (Exception e){
                    logger.error("PatientUserOperateMarkServiceImpl#markBefore,error",e);
                }
            }
        }catch (Exception e){
            logger.error("PatientUserOperateMarkServiceImpl#markBefore,error",e);
        }
    }


    private void readBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {
        try{
            if(CollectionUtil.isEmpty(filterList)){
                logger.info("PatientUserOperateMarkServiceImpl filter is empyt skip");
                return;
            }
            for(OperateMarkPostFilter filterItem:filterList){
                try{
                    filterItem.postReadBefore(userOperateMarkDTO,paramContext);
                }catch (Exception e){
                    logger.error("PatientUserOperateMarkServiceImpl#readBefore,error",e);
                }
            }
        }catch (Exception e){
            logger.error("PatientUserOperateMarkServiceImpl#readBefore,error",e);
        }
    }

    private void readAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext, Boolean result) {
        try{
            if(CollectionUtil.isEmpty(filterList)){
                logger.info("PatientUserOperateMarkServiceImpl filter is empyt skip");
                return;
            }
            for(OperateMarkPostFilter filterItem:filterList){
                try{
                    filterItem.postReadAfter(userOperateMarkDTO,paramContext,result);
                }catch (Exception e){
                    logger.error("PatientUserOperateMarkServiceImpl#readAfter,error",e);
                }
            }
        }catch (Exception e){
            logger.error("PatientUserOperateMarkServiceImpl#readAfter,error",e);
        }
    }
}
