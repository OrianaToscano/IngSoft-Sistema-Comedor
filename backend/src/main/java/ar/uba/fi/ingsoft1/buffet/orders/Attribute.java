package ar.uba.fi.ingsoft1.buffet.orders;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Attribute {
    @Id
    @GeneratedValue
    private Long id;

    private String name;   // Ejemplo: "Tamaño", "Sabor", "Guarnición"
    private String value;  // Ejemplo: "Grande", "Chocolate", "Papas fritas"

    public Attribute(String name, String value) {
        this.name = name;
        this.value = value;
    }
}
 