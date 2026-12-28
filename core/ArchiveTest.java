package selfark;

import java.util.*;
import java.time.*;
import static selfark.ArkTest.check;
import static selfark.Ark.*;

public class ArchiveTest {
    static int refusals;
    private static void refuse(Ark db,Runnable r) {
        String before=db.backup();
        try { r.run(); throw new AssertionError("accepted corrupt or forbidden operation"); }
        catch(RuntimeException expected) {
            check(db.backup().equals(before),"partial change");
            refusals++;
        }
    }
    private static void replay(Sample demo,Ark copy) {
        Instant march=copy.end(YearMonth.of(2026,3),Sample.Z);
        Instant april=copy.end(YearMonth.of(2026,4),Sample.Z);
        Instant[] points={march,Sample.time("04-10T10:00"),Sample.time("04-12T08:59"),
            Sample.time("04-12T09:00"),april,april,Sample.time("05-06T11:00"),Sample.time("05-20T08:00")};
        for(int i=0;i<8;i++) {
            Instant t=points[i], k=(i==2||i==3||i==5)?demo.now:t;
            Ark.View v=copy.read(demo.id,t,k);
            check(v.equals(demo.db.read(demo.id,t,k)) && v.current().number()==(i==0?1:2)
                && v.tags().containsKey(i==3||i==5||i==6 ? demo.trial : demo.prep)
                && v.pending().size()==(i<4?0:1),"restored T0"+(i+1));
        }
    }
    public static void main(String[] args) {
        Sample demo=new Sample();
        String json=demo.db.archive();
        String duplicate=json.replace("\"objects\":[","\"objects\":["+
            Json.encode(((List<?>)((Map<?,?>)Json.parse(json)).get("objects")).get(0))+",");
        try {
            Ark.reopen(duplicate,()->demo.now);
            throw new AssertionError("duplicate object accepted");
        } catch(IllegalArgumentException expected) { /* invalid snapshot */ }
        Ark db=new Ark(()->demo.now);
        String source=demo.db.originals().iterator().next().id();
        String missing=UUID.randomUUID().toString();
        String checked=demo.db.backup();
        for(String broken:List.of(duplicate,json.substring(0,json.length()-1),
                json.replace("archive/1","archive/2"),json.replace("\"seq\":1}","\"seq\":0}"),
                json.replace("\"id\":\""+source+"\"","\"id\":\""+missing+"\""),
                json.replace("\"number\":2","\"number\":9"),
                json.replace("\"action\":\"ADOPT\"","\"action\":\"DELETE\""),
                json.replace("\"parentId\":null","\"parentId\":\""+demo.sky+"\""),
                json.replace("\"tagId\":\""+demo.sky+"\"","\"tagId\":\""+missing+"\""),
                json.replace("\"targetId\":null","\"targetId\":\""+missing+"\""),
                json.replace("\"recordedAt\"","\"unexpected\""),json.replace("2026-","bad-"),
                json.replace("\"extensions\":{}","\"extensions\":null"),
                json.replace("\"kind\":","\"kind\":null,\"kind\":"),checked.replace("Star chart class","Edit"),
                checked.replace("\"schema\"","\"other\""))) {
            check(!broken.equals(json) && !broken.equals(checked),"invalid test mutation");
            refuse(db,()->db.restore(broken,true));
        }
        refuse(db,()->db.restore(json,false));
        db.restore(checked,false);
        replay(demo,db);
        refuse(db,()->db.restore(checked,false));
        check(db.originals().equals(demo.db.originals()) ||
            new HashSet<>(db.originals()).equals(new HashSet<>(demo.db.originals())),"originals");
        String ext="{\"future\":[null,false,3.20e-3,-42,9999999999999999999999,{\"nested\":\"🪐\"}]}";
        String with=json.replace("\"extensions\":{}","\"extensions\":"+ext);
        Ark legacy=new Ark(()->demo.now);
        legacy.restore(with,true);
        Ark migrated=new Ark(()->demo.now);
        migrated.restore(legacy.backup(),false);
        check(Json.encode(((Map<?,?>)Json.parse(migrated.archive())).get("extensions")).equals(
            Json.encode(Json.parse(ext))),"unknown extension");
        replay(demo,migrated);
        refuse(migrated,()->migrated.delete(demo.id,false));
        migrated.delete(demo.id,true);
        check(migrated.empty(),"extension consent");
        MemoryTools api=new MemoryTools(db,Set.of(demo.id),(op,id)->true);
        var at=new MemoryTools.At(demo.now,demo.now);
        check(api.read_memory(demo.id,at).isPresent(),"before delete");
        db.delete(demo.id,false);
        check(db.empty() && !db.backup().contains("Big Dipper") && !db.backup().contains(demo.id)
            && db.search("star chart",demo.now,demo.now).isEmpty()
            && db.read(demo.id,Sample.time("03-03T00:00"),demo.now).history().isEmpty(),"erasure");
        db.restore(checked,false);
        refuse(db,()->api.read_memory(demo.id,at));
        refuse(db,()->api.update_memory(demo.id,"old","old"));
        check(api.search_memory("star chart",at).isEmpty(),"expired session");
        String second=db.create("Knowledge");
        String shared=db.read(demo.id,demo.now,demo.now).current().sourceRefs().get(0);
        db.version(second,Action.ADOPT,null,"Shared",List.of(),"Keep","",List.of(shared),null);
        db.change(second,null,shared,Map.of(demo.sky,true));
        db.delete(demo.id,false);
        Ark survivor=new Ark(()->demo.now);
        survivor.restore(db.backup(),false);
        check(survivor.originals().size()==1 && survivor.read(second,demo.now,demo.now).sources().containsKey(shared)
            && survivor.read(second,demo.now,demo.now).tags().containsKey(demo.sky)
            && !survivor.backup().contains("Polaris") && !survivor.backup().contains(demo.id),"shared");
        survivor.delete(second,false);
        check(survivor.empty(),"last reference");
        migrated.restore(with,true);
        migrated.clearAll();
        check(migrated.empty() && !migrated.backup().contains("future"),"clear all");
        String title="Keep🪐";
        String obj=migrated.create("Knowledge");
        String ref=migrated.source(null,null,null,null,"Private source",null);
        String version=migrated.version(obj,Action.ADOPT,null,title,List.of(),"Selected","",List.of(ref),null);
        String md=Flow.preview(migrated,obj,demo.now,demo.now,version,Set.of(),300);
        check(md.startsWith("# "+title) && md.contains("Selected") && !md.contains("Private source"),"markdown");
        migrated.delete(obj,false);
        refuse(migrated,()->Flow.preview(migrated,obj,demo.now,demo.now,version,Set.of(),300));
        System.out.println("PASS Clear, extensions, Markdown selection and blocked preview after deletion");
        System.out.println("PASS A06 M2/M3 JSON restore, T01–T08, originals, IDs, events, unknown extensions, deletion, shared sources and expired MCP grants");
        System.out.println("PASS "+refusals+" refusals left the library unchanged");
    }
}
