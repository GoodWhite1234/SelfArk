package selfark;

import java.time.*;
import java.util.*;
import java.util.function.Supplier;

/** Single in-memory repository. Each source is one independently visible message. */
public final class Ark {
    public enum Action { PROPOSE, ADOPT, DISMISS }
    public record MemoryObject(String id, String kind, Instant createdAt, long seq) {}
    public record Source(String id, String provider, String requestId, String messageId,
                         String speaker, String rawText, ZonedDateTime occurredAt,
                         Instant recordedAt, long seq) {}
    public record Tag(String id, String group, String name, String parentId) {}
    public record Version(String id, String objectId, long seq, int number, Action action,
                          String targetId, String title, List<String> aliases, String text,
                          String reason, List<String> sourceRefs, Instant effectiveAt,
                          Instant recordedAt) {
        public boolean late() { return recordedAt.isAfter(effectiveAt); }
    }
    public record ObjectTag(String id, String objectId, String tagId, boolean on,
                            Instant effectiveAt, Instant recordedAt, long seq, String sourceRef) {
        public boolean late() { return recordedAt.isAfter(effectiveAt); }
    }
    public record View(List<Version> history, List<Version> pending, Map<String,Tag> tags,
                       List<ObjectTag> events, Map<String,Source> sources) {
        public Version current() {
            return history.isEmpty() ? null : history.get(history.size()-1);
        }
    }
    private final Supplier<Instant> clock;
    private long seq;
    private final Map<String,MemoryObject> objects = new HashMap<>();
    private final Map<String,Source> sources = new HashMap<>();
    private final Map<String,Tag> tags = new HashMap<>();
    private final List<Version> versions = new ArrayList<>();
    private final List<ObjectTag> events = new ArrayList<>();

    public Ark(Supplier<Instant> clock) { this.clock = Objects.requireNonNull(clock); }
    public Ark() { this(Instant::now); }
    private static String uuid() { return UUID.randomUUID().toString(); }
    private static void require(boolean valid) {
        if (!valid) throw new IllegalArgumentException("Invalid record or reference");
    }
    public synchronized String create(String kind) {
        String id = uuid();
        objects.put(id,new MemoryObject(id,kind,clock.get(),++seq));
        return id;
    }
    public synchronized String source(String provider, String request, String message,
                                      String speaker, String raw, ZonedDateTime occurred) {
        require(raw != null && !raw.isBlank());
        String id = uuid();
        sources.put(id,new Source(id,provider,request,message,speaker,raw,occurred,clock.get(),++seq));
        return id;
    }
    // Immutable parent links to existing nodes make cycles impossible.
    public synchronized String tag(String group, String name, String parent) {
        require(parent == null || tags.containsKey(parent));
        String id = uuid();
        tags.put(id,new Tag(id,group,name,parent));
        return id;
    }
    public synchronized String version(String object, Action action, String target,
            String title, List<String> aliases, String text, String reason,
            List<String> refs, Instant effective) {
        require(objects.containsKey(object) && action != null && sources.keySet().containsAll(refs));
        require(action != Action.DISMISS || target != null);
        if (target != null) {
            Version base = versions.stream().filter(v -> v.id.equals(target) &&
                v.objectId.equals(object)).findFirst().orElseThrow(IllegalArgumentException::new);
            require(action != Action.PROPOSE && base.action != Action.DISMISS);
            require(action == Action.ADOPT || base.action == Action.PROPOSE);
            if (base.action == Action.PROPOSE)
                require(versions.stream().noneMatch(v -> target.equals(v.targetId)));
        }
        int number = action == Action.ADOPT ? 1 + (int)versions.stream()
            .filter(v -> v.objectId.equals(object) && v.action == Action.ADOPT).count() : 0;
        Instant recorded = clock.get();
        String id = uuid();
        versions.add(new Version(id,object,++seq,number,action,target,title,List.copyOf(aliases),
            text,reason,List.copyOf(refs),effective == null ? recorded : effective,recorded));
        return id;
    }
    public synchronized void change(String object, Instant effective, String source,
                                    Map<String,Boolean> changes) {
        Map<String,Boolean> batch = new TreeMap<>(Map.copyOf(changes));
        require(objects.containsKey(object) && tags.keySet().containsAll(batch.keySet()));
        require(source == null || sources.containsKey(source));
        Instant recorded = clock.get();
        List<ObjectTag> staged = new ArrayList<>();
        batch.forEach((tag,on) -> staged.add(new ObjectTag(uuid(),object,tag,on,
            effective == null ? recorded : effective,recorded,++seq,source)));
        events.addAll(staged);
    }
    private static Instant min(Instant a, Instant b) { return a.isBefore(b) ? a : b; }
    private Instant before(LocalDate next, ZoneId zone) {
        return min(next.atStartOfDay(zone).toInstant().minusNanos(1),clock.get());
    }
    public Instant end(LocalDate d, ZoneId z) { return before(d.plusDays(1),z); }
    public Instant end(YearMonth m, ZoneId z) { return before(m.plusMonths(1).atDay(1),z); }
    public Instant end(Year y, ZoneId z) { return before(y.plusYears(1).atDay(1),z); }

