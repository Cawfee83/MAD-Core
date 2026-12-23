package com.cawfee83.mad_core.worker;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Prefer an interaction from the current stand before scheduling travel.
 * Keep a leading network controller first and the other candidates stable.
 * Callers supply a live, read-only physical access check and recheck on transfer. */
public final class ServiceOrder {
    private ServiceOrder(){}
    public static <T> List<T> nearbyFirst(List<T> targets,T controller,Set<T> visited,Predicate<T> accessible){
        int start=!targets.isEmpty()&&controller.equals(targets.getFirst())?1:0;
        if(targets.size()-start<2)return targets;
        for(int i=start;i<targets.size();i++){
            T target=targets.get(i);
            if(visited.contains(target)||!accessible.test(target))continue;
            if(i==start)return targets;
            var order=new ArrayList<>(targets);
            order.add(start,order.remove(i));
            return order;
        }
        return targets;
    }
}
