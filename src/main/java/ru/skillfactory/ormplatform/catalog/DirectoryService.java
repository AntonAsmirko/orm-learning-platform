package ru.skillfactory.ormplatform.catalog;

import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfactory.ormplatform.common.ApiException;
import static ru.skillfactory.ormplatform.catalog.CatalogData.*;

@Service
@Transactional(readOnly = true)
public class DirectoryService {
    private static final Sort BY_NAME = Sort.by("name", "id");
    private final PlatformUserRepository users;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CatalogAccess access;

    public DirectoryService(PlatformUserRepository users, CategoryRepository categories, TagRepository tags,
                            CatalogAccess access) {
        this.users = users;
        this.categories = categories;
        this.tags = tags;
        this.access = access;
    }

    public List<UserView> users() {
        return users.findAllByOrderById().stream().map(CatalogViews::user).toList();
    }

    public UserView user(long id) {
        return CatalogViews.user(access.user(id));
    }

    @Transactional
    public UserView createUser(UserInput input) {
        return saveUser(new PlatformUser(input.role()), input);
    }

    @Transactional
    public UserView updateUser(long id, UserInput input) {
        PlatformUser user = access.user(id);
        if (user.getRole() != input.role()) {
            throw ApiException.conflict(CatalogMessages.USER_ROLE_IMMUTABLE);
        }
        return saveUser(user, input);
    }

    private UserView saveUser(PlatformUser user, UserInput input) {
        String email = input.email().strip().toLowerCase(Locale.ROOT);
        long existingId = user.getId() == null ? -1 : user.getId();
        if (users.existsByEmailAndIdNot(email, existingId)) {
            throw ApiException.conflict(CatalogMessages.EMAIL_IN_USE);
        }
        user.name = input.name().strip();
        user.email = email;
        user.getProfile().setBio(input.bio());
        return CatalogViews.user(users.saveAndFlush(user));
    }

    @Transactional
    public void deleteUser(long id) {
        users.delete(access.user(id));
        users.flush();
    }

    public List<Named> categories() {
        return categories.findAll(BY_NAME).stream().map(CatalogViews::category).toList();
    }

    Category categoryEntity(long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.CATEGORY_NOT_FOUND));
    }

    public Named category(long id) {
        return CatalogViews.category(categoryEntity(id));
    }

    @Transactional
    public Named createCategory(NameInput input) {
        return CatalogViews.category(categories.saveAndFlush(new Category(input.name().strip())));
    }

    @Transactional
    public Named updateCategory(long id, NameInput input) {
        Category category = categoryEntity(id);
        category.name = input.name().strip();
        return CatalogViews.category(categories.saveAndFlush(category));
    }

    @Transactional
    public void deleteCategory(long id) {
        categories.delete(categoryEntity(id));
        categories.flush();
    }

    public List<Named> tags() {
        return tags.findAll(BY_NAME).stream().map(CatalogViews::tag).toList();
    }

    private Tag tagEntity(long id) {
        return tags.findById(id).orElseThrow(() -> ApiException.notFound(CatalogMessages.TAG_NOT_FOUND));
    }

    public Named tag(long id) {
        return CatalogViews.tag(tagEntity(id));
    }

    @Transactional
    public Named createTag(NameInput input) {
        return CatalogViews.tag(tags.saveAndFlush(new Tag(input.name().strip())));
    }

    @Transactional
    public Named updateTag(long id, NameInput input) {
        Tag tag = tagEntity(id);
        tag.name = input.name().strip();
        return CatalogViews.tag(tags.saveAndFlush(tag));
    }

    @Transactional
    public void deleteTag(long id) {
        tags.delete(tagEntity(id));
        tags.flush();
    }
}
