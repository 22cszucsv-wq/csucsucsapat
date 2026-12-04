package hu.iskola.hibajegykezelo.service;

import hu.iskola.hibajegykezelo.dto.UjHibajegyKerese;
import hu.iskola.hibajegykezelo.exception.ApiHiba;
import hu.iskola.hibajegykezelo.model.Allapot;
import hu.iskola.hibajegykezelo.model.Hibajegy;
import hu.iskola.hibajegykezelo.model.Kategoria;
import hu.iskola.hibajegykezelo.repository.HibajegyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HibajegyService {
    private final HibajegyRepository repository;

    public HibajegyService(HibajegyRepository repository) {
        this.repository = repository;
    }

    public List<Hibajegy> osszesHibajegy() {
        return repository.findAll();
    }

    public Hibajegy letrehoz(UjHibajegyKerese keres) {
        if (keres == null) {
            throw new ApiHiba(HttpStatus.BAD_REQUEST, "A kérés törzse hiányzik.");
        }

        String helyszin = keres.getHelyszin();
        if (helyszin == null || helyszin.trim().isEmpty()) {
            throw new ApiHiba(HttpStatus.BAD_REQUEST, "A helyszín nem lehet üres.");
        }

        String leiras = keres.getLeiras() == null ? "" : keres.getLeiras().trim();
        if (leiras.length() < 10 || leiras.length() > 200) {
            throw new ApiHiba(HttpStatus.BAD_REQUEST,
                    "A leírásnak 10 és 200 karakter között kell lennie.");
        }

        Kategoria kategoria;
        try {
            if (keres.getKategoria() == null) {
                throw new IllegalArgumentException();
            }
            kategoria = Kategoria.valueOf(keres.getKategoria().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiHiba(HttpStatus.BAD_REQUEST,
                    "Érvénytelen kategória. Lehetséges értékek: HARDVER, SZOFTVER, HALOZAT.");
        }

        Hibajegy uj = new Hibajegy(0, helyszin.trim(), kategoria, leiras, Allapot.UJ);
        return repository.save(uj);
    }

    public Hibajegy allapotValtas(int id, String kertAllapot) {
        Hibajegy hibajegy = repository.findById(id)
                .orElseThrow(() -> new ApiHiba(HttpStatus.NOT_FOUND,
                        "A megadott azonosítójú hibajegy nem található."));

        Allapot ujAllapot;
        try {
            if (kertAllapot == null) {
                throw new IllegalArgumentException();
            }
            ujAllapot = Allapot.valueOf(kertAllapot.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiHiba(HttpStatus.BAD_REQUEST, "Ismeretlen állapot.");
        }

        Allapot kovetkezo;
        if (hibajegy.getAllapot() == Allapot.UJ) {
            kovetkezo = Allapot.FOLYAMATBAN;
        } else if (hibajegy.getAllapot() == Allapot.FOLYAMATBAN) {
            kovetkezo = Allapot.MEGOLDVA;
        } else {
            throw new ApiHiba(HttpStatus.CONFLICT,
                    "A megoldott hibajegy állapota már nem módosítható.");
        }

        if (ujAllapot != kovetkezo) {
            throw new ApiHiba(HttpStatus.CONFLICT,
                    hibajegy.getAllapot() == Allapot.UJ
                            ? "Új hibajegy csak folyamatban állapotba léphet."
                            : "Folyamatban lévő hibajegy csak megoldva állapotba léphet.");
        }

        hibajegy.setAllapot(ujAllapot);
        return repository.save(hibajegy);
    }
}
