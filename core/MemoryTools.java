package selfark;

import java.time.Instant;
import java.util.*;
import java.util.function.BiPredicate;

/** Local adapter. Only the trusted host constructs a session and supplies policy. */
public final class MemoryTools {
    public enum Tool { save_memory, search_memory, read_memory, update_memory,
                       get_history, recall_at_time, list_tags }
    public record At(Instant t, Instant k) {
        public At { Objects.requireNonNull(t); Objects.requireNonNull(k); }
    }
    public record Summary(String objectId, String versionId, String title, String text,
                          Instant effectiveAt, Instant recordedAt) {}
    public record Label(String id, String group, String name) {}
    private final Ark ark;
    private final long generation;
    private final Set<String> scope;
    private final BiPredicate<Tool,String> allowedNow;

    public MemoryTools(Ark ark, Set<String> scope, BiPredicate<Tool,String> allowedNow) {
        this.ark = Objects.requireNonNull(ark);
        this.generation = ark.generation();
        this.scope = Set.copyOf(scope);
        this.allowedNow = Objects.requireNonNull(allowedNow);
    }
    private boolean permits(Tool op, String id) {
        return scope.contains(id) && allowedNow.test(op,id) && generation==ark.generation() && ark.contains(id);
    }
    private void authorize(Tool op, String id) {
        if (!permits(op,id)) throw new SecurityException("Denied");
    }
    private Ark.View view(Tool op, String id, At at) {
        synchronized (ark) {
            authorize(op,id);
            return ark.read(id,at.t,at.k);
        }
    }
    private static Summary summary(Ark.Version v) {
        return new Summary(v.objectId(),v.id(),v.title(),v.text(),v.effectiveAt(),v.recordedAt());
    }
    private Optional<Summary> current(Tool op, String id, At at) {
        return Optional.ofNullable(view(op,id,at).current()).map(MemoryTools::summary);
    }
    public Optional<Summary> read_memory(String id, At at) {
        return current(Tool.read_memory,id,at);
    }
    public Optional<Summary> recall_at_time(String id, At at) {
        return current(Tool.recall_at_time,id,at);
    }
    public List<Summary> get_history(String id, At at) {
        return view(Tool.get_history,id,at).history().stream().map(MemoryTools::summary).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
    }
    public List<Label> list_tags(String id, At at) {
        return view(Tool.list_tags,id,at).tags().values().stream()
            .map(t -> new Label(t.id(),t.group(),t.name()))
            .sorted(Comparator.comparing(Label::id)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
    }
    public List<String> search_memory(String keyword, At at) {
        synchronized (ark) {
            if (keyword.isBlank()) throw new IllegalArgumentException("Empty search");
            return scope.stream().filter(id -> permits(Tool.search_memory,id)).filter(id -> {
                Ark.Version v = ark.read(id,at.t,at.k).current();
                return v != null && (Flow.matches(v.title(),keyword) || Flow.matches(v.text(),keyword));
            }).sorted().collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
        }
    }
    private String propose(Tool op, String id, String title, String text) {
        synchronized (ark) {
            authorize(op,id);
            if (title.isBlank() || text.isBlank()) throw new IllegalArgumentException("Empty draft");
            return ark.version(id,Ark.Action.PROPOSE,null,title,List.of(),text,"",List.of(),null);
        }
    }
    public String save_memory(String id, String title, String text) {
        return propose(Tool.save_memory,id,title,text);
    }
    public String update_memory(String id, String title, String replacement) {
        return propose(Tool.update_memory,id,title,replacement);
    }
}
