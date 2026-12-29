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

    public Ark(Supplier<Instant> clock) { this.clock = Objects.requireNonNull(clock); profiles=new Profiles(clock); }
    public Ark() { this(Instant::now); }
    private static String uuid() { return UUID.randomUUID().toString(); }
    private static void require(boolean valid) {
        if (!valid) throw new IllegalArgumentException("Invalid record or reference");
    }
    public synchronized String create(String kind) {
        require(present(kind));
        String id = uuid();
        objects.put(id,new MemoryObject(id,kind,clock.get(),++seq));
        return id;
    }
    public synchronized String source(String provider, String request, String message,
                                      String speaker, String raw, ZonedDateTime occurred) {
        require(present(raw));
        if(request!=null) {
            require(present(provider) && present(request) && present(message));
            require(sources.values().stream().noneMatch(s->request.equals(s.requestId) &&
                provider.equals(s.provider) && message.equals(s.messageId)));
        }
        String id = uuid();
        sources.put(id,new Source(id,provider,request,message,speaker,raw,occurred,clock.get(),++seq));
        return id;
    }
    // Immutable parent links to existing nodes make cycles impossible.
    public synchronized String tag(String group, String name, String parent) {
        require(present(group) && present(name));
        require(parent == null || tags.containsKey(parent));
        String id = uuid();
        tags.put(id,new Tag(id,group,name,parent));
        return id;
    }
    public synchronized String version(String object, Action action, String target,
            String title, List<String> aliases, String text, String reason,
            List<String> refs, Instant effective) {
        require(objects.containsKey(object) && action != null && sources.keySet().containsAll(refs));
        require(present(title) && text!=null && (action==Action.DISMISS || present(text)));
        require(aliases.stream().allMatch(Ark::present) && new HashSet<>(refs).size()==refs.size());
        if(reason==null) reason="";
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
                .thenComparingLong(Version::seq)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
        Set<String> closed = new HashSet<>(), ids = new HashSet<>(), used = new HashSet<>();
        for (Version v : rows) {
            ids.add(v.id);
            if (v.targetId != null) closed.add(v.targetId);
        }
        List<Version> history = new ArrayList<>(), pending = new ArrayList<>();
        for (Version v : rows) {
            if (v.action == Action.DISMISS || (v.action == Action.PROPOSE && closed.contains(v.id)))
                continue;
            List<String> refs = v.sourceRefs.stream().filter(allowed::containsKey).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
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
                allowed.containsKey(e.sourceRef) ? e.sourceRef : null)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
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
            if ((v != null && (Flow.matches(v.title,key) || Flow.matches(v.text,key)
                    || v.aliases.stream().anyMatch(a -> Flow.matches(a,key))))
                || view.tags.values().stream().anyMatch(tag -> Flow.matches(tag.name,key))
                || view.sources.values().stream().anyMatch(s -> Flow.matches(s.rawText,key)))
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
    private Map<?,?> extensions=Map.of();
    private Profiles profiles;
    synchronized Profiles profiles() { return profiles; }
    private long generation;
    synchronized boolean contains(String id) { return objects.containsKey(id); }
    synchronized long generation() { return generation; }
    synchronized boolean hasExtensions() { return !extensions.isEmpty(); }
    synchronized boolean empty() {
        return objects.isEmpty() && sources.isEmpty() && tags.isEmpty() &&
            versions.isEmpty() && events.isEmpty() && profiles.empty() && extensions.isEmpty();
    }
    private Map<String,Object> fields() {
        Map<String,Object> data=new TreeMap<>();
        data.put("schema","selfark.archive/1");
        data.put("objects",objects.values());
        data.put("sources",sources.values());
        data.put("tags",tags.values());
        data.put("versions",versions);
        data.put("events",events);
        data.put("seq",seq);
        Map<Object,Object> extra=new LinkedHashMap<>(extensions);
        if(!profiles.empty()) extra.put(Profiles.KEY,profiles.exportData());
        data.put("extensions",extra);
        return data;
    }
    synchronized String archive() { return Json.encode(fields()); }
    private static String digest(Map<?,?> data) {
        try {
            byte[] bytes=Json.encode(data).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            return Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch(java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    synchronized String backup() {
        Map<String,Object> data=fields();
        data.put("sha256",digest(data));
        return Json.encode(data);
    }
    // Keep the validated records private, including when a UI holds a plan for consent.
    static final class RestorePlan {
        private final Ark snapshot;
        private final boolean legacy;
        private RestorePlan(Ark snapshot,boolean legacy) {
            this.snapshot=snapshot;
            this.legacy=legacy;
        }
        boolean legacy() { return legacy; }
        int profileCount() { return snapshot.profiles.list().size(); }
        int objectCount() { return snapshot.objects.size(); }
        int sourceCount() { return snapshot.sources.size(); }
    }
    static RestorePlan inspectBackup(String json) {
        Map<?,?> root=(Map<?,?>)Json.parse(json);
        boolean legacy=!root.containsKey("sha256");
        if(!legacy) {
            Object expected=root.remove("sha256");
            require(digest(root).equals(expected));
        }
        return new RestorePlan(decode(root,Instant::now),legacy);
    }
    synchronized String checkedSnapshot() {
        String json=archive();
        // Use the startup reader before any encrypted rows are replaced.
        reopen(json,clock);
        return json;
    }
    synchronized void restore(String json,boolean allowLegacy) {
        require(empty());
        applyBackup(inspectBackup(json),allowLegacy);
    }
    synchronized void applyBackup(RestorePlan plan,boolean allowLegacy) {
        require(empty() && (!plan.legacy || allowLegacy));
        Ark next=plan.snapshot;
        Profiles staged=Profiles.load(next.profiles.exportData(),clock);
        profiles.revoke();
        profiles=staged;
        objects.putAll(next.objects);
        sources.putAll(next.sources);
        tags.putAll(next.tags);
        versions.addAll(next.versions);
        events.addAll(next.events);
        extensions=next.extensions;
        seq=next.seq;
        generation++;
    }
    synchronized void clearAll() {
        profiles.revoke();
        profiles=new Profiles(clock);
        objects.clear();
        versions.clear();
        tags.clear();
        sources.clear();
        events.clear();
        seq=0;
        extensions=Map.of();
        generation++;
    }
    synchronized void delete(String id,boolean discardAllExtensions) {
        require(objects.containsKey(id) && (extensions.isEmpty() || discardAllExtensions));
        Set<String> affected=new HashSet<>();
        Set<String> labels=new HashSet<>();
        for(Version v:versions) if(id.equals(v.objectId)) affected.addAll(v.sourceRefs);
        for(ObjectTag e:events) if(id.equals(e.objectId)) {
            affected.add(e.sourceRef);
            labels.add(e.tagId);
        }
        versions.removeIf(v->id.equals(v.objectId));
        events.removeIf(e->id.equals(e.objectId));
        objects.remove(id);
        for(Version v:versions) affected.removeAll(v.sourceRefs);
        for(ObjectTag e:events) {
            affected.remove(e.sourceRef);
            labels.remove(e.tagId);
        }
        for(Tag tag:tags.values()) labels.remove(tag.parentId);
        sources.keySet().removeAll(affected);
        tags.keySet().removeAll(labels);
        extensions=Map.of();
        generation++;
    }
    static Ark reopen(String json,Supplier<Instant> clock) {
        return decode((Map<?,?>)Json.parse(json),clock);
    }
    private static Ark decode(Map<?,?> root,Supplier<Instant> clock) {
        Ark db=new Ark(clock);
        require(root.keySet().equals(db.fields().keySet()) && "selfark.archive/1".equals(root.get("schema")));
        db.seq=(Long)root.get("seq");
        require(db.seq>=0 && db.seq<Long.MAX_VALUE-1000000 && root.get("extensions") instanceof Map);
        Map<?,?> extra=(Map<?,?>)root.get("extensions");
        if(extra.containsKey(Profiles.KEY)) db.profiles=Profiles.load(extra.remove(Profiles.KEY),clock);
        db.extensions=extra;
        for(MemoryObject v:rows(root,"objects",MemoryObject.class)) require(db.objects.put(v.id,v)==null);
        for(Tag v:rows(root,"tags",Tag.class)) require(db.tags.put(v.id,v)==null);
        for(Source v:rows(root,"sources",Source.class)) require(db.sources.put(v.id,v)==null);
        db.versions.addAll(rows(root,"versions",Version.class));
        db.events.addAll(rows(root,"events",ObjectTag.class));
        db.validate();
        return db;
    }
    private static boolean present(String text) { return text!=null && !text.isBlank(); }
    private static void unique(Set<String> ids,String id) {
        require(present(id) && UUID.fromString(id).toString().equals(id) && ids.add(id));
    }
    private void order(Set<Long> used,long n) { require(n>0 && n<=seq && used.add(n)); }
    private void sourceBefore(String id,long n) {
        require(sources.containsKey(id) && sources.get(id).seq<n);
    }
    private void validate() {
        Set<String> ids=new HashSet<>(), rooted=new HashSet<>(), closed=new HashSet<>();
        Set<Long> used=new HashSet<>();
        Set<List<String>> messages=new HashSet<>();
        for(MemoryObject o:objects.values()) {
            unique(ids,o.id); order(used,o.seq); require(present(o.kind));
        }
        for(Source s:sources.values()) {
            unique(ids,s.id); order(used,s.seq); require(present(s.rawText));
            if(s.requestId!=null) require(present(s.provider) && present(s.requestId) && present(s.messageId)
                && messages.add(List.of(s.provider,s.requestId,s.messageId)));
        }
        for(Tag tag:tags.values()) {
            unique(ids,tag.id);
            require(present(tag.group) && present(tag.name));
            Set<String> path=new HashSet<>();
            for(String p=tag.id;p!=null && !rooted.contains(p);p=tags.get(p).parentId)
                require(tags.containsKey(p) && path.add(p));
            rooted.addAll(path);
        }
        Map<String,Version> prior=new HashMap<>();
        Map<String,Integer> numbers=new HashMap<>();
        long last=0;
        for(Version v:versions) {
            unique(ids,v.id); order(used,v.seq);
            require(v.seq>last && objects.containsKey(v.objectId) && objects.get(v.objectId).seq<v.seq);
            last=v.seq;
            require(present(v.title) && v.text!=null && v.reason!=null &&
                (v.action==Action.DISMISS || present(v.text)) && v.aliases.stream().allMatch(Ark::present));
            require(v.number==(v.action==Action.ADOPT ? numbers.merge(v.objectId,1,Integer::sum) : 0));
            require(new HashSet<>(v.sourceRefs).size()==v.sourceRefs.size());
            for(String ref:v.sourceRefs) sourceBefore(ref,v.seq);
            if(v.targetId!=null) {
                Version prev=prior.get(v.targetId);
                require(prev!=null && v.objectId.equals(prev.objectId) && v.action!=Action.PROPOSE);
                if(prev.action==Action.PROPOSE) require(closed.add(prev.id));
                else require(prev.action==Action.ADOPT && v.action==Action.ADOPT);
            } else require(v.action!=Action.DISMISS);
            prior.put(v.id,v);
        }
        last=0;
        for(ObjectTag e:events) {
            unique(ids,e.id); order(used,e.seq);
            require(e.seq>last && objects.containsKey(e.objectId) && objects.get(e.objectId).seq<e.seq
                && tags.containsKey(e.tagId));
            last=e.seq;
            if(e.sourceRef!=null) sourceBefore(e.sourceRef,e.seq);
        }
    }
    private static Instant instant(Object text) {
        Instant result=Instant.parse((String)text);
        result.atZone(ZoneOffset.MIN);
        result.atZone(ZoneOffset.MAX);
        return result;
    }
    private static <T> List<T> rows(Map<?,?> root,String key,Class<T> type) {
        List<T> result=new ArrayList<>();
        for (Object item:(List<?>)root.get(key)) {
            Map<?,?> m=(Map<?,?>)item;
            String fields=switch(key) {
                case "objects" -> "id kind createdAt seq";
                case "sources" -> "id provider requestId messageId speaker rawText occurredAt recordedAt seq";
                case "tags" -> "id group name parentId";
                case "versions" -> "id objectId seq number action targetId title aliases text reason sourceRefs effectiveAt recordedAt";
                case "events" -> "id objectId tagId on effectiveAt recordedAt seq sourceRef";
                default -> throw new IllegalArgumentException();
            };
            require(m.keySet().equals(Set.of(fields.split(" "))));
            if (type==MemoryObject.class) result.add(type.cast(new MemoryObject(
                (String)m.get("id"),
                (String)m.get("kind"),
                instant(m.get("createdAt")),
                (Long)m.get("seq"))));
            if (type==Source.class) result.add(type.cast(new Source(
                (String)m.get("id"),
                (String)m.get("provider"),
                (String)m.get("requestId"),
                (String)m.get("messageId"),
                (String)m.get("speaker"),
                (String)m.get("rawText"),
                m.get("occurredAt")==null ? null : ZonedDateTime.parse((String)m.get("occurredAt")),
                instant(m.get("recordedAt")),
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
                ((List<?>)m.get("aliases")).stream().map(String.class::cast).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList)),
                (String)m.get("text"),
                (String)m.get("reason"),
                ((List<?>)m.get("sourceRefs")).stream().map(String.class::cast).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList)),
                instant(m.get("effectiveAt")),
                instant(m.get("recordedAt")))));
            if (type==ObjectTag.class) result.add(type.cast(new ObjectTag(
                (String)m.get("id"),
                (String)m.get("objectId"),
                (String)m.get("tagId"),
                (Boolean)m.get("on"),
                instant(m.get("effectiveAt")),
                instant(m.get("recordedAt")),
                (Long)m.get("seq"),
                (String)m.get("sourceRef"))));
        }
        return result;
    }
}
