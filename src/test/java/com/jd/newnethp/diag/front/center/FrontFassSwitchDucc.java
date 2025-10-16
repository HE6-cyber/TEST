package com.jd.newnethp.diag.front.center;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

public class FrontFassSwitchDucc extends SingletonScript {
    @Autowired
    private ConfiguratorManager configuratorManager;

    @Override
    public Object run(Binding binding) {
        List<Property> properties = configuratorManager.getConfiguration(DuccResource.CORE_SYSTEM.resource).getProperties();
        Map<String,Object> map = Maps.newHashMap();
        for(Property p : properties){
            String key = p.getKey();
            key = StringUtil.lowerCase(key);
            if(key.contains("switch")){
                map.put(p.getKey(), p.getValue());
            }
        }
        return map;
    }
}
