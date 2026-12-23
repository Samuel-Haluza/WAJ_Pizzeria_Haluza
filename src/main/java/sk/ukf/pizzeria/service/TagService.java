package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.tag.TagDto;
import sk.ukf.pizzeria.dto.tag.TagForm;
import sk.ukf.pizzeria.entity.Tag;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.TagRepository;

import java.util.List;

@Service
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // verejné – filter v ponuke
    @Transactional(readOnly = true)
    public List<TagDto> findActive() {
        return tagRepository.findAllByDeletedAtIsNullOrderByNameAsc()
                .stream().map(TagDto::from).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public List<TagDto> findAllForManagement() {
        return tagRepository.findAllByOrderByNameAsc()
                .stream().map(TagDto::withUsage).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public TagForm findTagForm(Long id) {
        Tag tag = findById(id);
        TagForm form = new TagForm();
        form.setId(tag.getId());
        form.setName(tag.getName());
        return form;
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void createTag(TagForm form) {
        if (tagRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new BusinessValidationException("name", "Tag s týmto názvom už existuje.");
        }
        Tag tag = new Tag();
        tag.setName(form.getName().trim());
        tagRepository.save(tag);
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void updateTag(Long id, TagForm form) {
        if (tagRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new BusinessValidationException("name", "Tag s týmto názvom už existuje.");
        }
        findById(id).setName(form.getName().trim());
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void retireTag(Long id) {
        findById(id).softDelete();
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void restoreTag(Long id) {
        findById(id).restore();
    }

    private Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Tag", id));
    }
}
