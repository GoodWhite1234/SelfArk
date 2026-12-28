package selfark;

import java.time.*;
import java.util.*;
import static selfark.ArkTest.*;
import static selfark.MemoryTools.*;

public class MemoryToolsTest {
    static void denied(Runnable operation) {
        try { operation.run(); throw new AssertionError("permission bypass"); }
        catch (SecurityException expected) { /* expected */ }
    }
    public static void main(String[] args) {
        fixture();
        String other = db.create("Knowledge");
        db.version(other,Ark.Action.ADOPT,null,TITLE,List.of(),"Another memory","",List.of(),null);
        Set<Tool> grants = EnumSet.allOf(Tool.class);
        Set<String> scope = new HashSet<>(Set.of(id));
        MemoryTools api = new MemoryTools(db,scope,(op,key) -> grants.contains(op));
        scope.add(other);
        Instant end = db.end(YearMonth.of(2026,4),Z);
        At then = new At(end,end), review = new At(end,now), current = new At(now,now);
        Instant m = db.end(YearMonth.of(2026,3),Z);
        At march = new At(m,m);
        check(api.search_memory(TITLE,current).equals(List.of(id)),"scope");
        check(api.search_memory("check the star chart",march).isEmpty() && api.search_memory("Polaris",current).isEmpty()
            && api.search_memory("students",current).isEmpty(),"no hidden search");
        check(api.read_memory(id,march).orElseThrow().text().equals("Explain the star chart first, then find the Big Dipper")
            && api.recall_at_time(id,review).orElseThrow().text().equals("Find the Big Dipper first, then check the star chart")
            && api.get_history(id,march).size()==1 && api.get_history(id,then).size()==2,"T/K");
        check(api.list_tags(id,then).stream().anyMatch(t -> t.id().equals(prep))
            && api.list_tags(id,review).stream().anyMatch(t -> t.id().equals(trial)),"late");
        denied(() -> api.read_memory(other,current));
        denied(() -> api.save_memory(other,TITLE,"Outside scope"));
        Ark.View before = db.read(id,now,now);
        String a = api.save_memory(id,TITLE,"Suggestion one");
        String b = api.update_memory(id,TITLE,"Suggestion two");
        Ark.View after = db.read(id,now,now);
        check(after.history().equals(before.history()) && after.sources().equals(before.sources())
            && after.pending().stream().map(Ark.Version::id).toList().equals(List.of(pending,a,b)),"append");
        grants.remove(Tool.get_history);
        denied(() -> api.get_history(id,then));
        check(api.read_memory(id,then).isPresent(),"separate grants");
        grants.clear();
        denied(() -> api.read_memory(id,march));
        denied(() -> api.recall_at_time(id,review));
        denied(() -> api.list_tags(id,then));
        denied(() -> api.update_memory(id,TITLE,"Denied"));
        denied(() -> api.save_memory(id,TITLE,"Denied"));
        check(api.search_memory(TITLE,current).isEmpty() && db.read(id,now,now).equals(after),"revoked");
        System.out.println("PASS Seven local operations, T/K, fixed scope, revocation, per-tool grants, append-only suggestions and intact sources and history");
    }
}
