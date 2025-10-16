package com.jd.newnethp.diag.front.center.service.commoncomponent.template;

import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentBusinessModule;
import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentTemplateExecuteParam;


/**
 * 模板-分片执行
 * @author zhangkai317
 * @param <T>
 */
public interface CommonComponentAsyncExecuteTemplate<T extends ComponentBaseContext> extends CommonComponentBusinessModule {

    void executeByConfig(ComponentTemplateExecuteParam<T> param);
}
