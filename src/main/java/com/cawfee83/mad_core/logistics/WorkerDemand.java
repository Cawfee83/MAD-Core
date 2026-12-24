package com.cawfee83.mad_core.logistics;

/** Shared arithmetic for worker requests. Quantities are live deficits before inbox credit. */
public final class WorkerDemand {
    private WorkerDemand(){}

    public static int missing(int target,int keep,long available){
        if(target<=0)return 0;
        return (int)Math.clamp((long)target+Math.max(0,keep)-Math.max(0L,available),0L,Integer.MAX_VALUE);
    }

    /** Only the named automated paper can be revised. Child rows inherit root ownership. */
    public static boolean owns(String root,String key,boolean drafting){
        return !drafting&&root!=null&&!root.isBlank()&&root.equals(key);
    }

    public static int units(int left,int value,int keep){
        return left<=0?0:(int)Math.min(Integer.MAX_VALUE,(long)keep+Math.ceilDiv(left,value));
    }

    public static int credit(int left,int count,int value,int keep){
        return (int)Math.min(left,(long)Math.max(0,count-keep)*value);
    }

    /** A passive review can only shrink a line. Additions require a worker visit. */
    public static int remaining(int open,int live,boolean posting){
        return Math.max(0,posting?live:Math.min(open,live));
    }

    /** A new budget is used per paper so shared alternatives cannot spend an inbox stack twice. */
    public static final class Inbox {
        private final int[] used;
        public Inbox(int slots){used=new int[slots];}
        public int take(int slot,int count,int needed){
            int n=Math.clamp(count-used[slot],0,Math.max(0,needed));
            used[slot]+=n;
            return n;
        }
    }
}
