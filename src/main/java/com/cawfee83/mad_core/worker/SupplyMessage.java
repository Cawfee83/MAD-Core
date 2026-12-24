package com.cawfee83.mad_core.worker;

import java.util.ArrayList;
import java.util.List;

/** Player-facing deficits for one concrete recipe. Callers exclude protected stock.
 * Never use these display values to authorize work or change orders. */
public final class SupplyMessage {
    private final List<String> missing=new ArrayList<>();
    public static String quantity(long count,String name){return count+" × "+name;}
    public void need(String name,long required,long available){
        long gap=required-Math.max(0,available);
        if(gap>0)missing.add(quantity(gap,name));
    }
    public void alternative(String first,String second){missing.add("("+first+" or "+second+")");}
    public boolean complete(){return missing.isEmpty();}
    public String list(){return String.join(", ",missing);}
    public String explain(String product){return complete()?"":product+" needs "+list();}
    /** Four sticks per same-species pair. A spare can finish one remaining pair. */
    public void sticks(long needed,long ready,long pairs,String spare){
        long gap=needed-Math.max(0,ready);
        if(gap<=0||pairs>=Math.ceilDiv(gap,4L))return;
        gap-=4*pairs;
        long planks=2*Math.ceilDiv(gap,4L);
        String wood=spare==null?quantity(planks,"planks in matching pairs"):
            quantity(1,spare)+(planks==2?"":" + "+quantity(planks-2,"planks in matching pairs"));
        alternative(quantity(gap,"Stick"),wood);
    }
}
