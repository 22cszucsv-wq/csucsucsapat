package hu.iskola.hibajegykezelo.repository;

import hu.iskola.hibajegykezelo.model.Allapot;
import hu.iskola.hibajegykezelo.model.Hibajegy;
import hu.iskola.hibajegykezelo.model.Kategoria;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryHibajegyRepository implements HibajegyRepository {
    private final List<Hibajegy> hibajegyek = new ArrayList<>();
    private int kovetkezoId = 1;

    public InMemoryHibajegyRepository() {
        save(new Hibajegy(0, "Gépterem, 12-es gép", Kategoria.HARDVER,
                "A monitor bekapcsol, de nem ad képet.", Allapot.UJ));
        save(new Hibajegy(0, "Könyvtár", Kategoria.HARDVER,
                "A nyomtató mindig ugyanott akad el.", Allapot.FOLYAMATBAN));
        save(new Hibajegy(0, "204-es terem", Kategoria.HALOZAT,
                "A Wi-Fi kapcsolata többször megszakadt.", Allapot.MEGOLDVA));
    }

    @Override
    public List<Hibajegy> findAll() {
        return new ArrayList<>(hibajegyek);
    }

    @Override
    public Optional<Hibajegy> findById(int id) {
        return hibajegyek.stream()
                .filter(hibajegy -> hibajegy.getId() == id)
                .findFirst();
    }

    @Override
    public Hibajegy save(Hibajegy hibajegy) {
        if (hibajegy.getId() <= 0) {
            hibajegy.setId(kovetkezoId++);
            hibajegyek.add(hibajegy);
        } else {
            // Meglévő jegy módosításakor ugyanazt az objektumot tároljuk.
            boolean letezik = hibajegyek.stream()
                    .anyMatch(elem -> elem.getId() == hibajegy.getId());
            if (!letezik) {
                hibajegyek.add(hibajegy);
            }
        }
        return hibajegy;
    }
}
