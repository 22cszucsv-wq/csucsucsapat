package hu.iskola.hibajegykezelo.controller;

import hu.iskola.hibajegykezelo.dto.AllapotKerese;
import hu.iskola.hibajegykezelo.dto.UjHibajegyKerese;
import hu.iskola.hibajegykezelo.model.Hibajegy;
import hu.iskola.hibajegykezelo.service.HibajegyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hibajegyek")
public class HibajegyController {
    private final HibajegyService service;

    public HibajegyController(HibajegyService service) {
        this.service = service;
    }

    @GetMapping
    public List<Hibajegy> osszesHibajegy() {
        return service.osszesHibajegy();
    }

    @PostMapping
    public ResponseEntity<Hibajegy> ujHibajegy(@RequestBody(required = false) UjHibajegyKerese keres) {
        Hibajegy uj = service.letrehoz(keres);
        return ResponseEntity.status(HttpStatus.CREATED).body(uj);
    }

    @PatchMapping("/{id}/allapot")
    public Hibajegy allapotModositas(@PathVariable int id,
                                     @RequestBody(required = false) AllapotKerese keres) {
        if (keres == null) {
            throw new hu.iskola.hibajegykezelo.exception.ApiHiba(
                    HttpStatus.BAD_REQUEST, "A kérés törzse hiányzik.");
        }
        return service.allapotValtas(id, keres.getAllapot());
    }
}
