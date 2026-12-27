package repository;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import util.FileIOUtil;

public abstract class FileRepository<T extends Serializable> implements IRepository<T, String> {
    private final String file;
    private final Function<T, String> id;
    private Map<String,T> rows = new LinkedHashMap<>();

    protected FileRepository(String file, Class<T> type, Function<T, String> id) {
        this.file = file;
        this.id = id;
        for (T row : FileIOUtil.loadListFromFile(file, type)) {
            String key = key(id.apply(row));
            if (key.isEmpty() || rows.put(key, row) != null)
                throw new IllegalStateException("Mã trống hoặc trùng trong " + file);
        }
    }

    private String key(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    protected T copy(T row) { return row; }

    public List<T> findAll() {
        List<T> result = new ArrayList<>(rows.size());
        for (T row : rows.values()) result.add(copy(row));
        return result;
    }

    public Optional<T> findById(String value) { return Optional.ofNullable(rows.get(key(value))).map(this::copy); }
    public boolean existsById(String value) { return rows.containsKey(key(value)); }

    private FileIOUtil.Change change(Map<String,T> next) {
        return new FileIOUtil.Change(file, new ArrayList<>(next.values()), () -> rows = next);
    }

    public FileIOUtil.Change prepare(Collection<T> updates) {
        Map<String,T> next = new LinkedHashMap<>(rows);
        for (T row : updates) next.put(key(id.apply(row)), copy(row));
        return change(next);
    }

    public void save(T row) { FileIOUtil.commit(prepare(List.of(row))); }
    public void update(T row) { save(row); }
    public void deleteById(String value) {
        Map<String,T> next = new LinkedHashMap<>(rows);
        if (next.remove(key(value)) != null) FileIOUtil.commit(change(next));
    }
}
