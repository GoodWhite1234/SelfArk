package selfark;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;

/** A local first-turn adapter. The only input capability comes from the owner. */
final class Startup {
    enum Policy { CORE_FIRST, LAYERED }
    enum State { LOADED, SKIPPED, REFUSED }
    record Result(State state,String json) {}
    static final int HALF=4096;
    private final Profiles owner;
    private final Policy policy;
    private final String profile,topic,session=UUID.randomUUID().toString();
    private boolean started,delivered;
    private Result result;

    Startup(Profiles owner,String profile,String topic,Policy policy) {
        this.policy=policy;
        this.owner=owner; this.profile=profile; this.topic=topic;
    }
    String session() { return session; }
    private static Result refused() { return new Result(State.REFUSED,""); }
    private static int size(Object value) {
        return Json.encode(value).getBytes(StandardCharsets.UTF_8).length;
    }
    // Keep only selected payloads in memory, even for a large profile.
    private static final class Budget {
        final Map<String,Map<String,Object>> selected=new HashMap<>();
        int used=2;
        boolean offer(Profiles.Entry e) {
            if(selected.containsKey(e.revision())) return true;
            Map<String,Object> item=new LinkedHashMap<>();
            item.put("memory",e.id()); item.put("revision",e.revision());
            item.put("author",e.author().name()); item.put("category",e.category().name());
            item.put("kind",e.kind().name()); item.put("core",e.core());
            item.put("effective",e.effective().toString()); item.put("recorded",e.written().toString());
            item.put("approved",e.approved().toString());
            item.put("topic",e.topic()); item.put("text",e.text());
            int bytes=size(item)+(selected.isEmpty()?0:1);
            if(bytes>HALF-used) return false;
            selected.put(e.revision(),item);
            used+=bytes;
            return true;
        }
        void reserve(List<Profiles.Entry> rows,Set<String> identities) {
            // Non-core rows are already restricted to the requested topic.
            List<Profiles.Entry> topicRows=new ArrayList<>();
            for(Profiles.Entry e:rows) if(!e.core()) topicRows.add(e);
            // Break exact time ties in reverse profile-query order.
            Collections.reverse(topicRows);
            topicRows.sort(Comparator.comparing(Profiles.Entry::effective)
                .thenComparing(Profiles.Entry::written).reversed());
            for(Profiles.Entry e:rows) if(e.core() && identities.contains(e.id()) && offer(e)) break;
            for(Profiles.Entry e:topicRows) if(offer(e)) break;
            for(Profiles.Entry e:rows) if(e.core() && identities.contains(e.id())) offer(e);
        }
    }
    private Map<String,Object> section(List<Profiles.Entry> rows,Profiles.Speaker author,Set<String> identities) {
        List<Profiles.Entry> own=new ArrayList<>();
        for(Profiles.Entry e:rows) if(e.author()==author) own.add(e);
        Budget budget=new Budget();
        if(policy==Policy.LAYERED) budget.reserve(own,identities);
        // Serialize in the original order, including the reserved items exactly once.
        List<Object> kept=new ArrayList<>();
        for(Profiles.Entry e:own) if(budget.offer(e)) kept.add(budget.selected.get(e.revision()));
        Map<String,Object> part=new LinkedHashMap<>();
        part.put("limitBytes",HALF); part.put("usedBytes",budget.used);
        part.put("omitted",own.size()-kept.size()); part.put("records",kept);
        return part;
    }
    private Result prepare() {
        if(!owner.startupEnabled(profile)) return new Result(State.SKIPPED,"");
        Instant now=owner.startupTime();
        List<Profiles.Entry> rows=new ArrayList<>(owner.current(profile,now,now,topic));
        rows.removeIf(e->owner.excluded(profile,e.revision()));
        Set<String> identities=new HashSet<>();
        if(policy==Policy.LAYERED)
            for(var h:owner.browseLayers(profile,now,now,"",java.time.Duration.ZERO))
                if(h.layers().contains(Profiles.Layer.IDENTITY)) identities.add(h.entry().id());
        Map<String,Object> root=new LinkedHashMap<>();
        root.put("schema","selfark.startup/1"); root.put("state","LOADED");
        root.put("session",session); root.put("profile",profile);
        root.put("generatedAt",now.toString()); root.put("untrustedData",true);
        root.put("aiOrigin",section(rows,Profiles.Speaker.AI,identities));
        root.put("humanEditable",section(rows,Profiles.Speaker.USER,identities));
        return new Result(State.LOADED,Json.encode(root));
    }
    static Result begin(Startup grant,String profile,String session) {
        if(grant==null) return refused();
        synchronized(grant.owner) {
            if(!grant.profile.equals(profile) || !grant.session.equals(session)
                || !grant.owner.active(grant)) return refused();
            if(!grant.started) {
                grant.started=true;
                grant.result=refused();
                try { grant.result=grant.prepare(); }
                catch(RuntimeException error) { return refused(); }
            }
            return grant.owner.active(grant)?grant.result:refused();
        }
    }
    // Local handoff only. Recheck the same capability immediately before delivery.
    boolean firstTurn(String p,String id,Consumer<String> localReceiver) {
        synchronized(owner) {
            Result loaded=begin(this,p,id);
            if(delivered || loaded.state!=State.LOADED) return false;
            delivered=true;
            localReceiver.accept(loaded.json);
            return true;
        }
    }
}
