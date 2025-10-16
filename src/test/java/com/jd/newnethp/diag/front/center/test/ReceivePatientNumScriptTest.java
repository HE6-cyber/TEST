package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.service.script.feedbackinfo.ReceivePatientNumScript;
import org.junit.Test;
import org.mockito.InjectMocks;

import groovy.lang.Binding;

import java.math.BigDecimal;

/**
 * @author lijingyi30
 * @date 2023-08-16 10:55
 */
public class ReceivePatientNumScriptTest {

    @Test
    public void test0(){
        Binding binding = new Binding();
        binding.setVariable("receivePatientNum",0.0D);
        System.out.println(run(binding));
    }
    @Test
    public void testNormal(){
        Binding binding = new Binding();
        binding.setVariable("receivePatientNum",11L);
        System.out.println(run(binding));
    }
    @Test
    public void testNull(){
        Binding binding = new Binding();
        System.out.println(run(binding));
    }
    @Test
    public void testWan(){
        Binding binding = new Binding();
        binding.setVariable("receivePatientNum",10000L);
        System.out.println(run(binding));
    }
    @Test
    public void testShiWan(){
        Binding binding = new Binding();
        binding.setVariable("receivePatientNum",100000L);
        System.out.println(run(binding));
    }

    public Object run(Binding binding) {
        if (!binding.hasVariable("receivePatientNum")) {
            return "-";
        }
        Double receivePatientNum = (Double) binding.getVariable("receivePatientNum");
        BigDecimal rpNum = BigDecimal.valueOf(receivePatientNum);
        if (rpNum.compareTo(BigDecimal.valueOf(0)) <= 0){
            return "-";
        }
        if (rpNum.compareTo(BigDecimal.valueOf(10000)) > 0 && rpNum.compareTo(BigDecimal.valueOf(100000)) < 0) {
            BigDecimal roundNum = rpNum.divide(BigDecimal.valueOf(10000), 1, BigDecimal.ROUND_HALF_UP);
            return roundNum + "万";
        } else if(rpNum.compareTo(BigDecimal.valueOf(100000)) >= 0) {
            return "10w+";
        } else {
            return receivePatientNum.toString();
        }
    }
}
