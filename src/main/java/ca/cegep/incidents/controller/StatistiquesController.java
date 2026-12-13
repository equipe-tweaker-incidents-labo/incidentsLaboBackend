package ca.cegep.incidents.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ca.cegep.incidents.dto.StatistiquesLocalDto;
import ca.cegep.incidents.service.StatistiquesService;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiquesController {
    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping("/locaux")
    public List<StatistiquesLocalDto> statistiquesTousLocaux() {
        return service.statistiquesTousLocaux();
    }

    @GetMapping("/locaux/{id}")
    public StatistiquesLocalDto statistiquesParLocal(@PathVariable Long id) {
        return service.statistiquesPourLocal(id);
    }
}
