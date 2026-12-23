package com.cawfee83.mad_core.worker;

import java.util.List;
import java.util.Set;

/** Run with assertions enabled. No world or registry bootstrap required. */
public final class WorkerPolicyCheck {
    public static void main(String[] args){
        for(int limit:new int[]{2,3,4}){
            var queue=new WorkerBudget.Bucket();
            int[] turns=new int[120];
            for(int tick=0;tick<240;tick++){
                queue.begin(tick);
                int grants=0;
                for(int id=0;id<turns.length;id++){
                    if(queue.admit(id,tick,limit)){turns[id]++;grants++;}
                }
                assert grants==limit;
            }
            for(int count:turns)assert count==2*limit;
            queue.begin(245);
            assert queue.admit(999,245,limit);
        }
        var units=List.of("network","far","near","last");
        var priority=ServiceOrder.nearbyFirst(units,"network",Set.of(),"near"::equals);
        assert priority.equals(List.of("network","near","far","last"));
        assert ServiceOrder.nearbyFirst(units,"network",Set.of("near"),"near"::equals)==units;
        assert ServiceOrder.nearbyFirst(units,"network",Set.of(),u->false)==units;
        assert ServiceOrder.nearbyFirst(List.of(1,2),0,Set.of(),i->i==2).equals(List.of(2,1));
    }
}
