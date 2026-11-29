package ru.skillfactory.ormplatform.catalog;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@RestController
@RequestMapping("/api")
public class DirectoryController {
    private final DirectoryService directory;

    public DirectoryController(DirectoryService directory) {
        this.directory = directory;
    }

    @GetMapping("/users")
    public List<UserView> users() {
        return directory.users();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserView createUser(@Valid @RequestBody UserInput input) {
        return directory.createUser(input);
    }

    @GetMapping("/users/{id}")
    public UserView user(@PathVariable long id) {
        return directory.user(id);
    }

    @PutMapping("/users/{id}")
    public UserView updateUser(@PathVariable long id, @Valid @RequestBody UserInput input) {
        return directory.updateUser(id, input);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable long id) {
        directory.deleteUser(id);
    }

    @GetMapping("/categories")
    public List<Named> categories() {
        return directory.categories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Named createCategory(@Valid @RequestBody NameInput input) {
        return directory.createCategory(input);
    }

    @GetMapping("/categories/{id}")
    public Named category(@PathVariable long id) {
        return directory.category(id);
    }

    @PutMapping("/categories/{id}")
    public Named updateCategory(@PathVariable long id, @Valid @RequestBody NameInput input) {
        return directory.updateCategory(id, input);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable long id) {
        directory.deleteCategory(id);
    }

    @GetMapping("/tags")
    public List<Named> tags() {
        return directory.tags();
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public Named createTag(@Valid @RequestBody NameInput input) {
        return directory.createTag(input);
    }

    @GetMapping("/tags/{id}")
    public Named tag(@PathVariable long id) {
        return directory.tag(id);
    }

    @PutMapping("/tags/{id}")
    public Named updateTag(@PathVariable long id, @Valid @RequestBody NameInput input) {
        return directory.updateTag(id, input);
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable long id) {
        directory.deleteTag(id);
    }
}
