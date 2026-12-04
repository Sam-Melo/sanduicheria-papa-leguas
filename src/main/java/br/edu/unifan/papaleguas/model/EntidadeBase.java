package br.edu.unifan.papaleguas.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.util.Objects;

/**
 * Superclasse de todas as entidades: concentra o identificador (id).
 * @MappedSuperclass = os campos daqui vao para a tabela de cada filha.
 */
@MappedSuperclass
public abstract class EntidadeBase implements Validavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isNova() {
        return id == null;
    }

    protected static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EntidadeBase outra = (EntidadeBase) o;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
