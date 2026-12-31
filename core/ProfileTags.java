package selfark;

import java.text.Normalizer;
import java.time.Instant;
import java.util.*;

/** One owner-only journal per profile. Access is serialized by Profiles. */
final class ProfileTags {
    enum Match { ALL, ANY }
    enum Op { ADD, REMOVE, LEADS_TO, UNLINK }
    record Label(String id, String name) {}
    record Mark(String id, String memory, Label label, Instant at, int order) {}
    record Edge(String from, String to) {}
    // ADD: mark, memory, label. REMOVE: mark. LEADS_TO and UNLINK: from and to marks.
    record Event(Op op, Instant at, String a, String b, String c) {}
    record Tagged(Profiles.LayerHit hit, List<Mark> marks) {
        Tagged { marks = List.copyOf(marks); }
    }
    // A result stores one hop. Prefixes are shared. Materialize a full path only on demand.
    record Trail(Mark origin, Mark end, Trail previous, Instant linkedAt, int hops) {
        List<Mark> path() {
            Deque<Mark> result = new ArrayDeque<>();
            for (Trail t = this; t != null; t = t.previous) result.addFirst(t.end);
            result.addFirst(origin);
            return List.copyOf(result);
        }
    }

    private static void require(boolean ok) {
        if (!ok) throw new IllegalArgumentException("Invalid profile tag or relationship");
    }
    private static String uuid() { return UUID.randomUUID().toString(); }
    private static boolean valid(String id) { return UUID.fromString(id).toString().equals(id); }
    private static String display(String raw) {
        require(raw != null);
        String s = raw.strip();
        require(s.length()<=512 && !s.isEmpty() && s.codePoints().noneMatch(c ->
            Character.isISOControl(c) || Character.getType(c) == Character.SURROGATE));
        return s;
    }
    private static String key(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFC);
    }
    private static Map<String, String> collect(Collection<String> input) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String value : input) {
            String s = display(value);
            out.putIfAbsent(key(s), s);
        }
        return out;
    }

    private final Map<String, Label> labels = new LinkedHashMap<>();
    private final Map<String, Label> byName = new HashMap<>();
    private final List<Event> events = new ArrayList<>();
    private State latest = new State();

    private static final class State {
        final Map<String, Mark> all = new LinkedHashMap<>(), live = new LinkedHashMap<>();
        final Map<String, Map<String, Mark>> byMemory = new HashMap<>();
        final Map<Edge, Instant> links = new LinkedHashMap<>();
        Map<String, Mark> marks(String memory) { return byMemory.getOrDefault(memory, Map.of()); }

        void apply(Event e, Map<String, Label> dictionary) {
            switch (e.op) {
                case ADD -> {
                    Label label = dictionary.get(e.c);
                    require(label != null && valid(e.a) && !all.containsKey(e.a));
                    Mark m = new Mark(e.a, e.b, label, e.at, all.size());
                    require(byMemory.computeIfAbsent(e.b, x -> new LinkedHashMap<>())
                        .putIfAbsent(key(label.name), m) == null);
                    all.put(m.id, m);
                    live.put(m.id, m);
                }
                case REMOVE -> {
                    Mark m = live.remove(e.a);
                    require(m != null && e.b.isEmpty() && e.c.isEmpty());
                    byMemory.get(m.memory).remove(key(m.label.name));
                }
                case LEADS_TO, UNLINK -> {
                    Mark a = live.get(e.a), b = live.get(e.b);
                    require(a != null && b != null && a.order < b.order && e.c.isEmpty());
                    Edge edge = new Edge(e.a, e.b);
                    if (e.op == Op.LEADS_TO) require(links.putIfAbsent(edge, e.at) == null);
                    else require(links.remove(edge) != null);
                }
            }
        }
        // A retired mark can never reappear, even if its spelling is reused.
        Map<String, List<String>> graph(boolean reverse) {
            Map<String, List<String>> result = new LinkedHashMap<>();
            for (Edge e : links.keySet()) if (live.containsKey(e.from) && live.containsKey(e.to))
                result.computeIfAbsent(reverse ? e.to : e.from, k -> new ArrayList<>())
                    .add(reverse ? e.from : e.to);
            return result;
        }
    }
    private State at(Instant cutoff) {
        if (events.isEmpty() || !events.get(events.size()-1).at.isAfter(cutoff)) return latest;
        State state = new State();
        for (Event e : events) {
            if (e.at.isAfter(cutoff)) break;
            state.apply(e, labels);
        }
        return state;
    }
    private void register(Label label) {
        require(valid(label.id) && display(label.name).equals(label.name));
        require(labels.putIfAbsent(label.id, label) == null);
        require(byName.putIfAbsent(key(label.name), label) == null);
    }
    private void append(Event e) {
        require(events.isEmpty() || !events.get(events.size()-1).at.isAfter(e.at));
        latest.apply(e, labels);
        events.add(e);
    }

    // Validate the entire request, including every explicit predecessor, before writing.
    int edit(String memory, Instant now, Collection<String> add, Collection<String> remove,
             Collection<String> parents) {
        Map<String, String> plus = collect(add), minus = collect(remove);
        require(Collections.disjoint(plus.keySet(), minus.keySet()));
        require(events.isEmpty() || !events.get(events.size()-1).at.isAfter(now));
        Set<String> origins = new LinkedHashSet<>(parents);
        require(origins.isEmpty() || (!plus.isEmpty() && minus.isEmpty()));
        Map<String, Mark> current = latest.marks(memory);
        for (String id : origins) {
            Mark from = latest.live.get(id);
            require(from != null);
            for (String name : plus.keySet()) {
                Mark to = current.get(name);
                require(to == null || from.order < to.order);
            }
        }
        int before = events.size();
        for (String name : minus.keySet()) {
            Mark m = current.get(name);
            if (m != null) append(new Event(Op.REMOVE, now, m.id, "", ""));
        }
        for (var item : plus.entrySet()) {
            String name = item.getKey();
            Mark m = latest.marks(memory).get(name);
            if (m == null) {
                Label label = byName.get(name);
                if (label == null) {
                    label = new Label(uuid(), item.getValue());
                    register(label);
                }
                append(new Event(Op.ADD, now, uuid(), memory, label.id));
                m = latest.marks(memory).get(name);
            }
            for (String from : origins) if (!latest.links.containsKey(new Edge(from, m.id)))
                append(new Event(Op.LEADS_TO, now, from, m.id, ""));
        }
        return events.size() - before;
    }

    void link(String from,String to,Instant now) {
        append(new Event(Op.LEADS_TO,now,from,to,""));
    }
    void unlink(String from, String to, Instant now) {
        require(latest.live.containsKey(from) && latest.live.containsKey(to)
            && latest.links.containsKey(new Edge(from, to)));
        append(new Event(Op.UNLINK, now, from, to, ""));
    }

    List<Tagged> browse(List<Profiles.LayerHit> hits, Instant cutoff,
                        Collection<String> query, Match mode) {
        Set<String> wanted = collect(query).keySet();
        Objects.requireNonNull(mode);
        State s = at(cutoff);
        List<Tagged> out = new ArrayList<>();
        for (Profiles.LayerHit hit : hits) {
            Map<String, Mark> marks = s.marks(hit.entry().id());
            if (wanted.isEmpty() || (mode == Match.ALL ? marks.keySet().containsAll(wanted)
                    : !Collections.disjoint(wanted, marks.keySet())))
                out.add(new Tagged(hit, List.copyOf(marks.values())));
        }
        return List.copyOf(out);
    }

    // Only the starting marks must exist at T. Subsequent developments are resolved at K.
    List<Trail> outcomes(String memory, Instant t, Instant k) {
        return outcomes(memory,t,k,null);
    }
    List<Trail> outcomes(String memory, Instant t, Instant k,String only) {
        State known = at(k);
        Map<String, List<String>> graph = known.graph(false);
        List<Trail> out = new ArrayList<>();
        for (Mark root : at(t.isBefore(k) ? t : k).marks(memory).values()) {
            if (only!=null && !only.equals(root.id)) continue;
            if (!graph.containsKey(root.id)) continue;
            Map<String, Trail> reached = new HashMap<>();
            Deque<String> queue = new ArrayDeque<>();
            queue.add(root.id);
            while (!queue.isEmpty()) {
                String id = queue.remove();
                Trail prev = reached.get(id);
                for (String dest : graph.getOrDefault(id, List.of())) if (!reached.containsKey(dest)) {
                    Instant since = known.links.get(new Edge(id, dest));
                    if (prev != null && prev.linkedAt.isAfter(since)) since = prev.linkedAt;
                    Trail trail = new Trail(root, known.live.get(dest), prev,
                        since, prev == null ? 1 : prev.hops + 1);
                    reached.put(dest, trail);
                    out.add(trail);
                    queue.add(dest);
                }
            }
        }
        return List.copyOf(out);
    }

    // Reverse lookup returns earlier memories, separate from direct label search.
    Set<String> leadingTo(String name, Instant t, Instant k) {
        return ancestors(key(display(name)),null,t,k);
    }
    Set<String> leadingToMark(String mark,Instant t,Instant k) {
        return ancestors(null,Objects.requireNonNull(mark),t,k);
    }
    private Set<String> ancestors(String wanted,String markId,Instant t,Instant k) {
        State known = at(k), then = at(t.isBefore(k) ? t : k);
        Map<String, List<String>> reverse = known.graph(true);
        Set<String> found = new LinkedHashSet<>(), seen = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        if(markId!=null) {
            require(known.live.containsKey(markId));
            queue.add(markId);
        } else {
            for (Mark m : known.live.values()) if (key(m.label.name).equals(wanted)) queue.add(m.id);
        }
        while (!queue.isEmpty()) {
            for (String id : reverse.getOrDefault(queue.remove(), List.of())) if (seen.add(id)) {
                Mark mark = then.live.get(id);
                if (mark != null) found.add(mark.memory);
                queue.add(id);
            }
        }
        return Collections.unmodifiableSet(found);
    }

    List<Event> history(String memory, Instant cutoff) {
        List<Event> out = new ArrayList<>();
        for (Event e : events) {
            if (e.at.isAfter(cutoff)) break;
            if (latest.all.get(e.a).memory.equals(memory)
                || ((e.op == Op.LEADS_TO || e.op == Op.UNLINK) && latest.all.get(e.b).memory.equals(memory)))
                out.add(e);
        }
        return List.copyOf(out);
    }
    void purge(String memory) {
        Set<String> ids = new HashSet<>();
        for (Mark mark : latest.all.values()) if (mark.memory.equals(memory)) ids.add(mark.id);
        if (ids.isEmpty()) return;
        events.removeIf(e -> ids.contains(e.a) ||
            ((e.op == Op.LEADS_TO || e.op == Op.UNLINK) && ids.contains(e.b)));
        State retained = new State();
        for (Event e : events) retained.apply(e, labels);
        latest = retained;
        Set<String> keep = new HashSet<>();
        for (Mark m : latest.all.values()) keep.add(m.label.id);
        labels.keySet().retainAll(keep);
        byName.values().removeIf(label -> !keep.contains(label.id));
    }
    boolean empty() { return events.isEmpty(); }
    Map<String, Object> exportData() {
        List<Object> defs = new ArrayList<>(), rows = new ArrayList<>();
        for (Label label : labels.values()) defs.add(List.of(label.id, label.name));
        for (Event e : events) rows.add(List.of(e.op.name(), e.at.toString(), e.a, e.b, e.c));
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("labels", defs);
        root.put("events", rows);
        return root;
    }
    // Only loaded into a detached repository. Validate ownership, lifetime, order and references.
    static ProfileTags load(Object data, Map<String, Instant> ready,Set<String> uniqueMarks) {
        ProfileTags result = new ProfileTags();
        Map<?, ?> root = (Map<?, ?>) data;
        require(root.keySet().equals(Set.of("labels", "events")));
        for (Object row : (List<?>) root.get("labels")) {
            List<?> a = (List<?>) row;
            require(a.size() == 2);
            result.register(new Label((String) a.get(0), (String) a.get(1)));
        }
        Set<String> used = new HashSet<>();
        for (Object row : (List<?>) root.get("events")) {
            List<?> a = (List<?>) row;
            require(a.size() == 5);
            Event e = new Event(Op.valueOf((String)a.get(0)), Instant.parse((String)a.get(1)),
                (String)a.get(2), (String)a.get(3), (String)a.get(4));
            require(e.a!=null && e.b!=null && e.c!=null);
            e.at.atZone(java.time.ZoneOffset.MIN);
            e.at.atZone(java.time.ZoneOffset.MAX);
            if (e.op == Op.ADD) {
                require(uniqueMarks.add(e.a) && ready.containsKey(e.b) && !e.at.isBefore(ready.get(e.b)));
                used.add(e.c);
            }
            result.append(e);
        }
        require(!result.empty() && used.size() == result.labels.size());
        return result;
    }
}
