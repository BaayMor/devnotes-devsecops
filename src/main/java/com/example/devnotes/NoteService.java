package com.example.devnotes;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class NoteService {

    private final Map<Long, Note> notes = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<Note> findAll() {
        return notes.values().stream()
                .sorted(Comparator.comparing(Note::id))
                .toList();
    }

    public Note create(String text) {
        long id = nextId.incrementAndGet();
        Note note = new Note(id, text.trim(), Instant.now());
        notes.put(id, note);
        return note;
    }

    public boolean delete(long id) {
        return notes.remove(id) != null;
    }

    public void clear() {
        notes.clear();
        nextId.set(0);
    }
}
