package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.tag.TagForm;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.service.TagService;

@Controller
@RequestMapping("/cook/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String listTags(Model model) {
        model.addAttribute("tags", tagService.findAllForManagement());
        return "tag/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("tagForm", new TagForm());
        return "tag/form";
    }

    @PostMapping
    public String createTag(@Valid @ModelAttribute("tagForm") TagForm form,
                            BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        form.setId(null);
        if (bindingResult.hasErrors()) { return "tag/form"; }

        try {
            tagService.createTag(form);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "tag.invalid", e.getMessage());
            return "tag/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Tag bol pridaný.");
        return "redirect:/cook/tags";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("tagForm", tagService.findTagForm(id));
        return "tag/form";
    }

    @PostMapping("/{id}")
    public String updateTag(@PathVariable Long id,
                            @Valid @ModelAttribute("tagForm") TagForm form,
                            BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (bindingResult.hasErrors()) { return "tag/form"; }

        try {
            tagService.updateTag(id, form);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "tag.invalid", e.getMessage());
            return "tag/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Tag bol uložený.");
        return "redirect:/cook/tags";
    }

    @PostMapping("/{id}/delete")
    public String retireTag(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.retireTag(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tag bol vyradený.");
        return "redirect:/cook/tags";
    }

    @PostMapping("/{id}/restore")
    public String restoreTag(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.restoreTag(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tag bol obnovený.");
        return "redirect:/cook/tags";
    }
}
