package ca.cegep.incidents.model;

/** Toute entité gardée dans un {@link ca.cegep.incidents.repository.RepositoryEnMemoire}. */
public interface Identifiable {

    Long getId();

    void setId(Long id);
}
