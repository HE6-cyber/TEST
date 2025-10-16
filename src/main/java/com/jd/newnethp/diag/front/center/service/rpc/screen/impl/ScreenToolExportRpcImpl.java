package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.diag.review.center.export.dto.ScreenRecordDocument;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.diag.review.center.export.service.screen.ScreenToolExport;
import com.jd.newnethp.diag.review.center.export.service.screen.ScreenToolOperationExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @Classname ScreenToolExportRpcImpl
 * @Description 检测工具rpc实现
 * @Date 2023/8/8 8:02 下午
 * @Created by xuheng
 */
@Service
public class ScreenToolExportRpcImpl implements ScreenToolExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ScreenToolExport screenToolExport;

    @Autowired
    private ScreenToolOperationExport screenToolOperationExport;

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.pageListScreenRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ScreenRecordDTO> pageListScreenRecord(ScreenRecordPageParam param) {
        logger.info("ScreenToolExportRpcImpl#pageListScreenRecord -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getUserPin()) || CollectionUtil.isEmpty(param.getScreenItemIds())) {
            return null;
        }
        Result<Pagination<ScreenRecordDTO>> result = screenToolExport.pageListScreenRecord(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.pageListScreenRecord"), param);
        logger.info("ScreenToolExportRpcImpl#pageListScreenRecord -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.saveScreenRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ScreenRecordDTO saveScreenRecord(ScreenRecordParam param) {
        logger.info("ScreenToolExportRpcImpl#saveScreenRecord -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getUserPin()) || param.getScreenItemId() == null) {
            return null;
        }
        Result<ScreenRecordDTO> result = screenToolExport.saveScreenRecord(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.saveScreenRecord"), param);
        logger.info("ScreenToolExportRpcImpl#saveScreenRecord -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.delScreenRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean delScreenRecord(ScreenRecordParam param) {
        logger.info("ScreenToolExportRpcImpl#delScreenRecord -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getUserPin()) || param.getScreenRecordId() == null) {
            return false;
        }
        Result<Boolean> result = screenToolExport.delScreenRecord(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.delScreenRecord"), param);
        logger.info("ScreenToolExportRpcImpl#delScreenRecord -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.getScreenRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ScreenRecordDTO getScreenRecord(ScreenRecordParam param) {
        logger.info("ScreenToolExportRpcImpl#getScreenRecord -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getUserPin()) || param.getScreenRecordId() == null) {
            return null;
        }
        Result<ScreenRecordDTO> result = screenToolExport.getScreenRecord(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.getScreenRecord"), param);
        logger.info("ScreenToolExportRpcImpl#getScreenRecord -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.countScreen", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long countScreen(ScreenRecordPageParam param) {
        logger.info("ScreenToolExportRpcImpl#countScreen -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getUserPin()) || CollectionUtil.isEmpty(param.getScreenItemIds())) {
            return NumberUtil.LONG_ZERO;
        }
        Result<Long> result = screenToolExport.countScreen(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.countScreen"), param);
        logger.info("ScreenToolExportRpcImpl#countScreen -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return NumberUtil.LONG_ZERO;
    }

    @Override
    public Pagination<HistoryMsgSummaryDocument> queryChatHistoryMsgSumByES(HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam) {
        logger.info("ScreenToolExportRpcImpl#queryChatHistoryMsgSumByES -> param={}", JsonUtil.toJSONString(historyMsgSummaryQueryParam));
        if (historyMsgSummaryQueryParam == null || StringUtil.isEmpty(historyMsgSummaryQueryParam.getUserPin()) || Objects.isNull(historyMsgSummaryQueryParam.getScreenItemId())) {
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.queryChatHistoryMsgSumByES");
        try {
            Result<Pagination<HistoryMsgSummaryDocument>> result = screenToolExport.queryHistoryMsgSumByES(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ScreenToolExportRpcImpl.queryChatHistoryMsgSumByES"), historyMsgSummaryQueryParam);
            logger.info("ScreenToolExportRpcImpl#queryChatHistoryMsgSumByES -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable ex) {
            logger.error("ScreenToolExportRpcImpl#queryChatHistoryMsgSumByES ex", ex);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().error(callerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.ScreenToolExportRpcImpl.pageListScreenRecordFromES", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ScreenRecordDocument> pageListScreenRecordFromES(Map param) {
        logger.info("ScreenToolExportRpcImpl#pageListScreenRecordFromES -> param={}", JsonUtil.toJSONString(param));
        Result<Pagination<ScreenRecordDocument>> result = screenToolOperationExport.screenRecordListFromES(param);
        logger.info("ScreenToolExportRpcImpl#pageListScreenRecordFromES -> result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }
}
