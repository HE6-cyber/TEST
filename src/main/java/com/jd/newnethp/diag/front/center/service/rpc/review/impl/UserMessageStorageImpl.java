package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserMessageStorage;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import com.jd.newnethp.diag.review.center.export.service.UserMessageStorageExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 复诊用户暂存rpc
 *
 * @author zhangshaodi
 * @date 2021-06-07 22:51
 */
@Service
public class UserMessageStorageImpl implements UserMessageStorage {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserMessageStorageExport userMessageStorageExport;
    @Override
    @JProfiler(jKey = "rpc.review.UserMessageStorageImpl.addUserMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addUserMessage(UserMessageStorageDTO userMessageStorageDTO) {

        logger.info("UserMessageStorageImpl#addUserMessage -> userMessageStorageDTO={}", JsonUtil.toJSONString(userMessageStorageDTO));
        Result<Boolean> booleanResult = userMessageStorageExport.addUserMessage(RxClientUtil.getRxClientDTO(null), userMessageStorageDTO);
        logger.info("UserMessageStorageImpl#addUserMessage -> booleanResult={}", JsonUtil.toJSONString(booleanResult));
        if(booleanResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(booleanResult.getCode()) && booleanResult.getData()!=null){
            return booleanResult.getData();
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.review.UserMessageStorageImpl.getListUserMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserMessageStorageDTO> getListUserMessage(UserMessageStorageDTO userMessageStorageDTO) {
        logger.info("UserMessageStorageImpl#getListUserMessage -> userMessageStorageDTO={}", JsonUtil.toJSONString(userMessageStorageDTO));
        Result<List<UserMessageStorageDTO>> listUserMessage = userMessageStorageExport.getListUserMessage(RxClientUtil.getRxClientDTO(null), userMessageStorageDTO);
        logger.info("UserMessageStorageImpl#getListUserMessage -> listUserMessage={}", JsonUtil.toJSONString(listUserMessage));
        if(listUserMessage !=null && BusinessErrorCode.SUCCESS.getCode().equals(listUserMessage.getCode()) && listUserMessage.getData()!=null){
            return listUserMessage.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.UserMessageStorageImpl.updateUserMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateUserMessage(UserMessageStorageDTO userMessageStorageDTO) {

        logger.info("UserMessageStorageImpl#updateUserMessage -> userMessageStorageDTO={}", JsonUtil.toJSONString(userMessageStorageDTO));
        Result<Boolean> booleanResult = userMessageStorageExport.updateUserMessage(RxClientUtil.getRxClientDTO(null), userMessageStorageDTO);
        logger.info("UserMessageStorageImpl#updateUserMessage -> booleanResult={}", JsonUtil.toJSONString(booleanResult));
        if(booleanResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(booleanResult.getCode()) && booleanResult.getData()!=null){
            return booleanResult.getData();
        }
        return false;
    }
}
