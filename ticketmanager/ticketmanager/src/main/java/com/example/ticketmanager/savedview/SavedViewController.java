package com.example.ticketmanager.savedview;

import com.example.ticketmanager.auth.AuthUserService;
import com.example.ticketmanager.savedview.dto.SavedViewDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/views")
public class SavedViewController {

    private final SavedViewRepository repo;
    private final AuthUserService auth;

    public SavedViewController(SavedViewRepository repo, AuthUserService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    @GetMapping
    public List<SavedViewDto> myViews() {
        var me = auth.getCurrentUserOrThrow();
        return repo.findByUser(me)
                .stream()
                .map(v -> new SavedViewDto(v.getId(), v.getName(), v.getQuery(), v.getFilters()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<SavedViewDto> create(@RequestBody SavedViewDto req) {
        var me = auth.getCurrentUserOrThrow();
        var entity = new SavedView();
        entity.setName(req.name());
        entity.setQuery(req.query());
        entity.setFilters(req.query()); // setează filters cu aceleași date
        entity.setUser(me);
        entity = repo.save(entity);
        return ResponseEntity.ok(new SavedViewDto(entity.getId(), entity.getName(), entity.getQuery(), entity.getFilters()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        var me = auth.getCurrentUserOrThrow();
        repo.findById(id).ifPresent(v -> {
            if (v.getUser().getId().equals(me.getId())) repo.delete(v);
        });
        return ResponseEntity.noContent().build();
    }
}
