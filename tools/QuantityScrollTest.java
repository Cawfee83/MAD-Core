import com.cawfee83.mad_core.client.QuantityScroll;

// Run with assertions enabled. Requires only a Java 21 JDK.
class QuantityScrollTest {
    public static void main(String[] args){
        QuantityScroll s=new QuantityScroll();
        assert s.adjust(7,true,120,500,1,false)==120;
        s.begin(7);
        assert !s.captures(8,true) && !s.captures(7,false);
        assert s.adjust(7,true,120,500,1,false)==121;
        assert s.adjust(7,true,120,500,-1,true)==115;
        assert s.adjust(7,true,1,500,-1,true)==0;
        assert s.adjust(7,true,499,500,1,true)==500;
        assert s.adjust(7,true,5,500,.5,false)==5;
        assert s.adjust(7,true,5,500,.5,false)==6;
        assert s.list(0,30,5,-1)==1;
        assert s.selected(7) && !s.captures(7,true);
        assert s.adjust(7,true,12,500,1,false)==12;
        assert s.list(1,30,5,-100)==25;
        assert s.list(25,30,5,100)==0;
        s.begin(8);
        assert s.list(0,5,5,-1)==0 && !s.captures(8,true);
        s.end();
        assert !s.editing();
        System.out.println("PASS quantity and list wheel routing");
    }
}
