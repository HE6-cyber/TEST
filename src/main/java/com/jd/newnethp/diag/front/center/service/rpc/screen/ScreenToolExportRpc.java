package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.diag.review.center.export.dto.ScreenRecordDocument;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;

import java.util.Map;

/**
 * @Classname ScreenToolExportRpc
 * @Description 检测工具rpc
 * @Date 2023/8/8 7:58 下午
 * @Created by xuheng
 */
public interface ScreenToolExportRpc {
    /**
     * 分页查询检测记录
     *
     * @param param
     * @return Pagination<ScreenRecordDTO>
     */
    Pagination<ScreenRecordDTO> pageListScreenRecord(ScreenRecordPageParam param);

    /**
     * 保存检测记录
     *
     * @param param
     * @return ScreenRecordDTO
     */
    ScreenRecordDTO saveScreenRecord(ScreenRecordParam param);

    /**
     * 删除检测记录
     *
     * @param param
     * @return true成功，false失败
     */
    boolean delScreenRecord(ScreenRecordParam param);

    /**
     * 获取检测记录信息
     *
     * @param param
     * @return
     */
    ScreenRecordDTO getScreenRecord(ScreenRecordParam param);

    /**
     * 统计检测记录总条数
     *
     * @param param
     * @return
     */
    Long countScreen(ScreenRecordPageParam param);
    /**
     * 查询历史对话记录
     *
     * @return
     */
    Pagination<HistoryMsgSummaryDocument> queryChatHistoryMsgSumByES(HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam);


    /**
     * 分页查询检测记录,查询es
     *
     * @param param
     * @return Pagination<ScreenRecordDTO>
     */
    Pagination<ScreenRecordDocument> pageListScreenRecordFromES(Map param);
}
