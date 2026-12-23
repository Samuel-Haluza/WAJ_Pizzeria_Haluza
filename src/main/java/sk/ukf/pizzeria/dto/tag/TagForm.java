package sk.ukf.pizzeria.dto.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TagForm {
    private Long id;

    @NotBlank(message = "Názov tagu je povinný.")
    @Size(max = 40, message = "Názov tagu môže mať najviac 40 znakov.")
    private String name;

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
