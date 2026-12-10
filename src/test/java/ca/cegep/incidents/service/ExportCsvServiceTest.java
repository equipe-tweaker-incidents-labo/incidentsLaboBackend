package ca.cegep.incidents.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExportCsvServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    private ExportCsvService exportCsvService;

    @BeforeEach
    void setUp() {
        // Arrange commun
        exportCsvService = new ExportCsvService(incidentRepository);
    }

    @Test
    void genererCsv_listeVide_retourneUniquementLRequeteEnTete() {
        // Arrange
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        String csv = exportCsvService.genererCsv();

        // Assert
        assertEquals("id,description,priorite,statut,posteId,dateSignalement,technicienAssigne\n", csv);
        verify(incidentRepository).findAll();
    }

    @Test
    void genererCsv_champsAvecVirgulesEtGuillemets_echappeCorrectement() {
        // Arrange
        LocalDateTime date = LocalDateTime.of(2026, 12, 9, 14, 30);
        Incident incident = new Incident(
                1L,
                "Écran \"HS\", clignote",
                Priorite.HAUTE,
                Statut.OUVERT,
                3L,
                date,
                null
        );
        when(incidentRepository.findAll()).thenReturn(List.of(incident));

        // Act
        String csv = exportCsvService.genererCsv();

        // Assert
        assertTrue(csv.contains("1,\"Écran \"\"HS\"\", clignote\",HAUTE,OUVERT,3,2026-12-09T14:30,\n"));
    }

    @Test
    void genererCsvOctets_retourneOctetsUtf8NonVides() {
        // Arrange
        when(incidentRepository.findAll()).thenReturn(List.of());

        // Act
        byte[] octets = exportCsvService.genererCsvOctets();

        // Assert
        assertTrue(octets.length > 0);
    }
}