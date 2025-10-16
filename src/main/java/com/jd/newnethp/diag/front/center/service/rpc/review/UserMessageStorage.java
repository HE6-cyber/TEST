package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;

import java.util.List;

/**
 * 用户暂存消息RPC
 *
 * @author zhangshaodi
 * @date 2021-06-07 22:47
 */
public interface UserMessageStorage {

    /**
     *保存用户暂存消息
     * @param userMessageStorageDTO
     * @return
     */
    Boolean addUserMessage(UserMessageStorageDTO userMessageStorageDTO);


    /**
     *查询用户暂存消息
     * @param userMessageStorageDTO
     * @return
     */
    List<UserMessageStorageDTO> getListUserMessage(UserMessageStorageDTO userMessageStorageDTO);
    /**
     *更新用户暂存消息
     * @param userMessageStorageDTO
     * @return
     */
    Boolean updateUserMessage(UserMessageStorageDTO userMessageStorageDTO);

}