    private static boolean visible(Instant e, Instant r, Instant t, Instant k) {
        return !e.isAfter(t) && !r.isAfter(k);
    }
    public synchronized View read(String object, Instant fact, Instant knowledge) {
        Instant now = clock.get(), t = min(fact,now), k = min(knowledge,now);
        Map<String,Source> allowed = new HashMap<>();
        for (Source s : sources.values()) {
            Instant e = s.occurredAt == null ? s.recordedAt : s.occurredAt.toInstant();
            if (visible(e,s.recordedAt,t,k)) allowed.put(s.id,s);
        }
        List<Version> rows = versions.stream().filter(v -> v.objectId.equals(object)
            && visible(v.effectiveAt,v.recordedAt,t,k))
            .sorted(Comparator.comparing(Version::effectiveAt).thenComparing(Version::recordedAt)
                .thenComparingLong(Version::seq)).toList();
        Set<String> closed = new HashSet<>(), ids = new HashSet<>(), used = new HashSet<>();
        for (Version v : rows) {
            ids.add(v.id);
            if (v.targetId != null) closed.add(v.targetId);
        }
        List<Version> history = new ArrayList<>(), pending = new ArrayList<>();
        for (Version v : rows) {
            if (v.action == Action.DISMISS || (v.action == Action.PROPOSE && closed.contains(v.id)))
                continue;
            List<String> refs = v.sourceRefs.stream().filter(allowed::containsKey).toList();
            used.addAll(refs);
            (v.action == Action.ADOPT ? history : pending).add(new Version(v.id,object,v.seq,
                v.number,v.action,ids.contains(v.targetId) ? v.targetId : null,v.title,v.aliases,
                v.text,v.reason,refs,v.effectiveAt,v.recordedAt));
        }
        List<ObjectTag> changes = events.stream().filter(e -> e.objectId.equals(object)
            && visible(e.effectiveAt,e.recordedAt,t,k))
            .sorted(Comparator.comparing(ObjectTag::effectiveAt).thenComparing(ObjectTag::recordedAt)
                .thenComparingLong(ObjectTag::seq))
            .map(e -> new ObjectTag(e.id,object,e.tagId,e.on,e.effectiveAt,e.recordedAt,e.seq,
                allowed.containsKey(e.sourceRef) ? e.sourceRef : null)).toList();
        Map<String,Tag> active = new HashMap<>();
        for (ObjectTag e : changes) {
            if (e.on) active.put(e.tagId,tags.get(e.tagId));
            else active.remove(e.tagId);
            if (e.sourceRef != null) used.add(e.sourceRef);
        }
        allowed.keySet().retainAll(used);
        return new View(List.copyOf(history),List.copyOf(pending),Map.copyOf(active),
            changes,Map.copyOf(allowed));
    }
    public synchronized Set<String> search(String key, Instant t, Instant k) {
        Set<String> result = new HashSet<>();
        for (String id : objects.keySet()) {
            View view = read(id,t,k);
            Version v = view.current();
            if ((v != null && (v.title.contains(key) || v.text.contains(key)
                    || v.aliases.stream().anyMatch(a -> a.contains(key))))
                || view.tags.values().stream().anyMatch(tag -> tag.name.contains(key))
                || view.sources.values().stream().anyMatch(s -> s.rawText.contains(key)))
                result.add(id);
        }
        return Set.copyOf(result);
    }
    synchronized String tagName(String id) { return tags.get(id).name(); }
    synchronized Set<String> ids() { return Set.copyOf(objects.keySet()); }
    synchronized Collection<Source> originals() { return List.copyOf(sources.values()); }
    synchronized String label(String group, String name) {
        for (Tag t:tags.values()) if (t.group.equals(group) && t.name.equals(name)) return t.id;
        return tag(group,name,null);
    }
    synchronized String archive() {
        return Json.encode(Map.of("schema","selfark.archive/1","objects",objects.values(),
            "sources",sources.values(),"tags",tags.values(),"versions",versions,
            "events",events,"seq",seq,"extensions",Map.of()));
    }
    // Only for authenticated internal snapshots. External archives require M3 validation.
    static Ark reopen(String json, Supplier<Instant> clock) {
        Map<?,?> root=(Map<?,?>)Json.parse(json);
        require("selfark.archive/1".equals(root.get("schema")));
        Ark db=new Ark(clock);
        db.seq=(Long)root.get("seq");
        for (MemoryObject v:rows(root,"objects",MemoryObject.class)) db.objects.put(v.id,v);
        for (Tag v:rows(root,"tags",Tag.class)) db.tags.put(v.id,v);
        for (Source v:rows(root,"sources",Source.class)) db.sources.put(v.id,v);
        db.versions.addAll(rows(root,"versions",Version.class));
        db.events.addAll(rows(root,"events",ObjectTag.class));
        return db;
    }
    private static <T> List<T> rows(Map<?,?> root,String key,Class<T> type) {
        List<T> result=new ArrayList<>();
        for (Object item:(List<?>)root.get(key)) {
            Map<?,?> m=(Map<?,?>)item;
            if (type==MemoryObject.class) result.add(type.cast(new MemoryObject(
                (String)m.get("id"),
                (String)m.get("kind"),
                Instant.parse((String)m.get("createdAt")),
                (Long)m.get("seq"))));
            if (type==Source.class) result.add(type.cast(new Source(
                (String)m.get("id"),
                (String)m.get("provider"),
                (String)m.get("requestId"),
                (String)m.get("messageId"),
                (String)m.get("speaker"),
                (String)m.get("rawText"),
                m.get("occurredAt")==null ? null : ZonedDateTime.parse((String)m.get("occurredAt")),
                Instant.parse((String)m.get("recordedAt")),
                (Long)m.get("seq"))));
            if (type==Tag.class) result.add(type.cast(new Tag(
                (String)m.get("id"),
                (String)m.get("group"),
                (String)m.get("name"),
                (String)m.get("parentId"))));
            if (type==Version.class) result.add(type.cast(new Version(
                (String)m.get("id"),
                (String)m.get("objectId"),
                (Long)m.get("seq"),
                Math.toIntExact((Long)m.get("number")),
                Action.valueOf((String)m.get("action")),
                (String)m.get("targetId"),
                (String)m.get("title"),
                ((List<?>)m.get("aliases")).stream().map(String.class::cast).toList(),
                (String)m.get("text"),
                (String)m.get("reason"),
                ((List<?>)m.get("sourceRefs")).stream().map(String.class::cast).toList(),
                Instant.parse((String)m.get("effectiveAt")),
                Instant.parse((String)m.get("recordedAt")))));
            if (type==ObjectTag.class) result.add(type.cast(new ObjectTag(
                (String)m.get("id"),
                (String)m.get("objectId"),
                (String)m.get("tagId"),
                (Boolean)m.get("on"),
                Instant.parse((String)m.get("effectiveAt")),
                Instant.parse((String)m.get("recordedAt")),
                (Long)m.get("seq"),
                (String)m.get("sourceRef"))));
        }
        return result;
    }
}
