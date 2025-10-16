package com.jd.newnethp.diag.front.center.service.generic;

import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 泛化服务
 * @author zhangkai317
 * @data 2021-01-27
 */
@Service
public interface GenericService{
    String INTERFACE_KEY = "interfaceList";

    /**
     * 泛化调用
     * @param genericDTO
     * @return
     */
    Map<String,Object> getGenericResult(GenericDTO genericDTO);
}
