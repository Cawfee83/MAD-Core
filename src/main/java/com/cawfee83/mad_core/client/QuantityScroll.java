package com.cawfee83.mad_core.client;

/**
 * One explicit numeric edit per screen. Keys identify the item and field,
 * never the reusable row widget. A list gesture releases the wheel but
 * leaves the draft available for Enter or Escape.
 */
public final class QuantityScroll {
    private static final long NONE=Long.MIN_VALUE;
    private long editing=NONE;
    private boolean armed;
    private double quantityRemainder, listRemainder;

    public boolean editing(){return editing!=NONE;}
    public boolean selected(long key){return editing() && key==editing;}
    public boolean armed(long key){return armed && selected(key);}
    public long key(){return editing;}

    public void begin(long key){
        if(key==NONE)throw new IllegalArgumentException("Reserved key");
        editing=key;
        armed=true;
        quantityRemainder=listRemainder=0;
    }

    public void release(){
        armed=false;
        quantityRemainder=0;
    }

    public void end(){
        editing=NONE;
        release();
        listRemainder=0;
    }

    public boolean captures(long hovered,boolean focused){
        return focused && armed(hovered);
    }

    /** A zero result on a fractional wheel event is still consumed. */
    public int adjust(long hovered,boolean focused,int current,int max,double delta,boolean shift){
        if(!captures(hovered,focused)||!Double.isFinite(delta))return current;
        quantityRemainder=accumulate(quantityRemainder,delta);
        int steps=(int)quantityRemainder;
        quantityRemainder-=steps;
        return (int)Math.clamp((long)current+(long)steps*(shift?8:1),0L,(long)max);
    }

    public int list(int offset,int total,int visible,double delta){
        if(!Double.isFinite(delta)||delta==0)return offset;
        release();
        listRemainder=accumulate(listRemainder,delta);
        int steps=(int)listRemainder;
        listRemainder-=steps;
        return (int)Math.clamp((long)offset-steps,0L,Math.max(0L,(long)total-visible));
    }

    private static double accumulate(double remainder,double delta){
        return (delta*remainder<0?0:remainder)+Math.clamp(delta,-1000.0,1000.0);
    }
}
