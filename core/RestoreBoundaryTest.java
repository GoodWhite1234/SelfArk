package selfark;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import static selfark.ArkTest.check;

public class RestoreBoundaryTest {
    private static void rejects(Runnable action) {
        try { action.run(); }
        catch (RuntimeException expected) { return; }
        throw new AssertionError("Invalid operation accepted");
    }
    public static void main(String[] args) {
        Sample sample=new Sample();
        Ark destination=new Ark(()->sample.now);
        String blank=destination.backup();
        String json=sample.db.backup();
        var plan=Ark.inspectBackup(json);
        check(!plan.legacy() && plan.objectCount()==1 && plan.sourceCount()==4,"preview counts");
        check(blank.equals(destination.backup()),"preview must not mutate");
        rejects(()->Ark.inspectBackup(json.replace("Planning","Changed")));
        rejects(()->Ark.inspectBackup("{"));
        var legacy=Ark.inspectBackup(sample.db.archive());
        check(legacy.legacy(),"missing checksum must be disclosed");
        rejects(()->destination.applyBackup(legacy,false));
        check(blank.equals(destination.backup()),"no implicit legacy grant");
        String other=destination.create("Knowledge");
        String changed=destination.backup();
        rejects(()->destination.applyBackup(plan,false));
        check(changed.equals(destination.backup()) && destination.contains(other),"recheck destination");
        destination.clearAll();
        MemoryTools old=new MemoryTools(destination,Set.of(sample.id),(op,id)->true);
        destination.applyBackup(plan,false);
        rejects(()->old.read_memory(sample.id,new MemoryTools.At(sample.now,sample.now)));
        check(destination.read(sample.id,sample.now,sample.now).equals(
            sample.db.read(sample.id,sample.now,sample.now)),"preserve original data");
        String durable=destination.checkedSnapshot();
        Ark work=Ark.reopen(durable,()->sample.now);
        work.change(sample.id,Instant.MAX,null,Map.of(sample.sky,false));
        rejects(work::checkedSnapshot);
        check(Ark.reopen(durable,()->sample.now).read(sample.id,sample.now,sample.now)
            .equals(destination.read(sample.id,sample.now,sample.now)),"last good snapshot");
        System.out.println("PASS restore preview, legacy consent, destination race, stale grants and snapshot preflight");
    }
}
